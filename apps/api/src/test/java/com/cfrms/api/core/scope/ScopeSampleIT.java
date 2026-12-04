package com.cfrms.api.core.scope;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;

/**
 * Sample row-scope integration test using a test-only table ({@code scope_probe_item}).
 * Demonstrates the pattern each feature epic copies for its own GET endpoints (AD-2 rule 5).
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	AuthProbeSupport.class,
	ScopeProbeControllers.class
})
@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/db/test/scope_probe_schema.sql")
class ScopeSampleIT extends AbstractScopeIntegrationTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private CreatedSession residentA;
	private CreatedSession residentB;
	private CreatedSession assigneeA;
	private CreatedSession assigneeB;
	private CreatedSession officerA;
	private CreatedSession officerB;
	private CreatedSession leader;
	private CreatedSession admin;

	private UUID itemOwnedByA;
	private UUID itemOwnedByB;

	@BeforeEach
	void seedScopedProbeData() {
		jdbcTemplate.update("DELETE FROM scope_probe_item");
		authProbeSupport.cleanAuthTables();

		residentA = issueSessionFor(Role.RESIDENT);
		residentB = issueSessionFor(Role.RESIDENT);
		assigneeA = issueSessionFor(Role.TASK_ASSIGNEE);
		assigneeB = issueSessionFor(Role.TASK_ASSIGNEE);
		officerA = issueSessionFor(Role.WARD_OFFICER);
		officerB = issueSessionFor(Role.WARD_OFFICER);
		leader = issueSessionFor(Role.WARD_LEADER);
		admin = issueSessionFor(Role.ADMIN);

		itemOwnedByA = UUID.randomUUID();
		itemOwnedByB = UUID.randomUUID();

		UUID residentAId = userIdFor(residentA);
		UUID residentBId = userIdFor(residentB);
		UUID assigneeAId = userIdFor(assigneeA);
		UUID assigneeBId = userIdFor(assigneeB);
		UUID officerAId = userIdFor(officerA);
		UUID officerBId = userIdFor(officerB);

		jdbcTemplate.update(
			"INSERT INTO scope_probe_item (id, resident_id, assignee_id, owner_officer_id, title) VALUES (?, ?, ?, ?, ?)",
			itemOwnedByA, residentAId, assigneeAId, officerAId, "Item-A"
		);
		jdbcTemplate.update(
			"INSERT INTO scope_probe_item (id, resident_id, assignee_id, owner_officer_id, title) VALUES (?, ?, ?, ?, ?)",
			itemOwnedByB, residentBId, assigneeBId, officerBId, "Item-B"
		);
	}

	@Test
	void residentSeesOnlyOwnRowsAndGets404ForForeignId() throws Exception {
		performScopedGet("/api/v1/resident/__test-scope/items", residentA)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(itemOwnedByA.toString()));

		performScopedGet("/api/v1/resident/__test-scope/items/" + itemOwnedByA, residentA)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("Item-A"));

		assertOutOfScopeGetReturns404("/api/v1/resident/__test-scope/items/" + itemOwnedByB, residentA);
	}

	@Test
	void assigneeSeesOnlyOwnRowsAndGets404ForForeignId() throws Exception {
		performScopedGet("/api/v1/assignee/__test-scope/items", assigneeA)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(itemOwnedByA.toString()));

		assertOutOfScopeGetReturns404("/api/v1/assignee/__test-scope/items/" + itemOwnedByB, assigneeA);
	}

	@Test
	void officerSeesOnlyOwnedRowsWhileLeaderAndAdminSeeAll() throws Exception {
		performScopedGet("/api/v1/officer/__test-scope/items", officerA)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(itemOwnedByA.toString()));

		assertOutOfScopeGetReturns404("/api/v1/officer/__test-scope/items/" + itemOwnedByB, officerA);

		performScopedGet("/api/v1/officer/__test-scope/items", leader)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)));
		performScopedGet("/api/v1/officer/__test-scope/items/" + itemOwnedByB, leader)
			.andExpect(status().isOk());

		performScopedGet("/api/v1/admin/__test-scope/items", admin)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)));
		performScopedGet("/api/v1/admin/__test-scope/items/" + itemOwnedByA, admin)
			.andExpect(status().isOk());
	}

	private UUID userIdFor(CreatedSession session) {
		return jdbcTemplate.queryForObject(
			"SELECT user_id FROM session WHERE id = ?", UUID.class, session.sessionId());
	}
}
