/**
 * Phiên thử Story 0.7 — chỉ có trên profile `local`.
 * Đăng nhập Zalo thật thuộc Story 1.8.
 */

import { writeToken } from "./store.js";

export async function issueResidentDevSession(baseUrl) {
  const response = await fetch(`${baseUrl}/api/v1/auth/dev-session`, {
    method: "POST",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      "X-Client": "mini_app",
    },
    body: JSON.stringify({ role: "RESIDENT" }),
  });

  const data = await response.json().catch(() => ({}));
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
