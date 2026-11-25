package com.cfrms.api.core.json;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configures the Boot-managed strict {@link JsonMapper} and a separate lenient mapper
 * for external provider responses (AD-27 rule 8). Does not replace Boot's primary mapper
 * bean, so MVC converters and {@code spring.jackson.*} properties keep working.
 */
@Configuration(proxyBeanMethods = false)
public class JsonConfiguration {

	/**
	 * Reinforces architecture JSON rules on top of {@code spring.jackson.*} properties.
	 */
	@Bean
	JsonMapperBuilderCustomizer cfrmsStrictJsonMapperCustomizer() {
		return builder -> builder
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
			.enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
			.disable(EnumFeature.WRITE_ENUMS_USING_INDEX)
			.disable(EnumFeature.WRITE_ENUMS_USING_TO_STRING)
			.disable(EnumFeature.READ_ENUMS_USING_TO_STRING);
	}

	/**
	 * Independent mapper built from Boot's configured prototype builder, then relaxed to
	 * ignore unknown properties. For Zalo / FCM / map responses only.
	 */
	@Bean
	LenientExternalJsonMapper lenientExternalJsonMapper(ObjectProvider<JsonMapper.Builder> jsonMapperBuilders) {
		JsonMapper.Builder builder = jsonMapperBuilders.getObject();
		JsonMapper mapper = builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
		return new LenientExternalJsonMapper(mapper);
	}
}
