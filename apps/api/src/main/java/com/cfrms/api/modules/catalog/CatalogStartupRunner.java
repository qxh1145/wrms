package com.cfrms.api.modules.catalog;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Triggers default catalog &amp; unit seeding and pilot-domain validation on startup
 * (Story 1.1 / AD-16 rule 6).
 */
@Component
public class CatalogStartupRunner implements ApplicationRunner {

	private final CatalogSeedUseCase catalogSeedUseCase;

	public CatalogStartupRunner(CatalogSeedUseCase catalogSeedUseCase) {
		this.catalogSeedUseCase = catalogSeedUseCase;
	}

	@Override
	public void run(ApplicationArguments args) {
		catalogSeedUseCase.synchronizeAndVerifyAtStartup();
	}
}
