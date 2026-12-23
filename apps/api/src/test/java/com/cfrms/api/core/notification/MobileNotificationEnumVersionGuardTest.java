package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Guards Story 9.1 / AD-1 rule 6: any pull request that adds a {@link NotificationType}
 * delivered to the mobile app ({@link NotificationPrefix#ASSIGNEE}) must bump
 * {@code min_mobile_app_version} in {@code config/seed/settings-default.json} (and its mirrored
 * classpath copy) in the same pull request, then update the baseline below.
 */
class MobileNotificationEnumVersionGuardTest {

	private static final String BASELINE_MIN_MOBILE_APP_VERSION = "0.1.0";
	private static final Set<String> BASELINE_ASSIGNEE_NOTIFICATION_TYPES = Set.of(
		"TASK_ASSIGNED",
		"TASK_ON_HOLD"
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

		assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			currentAssigneeTypes,
			BASELINE_MIN_MOBILE_APP_VERSION,
			rootSeedVersion
		);
	}

	@Test
	void versionGuardAndSemverHelperEnforceExactBaselineAndStrictSemver() {
		assertThat(compareSemver("0.1.0", "0.1.0")).isZero();
		assertThat(compareSemver("0.10.0", "0.2.0")).isPositive();
		assertThat(compareSemver("1.0.0", "0.99.99")).isPositive();
		assertThat(compareSemver("0.0.9", "0.1.0")).isNegative();

		for (String bad : new String[] { "0.1", "0.1.0.1", "v0.1.0", "0.2.0-rc.1", "0.2.0.", "01.0.0", "" }) {
			assertThatThrownBy(() -> compareSemver(bad, "0.1.0"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("MAJOR.MINOR.PATCH");
		}

		// Exact match passes.
		assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			"0.1.0",
			"0.1.0"
		);

		// Adding a new ASSIGNEE enum without updating baseline fails even if version was bumped.
		Set<String> expanded = Set.of("TASK_ASSIGNED", "TASK_ON_HOLD", "TASK_RETURNED");
		assertThatThrownBy(() -> assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			expanded,
			"0.1.0",
			"0.1.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("BASELINE_ASSIGNEE_NOTIFICATION_TYPES");
		assertThatThrownBy(() -> assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			expanded,
			"0.1.0",
			"0.2.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("BASELINE_ASSIGNEE_NOTIFICATION_TYPES");

		// Bumping min_mobile_app_version without updating BASELINE_MIN_MOBILE_APP_VERSION also fails
		// so a later PR cannot silently add an ASSIGNEE enum by reusing the earlier bump.
		assertThatThrownBy(() -> assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			"0.1.0",
			"0.2.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("BASELINE_MIN_MOBILE_APP_VERSION");

		// Regressing below baseline fails even when types are unchanged.
		assertThatThrownBy(() -> assertBaselineMatches(
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			BASELINE_ASSIGNEE_NOTIFICATION_TYPES,
			"0.2.0",
			"0.1.0"
		)).isInstanceOf(AssertionError.class).hasMessageContaining("BASELINE_MIN_MOBILE_APP_VERSION");
	}

	static void assertBaselineMatches(
		Set<String> baselineTypes,
		Set<String> currentTypes,
		String baselineVersion,
		String currentSeedVersion
	) {
		parseStrictSemver(baselineVersion);
		parseStrictSemver(currentSeedVersion);

		assertThat(currentTypes)
			.as(
				"NotificationType values for ASSIGNEE changed from %s to %s. "
					+ "Per Story 9.1 / AD-1 rule 6, bump min_mobile_app_version in both settings-default.json "
					+ "files AND update BASELINE_ASSIGNEE_NOTIFICATION_TYPES and BASELINE_MIN_MOBILE_APP_VERSION "
					+ "in the same PR so reviewers can see the change explicitly.",
				baselineTypes,
				currentTypes
			)
			.isEqualTo(baselineTypes);

		assertThat(currentSeedVersion)
			.as(
				"min_mobile_app_version (%s) does not match BASELINE_MIN_MOBILE_APP_VERSION (%s). "
					+ "Update BASELINE_MIN_MOBILE_APP_VERSION whenever settings-default.json changes so "
					+ "future ASSIGNEE enum additions cannot silently reuse an earlier bump.",
				currentSeedVersion,
				baselineVersion
			)
			.isEqualTo(baselineVersion);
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
