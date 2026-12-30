package com.cfrms.api.core.notification;

import java.util.Objects;

import org.springframework.stereotype.Component;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Strict JSON codec binding each {@link NotificationType} to its dedicated
 * {@link NotificationParams} record (Story 9.1 / AD-10 rule 2, AD-27 rule 8).
 * Enforces unknown-field rejection, duplicate-key rejection, and trailing-token rejection
 * regardless of the caller-supplied {@link JsonMapper} defaults.
 */
@Component
public class NotificationParamsCodec {

	private final JsonMapper jsonMapper;

	public NotificationParamsCodec(JsonMapper jsonMapper) {
		Objects.requireNonNull(jsonMapper, "jsonMapper");
		this.jsonMapper = jsonMapper.rebuild()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
			.enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
			.build();
	}

	/**
	 * Validates that {@code params} matches the concrete class registered on
	 * {@code params.type()} and serializes it using the strict {@link JsonMapper}.
	 */
	public String serialize(NotificationParams params) {
		Objects.requireNonNull(params, "params");
		NotificationType type = Objects.requireNonNull(params.type(), "params.type()");
		if (params.getClass() != type.paramsClass()) {
			throw new IllegalArgumentException(
				"Expected params class " + type.paramsClass().getName()
					+ " for type " + type + ", got " + params.getClass().getName()
			);
		}
		return jsonMapper.writeValueAsString(params);
	}

	/**
	 * Deserializes {@code paramsJson} strictly into {@code type.paramsClass()} (rejecting unknown
	 * JSON fields) and verifies the decoded instance reports the expected {@link NotificationType}.
	 */
	public NotificationParams deserialize(NotificationType type, String paramsJson) {
		Objects.requireNonNull(type, "type");
		if (paramsJson == null || paramsJson.isBlank()) {
			throw new IllegalArgumentException("paramsJson must not be blank");
		}
		NotificationParams decoded = jsonMapper.readValue(paramsJson, type.paramsClass());
		if (decoded == null || decoded.type() != type) {
			throw new IllegalArgumentException(
				"Decoded params type mismatch for " + type + ": " + (decoded == null ? "null" : decoded.type())
			);
		}
		return decoded;
	}
}
