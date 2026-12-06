package com.cfrms.api.integrations.ai;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AiComparisonGroup(UUID groupId, UUID categoryId, double latitude, double longitude,
		Instant occurredAt, List<AiFingerprint> fingerprints) {
}
