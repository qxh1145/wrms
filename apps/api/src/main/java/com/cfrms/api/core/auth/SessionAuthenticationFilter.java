package com.cfrms.api.core.auth;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.ApiErrorResponseWriter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authenticates requests via Web cookie or {@code Authorization: Bearer} token against
 * server-side {@code session} and {@code "user"} rows (AD-5, AD-27 rule 5).
 * <p>
 * Registered exclusively in Spring Security's filter chain before {@code AuthorizationFilter}
 * and before {@link com.cfrms.api.core.db.ReadOnlyTransactionFilter}. Updates
 * {@code last_active_at} in its own short read-write transaction so GET requests stay
 * read-only downstream.
 */
@Component
public class SessionAuthenticationFilter extends OncePerRequestFilter {

	public static final String CLIENT_HEADER = "X-Client";
	private static final String BEARER_PREFIX = "Bearer ";

	private static final PathPatternParser PARSER = new PathPatternParser();
	private static final List<PathPattern> SKIPPED_PATHS = List.of(
		PARSER.parse("/api/v1/health"),
		PARSER.parse("/api/v1/files"),
		PARSER.parse("/api/v1/files/{*rest}"),
		PARSER.parse("/api/v1/auth"),
		PARSER.parse("/api/v1/auth/{*rest}"),
		PARSER.parse("/error")
	);

	private final AuthProperties properties;
	private final SessionRepository sessionRepository;
	private final JdbcClient jdbcClient;
	private final TransactionTemplate authTransactionTemplate;
	private final ApiErrorResponseWriter errorWriter;
	private final Clock clock;

