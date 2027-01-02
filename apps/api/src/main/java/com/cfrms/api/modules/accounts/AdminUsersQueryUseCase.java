package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.pagination.PageResult;
import com.cfrms.api.core.storage.StorageService;

/**
 * Read-only queries for listing and reading staff accounts in admin management (Story 1.4, Story 1.7).
 */
@Service
public class AdminUsersQueryUseCase {

	static final int MAX_PAGE_SIZE = 100;

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;

	AdminUsersQueryUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
	}

	@Transactional(readOnly = true)
	public PageResult<AdminUserResponse> listUsers(
		Role role,
		UUID unitId,
		Boolean locked,
		int page,
		int pageSize
	) {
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

		Specification<UserEntity> spec = (root, query, cb) -> cb.notEqual(root.get("role"), Role.RESIDENT);
		if (role != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("role"), role));
		}
		if (unitId != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("unitId"), unitId));
		}
		if (locked != null) {
			spec = spec.and((root, query, cb) -> Boolean.TRUE.equals(locked)
				? cb.isNotNull(root.get("lockedAt"))
				: cb.isNull(root.get("lockedAt")));
		}

		PageRequest pageable = PageRequest.of(
			page - 1,
			pageSize,
			Sort.by(Sort.Order.asc("username").ignoreCase(), Sort.Order.asc("id"))
		);
		Page<UserEntity> pageResult = userRepository.findAll(spec, pageable);
		List<UserEntity> users = pageResult.getContent();

		List<UUID> unitIds = users.stream()
			.map(UserEntity::getUnitId)
			.filter(Objects::nonNull)
			.distinct()
			.toList();
		Map<UUID, StaffUnitLookupReader.UnitInfo> unitsById = unitLookupReader.findByIds(unitIds);

		List<UUID> userIds = users.stream().map(UserEntity::getId).toList();
		Map<UUID, Boolean> mustChangeByUserId = credentialService.findMustChangePasswordFlags(userIds);

		List<AdminUserResponse> items = users.stream()
			.map(user -> AdminUserSupport.toResponse(
				user,
				user.getUnitId() == null ? null : unitsById.get(user.getUnitId()),
				mustChangeByUserId.getOrDefault(user.getId(), false),
				AdminUserSupport.resolveAvatarUrl(user.getAvatarImageId(), storageService)
			))
			.toList();

		return new PageResult<>(page, pageSize, items, pageResult.getTotalElements());
	}

	@Transactional(readOnly = true)
	public AdminUserResponse getUser(UUID userId) {
		UserEntity user = userRepository.findById(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));

		StaffUnitLookupReader.UnitInfo unit = user.getUnitId() == null
			? null
			: unitLookupReader.findById(user.getUnitId()).orElse(null);
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);

		return AdminUserSupport.toResponse(
			user,
			unit,
			mustChangePassword,
			AdminUserSupport.resolveAvatarUrl(user.getAvatarImageId(), storageService)
		);
	}
}
