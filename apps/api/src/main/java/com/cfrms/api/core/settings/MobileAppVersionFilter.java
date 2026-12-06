package com.cfrms.api.core.settings;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.http.server.PathContainer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorResponseWriter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Enforces {@code SettingKey.MIN_MOBILE_APP_VERSION} for mobile requests (identified by
 * {@code X-Client: mobile}, an authenticated {@link ClientType#MOBILE} session, or a
 * supplied {@code X-App-Version} header without a non-mobile client declaration) on all
 * routes except {@code /api/v1/health} and {@code /api/v1/files/**} (AD-1 rule 6).
 * Missing or invalid {@code X-App-Version} from mobile callers is rejected with HTTP 426.
 */
@Component
public class MobileAppVersionFilter extends OncePerRequestFilter {

	public static final String APP_VERSION_HEADER = "X-App-Version";
	public static final String CLIENT_HEADER = "X-Client";

	private static final PathPatternParser PARSER = new PathPatternParser();
	private static final List<PathPattern> EXEMPT_PATHS = List.of(
		PARSER.parse("/api/v1/health"),
		PARSER.parse("/api/v1/files"),
		PARSER.parse("/api/v1/files/{*rest}"),
		PARSER.parse("/error")
	);

	private final SettingsService settingsService;
	private final ApiErrorResponseWriter errorWriter;

	public MobileAppVersionFilter(SettingsService settingsService, ApiErrorResponseWriter errorWriter) {
		this.settingsService = settingsService;
		this.errorWriter = errorWriter;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		PathContainer container = PathContainer.parsePath(normalize(pathWithinApplication(request)));
		for (PathPattern pattern : EXEMPT_PATHS) {
			if (pattern.matches(container)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String rawVersion = request.getHeader(APP_VERSION_HEADER);
		if (!isMobileRequest(request, rawVersion)) {
			filterChain.doFilter(request, response);
			return;
		}

		String minVersionRaw = settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);
		SemverVersion minVersion = SemverVersion.parse(minVersionRaw)
			.orElseThrow(() -> new IllegalStateException("Invalid configured min_mobile_app_version: " + minVersionRaw));

		Optional<SemverVersion> clientVersion = SemverVersion.parse(rawVersion);
		if (clientVersion.isEmpty() || clientVersion.get().compareTo(minVersion) < 0) {
			SecurityContextHolder.clearContext();
			errorWriter.write(
				response,
				ApiErrorCode.APP_VERSION_TOO_OLD,
				"Phiên bản ứng dụng đã cũ. Vui lòng cập nhật tối thiểu phiên bản " + minVersion + "."
			);
			return;
		}

		filterChain.doFilter(request, response);
	}

	private static boolean isMobileRequest(HttpServletRequest request, String rawVersionHeader) {
		String clientHeader = request.getHeader(CLIENT_HEADER);
		if (clientHeader != null && !clientHeader.isBlank()) {
			return ClientType.fromWireValue(clientHeader.trim())
				.map(type -> type == ClientType.MOBILE)
				.orElse(false);
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AuthenticatedActor actor) {
			return actor.clientType() == ClientType.MOBILE;
		}
		return rawVersionHeader != null;
	}

	private static String pathWithinApplication(HttpServletRequest request) {
		String path = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
			path = path.substring(contextPath.length());
		}
		int query = path.indexOf('?');
		if (query >= 0) {
			path = path.substring(0, query);
		}
		return path.isEmpty() ? "/" : path;
	}

	private static String normalize(String path) {
		if (path.length() > 1 && path.endsWith("/")) {
			return path.substring(0, path.length() - 1);
		}
		return path;
	}
}
