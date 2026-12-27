package com.cfrms.api.modules.accounts;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.storage.StorageService;

/**
 * Shared validation, error translation, and DTO mapping helpers for staff accounts and profiles (Story 1.4, Story 1.7).
 */
final class AdminUserSupport {

	private static final Logger log = LoggerFactory.getLogger(AdminUserSupport.class);

	static final int MIN_USERNAME_LENGTH = 3;
	static final int MAX_USERNAME_LENGTH = 50;
	static final int MAX_FULL_NAME_LENGTH = 120;
	static final int MAX_POSITION_LENGTH = 120;
	static final int MIN_YEAR_OF_BIRTH = 1900;
	static final LocalDate MIN_DATE_OF_BIRTH = LocalDate.of(MIN_YEAR_OF_BIRTH, 1, 1);
	private static final DateTimeFormatter DATE_OF_BIRTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	static final int MAX_PHONE_LENGTH = 20;
	static final int MIN_PHONE_DIGITS = 7;
	static final int MAX_PHONE_DIGITS = 15;
	static final int MAX_EMAIL_LOCAL_LENGTH = 64;
	static final int MAX_EMAIL_LENGTH = 254;
	static final int MAX_PASSWORD_LENGTH = 256;
	static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");
	static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9(][0-9\\s\\-.()]*[0-9]$");
	static final Pattern EMAIL_PATTERN = Pattern.compile(
		"^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"
	);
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

	static String validatePosition(String rawPosition, List<ApiErrorField> errors) {
		if (rawPosition == null) {
			return null;
		}
		if (hasDisallowedControlChars(rawPosition)) {
			errors.add(new ApiErrorField("position", "Chức vụ chứa ký tự không hợp lệ."));
			return null;
		}
		String stripped = stripUnicodeSpaces(rawPosition);
		if (!hasVisibleText(stripped)) {
			return null;
		}
		if (stripped.length() > MAX_POSITION_LENGTH) {
			errors.add(new ApiErrorField("position", "Chức vụ tối đa " + MAX_POSITION_LENGTH + " ký tự."));
		}
		return stripped;
	}

	static Integer validateYearOfBirth(Integer yearOfBirth, int currentYear, List<ApiErrorField> errors) {
		if (yearOfBirth == null) {
			return null;
		}
		if (yearOfBirth < MIN_YEAR_OF_BIRTH || yearOfBirth > currentYear) {
			errors.add(new ApiErrorField(
				"yearOfBirth",
				"Năm sinh phải từ " + MIN_YEAR_OF_BIRTH + " đến " + currentYear + "."
			));
		}
		return yearOfBirth;
	}

	static LocalDate validateDateOfBirth(LocalDate dateOfBirth, LocalDate today, List<ApiErrorField> errors) {
		if (dateOfBirth == null) {
			return null;
		}
		if (dateOfBirth.isBefore(MIN_DATE_OF_BIRTH) || dateOfBirth.isAfter(today)) {
			errors.add(new ApiErrorField(
				"dateOfBirth",
				"Ngày sinh phải từ 01/01/" + MIN_YEAR_OF_BIRTH + " đến " + DATE_OF_BIRTH_FORMATTER.format(today) + "."
			));
		}
		return dateOfBirth;
	}

	static String validatePhone(String rawPhone, List<ApiErrorField> errors) {
		if (rawPhone == null) {
			return null;
		}
		if (hasDisallowedControlChars(rawPhone)) {
			errors.add(new ApiErrorField("phone", "Số điện thoại chứa ký tự không hợp lệ."));
			return null;
		}
		String stripped = stripUnicodeSpaces(rawPhone);
		if (!hasVisibleText(stripped)) {
			return null;
		}
		long digitCount = stripped.chars().filter(ch -> ch >= '0' && ch <= '9').count();
		if (stripped.length() > MAX_PHONE_LENGTH
			|| !PHONE_PATTERN.matcher(stripped).matches()
			|| !hasValidPhonePunctuation(stripped)
			|| digitCount < MIN_PHONE_DIGITS
			|| digitCount > MAX_PHONE_DIGITS) {
			errors.add(new ApiErrorField(
				"phone",
				"Số điện thoại không hợp lệ (tối đa " + MAX_PHONE_LENGTH + " ký tự)."
			));
		}
		return stripped;
	}

