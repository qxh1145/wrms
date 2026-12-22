package com.cfrms.api.core.notification;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.scope.RowScope;
import com.cfrms.api.core.scope.ScopePredicate;

/**
 * The three audience prefixes permitted to receive and read notifications (AD-2 rule 2,
 * AD-10 rule 7, Story 9.1). {@code ADMIN} and {@code WARD_LEADER} are intentionally excluded.
 */
public enum NotificationPrefix {

	RESIDENT("/resident", Role.RESIDENT),
	ASSIGNEE("/assignee", Role.TASK_ASSIGNEE),
	OFFICER("/officer", Role.WARD_OFFICER);

	private static final Pattern SAFE_COLUMN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)?$");

	private final String path;
	private final Role role;

	NotificationPrefix(String path, Role role) {
		this.path = path;
		this.role = role;
	}

	public String path() {
		return path;
	}

	public Role role() {
		return role;
	}

	/**
	 * Resolves the notification prefix for a role, returning empty for {@code ADMIN} and
	 * {@code WARD_LEADER} who have no notification inbox (AD-10 rule 7).
	 */
	public static Optional<NotificationPrefix> fromRole(Role role) {
		if (role == null) {
			return Optional.empty();
		}
		for (NotificationPrefix candidate : values()) {
			if (candidate.role == role) {
				return Optional.of(candidate);
			}
		}
		return Optional.empty();
	}

	/**
	 * Ensures the caller matches this prefix's exact notification recipient role.
	 * Rejects {@code ADMIN} on all prefixes and rejects {@code WARD_LEADER} on {@code /officer}.
	 */
	public void assertMatches(AuthenticatedActor actor) {
		if (actor == null || actor.userId() == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		if (actor.role() != this.role) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
	}

	/**
	 * Builds a parameterized row-scope predicate restricting notification rows to the caller's
	 * {@code recipient_id} after enforcing {@link #assertMatches(AuthenticatedActor)} (AD-2 rule 5).
	 */
	public ScopePredicate recipientScope(AuthenticatedActor actor, String recipientColumn) {
		assertMatches(actor);
		String safeColumn = requireSafeColumn(recipientColumn);
		return new ScopePredicate(
			safeColumn + " = :" + RowScope.ACTOR_ID_PARAM,
			Map.of(RowScope.ACTOR_ID_PARAM, actor.userId())
		);
	}

	private static String requireSafeColumn(String column) {
		if (column == null || !SAFE_COLUMN.matcher(column).matches()) {
			throw new IllegalArgumentException("Invalid SQL column identifier: " + column);
		}
		return column;
	}
}
