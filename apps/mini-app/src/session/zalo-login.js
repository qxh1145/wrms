/**
 * Đăng nhập ngầm Người dân bằng Zalo access token (Story 1.8).
 */

import { clientHeadersFor } from "../http/client-headers.js";
import { reportAppVersionTooOld } from "../http/update-gate.js";
import { requestZaloAccessToken } from "../zalo/auth.js";
import { writeToken } from "./store.js";

const ZALO_LOGIN_PATH = "/api/v1/auth/zalo";

/**
 * Gọi getAccessToken() → POST /api/v1/auth/zalo → lưu Bearer token vào nativeStorage.
 * Không tự gửi id/zaloId; danh tính chỉ đọc từ Zalo Graph ở backend.
 * @param {string} baseUrl
 * @returns {Promise<{ token: string, status: number, data: Record<string, unknown> }>}
 */
export async function issueResidentZaloSession(baseUrl) {
  const accessToken = await requestZaloAccessToken();

  let response;
  try {
    response = await fetch(`${baseUrl}${ZALO_LOGIN_PATH}`, {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
        ...clientHeadersFor(ZALO_LOGIN_PATH),
      },
      body: JSON.stringify({ accessToken }),
    });
  } catch (cause) {
    /** @type {Error & { code?: string, isNetworkError?: boolean, retryable?: boolean, cause?: unknown }} */
    const err = new Error("Không thể kết nối tới máy chủ. Vui lòng thử lại.");
    err.code = "NETWORK_ERROR";
    err.isNetworkError = true;
    err.retryable = true;
    err.cause = cause;
    throw err;
  }

  const data = /** @type {Record<string, unknown>} */ (await response.json().catch(() => ({})));
  if (response.status === 426) {
    reportAppVersionTooOld(data);
  }

  if (!response.ok) {
    const code =
      typeof data?.code === "string" && data.code !== ""
        ? data.code
        : `HTTP_${response.status}`;
    const rawMessage = typeof data?.message === "string" ? data.message.trim() : "";
    const message =
      rawMessage !== ""
        ? rawMessage
        : code === "ZALO_UNAVAILABLE" || response.status === 503
          ? "Không thể kết nối tới Zalo lúc này. Vui lòng thử lại sau."
          : "Không thể đăng nhập bằng tài khoản Zalo. Vui lòng thử lại.";

    /** @type {Error & { code?: string, status?: number, body?: unknown, retryable?: boolean }} */
    const err = new Error(message);
    err.code = code;
    err.status = response.status;
    err.body = data;
    err.retryable =
      response.status === 503 ||
      code === "ZALO_UNAVAILABLE" ||
      response.status === 429 ||
      code === "TOO_MANY_REQUESTS" ||
      response.status >= 500 ||
      response.status === 401;
    throw err;
  }

  const token = data?.token;
  if (typeof token !== "string" || token.length === 0) {
    /** @type {Error & { code?: string, retryable?: boolean }} */
    const err = new Error("Phản hồi đăng nhập Zalo không hợp lệ.");
    err.code = "INVALID_LOGIN_RESPONSE";
    err.retryable = true;
    throw err;
  }

  writeToken(token);
  return { token, status: response.status, data };
}
