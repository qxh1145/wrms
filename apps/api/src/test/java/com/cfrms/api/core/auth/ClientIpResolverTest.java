package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {

	private final AuthProperties proxyEnabledProperties = new AuthProperties(
		null, null, null, null, null, null, List.of("127.0.0.1/32", "::1/128", "172.18.0.0/16", "10.0.0.0/8")
	);
	private final ClientIpResolver resolver = new ClientIpResolver(proxyEnabledProperties);

	@Test
	void usesXForwardedForFromTrustedProxy() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("172.18.0.2");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42");

		assertThat(resolver.resolve(request)).isEqualTo("203.0.113.42");
	}

	@Test
	void traversesRightToLeftToIgnoreSpoofedLeftPrefixAndTrustedHops() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("127.0.0.1");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "198.51.100.9");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42, 10.0.0.5");

		assertThat(resolver.resolve(request)).isEqualTo("203.0.113.42");
	}

	@Test
	void ignoresSpoofedXForwardedForFromUntrustedRemoteAddress() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("198.51.100.77");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42");

		assertThat(resolver.resolve(request)).isEqualTo("198.51.100.77");
	}

	@Test
	void emptyTrustedProxyListDisablesForwardingHeaderTrust() {
		ClientIpResolver strictResolver = new ClientIpResolver(
			new AuthProperties(null, null, null, null, null, null, List.of())
		);
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("127.0.0.1");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42");

		assertThat(strictResolver.resolve(request)).isEqualTo("127.0.0.1");
	}

	@Test
	void supportsIpv6LoopbackPortsAndZoneIds() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("0:0:0:0:0:0:0:1");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "[2001:db8:0:0::1]:54321");

		assertThat(resolver.resolve(request)).isEqualTo("2001:db8:0:0:0:0:0:1");

		MockHttpServletRequest v4PortRequest = new MockHttpServletRequest();
		v4PortRequest.setRemoteAddr("127.0.0.1");
		v4PortRequest.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42:12345");

		assertThat(resolver.resolve(v4PortRequest)).isEqualTo("203.0.113.42");
	}

	@Test
	void fallsBackToRemoteAddressWhenHeaderAbsentOrAllHopsTrusted() {
		MockHttpServletRequest noHeaderRequest = new MockHttpServletRequest();
		noHeaderRequest.setRemoteAddr("127.0.0.1");
		assertThat(resolver.resolve(noHeaderRequest)).isEqualTo("127.0.0.1");

		MockHttpServletRequest allTrustedRequest = new MockHttpServletRequest();
		allTrustedRequest.setRemoteAddr("127.0.0.1");
		allTrustedRequest.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "10.0.0.2, 172.18.0.2");
		assertThat(resolver.resolve(allTrustedRequest)).isEqualTo("127.0.0.1");
	}

	@Test
	void ignoresGarbageTokensInForwardedHeaderWithoutDnsLookup() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("127.0.0.1");
		request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "evil.invalid.host, 203.0.113.88, not-an-ip");

		assertThat(resolver.resolve(request)).isEqualTo("203.0.113.88");
	}

	@Test
	void failsFastOnInvalidConfiguredCidr() {
		AuthProperties badProps = new AuthProperties(
			null, null, null, null, null, null, List.of("10.0.0.0/99")
		);

		assertThatThrownBy(() -> new ClientIpResolver(badProps))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("10.0.0.0/99");
	}
}
