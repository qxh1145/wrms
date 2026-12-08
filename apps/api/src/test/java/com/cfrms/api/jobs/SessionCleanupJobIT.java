package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.settings.SettingKey;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class SessionCleanupJobIT {

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private SessionCleanupUseCase sessionCleanupUseCase;

	@Autowired
	private JdbcClient jdbcClient;

	@BeforeEach
	@AfterEach
	void clean() {
		jdbcClient.sql("DELETE FROM job_run").update();
		jdbcClient.sql("UPDATE setting SET value = '50' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void purgesIdleExpiredAndMaxLifetimeExpiredSessionsWhileKeepingActiveOnes() {
		UUID userId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession activeSession = authProbeSupport.createSession(userId, Role.WARD_OFFICER);
		CreatedSession idleExpiredSession = authProbeSupport.createSession(userId, Role.WARD_OFFICER);
		CreatedSession maxExpiredSession = authProbeSupport.createSession(userId, Role.WARD_OFFICER);

		Instant past = Instant.now().minus(5, ChronoUnit.MINUTES);
		authProbeSupport.setSessionExpiresAt(idleExpiredSession.sessionId(), past);
		authProbeSupport.setSessionMaxExpiresAt(maxExpiredSession.sessionId(), past);

		int deleted = sessionCleanupUseCase.purgeExpiredSessions();
		assertThat(deleted).isEqualTo(2);
		assertThat(authProbeSupport.sessionExists(activeSession.sessionId())).isTrue();
		assertThat(authProbeSupport.sessionExists(idleExpiredSession.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(maxExpiredSession.sessionId())).isFalse();
	}

	@Test
	void honorsJobBatchLimitWhenMultipleExpiredSessionsExist() {
		UUID userId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession s1 = authProbeSupport.createSession(userId, Role.WARD_OFFICER);
		CreatedSession s2 = authProbeSupport.createSession(userId, Role.WARD_OFFICER);
		CreatedSession s3 = authProbeSupport.createSession(userId, Role.WARD_OFFICER);

		Instant past = Instant.now().minus(5, ChronoUnit.MINUTES);
		authProbeSupport.setSessionExpiresAt(s1.sessionId(), past);
		authProbeSupport.setSessionExpiresAt(s2.sessionId(), past);
		authProbeSupport.setSessionExpiresAt(s3.sessionId(), past);

		jdbcClient.sql("UPDATE setting SET value = '2' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();

		assertThat(sessionCleanupUseCase.purgeExpiredSessions()).isEqualTo(2);
		assertThat(sessionCleanupUseCase.purgeExpiredSessions()).isEqualTo(1);
	}
}
