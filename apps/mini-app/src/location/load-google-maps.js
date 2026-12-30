/** @type {Promise<any> | null} */
let mapsPromise = null;
/** @type {string | null} */
let loadedKey = null;
/** @type {boolean} */
let optionsApplied = false;

/**
 * Nạp Maps JavaScript API một lần qua @googlemaps/js-api-loader.
 * Không gửi mô tả, ảnh, TEXT hay PII tới Google.
 * @param {string} apiKey
 * @param {{ setOptions?: Function, importLibrary?: Function }} [loader]
 * @returns {Promise<any>}
 */
export async function loadGoogleMaps(apiKey, loader) {
  const key = typeof apiKey === "string" ? apiKey.trim() : "";
  if (key === "") {
    throw new Error("missing-maps-key");
  }
  if (mapsPromise && loadedKey === key) {
    return mapsPromise;
  }
  loadedKey = key;
  mapsPromise = (async () => {
    const api = loader ?? (await import("@googlemaps/js-api-loader"));
    if (!optionsApplied) {
      api.setOptions({ key, v: "weekly", language: "vi", region: "VN" });
      optionsApplied = true;
    }
    return api.importLibrary("maps");
  })().catch((error) => {
    mapsPromise = null;
    loadedKey = null;
    optionsApplied = false;
    throw error;
  });
  return mapsPromise;
}

/** Chỉ dùng trong test. */
export function resetGoogleMapsLoaderForTests() {
  mapsPromise = null;
  loadedKey = null;
  optionsApplied = false;
}
