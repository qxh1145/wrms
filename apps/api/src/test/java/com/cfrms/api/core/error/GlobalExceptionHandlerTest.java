package com.cfrms.api.core.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import tools.jackson.databind.json.JsonMapper;

class GlobalExceptionHandlerTest {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		var conversionService = new DefaultFormattingConversionService();
		conversionService.addConverter(String.class, ProbeId.class, value -> null);
		mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
			.setConversionService(conversionService)
			.setControllerAdvice(new GlobalExceptionHandler(new ApiErrorResponseWriter(JsonMapper.builder().build())))
			.build();
	}

	@Test
	void missingRequiredHeaderReturnsBadRequest() throws Exception {
		mockMvc.perform(get("/header"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

	@Test
	void uploadSizeExceptionReturnsContentTooLarge() throws Exception {
		mockMvc.perform(post("/upload"))
			.andExpect(status().is(413))
			.andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));

		mockMvc.perform(post("/upload-wrapped-size"))
			.andExpect(status().is(413))
			.andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));

		mockMvc.perform(post("/upload-malformed"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

	@Test
	void missingPathVariableAfterConversionReturnsBadRequest() throws Exception {
		mockMvc.perform(get("/converted/invalid"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

	@Test
	void mismatchedPathVariableDeclarationReturnsInternalServerError() throws Exception {
		mockMvc.perform(get("/mismatched/123"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INTERNAL_ERROR));
	}

	@Test
	void asyncTimeoutExceptionReturnsServiceUnavailable() throws Exception {
		MvcResult result = mockMvc.perform(get("/async"))
			.andExpect(request().asyncStarted())
			.andReturn();

		mockMvc.perform(asyncDispatch(result))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
	}

	private record ProbeId(String value) {
	}

	@RestController
	static class ProbeController {

		@GetMapping("/header")
		String header(@RequestHeader("X-Required") String header) {
			return header;
		}

		@PostMapping("/upload")
		void upload() {
			throw new MaxUploadSizeExceededException(1024);
		}

		@PostMapping("/upload-wrapped-size")
		void uploadWrappedSize() {
			throw new MultipartException("Wrapped size limit", new MaxUploadSizeExceededException(1024));
		}

		@PostMapping("/upload-malformed")
		void uploadMalformed() {
			throw new MultipartException("Malformed multipart boundary");
		}

		@GetMapping("/converted/{id}")
		String converted(@PathVariable("id") ProbeId id) {
			return id.value();
		}

		@GetMapping("/mismatched/{id}")
		String mismatched(@PathVariable("other") String other) {
			return other;
		}

		@GetMapping("/async")
		DeferredResult<String> async() {
			var result = new DeferredResult<String>();
			result.setErrorResult(new AsyncRequestTimeoutException());
			return result;
		}
	}
}