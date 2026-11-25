/**
 * Shared Jackson 3 {@code JsonMapper} conventions (AD-27 rule 8).
 * Strict mapper is the application default (API, ApiError, AI contracts, JSONB).
 * Lenient mapper is only for reading Zalo, FCM and map provider responses.
 */
package com.cfrms.api.core.json;
