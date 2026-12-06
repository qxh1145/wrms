package com.cfrms.api.core.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class HistoryServiceIT {

	@Autowired
	private HistoryService historyService;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@AfterEach
	void verifyNoMutableCleanupsNeeded() {
		// history_event is intentionally append-only; each test uses distinct random UUIDs.
	}

	@Test
	void recordsCaseConfigAndAccountEventsWithTypedPayloadsAndActors() {
		UUID userId = UUID.randomUUID();
		UUID groupId = UUID.randomUUID();
		UUID reportId = UUID.randomUUID();

		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		UUID caseEventId = tx.execute(status -> historyService.recordCase(
			HistoryActor.user(userId),
			groupId,
			List.of(reportId),
			new HistoryEventPayload.GroupCreatedPayload(groupId, List.of(reportId), "SUBMITTED")
		));
		UUID configEventId = tx.execute(status -> historyService.recordConfig(
			HistoryActor.system(),
			new HistoryEventPayload.ConfigSeededPayload(5)
		));
		UUID accountEventId = tx.execute(status -> historyService.recordAccount(
			HistoryActor.ai(),
			new HistoryEventPayload.AccountActionPayload(userId, "ANALYZED")
		));

		var caseRow = jdbcClient.sql("""
			SELECT event_type, scope, actor_type, actor_user_id, report_group_id,
			       affected_report_ids::text AS affected_json, occurred_at, payload::text AS payload_json
			FROM history_event WHERE id = :id
			""")
			.param("id", caseEventId)
			.query((rs, rowNum) -> new HistoryRow(
				rs.getString("event_type"),
				rs.getString("scope"),
				rs.getString("actor_type"),
				rs.getObject("actor_user_id", UUID.class),
				rs.getObject("report_group_id", UUID.class),
				rs.getString("affected_json"),
				rs.getString("payload_json")
			))
			.single();

		assertThat(caseRow.eventType()).isEqualTo("GROUP_CREATED");
		assertThat(caseRow.scope()).isEqualTo("CASE");
		assertThat(caseRow.actorType()).isEqualTo("USER");
		assertThat(caseRow.actorUserId()).isEqualTo(userId);
		assertThat(caseRow.reportGroupId()).isEqualTo(groupId);
		assertThat(caseRow.affectedJson()).contains(reportId.toString());
		assertThat(caseRow.payloadJson()).contains("SUBMITTED");

		String configActor = jdbcClient.sql("SELECT scope || ':' || actor_type FROM history_event WHERE id = :id")
			.param("id", configEventId)
			.query(String.class)
			.single();
		assertThat(configActor).isEqualTo("CONFIG:SYSTEM");

		String accountActor = jdbcClient.sql("SELECT scope || ':' || actor_type FROM history_event WHERE id = :id")
			.param("id", accountEventId)
			.query(String.class)
			.single();
		assertThat(accountActor).isEqualTo("ACCOUNT:AI");
	}

	@Test
	void databaseTriggerRejectsUpdateAndDeleteOnHistoryEvent() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		UUID eventId = tx.execute(status -> historyService.recordConfig(
			HistoryActor.system(),
			new HistoryEventPayload.ConfigSeededPayload(1)
		));

		assertThatThrownBy(() -> jdbcClient.sql("UPDATE history_event SET event_type = 'TAMPERED' WHERE id = :id")
			.param("id", eventId)
			.update())
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("history_event is append-only");

		assertThatThrownBy(() -> jdbcClient.sql("DELETE FROM history_event WHERE id = :id")
			.param("id", eventId)
			.update())
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("history_event is append-only");
	}

	@Test
	void requiresActiveTransactionViaMandatoryPropagation() {
		assertThatThrownBy(() -> historyService.recordConfig(
			HistoryActor.system(),
			new HistoryEventPayload.ConfigSeededPayload(1)
		)).isInstanceOf(IllegalTransactionStateException.class);
	}

	private record HistoryRow(
		String eventType,
		String scope,
		String actorType,
		UUID actorUserId,
		UUID reportGroupId,
		String affectedJson,
		String payloadJson
	) {
	}
}
