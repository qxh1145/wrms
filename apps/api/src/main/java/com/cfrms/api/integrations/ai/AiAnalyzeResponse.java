package com.cfrms.api.integrations.ai;

import java.util.List;

public record AiAnalyzeResponse(String modelVersion, int processingTimeMs, List<AiImageResult> images,
		AiReportResult report) {
}