	SessionAuthenticationFilter(
			AuthProperties properties,
			SessionRepository sessionRepository,
			JdbcClient jdbcClient,
			PlatformTransactionManager transactionManager,
			ApiErrorResponseWriter errorWriter,
			Clock clock) {
		this.properties = properties;
		this.sessionRepository = sessionRepository;
		this.jdbcClient = jdbcClient;
		this.authTransactionTemplate = new TransactionTemplate(transactionManager);
		this.authTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		this.authTransactionTemplate.setReadOnly(false);
		this.errorWriter = errorWriter;
		this.clock = clock;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = pathWithinApplication(request);
		PathContainer container = PathContainer.parsePath(normalize(path));
		for (PathPattern pattern : SKIPPED_PATHS) {
			if (pattern.matches(container)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String cookieToken = extractCookieToken(request);
		String bearerToken = extractBearerToken(request);

		if (cookieToken == null && bearerToken == null) {
			filterChain.doFilter(request, response);
			return;
		}

		if (cookieToken != null && bearerToken != null) {
			reject(response, ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
			return;
		}

		ClientType transportClient = cookieToken != null ? ClientType.WEB : null;
		String rawToken = cookieToken != null ? cookieToken : bearerToken;
		String headerValue = request.getHeader(CLIENT_HEADER);

		Optional<ClientType> declaredHeaderClient = Optional.empty();
		if (headerValue != null && !headerValue.isBlank()) {
			declaredHeaderClient = ClientType.fromWireValue(headerValue);
			if (declaredHeaderClient.isEmpty()) {
				reject(response, ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
				return;
			}
		}

		if (transportClient == ClientType.WEB && !isSafeHttpMethod(request.getMethod())) {
			if (declaredHeaderClient.isEmpty()) {
				reject(response, ApiErrorCode.FORBIDDEN, "Thiếu header X-Client cho yêu cầu từ web.");
				return;
			}
		}

		AuthOutcome outcome = authenticateAndTouch(rawToken, transportClient, declaredHeaderClient.orElse(null));
		switch (outcome) {
			case AuthOutcome.Authenticated authenticated -> {
				AuthenticatedActor actor = authenticated.actor();
				SecurityContext context = SecurityContextHolder.createEmptyContext();
				UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
					actor,
					null,
					List.of(new SimpleGrantedAuthority(actor.role().authority()))
				);
				context.setAuthentication(auth);
				SecurityContextHolder.setContext(context);
				try {
					filterChain.doFilter(request, response);
				}
				finally {
					SecurityContextHolder.clearContext();
				}
			}
			case AuthOutcome.Rejected rejected -> reject(response, rejected.code(), rejected.message());
		}
	}

	private AuthOutcome authenticateAndTouch(String rawToken, ClientType transportClient,
			ClientType declaredHeaderClient) {
		String tokenHash = SessionService.hashToken(rawToken);
		Instant now = Instant.now(clock);

		return authTransactionTemplate.execute(status -> {
			Optional<SessionEntity> maybeSession = sessionRepository.findByTokenHash(tokenHash);
			if (maybeSession.isEmpty()) {
				return new AuthOutcome.Rejected(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
			}
			SessionEntity session = maybeSession.get();
			if (!session.getExpiresAt().isAfter(now) || !session.getMaxExpiresAt().isAfter(now)) {
				return new AuthOutcome.Rejected(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
			}

			Optional<AccountRow> maybeUser = loadUser(session.getUserId());
			if (maybeUser.isEmpty() || maybeUser.get().lockedAt() != null) {
				return new AuthOutcome.Rejected(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
			}
			AccountRow user = maybeUser.get();
			ClientType expectedClient = user.role().expectedClientType();

			if (session.getClientType() != expectedClient) {
				return new AuthOutcome.Rejected(ApiErrorCode.WRONG_PLATFORM, expectedClient.wrongPlatformMessage());
			}
			if (transportClient != null && expectedClient != transportClient) {
				return new AuthOutcome.Rejected(ApiErrorCode.WRONG_PLATFORM, expectedClient.wrongPlatformMessage());
			}
			if (transportClient == null && expectedClient == ClientType.WEB) {
				return new AuthOutcome.Rejected(ApiErrorCode.WRONG_PLATFORM, expectedClient.wrongPlatformMessage());
			}
			if (declaredHeaderClient != null && declaredHeaderClient != expectedClient) {
				return new AuthOutcome.Rejected(ApiErrorCode.WRONG_PLATFORM, expectedClient.wrongPlatformMessage());
			}

			if (!session.getLastActiveAt().plus(properties.touchInterval()).isAfter(now)) {
				Instant nextExpiry;
				if (expectedClient == ClientType.WEB) {
					Instant candidateExpiry = now.plus(properties.webIdleTimeout());
					nextExpiry = candidateExpiry.isAfter(session.getMaxExpiresAt())
						? session.getMaxExpiresAt()
						: candidateExpiry;
				}
				else {
					nextExpiry = session.getExpiresAt();
				}
				session.touch(now, nextExpiry);
				sessionRepository.save(session);
			}

			return new AuthOutcome.Authenticated(
				new AuthenticatedActor(user.id(), user.role(), expectedClient, session.getId())
			);
		});
	}

	private static boolean isSafeHttpMethod(String method) {
		return HttpMethod.GET.matches(method)
			|| HttpMethod.HEAD.matches(method)
			|| HttpMethod.OPTIONS.matches(method);
	}

	private Optional<AccountRow> loadUser(UUID userId) {
		return jdbcClient.sql("SELECT id, role, locked_at FROM \"user\" WHERE id = :id")
			.param("id", userId)
			.query((rs, rowNum) -> {
				OffsetDateTime lockedAt = rs.getObject("locked_at", OffsetDateTime.class);
				return new AccountRow(
					rs.getObject("id", UUID.class),
					Role.valueOf(rs.getString("role")),
					lockedAt != null ? lockedAt.toInstant() : null
				);
			})
			.optional();
	}

	private String extractCookieToken(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (properties.cookieName().equals(cookie.getName())) {
				String value = cookie.getValue();
				return (value == null || value.isBlank()) ? null : value.trim();
			}
		}
		return null;
	}

	private static String extractBearerToken(HttpServletRequest request) {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header == null || header.length() <= BEARER_PREFIX.length()) {
			return null;
		}
		if (!header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
			return null;
		}
		String token = header.substring(BEARER_PREFIX.length()).trim();
		return token.isEmpty() ? null : token;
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

	private void reject(HttpServletResponse response, ApiErrorCode code, String message) throws IOException {
		SecurityContextHolder.clearContext();
		errorWriter.write(response, code, message);
	}

	private record AccountRow(UUID id, Role role, Instant lockedAt) {
	}

	private sealed interface AuthOutcome {
		record Authenticated(AuthenticatedActor actor) implements AuthOutcome {
		}

		record Rejected(ApiErrorCode code, String message) implements AuthOutcome {
		}
	}
}
