package com.cfrms.api.core.openapi;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cfrms.api.core.error.ApiErrorCode;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

/**
 * Single springdoc configuration for the committed {@code contracts/openapi.json} (AD-1).
 * <p>
 * Enums are emitted as named schemas. Non-null record components are required.
 * Absent nullable values serialize as JSON {@code null} via the shared Jackson mapper.
 * Operation responses include the shared ApiError schema for error statuses.
 * <p>
 * Decision (Story 0.6 / R1): springdoc 3.2.0 defaults to OpenAPI 3.1, where manually built
 * {@link Schema#type(String)} properties serialize as empty objects. The handed-off contract
 * is pinned to OpenAPI 3.0.3 so Orval and dart-dio see stable {@code type}/{@code nullable}
 * fields. Property names still come from the Boot Jackson 3 stack; {@code OpenApiFieldNameIT}
 * guards name drift regardless.
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

	public static final String API_ERROR_SCHEMA = "ApiError";

	public static final String API_ERROR_FIELD_SCHEMA = "ApiErrorField";

	private static final List<String> STANDARD_ERROR_STATUSES = List.of(
		"400", "401", "403", "404", "405", "406", "409", "413", "415", "426", "429", "500");

	@Bean
	OpenAPI cfrmsOpenApi() {
		return new OpenAPI()
			.openapi("3.0.3")
			.info(new Info()
				.title("CFRMS (WRMS) API")
				.version("v1")
				.description("Handed-off HTTP contract generated from apps/api (Story 0.6 / AD-1)."))
			.components(new Components()
				.addSchemas("ApiErrorCode", apiErrorCodeSchema())
				.addSchemas(API_ERROR_FIELD_SCHEMA, apiErrorFieldSchema())
				.addSchemas(API_ERROR_SCHEMA, apiErrorSchema()));
	}

	@Bean
	GroupedOpenApi publicApi() {
		return GroupedOpenApi.builder()
			.group("cfrms-v1")
			.pathsToMatch("/api/v1/**")
			.pathsToExclude("/api/v1/__test/**")
			.packagesToScan("com.cfrms.api")
			.addOpenApiCustomizer(apiErrorResponsesCustomizer())
			.build();
	}

	@Bean
	OpenApiCustomizer apiErrorResponsesCustomizer() {
		return openApi -> {
			openApi.setOpenapi("3.0.3");
			if (openApi.getComponents() == null) {
				openApi.setComponents(new Components());
			}
			if (openApi.getPaths() != null) {
				openApi.getPaths().values().forEach(pathItem -> pathItem.readOperations().forEach(operation -> {
					ApiResponses responses = operation.getResponses();
					if (responses == null) {
						responses = new ApiResponses();
						operation.setResponses(responses);
					}
					for (String status : STANDARD_ERROR_STATUSES) {
						if (!responses.containsKey(status)) {
							responses.addApiResponse(status, apiErrorResponse("ApiError for HTTP " + status));
						}
						else if (responses.get(status).getContent() == null
							|| responses.get(status).getContent().isEmpty()) {
							responses.addApiResponse(status, apiErrorResponse("ApiError for HTTP " + status));
						}
					}
				}));
			}
			// Re-apply after springdoc model merge so generator-facing schemas stay complete.
			openApi.getComponents().addSchemas("ApiErrorCode", apiErrorCodeSchema());
			openApi.getComponents().addSchemas(API_ERROR_FIELD_SCHEMA, apiErrorFieldSchema());
			openApi.getComponents().addSchemas(API_ERROR_SCHEMA, apiErrorSchema());
		};
	}

	private static ApiResponse apiErrorResponse(String description) {
		MediaType mediaType = new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + API_ERROR_SCHEMA));
		return new ApiResponse()
			.description(description)
			.content(new Content().addMediaType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE, mediaType));
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static Schema apiErrorCodeSchema() {
		Schema schema = new Schema<>()
			.type("string")
			.description("Technical API error code");
		schema.setEnum(Arrays.stream(ApiErrorCode.values()).map(Enum::name).toList());
		return schema;
	}

	@SuppressWarnings("rawtypes")
	private static Schema apiErrorFieldSchema() {
		Map<String, Schema> properties = new LinkedHashMap<>();
		properties.put("field", new Schema<>().type("string"));
		properties.put("message", new Schema<>().type("string"));
		return new Schema<>()
			.type("object")
			.description("Field-level validation error")
			.properties(properties)
			.required(List.of("field", "message"));
	}

	/**
	 * Explicit schema so Orval/dart-dio see stable property names even if model scanning drifts.
	 */
	@SuppressWarnings("rawtypes")
	private static Schema apiErrorSchema() {
		Schema<?> fieldsSchema = new Schema<>()
			.type("array")
			.items(new Schema<>().$ref("#/components/schemas/" + API_ERROR_FIELD_SCHEMA))
			.nullable(true)
			.description("Validation field errors; null when absent");

		Map<String, Schema> properties = new LinkedHashMap<>();
		properties.put("code", new Schema<>().$ref("#/components/schemas/ApiErrorCode"));
		properties.put("message", new Schema<>().type("string"));
		properties.put("fields", fieldsSchema);

		return new Schema<>()
			.type("object")
			.properties(properties)
			.required(List.of("code", "message"))
			.description("Unified API error body (core.error / AD-27 rule 10).");
	}
}
