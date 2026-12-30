import React, { useCallback, useEffect, useState } from "react";
import { getConfig } from "@cfrms/api-client";

import { COPY } from "./copy.js";
import { LocationStep } from "./LocationStep.jsx";
import "./location.css";
import {
  applyAutoLocation,
  applySubmitLocationError,
  emptyWizardState,
  patchWizard,
} from "./location-state.js";

/**
 * Luồng gửi tối thiểu cho Story 2.3: giữ form 2.2 nếu được truyền vào,
 * bước vị trí, điểm nối lỗi 2.4. Không gọi API gửi phản ánh.
 * @param {{
 *   initialForm?: Partial<import('./location-state.js').ReportWizardState>,
 *   initialAutoLocation?: { lat: number, lng: number, source: 'GPS' | 'EXIF' } | null,
 *   onExit?: () => void,
 * }} [props]
 */
export function ReportWizard({ initialForm, initialAutoLocation = null, onExit } = {}) {
  const [wizard, setWizard] = useState(() => {
    const base = { ...emptyWizardState(), ...(initialForm ?? {}) };
    if (initialAutoLocation) {
      base.location = applyAutoLocation(base.location ?? emptyWizardState().location, initialAutoLocation);
    }
    return base;
  });
  const [step, setStep] = useState("location");
  const [configState, setConfigState] = useState({
    status: "loading",
    boundary: null,
    mapsApiKey: null,
    error: null,
  });
  const [mapError, setMapError] = useState(null);
  const [mapRetryToken, setMapRetryToken] = useState(0);
  const [continueError, setContinueError] = useState(null);
  const [acceptedLocation, setAcceptedLocation] = useState(null);

  const applyConfigResult = useCallback((result) => {
    if (result.status !== 200) {
      setConfigState({
        status: "error",
        boundary: null,
        mapsApiKey: null,
        error: COPY.configError,
      });
      return;
    }
    const mapsApiKey =
      typeof result.data?.miniAppMapsApiKey === "string" &&
      result.data.miniAppMapsApiKey.trim() !== ""
        ? result.data.miniAppMapsApiKey.trim()
        : null;
    setConfigState({
      status: "ready",
      boundary: result.data?.boundary ?? null,
      mapsApiKey,
      error: null,
    });
    setMapError(mapsApiKey ? null : COPY.mapError);
  }, []);

  const loadConfig = useCallback(async (isCancelled = () => false) => {
    try {
      const result = await getConfig();
      if (isCancelled()) {
        return;
      }
      applyConfigResult(result);
    } catch {
      if (!isCancelled()) {
        setConfigState({
          status: "error",
          boundary: null,
          mapsApiKey: null,
          error: COPY.configError,
        });
      }
    }
  }, [applyConfigResult]);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const result = await getConfig();
        if (cancelled) {
          return;
        }
        applyConfigResult(result);
      } catch {
        if (!cancelled) {
          setConfigState({
            status: "error",
            boundary: null,
            mapsApiKey: null,
            error: COPY.configError,
          });
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [applyConfigResult]);

  const retryConfig = useCallback(() => {
    setConfigState((prev) => ({ ...prev, status: "loading", error: null }));
    setMapError(null);
    loadConfig();
  }, [loadConfig]);

  const retryMap = useCallback(() => {
    if (!configState.mapsApiKey) {
      retryConfig();
      return;
    }
    setMapError(null);
    setMapRetryToken((value) => value + 1);
  }, [configState.mapsApiKey, retryConfig]);

  if (step === "review") {
    return (
      <section className="loc-screen" aria-label="Xem lại vị trí">
        <div>
          <header className="loc-header">
            <button
              className="loc-back"
              type="button"
              aria-label={COPY.back}
              onClick={() => {
                setStep("location");
              }}
            >
              <svg width="20" height="20" fill="none" stroke="currentColor" strokeWidth="2.2" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M15 19l-7-7 7-7" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
            <h1 className="loc-title">{COPY.wizardTitle}</h1>
          </header>
          <div className="loc-step">
            <p className="loc-step-label">{COPY.stepLabel}</p>
            <div className="loc-progress" role="progressbar" aria-valuemin={1} aria-valuemax={4} aria-valuenow={3}>
              <span className="is-active" />
              <span className="is-active" />
              <span className="is-active" />
              <span />
            </div>
          </div>
          <p className="loc-source">
            {acceptedLocation?.source === "TEXT"
              ? acceptedLocation.text
              : acceptedLocation
                ? `${acceptedLocation.lat}, ${acceptedLocation.lng} (${acceptedLocation.source})`
                : ""}
          </p>
          <p className="loc-helper">
            Bước gửi phản ánh thuộc Story 2.4. Dữ liệu loại, mô tả và ảnh được giữ nguyên.
          </p>
        </div>
        <div className="loc-review-actions">
          <button
            className="loc-continue"
            type="button"
            onClick={() => {
              setStep("location");
            }}
          >
            {COPY.back}
          </button>
        </div>
      </section>
    );
  }

  return (
    <LocationStep
      location={wizard.location}
      boundary={configState.boundary}
      mapsApiKey={configState.mapsApiKey}
      configError={configState.status === "error" ? configState.error : null}
      mapError={mapError}
      continueError={continueError}
      submitError={wizard.submitError}
      mapRetryToken={mapRetryToken}
      onLocationChange={(location) => {
        setWizard((prev) => patchWizard(prev, { location, submitError: null }));
      }}
      onContinueError={setContinueError}
      onRetryConfig={retryConfig}
      onRetryMap={retryMap}
      onMapError={setMapError}
      onMapReady={() => setMapError(null)}
      onBack={onExit}
      onContinue={(payload) => {
        setAcceptedLocation(payload);
        setWizard((prev) => patchWizard(prev, { submitError: null }));
        setStep("review");
      }}
    />
  );
}

/**
 * Điểm nối Story 2.4: khi backend từ chối vị trí, gọi hàm này trên state wizard.
 * Không thêm API giả vào production.
 */
export function rejectLocationFromSubmit(wizard, error) {
  return applySubmitLocationError(wizard, error);
}
