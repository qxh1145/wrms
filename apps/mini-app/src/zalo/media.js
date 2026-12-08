/**
 * Chọn ảnh theo phương án S1 (chooseImage → fetch blob → upload multipart).
 * Mọi lời gọi zmp-sdk nằm đây (AD-24).
 */

let chooseImageFn = null;

/** @param {(args: object) => Promise<object>} fn */
export function bindChooseImage(fn) {
  chooseImageFn = fn ?? null;
}

/**
 * @param {{ chooseImage: (args: object) => Promise<object> }} sdk
 */
export function bindMediaFromSdk(sdk) {
  chooseImageFn = sdk?.chooseImage ?? null;
}

/**
 * @returns {Promise<{ filePaths: string[], tempFiles?: unknown }>}
 */
export async function pickImage() {
  if (!chooseImageFn) {
    throw new Error("chooseImage SDK chưa gắn (chỉ kiểm được trên Zalo)");
  }
  return chooseImageFn({
    sourceType: ["album", "camera"],
    count: 1,
  });
}

/**
 * Đọc filePath từ chooseImage thành Blob (S1).
 * @param {string} filePath
 * @returns {Promise<Blob>}
 */
export async function blobFromFilePath(filePath) {
  const response = await fetch(filePath);
  if (!response.ok) {
    throw new Error(`fetch(filePath) status ${response.status}`);
  }
  return response.blob();
}
