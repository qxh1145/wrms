package com.cfrms.api.core.settings;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Semantic version parser ({@code MAJOR.MINOR.PATCH}) for mobile client compatibility checks.
 */
public record SemverVersion(int major, int minor, int patch) implements Comparable<SemverVersion> {

	private static final Pattern SEMVER_PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)\\.(\\d+)$");

	public SemverVersion {
		if (major < 0 || minor < 0 || patch < 0) {
			throw new IllegalArgumentException("Version components must be non-negative");
		}
	}

	public static Optional<SemverVersion> parse(String raw) {
		if (raw == null) {
			return Optional.empty();
		}
		Matcher matcher = SEMVER_PATTERN.matcher(raw.trim());
		if (!matcher.matches()) {
			return Optional.empty();
		}
		try {
			int major = Integer.parseInt(matcher.group(1));
			int minor = Integer.parseInt(matcher.group(2));
			int patch = Integer.parseInt(matcher.group(3));
			return Optional.of(new SemverVersion(major, minor, patch));
		}
		catch (NumberFormatException ex) {
			return Optional.empty();
		}
	}

	@Override
	public int compareTo(SemverVersion other) {
		int byMajor = Integer.compare(this.major, other.major);
		if (byMajor != 0) {
			return byMajor;
		}
		int byMinor = Integer.compare(this.minor, other.minor);
		if (byMinor != 0) {
			return byMinor;
		}
		return Integer.compare(this.patch, other.patch);
	}

	@Override
	public String toString() {
		return major + "." + minor + "." + patch;
	}
}
