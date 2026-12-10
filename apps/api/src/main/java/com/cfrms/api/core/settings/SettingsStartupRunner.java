package com.cfrms.api.core.settings;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Validates deployment metadata and synchronizes seed defaults into {@code setting} on
 * startup (AD-16, AD-23 rule 2). Runs inside {@link TransactionTemplate} because
 * {@code core} classes cannot open {@code REQUIRED} transactions via {@code @Transactional}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SettingsStartupRunner implements ApplicationRunner {

	private final DeploymentMetadataService deploymentMetadataService;
	private final SettingsService settingsService;
	private final BoundaryService boundaryService;
	private final TransactionTemplate writeTx;

	public SettingsStartupRunner(
			DeploymentMetadataService deploymentMetadataService,
			SettingsService settingsService,
			BoundaryService boundaryService,
			PlatformTransactionManager transactionManager) {
		this.deploymentMetadataService = deploymentMetadataService;
		this.settingsService = settingsService;
		this.boundaryService = boundaryService;
		this.writeTx = new TransactionTemplate(transactionManager);
		this.writeTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		this.writeTx.setReadOnly(false);
	}

	@Override
	public void run(ApplicationArguments args) {
		deploymentMetadataService.validateRequiredOutsideLocal();
		boundaryService.verifyLoaded();
		writeTx.executeWithoutResult(status -> settingsService.synchronizeAndVerifyAtStartup());
	}
}
