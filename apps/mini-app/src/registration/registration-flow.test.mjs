import assert from "node:assert/strict";
import { afterEach, test } from "node:test";

import { clearHttpAdapter } from "@cfrms/api-client";
import { installMiniAppHttpAdapter } from "../http/adapter.js";
import { writeToken } from "../session/store.js";
import { clearMemoryStore } from "../zalo/storage.js";
import { messageForRegistrationReason, ERR_PHONE_DENIED, ERR_PHONE_GENERIC } from "./copy.js";
import {
  resetRegistrationFlightForTests,
  submitZaloPhone,
  syncRegisteredMe,
} from "./registration-flow.js";
import { shouldOpenRegistrationStep, shouldOpenSubmitDestination } from "./registration-gate.js";
import { resolveSubmitDestination, SUBMIT_DESTINATION_HOME } from "./submit-destination.js";
import { bindGetPhoneNumber, classifyPhoneSdkError, requestPhoneToken } from "../zalo/phone.js";

afterEach(() => {
  bindGetPhoneNumber(null);
  resetRegistrationFlightForTests();
  clearHttpAdapter();
  clearMemoryStore();
  delete process.env.VITE_DEV_SESSION;
  delete process.env.VITE_API_BASE;
});

test("chưa bind SDK thì sdk-unavailable, không gọi API", async () => {
  let posts = 0;
  const result = await submitZaloPhone({
    postPhone: async () => {
      posts += 1;
      return { status: 200, data: {} };
    },
  });
  assert.equal(result.outcome, "sdk-unavailable");
  assert.equal(posts, 0);
  assert.equal(messageForRegistrationReason(result.outcome), ERR_PHONE_GENERIC);
});

test("resolve không có token hoặc mp web number rỗng thì token-empty", async () => {
  bindGetPhoneNumber(async () => ({ number: "" }));
  const empty = await requestPhoneToken();
  assert.deepEqual(empty, { ok: false, reason: "token-empty" });
});

test("mã từ chối bảo thủ là denied, mã lạ là sdk-error", async () => {
  assert.equal(classifyPhoneSdkError({ code: -201 }), "denied");
  assert.equal(classifyPhoneSdkError({ code: -202 }), "denied");
  assert.equal(classifyPhoneSdkError({ code: -2002 }), "denied");
  assert.equal(classifyPhoneSdkError({ code: -1400, message: "unknown" }), "sdk-error");
  assert.equal(messageForRegistrationReason("denied"), ERR_PHONE_DENIED);
  assert.equal(messageForRegistrationReason("sdk-error"), ERR_PHONE_GENERIC);
});

test("từ chối quyền không gọi API", async () => {
  bindGetPhoneNumber(async () => {
    const err = new Error("denied");
    err.code = -201;
    throw err;
  });
  let posts = 0;
  const result = await submitZaloPhone({
    requestAccessToken: async () => "access",
    postPhone: async () => {
      posts += 1;
      return { status: 200, data: {} };
    },
  });
  assert.equal(result.outcome, "denied");
  assert.equal(posts, 0);
});

test("hai lần submit khi đang gửi chỉ lấy token một lần", async () => {
  let phoneCalls = 0;
  let posts = 0;
  bindGetPhoneNumber(async () => {
    phoneCalls += 1;
    await new Promise((resolve) => setTimeout(resolve, 30));
    return { token: "phone-token" };
  });
  const deps = {
    requestAccessToken: async () => "access",
    postPhone: async () => {
      posts += 1;
      return {
        status: 200,
        data: {
          phone: "0900000199",
          phoneVerified: true,
          registeredAt: "2026-12-31T00:00:00Z",
        },
      };
    },
    fetchMe: async () => ({
      status: 200,
      data: { registeredAt: "2026-12-31T00:00:00Z", role: "RESIDENT" },
    }),
  };
  const [first, second] = await Promise.all([submitZaloPhone(deps), submitZaloPhone(deps)]);
  assert.equal(phoneCalls, 1);
  assert.equal(posts, 1);
  assert.equal(first.outcome === "done" || second.outcome === "done", true);
});

test("POST 400 token hết hạn và 503 Graph lỗi thì cho thử lại", async () => {
  bindGetPhoneNumber(async () => ({ token: "phone-token" }));
  const expired = await submitZaloPhone({
    requestAccessToken: async () => "access",
    postPhone: async () => ({ status: 400, data: { code: "ZALO_PHONE_TOKEN_INVALID" } }),
  });
  assert.equal(expired.outcome, "expired");
  const unavailable = await submitZaloPhone({
    requestAccessToken: async () => "access",
    postPhone: async () => ({ status: 503, data: { code: "ZALO_UNAVAILABLE" } }),
  });
  assert.equal(unavailable.outcome, "unavailable");
});

