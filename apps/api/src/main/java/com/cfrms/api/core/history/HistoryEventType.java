package com.cfrms.api.core.history;

/**
 * Domain history event types. Later epics extend this catalog alongside typed
 * {@link HistoryEventPayload} records (AD-9).
 */
public enum HistoryEventType {
	GROUP_CREATED,
	GROUP_STATE_CHANGED,
	CONFIG_SEEDED,
	ACCOUNT_ACTION,
	ACCOUNT_CREATED,
	ACCOUNT_UPDATED,
	INITIAL_ADMIN_CREATED,
	UNIT_CONFIG_CHANGED,
	DOMAIN_CONFIG_CHANGED,
	CATEGORY_CONFIG_CHANGED,
	SETTING_CONFIG_CHANGED
}
