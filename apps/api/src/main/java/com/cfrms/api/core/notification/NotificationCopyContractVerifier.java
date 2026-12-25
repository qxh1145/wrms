package com.cfrms.api.core.notification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/**
 * Table-test verifier for registered {@link NotificationCopyEntry} definitions (Story 9.1).
 *
 * <p>Validates every registered entry has non-blank title/body for both visible and fallback copy,
 * emits no image URLs on fallback, matches its {@link NotificationType#prefix()}, and has a
 * non-blank fixed push title when targeting {@link NotificationPrefix#ASSIGNEE}.
 *
 * <p>Unregistered {@link NotificationType} values are intentionally allowed here; exhaustiveness
 * across all notification types is enforced in Story 9.13.
 */
public final class NotificationCopyContractVerifier {

	private NotificationCopyContractVerifier() {
	}

	public static void verify(Collection<NotificationCopyEntry<?>> entries) {
		verify(entries, NotificationType::defaultPushTitle);
	}

	public static void verify(
		Collection<NotificationCopyEntry<?>> entries,
		Function<NotificationType, String> pushTitleProvider
	) {
		Objects.requireNonNull(entries, "entries");
		Objects.requireNonNull(pushTitleProvider, "pushTitleProvider");

		List<String> violations = new ArrayList<>();
		Set<NotificationType> seenTypes = EnumSet.noneOf(NotificationType.class);

		for (NotificationCopyEntry<?> entry : entries) {
			if (entry == null) {
				violations.add("Registered entry must not be null");
				continue;
			}
			NotificationType type = entry.type();
			if (type == null) {
				violations.add("Entry type must not be null: " + entry.getClass().getName());
				continue;
			}
			if (!seenTypes.add(type)) {
				violations.add(type + ": duplicate NotificationCopyEntry registration");
			}
			NotificationPrefix prefix = entry.prefix();
			if (prefix != type.prefix()) {
				violations.add(type + ": entry prefix " + prefix + " does not match type prefix " + type.prefix());
			}
			if (type.prefix() == NotificationPrefix.ASSIGNEE) {
				String pushTitle = pushTitleProvider.apply(type);
				if (pushTitle == null || pushTitle.isBlank()) {
					violations.add(type + ": ASSIGNEE notification type must define a non-blank defaultPushTitle");
				}
			}

			List<? extends NotificationParams> samples = entry.sampleParams();
			if (samples == null || samples.isEmpty()) {
				violations.add(type + ": sampleParams must contain at least one sample");
				continue;
			}
			for (NotificationParams sample : samples) {
				verifySample(entry, type, sample, violations);
			}
		}

		if (!violations.isEmpty()) {
			throw new IllegalStateException(
				"Notification copy contract verification failed:\n- " + String.join("\n- ", violations)
			);
		}
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> void verifySample(
		NotificationCopyEntry<P> entry,
		NotificationType type,
		NotificationParams sample,
		List<String> violations
	) {
		if (sample == null) {
			violations.add(type + ": sample param must not be null");
			return;
		}
		if (sample.type() != type || !type.paramsClass().isInstance(sample)) {
			violations.add(type + ": sample param " + sample.getClass().getSimpleName() + " does not match " + type);
			return;
		}
		P typedSample = (P) sample;

		try {
			NotificationCopy visible = entry.renderVisible(typedSample, NotificationObjectSnapshot.visible(Map.of()));
			checkCopy(type, "visible-empty(" + typedSample + ")", visible, false, violations);
		}
		catch (RuntimeException ex) {
			violations.add(type + ": renderVisible threw exception for " + typedSample + ": " + ex.getMessage());
		}

		List<NotificationObjectSnapshot.Visible> populatedSnapshots = entry.sampleVisibleSnapshots();
		if (populatedSnapshots != null) {
			for (NotificationObjectSnapshot.Visible populated : populatedSnapshots) {
				if (populated == null) {
					violations.add(type + ": sampleVisibleSnapshots must not contain null entries");
					continue;
				}
				try {
					NotificationCopy visible = entry.renderVisible(typedSample, populated);
					checkCopy(type, "visible-populated(" + typedSample + ")", visible, false, violations);
				}
				catch (RuntimeException ex) {
					violations.add(
						type + ": renderVisible threw exception for populated snapshot of "
							+ typedSample + ": " + ex.getMessage()
					);
				}
			}
		}

		try {
			NotificationCopy hiddenEmpty = entry.renderHidden(typedSample, NotificationObjectSnapshot.hidden());
			checkCopy(type, "hidden-empty(" + typedSample + ")", hiddenEmpty, true, violations);
		}
		catch (RuntimeException ex) {
			violations.add(type + ": renderHidden threw exception for " + typedSample + ": " + ex.getMessage());
		}

		List<NotificationObjectSnapshot.Hidden> hiddenSnapshots = entry.sampleHiddenSnapshots();
		if (hiddenSnapshots != null) {
			for (NotificationObjectSnapshot.Hidden hidden : hiddenSnapshots) {
				if (hidden == null) {
					violations.add(type + ": sampleHiddenSnapshots must not contain null entries");
					continue;
				}
				try {
					NotificationCopy hiddenCopy = entry.renderHidden(typedSample, hidden);
					checkCopy(type, "hidden-populated(" + typedSample + ")", hiddenCopy, true, violations);
				}
				catch (RuntimeException ex) {
					violations.add(
						type + ": renderHidden threw exception for populated snapshot of "
							+ typedSample + ": " + ex.getMessage()
					);
				}
			}
		}

		try {
			NotificationCopy fallback = entry.renderFallback(typedSample);
			checkCopy(type, "fallback(" + typedSample + ")", fallback, true, violations);
		}
		catch (RuntimeException ex) {
			violations.add(type + ": renderFallback threw exception for " + typedSample + ": " + ex.getMessage());
		}
	}

	private static void checkCopy(
		NotificationType type,
		String label,
		NotificationCopy copy,
		boolean forbidImages,
		List<String> violations
	) {
		if (copy == null) {
			violations.add(type + ": " + label + " returned null copy");
			return;
		}
		if (copy.title() == null || copy.title().isBlank()) {
			violations.add(type + ": " + label + " has blank title");
		}
		if (copy.body() == null || copy.body().isBlank()) {
			violations.add(type + ": " + label + " has blank body");
		}
		if (forbidImages && !copy.imageUrls().isEmpty()) {
			violations.add(type + ": " + label + " must not include imageUrls");
		}
	}
}
