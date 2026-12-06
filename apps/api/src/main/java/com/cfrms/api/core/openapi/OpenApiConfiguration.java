package com.cfrms.api.core.openapi;

import java.util.Arrays;
import java.util.List;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;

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
 * {@link ApiError} / {@link ApiErrorField} schemas come from their record annotations — do not
 * re-declare property maps here (Story 0.6 review). This class only pins OpenAPI 3.0.3, registers
 * the named {@link ApiErrorCode} enum schema, adds shared error responses, and lightly patches
 * nullable {@code fields} if the model converter omits it.
 * <p>
 * Decision (Story 0.6 / R1): springdoc 3.2.0 defaults to OpenAPI 3.1, where some Schema.type()
 * properties serialize empty; the handed-off contract is pinned to OpenAPI 3.0.3.
 * {@code OpenApiFieldNameIT} still guards Jackson 3 property-name drift.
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
				.addSchemas("ApiErrorCode", apiErrorCodeSchema()));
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
				// Test-only routes use /__test/ or /__test-* under real prefixes (Story 0.7 probes).
				openApi.getPaths().entrySet().removeIf(entry -> entry.getKey().contains("__test"));
			}
			openApi.getComponents().addSchemas("ApiErrorCode", apiErrorCodeSchema());
			ensureApiErrorFieldsNullable(openApi.getComponents());
			ensureBoundaryGeometryCoordinatesSchema(openApi.getComponents());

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
		};
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static void ensureApiErrorFieldsNullable(Components components) {
		Schema apiError = components.getSchemas() != null ? components.getSchemas().get(API_ERROR_SCHEMA) : null;
		if (apiError == null || apiError.getProperties() == null) {
			return;
		}
		Object fields = apiError.getProperties().get("fields");
		if (fields instanceof Schema<?> fieldsSchema) {
			fieldsSchema.setNullable(true);
			if (fieldsSchema.getType() == null) {
				fieldsSchema.setType("array");
			}
			if (fieldsSchema.getItems() == null) {
				fieldsSchema.setItems(new Schema<>().$ref("#/components/schemas/" + API_ERROR_FIELD_SCHEMA));
			}
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static void ensureBoundaryGeometryCoordinatesSchema(Components components) {
		Schema boundaryGeometry = components.getSchemas() != null
			? components.getSchemas().get("BoundaryGeometry")
			: null;
		if (boundaryGeometry == null || boundaryGeometry.getProperties() == null) {
			return;
		}
		Object coordinates = boundaryGeometry.getProperties().get("coordinates");
		if (coordinates instanceof Schema<?> coordsSchema) {
			Schema<?> innerArray = new Schema<>().type("array");
			innerArray.setItems(new Schema<>());
			Schema<?> nestedArray = new Schema<>().type("array")
				.description("GeoJSON ring (Polygon) or polygon (MultiPolygon) coordinate array");
			nestedArray.setItems(innerArray);
			coordsSchema.setType("array");
			coordsSchema.setItems(nestedArray);
		}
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
}
