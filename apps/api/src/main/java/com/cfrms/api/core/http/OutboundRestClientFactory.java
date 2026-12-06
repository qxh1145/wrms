package com.cfrms.api.core.http;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Creates outbound {@link RestClient} builders that share connect/read timeouts and the
 * appropriate JSON mapper.
 * <ul>
 * <li>{@link #strictBuilder()} — AI Module and other internal contracts (reject unknown, missing, and null
 * primitive properties)</li>
 * <li>{@link #lenientExternalBuilder()} — Zalo / FCM / map response decoding only</li>
 * </ul>
 */
public class OutboundRestClientFactory {

	private final JdkClientHttpRequestFactory requestFactory;
	private final JsonMapper strictJsonMapper;
	private final JsonMapper lenientExternalJsonMapper;

	public OutboundRestClientFactory(JdkClientHttpRequestFactory requestFactory, JsonMapper strictJsonMapper,
			JsonMapper lenientExternalJsonMapper) {
		this.requestFactory = requestFactory;
		this.strictJsonMapper = strictJsonMapper.rebuild()
			.enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
			.enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
			.build();
		this.lenientExternalJsonMapper = lenientExternalJsonMapper;
	}

	public RestClient.Builder strictBuilder() {
		return builderWith(strictJsonMapper);
	}

	public RestClient.Builder lenientExternalBuilder() {
		return builderWith(lenientExternalJsonMapper);
	}

	public RestClient createStrict() {
		return strictBuilder().build();
	}

	public RestClient createLenientExternal() {
		return lenientExternalBuilder().build();
	}

	private RestClient.Builder builderWith(JsonMapper mapper) {
		return RestClient.builder()
			.requestFactory(requestFactory)
			.configureMessageConverters(client -> client
				.withJsonConverter(new JacksonJsonHttpMessageConverter(mapper)));
	}
}

