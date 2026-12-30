/**
 * Kiểm ranh giới phía client từ GeoJSON của GET /config.
 * GeoJSON dùng [lng, lat]; ứng dụng dùng lat/lng WGS84.
 * Điểm trên biên được coi là nằm trong (cùng semantics covers của backend).
 */

const AREA_CODES = new Set(["HOA_CHAU", "HOA_PHUOC", "HOA_XUAN"]);
const ON_EDGE_EPS = 1e-10;

/**
 * @param {unknown} lat
 * @param {unknown} lng
 * @returns {boolean}
 */
export function isValidWgs84(lat, lng) {
  return (
    typeof lat === "number" &&
    typeof lng === "number" &&
    Number.isFinite(lat) &&
    Number.isFinite(lng) &&
    lat >= -90 &&
    lat <= 90 &&
    lng >= -180 &&
    lng <= 180
  );
}

/**
 * @param {unknown} boundary
 * @returns {{ ok: true, collection: object } | { ok: false, reason: string }}
 */
export function parseBoundary(boundary) {
  if (!boundary || typeof boundary !== "object") {
    return { ok: false, reason: "missing" };
  }
  const collection = /** @type {{ type?: unknown, features?: unknown }} */ (boundary);
  if (collection.type !== "FeatureCollection" || !Array.isArray(collection.features)) {
    return { ok: false, reason: "malformed" };
  }
  if (collection.features.length !== 3) {
    return { ok: false, reason: "malformed" };
  }
  const seen = new Set();
  for (const feature of collection.features) {
    if (!feature || typeof feature !== "object") {
      return { ok: false, reason: "malformed" };
    }
    const row = /** @type {{ type?: unknown, properties?: { areaCode?: unknown }, geometry?: unknown }} */ (
      feature
    );
    if (row.type !== "Feature" || !row.properties || typeof row.properties.areaCode !== "string") {
      return { ok: false, reason: "malformed" };
    }
    if (!AREA_CODES.has(row.properties.areaCode) || seen.has(row.properties.areaCode)) {
      return { ok: false, reason: "malformed" };
    }
    seen.add(row.properties.areaCode);
    const geometry = parseGeometry(row.geometry);
    if (geometry.ok === false) {
      return { ok: false, reason: geometry.reason };
    }
  }
  return { ok: true, collection };
}

/**
 * @param {unknown} geometry
 * @returns {{ ok: true } | { ok: false, reason: string }}
 */
function parseGeometry(geometry) {
  if (!geometry || typeof geometry !== "object") {
    return { ok: false, reason: "malformed" };
  }
  const row = /** @type {{ type?: unknown, coordinates?: unknown }} */ (geometry);
  if (row.type === "Polygon") {
    return isPolygonCoordinates(row.coordinates) ? { ok: true } : { ok: false, reason: "malformed" };
  }
  if (row.type === "MultiPolygon") {
    if (!Array.isArray(row.coordinates) || row.coordinates.length === 0) {
      return { ok: false, reason: "malformed" };
    }
    for (const polygon of row.coordinates) {
      if (!isPolygonCoordinates(polygon)) {
        return { ok: false, reason: "malformed" };
      }
    }
    return { ok: true };
  }
  return { ok: false, reason: "malformed" };
}

/** @param {unknown} coordinates */
function isPolygonCoordinates(coordinates) {
  if (!Array.isArray(coordinates) || coordinates.length === 0) {
    return false;
  }
  for (const ring of coordinates) {
    if (!Array.isArray(ring) || ring.length < 4) {
      return false;
    }
    for (const point of ring) {
      if (!Array.isArray(point) || point.length < 2) {
        return false;
      }
      const lng = Number(point[0]);
      const lat = Number(point[1]);
      if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
        return false;
      }
    }
  }
  return true;
}

/**
 * Khung bản đồ từ GeoJSON. Bounding box không phải polygon hợp lệ.
 * @param {object} collection
 * @returns {{ west: number, south: number, east: number, north: number } | null}
 */
export function boundingBox(collection) {
  const parsed = parseBoundary(collection);
  if (!parsed.ok) {
    return null;
  }
  let west = Infinity;
  let south = Infinity;
  let east = -Infinity;
  let north = -Infinity;
  for (const feature of parsed.collection.features) {
    for (const [lng, lat] of iteratePositions(feature.geometry)) {
      if (lng < west) west = lng;
      if (lng > east) east = lng;
      if (lat < south) south = lat;
      if (lat > north) north = lat;
    }
  }
  if (![west, south, east, north].every(Number.isFinite)) {
    return null;
  }
  return { west, south, east, north };
}

