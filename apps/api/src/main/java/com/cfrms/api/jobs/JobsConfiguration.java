package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables scheduled background jobs in production and local runtimes (AD-13).
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class JobsConfiguration {
}
