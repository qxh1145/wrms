package com.cfrms.api.core.db;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Test-only endpoints for Phase 5 read-only transaction proofs.
 */
@Profile("test")
@Hidden
@RestController
public class ReadOnlyProbeControllers {

	private final ReadOnlyProbeSupport support;

	public ReadOnlyProbeControllers(ReadOnlyProbeSupport support) {
		this.support = support;
	}

	@RequestMapping(path = "/api/v1/__test/readonly/status", method = { RequestMethod.GET, RequestMethod.HEAD })
	public Map<String, Object> status(HttpServletRequest request) {
		support.selectOne();
		Map<String, Object> body = statusBody(request);
		// HEAD suppresses the body; expose TX state on the request for assertions.
		request.setAttribute("probe.transactionReadOnly", body.get("transactionReadOnly"));
		request.setAttribute("probe.filterActive", body.get("filterActive"));
		return body;
	}

	@RequestMapping(path = "/api/v1/__test/readonly/write", method = { RequestMethod.GET, RequestMethod.HEAD })
	public Map<String, Object> write(HttpServletRequest request) {
		try {
			support.insertRow("from-" + request.getMethod().toLowerCase());
		}
		catch (RuntimeException ex) {
			support.captureSqlState(ex);
			throw ex;
		}
		return Map.of("written", true);
	}

	@GetMapping("/api/v1/__test/readonly/write-required")
	public Map<String, Object> writeRequired() {
		support.insertInRequiredTransaction("from-required");
		return Map.of("written", true);
	}

	@PostMapping(path = "/api/v1/__test/readonly/write", consumes = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> postWrite() {
		String readOnly = support.showTransactionReadOnly();
		long backendPid = support.backendPid();
		support.insertInWritableTransaction("from-post");
		return Map.of(
			"transactionReadOnly", readOnly,
			"backendPid", backendPid,
			"count", support.countRows());
	}

	@GetMapping("/api/v1/files/__test/{id}")
	public Map<String, Object> filesProbe(@PathVariable("id") String id, HttpServletRequest request) {
		return statusBody(request);
	}

	@GetMapping("/api/v1/health-report")
	public Map<String, Object> healthReport(HttpServletRequest request) {
		return statusBody(request);
	}

	@GetMapping("/api/v1/__test/files-extra")
	public Map<String, Object> filesExtra(HttpServletRequest request) {
		return statusBody(request);
	}

	@GetMapping("/api/v1/__test/readonly/boom")
	public Map<String, Object> boom() {
		support.insertRow("boom");
		return Map.of("written", true);
	}

	private Map<String, Object> statusBody(HttpServletRequest request) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("filterActive", Boolean.TRUE.equals(request.getAttribute(ReadOnlyTransactionFilter.ACTIVE_ATTRIBUTE)));
		body.put("transactionReadOnly", support.showTransactionReadOnly());
		body.put("backendPid", support.backendPid());
		body.put("count", support.countRows());
		return body;
	}
}
