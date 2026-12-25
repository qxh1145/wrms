package com.cfrms.api.core.history;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Domain history event types. Later epics extend this catalog alongside typed
 * {@link HistoryEventPayload} records (AD-9).
 */
@Schema(name = "HistoryEventType", description = "Domain history event type")
public enum HistoryEventType {
	GROUP_CREATED,
	GROUP_STATE_CHANGED,
	CONFIG_SEEDED,
	ACCOUNT_ACTION,
	ACCOUNT_CREATED,
	ACCOUNT_UPDATED,
	ACCOUNT_LOCKED,
	ACCOUNT_UNLOCKED,
	ACCOUNT_PASSWORD_RESET,
	ACCOUNT_PROFILE_UPDATED,
	INITIAL_ADMIN_CREATED,
	UNIT_CONFIG_CHANGED,
	DOMAIN_CONFIG_CHANGED,
	CATEGORY_CONFIG_CHANGED,
	SETTING_CONFIG_CHANGED
}
