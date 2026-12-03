/**
 * Operational health endpoint ({@code GET /api/v1/health}).
 * Ordinary MVC controller in {@code core}; outside the role guard (AD-2, AD-26).
 * Phase 3 reports database connectivity only; AI and job statuses arrive later.
 */
package com.cfrms.api.core.health;
