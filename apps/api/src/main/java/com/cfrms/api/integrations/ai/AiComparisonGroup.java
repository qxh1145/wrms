package com.cfrms.api.integrations.ai;

import java.util.List;

public record AiComparisonGroup(String groupId, String categoryId, double latitude, double longitude,
		String occurredAt, List<AiFingerprint> fingerprints) {
}
