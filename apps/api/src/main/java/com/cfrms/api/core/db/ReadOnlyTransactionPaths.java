package com.cfrms.api.core.db;

import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * Path matching for the GET/HEAD read-only transaction filter (AD-3, AD-27 rule 5).
 * Exclusions use segment-boundary patterns under {@code /api/v1}, not substring checks.
 */
public final class ReadOnlyTransactionPaths {

	private static final PathPatternParser PARSER = new PathPatternParser();

	private static final PathPattern HEALTH = PARSER.parse("/api/v1/health");
	private static final PathPattern FILES = PARSER.parse("/api/v1/files");
	private static final PathPattern FILES_WITH_ID = PARSER.parse("/api/v1/files/{*rest}");

	private ReadOnlyTransactionPaths() {
	}

	/**
	 * @param path servlet path within the application (no context path, query string stripped)
	 * @return {@code true} when the path must not be wrapped in a read-only transaction
	 */
	public static boolean isExcluded(String path) {
		if (path == null || path.isBlank()) {
			return false;
		}
		PathContainer container = PathContainer.parsePath(normalize(path));
		return HEALTH.matches(container) || FILES.matches(container) || FILES_WITH_ID.matches(container);
	}

	private static String normalize(String path) {
		if (path.length() > 1 && path.endsWith("/")) {
			return path.substring(0, path.length() - 1);
		}
		return path;
	}
}
