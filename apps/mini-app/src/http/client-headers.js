import { getAppVersion } from "../config/env.js";

export const CLIENT_HEADER = "X-Client";
export const APP_VERSION_HEADER = "X-App-Version";
export const MINI_APP_CLIENT = "mini_app";

const VERSION_EXEMPT_PATHS = [/^\/api\/v1\/health\/?$/, /^\/api\/v1\/files(\/|$)/];

/** @param {string} url tuyệt đối hoặc đường dẫn `/api/...` */
function pathOf(url) {
  try {
    return new URL(url, "http://placeholder.invalid").pathname;
  } catch {
    return url;
  }
}

/**
 * Header nhận diện client cho mọi request; `/health` và `/files` không cần `X-App-Version`.
 * @param {string} url
 * @returns {Record<string, string>}
 */
export function clientHeadersFor(url) {
  const path = pathOf(url);
  /** @type {Record<string, string>} */
  const headers = { [CLIENT_HEADER]: MINI_APP_CLIENT };
  if (!VERSION_EXEMPT_PATHS.some((re) => re.test(path))) {
    headers[APP_VERSION_HEADER] = getAppVersion();
  }
  return headers;
}
