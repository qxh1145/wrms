package com.cfrms.api.core.json;

import tools.jackson.databind.json.JsonMapper;

/**
 * Holder for the lenient external-response {@link JsonMapper}. Kept as a dedicated type
 * so it cannot displace Boot's primary strict mapper used by Spring MVC.
 */
public record LenientExternalJsonMapper(JsonMapper mapper) {
}
