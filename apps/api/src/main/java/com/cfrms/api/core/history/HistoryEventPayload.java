package com.cfrms.api.core.history;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Sealed typed Java payloads for {@code history_event} (AD-9 rule 2 &amp; rule 4).
 * Callers never pass raw JSON; payloads contain only IDs, codes, counts, and status values.
 */
public sealed interface HistoryEventPayload permits
	HistoryEventPayload.GroupCreatedPayload,
	HistoryEventPayload.GroupStateChangedPayload,
	HistoryEventPayload.ConfigSeededPayload,
	HistoryEventPayload.AccountActionPayload,
	HistoryEventPayload.AccountCreatedPayload,
	HistoryEventPayload.AccountUpdatedPayload,
	HistoryEventPayload.AccountLockedPayload,
	HistoryEventPayload.AccountUnlockedPayload,
	HistoryEventPayload.AccountPasswordResetPayload,
	HistoryEventPayload.AccountProfileUpdatedPayload,
	HistoryEventPayload.InitialAdminCreatedPayload,
	HistoryEventPayload.UnitConfigChangedPayload,
	HistoryEventPayload.DomainConfigChangedPayload,
	HistoryEventPayload.CategoryConfigChangedPayload,
	HistoryEventPayload.SettingConfigChangedPayload {

	HistoryEventType eventType();

	record GroupCreatedPayload(
		UUID reportGroupId,
		List<UUID> affectedReportIds,
		String initialStatus
	) implements HistoryEventPayload {

		public GroupCreatedPayload {
			Objects.requireNonNull(reportGroupId, "reportGroupId");
			affectedReportIds = affectedReportIds == null ? List.of() : List.copyOf(affectedReportIds);
			Objects.requireNonNull(initialStatus, "initialStatus");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.GROUP_CREATED;
		}
	}

	record GroupStateChangedPayload(
		UUID reportGroupId,
		List<UUID> affectedReportIds,
		String fromStatus,
		String toStatus
	) implements HistoryEventPayload {

		public GroupStateChangedPayload {
			Objects.requireNonNull(reportGroupId, "reportGroupId");
			affectedReportIds = affectedReportIds == null ? List.of() : List.copyOf(affectedReportIds);
			Objects.requireNonNull(fromStatus, "fromStatus");
			Objects.requireNonNull(toStatus, "toStatus");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.GROUP_STATE_CHANGED;
		}
	}

	record ConfigSeededPayload(int insertedCount) implements HistoryEventPayload {

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.CONFIG_SEEDED;
		}
	}

	record AccountActionPayload(UUID targetUserId, String actionCode) implements HistoryEventPayload {

		public AccountActionPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			Objects.requireNonNull(actionCode, "actionCode");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_ACTION;
		}
	}

	record AccountCreatedPayload(
		UUID targetUserId,
		String username,
		String role,
		UUID unitId,
		String position,
		boolean mustChangePassword
	) implements HistoryEventPayload {

		public AccountCreatedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			Objects.requireNonNull(username, "username");
			Objects.requireNonNull(role, "role");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_CREATED;
		}
	}

	record AccountUpdatedPayload(
		UUID targetUserId,
		String previousFullName,
		String newFullName,
		UUID previousUnitId,
		UUID newUnitId,
		String previousPosition,
		String newPosition
	) implements HistoryEventPayload {

		public AccountUpdatedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			Objects.requireNonNull(newFullName, "newFullName");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_UPDATED;
		}
	}

	record AccountLockedPayload(
		UUID targetUserId,
		Instant lockedAt
	) implements HistoryEventPayload {

		public AccountLockedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			Objects.requireNonNull(lockedAt, "lockedAt");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_LOCKED;
		}
	}

	record AccountUnlockedPayload(
		UUID targetUserId
	) implements HistoryEventPayload {

		public AccountUnlockedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_UNLOCKED;
		}
	}

	record AccountPasswordResetPayload(
		UUID targetUserId,
		boolean mustChangePassword
	) implements HistoryEventPayload {

		public AccountPasswordResetPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_PASSWORD_RESET;
		}
	}

	/**
	 * Records which profile field names changed on self-service update without storing raw PII.
	 */
	record AccountProfileUpdatedPayload(
		UUID targetUserId,
		List<String> changedFields
	) implements HistoryEventPayload {

		public AccountProfileUpdatedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			changedFields = changedFields == null ? List.of() : List.copyOf(changedFields);
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.ACCOUNT_PROFILE_UPDATED;
		}
	}

	record InitialAdminCreatedPayload(
		UUID targetUserId,
		String username,
		String role,
		boolean mustChangePassword
	) implements HistoryEventPayload {

		public InitialAdminCreatedPayload {
			Objects.requireNonNull(targetUserId, "targetUserId");
			Objects.requireNonNull(username, "username");
			Objects.requireNonNull(role, "role");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.INITIAL_ADMIN_CREATED;
		}
	}

	record UnitConfigChangedPayload(UUID unitId, String action) implements HistoryEventPayload {

		public UnitConfigChangedPayload {
			Objects.requireNonNull(unitId, "unitId");
			Objects.requireNonNull(action, "action");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.UNIT_CONFIG_CHANGED;
		}
	}

	record DomainConfigChangedPayload(UUID domainId, String action) implements HistoryEventPayload {

		public DomainConfigChangedPayload {
			Objects.requireNonNull(domainId, "domainId");
			Objects.requireNonNull(action, "action");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.DOMAIN_CONFIG_CHANGED;
		}
	}

	record CategoryConfigChangedPayload(UUID categoryId, UUID domainId, String action) implements HistoryEventPayload {

		public CategoryConfigChangedPayload {
			Objects.requireNonNull(categoryId, "categoryId");
			Objects.requireNonNull(domainId, "domainId");
			Objects.requireNonNull(action, "action");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.CATEGORY_CONFIG_CHANGED;
		}
	}

	record SettingConfigChangedPayload(
		String key,
		String oldValue,
		String newValue,
		Integer consentVersion
	) implements HistoryEventPayload {

		public SettingConfigChangedPayload {
			Objects.requireNonNull(key, "key");
			Objects.requireNonNull(oldValue, "oldValue");
			Objects.requireNonNull(newValue, "newValue");
		}

		@Override
		public HistoryEventType eventType() {
			return HistoryEventType.SETTING_CONFIG_CHANGED;
		}
	}
}
