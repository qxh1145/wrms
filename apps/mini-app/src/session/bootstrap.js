import { getMe } from "@cfrms/api-client";

const DEFAULT_ZALO_UNAVAILABLE_MESSAGE =
  "Không thể kết nối tới Zalo lúc này. Vui lòng thử lại sau.";
const DEFAULT_BOOTSTRAP_ERROR_MESSAGE =
  "Không thể kết nối tài khoản Zalo. Vui lòng thử lại.";

/**
 * Xác định lỗi khởi tạo phiên có cho phép người dùng bấm "Thử lại" hay không.
 * Lỗi tài khoản bị khóa hoặc sai nền tảng là vĩnh viễn đối với phiên hiện tại.
 * @param {string} code
 * @param {number | undefined} status
 * @returns {boolean}
 */
function isRetryableSessionError(code, status) {
  if (
    code === "ACCOUNT_LOCKED" ||
    code === "WRONG_PLATFORM" ||
    status === 403 ||
    status === 400
  ) {
    return false;
  }
  return true;
}

/**
 * Trả về tiêu đề màn lỗi phù hợp với mã lỗi khởi tạo phiên.
 * @param {string | undefined} code
 * @returns {string}
 */
export function sessionErrorHeading(code) {
  switch (code) {
    case "ACCOUNT_LOCKED":
      return "Tài khoản đã bị khóa";
    case "WRONG_PLATFORM":
      return "Không hỗ trợ nền tảng này";
    case "ZALO_UNAVAILABLE":
    case "NETWORK_ERROR":
    case "ZALO_ACCESS_TOKEN_FAILED":
    case "ZALO_ACCESS_TOKEN_UNAVAILABLE":
      return "Không thể kết nối Zalo";
    default:
      return "Không thể đăng nhập";
  }
}

/**
 * Khởi tạo phiên Người dân bằng cách gọi GET /api/v1/me.
 * HTTP adapter tự gọi getAccessToken() và POST /api/v1/auth/zalo nếu chưa có phiên hoặc bị 401.
 * Người dân chưa đăng ký (registeredAt == null) vẫn vào được màn hình chính.
 *
 * @param {{ fetchMe?: () => Promise<{ status: number, data?: Record<string, unknown> }> }} [options]
 * @returns {Promise<
 *   | { status: "ready", me: Record<string, unknown> }
 *   | { status: "error", code: string, message: string, retryable: boolean }
 * >}
 */
export async function bootstrapResidentSession(options = {}) {
  const fetchMe = options.fetchMe ?? getMe;

  try {
    const result = /** @type {{ status: number, data?: any }} */ (await fetchMe());
    if (result?.status === 200 && result.data) {
      return {
        status: "ready",
        me: result.data,
      };
    }

    const body = result?.data;
    const code =
      typeof body?.code === "string" && body.code !== ""
        ? body.code
        : `HTTP_${result?.status ?? "ERROR"}`;
    const rawMessage = typeof body?.message === "string" ? body.message.trim() : "";
    const message =
      rawMessage !== ""
        ? rawMessage
        : code === "ZALO_UNAVAILABLE" || result?.status === 503
          ? DEFAULT_ZALO_UNAVAILABLE_MESSAGE
          : DEFAULT_BOOTSTRAP_ERROR_MESSAGE;

    return {
      status: "error",
      code,
      message,
      retryable: isRetryableSessionError(code, result?.status),
    };
  } catch (error) {
    const err = /** @type {any} */ (error);
    const code =
      typeof err?.code === "string" && err.code !== ""
        ? err.code
        : "SESSION_BOOTSTRAP_FAILED";
    const rawMessage = typeof err?.message === "string" ? err.message.trim() : "";
    const message =
      rawMessage !== ""
        ? rawMessage
        : code === "ZALO_UNAVAILABLE"
          ? DEFAULT_ZALO_UNAVAILABLE_MESSAGE
          : DEFAULT_BOOTSTRAP_ERROR_MESSAGE;

    return {
      status: "error",
      code,
      message,
      retryable: err?.retryable !== false && isRetryableSessionError(code, err?.status),
    };
  }
}
