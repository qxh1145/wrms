package com.cfrms.api.core.lifecycle;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Public entry point for {@code core/lifecycle} commands (AD-7, AD-25).
 * <p>
 * Every method requires an active use-case transaction ({@link Propagation#MANDATORY}).
 * Lifecycle commands never call other lifecycle commands; shared behavior lives in
 * package-private steps on {@link LifecycleSupport} (AD-7 rule 9). Epic-owned domain
 * commands are added here by their owning epics via PR review.
 */
@Service
public class LifecycleCommands {

	private final LifecycleSupport lifecycleSupport;

	LifecycleCommands(LifecycleSupport lifecycleSupport) {
		this.lifecycleSupport = lifecycleSupport;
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
}
