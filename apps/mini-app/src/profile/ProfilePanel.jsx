import React, { useState } from "react";
import { shellTheme } from "../shell/theme.js";
import {
  PROFILE_ABOUT,
  PROFILE_CANCEL,
  PROFILE_CHANGE_PHONE,
  PROFILE_EDIT_NAME,
  PROFILE_NAME_LABEL,
  PROFILE_NAME_REQUIRED,
  PROFILE_NAME_SAVE_ERROR,
  PROFILE_NO_NAME,
  PROFILE_PHONE_EMPTY,
  PROFILE_PHONE_LABEL,
  PROFILE_REGISTER,
  PROFILE_REGISTER_BODY,
  PROFILE_SAVE,
  PROFILE_TEXT_SIZE,
  PROFILE_TEXT_SIZE_LARGE,
  PROFILE_TEXT_SIZE_STANDARD,
  PROFILE_TEXT_SIZE_XLARGE,
  PROFILE_TITLE,
  PROFILE_UNREGISTERED,
} from "./copy.js";
import { formatResidentPhone } from "./phone-display.js";

/**
 * Tab Hồ sơ: chưa đăng ký / đã đăng ký / sửa họ tên.
 * @param {{
 *   me: Record<string, unknown> | null,
 *   textSize: "standard" | "large" | "xlarge",
 *   onTextSize: (size: "standard" | "large" | "xlarge") => void,
 *   onRegister: () => void,
 *   onChangePhone: () => void,
 *   onSaveName: (fullName: string) => Promise<boolean> | boolean,
 *   aboutOpen: boolean,
 *   onToggleAbout: () => void,
 *   aboutPanel: React.ReactNode,
 * }} props
 */
