/**
 * Kiểm local với backend thật (http://localhost:8080).
 * Không mock status — ghi nhận HTTP status thực tế.
 */
import assert from "node:assert/strict";
import { afterEach, before, test } from "node:test";

import { clearHttpAdapter, getConfig } from "@cfrms/api-client";

import {
  ensureResidentSession,
  installMiniAppHttpAdapter,
  shellFetch,
} from "./adapter.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { clearToken, readToken, writeToken } from "../session/store.js";

const BASE = process.env.CFRMS_API_BASE ?? "http://localhost:8080";
process.env.VITE_DEV_SESSION = "1";

async function requireBackend() {
  const response = await fetch(`${BASE}/api/v1/health`, {
    signal: AbortSignal.timeout(5_000),
  });
  assert.equal(
    response.status,
    200,
    `backend local phải UP tại ${BASE}/api/v1/health (nhận ${response.status})`,
  );
  return response.json();
}

before(async () => {
  await requireBackend();
});

afterEach(() => {
  clearHttpAdapter();
  clearToken();
  clearMemoryStore();
});

test("GET /config không Authorization → HTTP 401 UNAUTHENTICATED", async () => {
  // Cố tình không gửi Bearer (token mất / chưa có phiên).
  const bare = await fetch(`${BASE}/api/v1/config`, {
    headers: { Accept: "application/json", "X-Client": "mini_app" },
  });
  const body = await bare.json();

  console.log("missing-token raw status:", bare.status, body);
  assert.equal(bare.status, 401);
  assert.equal(body.code, "UNAUTHENTICATED");
});

test("token mất → ensureResidentSession mint → GET /config HTTP 200", async () => {
  assert.equal(readToken(), null);

  const session = await ensureResidentSession(BASE);
  console.log("dev-session mint status:", session.mintStatus, "minted:", session.minted);
  assert.equal(session.minted, true);
  assert.equal(session.mintStatus, 200);
  assert.ok(session.token);

  installMiniAppHttpAdapter({ baseUrl: BASE });
  const config = await getConfig();
  console.log("config after mint status:", config.status, {
    role: config.data?.role,
    sourceUrl: config.data?.sourceUrl,
    commit: config.data?.commit,
  });

  assert.equal(config.status, 200);
  assert.equal(config.data.role, "RESIDENT");
  // Local Compose có thể để sourceUrl rỗng; chỉ cần field có mặt (string).
  assert.equal(typeof config.data.sourceUrl, "string");
  assert.equal(typeof config.data.commit, "string");
  assert.ok(config.data.commit.length > 0);
});

test("Bearer hỏng → HTTP 401 rồi đăng nhập ngầm → GET /config HTTP 200", async () => {
  writeToken("not-a-real-session-token");

  const first = await shellFetch(
    "/api/v1/config",
    { method: "GET" },
    { baseUrl: BASE, token: "not-a-real-session-token" },
  );
  console.log("invalid-token raw status:", first.status, first.data);
  assert.equal(first.status, 401);
  assert.equal(first.data?.code, "UNAUTHENTICATED");

  installMiniAppHttpAdapter({ baseUrl: BASE });
  const config = await getConfig();
  console.log("config after 401 recovery status:", config.status, {
    role: config.data?.role,
    sourceUrl: config.data?.sourceUrl,
  });

  assert.equal(config.status, 200);
  assert.equal(config.data.role, "RESIDENT");
  assert.ok(readToken());
  assert.notEqual(readToken(), "not-a-real-session-token");
});
