package com.cfrms.api.jobs;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Cleans expired unattached {@code image} rows and their private disk files once older than
 * {@link SettingKey#UNATTACHED_UPLOAD_TTL_HOURS} (Story 0.11 / AD-13, AD-14 rule 2).
 */
@Service
public class UnattachedImageCleanupUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final SettingsService settingsService;
	private final StorageService storageService;
	private final Clock clock;

	public UnattachedImageCleanupUseCase(
		ScanningJobExecutor jobExecutor,
		SettingsService settingsService,
		StorageService storageService,
		Clock clock
	) {
		this.jobExecutor = jobExecutor;
		this.settingsService = settingsService;
		this.storageService = storageService;
		this.clock = clock;
	}

	public int cleanExpiredUploads() {
		return cleanExpiredUploadsWithResult().processedCount();
	}

	public JobExecutionResult cleanExpiredUploadsWithResult() {
		return jobExecutor.executeLocked(
			JobAdvisoryLock.UNATTACHED_IMAGE_CLEANUP,
			batchLimit -> {
				int ttlHours = settingsService.getInt(SettingKey.UNATTACHED_UPLOAD_TTL_HOURS);
				Instant now = Instant.now(clock);
				Instant cutoff = now.minus(Duration.ofHours(ttlHours));
				List<UUID> expiredIds = storageService.findExpiredUnattachedUploadIds(cutoff, batchLimit);
				for (UUID imageId : expiredIds) {
					storageService.markCleaned(imageId, now);
				}
				return expiredIds.size();
			}
		);
	}
}
