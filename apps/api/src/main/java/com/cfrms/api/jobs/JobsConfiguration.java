package com.cfrms.api.jobs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * Enables scheduled background jobs in production and local runtimes (AD-13).
 * Configures a multi-thread {@link TaskScheduler} so each job executes on its own thread
 * and slow jobs never starve other scheduled tasks (AD-13 rule 6).
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class JobsConfiguration {

	@Bean
	TaskScheduler jobTaskScheduler(@Value("${cfrms.jobs.pool-size:8}") int poolSize) {
		ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
		scheduler.setPoolSize(Math.max(1, poolSize));
		scheduler.setThreadNamePrefix("cfrms-job-");
		scheduler.setWaitForTasksToCompleteOnShutdown(true);
		scheduler.setAwaitTerminationSeconds(15);
		return scheduler;
	}
}
