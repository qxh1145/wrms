/**
 * Database connection helpers and the GET/HEAD read-only transaction filter (AD-3, AD-27).
 * Does not own business tables. The filter uses {@code TransactionTemplate} and PostgreSQL
 * {@code SET TRANSACTION READ ONLY}; it is registered only in the security filter chain.
 */
package com.cfrms.api.core.db;
