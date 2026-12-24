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
 * Read-time Vietnamese notification copy builder for the {@code /resident} prefix
 * (Story 9.1 / AD-2, AD-10 rule 2). Never exposes assignee names, unit names, or task details.
 *
 * <p>Additional citizen notification types ({@code SUPPLEMENT_REQUESTED}, {@code HAZARD_ADVISORY},
 * {@code HAZARD_ADVISORY_RETRACTED}) are registered here in Story 9.3.
 */
public class ResidentNotificationCopyBuilder {

	public static final String ATTR_REJECTION_REASON = "rejectionReason";
	public static final String ATTR_CLOSURE_NOTE = "closureNote";

	private static final UUID SAMPLE_GROUP_ID = UUID.fromString("00000000-0000-0000-0000-000000000901");

	private final NotificationCopyEngine engine;

	public ResidentNotificationCopyBuilder(NotificationCopyEngine engine) {
		this.engine = Objects.requireNonNull(engine, "engine");
	}

	/**
	 * Returns starter copy entries owned by {@code /resident}.
	 * {@code SYSTEM_TEST} is intentionally left unregistered in Story 9.1 (exhaustiveness is
	 * verified in Story 9.13).
	 */
	public static List<NotificationCopyEntry<?>> entries() {
		return List.of(reportStatusChangedEntry());
	}

	public NotificationCopy render(
		AuthenticatedActor actor,
		NotificationRowData row,
		NotificationObjectResolver resolver
	) {
		return engine.render(NotificationPrefix.RESIDENT, actor, row, resolver);
	}

	public NotificationCopy renderForSnapshot(
		NotificationParams params,
		NotificationObjectSnapshot snapshot
	) {
		return engine.renderForSnapshot(NotificationPrefix.RESIDENT, params, snapshot);
	}

	private static NotificationCopyEntry<NotificationParams.ReportStatusChangedParams> reportStatusChangedEntry() {
		return new NotificationCopyEntry<>() {
			@Override
			public NotificationType type() {
				return NotificationType.REPORT_STATUS_CHANGED;
			}

			@Override
			public NotificationPrefix prefix() {
				return NotificationPrefix.RESIDENT;
			}

			@Override
			public NotificationCopy renderVisible(
				NotificationParams.ReportStatusChangedParams params,
				NotificationObjectSnapshot.Visible snapshot
			) {
				return switch (params.statusCode()) {
					case "RECEIVED" -> NotificationCopy.textOnly(
						"Phản ánh đã được tiếp nhận",
						"UBND phường đã tiếp nhận phản ánh của bạn và đang sắp xếp kiểm tra."
					);
					case "IN_PROGRESS" -> NotificationCopy.textOnly(
						"Phản ánh đã được chuyển sang xử lý",
						"Phản ánh của bạn đã được chuyển sang xử lý."
					);
					case "COMPLETED" -> new NotificationCopy(
						"Phản ánh đã hoàn thành xử lý",
						"Phản ánh của bạn đã được xử lý xong.",
						snapshot.signedImageUrls()
					);
					case "REJECTED" -> renderRejected(snapshot.attribute(ATTR_REJECTION_REASON));
					case "CLOSED" -> {
						String note = NotificationCopyFormatting.stripTrailingSentencePunctuation(
							snapshot.attribute(ATTR_CLOSURE_NOTE)
						);
						String body = note != null
							? "Ngoài thẩm quyền của phường. Ghi chú: " + note
								+ ". Vui lòng liên hệ tổng đài 1022 của thành phố để được hỗ trợ."
							: "Ngoài thẩm quyền của phường. Vui lòng liên hệ tổng đài 1022 của thành phố để được hỗ trợ.";
						yield NotificationCopy.textOnly("Phản ánh đã đóng", body);
					}
					default -> renderFallback(params);
				};
			}

			@Override
			public NotificationCopy renderHidden(
				NotificationParams.ReportStatusChangedParams params,
				NotificationObjectSnapshot.Hidden snapshot
			) {
				// AD-15 rule 2 & Story 9.4: REJECTED reports have hiddenAt set on rejection,
				// yet rejectionReason remains visible to the resident (no hidden fields or images).
				if ("REJECTED".equals(params.statusCode())) {
					return renderRejected(snapshot.attribute(ATTR_REJECTION_REASON));
				}
				return renderFallback(params);
			}

			private NotificationCopy renderRejected(String rawReason) {
				String reason = NotificationCopyFormatting.stripTrailingSentencePunctuation(rawReason);
				String body = reason != null
					? "Phản ánh của bạn đã bị từ chối. Lý do: " + reason + "."
					: "Phản ánh của bạn đã bị từ chối.";
				return NotificationCopy.textOnly("Phản ánh bị từ chối", body);
			}

			@Override
			public NotificationCopy renderFallback(NotificationParams.ReportStatusChangedParams params) {
				return switch (params.statusCode()) {
					case "RECEIVED" -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Một phản ánh của bạn đã được tiếp nhận."
					);
					case "IN_PROGRESS" -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Một phản ánh của bạn đã được chuyển sang xử lý."
					);
					case "COMPLETED" -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Một phản ánh của bạn đã hoàn thành xử lý."
					);
					case "REJECTED" -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Một phản ánh của bạn đã có kết quả từ chối."
					);
					case "CLOSED" -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Một phản ánh của bạn đã được đóng."
					);
					default -> NotificationCopy.textOnly(
						"Cập nhật trạng thái phản ánh",
						"Trạng thái một phản ánh của bạn đã thay đổi."
					);
				};
			}

			@Override
			public List<NotificationParams.ReportStatusChangedParams> sampleParams() {
				return List.of(
					new NotificationParams.ReportStatusChangedParams(SAMPLE_GROUP_ID, "RECEIVED"),
					new NotificationParams.ReportStatusChangedParams(SAMPLE_GROUP_ID, "IN_PROGRESS"),
					new NotificationParams.ReportStatusChangedParams(SAMPLE_GROUP_ID, "COMPLETED"),
					new NotificationParams.ReportStatusChangedParams(SAMPLE_GROUP_ID, "REJECTED"),
					new NotificationParams.ReportStatusChangedParams(SAMPLE_GROUP_ID, "CLOSED")
				);
			}

			@Override
			public List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
				return List.of(
					NotificationObjectSnapshot.visible(
						Map.of(
							ATTR_REJECTION_REASON, "Ảnh mờ không rõ hiện trường.",
							ATTR_CLOSURE_NOTE, "Thuộc tuyến đường cấp thành phố."
						),
						List.of("https://example.invalid/api/v1/files/sample-after")
					)
				);
			}
			@Override
			public List<NotificationObjectSnapshot.Hidden> sampleHiddenSnapshots() {
				return List.of(
					NotificationObjectSnapshot.hidden(
						Map.of(ATTR_REJECTION_REASON, "Ảnh mờ không rõ hiện trường.")
					)
				);
			}
		};
	}
}
