package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReadOnlyTransactionPathsTest {

	@Test
	void excludesHealthAndFilesWithSegmentBoundaries() {
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/health")).isTrue();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/files")).isTrue();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/files/abc")).isTrue();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/files/abc/def")).isTrue();
	}

	@Test
	void doesNotExcludeSimilarUnrelatedPaths() {
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/health-report")).isFalse();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/__test/files-extra")).isFalse();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/officer/groups")).isFalse();
		assertThat(ReadOnlyTransactionPaths.isExcluded("/api/v1/__test/readonly/status")).isFalse();
	}
}
