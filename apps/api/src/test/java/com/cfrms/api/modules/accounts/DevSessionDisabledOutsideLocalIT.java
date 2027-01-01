package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;

/**
 * Proves that {@code POST /api/v1/auth/dev-session} does not exist outside {@code local}
 * (Story 0.7 acceptance criterion & security requirement).
 */
@ActiveProfiles("demo")
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
	"cfrms.accounts.initial-admin.username=test-admin",
	"cfrms.accounts.initial-admin.password=test-only-bootstrap-fixture",
	"cfrms.deployment.source-url=https://github.com/cfrms/wrms",
	"cfrms.deployment.signing-secret=test-only-signing-secret",
	"cfrms.zalo.app-secret=test-only-zalo-app-secret",
	"cfrms.storage.root-dir=${java.io.tmpdir}/cfrms-dev-session-disabled-uploads",
	"cfrms.jobs.enabled=false"
})
@AutoConfigureMockMvc
class DevSessionDisabledOutsideLocalIT {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void devSessionControllerIsAbsentAndRouteReturns404OutsideLocal() throws Exception {
		assertThat(applicationContext.getBeansOfType(DevSessionController.class)).isEmpty();
		assertThat(applicationContext.getBeansOfType(DevSessionUseCase.class)).isEmpty();

		mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"ADMIN\"}"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}
}
