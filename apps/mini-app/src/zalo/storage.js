/**
 * Bộ nhớ phiên Mini App. Mọi lời gọi `nativeStorage` của zmp-sdk
 * chỉ đi qua `bindNativeStorage` trong thư mục này (AD-24).
 * Node test / môi trường không có SDK: dùng Map tạm.
 */

const memory = new Map();
let native = null;

/** Gắn `nativeStorage` từ zmp-sdk (chỉ gọi từ entry browser). */
export function bindNativeStorage(api) {
  native = api ?? null;
}

export function setItem(key, value) {
  if (native?.setItem) {
    try {
      return native.setItem(key, value);
    } catch {
      // Dev / giả lập có thể báo -1404.
    }
  }
  memory.set(key, String(value));
}

export function getItem(key) {
  if (native?.getItem) {
    try {
      return native.getItem(key);
    } catch {
      // fall through
    }
  }
  return memory.has(key) ? memory.get(key) : null;
}

export function removeItem(key) {
  if (native?.removeItem) {
    try {
      return native.removeItem(key);
    } catch {
      // fall through
    }
  }
  memory.delete(key);
}

/** Chỉ dùng trong test: xóa bộ nhớ tạm. */
export function clearMemoryStore() {
  memory.clear();
}
