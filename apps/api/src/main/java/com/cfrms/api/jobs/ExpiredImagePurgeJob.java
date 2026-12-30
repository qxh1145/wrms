package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for {@link ExpiredImagePurgeUseCase} (AD-13, AD-15 rule 5).
 */
@Component
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class ExpiredImagePurgeJob {

	private final ExpiredImagePurgeUseCase useCase;

	public ExpiredImagePurgeJob(ExpiredImagePurgeUseCase useCase) {
		this.useCase = useCase;
	}

	@Scheduled(
		fixedDelayString = "${cfrms.jobs.image-purge-interval:1h}",
		initialDelayString = "${cfrms.jobs.initial-delay:10s}"
	)
	public void run() {
		useCase.purgeExpiredImages();
	}
}
