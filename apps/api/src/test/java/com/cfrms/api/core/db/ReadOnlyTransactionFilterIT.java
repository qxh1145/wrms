package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.ErrorProbeControllers;
import com.cfrms.api.core.json.JsonProbeControllers;
import com.cfrms.api.core.health.AiHealthProbe;

@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	TestProbeSecurityConfiguration.class,
	ReadOnlyProbeControllers.class,
	ReadOnlyProbeSupport.class,
	ErrorProbeControllers.class,
	JsonProbeControllers.class
})
@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/db/test/readonly_probe_schema.sql")
class ReadOnlyTransactionFilterIT {

	@MockitoBean
	private AiHealthProbe aiHealthProbe;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ReadOnlyProbeSupport support;

	@BeforeEach
	void cleanProbeTable() {
		jdbcTemplate.update("DELETE FROM readonly_probe");
		when(aiHealthProbe.isAvailable()).thenReturn(true);
	}

	@Test
	void getHandlerRunsInsidePostgresReadOnlyTransaction() throws Exception {
		mockMvc.perform(get("/api/v1/__test/readonly/status").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.filterActive").value(true))
			.andExpect(jsonPath("$.transactionReadOnly").value("on"));
	}

	@Test
	void headHandlerRunsInsidePostgresReadOnlyTransaction() throws Exception {
		mockMvc.perform(head("/api/v1/__test/readonly/status").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(request().attribute(ReadOnlyTransactionFilter.ACTIVE_ATTRIBUTE, true))
			.andExpect(request().attribute("probe.filterActive", true))
			.andExpect(request().attribute("probe.transactionReadOnly", "on"));
	}

	@Test
	void postgresRejectsGetWriteWithSqlState25006AndLeavesTableUnchanged() throws Exception {
		assertThat(support.countRows()).isZero();

		MvcResult result = mockMvc.perform(get("/api/v1/__test/readonly/write").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR))
			.andExpect(jsonPath("$.trace").doesNotExist())
			.andExpect(content().string(not(containsString("INSERT"))))
			.andExpect(content().string(not(containsString("25006"))))
			.andReturn();

		assertThat(ReadOnlyProbeSupport.extractSqlState(result.getResolvedException())).isEqualTo("25006");
		assertThat(support.countRows()).isZero();
	}

	@Test
	void postgresRejectsHeadWriteWithSqlState25006AndLeavesTableUnchanged() throws Exception {
		assertThat(support.countRows()).isZero();

		MvcResult result = mockMvc.perform(head("/api/v1/__test/readonly/write").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andReturn();

		assertThat(ReadOnlyProbeSupport.extractSqlState(result.getResolvedException())).isEqualTo("25006");
		assertThat(support.countRows()).isZero();
	}

	@Test
	void normalPostWriteSucceedsOutsideReadOnlyFilter() throws Exception {
		mockMvc.perform(post("/api/v1/__test/readonly/write")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("off"))
			.andExpect(jsonPath("$.count").value(1));

		assertThat(support.countRows()).isEqualTo(1);
		assertThat(support.showTransactionReadOnly()).isEqualToIgnoringCase("off");
	}

	@Test
	void healthEndpointIsExcludedFromReadOnlyWrapper() throws Exception {
		mockMvc.perform(get("/api/v1/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.db").value("UP"))
			.andExpect(request().attribute(ReadOnlyTransactionFilter.ACTIVE_ATTRIBUTE, (Object) null));
	}

	@Test
	void filesRouteIsExcludedFromReadOnlyWrapper() throws Exception {
		mockMvc.perform(get("/api/v1/files/__test/test-id").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.filterActive").value(false))
			.andExpect(jsonPath("$.transactionReadOnly").value("off"));
	}

	@Test
	void similarPathsAreNotExcluded() throws Exception {
		mockMvc.perform(get("/api/v1/health-report").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.filterActive").value(true))
			.andExpect(jsonPath("$.transactionReadOnly").value("on"));

		mockMvc.perform(get("/api/v1/__test/files-extra").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.filterActive").value(true))
			.andExpect(jsonPath("$.transactionReadOnly").value("on"));
	}

	@Test
	void downstreamRequiredTransactionalWriteStillRejected() throws Exception {
		assertThat(support.countRows()).isZero();

		MvcResult result = mockMvc.perform(get("/api/v1/__test/readonly/write-required").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andReturn();

		assertThat(ReadOnlyProbeSupport.extractSqlState(result.getResolvedException())).isEqualTo("25006");
		assertThat(support.countRows()).isZero();
	}

	@Test
	void connectionReturnedToPoolIsWritableAgain() throws Exception {
		mockMvc.perform(get("/api/v1/__test/readonly/status").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("on"));

		mockMvc.perform(get("/api/v1/__test/readonly/write").with(user("tester")))
			.andExpect(status().isInternalServerError());

		assertThat(support.countRows()).isZero();

		mockMvc.perform(post("/api/v1/__test/readonly/write")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("off"))
			.andExpect(jsonPath("$.count").value(1));

		assertThat(support.showTransactionReadOnly()).isEqualToIgnoringCase("off");
		assertThat(support.countRows()).isEqualTo(1);
	}

	@Test
	void protectedWriteFailureKeepsApiErrorContract() throws Exception {
		mockMvc.perform(get("/api/v1/__test/readonly/boom").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR))
			.andExpect(jsonPath("$.fields").value(org.hamcrest.Matchers.nullValue()))
			.andExpect(jsonPath("$.timestamp").doesNotExist())
			.andExpect(jsonPath("$.path").doesNotExist())
			.andExpect(jsonPath("$.error").doesNotExist())
			.andExpect(jsonPath("$.title").doesNotExist())
			.andExpect(content().string(not(containsString("readonly_probe"))))
			.andExpect(content().string(not(containsString("SQL"))));
	}
}
