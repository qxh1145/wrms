import assert from "node:assert/strict";
import { test } from "node:test";

import { createCommandQueue } from "./command-queue.js";
import { createMemoryKvStore } from "./kv-store.js";

function networkError(message = "Failed to fetch") {
  const err = new TypeError(message);
  err.isNetworkError = true;
  return err;
}

function httpError(status, body) {
  const err = new Error(`HTTP ${status}`);
  err.status = status;
  err.body = body;
  return err;
}

const UUID_RE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

async function enqueueOne(queue, overrides = {}) {
  return queue.enqueue({
    path: "/api/v1/simulated-submit",
    body: { note: "probe" },
    idempotencyKey: "k-status",
    images: [{ id: "a", file: new Blob(["x"]), source: "LIBRARY" }],
    ...overrides,
  });
}

test("Idempotency-Key giữ nguyên qua retry sau lỗi mạng khi gửi lệnh", async () => {
  const uploads = [];
  const sends = [];
  const kv = createMemoryKvStore();
  const queue = createCommandQueue({
    kv,
    async uploadImage(file, source) {
      uploads.push({ source });
      return `up-${uploads.length}`;
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      if (sends.length === 1) {
        throw networkError();
      }
      return { status: 200, data: { ok: true } };
    },
  });

  const file = new Blob(["x"], { type: "image/jpeg" });
  const command = await queue.enqueue({
    path: "/api/v1/simulated-submit",
    body: { note: "probe" },
    idempotencyKey: "fixed-key-1",
    images: [{ id: "a", file, source: "LIBRARY" }],
  });

  const first = await queue.flush(command);
  assert.equal(first.ok, false);
  assert.equal(first.reason, "command_network");
  assert.equal(first.command.idempotencyKey, "fixed-key-1");
  assert.equal(first.command.images[0].uploadId, "up-1");

  const second = await queue.flush(first.command, {
    filesByImageId: { a: file },
  });
  assert.equal(second.ok, true);
  assert.equal(await queue.getById(command.id), null, "2xx → xóa khỏi hàng đợi");
  assert.equal(sends.length, 2);
  assert.equal(sends[0].idempotencyKey, "fixed-key-1");
  assert.equal(sends[1].idempotencyKey, "fixed-key-1");
  assert.equal(uploads.length, 1, "không tải lại ảnh đã có uploadId");
  assert.deepEqual(sends[1].body.imageUploadIds, ["up-1"]);
});

test("upload ảnh thất bại vì mạng → giữ lệnh, chưa gửi lệnh", async () => {
  const sends = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      throw networkError("upload down");
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 200 };
    },
  });

  const file = new Blob(["x"], { type: "image/jpeg" });
  const command = await queue.enqueue({
    path: "/api/v1/simulated-submit",
    body: {},
    images: [{ id: "a", file, source: "CAMERA" }],
  });

  const result = await queue.flush(command);
  assert.equal(result.ok, false);
  assert.equal(result.reason, "upload_failed");
  assert.equal(sends.length, 0);
  assert.equal(result.command.status, "awaiting_upload");
});

test("thứ tự: upload xong rồi mới gửi lệnh; cùng khóa", async () => {
  const log = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage(_file, source) {
      log.push(`upload:${source}`);
      return "uid-9";
    },
    async sendCommand(cmd) {
      log.push(`send:${cmd.idempotencyKey}`);
      return { status: 201 };
    },
  });

  const command = await queue.enqueue({
    path: "/api/v1/simulated-submit",
    body: { x: 1 },
    idempotencyKey: "k-order",
    images: [
      { id: "a", file: new Blob(["a"]), source: "CAMERA" },
      { id: "b", file: new Blob(["b"]), source: "LIBRARY" },
    ],
  });

  const result = await queue.flush(command);
  assert.equal(result.ok, true);
  assert.deepEqual(log, ["upload:CAMERA", "upload:LIBRARY", "send:k-order"]);
});

