#!/usr/bin/env node
/**
 * Cắt PMTiles theo bbox của config/boundary.geojson và sinh style/font/sprite
 * cho /map/. Không sửa file ranh giới. Không commit output (xem deploy/map-data/.gitignore).
 *
 *   node deploy/prepare-map.mjs --public-base http://127.0.0.1:8088/map
 *   node deploy/prepare-map.mjs --public-base https://demo.example.vn/map
 */
import { spawnSync } from "node:child_process";
import {
  copyFileSync,
  createWriteStream,
  existsSync,
  mkdirSync,
  readdirSync,
  readFileSync,
  rmSync,
  statSync,
  writeFileSync,
} from "node:fs";
import { dirname, join, resolve } from "node:path";
import { pipeline } from "node:stream/promises";
import { fileURLToPath, pathToFileURL } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const repoRoot = resolve(here, "..");
const boundaryPath = join(repoRoot, "config", "boundary.geojson");
const outDir = join(here, "map-data");
const toolsDir = join(here, "map-tools");
const cacheDir = join(here, "map-cache");
const PMTILES_NAME = "hoa-xuan.pmtiles";
const BUILD_DATE = process.env.CFRMS_PMTILES_BUILD ?? "20261231";
const SOURCE_URL =
  process.env.CFRMS_PMTILES_SOURCE ?? `https://build.protomaps.com/${BUILD_DATE}.pmtiles`;
const ASSETS_ZIP =
  process.env.CFRMS_BASEMAPS_ASSETS_ZIP ??
  "https://github.com/protomaps/basemaps-assets/archive/refs/heads/main.zip";
const PAD = 0.01;

function argValue(flag, fallback) {
  const index = process.argv.indexOf(flag);
  if (index >= 0 && process.argv[index + 1]) {
    return process.argv[index + 1];
  }
  return fallback;
}

function iteratePositions(geometry, out) {
  if (!geometry || typeof geometry !== "object") {
    return;
  }
  if (geometry.type === "Polygon") {
    for (const ring of geometry.coordinates ?? []) {
      for (const point of ring) {
        out.push(point);
      }
    }
    return;
  }
  if (geometry.type === "MultiPolygon") {
    for (const polygon of geometry.coordinates ?? []) {
      for (const ring of polygon) {
        for (const point of ring) {
          out.push(point);
        }
      }
    }
  }
}

function boundingBox(collection) {
  let west = Infinity;
  let south = Infinity;
  let east = -Infinity;
  let north = -Infinity;
  for (const feature of collection.features ?? []) {
    const points = [];
    iteratePositions(feature.geometry, points);
    for (const point of points) {
      const lng = Number(point[0]);
      const lat = Number(point[1]);
      if (lng < west) west = lng;
      if (lng > east) east = lng;
      if (lat < south) south = lat;
      if (lat > north) north = lat;
    }
  }
  if (![west, south, east, north].every(Number.isFinite)) {
    throw new Error("Không tính được bbox từ config/boundary.geojson");
  }
  return {
    west: west - PAD,
    south: south - PAD,
    east: east + PAD,
    north: north + PAD,
  };
}

async function download(url, dest) {
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error(`Tải ${url} thất bại: HTTP ${response.status}`);
  }
  mkdirSync(dirname(dest), { recursive: true });
  await pipeline(response.body, createWriteStream(dest));
}

function run(command, args, options = {}) {
  const result = spawnSync(command, args, {
    stdio: "inherit",
    shell: process.platform === "win32",
    ...options,
  });
  if (result.status !== 0) {
    throw new Error(`${command} ${args.join(" ")} thoát ${result.status}`);
  }
}

function extractZip(zipPath, dest) {
  mkdirSync(dest, { recursive: true });
  if (process.platform === "win32") {
    run("powershell", [
      "-NoProfile",
      "-Command",
      `Expand-Archive -LiteralPath '${zipPath.replaceAll("'", "''")}' -DestinationPath '${dest.replaceAll("'", "''")}' -Force`,
    ]);
    return;
  }
  run("unzip", ["-o", zipPath, "-d", dest]);
}

function findAssetsRoot(extractDir) {
  const entries = readdirSync(extractDir, { withFileTypes: true });
  for (const entry of entries) {
    if (!entry.isDirectory()) {
      continue;
    }
    const candidate = join(extractDir, entry.name);
    if (existsSync(join(candidate, "fonts")) && existsSync(join(candidate, "sprites"))) {
      return candidate;
    }
  }
  if (existsSync(join(extractDir, "fonts"))) {
    return extractDir;
  }
  throw new Error("Không thấy fonts/sprites trong basemaps-assets");
}

