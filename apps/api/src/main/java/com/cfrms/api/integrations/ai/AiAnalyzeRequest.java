package com.cfrms.api.integrations.ai;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AiAnalyzeRequest(UUID reportId, UUID categoryId, String areaCode, Instant occurredAt,
		AiScope scope, AiThresholds thresholds, List<AiImageInput> images,
		List<AiComparisonGroup> comparisonGroups) {
}
