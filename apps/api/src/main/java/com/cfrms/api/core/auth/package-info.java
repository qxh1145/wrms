/**
 * Server-side sessions and credentials (password, failed-login counters, must-change flag).
 * Sole writer of session and credential (AD-5).
 * <p>
 * Phase 3 also hosts {@link com.cfrms.api.core.auth.TemporarySecurityConfiguration}, which
 * Story 0.7 must replace with the real session and role-prefix guard chain.
 */
package com.cfrms.api.core.auth;
