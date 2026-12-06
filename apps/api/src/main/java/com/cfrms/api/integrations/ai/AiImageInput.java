package com.cfrms.api.integrations.ai;

import java.util.UUID;

public record AiImageInput(UUID imageId, String signedUrl, String fingerprint, String fingerprintVersion) {
}
