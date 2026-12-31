import { getMe, registerResidentPhone } from "@cfrms/api-client";
import { requestZaloAccessToken } from "../zalo/auth.js";
import { requestPhoneToken } from "../zalo/phone.js";

/**
 * @typedef {"denied" | "sdk-unavailable" | "token-empty" | "sdk-error" | "network" | "expired" | "unavailable" | "rate-limited" | "registered-unsynced" | "done"} RegistrationOutcome
 * @typedef {import("@cfrms/api-client").MeResponse} MeResponse
 * @typedef {MeResponse & { phone?: string }} ResidentSessionMe
 */

let inFlight = false;
/** Số từ `ResidentPhoneResponse` sau POST thành công. GET /me không trả phone. */
let postedPhone = /** @type {string | null} */ (null);

/**
 * Hoàn tất đăng ký ZALO ở bước 2a. Gọi Graph ngay (D5). Không log token.
 * @param {{
 *   requestPhoneToken?: typeof requestPhoneToken,
 *   requestAccessToken?: typeof requestZaloAccessToken,
 *   postPhone?: typeof registerResidentPhone,
 *   fetchMe?: typeof getMe,
 * }} [deps]
 * @returns {Promise<{ outcome: RegistrationOutcome, me?: ResidentSessionMe }>}
 */
export async function submitZaloPhone(deps = {}) {
  if (inFlight) {
    return { outcome: "sdk-error" };
  }
  inFlight = true;
  try {
    return await submitZaloPhoneOnce(deps);
  } finally {
    inFlight = false;
  }
}

/**
 * Chỉ thử lại GET /me sau khi POST đã thành công (D11).
 * @param {{ fetchMe?: typeof getMe }} [deps]
 * @returns {Promise<{ outcome: RegistrationOutcome, me?: ResidentSessionMe }>}
 */
export async function syncRegisteredMe(deps = {}) {
  const fetchMe = deps.fetchMe ?? getMe;
  try {
    const meResult = await fetchMe();
    if (meResult.status === 200 && meResult.data?.registeredAt) {
      return {
        outcome: /** @type {RegistrationOutcome} */ ("done"),
        me: withPostedPhone(meResult.data),
      };
    }
    return { outcome: /** @type {RegistrationOutcome} */ ("registered-unsynced") };
  } catch {
    return { outcome: /** @type {RegistrationOutcome} */ ("registered-unsynced") };
  }
}

/**
 * Chỉ lấy phone từ ResidentPhoneResponse. Không đọc phone trên MeResponse.
 * @param {unknown} data
 * @returns {string | null}
 */
function phoneFromResidentPhoneResponse(data) {
  if (!data || typeof data !== "object") {
    return null;
  }
  if (!("phone" in data) || typeof data.phone !== "string" || data.phone === "") {
    return null;
  }
  return data.phone;
}

/**
 * @param {MeResponse} me
 * @returns {ResidentSessionMe}
 */
function withPostedPhone(me) {
  if (!postedPhone) {
    return me;
  }
  return { ...me, phone: postedPhone };
}

/**
 * @param {{
 *   requestPhoneToken?: typeof requestPhoneToken,
 *   requestAccessToken?: typeof requestZaloAccessToken,
 *   postPhone?: typeof registerResidentPhone,
 *   fetchMe?: typeof getMe,
 * }} deps
 * @returns {Promise<{ outcome: RegistrationOutcome, me?: ResidentSessionMe }>}
 */
async function submitZaloPhoneOnce(deps) {
  const takePhoneToken = deps.requestPhoneToken ?? requestPhoneToken;
  const takeAccessToken = deps.requestAccessToken ?? requestZaloAccessToken;
  const postPhone = deps.postPhone ?? registerResidentPhone;
  const fetchMe = deps.fetchMe ?? getMe;

  const phone = /** @type {import("../zalo/phone.js").PhoneTokenResult} */ (await takePhoneToken());
  if (phone.ok !== true) {
    return { outcome: phone.reason };
  }

  let accessToken;
  try {
    accessToken = await takeAccessToken();
  } catch (error) {
    const code = error && typeof error === "object" ? error.code : "";
    if (code === "NETWORK_ERROR") {
      return { outcome: "network" };
    }
    return { outcome: "sdk-error" };
  }

  let postResult;
  try {
    postResult = await postPhone({
      accessToken,
      phoneToken: phone.token,
    });
  } catch (error) {
    const code = error && typeof error === "object" ? error.code : "";
    if (code === "NETWORK_ERROR" || (error && error.isNetworkError)) {
      return { outcome: "network" };
    }
    return { outcome: "unavailable" };
  }

  if (postResult.status === 429) {
    return { outcome: "rate-limited" };
  }
  const errorPayload = /** @type {{ code?: string }} */ (postResult.data ?? {});
  if (postResult.status === 400 && errorPayload.code === "ZALO_PHONE_TOKEN_INVALID") {
    return { outcome: "expired" };
  }
  if (postResult.status === 503 || errorPayload.code === "ZALO_UNAVAILABLE") {
    return { outcome: "unavailable" };
  }
  if (postResult.status !== 200) {
    return { outcome: "unavailable" };
  }

  postedPhone = phoneFromResidentPhoneResponse(postResult.data);

  return syncRegisteredMe({ fetchMe });
}

/** Chỉ dùng trong unit test. */
export function resetRegistrationFlightForTests() {
  inFlight = false;
  postedPhone = null;
}
