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
    return {
      ok: false,
      status: null,
      code: "NETWORK_ERROR",
      message:
        error instanceof Error && error.message
          ? "Không kết nối được máy chủ. Vui lòng thử lại."
          : "Không kết nối được máy chủ.",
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
    return {
      ok: false,
      outdated: false,
      status: null,
      code: "NETWORK_ERROR",
      message:
        error instanceof Error && error.message
          ? "Không kết nối được máy chủ. Vui lòng thử lại."
          : "Không kết nối được máy chủ.",
    };
  }
}
