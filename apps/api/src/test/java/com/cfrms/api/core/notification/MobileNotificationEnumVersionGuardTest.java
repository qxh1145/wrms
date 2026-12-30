package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Guards Story 9.1 / AD-1 rule 6: every {@link NotificationType} delivered to the mobile app
 * ({@link NotificationPrefix#ASSIGNEE}) is mapped to the mobile app version that introduced it.
 *
 * <p>Any pull request that adds a new {@code ASSIGNEE} {@link NotificationType} must:
 * <ol>
 *   <li>Bump {@code min_mobile_app_version} above {@code 0.1.0} in both
 *       {@code settings-default.json} files.</li>
 *   <li>Add the new constant to {@link #ASSIGNEE_TYPE_INTRODUCED_IN_VERSION} mapped to that bumped
 *       version in the same pull request.</li>
 * </ol>
 */
class MobileNotificationEnumVersionGuardTest {

	private static final String INITIAL_VERSION = "0.1.0";
	private static final Set<String> INITIAL_0_1_0_ASSIGNEE_TYPES = Set.of(
		"TASK_ASSIGNED",
		"TASK_ON_HOLD"
	);
	private static final Map<String, String> ASSIGNEE_TYPE_INTRODUCED_IN_VERSION = Map.of(
		"TASK_ASSIGNED", "0.1.0",
		"TASK_ON_HOLD", "0.1.0"
	);
	private static final Pattern STRICT_SEMVER = Pattern.compile("^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)$");

	private final JsonMapper mapper = JsonMapper.builder().build();

	@Test
	void addingAssigneeNotificationTypeRequiresBumpingMinMobileAppVersion() throws IOException {
		String rootSeedVersion = readMinMobileAppVersion(resolveRepoRoot().resolve("config/seed/settings-default.json"));
		String resourceSeedVersion = readMinMobileAppVersion(
			resolveRepoRoot().resolve("apps/api/src/main/resources/config/seed/settings-default.json")
		);

		assertThat(resourceSeedVersion)
			.as("Classpath seed settings-default.json must stay identical to root config/seed/settings-default.json")
			.isEqualTo(rootSeedVersion);

		Set<String> currentAssigneeTypes = Arrays.stream(NotificationType.values())
			.filter(type -> type.prefix() == NotificationPrefix.ASSIGNEE)
			.map(Enum::name)
			.collect(Collectors.toSet());

		assertIntroducedVersionCatalogMatches(
			ASSIGNEE_TYPE_INTRODUCED_IN_VERSION,
			currentAssigneeTypes,
			rootSeedVersion
		);
	}

	@Test
	void versionGuardAndSemverHelperEnforceIntroducedVersionMapAndStrictSemver() {
		assertThat(compareSemver("0.1.0", "0.1.0")).isZero();
		assertThat(compareSemver("0.10.0", "0.2.0")).isPositive();
		assertThat(compareSemver("1.0.0", "0.99.99")).isPositive();
		assertThat(compareSemver("0.0.9", "0.1.0")).isNegative();

		for (String bad : new String[] { "0.1", "0.1.0.1", "v0.1.0", "0.2.0-rc.1", "0.2.0.", "01.0.0", "" }) {
			assertThatThrownBy(() -> compareSemver(bad, "0.1.0"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("MAJOR.MINOR.PATCH");
		}

		// Exact initial baseline passes.
		assertIntroducedVersionCatalogMatches(
			ASSIGNEE_TYPE_INTRODUCED_IN_VERSION,
			INITIAL_0_1_0_ASSIGNEE_TYPES,
			"0.1.0"
		);

		// Adding a new enum without adding it to the introduced-version map fails.
		Set<String> expandedTypes = Set.of("TASK_ASSIGNED", "TASK_ON_HOLD", "TASK_RETURNED");
		assertThatThrownBy(() -> assertIntroducedVersionCatalogMatches(
			ASSIGNEE_TYPE_INTRODUCED_IN_VERSION,
			expandedTypes,
			"0.2.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("ASSIGNEE_TYPE_INTRODUCED_IN_VERSION");

		// Adding a new enum mapped to 0.1.0 (without bumping version) fails even when seed stays 0.1.0.
		Map<String, String> unbumpedMap = Map.of(
			"TASK_ASSIGNED", "0.1.0",
			"TASK_ON_HOLD", "0.1.0",
			"TASK_RETURNED", "0.1.0"
		);
		assertThatThrownBy(() -> assertIntroducedVersionCatalogMatches(
			unbumpedMap,
			expandedTypes,
			"0.1.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("must introduce it in a version > 0.1.0");

		// Adding a new enum mapped to 0.2.0 without updating settings-default.json fails.
		Map<String, String> bumpedMap = Map.of(
			"TASK_ASSIGNED", "0.1.0",
			"TASK_ON_HOLD", "0.1.0",
			"TASK_RETURNED", "0.2.0"
		);
		assertThatThrownBy(() -> assertIntroducedVersionCatalogMatches(
			bumpedMap,
			expandedTypes,
			"0.1.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("must be >=");

		// Bumping settings-default.json for another mobile enum (e.g. task status) without changing
		// ASSIGNEE_TYPE_INTRODUCED_IN_VERSION must pass as long as seed >= highest recorded version.
		assertIntroducedVersionCatalogMatches(
			ASSIGNEE_TYPE_INTRODUCED_IN_VERSION,
			INITIAL_0_1_0_ASSIGNEE_TYPES,
			"0.2.0"
		);

		// Adding a new enum mapped to 0.2.0 AND bumping settings-default.json to 0.2.0 passes.
		assertIntroducedVersionCatalogMatches(bumpedMap, expandedTypes, "0.2.0");
	}

	static void assertIntroducedVersionCatalogMatches(
		Map<String, String> introducedVersions,
		Set<String> currentTypes,
		String currentSeedVersion
	) {
		parseStrictSemver(currentSeedVersion);

		assertThat(currentTypes)
			.as(
				"NotificationType values for ASSIGNEE (%s) must match ASSIGNEE_TYPE_INTRODUCED_IN_VERSION keys (%s). "
					+ "Per Story 9.1 / AD-1 rule 6, add each new enum with its bumped introduced version.",
				currentTypes,
				introducedVersions.keySet()
			)
			.isEqualTo(introducedVersions.keySet());

		String highestVersion = INITIAL_VERSION;
		for (Map.Entry<String, String> entry : introducedVersions.entrySet()) {
			String typeName = entry.getKey();
			String introducedVersion = entry.getValue();
			parseStrictSemver(introducedVersion);

			if (!INITIAL_0_1_0_ASSIGNEE_TYPES.contains(typeName)) {
				assertThat(compareSemver(introducedVersion, INITIAL_VERSION))
					.as(
						"New ASSIGNEE NotificationType %s must introduce it in a version > %s (got %s).",
						typeName,
						INITIAL_VERSION,
						introducedVersion
					)
					.isGreaterThan(0);
			}
			if (compareSemver(introducedVersion, highestVersion) > 0) {
				highestVersion = introducedVersion;
			}
		}

		assertThat(compareSemver(currentSeedVersion, highestVersion))
			.as(
				"min_mobile_app_version (%s) must be >= the highest version recorded in "
					+ "ASSIGNEE_TYPE_INTRODUCED_IN_VERSION (%s).",
				currentSeedVersion,
				highestVersion
			)
			.isGreaterThanOrEqualTo(0);
	}

	private String readMinMobileAppVersion(Path path) throws IOException {
		JsonNode root = mapper.readTree(Files.readString(path));
		String found = null;
		for (JsonNode entry : root) {
			if ("min_mobile_app_version".equals(entry.path("key").asString())) {
				if (found != null) {
					throw new IllegalStateException("Duplicate min_mobile_app_version entry in " + path);
				}
				if (!"STRING".equals(entry.path("valueType").asString())) {
					throw new IllegalStateException("min_mobile_app_version must have valueType STRING in " + path);
				}
				JsonNode valueNode = entry.path("value");
				if (!valueNode.isString()) {
					throw new IllegalStateException("min_mobile_app_version value must be a JSON string in " + path);
				}
				found = valueNode.asString();
			}
		}
		if (found == null) {
			throw new IllegalStateException("Missing min_mobile_app_version in " + path);
		}
		return found;
	}

	private static Path resolveRepoRoot() {
		Path current = Path.of("").toAbsolutePath().normalize();
		while (current != null) {
			if (Files.isRegularFile(current.resolve("config/seed/settings-default.json"))) {
				return current;
			}
			current = current.getParent();
		}
		throw new IllegalStateException("Could not locate repo root containing config/seed/settings-default.json");
	}

	static int compareSemver(String left, String right) {
		int[] l = parseStrictSemver(left);
		int[] r = parseStrictSemver(right);
		for (int i = 0; i < 3; i++) {
			int cmp = Integer.compare(l[i], r[i]);
			if (cmp != 0) {
				return cmp;
			}
		}
		return 0;
	}

	private static int[] parseStrictSemver(String raw) {
		if (raw == null) {
			throw new IllegalArgumentException("Expected strict MAJOR.MINOR.PATCH semver, got null");
		}
		String trimmed = raw.strip();
		Matcher matcher = STRICT_SEMVER.matcher(trimmed);
		if (!matcher.matches()) {
			throw new IllegalArgumentException(
				"Expected strict MAJOR.MINOR.PATCH semver, got '" + raw + "'"
			);
		}
		return new int[] {
			Integer.parseInt(matcher.group(1)),
			Integer.parseInt(matcher.group(2)),
			Integer.parseInt(matcher.group(3))
		};
	}
}
