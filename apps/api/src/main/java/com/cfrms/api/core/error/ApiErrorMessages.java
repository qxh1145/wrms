package com.cfrms.api.core.error;

/**
 * Default Vietnamese messages for technical errors. Modules should prefer explicit
 * messages on {@link BusinessException}; these cover framework and security paths.
 */
public final class ApiErrorMessages {

	public static final String VALIDATION_FAILED = "Dữ liệu gửi lên không hợp lệ.";
	public static final String MALFORMED_REQUEST = "Nội dung yêu cầu không đọc được.";
	public static final String UNAUTHENTICATED = "Bạn chưa đăng nhập.";
	public static final String INVALID_CREDENTIALS = "Tên đăng nhập hoặc mật khẩu không đúng.";
	public static final String FORBIDDEN = "Bạn không có quyền thực hiện thao tác này.";
	public static final String WRONG_PLATFORM = "Tài khoản không dùng được trên nền tảng này.";
	public static final String ACCOUNT_LOCKED = "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.";
	public static final String PASSWORD_CHANGE_REQUIRED = "Tài khoản cần đổi mật khẩu trước khi tiếp tục sử dụng hệ thống.";
	public static final String NOT_FOUND = "Không tìm thấy tài nguyên yêu cầu.";
	public static final String METHOD_NOT_ALLOWED = "Phương thức HTTP không được hỗ trợ cho đường dẫn này.";
	public static final String NOT_ACCEPTABLE = "Máy chủ không thể trả về định dạng được chấp nhận.";
	public static final String CONFLICT = "Yêu cầu xung đột với trạng thái hiện tại.";
	public static final String ALREADY_EXISTS = "Giá trị đã tồn tại trong hệ thống.";
	public static final String UNIT_HAS_ASSIGNEES = "Đơn vị vẫn còn Cán bộ phòng ban chưa bị khóa.";
	public static final String PILOT_DOMAIN_PROTECTED = "Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị.";
	public static final String INVALID_STATE = "Thao tác không hợp lệ ở trạng thái hiện tại.";
	public static final String CANNOT_LOCK_SELF = "Không thể tự khóa tài khoản của chính mình.";
	public static final String GROUP_MERGED = "Nhóm phản ánh đã được gộp vào nhóm khác.";
	public static final String IDEMPOTENCY_KEY_REUSED = "Khóa chống gửi trùng đã được dùng cho nội dung khác.";
	public static final String CONSENT_VERSION_OUTDATED = "Nội dung đồng ý đã được cập nhật lên phiên bản mới. Vui lòng xem lại trước khi đồng ý.";
	public static final String UPLOAD_EXPIRED = "Ảnh tải lên đã hết hạn hoặc không còn tồn tại.";
	public static final String UNSUPPORTED_MEDIA_TYPE = "Kiểu nội dung không được hỗ trợ.";
	public static final String PAYLOAD_TOO_LARGE = "Dung lượng yêu cầu vượt quá giới hạn cho phép.";
	public static final String APP_VERSION_TOO_OLD = "Phiên bản ứng dụng đã cũ. Vui lòng cập nhật.";
	public static final String LOGIN_LOCKED = "Đăng nhập sai 5 lần liên tiếp. Thử lại sau 15 phút.";
	public static final String TOO_MANY_REQUESTS = "Quá nhiều yêu cầu. Vui lòng thử lại sau.";
	public static final String ZALO_UNAVAILABLE = "Không thể kết nối tới Zalo lúc này. Vui lòng thử lại sau.";
	public static final String INTERNAL_ERROR = "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.";
	public static final String MISSING_PARAMETER = "Thiếu tham số bắt buộc.";
	public static final String INVALID_PARAMETER = "Tham số không hợp lệ.";
	/** Generic 4xx body when no dedicated {@link ApiErrorCode} maps to the HTTP status. */
	public static final String CLIENT_ERROR = "Yêu cầu không thể được xử lý.";

	private ApiErrorMessages() {
	}

	public static String forCode(ApiErrorCode code) {
		return switch (code) {
			case VALIDATION_FAILED -> VALIDATION_FAILED;
			case MALFORMED_REQUEST -> MALFORMED_REQUEST;
			case UNAUTHENTICATED -> UNAUTHENTICATED;
			case FORBIDDEN -> FORBIDDEN;
			case WRONG_PLATFORM -> WRONG_PLATFORM;
			case ACCOUNT_LOCKED -> ACCOUNT_LOCKED;
			case PASSWORD_CHANGE_REQUIRED -> PASSWORD_CHANGE_REQUIRED;
			case NOT_FOUND -> NOT_FOUND;
			case METHOD_NOT_ALLOWED -> METHOD_NOT_ALLOWED;
			case NOT_ACCEPTABLE -> NOT_ACCEPTABLE;
			case CONFLICT -> CONFLICT;
			case ALREADY_EXISTS -> ALREADY_EXISTS;
			case UNIT_HAS_ASSIGNEES -> UNIT_HAS_ASSIGNEES;
			case PILOT_DOMAIN_PROTECTED -> PILOT_DOMAIN_PROTECTED;
			case INVALID_STATE -> INVALID_STATE;
			case CANNOT_LOCK_SELF -> CANNOT_LOCK_SELF;
			case GROUP_MERGED -> GROUP_MERGED;
			case IDEMPOTENCY_KEY_REUSED -> IDEMPOTENCY_KEY_REUSED;
			case CONSENT_VERSION_OUTDATED -> CONSENT_VERSION_OUTDATED;
			case UPLOAD_EXPIRED -> UPLOAD_EXPIRED;
			case UNSUPPORTED_MEDIA_TYPE -> UNSUPPORTED_MEDIA_TYPE;
			case PAYLOAD_TOO_LARGE -> PAYLOAD_TOO_LARGE;
			case APP_VERSION_TOO_OLD -> APP_VERSION_TOO_OLD;
			case LOGIN_LOCKED -> LOGIN_LOCKED;
			case TOO_MANY_REQUESTS -> TOO_MANY_REQUESTS;
			case ZALO_UNAVAILABLE -> ZALO_UNAVAILABLE;
			case CLIENT_ERROR -> CLIENT_ERROR;
			case INTERNAL_ERROR -> INTERNAL_ERROR;
		};
	}
}
