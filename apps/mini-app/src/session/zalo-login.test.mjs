import assert from "node:assert/strict";
import { afterEach, beforeEach, test } from "node:test";

import { authenticatedShellFetch } from "../http/adapter.js";
import { resetUpdateGate } from "../http/update-gate.js";
import { bindGetAccessToken } from "../zalo/auth.js";
import { clearMemoryStore } from "../zalo/storage.js";
import {
  bootstrapResidentSession,
  createInitialSessionState,
  resolveSessionStateAfterBootstrap,
  sessionErrorHeading,
} from "./bootstrap.js";
import { readToken, writeToken } from "./store.js";

const BASE = "http://api.test";
const realFetch = globalThis.fetch;

/** @type {Array<{ url: string, method: string, headers: Headers, body: string | null }>} */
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
    const body = typeof init.body === "string" ? init.body : null;
    calls.push({ url, method: init.method ?? "GET", headers, body });
    return handler(url, init, headers);
  };
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

beforeEach(() => {
  calls = [];
  delete process.env.VITE_DEV_SESSION;
  delete process.env.VITE_API_BASE;
  clearMemoryStore();
  resetUpdateGate();
  bindGetAccessToken(null);
});

afterEach(() => {
  globalThis.fetch = realFetch;
  delete process.env.VITE_DEV_SESSION;
  delete process.env.VITE_API_BASE;
  clearMemoryStore();
  resetUpdateGate();
  bindGetAccessToken(null);
});

test("lần đầu mở Mini App → gọi getAccessToken + POST /auth/zalo (chỉ accessToken), lưu token và vào /me chưa đăng ký", async () => {
  let sdkCalls = 0;
  bindGetAccessToken(async () => {
    sdkCalls += 1;
    return "zalo-access-token-1";
  });

  stubFetch((url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      return json(200, {
        token: "cfrms-bearer-1",
        expiresAt: "2027-01-13T00:00:00Z",
        user: {
          id: "11111111-1111-1111-1111-111111111111",
          role: "RESIDENT",
          registeredAt: null,
        },
      });
    }
    if (url.endsWith("/api/v1/me") && headers.get("Authorization") === "Bearer cfrms-bearer-1") {
      return json(200, {
        id: "11111111-1111-1111-1111-111111111111",
        role: "RESIDENT",
        mustChangePassword: false,
        registeredAt: null,
      });
    }
    return json(401, { code: "UNAUTHENTICATED" });
  });

  const result = await authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE });

  assert.equal(sdkCalls, 1);
  assert.equal(result.status, 200);
  assert.equal(result.data.registeredAt, null);
  assert.equal(readToken(), "cfrms-bearer-1");

  const loginCall = calls.find((c) => c.url.endsWith("/api/v1/auth/zalo"));
  assert.ok(loginCall);
  assert.equal(loginCall.method, "POST");
  assert.equal(loginCall.headers.get("X-Client"), "mini_app");
  assert.ok(loginCall.headers.get("X-App-Version"));
  assert.deepEqual(JSON.parse(loginCall.body ?? "{}"), {
    accessToken: "zalo-access-token-1",
  });
});

test("token cũ bị 401 → xóa token, gọi lại getAccessToken + POST /auth/zalo ngầm rồi thử lại /me", async () => {
  writeToken("expired-bearer");
  let sdkCalls = 0;
  bindGetAccessToken(async () => {
    sdkCalls += 1;
    return { accessToken: "zalo-access-token-2" };
  });

  stubFetch((url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      return json(200, {
        token: "cfrms-bearer-2",
        expiresAt: "2027-01-13T00:00:00Z",
        user: { id: "u-2", role: "RESIDENT", registeredAt: null },
      });
    }
    if (headers.get("Authorization") === "Bearer cfrms-bearer-2") {
      return json(200, { id: "u-2", role: "RESIDENT", registeredAt: null });
    }
    return json(401, { code: "UNAUTHENTICATED", message: "Bạn chưa đăng nhập." });
  });

  const result = await authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE });

  assert.equal(sdkCalls, 1);
  assert.equal(result.status, 200);
  assert.equal(readToken(), "cfrms-bearer-2");
  assert.equal(calls.filter((c) => c.url.endsWith("/api/v1/auth/zalo")).length, 1);
  assert.equal(calls.filter((c) => c.url.endsWith("/api/v1/me")).length, 2);
});

