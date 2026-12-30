/**
 * Lấy Zalo access token qua zmp-sdk (AD-24).
 * Chỉ điểm vào trong src/zalo/bind-sdk.js được import trực tiếp từ zmp-sdk.
 */

/** @type {(() => Promise<string | { accessToken?: string }>) | null} */
let getAccessTokenFn = null;

/** @param {(() => Promise<string | { accessToken?: string }>) | null} fn */
export function bindGetAccessToken(fn) {
  getAccessTokenFn = fn ?? null;
}

/** @returns {boolean} */
export function hasZaloAccessTokenSdk() {
  return getAccessTokenFn !== null;
}

/**
 * Lấy access token hiện tại từ Zalo SDK (không log giá trị token).
 * @returns {Promise<string>}
 */
export async function requestZaloAccessToken() {
  if (!getAccessTokenFn) {
    /** @type {Error & { code?: string, retryable?: boolean }} */
    const err = new Error("Không thể lấy mã truy cập Zalo (SDK chưa sẵn sàng).");
    err.code = "ZALO_ACCESS_TOKEN_UNAVAILABLE";
    err.retryable = true;
    throw err;
  }

  let raw;
  try {
    raw = await getAccessTokenFn();
  } catch (cause) {
    /** @type {Error & { code?: string, retryable?: boolean, cause?: unknown }} */
    const err = new Error("Không thể lấy mã truy cập Zalo. Vui lòng thử lại.");
    err.code = "ZALO_ACCESS_TOKEN_FAILED";
    err.retryable = true;
    err.cause = cause;
    throw err;
  }

  const candidate =
    typeof raw === "string"
      ? raw
      : raw && typeof raw === "object" && typeof raw.accessToken === "string"
        ? raw.accessToken
        : "";

  const token = candidate.trim();
  if (!token) {
    /** @type {Error & { code?: string, retryable?: boolean }} */
    const err = new Error("Không thể lấy mã truy cập Zalo. Vui lòng thử lại.");
    err.code = "ZALO_ACCESS_TOKEN_FAILED";
    err.retryable = true;
    throw err;
  }

  return token;
}
