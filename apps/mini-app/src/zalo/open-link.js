/**
 * Mở URL ngoài qua zmp-sdk (AD-24).
 * Có thể gắn mock trong test local; SDK thật chờ kiểm trên Zalo.
 */

let opener = null;

/** @param {(url: string) => Promise<void> | void} fn */
export function bindOpenLink(fn) {
  opener = fn ?? null;
}

/**
 * Gắn openOutApp từ zmp-sdk (chỉ gọi từ entry browser).
 * @param {{ openOutApp: (args: { url: string }) => Promise<void> }} sdk
 */
export function bindOpenLinkFromSdk(sdk) {
  if (!sdk?.openOutApp) {
    opener = null;
    return;
  }
  opener = (url) => sdk.openOutApp({ url });
}

/**
 * @param {string} url
 * @returns {Promise<{ opened: boolean, reason?: string }>}
 */
export async function openExternalLink(url) {
  if (typeof url !== "string" || url.trim() === "") {
    return { opened: false, reason: "empty_url" };
  }
  if (!opener) {
    return { opened: false, reason: "sdk_unavailable" };
  }
  await opener(url);
  return { opened: true };
}