export function ProfilePanel({
  me,
  textSize,
  onTextSize,
  onRegister,
  onChangePhone,
  onSaveName,
  aboutOpen,
  onToggleAbout,
  aboutPanel,
}) {
  const registered = Boolean(me?.registeredAt);
  const [editing, setEditing] = useState(false);
  const [draftName, setDraftName] = useState("");
  const [nameError, setNameError] = useState(/** @type {string | null} */ (null));
  const [saving, setSaving] = useState(false);

  const displayName =
    typeof me?.fullName === "string" && me.fullName.trim() !== ""
      ? me.fullName.trim()
      : PROFILE_NO_NAME;
  const displayPhone = formatResidentPhone(me?.phone);

  function startEdit() {
    setDraftName(typeof me?.fullName === "string" ? me.fullName : "");
    setNameError(null);
    setEditing(true);
  }

  function cancelEdit() {
    setEditing(false);
    setNameError(null);
  }

  async function saveName() {
    const next = draftName.trim();
    if (!next) {
      setNameError(PROFILE_NAME_REQUIRED);
      return;
    }
    setSaving(true);
    try {
      const ok = await onSaveName(next);
      if (!ok) {
        setNameError(PROFILE_NAME_SAVE_ERROR);
        return;
      }
      setEditing(false);
      setNameError(null);
    } catch {
      setNameError(PROFILE_NAME_SAVE_ERROR);
    } finally {
      setSaving(false);
    }
  }

  return (
    <section aria-label={PROFILE_TITLE} style={{ paddingBottom: 8 }}>
      <header style={{ padding: "0 0 16px" }}>
        <h1 style={{ margin: 0, fontSize: 20, fontWeight: 700, letterSpacing: "-0.02em", color: shellTheme.ink }}>
          {PROFILE_TITLE}
        </h1>
      </header>

      {!registered ? (
        <div style={{ paddingTop: 8 }}>
          <h2 style={{ margin: "0 0 10px", fontSize: 17, fontWeight: 700 }}>{PROFILE_UNREGISTERED}</h2>
          <p style={{ margin: "0 0 28px", fontSize: 15.5, lineHeight: 1.45 }}>{PROFILE_REGISTER_BODY}</p>
          <button
            type="button"
            onClick={onRegister}
            disabled={!me}
            style={{
              width: "100%",
              border: 0,
              borderRadius: 12,
              background: shellTheme.terracotta,
              color: shellTheme.white,
              fontSize: 16,
              fontWeight: 600,
              padding: "14px 16px",
              boxShadow: "0 1px 2px rgba(43, 34, 30, 0.08)",
              cursor: me ? "pointer" : "not-allowed",
            }}
          >
            {PROFILE_REGISTER}
          </button>
        </div>
      ) : editing ? (
        <div style={{ paddingTop: 16 }}>
          <label htmlFor="profile-full-name" style={{ display: "block", fontSize: 15, fontWeight: 700, marginBottom: 8 }}>
            {PROFILE_NAME_LABEL}
          </label>
          <input
            id="profile-full-name"
            type="text"
            autoFocus
            value={draftName}
            aria-invalid={nameError ? "true" : "false"}
            aria-describedby={nameError ? "profile-name-error" : undefined}
            onChange={(event) => {
              setDraftName(event.target.value);
              if (nameError) {
                setNameError(null);
              }
            }}
            style={{
              width: "100%",
              boxSizing: "border-box",
              background: shellTheme.white,
              border: `1.5px solid ${nameError ? shellTheme.terracotta : shellTheme.inputBorder}`,
              borderRadius: 12,
              padding: "12px 16px",
              fontSize: 16,
              color: shellTheme.ink,
            }}
          />
          {nameError ? (
            <div
              id="profile-name-error"
              role="alert"
              style={{ display: "flex", alignItems: "center", gap: 6, marginTop: 8, color: shellTheme.terracotta }}
            >
              <ErrorIcon />
              <span style={{ fontSize: 13, lineHeight: 1.35 }}>{nameError}</span>
            </div>
          ) : null}
          <div style={{ display: "flex", gap: 12, marginTop: 16 }}>
            <button
              type="button"
              onClick={cancelEdit}
              style={{
                flex: 1,
                background: shellTheme.white,
                border: `1px solid ${shellTheme.inputBorder}`,
                color: shellTheme.ink,
                fontWeight: 600,
                fontSize: 15,
                padding: "12px 0",
                borderRadius: 12,
              }}
            >
              {PROFILE_CANCEL}
            </button>
            <button
              type="button"
              onClick={saveName}
              disabled={saving}
              style={{
                flex: 1,
                background: shellTheme.terracotta,
                border: 0,
                color: shellTheme.white,
                fontWeight: 600,
                fontSize: 15,
                padding: "12px 0",
                borderRadius: 12,
              }}
            >
              {PROFILE_SAVE}
            </button>
          </div>
          <hr style={{ border: 0, borderTop: `1px solid ${shellTheme.border}`, margin: "24px 0" }} />
          <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", gap: 12 }}>
            <div>
              <p style={{ margin: "0 0 4px", fontSize: 13, color: shellTheme.muted }}>{PROFILE_PHONE_LABEL}</p>
              <p style={{ margin: 0, fontSize: 16 }}>{displayPhone || PROFILE_PHONE_EMPTY}</p>
            </div>
            <button
              type="button"
              onClick={onChangePhone}
              style={{
                border: 0,
                background: "transparent",
                color: shellTheme.terracotta,
                fontSize: 14,
                fontWeight: 600,
                padding: 0,
              }}
            >
              {PROFILE_CHANGE_PHONE}
            </button>
          </div>
          <hr style={{ border: 0, borderTop: `1px solid ${shellTheme.border}`, margin: "20px 0 0" }} />
        </div>
      ) : (
        <div>
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              padding: "16px 0",
              borderBottom: `1px solid ${shellTheme.border}`,
            }}
          >
            <div>
              <p style={{ margin: "0 0 4px", fontSize: 14, color: shellTheme.muted }}>{PROFILE_NAME_LABEL}</p>
              <p style={{ margin: 0, fontSize: 17 }}>{displayName}</p>
            </div>
            <button
              type="button"
              aria-label={PROFILE_EDIT_NAME}
              onClick={startEdit}
              style={{
                border: 0,
                background: "transparent",
                color: shellTheme.muted,
                padding: 8,
                marginRight: -8,
              }}
            >
              <PencilIcon />
            </button>
          </div>
          <div style={{ padding: "16px 0", borderBottom: `1px solid ${shellTheme.border}` }}>
            <p style={{ margin: "0 0 4px", fontSize: 14, color: shellTheme.muted }}>{PROFILE_PHONE_LABEL}</p>
            <p style={{ margin: 0, fontSize: 17 }}>{displayPhone || PROFILE_PHONE_EMPTY}</p>
          </div>
          <div style={{ marginTop: 24 }}>
            <h2 style={{ margin: "0 0 12px", fontSize: 17, fontWeight: 700 }}>{PROFILE_TEXT_SIZE}</h2>
            <div
              role="group"
              aria-label="Chọn cỡ chữ"
              style={{
                display: "flex",
                borderRadius: 12,
                border: `1px solid ${shellTheme.segmentBorder}`,
                overflow: "hidden",
                background: shellTheme.bg,
              }}
            >
              <TextSizeButton
                label={PROFILE_TEXT_SIZE_STANDARD}
                selected={textSize === "standard"}
                onClick={() => onTextSize("standard")}
                withDivider
              />
              <TextSizeButton
                label={PROFILE_TEXT_SIZE_LARGE}
                selected={textSize === "large"}
                onClick={() => onTextSize("large")}
                withDivider
              />
              <TextSizeButton
                label={PROFILE_TEXT_SIZE_XLARGE}
                selected={textSize === "xlarge"}
                onClick={() => onTextSize("xlarge")}
              />
            </div>
            <p role="status" style={{ position: "absolute", width: 1, height: 1, overflow: "hidden", clip: "rect(0 0 0 0)" }}>
              {textSize === "large"
                ? "Đã đổi cỡ chữ sang Lớn"
                : textSize === "xlarge"
                  ? "Đã đổi cỡ chữ sang Rất lớn"
                  : "Đã đổi cỡ chữ sang Chuẩn"}
            </p>
          </div>
        </div>
      )}

      {registered ? (
        <>
          <p style={{ margin: "28px 0 0" }}>
            <button
              type="button"
              onClick={onToggleAbout}
              style={{
                border: 0,
                background: "transparent",
                color: shellTheme.muted,
                padding: 0,
                fontSize: 14,
              }}
            >
              {PROFILE_ABOUT}
            </button>
          </p>
          {aboutOpen ? <div style={{ marginTop: 12 }}>{aboutPanel}</div> : null}
        </>
      ) : null}
    </section>
  );
}

/**
 * @param {{ label: string, selected: boolean, onClick: () => void, withDivider?: boolean }} props
 */
function TextSizeButton({ label, selected, onClick, withDivider = false }) {
  return (
    <button
      type="button"
      aria-pressed={selected}
      onClick={onClick}
      style={{
        flex: 1,
        border: 0,
        borderRight: withDivider ? `1px solid ${shellTheme.segmentBorder}` : 0,
        background: selected ? shellTheme.terracottaSoft : "transparent",
        color: selected ? shellTheme.terracotta : shellTheme.ink,
        fontSize: 15,
        fontWeight: selected ? 600 : 500,
        padding: "12px 0",
      }}
    >
      {label}
    </button>
  );
}

function PencilIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <path
        d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.897 1.13l-2.685.8.8-2.685a4.5 4.5 0 011.13-1.897L16.863 4.487zm0 0L19.5 7.125"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

function ErrorIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <circle cx="10" cy="10" r="8" />
      <path d="M10 6.2v4.3" strokeLinecap="round" />
      <circle cx="10" cy="13.5" r="0.7" fill="currentColor" stroke="none" />
    </svg>
  );
}
