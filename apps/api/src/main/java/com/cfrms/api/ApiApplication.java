package com.cfrms.api;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Application entry point. {@link UserDetailsServiceAutoConfiguration} is excluded until
 * Story 0.7 provides real account authentication (avoids Boot's temporary in-memory user).
 * <p>
 * Sets the JVM default timezone to UTC before the context starts so host {@code java -jar}
 * runs match Docker ({@code JAVA_TOOL_OPTIONS=-Duser.timezone=UTC}) and Surefire/Failsafe.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ApiApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		ConfigurableApplicationContext context = SpringApplication.run(ApiApplication.class, args);
		if (Boolean.TRUE.equals(
			context.getEnvironment().getProperty("cfrms.maintenance.run-purge-and-exit", Boolean.class, false)
		)) {
			System.exit(SpringApplication.exit(context, () -> 0));
		}
	}

}
