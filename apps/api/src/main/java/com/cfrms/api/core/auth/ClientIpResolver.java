package com.cfrms.api.core.auth;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Resolves the caller IP for unauthenticated endpoints from trusted reverse-proxy
 * forwarding headers while ignoring spoofed headers from untrusted peers (AD-22 rule 1).
 */
@Component
public class ClientIpResolver {

	static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";

	private final List<CidrMatcher> trustedProxyMatchers;

	public ClientIpResolver(AuthProperties properties) {
		List<CidrMatcher> matchers = new ArrayList<>();
		for (String cidr : properties.trustedProxyCidrs()) {
			matchers.add(CidrMatcher.parse(cidr));
		}
		this.trustedProxyMatchers = List.copyOf(matchers);
	}

	/**
	 * Returns canonical client IP string. Uses right-to-left traversal of
	 * {@code X-Forwarded-For} only when {@code request.getRemoteAddr()} matches a configured
	 * trusted proxy CIDR.
	 */
	public String resolve(HttpServletRequest request) {
		String rawRemote = request != null ? request.getRemoteAddr() : null;
		InetAddress remoteAddress = parseIpLiteral(rawRemote);
		if (remoteAddress == null) {
			return rawRemote == null || rawRemote.isBlank() ? "unknown" : rawRemote.trim();
		}

		if (!isTrustedProxy(remoteAddress)) {
			return remoteAddress.getHostAddress();
		}

		List<String> forwardedTokens = extractForwardedTokens(request);
		if (forwardedTokens.isEmpty()) {
			return remoteAddress.getHostAddress();
		}

		// Rightmost non-trusted IP is the address appended by our first trusted edge proxy.
		// Fail closed to remoteAddress if a rightmost token is unparseable (e.g. "unknown").
		for (int i = forwardedTokens.size() - 1; i >= 0; i--) {
			InetAddress hop = parseIpLiteral(forwardedTokens.get(i));
			if (hop == null) {
				return remoteAddress.getHostAddress();
			}
			if (!isTrustedProxy(hop)) {
				return hop.getHostAddress();
			}
		}

		// If every forwarded hop is itself a trusted proxy, never trust leftmost client-supplied hops.
		return remoteAddress.getHostAddress();
	}

	/**
	 * Rate-limit bucket key for the caller: the resolved client IP, with IPv6 addresses collapsed
	 * to their /64 prefix so one subscriber's address range cannot mint unlimited buckets.
	 */
	public String resolveRateLimitKey(HttpServletRequest request) {
		return toRateLimitKey(resolve(request));
	}

	static String toRateLimitKey(String ip) {
		InetAddress address = parseIpLiteral(ip);
		if (address == null) {
			return (ip == null || ip.isBlank()) ? "unknown" : ip.trim();
		}
		if (!(address instanceof Inet6Address)) {
			return address.getHostAddress();
		}
		byte[] bytes = address.getAddress();
		for (int i = 8; i < bytes.length; i++) {
			bytes[i] = 0;
		}
		try {
			return InetAddress.getByAddress(bytes).getHostAddress() + "/64";
		}
		catch (UnknownHostException ex) {
			return ip;
		}
	}

	private boolean isTrustedProxy(InetAddress address) {
		for (CidrMatcher matcher : trustedProxyMatchers) {
			if (matcher.matches(address)) {
				return true;
			}
		}
		return false;
	}

	private static List<String> extractForwardedTokens(HttpServletRequest request) {
		Enumeration<String> headerValues = request.getHeaders(FORWARDED_FOR_HEADER);
		if (headerValues == null) {
			return List.of();
		}
		List<String> result = new ArrayList<>();
		while (headerValues.hasMoreElements()) {
			String headerLine = headerValues.nextElement();
			if (headerLine == null || headerLine.isBlank()) {
				continue;
			}
			for (String part : headerLine.split(",")) {
				String trimmed = part.trim();
				if (!trimmed.isEmpty()) {
					result.add(trimmed);
				}
			}
		}
		return result;
	}

	private static InetAddress parseIpLiteral(String raw) {
		if (raw == null) {
			return null;
		}
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		// Handle bracketed IPv6 with optional :port, e.g. [2001:db8::1]:54321 or [::1].
		if (trimmed.startsWith("[")) {
			int closingBracket = trimmed.indexOf(']');
			if (closingBracket <= 1) {
				return null;
			}
			String afterBracket = trimmed.substring(closingBracket + 1);
			if (!afterBracket.isEmpty() && !afterBracket.startsWith(":")) {
				return null;
			}
			trimmed = trimmed.substring(1, closingBracket);
		}
		else {
			// Handle IPv4 with optional :port (exactly one colon and at least one dot).
			int firstColon = trimmed.indexOf(':');
			if (firstColon > 0 && firstColon == trimmed.lastIndexOf(':') && trimmed.indexOf('.') > 0) {
				String portPart = trimmed.substring(firstColon + 1);
				if (isDigits(portPart)) {
					trimmed = trimmed.substring(0, firstColon);
				}
			}
		}
		int zoneIdx = trimmed.indexOf('%');
		if (zoneIdx > 0) {
			trimmed = trimmed.substring(0, zoneIdx);
		}
		try {
			return InetAddress.ofLiteral(trimmed);
		}
		catch (IllegalArgumentException ex) {
			return null;
		}
	}

	private static boolean isDigits(String s) {
		if (s.isEmpty()) {
			return false;
		}
		for (int i = 0; i < s.length(); i++) {
			if (!Character.isDigit(s.charAt(i))) {
				return false;
			}
		}
		return true;
	}

	private record CidrMatcher(byte[] networkBytes, int prefixLength) {

		static CidrMatcher parse(String cidr) {
			if (cidr == null || cidr.isBlank()) {
				throw new IllegalArgumentException("Trusted proxy CIDR must not be blank");
			}
			String[] parts = cidr.trim().split("/", -1);
			if (parts.length != 2) {
				throw new IllegalArgumentException("Invalid trusted proxy CIDR: " + cidr);
			}
			InetAddress baseAddress = parseIpLiteral(parts[0]);
			if (baseAddress == null) {
				throw new IllegalArgumentException("Invalid IP literal in trusted proxy CIDR: " + cidr);
			}
			int prefix;
			try {
				prefix = Integer.parseInt(parts[1]);
			}
			catch (NumberFormatException ex) {
				throw new IllegalArgumentException("Invalid prefix length in trusted proxy CIDR: " + cidr, ex);
			}
			byte[] bytes = baseAddress.getAddress();
			int maxPrefix = bytes.length * 8;
			if (prefix < 0 || prefix > maxPrefix) {
				throw new IllegalArgumentException(
					"Prefix length out of range [0.." + maxPrefix + "] in trusted proxy CIDR: " + cidr
				);
			}
			return new CidrMatcher(bytes, prefix);
		}

		boolean matches(InetAddress candidate) {
			byte[] candidateBytes = candidate.getAddress();
			if (candidateBytes.length != networkBytes.length) {
				return false;
			}
			int fullBytes = prefixLength / 8;
			for (int i = 0; i < fullBytes; i++) {
				if (candidateBytes[i] != networkBytes[i]) {
					return false;
				}
			}
			int remainingBits = prefixLength % 8;
			if (remainingBits == 0) {
				return true;
			}
			int mask = 0xFF << (8 - remainingBits);
			return (candidateBytes[fullBytes] & mask) == (networkBytes[fullBytes] & mask);
		}
	}
}
