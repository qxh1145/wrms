#!/usr/bin/env node
/**
 * Kiểm GET thật (không dùng HEAD) cho /map/: Range 206, CORS origin Zalo, style nội bộ.
 *
 *   node deploy/verify-map-http.mjs --base http://127.0.0.1:8088
 */
function argValue(flag, fallback) {
  const index = process.argv.indexOf(flag);
  if (index >= 0 && process.argv[index + 1]) {
    return process.argv[index + 1];
  }
  return fallback;
}

const base = argValue("--base", process.env.CFRMS_MAP_HTTP_BASE ?? "http://127.0.0.1:8088").replace(
  /\/$/,
  "",
);
const zaloOrigin = "https://h5.zdn.vn";

async function get(path, headers = {}) {
  const response = await fetch(`${base}${path}`, { method: "GET", headers });
  const buffer = Buffer.from(await response.arrayBuffer());
  return { response, buffer };
}

function header(response, name) {
  return response.headers.get(name);
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

async function main() {
  const style = await get("/map/style.json");
  assert(style.response.status === 200, `style.json status ${style.response.status}`);
  const styleJson = JSON.parse(style.buffer.toString("utf8"));
  const serialized = JSON.stringify(styleJson);
  const urls = [...serialized.matchAll(/https?:\/\/[^"'\\\s]+/g)].map((match) => match[0]);
  for (const url of urls) {
    assert(url.startsWith(base), `style trỏ tên miền ngoài: ${url}`);
  }
  assert(String(styleJson.glyphs ?? "").startsWith(`${base}/map/`), "glyphs không trỏ /map/");
  assert(String(styleJson.sprite ?? "").startsWith(`${base}/map/`), "sprite không trỏ /map/");
  const sourceUrl = styleJson.sources?.protomaps?.url ?? "";
  assert(sourceUrl.includes(`${base}/map/`), `pmtiles url không thuộc máy chủ dự án: ${sourceUrl}`);

  const full = await get("/map/hoa-xuan.pmtiles");
  assert(full.response.status === 200, `PMTiles GET status ${full.response.status}`);
  assert(full.buffer.length > 0, "PMTiles GET rỗng");

  const ranged = await get("/map/hoa-xuan.pmtiles", { Range: "bytes=0-1" });
  assert(ranged.response.status === 206, `Range phải 206, nhận ${ranged.response.status}`);
  const contentRange = header(ranged.response, "content-range");
  assert(contentRange && /^bytes 0-1\//.test(contentRange), `Content-Range không hợp lệ: ${contentRange}`);
  assert(ranged.buffer.length === 2, `body Range phải 2 byte, nhận ${ranged.buffer.length}`);

  const cors = await get("/map/style.json", { Origin: zaloOrigin });
  assert(cors.response.status === 200, `CORS GET status ${cors.response.status}`);
  assert(
    header(cors.response, "access-control-allow-origin") === zaloOrigin,
    `ACAO không khớp origin Zalo: ${header(cors.response, "access-control-allow-origin")}`,
  );
  assert(
    header(cors.response, "access-control-allow-credentials") !== "true",
    "CORS /map/ không được bật credentials",
  );
  const exposed = (header(cors.response, "access-control-expose-headers") ?? "").toLowerCase();
  for (const name of ["accept-ranges", "content-range", "content-length"]) {
    assert(exposed.includes(name), `thiếu expose ${name}`);
  }

  const preflight = await fetch(`${base}/map/hoa-xuan.pmtiles`, {
    method: "OPTIONS",
    headers: {
      Origin: zaloOrigin,
      "Access-Control-Request-Method": "GET",
      "Access-Control-Request-Headers": "Range",
    },
  });
  assert(preflight.status === 204 || preflight.status === 200, `preflight status ${preflight.status}`);
  assert(
    preflight.headers.get("access-control-allow-origin") === zaloOrigin,
    "preflight ACAO không khớp origin Zalo",
  );
  const allowHeaders = (preflight.headers.get("access-control-allow-headers") ?? "").toLowerCase();
  assert(allowHeaders.includes("range"), "preflight không cho phép Range");

  const fontProbe = await get("/map/sprites/v4/light.json");
  assert(fontProbe.response.status === 200, `sprite json status ${fontProbe.response.status}`);

  console.log("GET /map/style.json 200");
  console.log(`GET /map/hoa-xuan.pmtiles 200 (${full.buffer.length} byte)`);
  console.log(`GET Range bytes=0-1 → ${ranged.response.status} ${contentRange} body=${ranged.buffer.length}`);
  console.log(`CORS ${zaloOrigin} ACAO=${header(cors.response, "access-control-allow-origin")}`);
  console.log("style URLs thuộc máy chủ dự án");
}

main().catch((error) => {
  console.error(error instanceof Error ? error.message : error);
  process.exit(1);
});
