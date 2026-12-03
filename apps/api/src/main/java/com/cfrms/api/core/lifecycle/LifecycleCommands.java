package com.cfrms.api.core.lifecycle;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

/**
 * Public entry point for {@code core/lifecycle} commands (AD-7, AD-25).
 * <p>
 * Every method requires an active use-case transaction ({@link Propagation#MANDATORY}).
 * Lifecycle commands never call other lifecycle commands; shared behavior lives in
 * package-private steps on {@link LifecycleSupport} (AD-7 rule 9).
 */
@Service
public class LifecycleCommands {

	private final ReportGroupRepository reportGroupRepository;
	private final LifecycleSupport lifecycleSupport;
	private final HistoryService historyService;
	private final Clock clock;

	LifecycleCommands(
		ReportGroupRepository reportGroupRepository,
		LifecycleSupport lifecycleSupport,
		HistoryService historyService,
		Clock clock
	) {
		this.reportGroupRepository = reportGroupRepository;
		this.lifecycleSupport = lifecycleSupport;
		this.historyService = historyService;
		this.clock = clock;
	}

	/**
	 * Locks the target group and verifies its current state is in {@code allowedStatuses}
	 * (AD-25 rule 3). Actor ownership checks ({@code ownerOfficer} / resident submitter)
	 * are added in Stories 4.3 and 5.7.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public ReportGroupSnapshot assertGroupState(
		LifecycleActor actor,
		GroupLookupTarget target,
		Set<ReportGroupStatus> allowedStatuses
	) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(target, "target");
		Objects.requireNonNull(allowedStatuses, "allowedStatuses");

		UUID groupId = lifecycleSupport.resolveGroupId(target);
		ReportGroupEntity group = lifecycleSupport.lockGroup(groupId);
		if (group.getStatus() == ReportGroupStatus.MERGED && !allowedStatuses.contains(ReportGroupStatus.MERGED)) {
			throw new BusinessException(ApiErrorCode.GROUP_MERGED, ApiErrorMessages.GROUP_MERGED);
		}
		if (!allowedStatuses.contains(group.getStatus())) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Nhóm phản ánh đang ở trạng thái " + group.getStatus() + ", không thể thực hiện thao tác."
			);
		}
		return group.toSnapshot();
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public ReportGroupSnapshot assertGroupState(
		LifecycleActor actor,
		UUID groupId,
		Set<ReportGroupStatus> allowedStatuses
	) {
		return assertGroupState(actor, GroupLookupTarget.byGroupId(groupId), allowedStatuses);
	}

	/**
	 * Story 0.8 sample command creating a minimal {@code report_group} in {@code SUBMITTED},
	 * recording a {@code CASE} history event, and invoking {@code settleGroup}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public ReportGroupSnapshot createSampleGroup(LifecycleActor actor, UUID groupId) {
		Objects.requireNonNull(actor, "actor");
		UUID id = groupId != null ? groupId : UUID.randomUUID();
		Instant now = Instant.now(clock);

		ReportGroupEntity saved = reportGroupRepository.saveAndFlush(
			new ReportGroupEntity(id, ReportGroupStatus.SUBMITTED, null, now, now)
		);
		historyService.recordCase(
			actor.toHistoryActor(),
			saved.getId(),
			List.of(),
			new HistoryEventPayload.GroupCreatedPayload(saved.getId(), List.of(), ReportGroupStatus.SUBMITTED.name())
		);
		lifecycleSupport.settleGroup(saved, ReportGroupStatus.SUBMITTED, actor);
		return saved.toSnapshot();
	}

	/**
	 * Story 0.8 sample command locking a {@code report_group}, validating the transition
	 * against {@link StateTransitionTables}, recording history, and invoking {@code settleGroup}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public ReportGroupSnapshot transitionSampleGroup(
		LifecycleActor actor,
		UUID groupId,
		ReportGroupStatus targetStatus
	) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(groupId, "groupId");
		Objects.requireNonNull(targetStatus, "targetStatus");

		ReportGroupEntity group = lifecycleSupport.lockGroup(groupId);
		ReportGroupStatus initialStatus = group.getStatus();
		if (initialStatus == ReportGroupStatus.MERGED) {
			throw new BusinessException(ApiErrorCode.GROUP_MERGED, ApiErrorMessages.GROUP_MERGED);
		}
		StateTransitionTables.requireTransition(initialStatus, targetStatus);

		Instant now = Instant.now(clock);
		group.updateStatus(targetStatus, now);
		reportGroupRepository.saveAndFlush(group);

		historyService.recordCase(
			actor.toHistoryActor(),
			group.getId(),
			List.of(),
			new HistoryEventPayload.GroupStateChangedPayload(
				group.getId(),
				List.of(),
				initialStatus.name(),
				targetStatus.name()
			)
		);
		lifecycleSupport.settleGroup(group, initialStatus, actor);
		return group.toSnapshot();
	}

	/**
	 * Story 0.8 sample two-group command proving {@code lockGroups} acquires row locks in
	 * ascending UUID order and concludes with {@code settleGroup}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public List<ReportGroupSnapshot> lockAndTouchSampleGroupPair(
		LifecycleActor actor,
		UUID firstGroupId,
		UUID secondGroupId
	) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(firstGroupId, "firstGroupId");
		Objects.requireNonNull(secondGroupId, "secondGroupId");

		Map<UUID, ReportGroupEntity> locked = lifecycleSupport.lockGroups(List.of(firstGroupId, secondGroupId));
		List<ReportGroupSnapshot> snapshots = new ArrayList<>(locked.size());
		for (ReportGroupEntity group : locked.values()) {
			lifecycleSupport.settleGroup(group, group.getStatus(), actor);
			snapshots.add(group.toSnapshot());
		}
		return List.copyOf(snapshots);
	}
}
