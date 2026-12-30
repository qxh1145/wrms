import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { test } from "node:test";

import {
  boundingBox,
  coversWard,
  isValidWgs84,
  parseBoundary,
} from "./boundary.js";

const repoRoot = join(dirname(fileURLToPath(import.meta.url)), "..", "..", "..", "..");
const realBoundary = JSON.parse(
  readFileSync(join(repoRoot, "config", "boundary.geojson"), "utf8"),
);

test("nội bộ ba khu vực và biên chung được covers", () => {
  assert.equal(coversWard(realBoundary, 15.984742, 108.195222), true);
  assert.equal(coversWard(realBoundary, 15.968587, 108.210366), true);
  assert.equal(coversWard(realBoundary, 15.999936, 108.218051), true);
  assert.equal(coversWard(realBoundary, 15.979872, 108.204097), true);
  assert.equal(coversWard(realBoundary, 16.001973, 108.207067), true);
  assert.equal(coversWard(realBoundary, 15.980982, 108.209853), true);
});

test("điểm ngoài phường bị từ chối", () => {
  assert.equal(coversWard(realBoundary, 16.0611, 108.2271), false);
  assert.equal(coversWard(realBoundary, 15.93, 108.215), false);
  assert.equal(coversWard(realBoundary, 16.0, 108.3), false);
});

test("đảo lat/lng làm điểm mẫu Hòa Châu không còn trong phường", () => {
  assert.equal(coversWard(realBoundary, 108.195222, 15.984742), false);
});

test("bounding box chứa điểm ngoài polygon", () => {
  const box = boundingBox(realBoundary);
  assert.ok(box);
  let found = null;
  for (let lat = box.south; lat <= box.north && !found; lat += 0.002) {
    for (let lng = box.west; lng <= box.east; lng += 0.002) {
      if (!coversWard(realBoundary, lat, lng)) {
        found = { lat, lng };
        break;
      }
    }
  }
  assert.ok(found, "cần một điểm trong bbox nhưng ngoài polygon");
  assert.equal(coversWard(realBoundary, found.lat, found.lng), false);
  assert.ok(found.lat >= box.south && found.lat <= box.north);
  assert.ok(found.lng >= box.west && found.lng <= box.east);
});

test("tọa độ không hữu hạn hoặc ngoài WGS84 bị loại", () => {
  assert.equal(isValidWgs84(Number.NaN, 108.2), false);
  assert.equal(isValidWgs84(15.98, Number.POSITIVE_INFINITY), false);
  assert.equal(isValidWgs84(91, 108.2), false);
  assert.equal(coversWard(realBoundary, 91, 108.2), false);
});

test("boundary thiếu hoặc sai cấu trúc không parse được", () => {
  assert.equal(parseBoundary(null).ok, false);
  assert.equal(parseBoundary({ type: "FeatureCollection", features: [] }).ok, false);
  assert.equal(boundingBox({ type: "Nope" }), null);
});

test("MultiPolygon và lỗ: điểm trong lỗ không covers, điểm trên biên lỗ covers", () => {
  const collection = {
    type: "FeatureCollection",
    features: [
      {
        type: "Feature",
        properties: { areaCode: "HOA_CHAU" },
        geometry: {
          type: "MultiPolygon",
          coordinates: [
            [
              [
                [0, 0],
                [4, 0],
                [4, 4],
                [0, 4],
                [0, 0],
              ],
              [
                [1, 1],
                [1, 2],
                [2, 2],
                [2, 1],
                [1, 1],
              ],
            ],
            [
              [
                [10, 10],
                [12, 10],
                [12, 12],
                [10, 12],
                [10, 10],
              ],
            ],
          ],
        },
      },
      {
        type: "Feature",
        properties: { areaCode: "HOA_PHUOC" },
        geometry: {
          type: "Polygon",
          coordinates: [
            [
              [20, 0],
              [22, 0],
              [22, 2],
              [20, 2],
              [20, 0],
            ],
          ],
        },
      },
      {
        type: "Feature",
        properties: { areaCode: "HOA_XUAN" },
        geometry: {
          type: "Polygon",
          coordinates: [
            [
              [30, 0],
              [32, 0],
              [32, 2],
              [30, 2],
              [30, 0],
            ],
          ],
        },
      },
    ],
  };
  assert.equal(parseBoundary(collection).ok, true);
  assert.equal(coversWard(collection, 0.5, 0.5), true);
  assert.equal(coversWard(collection, 1.5, 1.5), false);
  assert.equal(coversWard(collection, 1, 1.5), true);
  assert.equal(coversWard(collection, 11, 11), true);
  assert.equal(coversWard(collection, 0, 2), true);
});
