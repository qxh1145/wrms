package com.cfrms.api.modules.tracking;

/**
 * Shared text formatting helpers for Vietnamese notification copy builders in
 * {@code modules/tracking}.
 */
final class NotificationCopyFormatting {

	private NotificationCopyFormatting() {
	}

	static String stripTrailingSentencePunctuation(String text) {
		if (text == null) {
			return null;
		}
		int end = text.length();
		while (end > 0) {
			char ch = text.charAt(end - 1);
			if (ch == '.' || ch == '!' || ch == '?') {
				end -= 1;
			}
			else {
				break;
			}
		}
		String trimmed = text.substring(0, end).strip();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
