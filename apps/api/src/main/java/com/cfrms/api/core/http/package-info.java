/**
 * Shared outbound HTTP client infrastructure with connect and read timeouts (AD-27 rule 11).
 * Provider-specific clients stay in {@code integrations.*}; they reuse this factory.
 */
package com.cfrms.api.core.http;
