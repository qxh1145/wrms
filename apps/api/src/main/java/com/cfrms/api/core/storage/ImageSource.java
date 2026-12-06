package com.cfrms.api.core.storage;

/**
 * Allowed client-declared image capture sources for {@code POST /api/v1/uploads}
 * (Story 0.10 / AD-14 rule 4).
 */
public enum ImageSource {
	CAMERA,
	WEB_CAPTURE,
	LIBRARY
}
