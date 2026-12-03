package com.cfrms.api.core.health;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.when;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.db.ReadOnlyTransactionFilter;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointIT {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AiHealthProbe aiHealthProbe;

	@Test
	void anonymousHealthReturnsUpWhenPostgreSQLIsAvailable() throws Exception {
		when(aiHealthProbe.isAvailable()).thenReturn(true);
		mockMvc.perform(get("/api/v1/health"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.db").value("UP"))
			.andExpect(jsonPath("$.ai").value("UP"))
			.andExpect(jsonPath("$.jdbcUrl").doesNotExist())
			.andExpect(jsonPath("$.host").doesNotExist())
			.andExpect(jsonPath("$.message").doesNotExist())
			.andExpect(jsonPath("$.error").doesNotExist())
			.andExpect(request().attribute(ReadOnlyTransactionFilter.ACTIVE_ATTRIBUTE, (Object) null));
	}

	@Test
	void anonymousHeadHealthReturnsOkAndSkipsReadOnlyFilter() throws Exception {
		when(aiHealthProbe.isAvailable()).thenReturn(true);
		// Anonymous HEAD is permitted; read-only filter is excluded. MockMvc may still retain
		// the controller body for assertions; real HTTP clients suppress HEAD bodies.
		mockMvc.perform(head("/api/v1/health"))
			.andExpect(status().isOk())
			.andExpect(request().attribute(ReadOnlyTransactionFilter.ACTIVE_ATTRIBUTE, (Object) null));
	}

	@Test
	void healthDoesNotRequireClientVersionHeaders() throws Exception {
		when(aiHealthProbe.isAvailable()).thenReturn(true);
		mockMvc.perform(get("/api/v1/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.db").value("UP"));
	}
}
