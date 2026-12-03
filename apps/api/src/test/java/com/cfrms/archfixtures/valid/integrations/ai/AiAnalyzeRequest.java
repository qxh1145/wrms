package com.cfrms.archfixtures.valid.integrations.ai;

import java.time.Instant;
import java.time.LocalDate;

import com.cfrms.archfixtures.valid.core.shared.CoreWriter;

public record AiAnalyzeRequest(Instant requestedAt, LocalDate targetDate) {

	public void pingCore(CoreWriter writer) {
	}
}
