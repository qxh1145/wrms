package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.IllegalTransactionStateException;

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.CredentialService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = {
	"cfrms.accounts.initial-admin.username=ward-root-admin",
	"cfrms.accounts.initial-admin.password=InitAdmin#Test!99123",
	"cfrms.accounts.initial-admin.full-name=Quản trị viên Phường"
})
@SpringBootTest
class InitialAdminBootstrapIT {

	private static final String INITIAL_USERNAME = "ward-root-admin";
	private static final String INITIAL_PASSWORD = "InitAdmin#Test!99123";
	private static final String INITIAL_FULL_NAME = "Quản trị viên Phường";

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private CredentialService credentialService;

	@Autowired
	private BootstrapInitialAdminUseCase bootstrapInitialAdminUseCase;

	@Autowired
	private JdbcConnectionDetails jdbcConnectionDetails;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void initialStartupCreatesSingleAdminWithArgon2CredentialMustChangePasswordAndSystemAccountHistory() throws Exception {
		List<Map<String, Object>> admins = jdbcTemplate.queryForList(
			"""
			SELECT id, role, username, full_name, locked_at, zalo_id
			FROM "user"
			WHERE role = 'ADMIN'
			"""
		);
		assertThat(admins).hasSize(1);
		Map<String, Object> admin = admins.getFirst();
		UUID adminId = (UUID) admin.get("id");
		assertThat(admin.get("role")).isEqualTo("ADMIN");
		assertThat(admin.get("username")).isEqualTo(INITIAL_USERNAME);
		assertThat(admin.get("full_name")).isEqualTo(INITIAL_FULL_NAME);
		assertThat(admin.get("locked_at")).isNull();
		assertThat(admin.get("zalo_id")).isNull();

		Map<String, Object> credential = jdbcTemplate.queryForMap(
			"""
			SELECT user_id, password_hash, must_change_password, failed_attempts, locked_until
			FROM credential
			WHERE user_id = ?
			""",
			adminId
		);
		String passwordHash = (String) credential.get("password_hash");
		assertThat(passwordHash)
			.startsWith("$argon2id$")
			.isNotEqualTo(INITIAL_PASSWORD);
		assertThat(passwordEncoder.matches(INITIAL_PASSWORD, passwordHash)).isTrue();
		assertThat(credential.get("must_change_password")).isEqualTo(true);
		assertThat(credential.get("failed_attempts")).isEqualTo(0);
		assertThat(credential.get("locked_until")).isNull();

		List<Map<String, Object>> events = jdbcTemplate.queryForList(
			"""
			SELECT event_type, scope, actor_type, actor_user_id, report_group_id, payload::text AS payload_text
			FROM history_event
			WHERE scope = 'ACCOUNT'
			  AND event_type = 'INITIAL_ADMIN_CREATED'
			  AND payload ->> 'targetUserId' = ?
			ORDER BY occurred_at DESC
			""",
			adminId.toString()
		);
		assertThat(events).hasSize(1);
		Map<String, Object> event = events.getFirst();
		assertThat(event.get("actor_type")).isEqualTo("SYSTEM");
		assertThat(event.get("actor_user_id")).isNull();
		assertThat(event.get("report_group_id")).isNull();
		String payloadText = event.get("payload_text").toString();
		assertThat(payloadText).doesNotContain(INITIAL_PASSWORD).doesNotContain(passwordHash);

		JsonNode payload = jsonMapper.readTree(payloadText);
		assertThat(payload.path("targetUserId").asString()).isEqualTo(adminId.toString());
		assertThat(payload.path("username").asString()).isEqualTo(INITIAL_USERNAME);
		assertThat(payload.path("role").asString()).isEqualTo("ADMIN");
		assertThat(payload.path("mustChangePassword").asBoolean()).isTrue();
	}

	@Test
	void restartWhenAdminAlreadyExistsDoesNotCreateAnotherAdminOrResetPassword(CapturedOutput output) {
		String originalHash = jdbcTemplate.queryForObject(
			"""
			SELECT c.password_hash
			FROM credential c
			JOIN "user" u ON u.id = c.user_id
			WHERE u.role = 'ADMIN'
			""",
			String.class
		);
		Integer eventsBefore = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM history_event WHERE scope = 'ACCOUNT' AND event_type = 'INITIAL_ADMIN_CREATED'",
			Integer.class
		);

