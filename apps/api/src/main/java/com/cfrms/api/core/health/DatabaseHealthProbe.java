package com.cfrms.api.core.health;

/**
 * Probes PostgreSQL availability for the health endpoint.
 */
public interface DatabaseHealthProbe {

	/**
	 * @return {@code true} when the database answers a bounded connectivity check
	 */
	boolean isAvailable();
}
