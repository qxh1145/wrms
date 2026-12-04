package com.cfrms.api.core.lifecycle;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

/**
 * Test-only sample lifecycle commands exercising {@code lockGroups}, {@link StateTransitionTables},
 * {@link HistoryService}, and {@code settleGroup} for Story 0.8 without polluting production
 * {@link LifecycleCommands}.
 */
@Profile("test")
@Service
public class SampleLifecycleCommands {

	private final ReportGroupRepository reportGroupRepository;
	private final LifecycleSupport lifecycleSupport;
	private final HistoryService historyService;
	private final Clock clock;

	SampleLifecycleCommands(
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
