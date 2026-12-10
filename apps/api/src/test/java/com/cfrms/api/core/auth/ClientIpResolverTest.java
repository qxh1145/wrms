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
	void ignoresLeftGarbageButFailsClosedOnUnparseableRightmostForwardedHop() {
		MockHttpServletRequest leftGarbage = new MockHttpServletRequest();
		leftGarbage.setRemoteAddr("127.0.0.1");
		leftGarbage.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "evil.invalid.host, 203.0.113.88");
		assertThat(resolver.resolve(leftGarbage)).isEqualTo("203.0.113.88");

		MockHttpServletRequest rightmostUnknown = new MockHttpServletRequest();
		rightmostUnknown.setRemoteAddr("127.0.0.1");
		rightmostUnknown.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.88, unknown");
		assertThat(resolver.resolve(rightmostUnknown)).isEqualTo("127.0.0.1");

		MockHttpServletRequest rightmostGarbage = new MockHttpServletRequest();
		rightmostGarbage.setRemoteAddr("127.0.0.1");
		rightmostGarbage.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.88, not-an-ip");
		assertThat(resolver.resolve(rightmostGarbage)).isEqualTo("127.0.0.1");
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

	@Test
	void collapsesIpv6ToPrefix64ForRateLimitWhileKeepingIpv4Exact() {
		MockHttpServletRequest v6First = new MockHttpServletRequest();
		v6First.setRemoteAddr("172.18.0.2");
		v6First.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "2001:db8:abcd:1234::1");

		MockHttpServletRequest v6Second = new MockHttpServletRequest();
		v6Second.setRemoteAddr("172.18.0.2");
		v6Second.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "2001:db8:abcd:1234:ffff:ffff:ffff:ffff");

		MockHttpServletRequest v6OtherPrefix = new MockHttpServletRequest();
		v6OtherPrefix.setRemoteAddr("172.18.0.2");
		v6OtherPrefix.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "2001:db8:abcd:1235::1");

		MockHttpServletRequest v4Request = new MockHttpServletRequest();
		v4Request.setRemoteAddr("172.18.0.2");
		v4Request.addHeader(ClientIpResolver.FORWARDED_FOR_HEADER, "203.0.113.42");

		assertThat(resolver.resolveRateLimitKey(v6First))
			.isEqualTo(resolver.resolveRateLimitKey(v6Second))
			.isEqualTo("2001:db8:abcd:1234:0:0:0:0/64");
		assertThat(resolver.resolveRateLimitKey(v6OtherPrefix))
			.isEqualTo("2001:db8:abcd:1235:0:0:0:0/64");
		assertThat(resolver.resolveRateLimitKey(v4Request)).isEqualTo("203.0.113.42");

		MockHttpServletRequest blankRequest = new MockHttpServletRequest();
		blankRequest.setRemoteAddr("   ");
		assertThat(resolver.resolveRateLimitKey(blankRequest)).isEqualTo("unknown");
		assertThat(ClientIpResolver.toRateLimitKey(null)).isEqualTo("unknown");
		assertThat(ClientIpResolver.toRateLimitKey("::ffff:203.0.113.1")).isEqualTo("203.0.113.1");
	}
}
