package com.cfrms.api.integrations.ai;

import java.util.List;

public record AiImageResult(String imageId, AiFilterResult filter, List<AiImageLabel> labels,
		AiFingerprintResult fingerprint) {
}
