package com.cfrms.api.modules.submission;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

/**
 * Reads the active personal data consent settings and records idempotent resident acceptance
 * per {@code (user_id, version)} (Story 2.1; FR-8, AD-1, AD-15, AD-16).
 */
@Service
public class ResidentConsentUseCase {

	private final ConsentRepository consentRepository;
	private final SettingsService settingsService;
	private final JdbcClient jdbcClient;
	private final Clock clock;

	public ResidentConsentUseCase(
		ConsentRepository consentRepository,
		SettingsService settingsService,
		JdbcClient jdbcClient,
		Clock clock
	) {
		this.consentRepository = consentRepository;
		this.settingsService = settingsService;
		this.jdbcClient = jdbcClient;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public ResidentConsentResponse getConsent(AuthenticatedActor actor) {
		Objects.requireNonNull(actor, "actor");
		ActiveConsentSettings active = loadActiveConsentSettings();
		Optional<ConsentEntity> existing = consentRepository.findByUserIdAndVersion(
			actor.userId(), active.version()
		);
		return new ResidentConsentResponse(
			active.version(),
			active.content(),
			existing.isPresent(),
			existing.map(ConsentEntity::getConsentedAt).orElse(null)
		);
	}

	@Transactional
	public ResidentConsentResponse acceptConsent(AuthenticatedActor actor, ResidentConsentRequest request) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(request, "request");
		ActiveConsentSettings active = loadActiveConsentSettings();
		if (request.version() == null || request.version() != active.version()) {
			throw new BusinessException(
				ApiErrorCode.CONSENT_VERSION_OUTDATED,
				ApiErrorMessages.CONSENT_VERSION_OUTDATED
			);
		}

		Instant now = clock.instant();
		jdbcClient.sql("""
			INSERT INTO consent (id, user_id, version, consented_at)
			VALUES (:id, :userId, :version, :consentedAt)
			ON CONFLICT (user_id, version) DO NOTHING
			""")
			.param("id", UUID.randomUUID())
			.param("userId", actor.userId())
			.param("version", active.version())
			.param("consentedAt", OffsetDateTime.ofInstant(now, ZoneOffset.UTC))
			.update();

		ConsentEntity saved = consentRepository.findByUserIdAndVersion(actor.userId(), active.version())
			.orElseThrow(() -> new IllegalStateException(
				"Consent row missing after upsert for version " + active.version()
			));
		return new ResidentConsentResponse(
			active.version(),
			active.content(),
			true,
			saved.getConsentedAt()
		);
	}

	@Transactional(readOnly = true)
	public boolean hasCurrentConsent(UUID userId) {
		Objects.requireNonNull(userId, "userId");
		int currentVersion = loadActiveConsentSettings().version();
		return consentRepository.existsByUserIdAndVersion(userId, currentVersion);
	}

	private ActiveConsentSettings loadActiveConsentSettings() {
		Map<SettingKey, String> snapshot = settingsService.snapshot();
		String rawVersion = snapshot.get(SettingKey.CONSENT_VERSION);
		String content = snapshot.get(SettingKey.CONSENT_TEXT);
		if (rawVersion == null || rawVersion.isBlank()) {
			throw new IllegalStateException("Missing required setting in database: " + SettingKey.CONSENT_VERSION.key());
		}
		if (content == null || content.isBlank()) {
			throw new IllegalStateException("Missing required setting in database: " + SettingKey.CONSENT_TEXT.key());
		}
		return new ActiveConsentSettings(Integer.parseInt(rawVersion.trim()), content);
	}

	private record ActiveConsentSettings(int version, String content) {
	}
}
