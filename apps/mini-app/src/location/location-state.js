import { COPY } from "./copy.js";
import { coversWard, isValidWgs84, parseBoundary } from "./boundary.js";

/** @typedef {'GPS' | 'EXIF' | 'PIN' | 'TEXT'} LocationSource */

/**
 * @typedef {{
 *   categoryId: string | null,
 *   description: string,
 *   images: { id: string, uploadId: string | null }[],
 * }} ReportFormFields
 */

/**
 * @typedef {{
 *   source: LocationSource | null,
 *   lat: number | null,
 *   lng: number | null,
 *   text: string,
 *   hadAutoSource: boolean,
 * }} LocationState
 */

/**
 * @typedef {ReportFormFields & { location: LocationState, submitError: string | null }} ReportWizardState
 */

/** @returns {LocationState} */
export function emptyLocation() {
  return {
    source: null,
    lat: null,
    lng: null,
    text: "",
    hadAutoSource: false,
  };
}

/** @returns {ReportWizardState} */
export function emptyWizardState() {
  return {
    categoryId: null,
    description: "",
    images: [],
    location: emptyLocation(),
    submitError: null,
  };
}

/**
 * @param {LocationState} location
 * @returns {boolean}
 */
export function hasCoordinates(location) {
  return isValidWgs84(location.lat, location.lng);
}

/**
 * Ô nhập chữ bị khóa khi đã từng có GPS/EXIF, kể cả sau khi kéo ghim.
 * @param {LocationState} location
 */
export function isTextInputLocked(location) {
  return location.hadAutoSource === true;
}

/**
 * Nhận tọa độ GPS/EXIF từ Story 2.7 (Story 2.3 chỉ nhận, không lấy).
 * @param {LocationState} location
 * @param {{ lat: number, lng: number, source: 'GPS' | 'EXIF' }} injected
 * @returns {LocationState}
 */
export function applyAutoLocation(location, injected) {
  if (!injected || (injected.source !== "GPS" && injected.source !== "EXIF")) {
    return location;
  }
  if (!isValidWgs84(injected.lat, injected.lng)) {
    return location;
  }
  return {
    ...location,
    source: injected.source,
    lat: injected.lat,
    lng: injected.lng,
    hadAutoSource: true,
  };
}

/**
 * Chạm hoặc kéo ghim: một marker, nguồn PIN. Chữ không tham gia gửi.
 * @param {LocationState} location
 * @param {number} lat
 * @param {number} lng
 * @returns {LocationState}
 */
export function applyPin(location, lat, lng) {
  if (!isValidWgs84(lat, lng)) {
    return location;
  }
  return {
    ...location,
    source: "PIN",
    lat,
    lng,
  };
}

/**
 * @param {LocationState} location
 * @param {string} text
 * @returns {LocationState}
 */
export function applyText(location, text) {
  if (isTextInputLocked(location)) {
    return location;
  }
  return {
    ...location,
    text: typeof text === "string" ? text : "",
  };
}

/**
 * Payload vị trí duy nhất cho bước gửi. Không sinh lat/lng giả cho TEXT.
 * @param {LocationState} location
 */
export function toSubmissionLocation(location) {
  if (hasCoordinates(location) && location.source && location.source !== "TEXT") {
    return {
      source: location.source,
      lat: location.lat,
      lng: location.lng,
    };
  }
  const text = location.text.trim();
  if (text !== "") {
    return { source: "TEXT", text };
  }
  return null;
}

/**
 * @param {LocationState} location
 * @param {unknown} boundary
 * @param {{ mapFailed?: boolean }} [opts]
 * @returns {{ ok: true, payload: object } | { ok: false, message: string, retryConfig?: boolean }}
 */
export function evaluateContinue(location, boundary, opts = {}) {
  if (hasCoordinates(location)) {
    if (!isValidWgs84(location.lat, location.lng)) {
      return { ok: false, message: COPY.invalidCoordinates };
    }
    const parsed = parseBoundary(boundary);
    if (!parsed.ok) {
      return { ok: false, message: COPY.boundaryError, retryConfig: true };
    }
    if (!coversWard(parsed.collection, location.lat, location.lng)) {
      return { ok: false, message: COPY.outOfBoundary };
    }
    const payload = toSubmissionLocation(location);
    if (!payload) {
      return { ok: false, message: COPY.needLocation };
    }
    return { ok: true, payload };
  }

  if (location.lat != null || location.lng != null) {
    return { ok: false, message: COPY.invalidCoordinates };
  }

  const text = location.text.trim();
  if (text !== "") {
    return { ok: true, payload: { source: "TEXT", text } };
  }

  if (opts.mapFailed) {
    return { ok: false, message: COPY.needLocation };
  }
  return { ok: false, message: COPY.needLocation };
}

/**
 * Story 2.4 trả lỗi vị trí: giữ form, quay bước vị trí, ưu tiên message backend.
 * @param {ReportWizardState} state
 * @param {{ message?: string } | null} error
 * @returns {ReportWizardState}
 */
export function applySubmitLocationError(state, error) {
  const message =
    error && typeof error.message === "string" && error.message.trim() !== ""
      ? error.message.trim()
      : COPY.outOfBoundary;
  return {
    ...state,
    submitError: message,
  };
}

/**
 * Giữ loại/mô tả/ảnh khi đổi vị trí, retry map, hoặc quay lại.
 * @param {ReportWizardState} state
 * @param {Partial<ReportWizardState>} patch
 * @returns {ReportWizardState}
 */
export function patchWizard(state, patch) {
  return {
    categoryId: patch.categoryId !== undefined ? patch.categoryId : state.categoryId,
    description: patch.description !== undefined ? patch.description : state.description,
    images: patch.images !== undefined ? patch.images : state.images,
    location: patch.location !== undefined ? patch.location : state.location,
    submitError: patch.submitError !== undefined ? patch.submitError : state.submitError,
  };
}
