package com.cfrms.api.integrations.ai;

import java.util.List;

public record AiAnalyzeRequest(String reportId, String categoryId, String areaCode, String occurredAt,
		AiScope scope, AiThresholds thresholds, List<AiImageInput> images,
		List<AiComparisonGroup> comparisonGroups) {
}
