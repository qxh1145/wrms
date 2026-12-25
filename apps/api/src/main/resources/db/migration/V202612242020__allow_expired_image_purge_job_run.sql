-- Story 0.16 added JobAdvisoryLock.EXPIRED_IMAGE_PURGE but this CHECK still rejected it, so every
-- expired-image purge rolled back together with its job_run row (AD-13 rule 6, AD-15 rules 5 and 8).
-- A new JobAdvisoryLock value always needs a new migration that extends this list.
ALTER TABLE job_run
    DROP CONSTRAINT job_run_job_name_check,
    ADD CONSTRAINT job_run_job_name_check
        CHECK (job_name IN ('SESSION_CLEANUP', 'IDEMPOTENCY_CLEANUP', 'UNATTACHED_IMAGE_CLEANUP', 'NOTIFICATION_PUSH', 'EXPIRED_IMAGE_PURGE'));
