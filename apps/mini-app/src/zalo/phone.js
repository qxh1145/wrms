/**
 * Lấy token số điện thoại Zalo (Story 1.9 / AD-24).
 * Không log token. Chỉ mã từ chối bảo thủ mới là denied (Q12).
 */

/** @type {(() => Promise<{ token?: string, number?: string }>) | null} */
let getPhoneNumberFn = null;

const DENIED_CODES = new Set([-201, -202, -2002, "-201", "-202", "-2002"]);

/** @param {(() => Promise<{ token?: string, number?: string }>) | null} fn */
export function bindGetPhoneNumber(fn) {
  getPhoneNumberFn = fn ?? null;
}

/** @returns {boolean} */
export function hasPhoneNumberSdk() {
  return getPhoneNumberFn !== null;
}

/**
 * @typedef {"denied" | "sdk-unavailable" | "token-empty" | "sdk-error" | "network"} PhoneTokenFailure
 * @typedef {{ ok: true, token: string } | { ok: false, reason: PhoneTokenFailure }} PhoneTokenResult
 */

/**
 * @param {unknown} error
 * @returns {PhoneTokenFailure}
 */
export function classifyPhoneSdkError(error) {
  if (!error || typeof error !== "object") {
    return "sdk-error";
  }
  const record = /** @type {{ code?: unknown, message?: unknown, error?: unknown }} */ (error);
  const code = record.code ?? record.error;
  if (DENIED_CODES.has(/** @type {any} */ (code))) {
    return "denied";
  }
  const message = typeof record.message === "string" ? record.message.toLowerCase() : "";
  if (
    message.includes("network") ||
    message.includes("timeout") ||
    message.includes("mất mạng") ||
    code === "NETWORK_ERROR"
  ) {
    return "network";
  }
  if (
    code === "CLIENT_UNSUPPORTED" ||
    code === -1404 ||
    message.includes("not support") ||
    message.includes("không hỗ trợ")
  ) {
    return "sdk-unavailable";
  }
  return "sdk-error";
}

/**
 * @returns {Promise<PhoneTokenResult>}
 */
export async function requestPhoneToken() {
  if (!getPhoneNumberFn) {
    return { ok: false, reason: "sdk-unavailable" };
  }

  let raw;
  try {
    raw = await getPhoneNumberFn();
  } catch (error) {
    return { ok: false, reason: classifyPhoneSdkError(error) };
  }

  const token =
    raw && typeof raw === "object" && typeof raw.token === "string" ? raw.token.trim() : "";
  if (!token) {
    return { ok: false, reason: "token-empty" };
  }
  return { ok: true, token };
}
