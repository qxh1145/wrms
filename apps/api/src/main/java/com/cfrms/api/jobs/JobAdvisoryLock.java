package com.cfrms.api.jobs;

/**
 * Unique PostgreSQL transaction advisory lock keys for scheduled jobs (AD-13 rule 6).
 */
public enum JobAdvisoryLock {

	SESSION_CLEANUP(7001L),
	IDEMPOTENCY_CLEANUP(7002L),
	UNATTACHED_IMAGE_CLEANUP(7003L),
	NOTIFICATION_PUSH(7004L),
	EXPIRED_IMAGE_PURGE(7005L);

	private final long lockId;

	JobAdvisoryLock(long lockId) {
		this.lockId = lockId;
	}

	public long lockId() {
		return lockId;
	}
}
