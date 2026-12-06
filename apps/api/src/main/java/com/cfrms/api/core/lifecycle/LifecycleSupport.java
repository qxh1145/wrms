package com.cfrms.api.core.lifecycle;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Internal package-private lifecycle steps shared across commands without ever calling
 * another public lifecycle command (AD-7 rule 3, rule 4, rule 9).
 */
@Component
class LifecycleSupport {

	private final ReportGroupRepository reportGroupRepository;
	private final GroupSettler groupSettler;

	LifecycleSupport(ReportGroupRepository reportGroupRepository, GroupSettler groupSettler) {
		this.reportGroupRepository = reportGroupRepository;
		this.groupSettler = groupSettler;
	}

	/**
	 * Acquires pessimistic row locks on the requested {@code report_group} rows in ascending
	 * UUID order and returns freshly loaded entities in that same lock order (AD-7 rule 3).
	 */
	Map<UUID, ReportGroupEntity> lockGroups(Collection<UUID> groupIds) {
		Objects.requireNonNull(groupIds, "groupIds");
		if (groupIds.isEmpty()) {
			throw new IllegalArgumentException("groupIds must not be empty");
		}
		List<UUID> sortedIds = groupIds.stream()
			.peek(id -> Objects.requireNonNull(id, "groupId must not be null"))
			.distinct()
			.sorted(Comparator.comparing(UUID::toString))
			.toList();

		List<ReportGroupEntity> locked = reportGroupRepository.findAllByIdInOrderByIdAscForUpdate(sortedIds);
		Map<UUID, ReportGroupEntity> byId = locked.stream()
			.collect(Collectors.toMap(ReportGroupEntity::getId, Function.identity()));

		Map<UUID, ReportGroupEntity> ordered = new LinkedHashMap<>(sortedIds.size());
		for (UUID id : sortedIds) {
			ReportGroupEntity entity = byId.get(id);
			if (entity == null) {
				throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
			}
			ordered.put(id, entity);
		}
		return ordered;
	}

	ReportGroupEntity lockGroup(UUID groupId) {
		Objects.requireNonNull(groupId, "groupId");
		return lockGroups(List.of(groupId)).get(groupId);
	}

	UUID resolveGroupId(GroupLookupTarget target) {
		Objects.requireNonNull(target, "target");
		return switch (target) {
			case GroupLookupTarget.ByGroupId byGroupId -> byGroupId.groupId();
			// Report table arrives in Story 2.4; lookup + post-lock membership re-check will be wired there (AD-7 rule 3).
			case GroupLookupTarget.ByReportId ignored -> throw new UnsupportedOperationException(
				"assertGroupState by reportId is not supported until Story 2.4 introduces the report table"
			);
		};
	}

	void settleGroup(ReportGroupEntity group, ReportGroupStatus initialStatus, LifecycleActor actor) {
		groupSettler.settleGroup(group, initialStatus, actor);
	}
}
