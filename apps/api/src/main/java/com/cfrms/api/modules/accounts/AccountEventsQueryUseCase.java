package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.history.AccountHistoryEvent;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.pagination.PageResult;

/**
 * Read-only paginated queries for {@code ACCOUNT}-scoped history events, enriched with
 * actor and target account display info in a single batch lookup (Story 1.5).
 */
@Service
public class AccountEventsQueryUseCase {

	static final int MAX_PAGE_SIZE = 100;

	private final HistoryService historyService;
	private final UserRepository userRepository;

	AccountEventsQueryUseCase(HistoryService historyService, UserRepository userRepository) {
		this.historyService = historyService;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public PageResult<AdminAccountEventResponse> listAdminAccountEvents(int page, int pageSize) {
		validatePagination(page, pageSize);
		PageResult<AccountHistoryEvent> rawPage = historyService.findAccountEvents(page, pageSize);
		Map<UUID, UserEntity> usersById = loadReferencedUsers(rawPage.items());

		List<AdminAccountEventResponse> items = rawPage.items().stream()
			.map(event -> {
				UserEntity actor = event.actorUserId() == null ? null : usersById.get(event.actorUserId());
				UserEntity target = event.targetUserId() == null ? null : usersById.get(event.targetUserId());
				return new AdminAccountEventResponse(
					event.id(),
					event.eventType(),
					event.actorType(),
					event.actorUserId(),
					actor == null ? null : actor.getUsername(),
					actor == null ? null : actor.getFullName(),
					event.targetUserId(),
					target == null ? null : target.getUsername(),
					target == null ? null : target.getFullName(),
					event.occurredAt()
				);
			})
			.toList();
		return new PageResult<>(rawPage.page(), rawPage.pageSize(), items, rawPage.total());
	}

	@Transactional(readOnly = true)
	public PageResult<OfficerAccountEventResponse> listOfficerAccountEvents(int page, int pageSize) {
		validatePagination(page, pageSize);
		PageResult<AccountHistoryEvent> rawPage = historyService.findAccountEvents(page, pageSize);
		Map<UUID, UserEntity> usersById = loadReferencedUsers(rawPage.items());

		List<OfficerAccountEventResponse> items = rawPage.items().stream()
			.map(event -> {
				UserEntity actor = event.actorUserId() == null ? null : usersById.get(event.actorUserId());
				UserEntity target = event.targetUserId() == null ? null : usersById.get(event.targetUserId());
				return new OfficerAccountEventResponse(
					event.id(),
					event.eventType(),
					event.actorType(),
					event.actorUserId(),
					actor == null ? null : actor.getUsername(),
					actor == null ? null : actor.getFullName(),
					event.targetUserId(),
					target == null ? null : target.getUsername(),
					target == null ? null : target.getFullName(),
					event.occurredAt()
				);
			})
			.toList();
		return new PageResult<>(rawPage.page(), rawPage.pageSize(), items, rawPage.total());
	}

	private void validatePagination(int page, int pageSize) {
		List<ApiErrorField> errors = new ArrayList<>();
		if (page < 1) {
			errors.add(new ApiErrorField("page", "Số trang phải lớn hơn hoặc bằng 1."));
		}
		if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
			errors.add(new ApiErrorField(
				"pageSize",
				"Kích thước trang phải từ 1 đến " + MAX_PAGE_SIZE + "."
			));
		}
		if (page >= 1 && pageSize >= 1 && (long) (page - 1) * pageSize > Integer.MAX_VALUE) {
			errors.add(new ApiErrorField("page", "Số trang vượt quá giới hạn cho phép."));
		}
		AdminUserSupport.throwIfInvalid(errors);
	}

	private Map<UUID, UserEntity> loadReferencedUsers(List<AccountHistoryEvent> events) {
		Set<UUID> ids = new HashSet<>();
		for (AccountHistoryEvent event : events) {
			if (event.actorUserId() != null) {
				ids.add(event.actorUserId());
			}
			if (event.targetUserId() != null) {
				ids.add(event.targetUserId());
			}
		}
		if (ids.isEmpty()) {
			return Map.of();
		}
		Map<UUID, UserEntity> result = new HashMap<>();
		for (UserEntity user : userRepository.findAllById(ids)) {
			result.put(user.getId(), user);
		}
		return result;
	}
}
