package com.cfrms.api.core.error;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.RequestDispatcher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, TestProbeSecurityConfiguration.class, ErrorProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class ApiErrorIT {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void businessExceptionReturnsMappedStatusAndApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/business").with(user("tester")))
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.code").value("CONFLICT"))
			.andExpect(jsonPath("$.message").value("Trạng thái không hợp lệ."))
			.andExpect(jsonPath("$.fields").value(nullValue()))
			.andExpect(jsonPath("$.timestamp").doesNotExist())
			.andExpect(jsonPath("$.path").doesNotExist())
			.andExpect(jsonPath("$.trace").doesNotExist());
	}

	@Test
	void validationFailureReturnsVietnameseFieldErrors() throws Exception {
		mockMvc.perform(post("/api/v1/__test/validate")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.VALIDATION_FAILED))
			.andExpect(jsonPath("$.fields[0].field").value("name"))
			.andExpect(jsonPath("$.fields[0].message").value("Tên không được để trống."))
			.andExpect(jsonPath("$.fields[0].rejectedValue").doesNotExist());
	}

	@Test
	void malformedJsonReturnsApiError() throws Exception {
		mockMvc.perform(post("/api/v1/__test/validate")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{not-json"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.MALFORMED_REQUEST))
			.andExpect(jsonPath("$.fields").value(nullValue()));
	}

	@Test
	void unexpectedExceptionReturnsGenericVietnameseMessage() throws Exception {
		mockMvc.perform(get("/api/v1/__test/boom").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR))
			.andExpect(content().string(org.hamcrest.Matchers.not(containsString("secret diagnostic detail"))))
			.andExpect(jsonPath("$.trace").doesNotExist())
			.andExpect(jsonPath("$.exception").doesNotExist());
	}

	@Test
	void unauthenticatedRequestReturnsApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/business"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.UNAUTHENTICATED))
			.andExpect(jsonPath("$.fields").value(nullValue()));
	}

	@Test
	void accessDeniedReturnsApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/denied").with(user("tester")))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.FORBIDDEN));
	}

	@Test
	void missingHandlerReturnsNotFoundApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/does-not-exist").with(user("tester")))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.NOT_FOUND))
			.andExpect(jsonPath("$.status").doesNotExist())
			.andExpect(jsonPath("$.error").doesNotExist())
			.andExpect(jsonPath("$.title").doesNotExist());
	}

	@Test
	void methodNotAllowedReturnsApiErrorAndAllowHeader() throws Exception {
		mockMvc.perform(post("/api/v1/__test/business")
				.with(user("tester"))
				.with(csrf()))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(header().string("Allow", containsString("GET")))
			.andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.METHOD_NOT_ALLOWED));
	}

	@Test
	void unsupportedMediaTypeReturnsApiErrorAndAcceptHeader() throws Exception {
		mockMvc.perform(post("/api/v1/__test/validate")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.TEXT_PLAIN)
				.content("name=x"))
			.andExpect(status().isUnsupportedMediaType())
			.andExpect(header().string("Accept", containsString("application/json")))
			.andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.UNSUPPORTED_MEDIA_TYPE));
	}

	@Test
	void defaultErrorPathReturnsApiErrorNotSpringDefaults() throws Exception {
		mockMvc.perform(get("/error"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR))
			.andExpect(jsonPath("$.timestamp").doesNotExist())
			.andExpect(jsonPath("$.path").doesNotExist())
			.andExpect(jsonPath("$.error").doesNotExist())
			.andExpect(jsonPath("$.title").doesNotExist())
			.andExpect(jsonPath("$.detail").doesNotExist());
	}

	@Test
	void servletErrorDispatchPreservesUnsupportedClientStatus() throws Exception {
		mockMvc.perform(get("/error")
				.requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 418)
				.requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/api/v1/__test/status/418"))
			.andExpect(status().isIAmATeapot())
			.andExpect(jsonPath("$.code").value("CLIENT_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.CLIENT_ERROR))
			.andExpect(jsonPath("$.timestamp").doesNotExist());
	}

	@Test
	void servletErrorDispatchPreservesConflictStatusAndMessage() throws Exception {
		mockMvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 409))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CONFLICT"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.CONFLICT));
	}

	@Test
	void servletErrorDispatchPreservesUpgradeAndRateLimitStatuses() throws Exception {
		mockMvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 426))
			.andExpect(status().isUpgradeRequired())
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.APP_VERSION_TOO_OLD));

		mockMvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 429))
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.TOO_MANY_REQUESTS));
	}

	@Test
	void responseStatusExceptionPreservesHttpStatus() throws Exception {
		mockMvc.perform(get("/api/v1/__test/status/418").with(user("tester")))
			.andExpect(status().isIAmATeapot())
			.andExpect(jsonPath("$.code").value("CLIENT_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.CLIENT_ERROR));
	}

	@Test
	void unmappedValidHttpErrorStatusIsPreserved() throws Exception {
		mockMvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 499))
			.andExpect(status().is(499))
			.andExpect(jsonPath("$.code").value("CLIENT_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.CLIENT_ERROR))
			.andExpect(jsonPath("$.timestamp").doesNotExist());

		mockMvc.perform(get("/api/v1/__test/status/499").with(user("tester")))
			.andExpect(status().is(499))
			.andExpect(jsonPath("$.code").value("CLIENT_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.CLIENT_ERROR));
	}

	@Test
	void returnValueValidationReturnsInternalErrorWithoutDetails() throws Exception {
		mockMvc.perform(get("/api/v1/__test/return-invalid").with(user("tester")))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR))
			.andExpect(jsonPath("$.fields").value(nullValue()))
			.andExpect(content().string(org.hamcrest.Matchers.not(containsString("Không được để trống"))))
			.andExpect(content().string(org.hamcrest.Matchers.not(containsString("name"))))
			.andExpect(jsonPath("$.trace").doesNotExist());
	}

	@Test
	void notAcceptableReturnsMappedApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/not-acceptable")
				.with(user("tester"))
				.accept(MediaType.APPLICATION_XML))
			.andExpect(status().isNotAcceptable())
			.andExpect(jsonPath("$.code").value("NOT_ACCEPTABLE"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.NOT_ACCEPTABLE));
	}

	@Test
	void defaultBeanValidationMessageIsVietnamese() throws Exception {
		mockMvc.perform(post("/api/v1/__test/validate-default")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("name"))
			.andExpect(jsonPath("$.fields[0].message").value("Không được để trống."))
			.andExpect(jsonPath("$.fields[0].rejectedValue").doesNotExist())
			.andExpect(content().string(org.hamcrest.Matchers.not(containsString("must not be blank"))));
	}

	@Test
	void parameterConstraintDefaultMessageIsVietnamese() throws Exception {
		mockMvc.perform(get("/api/v1/__test/constraint").param("q", " ").with(user("tester")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].message").value("Không được để trống."))
			.andExpect(jsonPath("$.fields[0].rejectedValue").doesNotExist());
	}

	@Test
	void missingRequestParameterReturnsValidationApiError() throws Exception {
		mockMvc.perform(get("/api/v1/__test/need-param").with(user("tester")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("q"));
	}
}
