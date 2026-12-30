package com.cfrms.api.modules.catalog;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

@Service
public class AdminCatalogCommandUseCase {

	private static final String DOMAIN_CODE_UNIQUE_CONSTRAINT = "domain_code_key";
	private static final String CATEGORY_CODE_PREFIX = "CAT_";

	private final DomainRepository domainRepository;
	private final CategoryRepository categoryRepository;
	private final CatalogProperties catalogProperties;
	private final HistoryService historyService;
	private final Clock clock;

	AdminCatalogCommandUseCase(
		DomainRepository domainRepository,
		CategoryRepository categoryRepository,
		CatalogProperties catalogProperties,
		HistoryService historyService,
		Clock clock
	) {
		this.domainRepository = domainRepository;
		this.categoryRepository = categoryRepository;
		this.catalogProperties = catalogProperties;
		this.historyService = historyService;
		this.clock = clock;
	}

	@Transactional
	public UUID createDomain(AuthenticatedActor actor, AdminCreateDomainRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		String code = requiredText(request.code(), "code", "Vui lòng nhập mã Lĩnh vực.", errors);
		String name = requiredText(request.name(), "name", "Vui lòng nhập tên Lĩnh vực.", errors);
		throwIfInvalid(errors);

		if (domainRepository.existsByCode(code)) {
			throw domainCodeAlreadyExists();
		}

		DomainEntity domain = new DomainEntity(UUID.randomUUID(), code, name, clock.instant());
		try {
			domainRepository.saveAndFlush(domain);
		}
		catch (DataIntegrityViolationException ex) {
			if (hasConstraintMatch(ex, DOMAIN_CODE_UNIQUE_CONSTRAINT)) {
				throw domainCodeAlreadyExists();
			}
			throw ex;
		}

		recordDomainChange(actor, domain.getId(), "CREATED");
		return domain.getId();
	}

	@Transactional
	public void updateDomain(AuthenticatedActor actor, UUID id, AdminUpdateDomainRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		if (request.code() != null) {
			errors.add(new ApiErrorField("code", "Không được thay đổi mã Lĩnh vực."));
		}
		String name = requiredText(request.name(), "name", "Tên Lĩnh vực không được để trống.", errors);
		throwIfInvalid(errors);

		DomainEntity domain = findDomainForUpdate(id);
		domain.rename(name, clock.instant());
		domainRepository.save(domain);
		recordDomainChange(actor, id, "UPDATED");
	}

	@Transactional
	public void hideDomain(AuthenticatedActor actor, UUID id) {
		DomainEntity domain = findDomainForUpdate(id);
		if (domain.getCode().equals(catalogProperties.pilotDomainCode())) {
			throw new BusinessException(
				ApiErrorCode.PILOT_DOMAIN_PROTECTED,
				ApiErrorMessages.PILOT_DOMAIN_PROTECTED
			);
		}
		if (domain.getHiddenAt() != null) {
			throw invalidState("Lĩnh vực đã được ẩn.");
		}
		domain.hide(clock.instant());
		domainRepository.save(domain);
		recordDomainChange(actor, id, "HIDDEN");
	}

	@Transactional
	public void unhideDomain(AuthenticatedActor actor, UUID id) {
		DomainEntity domain = findDomainForUpdate(id);
		if (domain.getHiddenAt() == null) {
			throw invalidState("Lĩnh vực hiện không bị ẩn.");
		}
		domain.unhide(clock.instant());
		domainRepository.save(domain);
		recordDomainChange(actor, id, "UNHIDDEN");
	}

