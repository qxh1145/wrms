import React, { useEffect, useRef, useState } from "react";

import { boundingBox, geometryToLatLngRings, parseBoundary } from "./boundary.js";
import { loadGoogleMaps } from "./load-google-maps.js";

const MAP_HEIGHT = "100%";

/**
 * Bản đồ Google giới hạn khung phường. Không tạo ghim mặc định.
 * @param {{
 *   apiKey: string,
 *   boundary: object,
 *   pin: { lat: number, lng: number } | null,
 *   retryToken: number,
 *   onPin: (lat: number, lng: number) => void,
 *   onReady?: (api?: { getCenter: () => { lat: number, lng: number } | null, zoomBy: (delta: number) => void }) => void,
 *   onError: (error: unknown) => void,
 * }} props
 */
export function GoogleMapCanvas({
  apiKey,
  boundary,
  pin,
  retryToken,
  onPin,
  onReady,
  onError,
}) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const mapsLibRef = useRef(null);
  const markerRef = useRef(null);
  const polygonsRef = useRef([]);
  const listenersRef = useRef([]);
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
        const parsed = parseBoundary(boundary);
        const box = parsed.ok ? boundingBox(parsed.collection) : null;
        if (!parsed.ok || !box) {
          throw new Error("invalid-boundary");
        }
        const mapsLib = await loadGoogleMaps(apiKey);
        if (cancelled || !containerRef.current) {
          return;
        }
        mapsLibRef.current = mapsLib;
        const maps = mapsLib.Map ? mapsLib : globalThis.google?.maps;
        const MapCtor = mapsLib.Map ?? maps?.Map;
        if (!MapCtor) {
          throw new Error("maps-library-missing");
        }

        const pad = 0.004;
        const restriction = {
          latLngBounds: {
            north: box.north + pad,
            south: box.south - pad,
            east: box.east + pad,
            west: box.west - pad,
          },
          strictBounds: true,
        };

        const map = new MapCtor(containerRef.current, {
          center: {
            lat: (box.north + box.south) / 2,
            lng: (box.east + box.west) / 2,
          },
          zoom: 13,
          mapTypeControl: false,
          streetViewControl: false,
          fullscreenControl: false,
          zoomControl: false,
          clickableIcons: false,
          gestureHandling: "greedy",
          restriction,
        });
        map.fitBounds({
          north: box.north,
          south: box.south,
          east: box.east,
          west: box.west,
        });
        mapRef.current = map;

        const PolygonCtor = mapsLib.Polygon ?? maps?.Polygon;
        polygonsRef.current = [];
        if (PolygonCtor) {
          for (const feature of parsed.collection.features) {
            const rings = geometryToLatLngRings(feature.geometry);
            const polygon = new PolygonCtor({
              paths: rings,
              map,
              clickable: false,
              strokeColor: "#2A241E",
              strokeOpacity: 0.9,
              strokeWeight: 2,
              fillColor: "#C45C26",
              fillOpacity: 0.08,
            });
            polygonsRef.current.push(polygon);
          }
        }

        const clickListener = map.addListener("click", (event) => {
          const latLng = event?.latLng;
          if (!latLng) {
            return;
          }
          onPinRef.current(latLng.lat(), latLng.lng());
        });
        listenersRef.current = [clickListener];
        if (!cancelled) {
          setMapReady(true);
        }
        onReadyRef.current?.({
          getCenter() {
            const center = map.getCenter();
            if (!center) {
              return null;
            }
            return { lat: center.lat(), lng: center.lng() };
          },
          zoomBy(delta) {
            const current = map.getZoom();
            if (typeof current !== "number") {
              return;
            }
            map.setZoom(current + delta);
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
      for (const listener of listenersRef.current) {
        listener?.remove?.();
      }
      listenersRef.current = [];
      for (const polygon of polygonsRef.current) {
        polygon?.setMap?.(null);
      }
      polygonsRef.current = [];
      if (markerRef.current) {
        markerRef.current.setMap?.(null);
        markerRef.current = null;
      }
      mapRef.current = null;
      mapsLibRef.current = null;
      setMapReady(false);
      if (container) {
        container.replaceChildren();
      }
    };
  }, [apiKey, boundary, retryToken]);

  useEffect(() => {
    const map = mapRef.current;
    if (!map || !mapReady) {
      return undefined;
    }
    const maps = mapsLibRef.current ?? globalThis.google?.maps;
    if (!pin) {
      if (markerRef.current) {
        markerRef.current.setMap(null);
        markerRef.current = null;
      }
      return undefined;
    }
    const position = { lat: pin.lat, lng: pin.lng };
    if (!markerRef.current && maps?.Marker) {
      const marker = new maps.Marker({
        map,
        position,
        draggable: true,
      });
      const dragListener = marker.addListener("dragend", (event) => {
        const latLng = event?.latLng ?? marker.getPosition();
        if (!latLng) {
          return;
        }
        onPinRef.current(latLng.lat(), latLng.lng());
      });
      markerRef.current = marker;
      listenersRef.current = [...listenersRef.current, dragListener];
    } else if (markerRef.current) {
      markerRef.current.setPosition(position);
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
              const current = map?.getZoom?.();
              if (typeof current === "number") {
                map.setZoom(current + 1);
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
              const current = map?.getZoom?.();
              if (typeof current === "number") {
                map.setZoom(current - 1);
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
