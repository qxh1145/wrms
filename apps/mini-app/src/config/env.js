/**
 * Đọc biến môi trường build (Vite `import.meta.env`), với dự phòng `process.env` khi chạy test Node.
 * Đọc lười theo từng lần gọi để test có thể đặt biến trước khi dùng.
 */

/** @returns {Record<string, unknown>|undefined} */
function metaEnv() {
  // Vite thay thế `import.meta.env` bằng biến VITE_* lúc chạy trên trình duyệt.
  // @ts-expect-error ImportMeta chưa khai báo env trong jsconfig hiện tại.
  return import.meta.env;
}

/**
 * @param {string} name
 * @returns {string|undefined}
 */
export function readEnv(name) {
  const fromMeta = metaEnv()?.[name];
  if (typeof fromMeta === "string" && fromMeta.trim() !== "") {
    return fromMeta.trim();
  }
  const fromProcess = /** @type {any} */ (globalThis).process?.env?.[name];
  if (typeof fromProcess === "string" && fromProcess.trim() !== "") {
    return fromProcess.trim();
  }
  return undefined;
}

/** `vite`/`zmp start` hoặc test Node; bản `vite build` luôn là false. */
export function isDevRuntime() {
  const env = metaEnv();
  return env === undefined || env.DEV === true;
}

/** Phiên thử RESIDENT (Story 0.7) chỉ bật khi `VITE_DEV_SESSION=1`. */
export function isDevSessionEnabled() {
  return readEnv("VITE_DEV_SESSION") === "1";
}

/** Vite gán từ `package.json#version` lúc build; test Node dùng giá trị dev. */
export function getAppVersion() {
  return readEnv("VITE_APP_VERSION") ?? "0.0.0-dev";
}

/** SHA commit lúc build (khi deploy demo truyền `VITE_BUILD_COMMIT`); fallback `local-dev`. */
export function getBuildCommit() {
  return readEnv("VITE_BUILD_COMMIT") ?? "local-dev";
}
