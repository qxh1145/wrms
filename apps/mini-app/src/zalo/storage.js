/**
 * Bộ nhớ phiên Mini App. Mọi lời gọi `nativeStorage` của zmp-sdk
 * chỉ đi qua `bindNativeStorage` trong thư mục này (AD-24).
 * Node test / môi trường không có SDK: dùng Map tạm.
 * Map chỉ chứa khóa mà lần ghi native gần nhất thất bại, nên đọc Map trước native.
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
      const result = native.setItem(key, value);
      memory.delete(key);
      return result;
    } catch {
      // Dev / giả lập có thể báo -1404.
    }
  }
  memory.set(key, String(value));
}

export function getItem(key) {
  if (memory.has(key)) {
    return memory.get(key);
  }
  if (native?.getItem) {
    try {
      return native.getItem(key);
    } catch {
      // fall through
    }
  }
  return null;
}

export function removeItem(key) {
  memory.delete(key);
  if (native?.removeItem) {
    try {
      return native.removeItem(key);
    } catch {
      // fall through
    }
  }
}

/** Chỉ dùng trong test: xóa bộ nhớ tạm. */
export function clearMemoryStore() {
  memory.clear();
}
