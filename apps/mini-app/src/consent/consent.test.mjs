import assert from "node:assert/strict";
import { test } from "node:test";

import { loadDraft, saveDraft } from "../draft/draft-store.js";
import { createCommandQueue } from "../queue/command-queue.js";
import { createMemoryKvStore } from "../queue/kv-store.js";
import { fetchResidentConsent, submitResidentConsent } from "./consent-api.js";
import {
  acceptConsentWithReload,
  ensureConsentBeforeSubmit,
  flushCommandWithConsent,
} from "./consent-guard.js";

test("chưa đồng ý → mở bước đồng ý → bấm đồng ý xong mới gửi", async () => {
  const events = [];
  const v1 = { version: 1, content: "Nội dung v1", consented: false, consentedAt: null };

  const outcome = await ensureConsentBeforeSubmit({
    async fetchConsent() {
      events.push("fetch");
      return { ok: true, consent: v1 };
    },
    async requestConsent(consent) {
      events.push(`prompt:v${consent.version}`);
      return { agreed: true, consent: { ...consent, consented: true, consentedAt: "2026-12-28T10:00:00Z" } };
    },
    async onSubmit() {
      events.push("submit");
      return { reportId: "r-1" };
    },
  });

  assert.equal(outcome.ok, true);
  assert.equal(outcome.prompted, true);
  assert.deepEqual(outcome.result, { reportId: "r-1" });
  assert.deepEqual(events, ["fetch", "prompt:v1", "submit"]);
});

test("đã đồng ý phiên bản hiện hành → không hiện lại bước đồng ý, gửi thẳng", async () => {
  const events = [];
  const outcome = await ensureConsentBeforeSubmit({
    async fetchConsent() {
      events.push("fetch");
      return {
        ok: true,
        consent: { version: 1, content: "Nội dung v1", consented: true, consentedAt: "2026-12-28T09:00:00Z" },
      };
    },
    async requestConsent() {
      events.push("prompt");
      return { agreed: false };
    },
    async onSubmit() {
      events.push("submit");
      return "ok";
    },
  });

  assert.equal(outcome.ok, true);
  assert.equal(outcome.prompted, false);
  assert.deepEqual(events, ["fetch", "submit"]);
});

test("người dân không đồng ý → không gửi lệnh và giữ nguyên bản nháp", async () => {
  const draftKv = createMemoryKvStore();
  await saveDraft(draftKv, {
    text: "Rác đổ tràn đường",
    location: { lat: 16.01, lng: 108.22 },
    images: [{ id: "img-1", source: "LIBRARY", uploadId: "up-1" }],
  });

  let submitted = false;
  const outcome = await ensureConsentBeforeSubmit({
    async fetchConsent() {
      return {
        ok: true,
        consent: { version: 1, content: "Nội dung v1", consented: false, consentedAt: null },
      };
    },
    async requestConsent() {
      return { agreed: false };
    },
    async onSubmit() {
      submitted = true;
    },
  });

  assert.equal(outcome.ok, false);
  assert.equal(outcome.reason, "declined");
  assert.equal(submitted, false);

  const savedDraft = await loadDraft(draftKv);
  assert.equal(savedDraft?.text, "Rác đổ tràn đường");
  assert.deepEqual(savedDraft?.location, { lat: 16.01, lng: 108.22 });
  assert.equal(savedDraft?.images[0].uploadId, "up-1");
});

test("phiên bản tăng v1 → v2: hỏi lại với nội dung phiên bản 2", async () => {
  const shown = [];
  const outcome = await ensureConsentBeforeSubmit({
    async fetchConsent() {
      return {
        ok: true,
        consent: { version: 2, content: "Nội dung v2 mới", consented: false, consentedAt: null },
      };
    },
    async requestConsent(consent) {
      shown.push(consent);
      return { agreed: true, consent: { ...consent, consented: true } };
    },
    async onSubmit() {
      return { ok: true };
    },
  });

  assert.equal(outcome.ok, true);
  assert.equal(outcome.prompted, true);
  assert.equal(shown[0].version, 2);
  assert.equal(shown[0].content, "Nội dung v2 mới");
});

test("409 CONSENT_VERSION_OUTDATED → tự tải lại nội dung phiên bản hiện hành", async () => {
  const calls = [];
  const outcome = await acceptConsentWithReload({
    version: 1,
    submitConsent: (version) =>
      submitResidentConsent(version, {
        async acceptResidentConsent(body) {
          calls.push(`post:v${body.version}`);
          return /** @type {any} */ ({
            status: 409,
            data: { code: "CONSENT_VERSION_OUTDATED", message: "Nội dung đã cập nhật." },
          });
        },
      }),
    fetchConsent: () =>
      fetchResidentConsent({
        async getResidentConsent() {
          calls.push("get");
          return /** @type {any} */ ({
            status: 200,
            data: { version: 2, content: "Nội dung v2", consented: false, consentedAt: null },
          });
        },
      }),
  });

  assert.equal(outcome.ok, false);
  assert.equal(outcome.outdated, true);
  if (outcome.outdated) {
    assert.equal(outcome.refreshedConsent?.version, 2);
    assert.equal(outcome.refreshedConsent?.content, "Nội dung v2");
    assert.equal(outcome.reloadError, null);
  }
  assert.deepEqual(calls, ["post:v1", "get"]);
});

