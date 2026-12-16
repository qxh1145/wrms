package com.cfrms.api.modules.catalog;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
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
public class AdminUnitsCommandUseCase {

	private static final String UNIT_CODE_UNIQUE_CONSTRAINT = "unit_code_key";

	private final UnitRepository unitRepository;
	private final JdbcClient jdbcClient;
	private final HistoryService historyService;
	private final Clock clock;

	AdminUnitsCommandUseCase(
		UnitRepository unitRepository,
		JdbcClient jdbcClient,
		HistoryService historyService,
		Clock clock
	) {
		this.unitRepository = unitRepository;
		this.jdbcClient = jdbcClient;
		this.historyService = historyService;
		this.clock = clock;
	}

	@Transactional
	public UUID createUnit(AuthenticatedActor actor, AdminCreateUnitRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		String code = requiredText(request.code(), "code", "Vui lòng nhập mã đơn vị.", errors);
		String name = requiredText(request.name(), "name", "Vui lòng nhập tên đơn vị.", errors);
		UnitType unitType = parseUnitType(request.unitType(), "unitType", errors);
		UnitMode mode = parseMode(request.mode(), "mode", errors);
		throwIfInvalid(errors);

		if (unitRepository.existsByCode(code)) {
			throw unitCodeAlreadyExists();
		}

		Instant now = clock.instant();
		UnitEntity unit = new UnitEntity(UUID.randomUUID(), code, name, unitType, mode, now);
		try {
			unitRepository.saveAndFlush(unit);
		}
		catch (DataIntegrityViolationException ex) {
			if (hasConstraintMatch(ex, UNIT_CODE_UNIQUE_CONSTRAINT)) {
				throw unitCodeAlreadyExists();
			}
			throw ex;
		}

		recordChange(actor, unit.getId(), "CREATED");
		return unit.getId();
	}

	@Transactional
	public void updateUnit(AuthenticatedActor actor, UUID id, AdminUpdateUnitRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();
		if (request.code() != null) {
			errors.add(new ApiErrorField("code", "Không được thay đổi mã đơn vị."));
		}
		String name = optionalText(request.name(), "name", "Tên đơn vị không được để trống.", errors);
		UnitType unitType = request.unitType() == null
			? null
			: parseUnitType(request.unitType(), "unitType", errors);
		UnitMode mode = request.mode() == null ? null : parseMode(request.mode(), "mode", errors);
		if (request.name() == null && request.unitType() == null && request.mode() == null) {
			errors.add(new ApiErrorField("name", "Cần cung cấp ít nhất một trường để cập nhật."));
		}
		throwIfInvalid(errors);

		UnitEntity unit = findForUpdate(id);
		UnitMode updatedMode = mode == null ? unit.getMode() : mode;
		if (unit.getMode() == UnitMode.IN_SYSTEM
			&& updatedMode == UnitMode.EXTERNAL
			&& hasUnlockedAssignees(id)) {
			throw new BusinessException(
				ApiErrorCode.UNIT_HAS_ASSIGNEES,
				"Không thể chuyển đơn vị sang phối hợp ngoài hệ thống khi còn Cán bộ phòng ban chưa bị khóa."
			);
		}

		unit.update(
			name == null ? unit.getName() : name,
			unitType == null ? unit.getUnitType() : unitType,
			updatedMode,
			clock.instant()
		);
		unitRepository.save(unit);
		recordChange(actor, id, "UPDATED");
	}

	@Transactional
	public void hideUnit(AuthenticatedActor actor, UUID id) {
		UnitEntity unit = findForUpdate(id);
		if (unit.getHiddenAt() != null) {
			throw invalidState("Đơn vị đã được ẩn.");
		}
		Instant now = clock.instant();
		unit.hide(now);
		unitRepository.save(unit);
		recordChange(actor, id, "HIDDEN");
	}

	@Transactional
	public void unhideUnit(AuthenticatedActor actor, UUID id) {
		UnitEntity unit = findForUpdate(id);
		if (unit.getHiddenAt() == null) {
			throw invalidState("Đơn vị hiện không bị ẩn.");
		}
		unit.unhide(clock.instant());
		unitRepository.save(unit);
		recordChange(actor, id, "UNHIDDEN");
	}

	private UnitEntity findForUpdate(UUID id) {
		return unitRepository.findByIdForUpdate(id).orElseThrow(UnitNotFoundException::new);
	}

	private boolean hasUnlockedAssignees(UUID unitId) {
		Long count = jdbcClient.sql("""
			SELECT COUNT(*)
			FROM "user"
			WHERE unit_id = :unitId
			  AND role = 'TASK_ASSIGNEE'
			  AND locked_at IS NULL
			""")
			.param("unitId", unitId)
			.query(Long.class)
			.single();
		return count > 0;
	}

	private void recordChange(AuthenticatedActor actor, UUID unitId, String action) {
		historyService.recordConfig(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.UnitConfigChangedPayload(unitId, action)
		);
	}

	private static UnitType parseUnitType(String raw, String field, List<ApiErrorField> errors) {
		if (raw == null || raw.isBlank()) {
			errors.add(new ApiErrorField(field, "Vui lòng chọn loại đơn vị."));
			return null;
		}
		try {
			return UnitType.valueOf(raw);
		}
		catch (IllegalArgumentException ex) {
			errors.add(new ApiErrorField(field, "Loại đơn vị không hợp lệ."));
			return null;
		}
	}

	private static UnitMode parseMode(String raw, String field, List<ApiErrorField> errors) {
		if (raw == null || raw.isBlank()) {
			errors.add(new ApiErrorField(field, "Vui lòng chọn chế độ đơn vị."));
			return null;
		}
		try {
			return UnitMode.valueOf(raw);
		}
		catch (IllegalArgumentException ex) {
			errors.add(new ApiErrorField(field, "Chế độ đơn vị không hợp lệ."));
			return null;
		}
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

	private static String optionalText(
		String value,
		String field,
		String message,
		List<ApiErrorField> errors
	) {
		if (value == null) {
			return null;
		}
		if (value.isBlank()) {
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

	private static BusinessException unitCodeAlreadyExists() {
		String message = "Mã đơn vị đã tồn tại.";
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
