import { isDevRuntime, readEnv } from "../config/env.js";

/**
 * Base URL backend. Dev/test mặc định Compose local cổng 8080; bản build bắt buộc có `VITE_API_BASE`
 * (vite.config.mjs chặn build production thiếu biến này).
 */
export function getApiBaseUrl() {
  const fromEnv = readEnv("VITE_API_BASE");
  if (fromEnv) {
    return fromEnv.replace(/\/$/, "");
  }
  if (isDevRuntime()) {
    return "http://localhost:8080";
  }
  throw new Error("Thiếu VITE_API_BASE: bản build không có địa chỉ máy chủ.");
}
