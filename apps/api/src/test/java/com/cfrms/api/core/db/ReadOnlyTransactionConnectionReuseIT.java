package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;
import com.jayway.jsonpath.JsonPath;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Proves that after a protected GET (and after a rejected GET write), the same physical
 * PostgreSQL backend connection is returned to the pool without remaining read-only.
 * Uses Hikari {@code maximum-pool-size=1} only in this test context — production pool size
 * is unchanged.
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	TestProbeSecurityConfiguration.class,
	ReadOnlyProbeControllers.class,
	ReadOnlyProbeSupport.class
})
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
	"spring.datasource.hikari.maximum-pool-size=1",
	"spring.datasource.hikari.minimum-idle=1"
})
@Sql(scripts = "/db/test/readonly_probe_schema.sql")
class ReadOnlyTransactionConnectionReuseIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ReadOnlyProbeSupport support;

	@Autowired
	private DataSource dataSource;

	@BeforeEach
	void cleanProbeTable() {
		jdbcTemplate.update("DELETE FROM readonly_probe");
	}

	@Test
	void poolSizeIsOneForThisTestContextOnly() {
		assertThat(dataSource).isInstanceOf(HikariDataSource.class);
		assertThat(((HikariDataSource) dataSource).getMaximumPoolSize()).isEqualTo(1);
	}

	@Test
	void sameBackendConnectionIsWritableAfterProtectedGet() throws Exception {
		MvcResult getResult = mockMvc.perform(get("/api/v1/__test/readonly/status").with(user("tester")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("on"))
			.andExpect(jsonPath("$.backendPid").isNumber())
			.andReturn();

		long getPid = readBackendPid(getResult);

		MvcResult postResult = mockMvc.perform(post("/api/v1/__test/readonly/write")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("off"))
			.andExpect(jsonPath("$.count").value(1))
			.andExpect(jsonPath("$.backendPid").isNumber())
			.andReturn();

		long postPid = readBackendPid(postResult);
		assertThat(postPid).isEqualTo(getPid);
		assertThat(support.showTransactionReadOnly()).isEqualToIgnoringCase("off");
		assertThat(support.countRows()).isEqualTo(1);
		assertThat(support.backendPid()).isEqualTo(getPid);
	}

	@Test
	void sameBackendConnectionIsWritableAfterRejectedGetWrite() throws Exception {
		MvcResult getWrite = mockMvc.perform(get("/api/v1/__test/readonly/write").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andReturn();

		assertThat(ReadOnlyProbeSupport.extractSqlState(getWrite.getResolvedException())).isEqualTo("25006");
		assertThat(support.countRows()).isZero();

		long pidAfterReject = support.backendPid();

		MvcResult postResult = mockMvc.perform(post("/api/v1/__test/readonly/write")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.transactionReadOnly").value("off"))
			.andExpect(jsonPath("$.count").value(1))
			.andReturn();

		assertThat(readBackendPid(postResult)).isEqualTo(pidAfterReject);
		assertThat(support.countRows()).isEqualTo(1);
		assertThat(support.showTransactionReadOnly()).isEqualToIgnoringCase("off");
	}

	private static long readBackendPid(MvcResult result) throws Exception {
		Object value = JsonPath.read(result.getResponse().getContentAsString(), "$.backendPid");
		return ((Number) value).longValue();
	}
}
