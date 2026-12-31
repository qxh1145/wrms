import React, { useState } from "react";
import { shellTheme } from "../shell/theme.js";
import {
  REG_2A_BODY,
  REG_2A_STEP,
  REG_2A_TITLE,
  messageForRegistrationReason,
  registrationPrimaryLabel,
} from "./copy.js";
import { submitZaloPhone, syncRegisteredMe } from "./registration-flow.js";

/**
 * Bước 2a ZALO theo mock HTML: header quay lại, nội dung, CTA đáy màn.
 * @param {{ onRegistered: (me: object) => void, onBack?: () => void }} props
 */
export function RegistrationStep({ onRegistered, onBack }) {
  const [busy, setBusy] = useState(false);
  const [reason, setReason] = useState(/** @type {string | null} */ (null));
  const [unsynced, setUnsynced] = useState(false);

  async function sharePhone() {
    if (busy) {
      return;
    }
    setBusy(true);
    try {
      const result = unsynced ? await syncRegisteredMe() : await submitZaloPhone();
      if (result.outcome === "done" && result.me) {
        setReason(null);
        setUnsynced(false);
        onRegistered(result.me);
        return;
      }
      setUnsynced(result.outcome === "registered-unsynced");
      setReason(result.outcome);
    } finally {
      setBusy(false);
    }
  }

  const primaryLabel = busy ? "Đang gửi…" : registrationPrimaryLabel(reason);

  return (
    <section
      aria-label="Đăng ký lần đầu"
      style={{
        minHeight: "100vh",
        display: "flex",
        flexDirection: "column",
        justifyContent: "space-between",
        padding: "16px 20px 32px",
        boxSizing: "border-box",
        background: shellTheme.bg,
        color: shellTheme.ink,
      }}
    >
      <div>
        <header style={{ height: 44, display: "flex", alignItems: "center", marginBottom: 16 }}>
          {onBack ? (
            <button
              type="button"
              aria-label="Quay lại"
              onClick={onBack}
              style={{
                border: 0,
                background: "transparent",
                color: shellTheme.ink,
                padding: 8,
                marginLeft: -8,
                cursor: "pointer",
              }}
            >
              <BackIcon />
            </button>
          ) : null}
        </header>
        <p style={{ margin: "0 0 10px", fontSize: 14, color: shellTheme.muted }}>{REG_2A_STEP}</p>
        <h1
          style={{
            margin: "0 0 16px",
            fontSize: 26,
            lineHeight: 1.25,
            fontWeight: 700,
            letterSpacing: "-0.01em",
          }}
        >
          {REG_2A_TITLE}
        </h1>
        <p style={{ margin: "0 0 28px", fontSize: 16, lineHeight: 1.5 }}>{REG_2A_BODY}</p>
        {reason ? (
          <div
            role="alert"
            style={{
              borderLeft: `3px solid ${shellTheme.error}`,
              padding: "2px 0 2px 14px",
              display: "flex",
              alignItems: "flex-start",
              gap: 12,
            }}
          >
            <span style={{ color: shellTheme.error, marginTop: 2 }}>
              <AlertIcon />
            </span>
            <p style={{ margin: 0, fontSize: 15, lineHeight: 1.4, fontWeight: 600 }}>
              {messageForRegistrationReason(reason)}
            </p>
          </div>
        ) : null}
      </div>
      <footer style={{ paddingTop: 24 }}>
        <button
          type="button"
          onClick={sharePhone}
          disabled={busy}
          style={{
            width: "100%",
            height: 52,
            border: 0,
            borderRadius: 12,
            background: shellTheme.terracotta,
            color: shellTheme.white,
            fontSize: 16,
            fontWeight: 600,
            cursor: busy ? "wait" : "pointer",
          }}
        >
          {primaryLabel}
        </button>
      </footer>
    </section>
  );
}

function BackIcon() {
  return (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
      <polyline points="15 18 9 12 15 6" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function AlertIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
      <circle cx="12" cy="12" r="10" />
      <line x1="12" x2="12" y1="8" y2="12" strokeLinecap="round" />
      <line x1="12" x2="12.01" y1="16" y2="16" strokeLinecap="round" />
    </svg>
  );
}
