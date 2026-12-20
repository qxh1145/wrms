package com.cfrms.api.jobs;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.storage.StorageService;

/**
 * Purges hidden/rejected {@code image} rows and their disk blobs once {@code purge_after}
 * has elapsed (AD-15 rule 5, rule 8).
 */
@Service
public class ExpiredImagePurgeUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final StorageService storageService;
	private final Clock clock;

	public ExpiredImagePurgeUseCase(
		ScanningJobExecutor jobExecutor,
		StorageService storageService,
		Clock clock
	) {
		this.jobExecutor = jobExecutor;
		this.storageService = storageService;
		this.clock = clock;
	}

	public int purgeExpiredImages() {
		return purgeExpiredImagesWithResult().processedCount();
	}

	public JobExecutionResult purgeExpiredImagesWithResult() {
		return jobExecutor.executeLocked(
			JobAdvisoryLock.EXPIRED_IMAGE_PURGE,
			batchLimit -> {
				Instant now = Instant.now(clock);
				List<UUID> expiredIds = storageService.findExpiredPurgeAfterImageIds(now, batchLimit);
				for (UUID imageId : expiredIds) {
					storageService.markCleaned(imageId, now);
				}
				return expiredIds.size();
			}
		);
	}
}