test("POST xong mà GET /me lỗi thì registered-unsynced, thử lại chỉ getMe", async () => {
  bindGetPhoneNumber(async () => ({ token: "phone-token" }));
  let posts = 0;
  let meCalls = 0;
  const postResult = await submitZaloPhone({
    requestAccessToken: async () => "access",
    postPhone: async () => {
      posts += 1;
      return {
        status: 200,
        data: {
          phone: "0900000199",
          phoneVerified: true,
          registeredAt: "2026-12-31T00:00:00Z",
        },
      };
    },
    fetchMe: async () => {
      meCalls += 1;
      return { status: 503, data: { code: "ZALO_UNAVAILABLE" } };
    },
  });
  assert.equal(postResult.outcome, "registered-unsynced");
  const synced = await syncRegisteredMe({
    fetchMe: async () => {
      meCalls += 1;
      return { status: 200, data: { registeredAt: "2026-12-31T00:00:00Z" } };
    },
  });
  assert.equal(synced.outcome, "done");
  assert.equal(synced.me?.phone, "0900000199");
  assert.equal(posts, 1);
  assert.equal(meCalls, 2);
});

test("POST 200 gắn phone từ ResidentPhoneResponse, không lấy từ GET /me", async () => {
  bindGetPhoneNumber(async () => ({ token: "phone-token" }));
  const result = await submitZaloPhone({
    requestAccessToken: async () => "access",
    postPhone: async () => ({
      status: 200,
      data: {
        phone: "0900000199",
        phoneVerified: true,
        registeredAt: "2026-12-31T00:00:00Z",
      },
    }),
    fetchMe: async () => ({
      status: 200,
      data: { registeredAt: "2026-12-31T00:00:00Z", role: "RESIDENT" },
    }),
  });
  assert.equal(result.outcome, "done");
  assert.equal(result.me?.phone, "0900000199");
});

test("điểm điều hướng D7 trả Trang chủ", () => {
  assert.equal(resolveSubmitDestination(), SUBMIT_DESTINATION_HOME);
});

test("401 trên POST /resident/phone → adapter gửi lại cùng body, không gọi getPhoneNumber lần hai", async () => {
  process.env.VITE_DEV_SESSION = "1";
  process.env.VITE_API_BASE = "http://api.test";
  writeToken("expired-bearer");
  installMiniAppHttpAdapter({ baseUrl: "http://api.test" });

  let phoneCalls = 0;
  bindGetPhoneNumber(async () => {
    phoneCalls += 1;
    return { token: "phone-token-keep" };
  });

  /** @type {string[]} */
  const phoneBodies = [];
  let phonePosts = 0;
  const realFetch = globalThis.fetch;
  globalThis.fetch = async (input, init = {}) => {
    const url = String(input);
    if (url.endsWith("/api/v1/auth/dev-session")) {
      return new Response(JSON.stringify({ token: "fresh-bearer" }), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      });
    }
    if (url.endsWith("/api/v1/resident/phone")) {
      phonePosts += 1;
      phoneBodies.push(typeof init.body === "string" ? init.body : "");
      if (phonePosts === 1) {
        return new Response(JSON.stringify({ code: "UNAUTHENTICATED" }), {
          status: 401,
          headers: { "Content-Type": "application/json" },
        });
      }
      return new Response(
        JSON.stringify({
          phone: "0900000199",
          phoneVerified: true,
          registeredAt: "2026-12-31T00:00:00Z",
        }),
        { status: 200, headers: { "Content-Type": "application/json" } },
      );
    }
    if (url.endsWith("/api/v1/me")) {
      return new Response(
        JSON.stringify({
          id: "11111111-1111-1111-1111-111111111111",
          role: "RESIDENT",
          registeredAt: "2026-12-31T00:00:00Z",
        }),
        { status: 200, headers: { "Content-Type": "application/json" } },
      );
    }
    return new Response("{}", { status: 404 });
  };

  try {
    const result = await submitZaloPhone({
      requestAccessToken: async () => "access-keep",
    });
    assert.equal(result.outcome, "done");
    assert.equal(phoneCalls, 1);
    assert.equal(phonePosts, 2);
    assert.equal(phoneBodies[0], phoneBodies[1]);
    assert.equal(JSON.parse(phoneBodies[0]).phoneToken, "phone-token-keep");
  } finally {
    globalThis.fetch = realFetch;
  }
});

test("chưa đăng ký mở 2a, đã đăng ký đi điểm điều hướng", () => {
  assert.equal(shouldOpenRegistrationStep({ registeredAt: null }), true);
  assert.equal(shouldOpenSubmitDestination({ registeredAt: null }), false);
  assert.equal(shouldOpenRegistrationStep({ registeredAt: "2026-12-31T00:00:00Z" }), false);
  assert.equal(shouldOpenSubmitDestination({ registeredAt: "2026-12-31T00:00:00Z" }), true);
});
