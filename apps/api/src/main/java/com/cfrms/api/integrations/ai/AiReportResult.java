package com.cfrms.api.integrations.ai;

import java.util.List;

public record AiReportResult(String suggestedPriority, List<String> wasteTypes, List<AiTargetGroup> targetGroups) {
}
