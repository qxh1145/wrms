import assert from "node:assert/strict";
import { readdirSync, readFileSync, statSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { test } from "node:test";

const srcRoot = join(dirname(fileURLToPath(import.meta.url)), "..");
const miniAppRoot = join(srcRoot, "..");

function walk(dir, out = []) {
  for (const name of readdirSync(dir)) {
    const path = join(dir, name);
    if (statSync(path).isDirectory()) {
      walk(path, out);
    } else if (/\.(js|jsx|mjs)$/.test(name)) {
      out.push(path);
    }
  }
  return out;
}

test("AC12: Mini App không gọi geocode và không đóng gói boundary.geojson", () => {
  const files = walk(srcRoot);
  const forbidden = [
    /maps\.googleapis\.com/i,
    /Geocoder/,
    /places\.Autocomplete/,
    /reverse.?geocod/i,
    /boundary\.geojson/,
    /protomaps\.github\.io/i,
    /build\.protomaps\.com/i,
    /tile\.openstreetmap\.org/i,
    /unpkg\.com\/maplibre/i,
    /@googlemaps\/js-api-loader/,
  ];
  for (const file of files) {
    if (file.endsWith(".test.mjs") || file.endsWith(".local.test.mjs")) {
      continue;
    }
    const text = readFileSync(file, "utf8");
    for (const pattern of forbidden) {
      assert.equal(pattern.test(text), false, `${file} khớp ${pattern}`);
    }
  }
  const pkg = readFileSync(join(miniAppRoot, "package.json"), "utf8");
  assert.equal(pkg.includes("leaflet"), false);
  assert.equal(pkg.includes("@googlemaps/js-api-loader"), false);
  assert.equal(pkg.includes("maplibre-gl"), true);
  assert.equal(pkg.includes("pmtiles"), true);
});
