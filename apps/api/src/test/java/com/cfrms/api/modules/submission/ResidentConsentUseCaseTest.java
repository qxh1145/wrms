package com.cfrms.api.modules.submission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

class ResidentConsentUseCaseTest {

	private static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");
	private static final Instant EARLIER = Instant.parse("2026-12-20T08:30:00Z");
	private static final String CONSENT_CONTENT = "Nội dung đồng ý mẫu.";

	private ConsentRepository consentRepository;
	private SettingsService settingsService;
	private JdbcClient jdbcClient;
	private ResidentConsentUseCase useCase;
	private AuthenticatedActor resident;

	@BeforeEach
	void setUp() {
		consentRepository = mock(ConsentRepository.class);
		settingsService = mock(SettingsService.class);
		jdbcClient = mock(JdbcClient.class);
		Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
		useCase = new ResidentConsentUseCase(consentRepository, settingsService, jdbcClient, clock);
		resident = new AuthenticatedActor(UUID.randomUUID(), Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		when(settingsService.snapshot()).thenReturn(Map.of(
			SettingKey.CONSENT_VERSION, "2",
			SettingKey.CONSENT_TEXT, CONSENT_CONTENT
		));
	}

	@Test
	void getConsentReturnsUnconsentedWhenNoRowMatchesCurrentVersion() {
		when(consentRepository.findByUserIdAndVersion(resident.userId(), 2)).thenReturn(Optional.empty());

		ResidentConsentResponse response = useCase.getConsent(resident);

		assertThat(response.version()).isEqualTo(2);
		assertThat(response.content()).isEqualTo(CONSENT_CONTENT);
		assertThat(response.consented()).isFalse();
		assertThat(response.consentedAt()).isNull();
	}

	@Test
	void getConsentReturnsConsentedWithOriginalTimestamp() {
		ConsentEntity existing = new ConsentEntity(UUID.randomUUID(), resident.userId(), 2, EARLIER);
		when(consentRepository.findByUserIdAndVersion(resident.userId(), 2)).thenReturn(Optional.of(existing));

		ResidentConsentResponse response = useCase.getConsent(resident);

		assertThat(response.version()).isEqualTo(2);
		assertThat(response.content()).isEqualTo(CONSENT_CONTENT);
		assertThat(response.consented()).isTrue();
		assertThat(response.consentedAt()).isEqualTo(EARLIER);
	}

	@Test
	void acceptConsentRejectsOutdatedOrFutureVersionWithoutWriting() {
		for (int badVersion : new int[] { 1, 3 }) {
			assertThatThrownBy(() -> useCase.acceptConsent(resident, new ResidentConsentRequest(badVersion)))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.CONSENT_VERSION_OUTDATED);
		}
		verifyNoInteractions(jdbcClient);
	}

	@Test
	void acceptConsentPreservesOriginalTimestampOnRepeatedSubmission() {
		JdbcClient.StatementSpec spec = mock(JdbcClient.StatementSpec.class);
		when(jdbcClient.sql(anyString())).thenReturn(spec);
		when(spec.param(anyString(), any())).thenReturn(spec);
		when(spec.update()).thenReturn(0);

		ConsentEntity existing = new ConsentEntity(UUID.randomUUID(), resident.userId(), 2, EARLIER);
		when(consentRepository.findByUserIdAndVersion(resident.userId(), 2)).thenReturn(Optional.of(existing));

		ResidentConsentResponse response = useCase.acceptConsent(resident, new ResidentConsentRequest(2));

		assertThat(response.version()).isEqualTo(2);
		assertThat(response.consented()).isTrue();
		assertThat(response.consentedAt()).isEqualTo(EARLIER);
	}
}
