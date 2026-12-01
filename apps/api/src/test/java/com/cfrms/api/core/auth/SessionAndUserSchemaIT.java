package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.cfrms.api.TestcontainersConfiguration;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class SessionAndUserSchemaIT {

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void sessionCreationProducesRandomTokensAndStoresOnlyHashInDb() {
		UUID userId = authProbeSupport.insertUser(Role.WARD_OFFICER);

		CreatedSession first = authProbeSupport.createSession(userId, Role.WARD_OFFICER);
		CreatedSession second = authProbeSupport.createSession(userId, Role.WARD_OFFICER);

		assertThat(first.rawToken()).isNotBlank();
		assertThat(second.rawToken()).isNotBlank();
		assertThat(first.rawToken()).isNotEqualTo(second.rawToken());

		String firstStoredHash = authProbeSupport.getSessionTokenHash(first.sessionId());
		String secondStoredHash = authProbeSupport.getSessionTokenHash(second.sessionId());

		assertThat(firstStoredHash).isNotEqualTo(first.rawToken());
		assertThat(firstStoredHash).isEqualTo(SessionService.hashToken(first.rawToken()));
		assertThat(secondStoredHash).isEqualTo(SessionService.hashToken(second.rawToken()));
		assertThat(firstStoredHash).hasSize(64);
	}

	@Test
	void userZaloIdHasPartialUniqueIndexIgnoringNulls() {
		// Multiple staff accounts with NULL zalo_id must be allowed.
		UUID officer1 = authProbeSupport.insertUser(Role.WARD_OFFICER, null);
		UUID officer2 = authProbeSupport.insertUser(Role.ADMIN, null);
		assertThat(officer1).isNotEqualTo(officer2);

		// Duplicate non-null zalo_id must fail at PostgreSQL level (R1 item 2).
		authProbeSupport.insertUser(Role.RESIDENT, "zalo-unique-1");
		assertThatThrownBy(() -> authProbeSupport.insertUser(Role.RESIDENT, "zalo-unique-1"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}