test("nhiều request đồng thời khi chưa có token → chỉ gọi getAccessToken và POST /auth/zalo một lần", async () => {
  let sdkCalls = 0;
  bindGetAccessToken(async () => {
    sdkCalls += 1;
    await sleep(10);
    return "zalo-shared";
  });

  stubFetch(async (url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      await sleep(15);
      return json(200, { token: "shared-zalo-bearer" });
    }
    return headers.get("Authorization") === "Bearer shared-zalo-bearer"
      ? json(200, { ok: true })
      : json(401, {});
  });

  const results = await Promise.all(
    [1, 2, 3].map(() => authenticatedShellFetch("/api/v1/config", { method: "GET" }, { baseUrl: BASE })),
  );

  assert.deepEqual(
    results.map((r) => r.status),
    [200, 200, 200],
  );
  assert.equal(sdkCalls, 1);
  assert.equal(calls.filter((c) => c.url.endsWith("/api/v1/auth/zalo")).length, 1);
});

test("ZALO_UNAVAILABLE (503) → không lưu token, trả trạng thái lỗi để hiện nút Thử lại và thử lại thành công", async () => {
  bindGetAccessToken(async () => "zalo-token-retry");

  let failZalo = true;
  stubFetch((url, _init, headers) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      if (failZalo) {
        return json(503, {
          code: "ZALO_UNAVAILABLE",
          message: "Không thể kết nối tới Zalo lúc này. Vui lòng thử lại sau.",
        });
      }
      return json(200, { token: "recovered-bearer" });
    }
    if (url.endsWith("/api/v1/me") && headers.get("Authorization") === "Bearer recovered-bearer") {
      return json(200, {
        id: "u-retry",
        role: "RESIDENT",
        mustChangePassword: false,
        registeredAt: null,
      });
    }
    return json(401, {});
  });

  const firstAttempt = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(firstAttempt.status, "error");
  if (firstAttempt.status === "error") {
    assert.equal(firstAttempt.code, "ZALO_UNAVAILABLE");
    assert.equal(firstAttempt.retryable, true);
    assert.match(firstAttempt.message, /Zalo/);
  }
  assert.equal(readToken(), null);

  failZalo = false;
  const retryAttempt = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(retryAttempt.status, "ready");
  if (retryAttempt.status === "ready") {
    assert.equal(retryAttempt.me.registeredAt, null);
  }
  assert.equal(readToken(), "recovered-bearer");
});

test("access token Zalo sai/hết hạn (401 từ /auth/zalo) → không lưu token và trả trạng thái lỗi", async () => {
  bindGetAccessToken(async () => "bad-zalo-token");

  stubFetch((url) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      return json(401, {
        code: "UNAUTHENTICATED",
        message: "Mã truy cập Zalo không hợp lệ hoặc đã hết hạn.",
      });
    }
    return json(500, {});
  });

  const outcome = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(outcome.status, "error");
  if (outcome.status === "error") {
    assert.equal(outcome.code, "UNAUTHENTICATED");
  }
  assert.equal(readToken(), null);
});

test("getAccessToken từ SDK thất bại → trả ZALO_ACCESS_TOKEN_FAILED và không gọi backend", async () => {
  bindGetAccessToken(async () => {
    throw new Error("Zalo SDK rejected");
  });

  stubFetch(() => json(200, { token: "should-not-call" }));

  const outcome = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(outcome.status, "error");
  if (outcome.status === "error") {
    assert.equal(outcome.code, "ZALO_ACCESS_TOKEN_FAILED");
    assert.equal(outcome.retryable, true);
  }
  assert.equal(calls.length, 0);
});

test("403 ACCOUNT_LOCKED từ /auth/zalo hoặc /me → retryable false và tiêu đề đúng nguyên nhân", async () => {
  bindGetAccessToken(async () => "zalo-locked-user");

  stubFetch((url) => {
    if (url.endsWith("/api/v1/auth/zalo")) {
      return json(403, {
        code: "ACCOUNT_LOCKED",
        message: "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.",
      });
    }
    return json(500, {});
  });

  const lockedOnAuth = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(lockedOnAuth.status, "error");
  if (lockedOnAuth.status === "error") {
    assert.equal(lockedOnAuth.code, "ACCOUNT_LOCKED");
    assert.equal(lockedOnAuth.retryable, false);
    assert.equal(sessionErrorHeading(lockedOnAuth.code), "Tài khoản đã bị khóa");
  }
  assert.equal(readToken(), null);

  writeToken("existing-locked-bearer");
  stubFetch(() =>
    json(403, {
      code: "ACCOUNT_LOCKED",
      message: "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.",
    }),
  );

  const lockedOnMe = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });
  assert.equal(lockedOnMe.status, "error");
  if (lockedOnMe.status === "error") {
    assert.equal(lockedOnMe.code, "ACCOUNT_LOCKED");
    assert.equal(lockedOnMe.retryable, false);
  }
});

