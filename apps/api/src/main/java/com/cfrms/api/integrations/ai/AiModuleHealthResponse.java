package com.cfrms.api.integrations.ai;

/** {@code modelVersion} is null when the AI Module runs without trained weights. */
public record AiModuleHealthResponse(String status, String modelVersion) {
}
