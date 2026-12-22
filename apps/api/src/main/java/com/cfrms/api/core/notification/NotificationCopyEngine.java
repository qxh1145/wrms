package com.cfrms.api.core.notification;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.cfrms.api.core.auth.AuthenticatedActor;

/**
 * Shared read-time notification copy rendering engine across {@code /resident}, {@code /assignee},
 * and {@code /officer} (Story 9.1 / AD-2, AD-10 rule 2 &amp; rule 7).
 */
public class NotificationCopyEngine {

	private static final String DEFAULT_GENERIC_TITLE = "Thông báo";
	private static final String DEFAULT_GENERIC_BODY = "Bạn có một thông báo mới.";

	private final NotificationParamsCodec paramsCodec;
	private final Map<NotificationType, NotificationCopyEntry<?>> entriesByType;

	public NotificationCopyEngine(
		NotificationParamsCodec paramsCodec,
		Collection<NotificationCopyEntry<?>> entries
	) {
		this.paramsCodec = Objects.requireNonNull(paramsCodec, "paramsCodec");
		Objects.requireNonNull(entries, "entries");

		Map<NotificationType, NotificationCopyEntry<?>> registry = new EnumMap<>(NotificationType.class);
		for (NotificationCopyEntry<?> entry : entries) {
			Objects.requireNonNull(entry, "entry");
			NotificationType type = Objects.requireNonNull(entry.type(), "entry.type()");
			NotificationPrefix prefix = Objects.requireNonNull(entry.prefix(), "entry.prefix()");
			if (prefix != type.prefix()) {
				throw new IllegalArgumentException(
					"NotificationCopyEntry for " + type + " declared prefix " + prefix
						+ ", expected " + type.prefix()
				);
			}
			NotificationCopyEntry<?> previous = registry.putIfAbsent(type, entry);
			if (previous != null) {
				throw new IllegalArgumentException("Duplicate NotificationCopyEntry registered for " + type);
			}
		}
		this.entriesByType = Collections.unmodifiableMap(registry);
	}

	/**
	 * Renders a notification row for the authenticated caller under {@code prefix}.
	 * Enforces caller role match, recipient match, type prefix match, and guarantees generic
	 * text-only copy (no hidden fields, no image URLs, no exceptions) when the target object is
	 * hidden, out of scope, unregistered, or does not belong to the caller.
	 */
	public NotificationCopy render(
		NotificationPrefix prefix,
		AuthenticatedActor actor,
		NotificationRowData row,
		NotificationObjectResolver resolver
	) {
		Objects.requireNonNull(prefix, "prefix");
		prefix.assertMatches(actor);
		Objects.requireNonNull(row, "row");
		Objects.requireNonNull(resolver, "resolver");

		if (!row.recipientId().equals(actor.userId()) || row.type().prefix() != prefix) {
			return genericFallback();
		}

		NotificationCopyEntry<?> entry = entriesByType.get(row.type());
		if (entry == null) {
			return genericFallback();
		}

		NotificationParams params = paramsCodec.deserialize(row.type(), row.paramsJson());
		if (params.targetObjectId().filter(targetId -> !targetId.equals(row.objectId())).isPresent()) {
			return genericFallback();
		}

		NotificationObjectSnapshot snapshot = resolver.resolve(prefix, actor, row.type(), row.objectId(), params);
		return renderEntry(entry, params, snapshot);
	}

	/**
	 * Direct rendering helper for unit/table tests using sample params and snapshots without
	 * requiring list endpoints or task tables.
	 */
	public NotificationCopy renderForSnapshot(
		NotificationPrefix prefix,
		NotificationParams params,
		NotificationObjectSnapshot snapshot
	) {
		Objects.requireNonNull(prefix, "prefix");
		Objects.requireNonNull(params, "params");
		NotificationType type = Objects.requireNonNull(params.type(), "params.type()");
		if (type.prefix() != prefix) {
			return genericFallback();
		}
		NotificationCopyEntry<?> entry = entriesByType.get(type);
		if (entry == null) {
			return genericFallback();
		}
		return renderEntry(entry, params, snapshot);
	}

	public Collection<NotificationCopyEntry<?>> registeredEntries() {
		return entriesByType.values();
	}

	public List<NotificationCopyEntry<?>> registeredEntriesFor(NotificationPrefix prefix) {
		Objects.requireNonNull(prefix, "prefix");
		return entriesByType.values().stream()
			.filter(entry -> entry.prefix() == prefix)
			.toList();
	}

	private static NotificationCopy renderEntry(
		NotificationCopyEntry<?> entry,
		NotificationParams params,
		NotificationObjectSnapshot snapshot
	) {
		if (snapshot instanceof NotificationObjectSnapshot.Visible visible) {
			return invokeVisible(entry, params, visible);
		}
		return invokeFallbackSafely(entry, params);
	}

	private static NotificationCopy genericFallback() {
		return NotificationCopy.textOnly(DEFAULT_GENERIC_TITLE, DEFAULT_GENERIC_BODY);
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> NotificationCopy invokeVisible(
		NotificationCopyEntry<P> entry,
		NotificationParams params,
		NotificationObjectSnapshot.Visible visible
	) {
		if (!entry.type().paramsClass().isInstance(params)) {
			throw new IllegalArgumentException(
				"Expected " + entry.type().paramsClass().getName() + " for " + entry.type()
					+ ", got " + params.getClass().getName()
			);
		}
		NotificationCopy copy = entry.renderVisible((P) params, visible);
		if (copy == null) {
			throw new IllegalStateException("renderVisible returned null for " + entry.type());
		}
		return copy;
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> NotificationCopy invokeFallbackSafely(
		NotificationCopyEntry<P> entry,
		NotificationParams params
	) {
		if (!entry.type().paramsClass().isInstance(params)) {
			return genericFallback();
		}
		try {
			NotificationCopy copy = entry.renderFallback((P) params);
			if (copy == null) {
				return genericFallback();
			}
			// Never allow image URLs to leak on hidden/out-of-scope fallback copy (Story 9.1 / AD-15).
			return copy.withoutImages();
		}
		catch (RuntimeException ex) {
			return genericFallback();
		}
	}
}