test("mở lại app: dùng lại uploadId + Idempotency-Key từ dữ liệu đã lưu", async () => {
  const shared = createMemoryKvStore();
  const uploads = [];
  const sends = [];

  const queue1 = createCommandQueue({
    kv: shared,
    async uploadImage() {
      uploads.push("q1");
      return "up-persisted";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      throw networkError("first send fails");
    },
  });

  const file = new Blob(["x"], { type: "image/jpeg" });
  const command = await queue1.enqueue({
    path: "/api/v1/simulated-submit",
    body: { note: "retry-me" },
    idempotencyKey: "stable-key-restart",
    images: [{ id: "a", file, source: "LIBRARY" }],
  });
  const first = await queue1.flush(command);
  assert.equal(first.ok, false);
  assert.equal(first.command.images[0].uploadId, "up-persisted");

  const persisted = JSON.parse(await shared.getItem(queue1.QUEUE_KEY));
  assert.equal(persisted[0].idempotencyKey, "stable-key-restart");
  assert.equal(persisted[0].images[0].uploadId, "up-persisted");
  assert.equal("file" in persisted[0].images[0], false);
  assert.equal("_file" in persisted[0].images[0], false);

  // Instance mới (mở lại app) chỉ có dữ liệu đã lưu — không có Blob.
  const queue2 = createCommandQueue({
    kv: shared,
    async uploadImage() {
      uploads.push("q2");
      return "should-not-run";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 200, data: { ok: true } };
    },
  });

  const reloaded = await queue2.getById(command.id);
  assert.ok(reloaded);
  assert.equal(reloaded.idempotencyKey, "stable-key-restart");
  const second = await queue2.flush(reloaded);
  assert.equal(second.ok, true);
  assert.equal(uploads.length, 1, "không tải lại ảnh đã có uploadId");
  assert.equal(sends[1].idempotencyKey, "stable-key-restart");
  assert.deepEqual(sends[1].body.imageUploadIds, ["up-persisted"]);
});

test("sau restart, ảnh chưa upload → needs_repick (không gửi lệnh)", async () => {
  const shared = createMemoryKvStore();
  const sends = [];
  const queue1 = createCommandQueue({
    kv: shared,
    async uploadImage() {
      throw networkError("upload fail");
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 200 };
    },
  });

  const command = await queue1.enqueue({
    path: "/api/v1/simulated-submit",
    body: {},
    idempotencyKey: "key-repick",
    images: [{ id: "a", file: new Blob(["x"]), source: "CAMERA" }],
  });
  await queue1.flush(command);

  const queue2 = createCommandQueue({
    kv: shared,
    async uploadImage() {
      return "nope";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 200 };
    },
  });
  const reloaded = await queue2.getById(command.id);
  const result = await queue2.flush(reloaded);
  assert.equal(result.ok, false);
  assert.equal(result.reason, "needs_repick");
  assert.equal(sends.length, 0);
  assert.equal(reloaded.idempotencyKey, "key-repick");
});

test("sendCommand trả 500 → giữ lệnh, gửi lại cùng Idempotency-Key, 2xx mới xóa", async () => {
  const sends = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-500";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return sends.length === 1
        ? { status: 500, data: { code: "INTERNAL_ERROR", message: "Lỗi máy chủ" } }
        : { status: 201, data: { id: "g-1" } };
    },
  });
  const command = await enqueueOne(queue);

  const first = await queue.flush(command);
  assert.equal(first.ok, false);
  assert.equal(first.reason, "command_retry");
  const kept = await queue.getById(command.id);
  assert.ok(kept, "500 không được xóa lệnh");
  assert.equal(kept.status, "awaiting_command");
  assert.deepEqual(kept.lastError, { status: 500, code: "INTERNAL_ERROR", message: "Lỗi máy chủ" });
  assert.equal(kept.images[0].uploadId, "up-500");

  const second = await queue.flush(kept);
  assert.equal(second.ok, true);
  assert.equal(await queue.getById(command.id), null);
  assert.deepEqual(sends.map((s) => s.idempotencyKey), ["k-status", "k-status"]);
});

test("sendCommand trả 429 → giữ lệnh để gửi lại", async () => {
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-429";
    },
    async sendCommand() {
      return { status: 429, data: { code: "TOO_MANY_REQUESTS", message: "Chậm lại" } };
    },
  });
  const command = await enqueueOne(queue);
  const result = await queue.flush(command);
  assert.equal(result.reason, "command_retry");
  assert.equal((await queue.getById(command.id)).status, "awaiting_command");
});

