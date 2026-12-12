package com.cfrms.api.modules.accounts;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Triggers initial {@code ADMIN} account bootstrap on startup (Story 1.2 / FR-3).
 */
@Component
@Order(200)
public class InitialAdminStartupRunner implements ApplicationRunner {

	private final BootstrapInitialAdminUseCase bootstrapInitialAdminUseCase;

	public InitialAdminStartupRunner(BootstrapInitialAdminUseCase bootstrapInitialAdminUseCase) {
		this.bootstrapInitialAdminUseCase = bootstrapInitialAdminUseCase;
	}

	@Override
	public void run(ApplicationArguments args) {
		bootstrapInitialAdminUseCase.bootstrapIfMissing();
	}
}