	private static boolean hasValidPhonePunctuation(String phone) {
		int depth = 0;
		int digitsInParen = 0;
		boolean prevSeparator = false;
		for (int i = 0; i < phone.length(); i++) {
			char ch = phone.charAt(i);
			if (ch == '(') {
				if (depth > 0) {
					return false;
				}
				depth = 1;
				digitsInParen = 0;
				prevSeparator = false;
			}
			else if (ch == ')') {
				if (depth == 0 || digitsInParen == 0) {
					return false;
				}
				depth = 0;
				prevSeparator = false;
			}
			else if (ch == ' ' || ch == '-' || ch == '.') {
				if (prevSeparator || depth > 0) {
					return false;
				}
				prevSeparator = true;
			}
			else if (ch >= '0' && ch <= '9') {
				if (depth > 0) {
					digitsInParen++;
				}
				prevSeparator = false;
			}
			else if (ch != '+' || i != 0) {
				return false;
			}
		}
		return depth == 0 && !prevSeparator;
	}

	static String validateEmail(String rawEmail, List<ApiErrorField> errors) {
		if (rawEmail == null) {
			return null;
		}
		if (hasDisallowedControlChars(rawEmail)) {
			errors.add(new ApiErrorField("email", "Email chứa ký tự không hợp lệ."));
			return null;
		}
		String stripped = stripUnicodeSpaces(rawEmail);
		if (!hasVisibleText(stripped)) {
			return null;
		}
		int atIndex = stripped.indexOf('@');
		String localPart = atIndex > 0 ? stripped.substring(0, atIndex) : "";
		boolean invalidLocal = localPart.isEmpty()
			|| localPart.length() > MAX_EMAIL_LOCAL_LENGTH
			|| localPart.startsWith(".")
			|| localPart.endsWith(".")
			|| localPart.contains("..");
		if (stripped.length() > MAX_EMAIL_LENGTH
			|| invalidLocal
			|| !EMAIL_PATTERN.matcher(stripped).matches()) {
			errors.add(new ApiErrorField(
				"email",
				"Email không hợp lệ (tối đa " + MAX_EMAIL_LENGTH + " ký tự)."
			));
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

	static String resolveAvatarUrl(UUID avatarImageId, StorageService storageService) {
		if (avatarImageId == null) {
			return null;
		}
		try {
			return storageService.createSignedUrl(avatarImageId);
		}
		catch (BusinessException ex) {
			log.warn("Could not sign avatar imageId={} code={}", avatarImageId, ex.getCode());
			return null;
		}
	}

	static MeResponse toMeResponse(
		UserEntity user,
		boolean mustChangePassword,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService
	) {
		StaffUnitLookupReader.UnitInfo unit =
			user.getRole() == Role.TASK_ASSIGNEE && user.getUnitId() != null
				? unitLookupReader.findById(user.getUnitId()).orElse(null)
				: null;
		return new MeResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			mustChangePassword,
			unit == null ? null : unit.id(),
			unit == null ? null : unit.code(),
			unit == null ? null : unit.name(),
			user.getPosition(),
			user.getYearOfBirth(),
			user.getDateOfBirth(),
			user.getPhone(),
			user.getEmail(),
			resolveAvatarUrl(user.getAvatarImageId(), storageService),
			user.getRegisteredAt()
		);
	}

	static AdminUserResponse toResponse(
		UserEntity user,
		StaffUnitLookupReader.UnitInfo unit,
		boolean mustChangePassword,
		String avatarUrl
	) {
		return new AdminUserResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			user.getUnitId(),
			unit == null ? null : unit.code(),
			unit == null ? null : unit.name(),
			user.getPosition(),
			user.getYearOfBirth(),
			user.getDateOfBirth(),
			user.getPhone(),
			user.getEmail(),
			avatarUrl,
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