test("sendCommand trả 409 GROUP_MERGED → failed, giữ lastError, không xóa, không tự gửi lại", async () => {
  const sends = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-409";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 409, data: { code: "GROUP_MERGED", message: "Nhóm đã được gộp" } };
    },
  });
  const command = await enqueueOne(queue);

  const first = await queue.flush(command);
  assert.equal(first.ok, false);
  assert.equal(first.reason, "command_rejected");
  const kept = await queue.getById(command.id);
  assert.ok(kept, "4xx không được xóa im lặng");
  assert.equal(kept.status, "failed");
  assert.deepEqual(kept.lastError, { status: 409, code: "GROUP_MERGED", message: "Nhóm đã được gộp" });

  const again = await queue.flush(kept);
  assert.equal(again.reason, "failed");
  assert.equal(sends.length, 1, "lệnh failed không tự gửi lại");

  const manual = await queue.flush(kept, { retryFailed: true });
  assert.equal(manual.reason, "command_rejected");
  assert.equal(sends.length, 2);
  assert.equal(sends[1].idempotencyKey, "k-status");
});

test("sendCommand trả 400 INVALID_STATE → failed", async () => {
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-400";
    },
    async sendCommand() {
      return { status: 400, data: { code: "INVALID_STATE", message: "Sai trạng thái" } };
    },
  });
  const command = await enqueueOne(queue);
  await queue.flush(command);
  const kept = await queue.getById(command.id);
  assert.equal(kept.status, "failed");
  assert.equal(kept.lastError.code, "INVALID_STATE");
});

test("sendCommand trả 426 → awaiting_update, giữ lệnh", async () => {
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      return "up-426";
    },
    async sendCommand() {
      return { status: 426, data: { code: "APP_VERSION_TOO_OLD", message: "Cần cập nhật" } };
    },
  });
  const command = await enqueueOne(queue);
  const result = await queue.flush(command);
  assert.equal(result.reason, "update_required");
  assert.equal((await queue.getById(command.id)).status, "awaiting_update");
});

for (const status of [429, 503]) {
  test(`upload trả HTTP ${status} → awaiting_upload, không ném lỗi, chưa gửi lệnh`, async () => {
    const sends = [];
    const queue = createCommandQueue({
      kv: createMemoryKvStore(),
      async uploadImage() {
        throw httpError(status, { code: "TOO_MANY_REQUESTS", message: "Thử lại sau" });
      },
      async sendCommand(cmd) {
        sends.push(cmd);
        return { status: 200 };
      },
    });
    const command = await enqueueOne(queue);
    const result = await queue.flush(command);
    assert.equal(result.ok, false);
    assert.equal(result.reason, "upload_failed");
    assert.equal(sends.length, 0);
    const kept = await queue.getById(command.id);
    assert.equal(kept.status, "awaiting_upload");
    assert.equal(kept.lastError.status, status);
  });
}

test("upload trả 400 → failed kèm lastError, không xóa lệnh", async () => {
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      throw httpError(400, { code: "VALIDATION_FAILED", message: "Ảnh không hợp lệ" });
    },
    async sendCommand() {
      return { status: 200 };
    },
  });
  const command = await enqueueOne(queue);
  const result = await queue.flush(command);
  assert.equal(result.reason, "upload_rejected");
  const kept = await queue.getById(command.id);
  assert.equal(kept.status, "failed");
  assert.equal(kept.lastError.code, "VALIDATION_FAILED");
});

test("iOS WebKit 'Load failed' (TypeError trần) được coi là lỗi mạng", async () => {
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      throw new TypeError("Load failed");
    },
    async sendCommand() {
      return { status: 200 };
    },
  });
  const command = await enqueueOne(queue);
  const result = await queue.flush(command);
  assert.equal(result.reason, "upload_failed");
  assert.equal((await queue.getById(command.id)).status, "awaiting_upload");
});

