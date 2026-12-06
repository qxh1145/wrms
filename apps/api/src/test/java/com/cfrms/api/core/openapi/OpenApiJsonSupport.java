package com.cfrms.api.core.openapi;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Canonicalizes OpenAPI JSON for deterministic commit/compare (sorted object keys).
 */
public final class OpenApiJsonSupport {

	private static final JsonMapper MAPPER = JsonMapper.builder().build();

	private OpenApiJsonSupport() {
	}

	public static String canonicalize(String json) {
		try {
			JsonNode tree = MAPPER.readTree(json);
			JsonNode sorted = sortKeys(tree);
			return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(sorted) + "\n";
		}
		catch (JacksonException ex) {
			throw new IllegalStateException("Failed to canonicalize OpenAPI JSON", ex);
		}
	}

	public static JsonNode parse(String json) {
		try {
			return MAPPER.readTree(json);
		}
		catch (JacksonException ex) {
			throw new IllegalStateException("Failed to parse JSON", ex);
		}
	}

	public static JsonMapper mapper() {
		return MAPPER;
	}

	private static JsonNode sortKeys(JsonNode node) {
		if (node == null || node.isNull() || node.isValueNode()) {
			return node;
		}
		if (node.isArray()) {
			ArrayNode array = MAPPER.createArrayNode();
			for (JsonNode element : node) {
				array.add(sortKeys(element));
			}
			return array;
		}
		TreeMap<String, JsonNode> ordered = new TreeMap<>(Comparator.naturalOrder());
		for (Map.Entry<String, JsonNode> entry : node.properties()) {
			ordered.put(entry.getKey(), sortKeys(entry.getValue()));
		}
		ObjectNode object = MAPPER.createObjectNode();
		ordered.forEach(object::set);
		return object;
	}
}
