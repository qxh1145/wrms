package com.cfrms.api.core.health;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointUnavailableIT {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DatabaseHealthProbe databaseHealthProbe;

	@Test
	void healthReturnsServiceUnavailableWhenDatabaseProbeFails() throws Exception {
		when(databaseHealthProbe.isAvailable()).thenReturn(false);

		mockMvc.perform(get("/api/v1/health"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.status").value("DOWN"))
			.andExpect(jsonPath("$.db").value("DOWN"))
			.andExpect(jsonPath("$.jdbcUrl").doesNotExist())
			.andExpect(jsonPath("$.exception").doesNotExist())
			.andExpect(jsonPath("$.trace").doesNotExist());
	}
}
