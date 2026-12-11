package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Shared validation, error translation, and DTO mapping helpers for admin staff account use cases (Story 1.4).
 */
final class AdminUserSupport {

	static final int MIN_USERNAME_LENGTH = 3;
	static final int MAX_USERNAME_LENGTH = 50;
	static final int MAX_FULL_NAME_LENGTH = 120;
	static final int MAX_PASSWORD_LENGTH = 256;
	static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");
	private static final String UNIT_FK_CONSTRAINT = "user_unit_id_fkey";

	private AdminUserSupport() {
	}

	static String validateUsername(String rawUsername, List<ApiErrorField> errors) {
		if (rawUsername == null) {
			errors.add(new ApiErrorField("username", "Vui lòng nhập tên đăng nhập."));
			return "";
		}
		if (hasDisallowedControlChars(rawUsername)) {
			errors.add(new ApiErrorField("username", "Tên đăng nhập chứa ký tự không hợp lệ."));
			return "";
		}
		String stripped = stripUnicodeSpaces(rawUsername);
		if (!hasVisibleText(stripped)) {
			errors.add(new ApiErrorField("username", "Vui lòng nhập tên đăng nhập."));
			return "";
		}
		if (stripped.length() < MIN_USERNAME_LENGTH || stripped.length() > MAX_USERNAME_LENGTH) {
			errors.add(new ApiErrorField(
				"username",
				"Tên đăng nhập phải từ " + MIN_USERNAME_LENGTH + " đến " + MAX_USERNAME_LENGTH + " ký tự."
			));
		}
		else if (!USERNAME_PATTERN.matcher(stripped).matches()) {
			errors.add(new ApiErrorField(
				"username",
				"Tên đăng nhập chỉ được chứa chữ cái không dấu, chữ số, dấu chấm, gạch dưới và gạch ngang."
			));
		}
		return stripped;
	}

	static String validateFullName(String rawFullName, List<ApiErrorField> errors) {
		if (rawFullName == null) {
			errors.add(new ApiErrorField("fullName", "Vui lòng nhập họ và tên."));
			return "";
		}
		if (hasDisallowedControlChars(rawFullName)) {
			errors.add(new ApiErrorField("fullName", "Họ và tên chứa ký tự không hợp lệ."));
			return "";
		}
		String stripped = stripUnicodeSpaces(rawFullName);
		if (!hasVisibleText(stripped)) {
			errors.add(new ApiErrorField("fullName", "Vui lòng nhập họ và tên."));
			return "";
		}
		if (stripped.length() > MAX_FULL_NAME_LENGTH) {
			errors.add(new ApiErrorField("fullName", "Họ và tên tối đa " + MAX_FULL_NAME_LENGTH + " ký tự."));
		}
		return stripped;
	}

	static boolean containsNulByte(String value) {
		return value != null && value.indexOf('\u0000') >= 0;
	}

	static StaffUnitLookupReader.UnitInfo validateUnitAssignment(
		Role role,
		UUID unitId,
		StaffUnitLookupReader unitLookupReader,
		List<ApiErrorField> errors,
		boolean lockForShare
	) {
		return validateUnitAssignment(role, unitId, unitLookupReader, errors, lockForShare, true);
	}

	static StaffUnitLookupReader.UnitInfo validateUnitAssignment(
		Role role,
		UUID unitId,
		StaffUnitLookupReader unitLookupReader,
		List<ApiErrorField> errors,
		boolean lockForShare,
		boolean requireActiveInSystem
	) {
		if (role == null) {
			return null;
		}
		if (role != Role.TASK_ASSIGNEE) {
			if (unitId != null) {
				errors.add(new ApiErrorField("unitId", "Chỉ tài khoản Cán bộ phòng ban mới gắn Đơn vị xử lý."));
			}
			return null;
		}
		if (unitId == null) {
			errors.add(new ApiErrorField("unitId", "Vui lòng chọn Đơn vị xử lý cho Cán bộ phòng ban."));
			return null;
		}
		StaffUnitLookupReader.UnitInfo unit = (
			lockForShare ? unitLookupReader.findByIdForShare(unitId) : unitLookupReader.findById(unitId)
		).orElse(null);
		if (unit == null) {
			errors.add(new ApiErrorField("unitId", "Đơn vị xử lý không tồn tại."));
			return null;
		}
		if (requireActiveInSystem && (!unit.inSystem() || unit.hidden())) {
			errors.add(new ApiErrorField("unitId", "Chỉ được chọn Đơn vị xử lý trong hệ thống và chưa bị ẩn."));
			return null;
		}
		return unit;
	}

	static BusinessException usernameAlreadyExists() {
		return new BusinessException(
			ApiErrorCode.ALREADY_EXISTS,
			"Tên đăng nhập đã tồn tại.",
			List.of(new ApiErrorField("username", "Tên đăng nhập đã tồn tại."))
		);
	}

	static void throwIfInvalid(List<ApiErrorField> errors) {
		if (!errors.isEmpty()) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				new ArrayList<>(errors)
			);
		}
	}

	static boolean hasConstraintMatch(Throwable throwable, String constraintToken) {
		Throwable current = throwable;
		String lowerToken = constraintToken.toLowerCase(Locale.ROOT);
		while (current != null) {
			if (current instanceof ConstraintViolationException cve) {
				String constraintName = cve.getConstraintName();
				if (constraintName != null
					&& constraintName.toLowerCase(Locale.ROOT).contains(lowerToken)) {
					return true;
				}
			}
			String message = current.getMessage();
			if (message != null && message.toLowerCase(Locale.ROOT).contains(lowerToken)) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

	static RuntimeException translateUnitFk(DataIntegrityViolationException ex) {
		if (hasConstraintMatch(ex, UNIT_FK_CONSTRAINT)) {
			return new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("unitId", "Đơn vị xử lý không tồn tại."))
			);
		}
		return ex;
	}

	static AdminUserResponse toResponse(
		UserEntity user,
		StaffUnitLookupReader.UnitInfo unit,
		boolean mustChangePassword
	) {
		return new AdminUserResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			user.getUnitId(),
			unit == null ? null : unit.code(),
			unit == null ? null : unit.name(),
			user.getLockedAt() != null,
			user.getLockedAt(),
			mustChangePassword
		);
	}

	private static boolean hasDisallowedControlChars(String value) {
		return value.codePoints().anyMatch(cp ->
			Character.isISOControl(cp) || Character.getType(cp) == Character.FORMAT
		);
	}

	private static boolean isUnicodeSpaceOrSeparator(int cp) {
		return Character.isWhitespace(cp) || Character.isSpaceChar(cp);
	}

	private static boolean hasVisibleText(String value) {
		return value.codePoints().anyMatch(cp -> !isUnicodeSpaceOrSeparator(cp));
	}

	private static String stripUnicodeSpaces(String value) {
		int start = 0;
		int end = value.length();
		while (start < end) {
			int cp = value.codePointAt(start);
			if (!isUnicodeSpaceOrSeparator(cp)) {
				break;
			}
			start += Character.charCount(cp);
		}
		while (end > start) {
			int cp = value.codePointBefore(end);
			if (!isUnicodeSpaceOrSeparator(cp)) {
				break;
			}
			end -= Character.charCount(cp);
		}
		return value.substring(start, end);
	}
}
