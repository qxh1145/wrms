import assert from "node:assert/strict";
import { test } from "node:test";

import { createCommandQueue } from "./command-queue.js";
import { createMemoryKvStore } from "./kv-store.js";

function networkError(message = "Failed to fetch") {
  const err = new TypeError(message);
  err.isNetworkError = true;
  return err;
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
