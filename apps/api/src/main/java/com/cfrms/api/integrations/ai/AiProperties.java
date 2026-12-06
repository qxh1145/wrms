package com.cfrms.api.integrations.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cfrms.ai")
public record AiProperties(String baseUrl) {
}
