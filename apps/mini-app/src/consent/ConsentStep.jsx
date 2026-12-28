import React, { useCallback, useEffect, useState } from "react";

import { fetchResidentConsent, submitResidentConsent } from "./consent-api.js";
import { acceptConsentWithReload } from "./consent-guard.js";

/**
 * Màn/bước đồng ý xử lý dữ liệu cá nhân (Screen 2b, Story 2.1; FR-8, PRD §8.1).
 * Có thể nhận `initialConsent` từ `ensureConsentBeforeSubmit` hoặc tự tải qua `GET /resident/consent`.
 *
 * @param {{
 *   initialConsent?: import('./consent-api.js').ResidentConsent | null,
 *   onAgree: (consent: import('./consent-api.js').ResidentConsent) => void,
 *   onDecline: () => void,
 *   fetchConsent?: typeof fetchResidentConsent,
 *   submitConsent?: typeof submitResidentConsent,
 * }} props
 */
export function ConsentStep({
  initialConsent = null,
  onAgree,
  onDecline,
  fetchConsent = fetchResidentConsent,
  submitConsent = submitResidentConsent,
}) {
  const [consent, setConsent] = useState(initialConsent);
  const [loading, setLoading] = useState(!initialConsent);
  const [submitting, setSubmitting] = useState(false);
  const [updatedBanner, setUpdatedBanner] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);

  const loadLatest = useCallback(async () => {
    setLoading(true);
    setErrorMessage(null);
    const result = await fetchConsent();
    setLoading(false);
    if (!result.ok) {
      setErrorMessage(result.message);
      return;
    }
    setConsent(result.consent);
  }, [fetchConsent]);

  useEffect(() => {
    if (initialConsent) {
      return;
    }
    let cancelled = false;
    (async () => {
      const result = await fetchConsent();
      if (cancelled) {
        return;
      }
      setLoading(false);
      if (!result.ok) {
        setErrorMessage(result.message);
        return;
      }
      setConsent(result.consent);
    })();
    return () => {
      cancelled = true;
    };
  }, [initialConsent, fetchConsent]);

  const handleAgree = useCallback(async () => {
    if (!consent || submitting) {
      return;
    }
    setSubmitting(true);
    setErrorMessage(null);
    setUpdatedBanner(false);
    const outcome = await acceptConsentWithReload({
      version: consent.version,
      submitConsent,
      fetchConsent,
    });
    setSubmitting(false);

    if (outcome.ok) {
      onAgree(outcome.consent);
      return;
    }
    if (outcome.outdated) {
      setUpdatedBanner(true);
      if (outcome.refreshedConsent) {
        setConsent(outcome.refreshedConsent);
      } else if (outcome.reloadError) {
        setErrorMessage(outcome.reloadError);
      }
      return;
    }
    setErrorMessage(outcome.message);
  }, [consent, submitting, submitConsent, fetchConsent, onAgree]);

  return (
    <section
      aria-label="Đồng ý xử lý dữ liệu"
      style={{
        display: "flex",
        flexDirection: "column",
        gap: 12,
        padding: 16,
        border: "1px solid #E5DCCB",
        borderRadius: 12,
        background: "#FFFFFF",
      }}
    >
      <header>
        <h2 style={{ fontSize: 18, fontWeight: 600, margin: "0 0 4px" }}>
          Đồng ý xử lý dữ liệu
        </h2>
        {consent ? (
          <p style={{ margin: 0, fontSize: 13, color: "#6E6256" }}>
            Phiên bản {consent.version}
          </p>
        ) : null}
      </header>

      {updatedBanner ? (
        <p
          role="status"
          style={{
            margin: 0,
            padding: "8px 12px",
            borderRadius: 8,
            background: "#FFF4E5",
            color: "#8A4B08",
            fontSize: 14,
          }}
        >
          Nội dung đồng ý vừa được cập nhật.
        </p>
      ) : null}

      {loading ? (
        <p aria-busy="true" style={{ margin: 0, fontSize: 14 }}>
          Đang tải nội dung đồng ý…
        </p>
      ) : consent ? (
        <div
          style={{
            padding: 12,
            borderRadius: 8,
            background: "#FFFCF5",
            border: "1px solid #EFE7D8",
            fontSize: 14,
            lineHeight: 1.5,
            whiteSpace: "pre-wrap",
          }}
        >
          {consent.content}
        </div>
      ) : null}

      {errorMessage ? (
        <div role="alert" style={{ fontSize: 14, color: "#8B1E1E" }}>
          <p style={{ margin: "0 0 8px" }}>{errorMessage}</p>
          {!consent ? (
            <button type="button" onClick={loadLatest}>
              Thử lại
            </button>
          ) : null}
        </div>
      ) : null}

      <div style={{ display: "flex", gap: 8, marginTop: 4 }}>
        <button
          type="button"
          onClick={handleAgree}
          disabled={loading || submitting || !consent}
          style={{
            flex: 1,
            padding: "10px 14px",
            borderRadius: 8,
            border: "none",
            background: "#1A5D3B",
            color: "#FFFFFF",
            fontWeight: 600,
            cursor: loading || submitting || !consent ? "not-allowed" : "pointer",
          }}
        >
          {submitting ? "Đang lưu…" : "Tôi đồng ý"}
        </button>
        <button
          type="button"
          onClick={onDecline}
          disabled={submitting}
          style={{
            flex: 1,
            padding: "10px 14px",
            borderRadius: 8,
            border: "1px solid #C8BEB0",
            background: "#FFFFFF",
            color: "#271C14",
            fontWeight: 500,
            cursor: submitting ? "not-allowed" : "pointer",
          }}
        >
          Không đồng ý
        </button>
      </div>
    </section>
  );
}
