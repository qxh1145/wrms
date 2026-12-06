package com.cfrms.api.integrations.ai;

import java.util.List;
import java.util.UUID;

public record AiImageResult(UUID imageId, AiFilterResult filter, List<AiImageLabel> labels,
		AiFingerprintResult fingerprint) {
}
