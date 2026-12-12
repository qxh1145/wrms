/**
 * Lưu trữ có thể thay: bộ nhớ (test local) hoặc adapter Zalo nativeStorage.
 * S8 (08/12/2026): chữ/vị trí/`uploadId` sống qua tắt app; không lưu filePath/base64.
 */

/** @typedef {{ getItem(key: string): string|null|Promise<string|null>, setItem(key: string, value: string): void|Promise<void>, removeItem(key: string): void|Promise<void> }} KvStore */

/** @returns {KvStore} */
export function createMemoryKvStore() {
  const map = new Map();
  return {
    getItem(key) {
      return map.has(key) ? map.get(key) : null;
    },
    setItem(key, value) {
      map.set(key, String(value));
    },
    removeItem(key) {
      map.delete(key);
    },
  };
}

/**
 * @param {{ getItem: Function, setItem: Function, removeItem: Function }} zaloStorage
 * @returns {KvStore}
 */
export function createZaloKvStore(zaloStorage) {
  return {
    async getItem(key) {
      const value = await zaloStorage.getItem(key);
      return value == null || value === "" ? null : String(value);
    },
    async setItem(key, value) {
      await zaloStorage.setItem(key, String(value));
    },
    async removeItem(key) {
      await zaloStorage.removeItem(key);
    },
  };
}
