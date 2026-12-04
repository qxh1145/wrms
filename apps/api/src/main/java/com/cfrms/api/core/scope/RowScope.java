package com.cfrms.api.core.scope;

import java.util.Map;
import java.util.regex.Pattern;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Builds parameterized SQL predicates enforcing row-level visibility per API prefix and
 * caller role (AD-2 rules 5–9).
 */
public final class RowScope {

	public static final String ACTOR_ID_PARAM = "__scopeActorId";
	private static final Pattern SAFE_COLUMN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_.]*$");

	private RowScope() {
	}

	public static ScopePredicate forResident(AuthenticatedActor actor, String residentColumn) {
		requireRole(actor, Role.RESIDENT);
		String column = requireSafeColumn(residentColumn);
		return new ScopePredicate(column + " = :" + ACTOR_ID_PARAM, Map.of(ACTOR_ID_PARAM, actor.userId()));
	}

	public static ScopePredicate forAssignee(AuthenticatedActor actor, String assigneeColumn) {
		requireRole(actor, Role.TASK_ASSIGNEE);
		String column = requireSafeColumn(assigneeColumn);
		return new ScopePredicate(column + " = :" + ACTOR_ID_PARAM, Map.of(ACTOR_ID_PARAM, actor.userId()));
	}

	public static ScopePredicate forOfficer(AuthenticatedActor actor, String ownerOfficerColumn) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return switch (actor.role()) {
			case WARD_LEADER -> new ScopePredicate("1 = 1", Map.of());
			case WARD_OFFICER -> {
				String column = requireSafeColumn(ownerOfficerColumn);
				yield new ScopePredicate(column + " = :" + ACTOR_ID_PARAM, Map.of(ACTOR_ID_PARAM, actor.userId()));
			}
			default -> throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		};
	}

	public static ScopePredicate forAdmin(AuthenticatedActor actor) {
		requireRole(actor, Role.ADMIN);
		return new ScopePredicate("1 = 1", Map.of());
	}

	private static void requireRole(AuthenticatedActor actor, Role expectedRole) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		if (actor.role() != expectedRole) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
	}

	private static String requireSafeColumn(String column) {
		if (column == null || !SAFE_COLUMN.matcher(column).matches()) {
			throw new IllegalArgumentException("Invalid SQL column identifier: " + column);
		}
		return column;
	}
}
