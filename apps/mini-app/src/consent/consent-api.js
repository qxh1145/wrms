import {
  acceptResidentConsent as defaultAcceptResidentConsent,
  getResidentConsent as defaultGetResidentConsent,
} from "@cfrms/api-client";

/**
 * @typedef {{
 *   version: number,
 *   content: string,
 *   consented: boolean,
 *   consentedAt: string | null,
 * }} ResidentConsent
 */

/**
 * @param {unknown} data
 * @param {number} status
 * @returns {string}
 */
function errorMessageFrom(data, status) {
  if (
    data &&
    typeof data === "object" &&
    "message" in data &&
    typeof data.message === "string" &&
    data.message.trim() !== ""
  ) {
    return data.message;
  }
  return `Yêu cầu thất bại (HTTP ${status}).`;
}

/**
 * @param {unknown} data
 * @returns {string | null}
 */
function errorCodeFrom(data) {
  if (
    data &&
    typeof data === "object" &&
    "code" in data &&
    typeof data.code === "string"
  ) {
    return data.code;
  }
  return null;
}

/**
 * Phân loại lỗi bị ném từ lớp HTTP:
 * - Lỗi mạng thật (isNetworkError / NETWORK_ERROR / AbortError / TimeoutError) → NETWORK_ERROR.
 * - Lỗi nghiệp vụ/phiên có sẵn `code` (vd ACCOUNT_LOCKED, ZALO_UNAVAILABLE) → giữ nguyên `code` & `message`.
 * - Lỗi lạ (vd TypeError do bug code) → ghi `console.error` và trả UNKNOWN_ERROR để không nuốt bug.
 * @param {unknown} error
 * @returns {{ status: number | null, code: string, message: string }}
 */
function classifyThrownError(error) {
  if (error && typeof error === "object") {
    const err = /** @type {{ isNetworkError?: unknown, code?: unknown, name?: unknown, status?: unknown, message?: unknown }} */ (error);
    if (
      err.isNetworkError === true ||
      err.code === "NETWORK_ERROR" ||
      err.name === "AbortError" ||
      err.name === "TimeoutError"
    ) {
      return {
        status: null,
        code: "NETWORK_ERROR",
        message: "Không kết nối được máy chủ. Vui lòng thử lại.",
      };
    }
    if (typeof err.code === "string" && err.code.trim() !== "") {
      return {
        status: typeof err.status === "number" ? err.status : null,
        code: err.code,
        message:
          typeof err.message === "string" && err.message.trim() !== ""
            ? err.message
            : "Yêu cầu thất bại. Vui lòng thử lại.",
      };
    }
  }
  console.error("Unexpected error in consent API call:", error);
  return {
    status: null,
    code: "UNKNOWN_ERROR",
    message: "Đã xảy ra lỗi không mong muốn. Vui lòng thử lại.",
  };
}

/**
 * Tải nội dung đồng ý hiện hành và trạng thái đồng ý của Người dân đang đăng nhập.
 * @param {{ getResidentConsent?: typeof defaultGetResidentConsent }} [deps]
 * @returns {Promise<{
 *   ok: boolean,
 *   consent?: ResidentConsent,
 *   status?: number | null,
 *   code?: string | null,
 *   message?: string,
 * }>}
 */
export async function fetchResidentConsent(deps = {}) {
  const call = deps.getResidentConsent ?? defaultGetResidentConsent;
  try {
    const response = await call();
    if (response.status === 200 && response.data) {
      const data = /** @type {any} */ (response.data);
      return {
        ok: true,
        consent: {
          version: data.version,
          content: data.content,
          consented: Boolean(data.consented),
          consentedAt: data.consentedAt ?? null,
        },
      };
    }
    return {
      ok: false,
      status: response.status,
      code: errorCodeFrom(response.data),
      message: errorMessageFrom(response.data, response.status),
    };
  } catch (error) {
    const classified = classifyThrownError(error);
    return {
      ok: false,
      status: classified.status,
      code: classified.code,
      message: classified.message,
    };
  }
}

/**
 * Gửi chấp thuận cho phiên bản đang hiển thị.
 * @param {number} version
 * @param {{ acceptResidentConsent?: typeof defaultAcceptResidentConsent }} [deps]
 * @returns {Promise<{
 *   ok: boolean,
 *   consent?: ResidentConsent,
 *   outdated?: boolean,
 *   status?: number | null,
 *   code?: string | null,
 *   message?: string,
 * }>}
 */
export async function submitResidentConsent(version, deps = {}) {
  const call = deps.acceptResidentConsent ?? defaultAcceptResidentConsent;
  try {
    const response = await call({ version });
    if (response.status === 200 && response.data) {
      const data = /** @type {any} */ (response.data);
      return {
        ok: true,
        consent: {
          version: data.version,
          content: data.content,
          consented: Boolean(data.consented),
          consentedAt: data.consentedAt ?? null,
        },
      };
    }
    const code = errorCodeFrom(response.data);
    return {
      ok: false,
      outdated: response.status === 409 && code === "CONSENT_VERSION_OUTDATED",
      status: response.status,
      code,
      message: errorMessageFrom(response.data, response.status),
    };
  } catch (error) {
    const classified = classifyThrownError(error);
    return {
      ok: false,
      outdated: false,
      status: classified.status,
      code: classified.code,
      message: classified.message,
    };
  }
}
