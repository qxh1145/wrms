import { registerHttpAdapter } from "@cfrms/api-client";
import { isDevSessionEnabled } from "../config/env.js";
import { issueResidentDevSession } from "../session/dev-session.js";
import { issueResidentZaloSession } from "../session/zalo-login.js";
import { clearToken, readToken } from "../session/store.js";
import { hasZaloAccessTokenSdk } from "../zalo/auth.js";
import { getApiBaseUrl } from "./base-url.js";
import { clientHeadersFor } from "./client-headers.js";
import { reportAppVersionTooOld } from "./update-gate.js";

function mergeHeaders(base, extra) {
  const headers = new Headers(base);
  for (const [key, value] of Object.entries(extra)) {
    if (value != null && value !== "") {
      headers.set(key, value);
    }
  }
  return headers;
}

async function parseBody(response) {
  const text = await response.text();
  if (!text) {
    return null;
  }
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

/** @type {Promise<{ token: string, status: number }>|null} */
let pendingSession = null;

/**
 * Chọn nguồn cấp phiên RESIDENT: dev-session khi VITE_DEV_SESSION=1,
 * ngược lại dùng đăng nhập ngầm Zalo (Story 1.8).
 * @param {string} baseUrl
 */
function mintResidentSession(baseUrl) {
  if (isDevSessionEnabled()) {
    return issueResidentDevSession(baseUrl);
  }
  if (hasZaloAccessTokenSdk()) {
    return issueResidentZaloSession(baseUrl);
  }
  /** @type {Error & { code?: string }} */
  const err = new Error(
    "Chưa có phiên đăng nhập: chưa gắn SDK Zalo và VITE_DEV_SESSION khác 1.",
  );
  err.code = "SESSION_UNAVAILABLE";
  throw err;
}

/**
 * Đảm bảo có Bearer phiên RESIDENT. Nếu token mất → mint lại.
 * Các request đồng thời dùng chung một lần mint.
 * @param {string} [baseUrl]
 * @returns {Promise<{ token: string, minted: boolean, mintStatus?: number }>}
 */
export async function ensureResidentSession(baseUrl = getApiBaseUrl()) {
  const existing = readToken();
  if (existing) {
    return { token: existing, minted: false };
  }
  if (!pendingSession) {
    pendingSession = Promise.resolve()
      .then(() => mintResidentSession(baseUrl))
      .finally(() => {
        pendingSession = null;
      });
  }
  const minted = await pendingSession;
  return { token: minted.token, minted: true, mintStatus: minted.status };
}

/**
 * Gọi HTTP một lần với Bearer + X-Client + X-App-Version (trừ /health, /files).
 * Không đặt Content-Type khi body là FormData (để runtime tự gắn boundary).
 * @param {string} url
 * @param {RequestInit} [init]
 * @param {{ baseUrl?: string, token?: string|null }} [opts]
 */
export async function shellFetch(url, init = {}, opts = {}) {
  const baseUrl = opts.baseUrl;
  const token = opts.token;
  const root = baseUrl ?? getApiBaseUrl();
  const absolute = url.startsWith("http") ? url : `${root}${url}`;
  const bearer = token === undefined ? readToken() : token;
  const headers = mergeHeaders(init?.headers, {
    Accept: "application/json",
    ...clientHeadersFor(absolute),
    ...(bearer ? { Authorization: `Bearer ${bearer}` } : {}),
  });
  if (typeof FormData !== "undefined" && init?.body instanceof FormData) {
    headers.delete("Content-Type");
  }
  let response;
  try {
    response = await fetch(absolute, {
      ...init,
      headers,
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
  const data = await parseBody(response);
  if (response.status === 426) {
    reportAppVersionTooOld(data);
  }
  return {
    data,
    status: response.status,
    headers: response.headers,
    ok: response.ok,
    usedToken: bearer ?? null,
  };
}

/**
 * Mint phiên nếu cần; khi 401 thì cấp phiên lại và thử lại đúng một lần.
 * Chỉ xóa token nếu nó vẫn là token vừa bị từ chối, để không xóa phiên mới của request khác.
 * @param {string} url
 * @param {RequestInit} [init]
 * @param {{ baseUrl?: string }} [options]
 */
export async function authenticatedShellFetch(url, init = {}, options = {}) {
  const baseUrl = options.baseUrl ?? getApiBaseUrl();
  await ensureResidentSession(baseUrl);

  let attempt = 0;
  for (;;) {
    const result = await shellFetch(url, init, { baseUrl });
    if (result.status !== 401 || attempt >= 1) {
      return result;
    }
    if (readToken() === result.usedToken) {
      clearToken();
    }
    await ensureResidentSession(baseUrl);
    attempt += 1;
  }
}

/**
 * Đăng ký adapter cho `@cfrms/api-client`.
 * @param {{ baseUrl?: string }} [options]
 */
export function installMiniAppHttpAdapter(options = {}) {
  const baseUrl = options.baseUrl ?? getApiBaseUrl();

  registerHttpAdapter(async (url, init) => {
    const result = await authenticatedShellFetch(url, init ?? {}, { baseUrl });
    return /** @type {any} */ ({
      data: result.data,
      status: result.status,
      headers: result.headers,
    });
  });

  return { baseUrl };
}
