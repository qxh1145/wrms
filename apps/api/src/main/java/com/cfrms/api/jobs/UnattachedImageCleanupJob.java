package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for {@link UnattachedImageCleanupUseCase} (AD-13, AD-27 rule 4).
 */
@Component
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class UnattachedImageCleanupJob {

	private final UnattachedImageCleanupUseCase useCase;

	public UnattachedImageCleanupJob(UnattachedImageCleanupUseCase useCase) {
		this.useCase = useCase;
	}

	@Scheduled(
		fixedDelayString = "${cfrms.jobs.image-cleanup-interval:1h}",
		initialDelayString = "${cfrms.jobs.initial-delay:10s}"
	)
	public void run() {
		useCase.cleanExpiredUploads();
	}
}
