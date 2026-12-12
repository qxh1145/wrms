/**
 * Phiên thử Story 0.7 — chỉ có trên profile `local` và chỉ bật khi `VITE_DEV_SESSION=1`.
 * Đăng nhập Zalo thật thuộc Story 1.8.
 */

import { isDevSessionEnabled } from "../config/env.js";
import { clientHeadersFor } from "../http/client-headers.js";
import { reportAppVersionTooOld } from "../http/update-gate.js";
import { writeToken } from "./store.js";

const DEV_SESSION_PATH = "/api/v1/auth/dev-session";

/** @param {string} baseUrl */
export async function issueResidentDevSession(baseUrl) {
  if (!isDevSessionEnabled()) {
    /** @type {Error & { code?: string }} */
    const err = new Error("Chưa có phiên đăng nhập: phiên thử bị tắt (VITE_DEV_SESSION khác 1).");
    err.code = "SESSION_UNAVAILABLE";
    throw err;
  }

  const response = await fetch(`${baseUrl}${DEV_SESSION_PATH}`, {
    method: "POST",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      ...clientHeadersFor(DEV_SESSION_PATH),
    },
    body: JSON.stringify({ role: "RESIDENT" }),
  });

  const data = await response.json().catch(() => ({}));
  if (response.status === 426) {
    reportAppVersionTooOld(data);
  }
  if (!response.ok) {
    /** @type {Error & { status?: number, body?: unknown }} */
    const err = new Error(
      `dev-session failed: HTTP ${response.status} ${data?.code ?? ""}`.trim(),
    );
    err.status = response.status;
    err.body = data;
    throw err;
  }

  const token = data?.token;
  if (typeof token !== "string" || token.length === 0) {
    throw new Error("dev-session did not return a Bearer token");
  }

  writeToken(token);
  return { token, status: response.status, data };
}
