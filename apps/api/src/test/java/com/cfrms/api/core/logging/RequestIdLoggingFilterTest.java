package com.cfrms.api.core.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;

@ExtendWith(OutputCaptureExtension.class)
class RequestIdLoggingFilterTest {

	@Test
	void logsStatus500WhenUncaughtExceptionEscapesBeforeResponseStatusIsSet(CapturedOutput output) {
		RequestIdLoggingFilter filter = new RequestIdLoggingFilter();
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
		request.setQueryString("sig=should-never-log");
		request.addHeader(RequestIdLoggingFilter.REQUEST_ID_HEADER, "req-uncaught-err-1");
		MockHttpServletResponse response = new MockHttpServletResponse();

		FilterChain throwingChain = (req, res) -> {
			throw new IllegalStateException("boom");
		};

		assertThatThrownBy(() -> filter.doFilter(request, response, throwingChain))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("boom");

		assertThat(response.getHeader(RequestIdLoggingFilter.REQUEST_ID_HEADER)).isEqualTo("req-uncaught-err-1");
		assertThat(MDC.get(RequestIdLoggingFilter.MDC_REQUEST_ID_KEY)).isNull();
		assertThat(output.getOut()).contains("http_request method=POST path=/api/v1/auth/login status=500");
		assertThat(output.getOut()).doesNotContain("should-never-log");
	}
}
