import React, { useEffect, useRef, useState } from "react";
import { Map, Marker } from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";

import { boundingBox, parseBoundary } from "./boundary.js";
import { ensureMapLibreRuntime } from "./load-maplibre.js";
import { hasWebGl } from "./webgl.js";

const MAP_HEIGHT = "100%";
const BOUNDARY_SOURCE = "ward-boundary";

/**
 * Bản đồ MapLibre giới hạn khung phường. Không tạo ghim mặc định.
 * @param {{
 *   styleUrl: string,
 *   boundary: object,
 *   pin: { lat: number, lng: number } | null,
 *   retryToken: number,
 *   onPin: (lat: number, lng: number) => void,
 *   onReady?: (api?: { getCenter: () => { lat: number, lng: number } | null, zoomBy: (delta: number) => void }) => void,
 *   onError: (error: unknown) => void,
 * }} props
 */
export function MapLibreCanvas({
  styleUrl,
  boundary,
  pin,
  retryToken,
  onPin,
  onReady,
  onError,
}) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const markerRef = useRef(null);
  const [mapReady, setMapReady] = useState(false);
  const onPinRef = useRef(onPin);
  const onReadyRef = useRef(onReady);
  const onErrorRef = useRef(onError);
  onPinRef.current = onPin;
  onReadyRef.current = onReady;
  onErrorRef.current = onError;

  useEffect(() => {
    let cancelled = false;
    const container = containerRef.current;
    setMapReady(false);
    if (!container) {
      return undefined;
    }

    (async () => {
      try {
        if (!styleUrl || styleUrl.trim() === "") {
          throw new Error("missing-style-url");
        }
        if (!hasWebGl()) {
          throw new Error("webgl-unavailable");
        }
        const parsed = parseBoundary(boundary);
        const box = parsed.ok ? boundingBox(parsed.collection) : null;
        if (!parsed.ok || !box) {
          throw new Error("invalid-boundary");
        }
        ensureMapLibreRuntime();
        if (cancelled || !containerRef.current) {
          return;
        }

        const pad = 0.004;
        const map = new Map({
          container: containerRef.current,
          style: styleUrl,
          center: [(box.east + box.west) / 2, (box.north + box.south) / 2],
          zoom: 13,
          attributionControl: false,
          maxBounds: [
            [box.west - pad, box.south - pad],
            [box.east + pad, box.north + pad],
          ],
        });
        mapRef.current = map;

        await new Promise((resolve, reject) => {
          let settled = false;
          const timer = window.setTimeout(() => {
            if (!settled) {
              settled = true;
              cleanup();
              reject(new Error("map-load-timeout"));
            }
          }, 20000);
          const onLoad = () => {
            if (settled) {
              return;
            }
            settled = true;
            cleanup();
            resolve(undefined);
          };
          const onFail = (event) => {
            if (settled || map.loaded()) {
              return;
            }
            settled = true;
            cleanup();
            reject(event?.error ?? new Error("map-load-failed"));
          };
          const cleanup = () => {
            window.clearTimeout(timer);
            map.off("load", onLoad);
            map.off("error", onFail);
          };
          map.on("load", onLoad);
          map.on("error", onFail);
        });
        if (cancelled) {
          return;
        }

        map.addSource(BOUNDARY_SOURCE, {
          type: "geojson",
          data: parsed.collection,
        });
        map.addLayer({
          id: "ward-boundary-fill",
          type: "fill",
          source: BOUNDARY_SOURCE,
          paint: {
            "fill-color": "#C45C26",
            "fill-opacity": 0.08,
          },
        });
        map.addLayer({
          id: "ward-boundary-line",
          type: "line",
          source: BOUNDARY_SOURCE,
          paint: {
            "line-color": "#2A241E",
            "line-width": 2,
            "line-opacity": 0.9,
          },
        });
        map.fitBounds(
          [
            [box.west, box.south],
            [box.east, box.north],
          ],
          { padding: 16, duration: 0 },
        );

        map.on("click", (event) => {
          const lngLat = event?.lngLat;
          if (!lngLat) {
            return;
          }
          onPinRef.current(lngLat.lat, lngLat.lng);
        });

        if (!cancelled) {
          setMapReady(true);
        }
        onReadyRef.current?.({
          getCenter() {
            const center = map.getCenter();
            if (!center) {
              return null;
            }
            return { lat: center.lat, lng: center.lng };
          },
          zoomBy(delta) {
            map.setZoom(map.getZoom() + delta);
          },
        });
      } catch (error) {
        if (!cancelled) {
          onErrorRef.current(error);
        }
      }
    })();

    return () => {
      cancelled = true;
      if (markerRef.current) {
        markerRef.current.remove();
        markerRef.current = null;
      }
      if (mapRef.current) {
        mapRef.current.remove();
        mapRef.current = null;
      }
      setMapReady(false);
    };
  }, [styleUrl, boundary, retryToken]);

  useEffect(() => {
    const map = mapRef.current;
    if (!map || !mapReady) {
      return undefined;
    }
    if (!pin) {
      if (markerRef.current) {
        markerRef.current.remove();
        markerRef.current = null;
      }
      return undefined;
    }
    const lngLat = { lng: pin.lng, lat: pin.lat };
    if (!markerRef.current) {
      const marker = new Marker({ draggable: true, color: "#B94A23" }).setLngLat(lngLat).addTo(map);
      marker.on("dragend", () => {
        const next = marker.getLngLat();
        onPinRef.current(next.lat, next.lng);
      });
      markerRef.current = marker;
    } else {
      markerRef.current.setLngLat(lngLat);
    }
    return undefined;
  }, [pin, mapReady]);

  return (
    <>
      <div
        ref={containerRef}
        className="loc-map-canvas"
        role="application"
        aria-label="Bản đồ phường Hòa Xuân"
        style={{
          width: "100%",
          height: MAP_HEIGHT,
        }}
      />
      {mapReady ? (
        <div className="loc-zoom">
          <button
            type="button"
            aria-label="Phóng to"
            onClick={() => {
              const map = mapRef.current;
              if (map) {
                map.setZoom(map.getZoom() + 1);
              }
            }}
          >
            +
          </button>
          <button
            type="button"
            aria-label="Thu nhỏ"
            onClick={() => {
              const map = mapRef.current;
              if (map) {
                map.setZoom(map.getZoom() - 1);
              }
            }}
          >
            −
          </button>
        </div>
      ) : null}
    </>
  );
}
