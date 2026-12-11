import assert from "node:assert/strict";
import { afterEach, before, test } from "node:test";

import { clearHttpAdapter, getConfig } from "@cfrms/api-client";

import { installMiniAppHttpAdapter } from "../http/adapter.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { clearToken } from "../session/store.js";
import { bindOpenLink, openExternalLink } from "../zalo/open-link.js";

const BASE = process.env.CFRMS_API_BASE ?? "http://localhost:8080";
process.env.VITE_DEV_SESSION = "1";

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
  bindOpenLink(null);
});

test("Giới thiệu: getConfig() đọc commit/sourceUrl từ backend thật", async () => {
  installMiniAppHttpAdapter({ baseUrl: BASE });
  const result = await getConfig();
  console.log("about config status:", result.status, {
    commit: result.data?.commit,
    sourceUrl: result.data?.sourceUrl,
  });
  assert.equal(result.status, 200);
  assert.equal(typeof result.data.commit, "string");
  assert.equal(typeof result.data.sourceUrl, "string");
  assert.ok(result.data.commit.length > 0);
});

test("Giới thiệu: sourceUrl rỗng → openExternalLink không mở", async () => {
  const opened = [];
  bindOpenLink(async (url) => {
    opened.push(url);
  });
  const empty = await openExternalLink("");
  const blank = await openExternalLink("   ");
  assert.equal(empty.opened, false);
  assert.equal(empty.reason, "empty_url");
  assert.equal(blank.opened, false);
  assert.equal(opened.length, 0);
});

test("Giới thiệu: URL từ config được chuyển đúng cho adapter mở liên kết (mock local)", async () => {
  installMiniAppHttpAdapter({ baseUrl: BASE });
  const result = await getConfig();
  assert.equal(result.status, 200);

  const opened = [];
  bindOpenLink(async (url) => {
    opened.push(url);
  });

  if (result.data.sourceUrl.trim() === "") {
    const outcome = await openExternalLink(result.data.sourceUrl);
    assert.equal(outcome.opened, false);
    assert.equal(outcome.reason, "empty_url");
    console.log("about open-link: sourceUrl rỗng trên backend local — không mở");
    return;
  }

  const outcome = await openExternalLink(result.data.sourceUrl);
  assert.equal(outcome.opened, true);
  assert.deepEqual(opened, [result.data.sourceUrl]);
  console.log(
    "about open-link: mock nhận đúng URL; mở SDK thật còn chờ kiểm trên Zalo",
  );
});
