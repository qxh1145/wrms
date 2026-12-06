package com.cfrms.api.integrations.ai;

import java.util.UUID;

public record AiFingerprint(UUID imageId, String fingerprint, String fingerprintVersion) {
}
