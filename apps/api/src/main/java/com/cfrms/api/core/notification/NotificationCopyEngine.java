package com.cfrms.api.core.notification;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cfrms.api.core.auth.AuthenticatedActor;

/**
 * Shared read-time notification copy rendering engine across {@code /resident}, {@code /assignee},
 * and {@code /officer} (Story 9.1 / AD-2, AD-10 rule 2 &amp; rule 7, AD-15 rule 2).
 *
 * <p>Per-row failures are isolated so one corrupted row cannot break an entire notification page:
 * <ul>
 *   <li>When {@code params} are valid but the resolver, {@code renderVisible}, or
 *       {@code renderHidden} fails, falls back to the entry's {@code renderFallback(params)} with
 *       {@code targetAccessible = false} (preserving type-specific safety copy such as
 *       {@code TASK_ON_HOLD}).</li>
 *   <li>When {@code params} fail to decode, {@code targetObjectId} mismatches, or
 *       {@code renderFallback} itself fails, returns {@link #genericFallback()}.</li>
 * </ul>
 * Warning logs record only IDs, types, prefixes, and exception class names — never raw parameter
 * content or exception messages that could echo parameter values.
 */
public class NotificationCopyEngine {

	private static final Logger LOG = LoggerFactory.getLogger(NotificationCopyEngine.class);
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
	 * Caller authentication/role failures (401/403) propagate; per-row failures degrade safely
	 * without logging raw parameter values or exception messages.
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

		NotificationParams params;
		try {
			params = paramsCodec.deserialize(row.type(), row.paramsJson());
		}
		catch (RuntimeException ex) {
			LOG.warn(
				"Failed to decode notification params; falling back to generic text notificationId={} type={} prefix={} exceptionType={}",
				row.id(), row.type(), prefix, ex.getClass().getName()
			);
			return genericFallback();
		}

		if (params.targetObjectId().filter(targetId -> !targetId.equals(row.objectId())).isPresent()) {
			LOG.warn(
				"Notification targetObjectId mismatch; falling back to generic text notificationId={} type={} prefix={}",
				row.id(), row.type(), prefix
			);
			return genericFallback();
		}

		NotificationObjectSnapshot snapshot;
		try {
			snapshot = resolver.resolve(prefix, actor, row.type(), row.objectId(), params);
		}
		catch (RuntimeException ex) {
			LOG.warn(
				"Failed to resolve notification target; falling back to type copy notificationId={} type={} prefix={} exceptionType={}",
				row.id(), row.type(), prefix, ex.getClass().getName()
			);
			return invokeFallbackSafely(entry, params, row.id());
		}

		return renderEntry(entry, params, snapshot, row.id());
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
		return renderEntry(entry, params, snapshot, null);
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
		NotificationObjectSnapshot snapshot,
		UUID notificationId
	) {
		if (snapshot instanceof NotificationObjectSnapshot.Visible visible) {
			return invokeVisibleSafely(entry, params, visible, notificationId);
		}
		if (snapshot instanceof NotificationObjectSnapshot.Hidden hidden) {
			return invokeHiddenSafely(entry, params, hidden, notificationId);
		}
		return invokeFallbackSafely(entry, params, notificationId);
	}

	private static NotificationCopy genericFallback() {
		return NotificationCopy.inaccessible(DEFAULT_GENERIC_TITLE, DEFAULT_GENERIC_BODY);
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> NotificationCopy invokeVisibleSafely(
		NotificationCopyEntry<P> entry,
		NotificationParams params,
		NotificationObjectSnapshot.Visible visible,
		UUID notificationId
	) {
		if (!entry.type().paramsClass().isInstance(params)) {
			LOG.warn(
				"Notification params class mismatch in renderVisible notificationId={} type={}",
				notificationId, entry.type()
			);
			return genericFallback();
		}
		try {
			NotificationCopy copy = entry.renderVisible((P) params, visible);
			if (copy == null) {
				LOG.warn(
					"Notification renderVisible returned null; falling back to type copy notificationId={} type={}",
					notificationId, entry.type()
				);
				return invokeFallbackSafely(entry, params, notificationId);
			}
			return copy.withTargetAccessible(true);
		}
		catch (RuntimeException ex) {
			LOG.warn(
				"Notification renderVisible failed; falling back to type copy notificationId={} type={} exceptionType={}",
				notificationId, entry.type(), ex.getClass().getName()
			);
			return invokeFallbackSafely(entry, params, notificationId);
		}
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> NotificationCopy invokeHiddenSafely(
		NotificationCopyEntry<P> entry,
		NotificationParams params,
		NotificationObjectSnapshot.Hidden hidden,
		UUID notificationId
	) {
		if (!entry.type().paramsClass().isInstance(params)) {
			LOG.warn(
				"Notification params class mismatch in renderHidden notificationId={} type={}",
				notificationId, entry.type()
			);
			return genericFallback();
		}
		try {
			NotificationCopy copy = entry.renderHidden((P) params, hidden);
			if (copy == null) {
				LOG.warn(
					"Notification renderHidden returned null; falling back to type copy notificationId={} type={}",
					notificationId, entry.type()
				);
				return invokeFallbackSafely(entry, params, notificationId);
			}
			// Hidden rows remain in scope under AD-15 rule 2 but never carry image URLs.
			return copy.withoutImages().withTargetAccessible(true);
		}
		catch (RuntimeException ex) {
			LOG.warn(
				"Notification renderHidden failed; falling back to type copy notificationId={} type={} exceptionType={}",
				notificationId, entry.type(), ex.getClass().getName()
			);
			return invokeFallbackSafely(entry, params, notificationId);
		}
	}

	@SuppressWarnings("unchecked")
	private static <P extends NotificationParams> NotificationCopy invokeFallbackSafely(
		NotificationCopyEntry<P> entry,
		NotificationParams params,
		UUID notificationId
	) {
		if (!entry.type().paramsClass().isInstance(params)) {
			LOG.warn(
				"Notification params class mismatch in renderFallback notificationId={} type={}",
				notificationId, entry.type()
			);
			return genericFallback();
		}
		try {
			NotificationCopy copy = entry.renderFallback((P) params);
			if (copy == null) {
				LOG.warn(
					"Notification renderFallback returned null; falling back to generic text notificationId={} type={}",
					notificationId, entry.type()
				);
				return genericFallback();
			}
			// Out-of-scope / degraded-fallback rows must never expose image URLs or navigation links (AD-10 rule 7).
			return copy.withTargetAccessible(false);
		}
		catch (RuntimeException ex) {
			LOG.warn(
				"Notification renderFallback failed; falling back to generic text notificationId={} type={} exceptionType={}",
				notificationId, entry.type(), ex.getClass().getName()
			);
			return genericFallback();
		}
	}
}