test("hàng đợi gặp 409 CONSENT_REQUIRED → giữ nháp, mở đồng ý, đồng ý xong gửi lại cùng Idempotency-Key", async () => {
  const draftKv = createMemoryKvStore();
  await saveDraft(draftKv, {
    text: "Bãi rác tự phát",
    location: { lat: 16.02, lng: 108.23 },
    images: [{ id: "a", source: "CAMERA", uploadId: "up-1" }],
  });

  const sends = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-1";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      if (sends.length === 1) {
        return { status: 409, data: { code: "CONSENT_REQUIRED", message: "Cần đồng ý" } };
      }
      return { status: 201, data: { reportId: "rep-1" } };
    },
  });

  const command = await queue.enqueue({
    path: "/api/v1/resident/reports",
    body: { description: "Bãi rác tự phát" },
    idempotencyKey: "idem-consent-replay",
    images: [{ id: "a", file: new Blob(["x"]), source: "CAMERA", uploadId: "up-1" }],
  });

  let promptedVersion = null;
  const result = await flushCommandWithConsent({
    queue,
    command,
    async fetchConsent() {
      return {
        ok: true,
        consent: { version: 2, content: "Nội dung v2", consented: false, consentedAt: null },
      };
    },
    async requestConsent(consent) {
      promptedVersion = consent.version;
      return { agreed: true };
    },
  });

  assert.equal(result.ok, true);
  assert.equal(result.promptedConsent, true);
  assert.equal(promptedVersion, 2);
  assert.deepEqual(
    sends.map((s) => s.idempotencyKey),
    ["idem-consent-replay", "idem-consent-replay"],
  );
  assert.equal(await queue.getById(command.id), null);
});

test("hàng đợi gặp 409 CONSENT_REQUIRED nhưng từ chối đồng ý → giữ nguyên lệnh và bản nháp", async () => {
  const draftKv = createMemoryKvStore();
  await saveDraft(draftKv, {
    text: "Mùi hôi cống",
    location: { lat: 16.03, lng: 108.24 },
    images: [],
  });

  const sends = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "unused";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 409, data: { code: "CONSENT_REQUIRED", message: "Cần đồng ý" } };
    },
  });

  const command = await queue.enqueue({
    path: "/api/v1/resident/reports",
    body: { description: "Mùi hôi cống" },
    idempotencyKey: "idem-consent-decline",
    images: [],
  });

  const result = await flushCommandWithConsent({
    queue,
    command,
    async fetchConsent() {
      return {
        ok: true,
        consent: { version: 1, content: "Nội dung v1", consented: false, consentedAt: null },
      };
    },
    async requestConsent() {
      return { agreed: false };
    },
  });

  assert.equal(result.ok, false);
  assert.equal(result.reason, "consent_declined");
  assert.equal(sends.length, 1);
  const kept = await queue.getById(command.id);
  assert.equal(kept?.status, "awaiting_consent");
  assert.equal(kept?.idempotencyKey, "idem-consent-decline");
  assert.equal((await loadDraft(draftKv))?.text, "Mùi hôi cống");
});

test("fetchResidentConsent và submitResidentConsent giữ nguyên code/message của lỗi có cấu trúc", async () => {
  const lockedErr = Object.assign(new Error("Tài khoản đã bị khóa."), {
    code: "ACCOUNT_LOCKED",
    status: 403,
  });
  const zaloErr = Object.assign(new Error("Zalo tạm thời gián đoạn."), {
    code: "ZALO_UNAVAILABLE",
    status: 503,
  });

  const fetched = await fetchResidentConsent({
    async getResidentConsent() {
      throw lockedErr;
    },
  });
  assert.equal(fetched.ok, false);
  assert.equal(fetched.code, "ACCOUNT_LOCKED");
  assert.equal(fetched.status, 403);
  assert.equal(fetched.message, "Tài khoản đã bị khóa.");

  const submitted = await submitResidentConsent(1, {
    async acceptResidentConsent() {
      throw zaloErr;
    },
  });
  assert.equal(submitted.ok, false);
  assert.equal(submitted.outdated, false);
  assert.equal(submitted.code, "ZALO_UNAVAILABLE");
  assert.equal(submitted.status, 503);
  assert.equal(submitted.message, "Zalo tạm thời gián đoạn.");
});

test("fetchResidentConsent và submitResidentConsent chỉ gán NETWORK_ERROR cho lỗi mạng thật", async () => {
  const netErr = Object.assign(new TypeError("Failed to fetch"), {
    isNetworkError: true,
    code: "NETWORK_ERROR",
  });

  const fetched = await fetchResidentConsent({
    async getResidentConsent() {
      throw netErr;
    },
  });
  assert.equal(fetched.ok, false);
  assert.equal(fetched.code, "NETWORK_ERROR");
  assert.equal(fetched.status, null);

  const submitted = await submitResidentConsent(1, {
    async acceptResidentConsent() {
      throw Object.assign(new Error("timeout"), { name: "AbortError" });
    },
  });
  assert.equal(submitted.ok, false);
  assert.equal(submitted.code, "NETWORK_ERROR");
  assert.equal(submitted.status, null);
});

test("fetchResidentConsent và submitResidentConsent không nuốt TypeError nội bộ thành NETWORK_ERROR", async () => {
  const logged = [];
  const origConsoleError = console.error;
  console.error = (...args) => logged.push(args);
  try {
    const bug = new TypeError("Cannot read properties of undefined");
    const fetched = await fetchResidentConsent({
      async getResidentConsent() {
        throw bug;
      },
    });
    assert.equal(fetched.ok, false);
    assert.equal(fetched.code, "UNKNOWN_ERROR");
    assert.equal(fetched.status, null);

    const submitted = await submitResidentConsent(1, {
      async acceptResidentConsent() {
        throw bug;
      },
    });
    assert.equal(submitted.ok, false);
    assert.equal(submitted.code, "UNKNOWN_ERROR");
    assert.equal(submitted.status, null);
    assert.equal(logged.length, 2);
  } finally {
    console.error = origConsoleError;
  }
});