function copyDir(src, dest) {
  mkdirSync(dest, { recursive: true });
  for (const name of readdirSync(src)) {
    const from = join(src, name);
    const to = join(dest, name);
    if (statSync(from).isDirectory()) {
      copyDir(from, to);
    } else {
      copyFileSync(from, to);
    }
  }
}

function dockerExtract(bbox) {
  mkdirSync(outDir, { recursive: true });
  const bboxArg = `${bbox.west},${bbox.south},${bbox.east},${bbox.north}`;
  const outFile = join(outDir, PMTILES_NAME);
  if (existsSync(outFile) && process.argv.includes("--keep-pmtiles")) {
    console.log(`Giữ ${outFile} (--keep-pmtiles)`);
    return;
  }
  const mount = `${outDir.replaceAll("\\", "/")}:/data`;
  console.log(`Cắt PMTiles bbox=${bboxArg} từ ${SOURCE_URL}`);
  run("docker", [
    "run",
    "--rm",
    "-v",
    mount,
    "protomaps/go-pmtiles",
    "extract",
    SOURCE_URL,
    `/data/${PMTILES_NAME}`,
    `--bbox=${bboxArg}`,
  ]);
}

async function writeStyle(publicBase) {
  const basemapsEntry = join(toolsDir, "node_modules", "@protomaps", "basemaps", "dist", "esm", "index.js");
  const fallback = join(toolsDir, "node_modules", "@protomaps", "basemaps", "dist", "index.js");
  const modulePath = existsSync(basemapsEntry) ? basemapsEntry : fallback;
  const { layers, namedFlavor } = await import(pathToFileURL(modulePath).href);
  const base = publicBase.replace(/\/$/, "");
  const style = {
    version: 8,
    glyphs: `${base}/fonts/{fontstack}/{range}.pbf`,
    sprite: `${base}/sprites/v4/light`,
    sources: {
      protomaps: {
        type: "vector",
        url: `pmtiles://${base}/${PMTILES_NAME}`,
        attribution: "© OpenStreetMap, Protomaps",
      },
    },
    layers: layers("protomaps", namedFlavor("light"), { lang: "vi" }),
  };
  const json = `${JSON.stringify(style, null, 2)}\n`;
  const hosts = [...json.matchAll(/https?:\/\/[^"'\\\s]+/g)].map((match) => match[0]);
  for (const host of hosts) {
    if (!host.startsWith(base) && !host.startsWith(`pmtiles://${base}`)) {
      throw new Error(`style.json còn URL ngoài máy chủ dự án: ${host}`);
    }
  }
  writeFileSync(join(outDir, "style.json"), json);
}

async function main() {
  const publicBase = argValue(
    "--public-base",
    process.env.CFRMS_MAP_PUBLIC_BASE ?? "http://127.0.0.1:8088/map",
  );
  const collection = JSON.parse(readFileSync(boundaryPath, "utf8"));
  const bbox = boundingBox(collection);
  mkdirSync(outDir, { recursive: true });
  mkdirSync(cacheDir, { recursive: true });

  dockerExtract(bbox);

  const zipPath = join(cacheDir, "basemaps-assets.zip");
  if (!existsSync(zipPath)) {
    console.log(`Tải ${ASSETS_ZIP}`);
    await download(ASSETS_ZIP, zipPath);
  }
  const extractDir = join(cacheDir, "basemaps-assets");
  rmSync(extractDir, { recursive: true, force: true });
  extractZip(zipPath, extractDir);
  const assetsRoot = findAssetsRoot(extractDir);
  rmSync(join(outDir, "fonts"), { recursive: true, force: true });
  rmSync(join(outDir, "sprites"), { recursive: true, force: true });
  copyDir(join(assetsRoot, "fonts"), join(outDir, "fonts"));
  const spriteV4 = join(assetsRoot, "sprites", "v4");
  if (!existsSync(spriteV4)) {
    throw new Error("basemaps-assets thiếu sprites/v4");
  }
  copyDir(spriteV4, join(outDir, "sprites", "v4"));

  if (!existsSync(join(toolsDir, "node_modules", "@protomaps", "basemaps"))) {
    run("npm", ["install", "--omit=dev"], { cwd: toolsDir });
  }
  await writeStyle(publicBase);

  const pmtiles = join(outDir, PMTILES_NAME);
  const size = existsSync(pmtiles) ? statSync(pmtiles).size : 0;
  console.log(`Đã ghi ${outDir}`);
  console.log(`PMTiles: ${size} byte`);
  console.log(`style: ${publicBase.replace(/\/$/, "")}/style.json`);
}

main().catch((error) => {
  console.error(error instanceof Error ? error.message : error);
  process.exit(1);
});
