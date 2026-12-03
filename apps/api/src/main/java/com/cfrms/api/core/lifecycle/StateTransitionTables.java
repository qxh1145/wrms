package com.cfrms.api.core.lifecycle;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

/**
 * Single authoritative transition tables for all three PRD §4.1 state machines:
 * {@link ReportGroupStatus}, {@link TaskStatus}, and {@link HazardFlagStatus} (AD-7 rule 2).
 */
public final class StateTransitionTables {

	private static final Map<ReportGroupStatus, Set<ReportGroupStatus>> REPORT_GROUP_TRANSITIONS =
		buildReportGroupTransitions();

	private static final Map<TaskStatus, Set<TaskStatus>> TASK_TRANSITIONS =
		buildTaskTransitions();

	private static final Set<HazardFlagStatus> INITIAL_HAZARD_TARGETS =
		Set.of(HazardFlagStatus.PENDING, HazardFlagStatus.CONFIRMED);

	private static final Map<HazardFlagStatus, Set<HazardFlagStatus>> HAZARD_FLAG_TRANSITIONS =
		buildHazardFlagTransitions();

	private StateTransitionTables() {
	}

	public static boolean canTransition(ReportGroupStatus from, ReportGroupStatus to) {
		Objects.requireNonNull(from, "from");
		Objects.requireNonNull(to, "to");
		return REPORT_GROUP_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
	}

	public static void requireTransition(ReportGroupStatus from, ReportGroupStatus to) {
		if (!canTransition(from, to)) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Không thể chuyển trạng thái nhóm phản ánh từ " + from + " sang " + to + "."
			);
		}
	}

	public static boolean canTransition(TaskStatus from, TaskStatus to) {
		Objects.requireNonNull(from, "from");
		Objects.requireNonNull(to, "to");
		return TASK_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
	}

	public static void requireTransition(TaskStatus from, TaskStatus to) {
		if (!canTransition(from, to)) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Không thể chuyển trạng thái nhiệm vụ từ " + from + " sang " + to + "."
			);
		}
	}

	public static boolean canTransition(HazardFlagStatus from, HazardFlagStatus to) {
		Objects.requireNonNull(to, "to");
		if (from == null) {
			return INITIAL_HAZARD_TARGETS.contains(to);
		}
		return HAZARD_FLAG_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
	}

	public static void requireTransition(HazardFlagStatus from, HazardFlagStatus to) {
		if (!canTransition(from, to)) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Không thể chuyển trạng thái cờ nguy hại từ " + (from == null ? "NONE" : from) + " sang " + to + "."
			);
		}
	}

	private static Map<ReportGroupStatus, Set<ReportGroupStatus>> buildReportGroupTransitions() {
		EnumMap<ReportGroupStatus, Set<ReportGroupStatus>> map = new EnumMap<>(ReportGroupStatus.class);
		map.put(ReportGroupStatus.SUBMITTED, EnumSet.of(
			ReportGroupStatus.RECEIVED,
			ReportGroupStatus.REJECTED,
			ReportGroupStatus.CLOSED,
			ReportGroupStatus.MERGED
		));
		map.put(ReportGroupStatus.RECEIVED, EnumSet.of(
			ReportGroupStatus.IN_PROGRESS,
			ReportGroupStatus.CLOSED,
			ReportGroupStatus.MERGED
		));
		map.put(ReportGroupStatus.IN_PROGRESS, EnumSet.of(
			ReportGroupStatus.COMPLETED,
			ReportGroupStatus.CLOSED,
			ReportGroupStatus.MERGED
		));
		map.put(ReportGroupStatus.COMPLETED, EnumSet.noneOf(ReportGroupStatus.class));
		map.put(ReportGroupStatus.REJECTED, EnumSet.noneOf(ReportGroupStatus.class));
		map.put(ReportGroupStatus.CLOSED, EnumSet.noneOf(ReportGroupStatus.class));
		map.put(ReportGroupStatus.MERGED, EnumSet.noneOf(ReportGroupStatus.class));
		return Map.copyOf(map);
	}

	private static Map<TaskStatus, Set<TaskStatus>> buildTaskTransitions() {
		EnumMap<TaskStatus, Set<TaskStatus>> map = new EnumMap<>(TaskStatus.class);
		map.put(TaskStatus.ASSIGNED, EnumSet.of(
			TaskStatus.ACCEPTED,
			TaskStatus.DECLINED,
			TaskStatus.CANCELLED,
			TaskStatus.ON_HOLD
		));
		map.put(TaskStatus.ACCEPTED, EnumSet.of(
			TaskStatus.SUBMITTED,
			TaskStatus.APPROVED, // FR-59 external coordination shortcut
			TaskStatus.CANCELLED,
			TaskStatus.ON_HOLD
		));
		map.put(TaskStatus.DECLINED, EnumSet.of(TaskStatus.ACCEPTED));
		map.put(TaskStatus.SUBMITTED, EnumSet.of(
			TaskStatus.APPROVED,
			TaskStatus.RETURNED,
			TaskStatus.ON_HOLD
		));
		map.put(TaskStatus.RETURNED, EnumSet.of(
			TaskStatus.SUBMITTED,
			TaskStatus.CANCELLED,
			TaskStatus.ON_HOLD
		));
		map.put(TaskStatus.ON_HOLD, EnumSet.of(
			TaskStatus.ASSIGNED,
			TaskStatus.ACCEPTED,
			TaskStatus.SUBMITTED,
			TaskStatus.RETURNED,
			TaskStatus.CANCELLED
		));
		map.put(TaskStatus.APPROVED, EnumSet.noneOf(TaskStatus.class));
		map.put(TaskStatus.CANCELLED, EnumSet.noneOf(TaskStatus.class));
		return Map.copyOf(map);
	}

	private static Map<HazardFlagStatus, Set<HazardFlagStatus>> buildHazardFlagTransitions() {
		EnumMap<HazardFlagStatus, Set<HazardFlagStatus>> map = new EnumMap<>(HazardFlagStatus.class);
		map.put(HazardFlagStatus.PENDING, EnumSet.of(
			HazardFlagStatus.CONFIRMED,
			HazardFlagStatus.REMOVED
		));
		map.put(HazardFlagStatus.CONFIRMED, EnumSet.of(
			HazardFlagStatus.REMOVED,
			HazardFlagStatus.RESOLVED
		));
		map.put(HazardFlagStatus.REMOVED, EnumSet.of(
			HazardFlagStatus.PENDING,
			HazardFlagStatus.CONFIRMED
		));
		map.put(HazardFlagStatus.RESOLVED, EnumSet.of(
			HazardFlagStatus.PENDING,
			HazardFlagStatus.CONFIRMED
		));
		return Map.copyOf(map);
	}
}