/**
 * @param {{ type: string, coordinates: unknown }} geometry
 * @returns {Generator<[number, number]>}
 */
function* iteratePositions(geometry) {
  const coordinates = /** @type {any[]} */ (geometry.coordinates);
  if (geometry.type === "Polygon") {
    for (const ring of coordinates) {
      for (const point of ring) {
        yield [Number(point[0]), Number(point[1])];
      }
    }
    return;
  }
  for (const polygon of coordinates) {
    for (const ring of polygon) {
      for (const point of ring) {
        yield [Number(point[0]), Number(point[1])];
      }
    }
  }
}

/**
 * @param {object} collection
 * @param {number} lat
 * @param {number} lng
 * @returns {boolean}
 */
export function coversWard(collection, lat, lng) {
  if (!isValidWgs84(lat, lng)) {
    return false;
  }
  const parsed = parseBoundary(collection);
  if (!parsed.ok) {
    return false;
  }
  for (const feature of parsed.collection.features) {
    if (coversGeometry(feature.geometry, lng, lat)) {
      return true;
    }
  }
  return false;
}

/**
 * @param {{ type: string, coordinates: any }} geometry
 * @param {number} lng
 * @param {number} lat
 */
function coversGeometry(geometry, lng, lat) {
  if (geometry.type === "Polygon") {
    return coversPolygon(geometry.coordinates, lng, lat);
  }
  return geometry.coordinates.some((polygon) => coversPolygon(polygon, lng, lat));
}

/**
 * @param {any[]} rings
 * @param {number} lng
 * @param {number} lat
 */
function coversPolygon(rings, lng, lat) {
  const shell = rings[0];
  if (onRing(shell, lng, lat)) {
    return true;
  }
  if (!ringContains(shell, lng, lat)) {
    return false;
  }
  for (let i = 1; i < rings.length; i += 1) {
    const hole = rings[i];
    if (onRing(hole, lng, lat)) {
      return true;
    }
    if (ringContains(hole, lng, lat)) {
      return false;
    }
  }
  return true;
}

/**
 * Ray casting; điểm trên cạnh đã được xử lý trước.
 * @param {any[]} ring
 * @param {number} lng
 * @param {number} lat
 */
function ringContains(ring, lng, lat) {
  let inside = false;
  for (let i = 0, j = ring.length - 1; i < ring.length; j = i, i += 1) {
    const xi = Number(ring[i][0]);
    const yi = Number(ring[i][1]);
    const xj = Number(ring[j][0]);
    const yj = Number(ring[j][1]);
    const intersect =
      yi > lat !== yj > lat && lng < ((xj - xi) * (lat - yi)) / (yj - yi + 0.0) + xi;
    if (intersect) {
      inside = !inside;
    }
  }
  return inside;
}

/**
 * @param {any[]} ring
 * @param {number} lng
 * @param {number} lat
 */
function onRing(ring, lng, lat) {
  for (let i = 0; i < ring.length - 1; i += 1) {
    if (onSegment(ring[i], ring[i + 1], lng, lat)) {
      return true;
    }
  }
  return false;
}

/**
 * @param {any} a
 * @param {any} b
 * @param {number} lng
 * @param {number} lat
 */
function onSegment(a, b, lng, lat) {
  const ax = Number(a[0]);
  const ay = Number(a[1]);
  const bx = Number(b[0]);
  const by = Number(b[1]);
  const cross = (lng - ax) * (by - ay) - (lat - ay) * (bx - ax);
  if (Math.abs(cross) > ON_EDGE_EPS) {
    return false;
  }
  const dot = (lng - ax) * (bx - ax) + (lat - ay) * (by - ay);
  if (dot < -ON_EDGE_EPS) {
    return false;
  }
  const lenSq = (bx - ax) * (bx - ax) + (by - ay) * (by - ay);
  return dot - lenSq <= ON_EDGE_EPS;
}

/**
 * Đường dẫn Google Maps / canvas từ một geometry, đổi [lng, lat] → {lat, lng}.
 * @param {{ type: string, coordinates: any }} geometry
 * @returns {{ lat: number, lng: number }[][]}
 */
export function geometryToLatLngRings(geometry) {
  /** @type {{ lat: number, lng: number }[][]} */
  const rings = [];
  const polygons = geometry.type === "Polygon" ? [geometry.coordinates] : geometry.coordinates;
  for (const polygon of polygons) {
    for (const ring of polygon) {
      rings.push(ring.map((point) => ({ lat: Number(point[1]), lng: Number(point[0]) })));
    }
  }
  return rings;
}
