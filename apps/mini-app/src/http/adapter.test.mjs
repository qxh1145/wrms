import assert from "node:assert/strict";
import { afterEach, beforeEach, test } from "node:test";

import { authenticatedShellFetch, shellFetch } from "./adapter.js";
import { getApiBaseUrl } from "./base-url.js";
import { getUpdateRequired, resetUpdateGate } from "./update-gate.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { readToken, writeToken } from "../session/store.js";

const BASE = "http://api.test";
const realFetch = globalThis.fetch;

/** @type {Array<{ url: string, headers: Headers, method: string }>} */
let calls = [];

function json(status, body) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

/** @param {(url: string, init: RequestInit, headers: Headers) => Promise<Response>|Response} handler */
function stubFetch(handler) {
  globalThis.fetch = async (input, init = {}) => {
    const url = String(input);
    const headers = new Headers(init.headers);
    calls.push({ url, headers, method: init.method ?? "GET" });
    return handler(url, init, headers);
  };
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

beforeEach(() => {
  calls = [];
  process.env.VITE_DEV_SESSION = "1";
  delete process.env.VITE_API_BASE;
  clearMemoryStore();
  resetUpdateGate();
});

afterEach(() => {
  globalThis.fetch = realFetch;
  delete process.env.VITE_DEV_SESSION;
  clearMemoryStore();
  resetUpdateGate();
});

test("X-App-Version có trên /config và /auth/dev-session, không có trên /health và /files", async () => {
  stubFetch((url) => {
    if (url.endsWith("/api/v1/auth/dev-session")) {
      return json(200, { token: "tok-1" });
    }
    return json(200, {});
  });

  await authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE });
  await shellFetch("/api/v1/health", { method: "GET" }, { baseUrl: BASE });
  await shellFetch("/api/v1/files/abc?sig=x", { method: "GET" }, { baseUrl: BASE });

  const byPath = Object.fromEntries(calls.map((c) => [new URL(c.url).pathname, c.headers]));
  for (const path of ["/api/v1/auth/dev-session", "/api/v1/config"]) {
    assert.equal(byPath[path].get("X-Client"), "mini_app", path);
    assert.ok(byPath[path].get("X-App-Version"), `${path} thiếu X-App-Version`);
  }
  assert.equal(byPath["/api/v1/health"].get("X-App-Version"), null);
  assert.equal(byPath["/api/v1/files/abc"].get("X-App-Version"), null);
});

test("426 APP_VERSION_TOO_OLD → báo cổng cập nhật, không thử lại", async () => {
  writeToken("tok-ok");
  stubFetch(() => json(426, { code: "APP_VERSION_TOO_OLD", message: "Cần cập nhật" }));

  const result = await authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE });

  assert.equal(result.status, 426);
  assert.equal(calls.length, 1);
  assert.deepEqual(getUpdateRequired(), { code: "APP_VERSION_TOO_OLD", message: "Cần cập nhật" });
});

test("nhiều request đồng thời khi chưa có token → chỉ mint phiên một lần", async () => {
  stubFetch(async (url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/dev-session")) {
      await sleep(20);
      return json(200, { token: "shared-token" });
    }
    return headers.get("Authorization") === "Bearer shared-token" ? json(200, { ok: true }) : json(401, {});
  });

  const results = await Promise.all(
    [1, 2, 3].map(() => authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE })),
  );

  assert.deepEqual(results.map((r) => r.status), [200, 200, 200]);
  assert.equal(calls.filter((c) => c.url.endsWith("/auth/dev-session")).length, 1);
  assert.equal(readToken(), "shared-token");
});

test("401 với token cũ không xóa token mới do request khác vừa cấp", async () => {
  writeToken("old-token");
  stubFetch((url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/dev-session")) {
      return json(200, { token: "unexpected-mint" });
    }
    if (headers.get("Authorization") === "Bearer old-token") {
      // Trong lúc request này đang bay, request khác đã cấp phiên mới.
      writeToken("fresh-token");
      return json(401, { code: "UNAUTHENTICATED" });
    }
    return json(200, { ok: true });
  });

  const result = await authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE });

  assert.equal(result.status, 200);
  assert.equal(readToken(), "fresh-token");
  assert.equal(calls.filter((c) => c.url.endsWith("/auth/dev-session")).length, 0);
});

test("VITE_DEV_SESSION khác 1 → không gọi dev-session, lỗi SESSION_UNAVAILABLE", async () => {
  delete process.env.VITE_DEV_SESSION;
  stubFetch(() => json(200, { token: "should-not-mint" }));

  await assert.rejects(
    authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE }),
    (err) => /** @type {any} */ (err).code === "SESSION_UNAVAILABLE",
  );
  assert.equal(calls.length, 0);
});

test("getApiBaseUrl: dev/test mặc định localhost, có VITE_API_BASE thì dùng biến", () => {
  assert.equal(getApiBaseUrl(), "http://localhost:8080");
  process.env.VITE_API_BASE = "https://api.example.vn/";
  assert.equal(getApiBaseUrl(), "https://api.example.vn");
});
