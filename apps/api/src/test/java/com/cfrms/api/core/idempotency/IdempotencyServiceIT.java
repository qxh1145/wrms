package com.cfrms.api.core.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.IllegalTransactionStateException;

import com.cfrms.api.TestcontainersConfiguration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, IdempotencyProbeController.class, IdempotencyProbeUseCase.class })
@SpringBootTest
@AutoConfigureMockMvc
class IdempotencyServiceIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private IdempotencyService idempotencyService;

	@Autowired
	private IdempotencyProbeUseCase probeUseCase;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private JsonMapper jsonMapper;

	@AfterEach
	void cleanup() {
		jdbcClient.sql("DELETE FROM idempotency_key").update();
		jdbcClient.sql("DELETE FROM report_group").update();
	}

	@Test
	void replaysIdenticalRequestAndRejectsReusedKeyWithDifferentPayload() throws Exception {
		UUID accountId = UUID.randomUUID();
		String key = "idem-" + UUID.randomUUID();
		String body = """
			{"accountId":"%s","title":"rac-thai","failAfterClaim":false}
			""".formatted(accountId);

		MvcResult first = mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.replayed").value(false))
			.andReturn();

		JsonNode firstJson = jsonMapper.readTree(first.getResponse().getContentAsString());
		String firstGroupId = firstJson.get("groupId").asString();

		// Retry with identical account, command, key, and payload -> returns original ID without creating a second row.
		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.groupId").value(firstGroupId))
			.andExpect(jsonPath("$.replayed").value(true));

		assertThat(countGroups()).isEqualTo(1);

		// Same key + same account + same command, DIFFERENT payload -> 409 IDEMPOTENCY_KEY_REUSED.
		String mutatedBody = """
			{"accountId":"%s","title":"tieng-on","failAfterClaim":false}
			""".formatted(accountId);
		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mutatedBody))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));

		assertThat(countGroups()).isEqualTo(1);

		// Different account with the same key succeeds independently.
		String otherAccountBody = """
			{"accountId":"%s","title":"rac-thai","failAfterClaim":false}
			""".formatted(UUID.randomUUID());
		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(otherAccountBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.replayed").value(false));

		assertThat(countGroups()).isEqualTo(2);
	}

	@Test
	void failedUseCaseRollsBackClaimSoRetrySucceeds() throws Exception {
		UUID accountId = UUID.randomUUID();
		String key = "idem-fail-" + UUID.randomUUID();

		String failingBody = """
			{"accountId":"%s","title":"retryable","failAfterClaim":true}
			""".formatted(accountId);
		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(failingBody))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CONFLICT"));

		assertThat(countGroups()).isZero();
		Integer claims = jdbcClient.sql("SELECT COUNT(*) FROM idempotency_key").query(Integer.class).single();
		assertThat(claims).isZero();

		String validBody = """
			{"accountId":"%s","title":"retryable","failAfterClaim":false}
			""".formatted(accountId);
		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.header(IdempotencyHeaders.HEADER_NAME, key)
				.contentType(MediaType.APPLICATION_JSON)
				.content(validBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.replayed").value(false));

		assertThat(countGroups()).isEqualTo(1);
	}

	@Test
	void missingIdempotencyKeyReturnsValidationFailed() throws Exception {
		String body = """
			{"accountId":"%s","title":"missing-key","failAfterClaim":false}
			""".formatted(UUID.randomUUID());

		mockMvc.perform(post("/api/v1/__test/idempotency-groups")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value(IdempotencyHeaders.HEADER_NAME));
	}

	@Test
	void concurrentDuplicateRequestsCreateOnlyOneGroupAndReturnSameId() throws Exception {
		UUID accountId = UUID.randomUUID();
		String key = "idem-concurrent-" + UUID.randomUUID();
		IdempotencyProbeUseCase.ProbeRequest payload = new IdempotencyProbeUseCase.ProbeRequest("concurrent", false);

		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<IdempotencyProbeUseCase.ProbeResult> f1 = executor.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return probeUseCase.execute(accountId, key, payload);
			});
			Future<IdempotencyProbeUseCase.ProbeResult> f2 = executor.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return probeUseCase.execute(accountId, key, payload);
			});

			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();

			IdempotencyProbeUseCase.ProbeResult r1 = f1.get(5, TimeUnit.SECONDS);
			IdempotencyProbeUseCase.ProbeResult r2 = f2.get(5, TimeUnit.SECONDS);

			assertThat(r1.groupId()).isNotNull().isEqualTo(r2.groupId());
			assertThat(List.of(r1.replayed(), r2.replayed())).containsExactlyInAnyOrder(false, true);
			assertThat(countGroups()).isEqualTo(1);
		}
	}

	@Test
	void requiresActiveTransactionViaMandatoryPropagation() {
		UUID id = UUID.randomUUID();
		assertThatThrownBy(() -> idempotencyService.claim(id, "CMD", "key-1", "payload"))
			.isInstanceOf(IllegalTransactionStateException.class);
		assertThatThrownBy(() -> idempotencyService.recordResourceId(id, id))
			.isInstanceOf(IllegalTransactionStateException.class);
	}

	private int countGroups() {
		return jdbcClient.sql("SELECT COUNT(*) FROM report_group").query(Integer.class).single();
	}
}
