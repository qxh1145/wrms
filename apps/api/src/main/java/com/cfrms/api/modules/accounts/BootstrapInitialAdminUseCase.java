package com.cfrms.api.modules.accounts;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

/**
 * Bootstraps the first {@link Role#ADMIN} account once when no {@code ADMIN} user exists yet
 * (Story 1.2 / FR-3, NFR-5, AD-4, AD-8). Idempotent across restarts and protected by a
 * PostgreSQL transaction advisory lock against concurrent startup races.
 */
@Service
public class BootstrapInitialAdminUseCase {

	private static final Logger log = LoggerFactory.getLogger(BootstrapInitialAdminUseCase.class);
	private static final String BOOTSTRAP_LOCK_KEY = "cfrms:bootstrap:initial-admin";

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final HistoryService historyService;
	private final InitialAdminProperties properties;
	private final JdbcClient jdbcClient;

	BootstrapInitialAdminUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		HistoryService historyService,
		InitialAdminProperties properties,
		JdbcClient jdbcClient
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.historyService = historyService;
		this.properties = properties;
		this.jdbcClient = jdbcClient;
	}

	/**
	 * Ensures at least one {@link Role#ADMIN} account exists in the database.
	 *
	 * @return {@code true} if the initial admin account was created, {@code false} if an
	 *     {@code ADMIN} account already existed
	 */
	@Transactional
	public boolean bootstrapIfMissing() {
		jdbcClient.sql("SELECT pg_advisory_xact_lock(hashtext(:lockKey))")
			.param("lockKey", BOOTSTRAP_LOCK_KEY)
			.query(Object.class)
			.single();

		if (userRepository.existsByRole(Role.ADMIN)) {
			log.debug("Initial ADMIN bootstrap skipped because at least one ADMIN account already exists.");
			return false;
		}

		List<String> missing = properties.missingRequiredConfigNames();
		if (!missing.isEmpty()) {
			throw new IllegalStateException(
				"Cannot bootstrap initial ADMIN account: missing required deployment configuration "
					+ String.join(", ", missing) + "."
			);
		}

		if (userRepository.existsByUsernameIgnoreCase(properties.username())) {
			throw new IllegalStateException(
				"Cannot bootstrap initial ADMIN account: username '" + properties.username() + "' is already in use."
			);
		}

		UUID adminId = UUID.randomUUID();
		UserEntity admin = new UserEntity(
			adminId,
			Role.ADMIN,
			null,
			null,
			properties.username(),
			properties.fullName()
		);
		userRepository.save(admin);
		credentialService.createPasswordCredential(adminId, properties.password(), true);
		historyService.recordAccount(
			HistoryActor.system(),
			new HistoryEventPayload.InitialAdminCreatedPayload(
				adminId,
				admin.getUsername(),
				Role.ADMIN.name(),
				true
			)
		);

		log.info("Bootstrapped initial ADMIN account id={} username={}", adminId, admin.getUsername());
		return true;
	}
}
