import { getMe } from "@cfrms/api-client";
import { clearToken } from "./store.js";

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
 * Khởi tạo trạng thái giao diện ban đầu:
 * nếu đã có Bearer token trong nativeStorage thì mở thẳng màn chính để dùng nháp/hàng đợi offline;
 * chỉ chặn bằng màn loading khi chưa từng có phiên trên máy.
 * @param {{ hasConfigError: boolean, hasStoredToken: boolean }} params
 * @returns {{
 *   status: "idle" | "loading" | "ready" | "error",
 *   me: Record<string, unknown> | null,
 *   error: { code: string, message: string, retryable: boolean } | null,
 *   hasStoredSession: boolean,
 *   syncing: boolean,
 * }}
 */
export function createInitialSessionState({ hasConfigError, hasStoredToken }) {
  if (hasConfigError) {
    return {
      status: "idle",
      me: null,
      error: null,
      hasStoredSession: false,
      syncing: false,
    };
  }
  if (hasStoredToken) {
    return {
      status: "ready",
      me: null,
      error: null,
      hasStoredSession: true,
      syncing: true,
    };
  }
  return {
    status: "loading",
    me: null,
    error: null,
    hasStoredSession: false,
    syncing: true,
  };
}

/**
 * Chuyển trạng thái sau khi gọi GET /api/v1/me ở nền:
 * giữ màn chính mở (và giữ nguyên `prevMe` nếu đã tải được) khi gặp lỗi tạm thời (mạng/5xx/ZALO_UNAVAILABLE);
 * chỉ chặn toàn màn khi chưa có phiên hoặc gặp lỗi vĩnh viễn (ACCOUNT_LOCKED, WRONG_PLATFORM).
 * @param {{ status: "ready", me: Record<string, unknown> } | { status: "error", code: string, message: string, retryable: boolean }} outcome
 * @param {{ hasStoredToken: boolean, prevMe?: Record<string, unknown> | null }} params
 * @returns {{
 *   status: "idle" | "loading" | "ready" | "error",
 *   me: Record<string, unknown> | null,
 *   error: { code: string, message: string, retryable: boolean } | null,
 *   hasStoredSession: boolean,
 *   syncing: boolean,
 * }}
 */
export function resolveSessionStateAfterBootstrap(outcome, { hasStoredToken, prevMe = null }) {
  if (outcome.status === "ready") {
    return {
      status: "ready",
      me: outcome.me,
      error: null,
      hasStoredSession: true,
      syncing: false,
    };
  }

  const errorPayload = {
    code: outcome.code,
    message: outcome.message,
    retryable: outcome.retryable,
  };

  if (outcome.retryable && hasStoredToken) {
    return {
      status: "ready",
      me: prevMe ?? null,
      error: errorPayload,
      hasStoredSession: true,
      syncing: false,
    };
  }

  return {
    status: "error",
    me: null,
    error: errorPayload,
    hasStoredSession: false,
    syncing: false,
  };
}

/**
 * Khởi tạo/đồng bộ phiên Người dân bằng cách gọi GET /api/v1/me.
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
    const retryable = isRetryableSessionError(code, result?.status);
    if (!retryable) {
      clearToken();
    }

    return {
      status: "error",
      code,
      message,
      retryable,
    };
  } catch (error) {
    const err = /** @type {any} */ (error);
    const isNetwork = err?.code === "NETWORK_ERROR" || err?.isNetworkError === true;
    const hasExplicitCode = typeof err?.code === "string" && err.code !== "";
    if (!isNetwork && !hasExplicitCode) {
      console.error("Unexpected error during resident session bootstrap:", error);
    }

    const code = isNetwork
      ? "NETWORK_ERROR"
      : hasExplicitCode
        ? err.code
        : "SESSION_BOOTSTRAP_FAILED";
    const rawMessage = typeof err?.message === "string" ? err.message.trim() : "";
    const message =
      hasExplicitCode && rawMessage !== ""
        ? rawMessage
        : code === "ZALO_UNAVAILABLE"
          ? DEFAULT_ZALO_UNAVAILABLE_MESSAGE
          : DEFAULT_BOOTSTRAP_ERROR_MESSAGE;
    const retryable = err?.retryable !== false && isRetryableSessionError(code, err?.status);
    if (!retryable) {
      clearToken();
    }

    return {
      status: "error",
      code,
      message,
      retryable,
    };
  }
}
