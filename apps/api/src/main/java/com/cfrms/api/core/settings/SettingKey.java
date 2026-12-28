package com.cfrms.api.core.settings;

import java.util.Optional;

/**
 * Exhaustive compile-time catalog of allowed non-secret {@code setting} keys (AD-16 rule 1).
 * Startup fails if the database contains any key missing from this enum or any invalid value.
 */
public enum SettingKey {

	MIN_MOBILE_APP_VERSION("min_mobile_app_version", SettingValueType.STRING),
	DEFAULT_PROCESSING_WORKING_DAYS("default_processing_working_days", SettingValueType.INTEGER),
	NIGHT_WINDOW_START("night_window_start", SettingValueType.STRING),
	NIGHT_WINDOW_END("night_window_end", SettingValueType.STRING),
	DUPLICATE_RADIUS_METERS("duplicate_radius_meters", SettingValueType.INTEGER),
	MAX_PHOTOS_PER_REPORT("max_photos_per_report", SettingValueType.INTEGER),
	MAX_UPLOAD_SIZE_MB("max_upload_size_mb", SettingValueType.INTEGER),
	MAX_IMAGE_PIXELS("max_image_pixels", SettingValueType.INTEGER),
	UPLOAD_DAILY_LIMIT("upload_daily_limit", SettingValueType.INTEGER),
	UPLOAD_DAILY_QUOTA_MB("upload_daily_quota_mb", SettingValueType.INTEGER),
	SIGNED_URL_TTL_SECONDS("signed_url_ttl_seconds", SettingValueType.INTEGER),
	REVEAL_SIGNED_URL_TTL_SECONDS("reveal_signed_url_ttl_seconds", SettingValueType.INTEGER),
	UNATTACHED_UPLOAD_TTL_HOURS("unattached_upload_ttl_hours", SettingValueType.INTEGER),
	JOB_BATCH_LIMIT("job_batch_limit", SettingValueType.INTEGER),
	HIDDEN_DATA_RETENTION_DAYS("hidden_data_retention_days", SettingValueType.INTEGER),
	RETENTION_YEARS("retention_years", SettingValueType.INTEGER),
	LOGIN_RATE_LIMIT_PER_MINUTE("login_rate_limit_per_minute", SettingValueType.INTEGER),
	MINI_APP_SESSION_TTL_DAYS("mini_app_session_ttl_days", SettingValueType.INTEGER),
	HOLIDAYS("holidays", SettingValueType.JSON),
	COMPENSATORY_WORKDAYS("compensatory_workdays", SettingValueType.JSON),
	CONSENT_TEXT("consent_text", SettingValueType.STRING),
	CONSENT_VERSION("consent_version", SettingValueType.INTEGER);

	private final String key;
	private final SettingValueType valueType;

	SettingKey(String key, SettingValueType valueType) {
		this.key = key;
		this.valueType = valueType;
	}

	public String key() {
		return key;
	}

	public SettingValueType valueType() {
		return valueType;
	}

	public static Optional<SettingKey> fromKey(String key) {
		if (key == null) {
			return Optional.empty();
		}
		for (SettingKey candidate : values()) {
			if (candidate.key.equals(key)) {
				return Optional.of(candidate);
			}
		}
		return Optional.empty();
	}
}