	@Transactional
	public UUID createCategory(AuthenticatedActor actor, AdminCreateCategoryRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		if (request.domainId() == null) {
			errors.add(new ApiErrorField("domainId", "Vui lòng chọn Lĩnh vực."));
		}
		else if (!domainRepository.existsById(request.domainId())) {
			errors.add(new ApiErrorField("domainId", "Lĩnh vực không tồn tại."));
		}
		String name = requiredText(request.name(), "name", "Vui lòng nhập tên Loại phản ánh.", errors);
		throwIfInvalid(errors);

		UUID id = UUID.randomUUID();
		CategoryEntity category = new CategoryEntity(
			id,
			request.domainId(),
			categoryCodeFor(id),
			name,
			clock.instant()
		);
		categoryRepository.saveAndFlush(category);
		recordCategoryChange(actor, category, "CREATED");
		return id;
	}

	@Transactional
	public void updateCategory(AuthenticatedActor actor, UUID id, AdminUpdateCategoryRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		if (request.domainId() != null) {
			errors.add(new ApiErrorField("domainId", "Không được chuyển Loại phản ánh sang Lĩnh vực khác."));
		}
		String name = requiredText(request.name(), "name", "Tên Loại phản ánh không được để trống.", errors);
		throwIfInvalid(errors);

		CategoryEntity category = findCategoryForUpdate(id);
		category.rename(name, clock.instant());
		categoryRepository.save(category);
		recordCategoryChange(actor, category, "UPDATED");
	}

	@Transactional
	public void hideCategory(AuthenticatedActor actor, UUID id) {
		CategoryEntity category = findCategoryForUpdate(id);
		if (category.getHiddenAt() != null) {
			throw invalidState("Loại phản ánh đã được ẩn.");
		}
		category.hide(clock.instant());
		categoryRepository.save(category);
		recordCategoryChange(actor, category, "HIDDEN");
	}

	@Transactional
	public void unhideCategory(AuthenticatedActor actor, UUID id) {
		CategoryEntity category = findCategoryForUpdate(id);
		if (category.getHiddenAt() == null) {
			throw invalidState("Loại phản ánh hiện không bị ẩn.");
		}
		category.unhide(clock.instant());
		categoryRepository.save(category);
		recordCategoryChange(actor, category, "UNHIDDEN");
	}

	private DomainEntity findDomainForUpdate(UUID id) {
		return domainRepository.findByIdForUpdate(id).orElseThrow(DomainNotFoundException::new);
	}

	private CategoryEntity findCategoryForUpdate(UUID id) {
		return categoryRepository.findByIdForUpdate(id).orElseThrow(CategoryNotFoundException::new);
	}

	private void recordDomainChange(AuthenticatedActor actor, UUID domainId, String action) {
		historyService.recordConfig(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.DomainConfigChangedPayload(domainId, action)
		);
	}

	private void recordCategoryChange(AuthenticatedActor actor, CategoryEntity category, String action) {
		historyService.recordConfig(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.CategoryConfigChangedPayload(category.getId(), category.getDomainId(), action)
		);
	}

	private static String categoryCodeFor(UUID id) {
		return CATEGORY_CODE_PREFIX + id.toString().replace("-", "").toUpperCase(Locale.ROOT);
	}

	private static String requiredText(
		String value,
		String field,
		String message,
		List<ApiErrorField> errors
	) {
		if (value == null || value.isBlank()) {
			errors.add(new ApiErrorField(field, message));
			return null;
		}
		return value.trim();
	}

	private static void throwIfInvalid(List<ApiErrorField> errors) {
		if (!errors.isEmpty()) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				errors
			);
		}
	}

	private static BusinessException domainCodeAlreadyExists() {
		String message = "Mã Lĩnh vực đã tồn tại.";
		return new BusinessException(
			ApiErrorCode.ALREADY_EXISTS,
			message,
			List.of(new ApiErrorField("code", message))
		);
	}

	private static BusinessException invalidState(String message) {
		return new BusinessException(ApiErrorCode.INVALID_STATE, message);
	}

	private static boolean hasConstraintMatch(Throwable error, String constraintName) {
		for (Throwable cause = error; cause != null; cause = cause.getCause()) {
			if (cause.getMessage() != null && cause.getMessage().contains(constraintName)) {
				return true;
			}
		}
		return false;
	}
}
