import { getItem, setItem } from "../zalo/storage.js";

export const TEXT_SIZE_KEY = "wrms.mini-app.text-size";

/** @typedef {"standard" | "large" | "xlarge"} TextSizeId */

/** @type {Record<TextSizeId, number>} */
export const TEXT_SIZE_SCALE = {
  standard: 1,
  large: 1.25,
  xlarge: 1.5,
};

/**
 * @param {unknown} value
 * @returns {TextSizeId}
 */
export function parseTextSize(value) {
  if (value === "large" || value === "xlarge" || value === "standard") {
    return value;
  }
  return "standard";
}

/** @returns {TextSizeId} */
export function readStoredTextSize() {
  return parseTextSize(getItem(TEXT_SIZE_KEY));
}

/** @param {TextSizeId} size */
export function storeTextSize(size) {
  setItem(TEXT_SIZE_KEY, size);
}

/**
 * Áp cỡ chữ cho cả Mini App (gốc 16px).
 * @param {TextSizeId} size
 */
export function applyTextSize(size) {
  if (typeof document === "undefined") {
    return;
  }
  const scale = TEXT_SIZE_SCALE[parseTextSize(size)];
  document.documentElement.style.fontSize = `${16 * scale}px`;
}
