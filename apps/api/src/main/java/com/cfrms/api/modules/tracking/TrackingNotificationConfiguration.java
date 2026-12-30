package com.cfrms.api.modules.tracking;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cfrms.api.core.notification.NotificationCopyEngine;
import com.cfrms.api.core.notification.NotificationCopyEntry;
import com.cfrms.api.core.notification.NotificationParamsCodec;

/**
 * Spring wiring for the read-time notification copy engine and its three prefix builders
 * (Story 9.1 / AD-2, AD-10 rule 2).
 */
@Configuration(proxyBeanMethods = false)
public class TrackingNotificationConfiguration {

	@Bean
	NotificationCopyEngine notificationCopyEngine(NotificationParamsCodec paramsCodec) {
		List<NotificationCopyEntry<?>> allEntries = new ArrayList<>();
		allEntries.addAll(ResidentNotificationCopyBuilder.entries());
		allEntries.addAll(AssigneeNotificationCopyBuilder.entries());
		allEntries.addAll(OfficerNotificationCopyBuilder.entries());
		return new NotificationCopyEngine(paramsCodec, allEntries);
	}

	@Bean
	ResidentNotificationCopyBuilder residentNotificationCopyBuilder(NotificationCopyEngine engine) {
		return new ResidentNotificationCopyBuilder(engine);
	}

	@Bean
	AssigneeNotificationCopyBuilder assigneeNotificationCopyBuilder(NotificationCopyEngine engine) {
		return new AssigneeNotificationCopyBuilder(engine);
	}

	@Bean
	OfficerNotificationCopyBuilder officerNotificationCopyBuilder(NotificationCopyEngine engine) {
		return new OfficerNotificationCopyBuilder(engine);
	}
}
