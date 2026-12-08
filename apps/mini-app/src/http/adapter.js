import { registerHttpAdapter } from "@cfrms/api-client";
import { issueResidentDevSession } from "../session/dev-session.js";
import { clearToken, readToken } from "../session/store.js";
import { getApiBaseUrl } from "./base-url.js";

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

/**
 * Đảm bảo có Bearer phiên thử RESIDENT. Nếu token mất → mint lại.
 * @param {string} [baseUrl]
 * @returns {Promise<{ token: string, minted: boolean, mintStatus?: number }>}
 */
export async function ensureResidentSession(baseUrl = getApiBaseUrl()) {
  const existing = readToken();
  if (existing) {
    return { token: existing, minted: false };
  }
  const minted = await issueResidentDevSession(baseUrl);
  return { token: minted.token, minted: true, mintStatus: minted.status };
}

/**
 * Gọi HTTP một lần với Bearer + X-Client: mini_app.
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
    "X-Client": "mini_app",
    ...(bearer ? { Authorization: `Bearer ${bearer}` } : {}),
  });
  if (typeof FormData !== "undefined" && init?.body instanceof FormData) {
    headers.delete("Content-Type");
  }
  const response = await fetch(absolute, {
    ...init,
    headers,
  });
  const data = await parseBody(response);
  return {
    data,
    status: response.status,
    headers: response.headers,
    ok: response.ok,
  };
}

/**
 * Mint phiên nếu cần; khi 401 thì xóa token, mint lại, thử lại đúng một lần.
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
    clearToken();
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
