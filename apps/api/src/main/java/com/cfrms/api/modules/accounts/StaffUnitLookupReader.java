package com.cfrms.api.modules.accounts;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Read-only JDBC lookup of processing units from {@code modules/accounts} without importing
 * {@code modules/catalog} entities or repositories (AD-27 module isolation).
 */
@Component
class StaffUnitLookupReader {

	private static final RowMapper<UnitInfo> UNIT_ROW_MAPPER = (rs, rowNum) -> new UnitInfo(
		rs.getObject("id", UUID.class),
		rs.getString("code"),
		rs.getString("name"),
		"IN_SYSTEM".equals(rs.getString("mode")),
		rs.getBoolean("hidden")
	);

	private final JdbcClient jdbcClient;

	StaffUnitLookupReader(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	Optional<UnitInfo> findById(UUID unitId) {
		if (unitId == null) {
			return Optional.empty();
		}
		return jdbcClient.sql("""
			SELECT id, code, name, mode, (hidden_at IS NOT NULL) AS hidden
			FROM unit
			WHERE id = :id
			""")
			.param("id", unitId)
			.query(UNIT_ROW_MAPPER)
			.optional();
	}

	Optional<UnitInfo> findByIdForShare(UUID unitId) {
		if (unitId == null) {
			return Optional.empty();
		}
		return jdbcClient.sql("""
			SELECT id, code, name, mode, (hidden_at IS NOT NULL) AS hidden
			FROM unit
			WHERE id = :id
			FOR SHARE
			""")
			.param("id", unitId)
			.query(UNIT_ROW_MAPPER)
			.optional();
	}

	Map<UUID, UnitInfo> findByIds(Collection<UUID> unitIds) {
		if (unitIds == null || unitIds.isEmpty()) {
			return Map.of();
		}
		List<UUID> distinctIds = unitIds.stream().distinct().toList();
		List<UnitInfo> rows = jdbcClient.sql("""
			SELECT id, code, name, mode, (hidden_at IS NOT NULL) AS hidden
			FROM unit
			WHERE id IN (:ids)
			""")
			.param("ids", distinctIds)
			.query(UNIT_ROW_MAPPER)
			.list();
		Map<UUID, UnitInfo> byId = new HashMap<>(rows.size());
		for (UnitInfo row : rows) {
			byId.put(row.id(), row);
		}
		return Map.copyOf(byId);
	}

	record UnitInfo(UUID id, String code, String name, boolean inSystem, boolean hidden) {
	}
}
