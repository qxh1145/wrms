package com.cfrms.api.core.scope;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Helper for module read queries using {@link ScopePredicate}. Translates out-of-scope or
 * missing IDs to 404 {@link ApiErrorCode#NOT_FOUND} so callers cannot probe foreign rows
 * (AD-2 rule 5).
 */
@Component
public class ScopedJdbcReader {

	private final JdbcClient jdbcClient;

	public ScopedJdbcReader(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public <T> List<T> queryList(String sql, ScopePredicate scope, Map<String, Object> extraParams,
			RowMapper<T> rowMapper) {
		Map<String, Object> allParams = new LinkedHashMap<>(scope.params());
		if (extraParams != null) {
			allParams.putAll(extraParams);
		}
		return jdbcClient.sql(sql)
			.params(allParams)
			.query(rowMapper)
			.list();
	}

	public <T> T queryByIdOrNotFound(String sql, UUID id, ScopePredicate scope, RowMapper<T> rowMapper) {
		Map<String, Object> allParams = new LinkedHashMap<>(scope.params());
		allParams.put("id", id);
		return jdbcClient.sql(sql)
			.params(allParams)
			.query(rowMapper)
			.optional()
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
	}
}
