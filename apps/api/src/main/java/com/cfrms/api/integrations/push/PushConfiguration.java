package com.cfrms.api.integrations.push;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * Configures the FCM HTTP v1 {@link PushClient} from deployment secrets when enabled,
 * falling back to {@link NoopPushClient} otherwise (AD-10, AD-26 rule 4).
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PushProperties.class)
public class PushConfiguration {

	private static final String FCM_APP_NAME = "cfrms-fcm";

	@Bean
	@ConditionalOnMissingBean(PushClient.class)
	PushClient pushClient(PushProperties properties) {
		if (!properties.enabled()) {
			return new NoopPushClient();
		}
		FirebaseApp app = getOrInitializeApp(properties);
		return new FcmPushClient(FirebaseMessaging.getInstance(app));
	}

	private static FirebaseApp getOrInitializeApp(PushProperties properties) {
		for (FirebaseApp existing : FirebaseApp.getApps()) {
			if (FCM_APP_NAME.equals(existing.getName())) {
				return existing;
			}
		}
		GoogleCredentials credentials = loadCredentials(properties);
		FirebaseOptions.Builder builder = FirebaseOptions.builder().setCredentials(credentials);
		if (properties.projectId() != null && !properties.projectId().isBlank()) {
			builder.setProjectId(properties.projectId().trim());
		}
		return FirebaseApp.initializeApp(builder.build(), FCM_APP_NAME);
	}

	private static GoogleCredentials loadCredentials(PushProperties properties) {
		try (InputStream stream = openCredentialsStream(properties)) {
			return GoogleCredentials.fromStream(stream);
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to load Firebase service account credentials", ex);
		}
	}

	private static InputStream openCredentialsStream(PushProperties properties) throws IOException {
		if (properties.credentialsPath() != null && !properties.credentialsPath().isBlank()) {
			Path path = Path.of(properties.credentialsPath().trim());
			if (!Files.isRegularFile(path)) {
				throw new IllegalStateException("FCM credentials file does not exist: " + path);
			}
			return Files.newInputStream(path);
		}
		if (properties.credentialsJson() != null && !properties.credentialsJson().isBlank()) {
			return new ByteArrayInputStream(properties.credentialsJson().getBytes(StandardCharsets.UTF_8));
		}
		throw new IllegalStateException(
			"FCM push is enabled (cfrms.push.fcm.enabled=true) but neither credentials-path nor credentials-json is set"
		);
	}
}
