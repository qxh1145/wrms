import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { test } from "node:test";

import { COPY } from "./copy.js";
import {
  applyAutoLocation,
  applyPin,
  applySubmitLocationError,
  applyText,
  emptyLocation,
  emptyWizardState,
  evaluateContinue,
  isTextInputLocked,
  patchWizard,
  toSubmissionLocation,
} from "./location-state.js";

const repoRoot = join(dirname(fileURLToPath(import.meta.url)), "..", "..", "..", "..");
const realBoundary = JSON.parse(
  readFileSync(join(repoRoot, "config", "boundary.geojson"), "utf8"),
);

test("AC02: chưa ghim và chữ rỗng thì chặn, không có vị trí mặc định", () => {
  const location = emptyLocation();
  assert.equal(location.lat, null);
  assert.equal(location.lng, null);
  const result = evaluateContinue(location, realBoundary);
  assert.equal(result.ok, false);
  assert.equal(result.message, COPY.needLocation);
});

test("AC03: TEXT có nội dung, chưa ghim thì đi tiếp, không sinh tọa độ", () => {
  const location = applyText(emptyLocation(), "  Tổ 5 Hòa Xuân  ");
  const result = evaluateContinue(location, realBoundary);
  assert.equal(result.ok, true);
  assert.deepEqual(result.payload, { source: "TEXT", text: "Tổ 5 Hòa Xuân" });
  assert.equal(toSubmissionLocation(location).lat, undefined);
});

test("AC03: TEXT chỉ khoảng trắng bị chặn", () => {
  const location = applyText(emptyLocation(), "   ");
  assert.equal(evaluateContinue(location, realBoundary).ok, false);
});

test("AC05: GPS và EXIF khóa ô chữ, kéo ghim vẫn khóa", () => {
  let location = applyAutoLocation(emptyLocation(), {
    lat: 15.984742,
    lng: 108.195222,
    source: "GPS",
  });
  assert.equal(isTextInputLocked(location), true);
  location = applyText(location, "không được nhận");
  assert.equal(location.text, "");
  location = applyPin(location, 15.968587, 108.210366);
  assert.equal(location.source, "PIN");
  assert.equal(isTextInputLocked(location), true);

  const exif = applyAutoLocation(emptyLocation(), {
    lat: 15.999936,
    lng: 108.218051,
    source: "EXIF",
  });
  assert.equal(exif.source, "EXIF");
  assert.equal(isTextInputLocked(exif), true);
});

test("AC06: đặt ghim đổi nguồn PIN và tọa độ", () => {
  const pinned = applyPin(applyText(emptyLocation(), "chữ cũ"), 15.984742, 108.195222);
  assert.equal(pinned.source, "PIN");
  assert.equal(pinned.lat, 15.984742);
  assert.equal(pinned.lng, 108.195222);
  const payload = toSubmissionLocation(pinned);
  assert.deepEqual(payload, { source: "PIN", lat: 15.984742, lng: 108.195222 });
});

test("AC07/AC08: ngoài phường chặn, trong từng khu vực cho đi", () => {
  const outside = applyPin(emptyLocation(), 16.0611, 108.2271);
  const blocked = evaluateContinue(outside, realBoundary);
  assert.equal(blocked.ok, false);
  assert.equal(blocked.message, COPY.outOfBoundary);

  for (const [lat, lng] of [
    [15.984742, 108.195222],
    [15.968587, 108.210366],
    [15.999936, 108.218051],
  ]) {
    const inside = applyPin(emptyLocation(), lat, lng);
    assert.equal(evaluateContinue(inside, realBoundary).ok, true);
  }
});

test("AC11: map lỗi, không tọa độ, có TEXT thì đi tiếp", () => {
  const location = applyText(emptyLocation(), "Gần cầu Hòa Xuân");
  assert.equal(evaluateContinue(location, realBoundary, { mapFailed: true }).ok, true);
  assert.equal(evaluateContinue(emptyLocation(), realBoundary, { mapFailed: true }).ok, false);
});

test("CFG02: boundary sai không cho tọa độ đi tiếp", () => {
  const location = applyPin(emptyLocation(), 15.984742, 108.195222);
  const result = evaluateContinue(location, { type: "broken" });
  assert.equal(result.ok, false);
  assert.equal(result.retryConfig, true);
});

test("AC04/UI01: lỗi gửi giữ loại, mô tả, ảnh", () => {
  const state = patchWizard(emptyWizardState(), {
    categoryId: "RAC",
    description: "Rác đọng",
    images: [{ id: "img-1", uploadId: "up-1" }],
    location: applyText(emptyLocation(), "Tổ 1"),
  });
  const rejected = applySubmitLocationError(state, {
    message: "Không xác định được vị trí từ nội dung đã nhập.",
  });
  assert.equal(rejected.categoryId, "RAC");
  assert.equal(rejected.description, "Rác đọng");
  assert.equal(rejected.images[0].uploadId, "up-1");
  assert.equal(rejected.location.text, "Tổ 1");
  assert.equal(rejected.submitError, "Không xác định được vị trí từ nội dung đã nhập.");
});
