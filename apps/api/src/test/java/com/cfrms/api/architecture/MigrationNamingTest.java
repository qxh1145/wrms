package com.cfrms.api.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Verifies Flyway migration naming conventions ({@code V<yyyyMMddHHmm>__<snake_case>.sql})
 * and exercises the validator against invalid names and duplicate timestamps.
 */
class MigrationNamingTest {

	private static final Pattern MIGRATION_PATTERN = Pattern.compile(
		"^V(\\d{12})__([a-z0-9]+(?:_[a-z0-9]+)*)\\.sql$"
	);

	private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("uuuuMMddHHmm")
		.withResolverStyle(ResolverStyle.STRICT);

	@Test
	void allProductionMigrationsMatchConvention() throws IOException {
		Path migrationDir = Path.of("src/main/resources/db/migration");
		assertThat(migrationDir).isDirectory();

		List<Path> entries;
		try (Stream<Path> stream = Files.list(migrationDir)) {
			entries = stream.sorted().toList();
		}

		assertThat(entries).isNotEmpty();
		Set<String> seenTimestamps = new HashSet<>();
		for (Path entry : entries) {
			assertThat(Files.isRegularFile(entry))
				.as("Migration directory must only contain regular files: %s", entry)
				.isTrue();
			String filename = entry.getFileName().toString();
			assertThat(isValidMigrationFilename(filename))
				.as("Invalid migration filename '%s'; expected V<yyyyMMddHHmm>__<snake_case>.sql", filename)
				.isTrue();
			String timestamp = filename.substring(1, 13);
			assertThat(seenTimestamps.add(timestamp))
				.as("Duplicate migration timestamp '%s' in '%s'", timestamp, filename)
				.isTrue();
		}
	}

	@Test
	void rejectsInvalidMigrationNames() {
		assertThat(isValidMigrationFilename("V202611252140__bootstrap_flyway.sql")).isTrue();
		assertThat(isValidMigrationFilename("V202402291200__leap_year_ok.sql")).isTrue();

		assertThat(isValidMigrationFilename("V1__init.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202611252140_single_underscore.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202611252140__CamelCase.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202611252140__trailing_.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202613011200__invalid_month.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202502291200__non_leap_feb_29.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202611252400__invalid_hour.sql")).isFalse();
		assertThat(isValidMigrationFilename("202611252140__missing_v.sql")).isFalse();
		assertThat(isValidMigrationFilename("V202611252140__wrong_ext.txt")).isFalse();
	}

	static boolean isValidMigrationFilename(String filename) {
		Matcher matcher = MIGRATION_PATTERN.matcher(filename);
		if (!matcher.matches()) {
			return false;
		}
		String timestamp = matcher.group(1);
		int year = Integer.parseInt(timestamp.substring(0, 4));
		if (year < 2020 || year > 2099) {
			return false;
		}
		try {
			LocalDateTime.parse(timestamp, TIMESTAMP_FORMAT);
			return true;
		}
		catch (DateTimeParseException ex) {
			return false;
		}
	}
}
