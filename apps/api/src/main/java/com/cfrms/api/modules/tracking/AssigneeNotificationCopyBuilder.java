package com.cfrms.api.modules.tracking;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.notification.NotificationCopy;
import com.cfrms.api.core.notification.NotificationCopyEngine;
import com.cfrms.api.core.notification.NotificationCopyEntry;
import com.cfrms.api.core.notification.NotificationObjectResolver;
import com.cfrms.api.core.notification.NotificationObjectSnapshot;
import com.cfrms.api.core.notification.NotificationParams;
import com.cfrms.api.core.notification.NotificationPrefix;
import com.cfrms.api.core.notification.NotificationRowData;
import com.cfrms.api.core.notification.NotificationType;

/**
 * Read-time Vietnamese notification copy builder for the {@code /assignee} prefix
 * (Story 9.1 / AD-2, AD-10 rule 2 &amp; rule 5).
 *
 * <p>Additional mobile task notification types are registered here in Story 9.6.
 */
public class AssigneeNotificationCopyBuilder {

	public static final String ATTR_CATEGORY_NAME = "categoryName";
	public static final String ATTR_AREA_NAME = "areaName";
	public static final String TASK_ON_HOLD_SAFETY_MESSAGE =
		NotificationType.TASK_ON_HOLD.defaultPushTitle();

	private static final UUID SAMPLE_TASK_ID = UUID.fromString("00000000-0000-0000-0000-000000000902");

	private final NotificationCopyEngine engine;

	public AssigneeNotificationCopyBuilder(NotificationCopyEngine engine) {
		this.engine = Objects.requireNonNull(engine, "engine");
	}

	public static List<NotificationCopyEntry<?>> entries() {
		return List.of(taskAssignedEntry(), taskOnHoldEntry());
	}

	public NotificationCopy render(
		AuthenticatedActor actor,
		NotificationRowData row,
		NotificationObjectResolver resolver
	) {
		return engine.render(NotificationPrefix.ASSIGNEE, actor, row, resolver);
	}

	public NotificationCopy renderForSnapshot(
		NotificationParams params,
		NotificationObjectSnapshot snapshot
	) {
		return engine.renderForSnapshot(NotificationPrefix.ASSIGNEE, params, snapshot);
	}

	private static NotificationCopyEntry<NotificationParams.TaskAssignedParams> taskAssignedEntry() {
		return new NotificationCopyEntry<>() {
			@Override
			public NotificationType type() {
				return NotificationType.TASK_ASSIGNED;
			}

			@Override
			public NotificationPrefix prefix() {
				return NotificationPrefix.ASSIGNEE;
			}

			@Override
			public NotificationCopy renderVisible(
				NotificationParams.TaskAssignedParams params,
				NotificationObjectSnapshot.Visible snapshot
			) {
				String category = snapshot.attribute(ATTR_CATEGORY_NAME);
				String area = stripTrailingSentencePunctuation(snapshot.attribute(ATTR_AREA_NAME));
				String body;
				if (category != null && area != null) {
					body = "Bạn được giao một nhiệm vụ mới (" + category + ", khu vực " + area + ").";
				}
				else if (category != null) {
					body = "Bạn được giao một nhiệm vụ mới (" + category + ").";
				}
				else if (area != null) {
					body = "Bạn được giao một nhiệm vụ mới tại khu vực " + area + ".";
				}
				else {
					body = "Bạn được giao một nhiệm vụ mới. Mở chi tiết nhiệm vụ để xem thông tin.";
				}
				return NotificationCopy.textOnly("Nhiệm vụ mới", body);
			}

			@Override
			public NotificationCopy renderFallback(NotificationParams.TaskAssignedParams params) {
				return NotificationCopy.textOnly(
					"Nhiệm vụ mới",
					"Bạn có một thông báo về nhiệm vụ được giao."
				);
			}

			@Override
			public List<NotificationParams.TaskAssignedParams> sampleParams() {
				return List.of(new NotificationParams.TaskAssignedParams(SAMPLE_TASK_ID));
			}

			@Override
			public List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
				return List.of(
					NotificationObjectSnapshot.visible(Map.of(
						ATTR_CATEGORY_NAME, "Rác thải sinh hoạt",
						ATTR_AREA_NAME, "Hòa Xuân."
					))
				);
			}
		};
	}

	private static NotificationCopyEntry<NotificationParams.TaskOnHoldParams> taskOnHoldEntry() {
		return new NotificationCopyEntry<>() {
			@Override
			public NotificationType type() {
				return NotificationType.TASK_ON_HOLD;
			}

			@Override
			public NotificationPrefix prefix() {
				return NotificationPrefix.ASSIGNEE;
			}

			@Override
			public NotificationCopy renderVisible(
				NotificationParams.TaskOnHoldParams params,
				NotificationObjectSnapshot.Visible snapshot
			) {
				String area = stripTrailingSentencePunctuation(snapshot.attribute(ATTR_AREA_NAME));
				String body = area != null
					? TASK_ON_HOLD_SAFETY_MESSAGE + ". Nhiệm vụ tại khu vực " + area + " đang tạm dừng."
					: TASK_ON_HOLD_SAFETY_MESSAGE + ". Nhiệm vụ của bạn đang tạm dừng chờ xác minh.";
				return NotificationCopy.textOnly(TASK_ON_HOLD_SAFETY_MESSAGE, body);
			}

			@Override
			public NotificationCopy renderFallback(NotificationParams.TaskOnHoldParams params) {
				return NotificationCopy.textOnly(
					TASK_ON_HOLD_SAFETY_MESSAGE,
					TASK_ON_HOLD_SAFETY_MESSAGE + "."
				);
			}

			@Override
			public List<NotificationParams.TaskOnHoldParams> sampleParams() {
				return List.of(new NotificationParams.TaskOnHoldParams(SAMPLE_TASK_ID));
			}

			@Override
			public List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
				return List.of(
					NotificationObjectSnapshot.visible(Map.of(ATTR_AREA_NAME, "Hòa Xuân."))
				);
			}
		};
	}

	private static String stripTrailingSentencePunctuation(String text) {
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
