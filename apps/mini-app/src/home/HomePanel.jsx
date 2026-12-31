import React from "react";
import { shellTheme } from "../shell/theme.js";

export const HOME_TITLE = "WRMS · Phường Hòa Xuân";
export const HOME_SEND = "Gửi phản ánh";
export const HOME_HERO_SUB = "Rác, nước, mùi hôi, tiếng ồn";
export const HOME_HERO_CONNECTING = "Đang kết nối với Zalo...";
export const HOME_RECENT = "Phản ánh gần đây";
export const HOME_EMPTY = "Chưa có phản ánh nào.";

/**
 * Trang chủ theo mock HTML Story 1.9.
 * @param {{
 *   connecting: boolean,
 *   canSend: boolean,
 *   onSend: () => void,
 * }} props
 */
export function HomePanel({ connecting, canSend, onSend }) {
  return (
    <section aria-label="Trang chủ">
      <header style={{ marginBottom: 20 }}>
        <h1
          style={{
            margin: 0,
            fontSize: 26,
            fontWeight: 700,
            lineHeight: 1.2,
            letterSpacing: "-0.02em",
            color: shellTheme.ink,
          }}
        >
          {HOME_TITLE}
        </h1>
      </header>

      <section aria-label={HOME_SEND} style={{ marginBottom: 28 }}>
        <button
          type="button"
          onClick={onSend}
          disabled={!canSend && !connecting}
          style={{
            width: "100%",
            border: 0,
            borderRadius: 16,
            padding: 16,
            display: "flex",
            alignItems: "center",
            gap: 14,
            textAlign: "left",
            background: shellTheme.terracotta,
            color: shellTheme.white,
            boxShadow: "0 1px 2px rgba(43, 33, 24, 0.08)",
            cursor: canSend || connecting ? "pointer" : "not-allowed",
            opacity: canSend || connecting ? 1 : 0.7,
          }}
        >
          <span
            style={{
              width: 44,
              height: 44,
              borderRadius: "50%",
              background: "rgba(255,255,255,0.2)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              flexShrink: 0,
            }}
          >
            <PlusIcon />
          </span>
          <span style={{ display: "flex", flexDirection: "column" }}>
            <span style={{ fontSize: 16, fontWeight: 700, lineHeight: 1.35 }}>{HOME_SEND}</span>
            <span style={{ fontSize: 12, lineHeight: 1.35, marginTop: 2, color: "rgba(255,255,255,0.85)" }}>
              {connecting ? HOME_HERO_CONNECTING : HOME_HERO_SUB}
            </span>
          </span>
        </button>
      </section>

      <section aria-labelledby="recent-feedback-heading">
        <h2
          id="recent-feedback-heading"
          style={{
            margin: 0,
            fontSize: 15,
            fontWeight: 700,
            paddingBottom: 12,
            borderBottom: `1px solid ${shellTheme.border}`,
          }}
        >
          {HOME_RECENT}
        </h2>
        {connecting ? (
          <div aria-busy="true" aria-label="Đang tải danh sách phản ánh gần đây">
            <SkeletonRow />
            <SkeletonRow />
            <SkeletonRow />
          </div>
        ) : (
          <p style={{ margin: "16px 0 0", color: shellTheme.muted, fontSize: 15 }}>{HOME_EMPTY}</p>
        )}
      </section>
    </section>
  );
}

function SkeletonRow() {
  return (
    <div
      style={{
        display: "flex",
        alignItems: "center",
        gap: 14,
        padding: "16px 0",
        borderBottom: `1px solid ${shellTheme.border}`,
      }}
    >
      <div style={{ width: 48, height: 48, borderRadius: 12, background: shellTheme.skeleton, flexShrink: 0 }} />
      <div style={{ flex: 1, display: "flex", flexDirection: "column", gap: 10 }}>
        <div style={{ height: 14, width: "75%", borderRadius: 999, background: shellTheme.skeleton }} />
        <div style={{ height: 12, width: "50%", borderRadius: 999, background: shellTheme.skeleton }} />
      </div>
    </div>
  );
}

function PlusIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" aria-hidden="true">
      <line x1="12" x2="12" y1="5" y2="19" strokeLinecap="round" />
      <line x1="5" x2="19" y1="12" y2="12" strokeLinecap="round" />
    </svg>
  );
}
