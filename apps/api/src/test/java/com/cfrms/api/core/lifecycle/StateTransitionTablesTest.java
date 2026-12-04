package com.cfrms.api.core.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

/**
 * Exhaustive transition-table unit tests for all three PRD §4.1 state machines (AD-7 rule 2).
 */
class StateTransitionTablesTest {

	@Test
	void reportGroupTransitionTableMatchesPrd41() {
		Map<ReportGroupStatus, Set<ReportGroupStatus>> expected = Map.of(
			ReportGroupStatus.SUBMITTED, EnumSet.of(
				ReportGroupStatus.RECEIVED,
				ReportGroupStatus.REJECTED,
				ReportGroupStatus.CLOSED,
				ReportGroupStatus.MERGED
			),
			ReportGroupStatus.RECEIVED, EnumSet.of(
				ReportGroupStatus.IN_PROGRESS,
				ReportGroupStatus.CLOSED,
				ReportGroupStatus.MERGED
			),
			ReportGroupStatus.IN_PROGRESS, EnumSet.of(
				ReportGroupStatus.COMPLETED,
				ReportGroupStatus.CLOSED,
				ReportGroupStatus.MERGED
			),
			ReportGroupStatus.COMPLETED, EnumSet.noneOf(ReportGroupStatus.class),
			ReportGroupStatus.REJECTED, EnumSet.noneOf(ReportGroupStatus.class),
			ReportGroupStatus.CLOSED, EnumSet.noneOf(ReportGroupStatus.class),
			ReportGroupStatus.MERGED, EnumSet.noneOf(ReportGroupStatus.class)
		);

		for (ReportGroupStatus from : ReportGroupStatus.values()) {
			for (ReportGroupStatus to : ReportGroupStatus.values()) {
				boolean allowed = expected.get(from).contains(to);
				assertThat(StateTransitionTables.canTransition(from, to))
					.as("ReportGroup %s -> %s", from, to)
					.isEqualTo(allowed);
				if (allowed) {
					StateTransitionTables.requireTransition(from, to);
				}
				else {
					assertInvalidState(() -> StateTransitionTables.requireTransition(from, to));
				}
			}
		}
	}

	@Test
	void taskTransitionTableMatchesPrd41() {
		Map<TaskStatus, Set<TaskStatus>> expected = Map.of(
			TaskStatus.ASSIGNED, EnumSet.of(
				TaskStatus.ACCEPTED,
				TaskStatus.DECLINED,
				TaskStatus.CANCELLED,
				TaskStatus.ON_HOLD
			),
			TaskStatus.ACCEPTED, EnumSet.of(
				TaskStatus.SUBMITTED,
				TaskStatus.APPROVED,
				TaskStatus.CANCELLED,
				TaskStatus.ON_HOLD
			),
			TaskStatus.DECLINED, EnumSet.of(TaskStatus.ACCEPTED),
			TaskStatus.SUBMITTED, EnumSet.of(
				TaskStatus.APPROVED,
				TaskStatus.RETURNED,
				TaskStatus.ON_HOLD
			),
			TaskStatus.RETURNED, EnumSet.of(
				TaskStatus.SUBMITTED,
				TaskStatus.CANCELLED,
				TaskStatus.ON_HOLD
			),
			TaskStatus.ON_HOLD, EnumSet.of(
				TaskStatus.ASSIGNED,
				TaskStatus.ACCEPTED,
				TaskStatus.SUBMITTED,
				TaskStatus.RETURNED,
				TaskStatus.CANCELLED
			),
			TaskStatus.APPROVED, EnumSet.noneOf(TaskStatus.class),
			TaskStatus.CANCELLED, EnumSet.noneOf(TaskStatus.class)
		);

		for (TaskStatus from : TaskStatus.values()) {
			for (TaskStatus to : TaskStatus.values()) {
				boolean allowed = expected.get(from).contains(to);
				assertThat(StateTransitionTables.canTransition(from, to))
					.as("Task %s -> %s", from, to)
					.isEqualTo(allowed);
				if (allowed) {
					StateTransitionTables.requireTransition(from, to);
				}
				else {
					assertInvalidState(() -> StateTransitionTables.requireTransition(from, to));
				}
			}
		}
	}

	@Test
	void hazardFlagTransitionTableMatchesPrd41() {
		for (HazardFlagStatus to : HazardFlagStatus.values()) {
			boolean allowedFromNull = to == HazardFlagStatus.PENDING || to == HazardFlagStatus.CONFIRMED;
			assertThat(StateTransitionTables.canTransition((HazardFlagStatus) null, to))
				.as("HazardFlag null -> %s", to)
				.isEqualTo(allowedFromNull);
			if (allowedFromNull) {
				StateTransitionTables.requireTransition((HazardFlagStatus) null, to);
			}
			else {
				assertInvalidState(() -> StateTransitionTables.requireTransition((HazardFlagStatus) null, to));
			}
		}

		Map<HazardFlagStatus, Set<HazardFlagStatus>> expected = Map.of(
			HazardFlagStatus.PENDING, EnumSet.of(HazardFlagStatus.CONFIRMED, HazardFlagStatus.REMOVED),
			HazardFlagStatus.CONFIRMED, EnumSet.of(HazardFlagStatus.REMOVED, HazardFlagStatus.RESOLVED),
			HazardFlagStatus.REMOVED, EnumSet.of(HazardFlagStatus.PENDING, HazardFlagStatus.CONFIRMED),
			HazardFlagStatus.RESOLVED, EnumSet.of(HazardFlagStatus.PENDING, HazardFlagStatus.CONFIRMED)
		);

		for (HazardFlagStatus from : HazardFlagStatus.values()) {
			for (HazardFlagStatus to : HazardFlagStatus.values()) {
				boolean allowed = expected.get(from).contains(to);
				assertThat(StateTransitionTables.canTransition(from, to))
					.as("HazardFlag %s -> %s", from, to)
					.isEqualTo(allowed);
				if (allowed) {
					StateTransitionTables.requireTransition(from, to);
				}
				else {
					assertInvalidState(() -> StateTransitionTables.requireTransition(from, to));
				}
			}
		}
	}

	private static void assertInvalidState(Runnable call) {
		assertThatThrownBy(call::run)
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException business = (BusinessException) ex;
				assertThat(business.getCode()).isEqualTo(ApiErrorCode.INVALID_STATE);
				assertThat(business.getCode().getHttpStatusValue()).isEqualTo(409);
			});
	}
}
