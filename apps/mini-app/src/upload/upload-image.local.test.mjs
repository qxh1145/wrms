import assert from "node:assert/strict";
import { afterEach, before, test } from "node:test";

import { clearHttpAdapter } from "@cfrms/api-client";

import { installMiniAppHttpAdapter } from "../http/adapter.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { clearToken } from "../session/store.js";
import { uploadImage } from "./upload-image.js";

const BASE = process.env.CFRMS_API_BASE ?? "http://localhost:8080";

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
