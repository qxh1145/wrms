package com.cfrms.api.core.scope;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Test-only controller demonstrating how feature modules compose {@link RowScope} and
 * {@link ScopedJdbcReader} on a test-only table before business tables exist.
 */
@Hidden
@Profile("test")
@RestController
public class ScopeProbeControllers {

	private static final RowMapper<ScopeItemDto> ITEM_MAPPER = (rs, rowNum) -> new ScopeItemDto(
		rs.getObject("id", UUID.class),
		rs.getString("title")
	);

	private final ScopedJdbcReader scopedJdbcReader;

	public ScopeProbeControllers(ScopedJdbcReader scopedJdbcReader) {
		this.scopedJdbcReader = scopedJdbcReader;
	}

	@GetMapping("/api/v1/resident/__test-scope/items")
	public List<ScopeItemDto> listForResident(@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forResident(actor, "resident_id");
		return listWithScope(scope);
	}

	@GetMapping("/api/v1/resident/__test-scope/items/{id}")
	public ScopeItemDto getForResident(@PathVariable("id") UUID id,
			@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forResident(actor, "resident_id");
		return getWithScope(id, scope);
	}

	@GetMapping("/api/v1/assignee/__test-scope/items")
	public List<ScopeItemDto> listForAssignee(@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forAssignee(actor, "assignee_id");
		return listWithScope(scope);
	}

	@GetMapping("/api/v1/assignee/__test-scope/items/{id}")
	public ScopeItemDto getForAssignee(@PathVariable("id") UUID id,
			@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forAssignee(actor, "assignee_id");
		return getWithScope(id, scope);
	}

	@GetMapping("/api/v1/officer/__test-scope/items")
	public List<ScopeItemDto> listForOfficer(@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forOfficer(actor, "owner_officer_id");
		return listWithScope(scope);
	}

	@GetMapping("/api/v1/officer/__test-scope/items/{id}")
	public ScopeItemDto getForOfficer(@PathVariable("id") UUID id,
			@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forOfficer(actor, "owner_officer_id");
		return getWithScope(id, scope);
	}

	@GetMapping("/api/v1/admin/__test-scope/items")
	public List<ScopeItemDto> listForAdmin(@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forAdmin(actor);
		return listWithScope(scope);
	}

	@GetMapping("/api/v1/admin/__test-scope/items/{id}")
	public ScopeItemDto getForAdmin(@PathVariable("id") UUID id,
			@AuthenticationPrincipal AuthenticatedActor actor) {
		ScopePredicate scope = RowScope.forAdmin(actor);
		return getWithScope(id, scope);
	}

	private List<ScopeItemDto> listWithScope(ScopePredicate scope) {
		String sql = "SELECT id, title FROM scope_probe_item WHERE " + scope.sql() + " ORDER BY title ASC";
		return scopedJdbcReader.queryList(sql, scope, Map.of(), ITEM_MAPPER);
	}

	private ScopeItemDto getWithScope(UUID id, ScopePredicate scope) {
		String sql = "SELECT id, title FROM scope_probe_item WHERE id = :id AND (" + scope.sql() + ")";
		return scopedJdbcReader.queryByIdOrNotFound(sql, id, scope, ITEM_MAPPER);
	}

	public record ScopeItemDto(UUID id, String title) {
	}
}
