/**
 * Khung kiểm đồng ý xử lý dữ liệu cá nhân dùng chung cho luồng gửi phản ánh (Story 2.1, 2.4, 2.8).
 *
 * - Trước khi gửi: gọi `ensureConsentBeforeSubmit`; chưa đồng ý thì mở bước đồng ý,
 *   từ chối thì không gửi và giữ nguyên bản nháp.
 * - Khi gửi lại từ hàng đợi gặp 409 `CONSENT_REQUIRED`: gọi `flushCommandWithConsent`
 *   để giữ bản nháp + lệnh trong hàng đợi, mở bước đồng ý, đồng ý xong gửi lại cùng `Idempotency-Key`.
 * - Khi chấp thuận gặp 409 `CONSENT_VERSION_OUTDATED`: gọi `acceptConsentWithReload`
 *   để tự động tải lại nội dung và phiên bản mới nhất.
 */

import { fetchResidentConsent, submitResidentConsent } from "./consent-api.js";

/**
 * @typedef {import('./consent-api.js').ResidentConsent} ResidentConsent
 */

/**
 * @param {{
 *   version: number,
 *   submitConsent?: (version: number) => ReturnType<typeof submitResidentConsent>,
 *   fetchConsent?: () => ReturnType<typeof fetchResidentConsent>,
 * }} params
 * @returns {Promise<{
 *   ok: boolean,
 *   consent?: ResidentConsent,
 *   outdated?: boolean,
 *   refreshedConsent?: ResidentConsent | null,
 *   reloadError?: string | null,
 *   code?: string | null,
 *   message?: string,
 * }>}
 */
export async function acceptConsentWithReload(params) {
  const submitFn = params.submitConsent ?? submitResidentConsent;
  const fetchFn = params.fetchConsent ?? fetchResidentConsent;

  const result = await submitFn(params.version);
  if (result.ok) {
    return result;
  }
  if (!result.outdated) {
    return {
      ok: false,
      outdated: false,
      code: result.code,
      message: result.message,
    };
  }
  const reloaded = await fetchFn();
  if (reloaded.ok) {
    return {
      ok: false,
      outdated: true,
      refreshedConsent: reloaded.consent,
      reloadError: null,
      message: result.message,
    };
  }
  return {
    ok: false,
    outdated: true,
    refreshedConsent: null,
    reloadError: reloaded.message,
    message: result.message,
  };
}

/**
 * Kiểm đồng ý trước khi gửi lệnh:
 * - Đã đồng ý phiên bản hiện hành → chạy `onSubmit()` ngay, không mở bước đồng ý.
 * - Chưa đồng ý → mở bước đồng ý qua `requestConsent(consent)`; chỉ chạy `onSubmit()` khi `{ agreed: true }`.
 * - Không đồng ý → không gọi `onSubmit()`, giữ nguyên bản nháp.
 *
 * @template T
 * @param {{
 *   fetchConsent?: () => ReturnType<typeof fetchResidentConsent>,
 *   requestConsent: (consent: ResidentConsent) => Promise<{ agreed: boolean, consent?: ResidentConsent }>,
 *   onSubmit: () => Promise<T>,
 * }} params
 * @returns {Promise<{
 *   ok: boolean,
 *   prompted?: boolean,
 *   result?: T,
 *   reason?: "declined" | "fetch_error",
 *   error?: string,
 * }>}
 */
export async function ensureConsentBeforeSubmit(params) {
  const fetchFn = params.fetchConsent ?? fetchResidentConsent;
  const check = await fetchFn();
  if (!check.ok) {
    return { ok: false, reason: "fetch_error", error: check.message };
  }
  if (check.consent.consented) {
    const result = await params.onSubmit();
    return { ok: true, prompted: false, result };
  }
  const decision = await params.requestConsent(check.consent);
  if (!decision?.agreed) {
    return { ok: false, reason: "declined" };
  }
  const result = await params.onSubmit();
  return { ok: true, prompted: true, result };
}

/**
 * Gửi lại lệnh từ hàng đợi; nếu backend trả `409 CONSENT_REQUIRED`, giữ nguyên lệnh (cùng
 * `Idempotency-Key` và các `uploadId`), mở bước đồng ý, và đồng ý xong gửi lại cùng khóa.
 *
 * @param {{
 *   queue: { flush: (command: any, runtime?: any) => Promise<any> },
 *   command: any,
 *   runtime?: any,
 *   fetchConsent?: () => ReturnType<typeof fetchResidentConsent>,
 *   requestConsent: (consent: ResidentConsent) => Promise<{ agreed: boolean, consent?: ResidentConsent }>,
 * }} params
 */
export async function flushCommandWithConsent(params) {
  const fetchFn = params.fetchConsent ?? fetchResidentConsent;
  const first = await params.queue.flush(params.command, params.runtime);
  if (first.ok || first.reason !== "consent_required") {
    return { ...first, promptedConsent: false };
  }

  const check = await fetchFn();
  if (!check.ok) {
    return {
      ok: false,
      reason: "consent_fetch_error",
      command: first.command,
      error: check.message,
      promptedConsent: false,
    };
  }

  // Nếu người dùng đã đồng ý ở phiên/tab khác rồi thì không hiện lại, gửi lại luôn.
  if (!check.consent.consented) {
    const decision = await params.requestConsent(check.consent);
    if (!decision?.agreed) {
      return {
        ok: false,
        reason: "consent_declined",
        command: first.command,
        promptedConsent: true,
      };
    }
  }

  const retry = await params.queue.flush(first.command, params.runtime);
  return { ...retry, promptedConsent: !check.consent.consented };
}
