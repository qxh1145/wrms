package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class SessionCleanupJobIT {

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private SessionCleanupUseCase sessionCleanupUseCase;

	@BeforeEach
	void clean() {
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
}