		String secondAttemptPassword = "AnotherRestartSecret#8842";
		try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("test")
			.run(
				"--cfrms.accounts.initial-admin.username=different-admin",
				"--cfrms.accounts.initial-admin.password=" + secondAttemptPassword,
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			// Restart succeeds without modifying the existing ADMIN.
		}

		// Even with blank config on restart, existing ADMIN keeps startup healthy and untouched.
		try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("test")
			.run(
				"--cfrms.accounts.initial-admin.username=",
				"--cfrms.accounts.initial-admin.password=",
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			// Empty config does not fail when ADMIN already exists.
		}

		Integer adminCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM \"user\" WHERE role = 'ADMIN'",
			Integer.class
		);
		assertThat(adminCount).isEqualTo(1);

		String currentHash = jdbcTemplate.queryForObject(
			"""
			SELECT c.password_hash
			FROM credential c
			JOIN "user" u ON u.id = c.user_id
			WHERE u.role = 'ADMIN'
			""",
			String.class
		);
		assertThat(currentHash).isEqualTo(originalHash);
		assertThat(passwordEncoder.matches(INITIAL_PASSWORD, currentHash)).isTrue();
		assertThat(passwordEncoder.matches(secondAttemptPassword, currentHash)).isFalse();

		Integer eventsAfter = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM history_event WHERE scope = 'ACCOUNT' AND event_type = 'INITIAL_ADMIN_CREATED'",
			Integer.class
		);
		assertThat(eventsAfter).isEqualTo(eventsBefore);
		assertThat(output.getAll())
			.doesNotContain(INITIAL_PASSWORD)
			.doesNotContain(secondAttemptPassword);
	}

	@Test
	void failsStartupAndNamesMissingConfigWhenNoAdminExists(CapturedOutput output) {
		jdbcTemplate.update("DELETE FROM session");
		jdbcTemplate.update("DELETE FROM credential");
		jdbcTemplate.update("DELETE FROM \"user\"");

		String unloggedPassword = "NeverLoggedMissingUsernameSecret#551";
		try {
			assertThatThrownBy(() -> runChildBootstrap("", unloggedPassword))
				.hasStackTraceContaining(InitialAdminProperties.PROPERTY_USERNAME)
				.hasStackTraceContaining(InitialAdminProperties.ENV_USERNAME);

			assertThatThrownBy(() -> runChildBootstrap("missing-pass-admin", "   "))
				.hasStackTraceContaining(InitialAdminProperties.PROPERTY_PASSWORD)
				.hasStackTraceContaining(InitialAdminProperties.ENV_PASSWORD);

			assertThatThrownBy(() -> runChildBootstrap("", ""))
				.hasStackTraceContaining(InitialAdminProperties.PROPERTY_USERNAME)
				.hasStackTraceContaining(InitialAdminProperties.PROPERTY_PASSWORD);

			Integer adminCountAfterFailures = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM \"user\" WHERE role = 'ADMIN'",
				Integer.class
			);
			assertThat(adminCountAfterFailures).isZero();

			// Clean startup on empty DB creates ADMIN and never writes password into logs.
			try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
				.web(WebApplicationType.NONE)
				.profiles("test")
				.run(
					"--cfrms.accounts.initial-admin.username=" + INITIAL_USERNAME,
					"--cfrms.accounts.initial-admin.password=" + unloggedPassword,
					"--cfrms.accounts.initial-admin.full-name=" + INITIAL_FULL_NAME,
					"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
					"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
					"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
					"--spring.flyway.out-of-order=true"
				)) {
				// Startup succeeded.
			}
			assertThat(output.getAll()).doesNotContain(unloggedPassword);
		}
		finally {
			jdbcTemplate.update("DELETE FROM session");
			jdbcTemplate.update("DELETE FROM credential");
			jdbcTemplate.update("DELETE FROM \"user\"");
			bootstrapInitialAdminUseCase.bootstrapIfMissing();
		}
	}

	@Test
	void credentialServiceRequiresActiveTransactionViaMandatoryPropagation() {
		assertThatThrownBy(() -> credentialService.createPasswordCredential(
			UUID.randomUUID(),
			"MandatoryTxCheck#123",
			true
		))
			.isInstanceOf(IllegalTransactionStateException.class);
	}

	private void runChildBootstrap(String username, String password) {
		try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("test")
			.run(
				"--cfrms.accounts.initial-admin.username=" + username,
				"--cfrms.accounts.initial-admin.password=" + password,
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			// expected failure
		}
	}
}
