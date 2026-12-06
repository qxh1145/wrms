package com.cfrms.api.core.health;

/**
 * Probes the internal AI Module.
 */
public interface AiHealthProbe {
	boolean isAvailable();
}
