/**
 * In-process scheduled jobs: AI send, reminders, push dispatch, cleanup, purge.
 * Sole writer of job_run. External calls run outside group-locking transactions (AD-13, AD-25).
 */
package com.cfrms.api.jobs;
