package com.cfrms.api.core.settings;

/**
 * Administrative area codes within Hoa Xuan ward after merger (AD-17, PRD §4).
 * Ordered alphabetically so boundary edge tie-breaking selects deterministically
 * ({@code HOA_CHAU} &lt; {@code HOA_PHUOC} &lt; {@code HOA_XUAN}).
 */
public enum AreaCode {
	HOA_CHAU,
	HOA_PHUOC,
	HOA_XUAN
}
