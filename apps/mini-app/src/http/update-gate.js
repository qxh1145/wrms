/**
 * Trạng thái "cần cập nhật Mini App" khi máy chủ trả 426 APP_VERSION_TOO_OLD.
 * Lớp HTTP báo vào đây; giao diện đăng ký để hiện màn chặn.
 */

/** @typedef {{ code: string, message: string }} UpdateRequired */

/** @type {UpdateRequired|null} */
let current = null;
/** @type {Set<(state: UpdateRequired|null) => void>} */
const listeners = new Set();

/** @param {unknown} body */
export function reportAppVersionTooOld(body) {
  const data = /** @type {any} */ (body);
  current = {
    code: typeof data?.code === "string" ? data.code : "APP_VERSION_TOO_OLD",
    message:
      typeof data?.message === "string" && data.message.trim() !== ""
        ? data.message
        : "Phiên bản Mini App đã cũ. Vui lòng đóng và mở lại để cập nhật.",
  };
  for (const listener of listeners) {
    listener(current);
  }
}

export function getUpdateRequired() {
  return current;
}

/**
 * @param {(state: UpdateRequired|null) => void} listener
 * @returns {() => void}
 */
export function subscribeUpdateRequired(listener) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function resetUpdateGate() {
  current = null;
  for (const listener of listeners) {
    listener(null);
  }
}
