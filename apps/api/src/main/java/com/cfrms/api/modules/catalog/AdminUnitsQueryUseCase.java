package com.cfrms.api.modules.catalog;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Queries processing-unit management data and assignment options.
 */
@Service
public class AdminUnitsQueryUseCase {

	private final UnitRepository unitRepository;
	private final JdbcClient jdbcClient;

	AdminUnitsQueryUseCase(UnitRepository unitRepository, JdbcClient jdbcClient) {
		this.unitRepository = unitRepository;
		this.jdbcClient = jdbcClient;
	}

	@Transactional(readOnly = true)
	public AdminUnitsManagementResponse listAllUnits() {
		List<AdminUnitManagementItem> items = jdbcClient.sql("""
			SELECT u.id, u.code, u.name, u.unit_type, u.mode, u.hidden_at,
			       COUNT(a.id) AS assignee_count,
			       COUNT(a.id) FILTER (WHERE a.locked_at IS NULL) AS unlocked_assignee_count
			FROM unit u
			LEFT JOIN "user" a ON a.unit_id = u.id AND a.role = 'TASK_ASSIGNEE'
			GROUP BY u.id
			ORDER BY u.name, u.code
			""")
			.query((rs, rowNum) -> {
				Timestamp hiddenAt = rs.getTimestamp("hidden_at");
				return new AdminUnitManagementItem(
					rs.getObject("id", UUID.class),
					rs.getString("code"),
					rs.getString("name"),
					UnitType.valueOf(rs.getString("unit_type")),
					UnitMode.valueOf(rs.getString("mode")),
					hiddenAt == null ? null : hiddenAt.toInstant(),
					rs.getLong("assignee_count"),
					rs.getLong("unlocked_assignee_count")
				);
			})
			.list();
		return new AdminUnitsManagementResponse(items);
	}

	@Transactional(readOnly = true)
	public AdminUnitsResponse listActiveInSystemUnits() {
		List<AdminUnitOptionResponse> items = unitRepository
			.findAllByHiddenAtIsNullAndModeOrderByNameAsc(UnitMode.IN_SYSTEM)
			.stream()
			.map(unit -> new AdminUnitOptionResponse(
				unit.getId(),
				unit.getCode(),
				unit.getName(),
				unit.getUnitType(),
				unit.getMode()
			))
			.toList();
		return new AdminUnitsResponse(items);
	}

	@Transactional(readOnly = true)
	public AdminUnitDetailsResponse getUnit(UUID id) {
		UnitEntity unit = unitRepository.findById(id)
			.orElseThrow(UnitNotFoundException::new);
		List<AdminUnitMemberResponse> assignees = jdbcClient.sql("""
			SELECT full_name, username, locked_at IS NOT NULL AS locked
			FROM "user"
			WHERE unit_id = :unitId AND role = 'TASK_ASSIGNEE'
			ORDER BY full_name, username
			""")
			.param("unitId", id)
			.query((rs, rowNum) -> new AdminUnitMemberResponse(
				rs.getString("full_name"),
				rs.getString("username"),
				rs.getBoolean("locked")
			))
			.list();
		return new AdminUnitDetailsResponse(
			unit.getId(),
			unit.getCode(),
			unit.getName(),
			unit.getUnitType(),
			unit.getMode(),
			unit.getHiddenAt(),
			assignees
		);
	}
}
