package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@TestPropertySource(properties = "cfrms.auth.trusted-proxy-cidrs=127.0.0.1/32,::1/128,172.18.0.0/16")
@SpringBootTest
@AutoConfigureMockMvc
class LoginRateLimitIT {

	private static final String TEST_CREDENTIAL = "test-only-ratelimit-fixture";
	private static final String WRONG_CREDENTIAL = "test-only-wrong-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private LoginRateLimiter loginRateLimiter;

	@Autowired
	private SettingsService settingsService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JsonMapper jsonMapper;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
	}

	private String loginJson(String username, String credential) throws Exception {
		return jsonMapper.writeValueAsString(new LoginRequest(username, credential));
	}

	@Test
	void enforcesSettingThresholdPerResolvedForwardedIpAndIgnoresSpoofedHeaders() throws Exception {
		authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "ratelimit.proxy", "Cán bộ Proxy", TEST_CREDENTIAL, false
		);
		authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "ratelimit.spoofed", "Cán bộ Spoof", TEST_CREDENTIAL, false
		);
		authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "ratelimit.direct", "Cán bộ Direct", TEST_CREDENTIAL, false
		);
		String originalLimit = settingsService.getString(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE);

		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '2' WHERE key = ?",
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);

			// Trusted reverse proxy forwarding real client IP 203.0.113.50: 2 allowed, 3rd returns 429.
			for (int i = 0; i < 2; i++) {
				mockMvc.perform(post("/api/v1/auth/login")
						.with(req -> {
							req.setRemoteAddr("172.18.0.2");
							return req;
						})
						.header("X-Forwarded-For", "203.0.113.50")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginJson("ratelimit.proxy", WRONG_CREDENTIAL)))
					.andExpect(status().isUnauthorized());
			}
			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "203.0.113.50")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.proxy", TEST_CREDENTIAL)))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"))
				.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

			// Spoofed left-hand entries in X-Forwarded-For cannot bypass the bucket of the real appended IP.
			for (int i = 0; i < 2; i++) {
				String spoofedPrefix = "198.51.100." + (10 + i);
				mockMvc.perform(post("/api/v1/auth/login")
						.with(req -> {
							req.setRemoteAddr("172.18.0.2");
							return req;
						})
						.header("X-Forwarded-For", spoofedPrefix + ", 203.0.113.60")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginJson("ratelimit.spoofed", WRONG_CREDENTIAL)))
					.andExpect(status().isUnauthorized());
			}
			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "198.51.100.99, 203.0.113.60")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.spoofed", WRONG_CREDENTIAL)))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"))
				.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

			// Untrusted peer sending rotating X-Forwarded-For headers is throttled by its real remoteAddr.
			for (int i = 0; i < 2; i++) {
				String forgedHeader = "203.0.113." + (100 + i);
				mockMvc.perform(post("/api/v1/auth/login")
						.with(req -> {
							req.setRemoteAddr("198.51.100.77");
							return req;
						})
						.header("X-Forwarded-For", forgedHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginJson("ratelimit.direct", WRONG_CREDENTIAL)))
					.andExpect(status().isUnauthorized());
			}
			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("198.51.100.77");
						return req;
					})
					.header("X-Forwarded-For", "203.0.113.199")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.direct", TEST_CREDENTIAL)))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"))
				.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

			assertThat(authProbeSupport.countAllSessions()).isZero();
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalLimit,
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);
			loginRateLimiter.clear();
		}
	}

	@Test
	void groupsIpv6AddressesWithinSamePrefix64IntoSingleBucket() throws Exception {
		authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "ratelimit.ipv6", "Cán bộ IPv6", TEST_CREDENTIAL, false
		);
		String originalLimit = settingsService.getString(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE);

		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '2' WHERE key = ?",
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);

			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "2001:db8:1234:5678::1")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.ipv6", WRONG_CREDENTIAL)))
				.andExpect(status().isUnauthorized());

			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "2001:db8:1234:5678::2")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.ipv6", WRONG_CREDENTIAL)))
				.andExpect(status().isUnauthorized());

			// Third IPv6 address inside the same /64 shares the bucket and is rate-limited.
			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "2001:db8:1234:5678:dead:beef::3")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.ipv6", TEST_CREDENTIAL)))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));

			// Address in a different /64 is tracked separately and still allowed.
			mockMvc.perform(post("/api/v1/auth/login")
					.with(req -> {
						req.setRemoteAddr("172.18.0.2");
						return req;
					})
					.header("X-Forwarded-For", "2001:db8:1234:5679::1")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("ratelimit.ipv6", TEST_CREDENTIAL)))
				.andExpect(status().isOk());
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalLimit,
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);
			loginRateLimiter.clear();
		}
	}
}
