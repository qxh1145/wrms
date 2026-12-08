/**
 * Bản nháp theo kết quả S8 (08/12/2026):
 * - Chữ và vị trí còn sau đóng Mini App / tắt Zalo → khôi phục.
 * - filePath (blob URL) không dùng lại được → không lưu / không khôi phục.
 * - Không lưu base64 ảnh (đầy nativeStorage ~5 MB).
 * - Ảnh đã upload: giữ uploadId; ảnh chưa upload: bắt chọn lại trước khi gửi.
 */

export const DRAFT_KEY = "cfrms.report_draft";

/**
 * @typedef {{ id: string, source: string, uploadId: string|null }} DraftImage
 * @typedef {{
 *   text: string,
 *   location: { lat: number, lng: number }|null,
 *   images: DraftImage[],
 *   updatedAt: string|null,
 * }} Draft
 */

/**
 * Loại bỏ filePath / blob URL / base64 / Blob khỏi dữ liệu nháp.
 * @param {unknown} raw
 * @returns {Draft}
 */
export function sanitizeDraft(raw) {
  const empty = {
    text: "",
    location: null,
    images: [],
    updatedAt: null,
  };
  if (raw == null || typeof raw !== "object") {
    return empty;
  }
  /** @type {Record<string, unknown>} */
  const input = /** @type {Record<string, unknown>} */ (raw);

  const text = typeof input.text === "string" ? input.text : "";

  let location = null;
  if (
    input.location &&
    typeof input.location === "object" &&
    typeof /** @type {{ lat?: unknown }} */ (input.location).lat === "number" &&
    typeof /** @type {{ lng?: unknown }} */ (input.location).lng === "number"
  ) {
    location = {
      lat: /** @type {{ lat: number }} */ (input.location).lat,
      lng: /** @type {{ lng: number }} */ (input.location).lng,
    };
  }

  const images = Array.isArray(input.images)
    ? input.images
        .filter((img) => img && typeof img === "object")
        .map((img) => {
          const row = /** @type {Record<string, unknown>} */ (img);
          const uploadId =
            typeof row.uploadId === "string" && row.uploadId.trim() !== ""
              ? row.uploadId
              : null;
          return {
            id: typeof row.id === "string" ? row.id : String(row.id ?? ""),
            source: typeof row.source === "string" ? row.source : "LIBRARY",
            uploadId,
          };
        })
        .filter((img) => img.id !== "")
    : [];

  return {
    text,
    location,
    images,
    updatedAt:
      typeof input.updatedAt === "string" ? input.updatedAt : null,
  };
}

/**
 * Ảnh trong nháp chưa có uploadId → phải chọn lại trước khi gửi.
 * @param {Draft} draft
 * @returns {DraftImage[]}
 */
export function imagesNeedingRepick(draft) {
  return (draft.images ?? []).filter((img) => !img.uploadId);
}

/** @param {Draft} draft */
export function canSubmitDraft(draft) {
  return imagesNeedingRepick(draft).length === 0;
}

/**
 * @param {import('../queue/kv-store.js').KvStore} kv
 * @param {Partial<Draft> & { text?: string, location?: Draft['location'], images?: DraftImage[] }} draft
 */
export async function saveDraft(kv, draft) {
  const sanitized = sanitizeDraft({
    ...draft,
    updatedAt: new Date().toISOString(),
  });
  await kv.setItem(DRAFT_KEY, JSON.stringify(sanitized));
  return sanitized;
}

/**
 * @param {import('../queue/kv-store.js').KvStore} kv
 * @returns {Promise<Draft|null>}
 */
export async function loadDraft(kv) {
  const raw = await kv.getItem(DRAFT_KEY);
  if (raw == null || raw === "") {
    return null;
  }
  try {
    return sanitizeDraft(JSON.parse(raw));
  } catch {
    return sanitizeDraft(null);
  }
}

/** @param {import('../queue/kv-store.js').KvStore} kv */
export async function clearDraft(kv) {
  await kv.removeItem(DRAFT_KEY);
}

/**
 * Snapshot JSON đã lưu — dùng trong test để chứng minh không có ảnh thô.
 * @param {import('../queue/kv-store.js').KvStore} kv
 */
export async function readDraftRaw(kv) {
  return kv.getItem(DRAFT_KEY);
}