test("upload thành công phía máy chủ nhưng mất phản hồi → gửi lại cùng khóa UUID, nhận lại uploadId cũ", async () => {
  const shared = createMemoryKvStore();
  const serverUploads = new Map();
  const keysSent = [];
  let dropResponse = true;
  let created = 0;

  async function fakeServerUpload(_file, _source, opts) {
    keysSent.push(opts?.idempotencyKey);
    let uploadId = serverUploads.get(opts.idempotencyKey);
    if (!uploadId) {
      created += 1;
      uploadId = `srv-${created}`;
      serverUploads.set(opts.idempotencyKey, uploadId);
    }
    if (dropResponse) {
      dropResponse = false;
      throw new TypeError("Load failed");
    }
    return uploadId;
  }

  const sends = [];
  const queue1 = createCommandQueue({
    kv: shared,
    uploadImage: fakeServerUpload,
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 201 };
    },
  });
  const file = new Blob(["x"]);
  const command = await enqueueOne(queue1, { images: [{ id: "a", file, source: "CAMERA" }] });

  const persisted = JSON.parse(await shared.getItem(queue1.QUEUE_KEY));
  const uploadKey = persisted[0].images[0].uploadKey;
  assert.match(uploadKey, UUID_RE, "khóa upload là UUID lưu cùng ảnh lúc enqueue");
  assert.notEqual(uploadKey, persisted[0].idempotencyKey);

  const first = await queue1.flush(command);
  assert.equal(first.reason, "upload_failed");

  // Mở lại app: instance mới chỉ có dữ liệu đã lưu, người dùng vẫn còn file trong phiên.
  const queue2 = createCommandQueue({
    kv: shared,
    uploadImage: fakeServerUpload,
    async sendCommand(cmd) {
      sends.push(cmd);
      return { status: 201 };
    },
  });
  const reloaded = await queue2.getById(command.id);
  const second = await queue2.flush(reloaded, { filesByImageId: { a: file } });

  assert.equal(second.ok, true);
  assert.deepEqual(keysSent, [uploadKey, uploadKey]);
  assert.equal(created, 1, "máy chủ không tạo upload mới");
  assert.deepEqual(sends[0].body.imageUploadIds, ["srv-1"]);
});

test("lệnh cũ chưa có uploadKey → sinh và lưu khóa trước khi upload", async () => {
  const shared = createMemoryKvStore();
  await shared.setItem(
    "cfrms.command_queue",
    JSON.stringify([
      {
        id: "legacy",
        method: "POST",
        path: "/api/v1/simulated-submit",
        body: {},
        idempotencyKey: "legacy-key",
        images: [{ id: "a", source: "LIBRARY", uploadId: null }],
        status: "awaiting_upload",
        lastError: null,
      },
    ]),
  );
  const keys = [];
  const queue = createCommandQueue({
    kv: shared,
    async uploadImage(_file, _source, opts) {
      keys.push(opts.idempotencyKey);
      throw networkError();
    },
    async sendCommand() {
      return { status: 200 };
    },
  });
  const legacy = await queue.getById("legacy");
  await queue.flush(legacy, { filesByImageId: { a: new Blob(["x"]) } });
  const stored = await queue.getById("legacy");
  assert.match(stored.images[0].uploadKey, UUID_RE);
  assert.equal(keys[0], stored.images[0].uploadKey);
});

test("sendCommand trả 409 CONSENT_REQUIRED → awaiting_consent, giữ nguyên Idempotency-Key và uploadId để gửi lại", async () => {
  const sends = [];
  const uploads = [];
  const queue = createCommandQueue({
    kv: createMemoryKvStore(),
    async uploadImage() {
      uploads.push("u1");
      return "up-consent-1";
    },
    async sendCommand(cmd) {
      sends.push(cmd);
      return sends.length === 1
        ? {
            status: 409,
            data: { code: "CONSENT_REQUIRED", message: "Cần đồng ý xử lý dữ liệu" },
          }
        : { status: 201, data: { id: "r-1" } };
    },
  });

  const command = await enqueueOne(queue, { idempotencyKey: "k-consent-1" });
  const first = await queue.flush(command);
  assert.equal(first.ok, false);
  assert.equal(first.reason, "consent_required");

  const kept = await queue.getById(command.id);
  assert.ok(kept);
  assert.equal(kept.status, "awaiting_consent");
  assert.equal(kept.idempotencyKey, "k-consent-1");
  assert.equal(kept.images[0].uploadId, "up-consent-1");
  assert.equal(kept.lastError.code, "CONSENT_REQUIRED");

  const second = await queue.flush(kept);
  assert.equal(second.ok, true);
  assert.equal(await queue.getById(command.id), null);
  assert.equal(uploads.length, 1);
  assert.deepEqual(
    sends.map((s) => s.idempotencyKey),
    ["k-consent-1", "k-consent-1"],
  );
});
