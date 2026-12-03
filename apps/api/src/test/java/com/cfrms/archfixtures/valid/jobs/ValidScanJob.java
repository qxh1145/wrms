package com.cfrms.archfixtures.valid.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cfrms.archfixtures.valid.core.shared.CoreWriter;
import com.cfrms.archfixtures.valid.integrations.ai.AiAnalyzeRequest;
import com.cfrms.archfixtures.valid.modules.beta.BetaUseCase;

@Component
public class ValidScanJob {

	private final BetaUseCase betaUseCase;
	private final CoreWriter coreWriter;

	public ValidScanJob(BetaUseCase betaUseCase, CoreWriter coreWriter) {
		this.betaUseCase = betaUseCase;
		this.coreWriter = coreWriter;
	}

	@Scheduled(fixedDelay = 60_000)
	public void poll() {
		betaUseCase.run();
	}

	public void prepare(AiAnalyzeRequest request) {
		request.pingCore(coreWriter);
	}
}