test("429 TOO_MANY_REQUESTS từ /auth/zalo → retryable true và tiêu đề lỗi đăng nhập", async () => {
  bindGetAccessToken(async () => "zalo-rate-limited");

  stubFetch(() =>
    json(429, {
      code: "TOO_MANY_REQUESTS",
      message: "Quá nhiều yêu cầu. Vui lòng thử lại sau.",
    }),
  );

  const outcome = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(outcome.status, "error");
  if (outcome.status === "error") {
    assert.equal(outcome.code, "TOO_MANY_REQUESTS");
    assert.equal(outcome.retryable, true);
    assert.equal(sessionErrorHeading(outcome.code), "Không thể đăng nhập");
  }
  assert.equal(sessionErrorHeading("ZALO_UNAVAILABLE"), "Không thể kết nối Zalo");
  assert.equal(sessionErrorHeading("WRONG_PLATFORM"), "Không hỗ trợ nền tảng này");
});

test("đã có token trong nativeStorage nhưng mất mạng lúc mở app → vẫn vào màn chính, giữ me cũ và token", async () => {
  writeToken("cached-valid-bearer");

  const initialState = createInitialSessionState({
    hasConfigError: false,
    hasStoredToken: Boolean(readToken()),
  });
  assert.equal(initialState.status, "ready");
  assert.equal(initialState.hasStoredSession, true);

  globalThis.fetch = async () => {
    throw new TypeError("Load failed");
  };

  const outcome = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });

  assert.equal(outcome.status, "error");
  if (outcome.status === "error") {
    assert.equal(outcome.code, "NETWORK_ERROR");
    assert.equal(outcome.retryable, true);
  }
  assert.equal(readToken(), "cached-valid-bearer");

  const cachedMe = { id: "u-cached", role: "RESIDENT", registeredAt: null };
  const nextState = resolveSessionStateAfterBootstrap(outcome, {
    hasStoredToken: Boolean(readToken()),
    prevMe: cachedMe,
  });
  assert.equal(nextState.status, "ready");
  assert.equal(nextState.hasStoredSession, true);
  assert.deepEqual(nextState.me, cachedMe);
  assert.equal(nextState.error?.code, "NETWORK_ERROR");
  assert.equal(nextState.error?.retryable, true);
});

test("TypeError nội bộ ngoài fetch không bị phân loại nhầm thành NETWORK_ERROR", async () => {
  const originalConsoleError = console.error;
  let logged = false;
  console.error = () => {
    logged = true;
  };
  try {
    const outcome = await bootstrapResidentSession({
      fetchMe: async () => {
        throw new TypeError("Cannot read properties of undefined (reading 'foo')");
      },
    });
    assert.equal(outcome.status, "error");
    if (outcome.status === "error") {
      assert.equal(outcome.code, "SESSION_BOOTSTRAP_FAILED");
    }
    assert.equal(logged, true);
  } finally {
    console.error = originalConsoleError;
  }
});

test("đã có token nhưng bị 403 ACCOUNT_LOCKED → xóa token trong nativeStorage và chặn màn hình lỗi", async () => {
  const firstLaunchState = createInitialSessionState({
    hasConfigError: false,
    hasStoredToken: false,
  });
  assert.equal(firstLaunchState.status, "loading");

  writeToken("locked-cached-bearer");
  stubFetch(() =>
    json(403, {
      code: "ACCOUNT_LOCKED",
      message: "Tài khoản của bạn đã bị khóa.",
    }),
  );

  const outcome = await bootstrapResidentSession({
    fetchMe: () => authenticatedShellFetch("/api/v1/me", { method: "GET" }, { baseUrl: BASE }),
  });
  assert.equal(outcome.status, "error");
  assert.equal(readToken(), null);

  const blocked = resolveSessionStateAfterBootstrap(outcome, {
    hasStoredToken: Boolean(readToken()),
  });
  assert.equal(blocked.status, "error");
  assert.equal(blocked.error?.retryable, false);

  const firstLaunchUnavailable = resolveSessionStateAfterBootstrap(
    {
      status: "error",
      code: "ZALO_UNAVAILABLE",
      message: "Không thể kết nối tới Zalo lúc này.",
      retryable: true,
    },
    { hasStoredToken: false },
  );
  assert.equal(firstLaunchUnavailable.status, "error");
  assert.equal(firstLaunchUnavailable.error?.retryable, true);
});
