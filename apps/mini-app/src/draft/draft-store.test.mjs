import assert from "node:assert/strict";
import { test } from "node:test";

import { createMemoryKvStore } from "../queue/kv-store.js";
import {
  DRAFT_KEY,
  canSubmitDraft,
  clearDraft,
  imagesNeedingRepick,
  loadDraft,
  readDraftRaw,
  saveDraft,
  sanitizeDraft,
} from "./draft-store.js";

async function forkKv(source, key) {
  const next = createMemoryKvStore();
  const value = await source.getItem(key);
  if (value != null) {
    await next.setItem(key, value);
  }
  return next;
}

test("khôi phục chữ và vị trí từ dữ liệu đã lưu (giả lập mở lại app)", async () => {
  const kv = createMemoryKvStore();
  await saveDraft(kv, {
    text: "S8 probe",
    location: { lat: 15.98, lng: 108.215 },
    images: [{ id: "a", source: "LIBRARY", uploadId: "uid-1" }],
  });

  const restored = await loadDraft(await forkKv(kv, DRAFT_KEY));
  assert.ok(restored);
  assert.equal(restored.text, "S8 probe");
  assert.deepEqual(restored.location, { lat: 15.98, lng: 108.215 });
  assert.equal(restored.images[0].uploadId, "uid-1");
});

test("dữ liệu lưu không chứa filePath, blob URL, base64 hay Blob", async () => {
  const kv = createMemoryKvStore();
  await saveDraft(kv, {
    text: "hello",
    location: { lat: 1, lng: 2 },
    images: [
      {
        id: "a",
        source: "CAMERA",
        uploadId: null,
        filePath: "blob:https://h5.zdn.vn/abc",
        base64: "iVBORw0KGgoAAAANSUhEUg==",
        file: new Blob(["x"]),
      },
    ],
    filePath: "blob:https://evil",
    photoBase64: "aaaa",
  });

  const raw = await readDraftRaw(kv);
  assert.ok(raw);
  assert.equal(raw.includes("blob:"), false);
  assert.equal(raw.includes("base64"), false);
  assert.equal(raw.includes("filePath"), false);
  assert.equal(raw.includes("photoBase64"), false);
  assert.equal(raw.includes("iVBORw0KGgo"), false);

  const draft = sanitizeDraft(JSON.parse(raw));
  assert.deepEqual(draft.images, [
    { id: "a", source: "CAMERA", uploadId: null },
  ]);
  assert.equal(canSubmitDraft(draft), false);
  assert.equal(imagesNeedingRepick(draft).length, 1);
});

test("ảnh đã có uploadId thì gửi được; ảnh chưa upload bắt chọn lại", () => {
  const ready = sanitizeDraft({
    text: "x",
    location: null,
    images: [{ id: "a", source: "LIBRARY", uploadId: "u-1" }],
  });
  assert.equal(canSubmitDraft(ready), true);

  const pending = sanitizeDraft({
    text: "x",
    images: [
      { id: "a", source: "LIBRARY", uploadId: "u-1" },
      { id: "b", source: "CAMERA", uploadId: null },
    ],
  });
  assert.equal(canSubmitDraft(pending), false);
  assert.deepEqual(
    imagesNeedingRepick(pending).map((i) => i.id),
    ["b"],
  );
});

test("clearDraft xóa kho", async () => {
  const kv = createMemoryKvStore();
  await saveDraft(kv, { text: "t", location: null, images: [] });
  await clearDraft(kv);
  assert.equal(await loadDraft(kv), null);
});

test("sanitizeDraft bỏ vị trí NaN/Infinity", () => {
  assert.equal(sanitizeDraft({ text: "x", location: { lat: Number.NaN, lng: 108 } }).location, null);
  assert.equal(sanitizeDraft({ text: "x", location: { lat: 16, lng: Infinity } }).location, null);
  assert.deepEqual(sanitizeDraft({ text: "x", location: { lat: 16, lng: 108 } }).location, { lat: 16, lng: 108 });
});
