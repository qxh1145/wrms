import assert from "node:assert/strict";
import { afterEach, before, test } from "node:test";

import { clearHttpAdapter } from "@cfrms/api-client";

import { installMiniAppHttpAdapter } from "../http/adapter.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { clearToken } from "../session/store.js";
import { uploadImage } from "./upload-image.js";

const BASE = process.env.CFRMS_API_BASE ?? "http://localhost:8080";
process.env.VITE_DEV_SESSION = "1";

/** PNG 1×1 tối thiểu hợp lệ để backend nhận. */
function tinyPng() {
  const bytes = Uint8Array.from(
    atob(
      "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==",
    ),
    (c) => c.charCodeAt(0),
  );
  return new Blob([bytes], { type: "image/png" });
}

before(async () => {
  const health = await fetch(`${BASE}/api/v1/health`, {
    signal: AbortSignal.timeout(5_000),
  });
  assert.equal(health.status, 200);
});

afterEach(() => {
  clearHttpAdapter();
  clearToken();
  clearMemoryStore();
});

test("uploadImage → POST /api/v1/uploads backend thật trả uploadId", async () => {
  installMiniAppHttpAdapter({ baseUrl: BASE });
  const uploadId = await uploadImage(tinyPng(), "LIBRARY", {
    baseUrl: BASE,
    filename: "probe.png",
  });
  console.log("uploadId (backend thật):", uploadId);
  assert.match(uploadId, /^[0-9a-f-]{36}$/i);
});

test("upload thành công nhưng client mất phản hồi → gửi lại cùng Idempotency-Key nhận lại đúng uploadId", async () => {
  installMiniAppHttpAdapter({ baseUrl: BASE });
  const key = crypto.randomUUID();
  const file = tinyPng();

  // Lần 1 máy chủ đã lưu ảnh; client coi như không nhận được phản hồi và bỏ kết quả.
  const lost = await uploadImage(file, "LIBRARY", { baseUrl: BASE, filename: "probe.png", idempotencyKey: key });
  const retried = await uploadImage(file, "LIBRARY", { baseUrl: BASE, filename: "probe.png", idempotencyKey: key });
  const otherKey = await uploadImage(file, "LIBRARY", {
    baseUrl: BASE,
    filename: "probe.png",
    idempotencyKey: crypto.randomUUID(),
  });

  console.log("idempotent upload:", { lost, retried, otherKey });
  assert.equal(retried, lost);
  assert.notEqual(otherKey, lost);
});
