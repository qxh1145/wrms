package com.cfrms.api.core.error;

import java.io.IOException;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.annotation.Validated;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/**
 * Test-only endpoints for ApiError coverage. Active solely under the {@code test} profile.
 */
@Profile("test")
@Hidden
@RestController
@RequestMapping("/api/v1/__test")
@Validated
public class ErrorProbeControllers {

	@PostMapping(path = "/validate", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void validate(@Valid @RequestBody ProbeRequest request) {
		// no-op
	}

	@PostMapping(path = "/validate-default", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void validateDefault(@Valid @RequestBody DefaultMessageProbeRequest request) {
		// no-op — relies on ValidationMessages.properties (no custom message)
	}

	@GetMapping("/constraint")
	public void constraint(@RequestParam @NotBlank String q) {
		// no-op — parameter constraint via @Validated
	}

	/**
	 * Triggers actual MVC return-value validation ({@link HandlerMethodValidationException}
	 * with {@code isForReturnValue() == true}).
	 */
	@GetMapping("/return-invalid")
	public @Valid ReturnProbe returnInvalid() {
		return new ReturnProbe("");
	}

	@GetMapping("/business")
	public void business() {
		throw new BusinessException(ApiErrorCode.CONFLICT, "Trạng thái không hợp lệ.");
	}

	@GetMapping("/boom")
	public void boom() {
		throw new IllegalStateException("secret diagnostic detail");
	}

	@GetMapping("/denied")
	public void denied() {
		throw new AccessDeniedException("not allowed");
	}

	@GetMapping("/need-param")
	public void needParam(@RequestParam("q") String q) {
		// no-op
	}

	@GetMapping("/status/418")
	public void teapot() {
		throw new ResponseStatusException(HttpStatus.I_AM_A_TEAPOT);
	}

	@GetMapping("/status/499")
	public void clientClosed() {
		throw new ResponseStatusException(HttpStatusCode.valueOf(499));
	}

	@GetMapping("/status/409")
	public void conflictStatus() {
		throw new ResponseStatusException(HttpStatus.CONFLICT);
	}

	@GetMapping("/status/426")
	public void upgradeRequired() {
		throw new ResponseStatusException(HttpStatus.UPGRADE_REQUIRED);
	}

	@GetMapping("/status/429")
	public void tooMany() {
		throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
	}

	@GetMapping("/send-error/499")
	public void sendError499(HttpServletResponse response) throws IOException {
		response.sendError(499);
	}

	@GetMapping(path = "/not-acceptable", produces = MediaType.APPLICATION_JSON_VALUE)
	public ProbeRequest notAcceptable() {
		return new ProbeRequest("x");
	}

	public record ProbeRequest(
			@NotBlank(message = "Tên không được để trống.") String name) {
	}

	public record DefaultMessageProbeRequest(
			@NotBlank String name) {
	}

	public record ReturnProbe(
			@NotBlank String name) {
	}
}
