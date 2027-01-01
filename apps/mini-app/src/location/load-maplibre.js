import { addProtocol, setWorkerUrl } from "maplibre-gl";
import { Protocol } from "pmtiles";
// Copy worker as a static asset. Vite 5 `?worker` hạ target xuống es2015 và vỡ bigint của MapLibre 6.
// @ts-expect-error Vite asset URL import
import workerUrl from "maplibre-gl/dist/maplibre-gl-worker.mjs?url";

let runtimeReady = false;

/** Nạp worker MapLibre và protocol pmtiles một lần. */
export function ensureMapLibreRuntime() {
  if (runtimeReady) {
    return;
  }
  setWorkerUrl(workerUrl);
  const protocol = new Protocol();
  addProtocol("pmtiles", protocol.tile);
  runtimeReady = true;
}

/** Chỉ dùng trong test. */
export function resetMapLibreRuntimeForTests() {
  runtimeReady = false;
}
