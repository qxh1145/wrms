import React, { useState } from "react";

import { COPY } from "./copy.js";
import { MapLibreCanvas } from "./MapLibreCanvas.jsx";
import {
  applyPin,
  applyText,
  evaluateContinue,
  hasCoordinates,
  isTextInputLocked,
} from "./location-state.js";
import "./location.css";

/**
 * @param {import('./location-state.js').LocationState} location
 */
function sourceLabel(location) {
  if (location.source === "GPS") return COPY.sourceGps;
  if (location.source === "EXIF") return COPY.sourceExif;
  if (location.source === "PIN") return COPY.sourcePin;
  if (location.text.trim() !== "") return COPY.sourceText;
  return COPY.empty;
}

function BackIcon() {
  return (
    <svg width="20" height="20" fill="none" stroke="currentColor" strokeWidth="2.2" viewBox="0 0 24 24" aria-hidden="true">
      <path d="M15 19l-7-7 7-7" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function PinIcon() {
  return (
    <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24" aria-hidden="true">
      <path d="M12 21s-6-5.686-6-10a6 6 0 1112 0c0 4.314-6 10-6 10z" strokeLinecap="round" strokeLinejoin="round" />
      <circle cx="12" cy="11" r="2.2" />
    </svg>
  );
}

function InfoIcon() {
  return (
    <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="12" r="9.5" />
      <path d="M12 16v-4m0-3.5h.01" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function AlertIcon() {
  return (
    <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="12" r="9.5" />
      <path d="M12 7.5v5.5" strokeLinecap="round" />
      <circle cx="12" cy="16.2" r="0.75" fill="currentColor" stroke="none" />
    </svg>
  );
}

/**
 * Bước vị trí B3. Không geocode. Không gọi Zalo getLocation.
 * @param {{
 *   location: import('./location-state.js').LocationState,
 *   boundary: object | null,
 *   mapStyleUrl: string | null,
 *   configError: string | null,
 *   mapError: string | null,
 *   continueError: string | null,
 *   submitError: string | null,
 *   mapRetryToken: number,
 *   onLocationChange: (next: import('./location-state.js').LocationState) => void,
 *   onContinueError: (message: string | null) => void,
 *   onRetryConfig: () => void,
 *   onRetryMap: () => void,
 *   onMapError: (message: string) => void,
 *   onMapReady: () => void,
 *   onBack?: () => void,
 *   onContinue: (payload: object) => void,
 * }} props
 */
export function LocationStep({
  location,
  boundary,
  mapStyleUrl,
  configError,
  mapError,
  continueError,
  submitError,
  mapRetryToken,
  onLocationChange,
  onContinueError,
  onRetryConfig,
  onRetryMap,
  onMapError,
  onMapReady,
  onBack,
  onContinue,
}) {
  const textLocked = isTextInputLocked(location);
  const pin = hasCoordinates(location)
    ? { lat: location.lat, lng: location.lng }
    : null;
  const missingMapStyle = Boolean(boundary) && !mapStyleUrl && !configError;
  const mapUnavailable = Boolean(mapError || missingMapStyle);
  const showMap = Boolean(mapStyleUrl && boundary && !mapError && !configError);
  const retryLoadsConfig = Boolean(configError || missingMapStyle);
  const continueCheck = evaluateContinue(location, boundary, { mapFailed: mapUnavailable });
  const canContinue = continueCheck.ok === true;
  const [mapApi, setMapApi] = useState(null);

  function handleContinue() {
    const result = evaluateContinue(location, boundary, { mapFailed: mapUnavailable });
    if (result.ok === false) {
      onContinueError(result.message);
      if (result.retryConfig) {
        onRetryConfig();
      }
      return;
    }
    onContinueError(null);
    onContinue(result.payload);
  }

  const toastText = !pin
    ? COPY.empty
    : sourceLabel(location);

  return (
    <section className="loc-screen" aria-label={COPY.title}>
      <div>
        <header className="loc-header">
          {onBack ? (
            <button className="loc-back" type="button" aria-label={COPY.back} onClick={onBack}>
              <BackIcon />
            </button>
          ) : null}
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

        {configError ? (
          <p className="loc-alert" role="alert">
            {configError}
          </p>
        ) : null}

        {showMap ? (
          <div className="loc-map-wrap">
            <MapLibreCanvas
              styleUrl={mapStyleUrl}
              boundary={boundary}
              pin={pin}
              retryToken={mapRetryToken}
              onPin={(lat, lng) => {
                onLocationChange(applyPin(location, lat, lng));
                onContinueError(null);
              }}
              onReady={(api) => {
                setMapApi(api);
                onMapReady();
              }}
              onError={() => onMapError(COPY.mapError)}
            />
            <div className={pin ? "loc-toast" : "loc-toast"}>{toastText}</div>
          </div>
        ) : mapUnavailable || configError ? (
          <div className="loc-map-error" role="status">
            <div className="loc-error-inner">
              <div className="loc-error-bar" />
              <div>
                <p className="loc-error-title">
                  <AlertIcon />
                  <span>{configError ? COPY.configError : COPY.mapError}</span>
                </p>
                <button
                  className="loc-retry"
                  type="button"
                  onClick={retryLoadsConfig ? onRetryConfig : onRetryMap}
                >
                  {COPY.retry}
                </button>
              </div>
            </div>
          </div>
        ) : (
          <div className="loc-map-placeholder">
            <div className="loc-toast is-pill">{COPY.loadingMap}</div>
          </div>
        )}

        {showMap ? <p className="loc-attribution">{COPY.attribution}</p> : null}

        {showMap ? (
          <button
            className="loc-pin-center"
            type="button"
            onClick={() => {
              const center = mapApi?.getCenter?.();
              if (!center) {
                return;
              }
              onLocationChange(applyPin(location, center.lat, center.lng));
              onContinueError(null);
            }}
          >
            <PinIcon />
            <span>{COPY.pinCenter}</span>
          </button>
        ) : null}

        {pin ? <p className="loc-source">{sourceLabel(location)}</p> : null}

        <p className="loc-helper">{COPY.helper}</p>

        <div className="loc-text-block">
          <label>
            {COPY.textLabel}
            <textarea
              value={location.text}
              disabled={textLocked}
              placeholder={COPY.textPlaceholder}
              onChange={(event) => {
                onLocationChange(applyText(location, event.target.value));
                onContinueError(null);
              }}
              rows={3}
            />
          </label>
          <p className="loc-helper">{textLocked ? COPY.textDisabledHint : COPY.textHint}</p>
        </div>

        {continueError ? (
          <p className="loc-alert" role="alert">
            {continueError}
          </p>
        ) : null}
        {submitError ? (
          <p className="loc-alert" role="alert">
            {submitError}
          </p>
        ) : null}
      </div>

      <footer className="loc-footer">
        {!canContinue ? (
          <div className="loc-notice">
            <InfoIcon />
            <span>{continueCheck.ok === false ? continueCheck.message : COPY.needPinOrText}</span>
          </div>
        ) : null}
        <button className="loc-continue" type="button" disabled={!canContinue} onClick={handleContinue}>
          {COPY.continue}
        </button>
      </footer>
    </section>
  );
}
