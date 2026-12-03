package com.cfrms.api.integrations.ai;

public record AiImageInput(String imageId, String signedUrl, String fingerprint, String fingerprintVersion) {
}
