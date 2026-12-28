import React, { useCallback, useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { App } from "zmp-ui";
import "zmp-ui/zaui.css";

import { AboutPanel } from "./about/AboutPanel.jsx";
import { ConsentStep } from "./consent/ConsentStep.jsx";
import { ensureConsentBeforeSubmit } from "./consent/consent-guard.js";
import {
  canSubmitDraft,
  imagesNeedingRepick,
  loadDraft,
  saveDraft,
} from "./draft/draft-store.js";
import { installMiniAppHttpAdapter } from "./http/adapter.js";
import { getUpdateRequired, subscribeUpdateRequired } from "./http/update-gate.js";
import { createZaloKvStore } from "./queue/kv-store.js";
import {
  bootstrapResidentSession,
  createInitialSessionState,
  resolveSessionStateAfterBootstrap,
  sessionErrorHeading,
} from "./session/bootstrap.js";
import { readToken } from "./session/store.js";
import { bindZaloSdk } from "./zalo/bind-sdk.js";
import * as zaloStorage from "./zalo/storage.js";

bindZaloSdk();

/** @type {string|null} */
let apiBaseUrl = null;
/** @type {string|null} */
let configError = null;
try {
  apiBaseUrl = installMiniAppHttpAdapter().baseUrl;
} catch (error) {
  configError = error instanceof Error ? error.message : String(error);
}

const draftKv = createZaloKvStore(zaloStorage);

const shellStyle = {
  minHeight: "100vh",
  margin: 0,
  padding: "24px 20px",
  background: "#FFFCF5",
  color: "#271C14",
  fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif',
};

function useUpdateRequired() {
  const [state, setState] = useState(getUpdateRequired);
  useEffect(() => subscribeUpdateRequired(setState), []);
  return state;
}

function ShellHome() {
  const updateRequired = useUpdateRequired();
  const [bootstrapAttempt, setBootstrapAttempt] = useState(0);
  const [sessionState, setSessionState] = useState(() =>
    createInitialSessionState({
      hasConfigError: Boolean(configError),
      hasStoredToken: Boolean(readToken()),
    }),
  );
  const [tab, setTab] = useState("home");
  const [draftText, setDraftText] = useState("");
  const [draftLocation, setDraftLocation] = useState(null);
  const [draftImages, setDraftImages] = useState([]);
  const [draftNote, setDraftNote] = useState("Đang khôi phục nháp…");
  const [consentPrompt, setConsentPrompt] = useState(null);
  const [consentStatusNote, setConsentStatusNote] = useState(null);

  useEffect(() => {
    if (configError) {
      return undefined;
    }
    let cancelled = false;
    (async () => {
      const outcome = await bootstrapResidentSession();
      if (cancelled) {
        return;
      }
      setSessionState((prev) =>
        resolveSessionStateAfterBootstrap(outcome, {
          hasStoredToken: Boolean(readToken()),
          prevMe: prev.me,
        }),
      );
    })();
    return () => {
      cancelled = true;
    };
  }, [bootstrapAttempt]);

  const onRetrySession = useCallback(() => {
    setSessionState((prev) =>
      prev.hasStoredSession
        ? { ...prev, syncing: true, error: null }
        : {
            status: "loading",
            me: null,
            error: null,
            hasStoredSession: false,
            syncing: true,
          },
    );
    setBootstrapAttempt((attempt) => attempt + 1);
  }, []);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      const draft = await loadDraft(draftKv);
      if (cancelled) {
        return;
      }
      if (!draft) {
        setDraftNote("Chưa có bản nháp.");
        return;
      }
      setDraftText(draft.text);
      setDraftLocation(draft.location);
      setDraftImages(draft.images);
      const pending = imagesNeedingRepick(draft);
      if (pending.length > 0) {
        setDraftNote(
          `Đã khôi phục chữ/vị trí. ${pending.length} ảnh chưa có uploadId — chọn lại trước khi gửi.`,
        );
      } else if (canSubmitDraft(draft) && draft.images.length > 0) {
        setDraftNote(
          `Đã khôi phục chữ/vị trí và ${draft.images.length} uploadId.`,
        );
      } else {
        setDraftNote("Đã khôi phục chữ/vị trí.");
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  // Màn thăm dò S8: chỉ sửa chữ; vị trí và ảnh giữ nguyên từ nháp đã khôi phục
  // cho tới khi có màn chọn vị trí/ảnh của luồng gửi phản ánh.
  async function onSaveDraftProbe() {
    const saved = await saveDraft(draftKv, {
      text: draftText,
      location: draftLocation,
      images: draftImages,
    });
    setDraftLocation(saved.location);
    setDraftImages(saved.images);
    setDraftNote("Đã lưu nháp (chữ, vị trí, uploadId; không lưu ảnh thô).");
  }

  async function onCheckConsentBeforeSubmit() {
    setConsentStatusNote("Đang kiểm tra trạng thái đồng ý…");
    const outcome = await ensureConsentBeforeSubmit({
      requestConsent: (consent) =>
        new Promise((resolve) => {
          setConsentPrompt({ consent, resolve });
        }),
      onSubmit: async () => true,
    });
    if (outcome.ok) {
      setConsentStatusNote(
        outcome.prompted
          ? "Đã đồng ý phiên bản hiện hành — sẵn sàng gửi phản ánh."
          : "Bạn đã đồng ý phiên bản hiện hành — không cần hỏi lại.",
      );
      return;
    }
    if (outcome.reason === "declined") {
      setConsentStatusNote(
        "Bạn chưa đồng ý xử lý dữ liệu — không gửi phản ánh và vẫn giữ nguyên bản nháp.",
      );
      return;
    }
    setConsentStatusNote(outcome.error ?? "Không kiểm tra được trạng thái đồng ý.");
  }

  if (configError) {
    return (
      <main style={shellStyle}>
        <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>Thiếu cấu hình</h1>
        <p>{configError}</p>
      </main>
    );
  }

  if (updateRequired) {
    return (
      <main style={shellStyle} role="alert">
        <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>Cần cập nhật Mini App</h1>
        <p>{updateRequired.message}</p>
      </main>
    );
  }

  if (sessionState.status === "loading") {
    return (
      <main style={shellStyle}>
        <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>WRMS Mini App</h1>
        <p style={{ margin: 0 }}>Đang kết nối tài khoản Zalo…</p>
      </main>
    );
  }

  if (sessionState.status === "error") {
    return (
      <main style={shellStyle} role="alert">
        <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>
          {sessionErrorHeading(sessionState.error?.code)}
        </h1>
        <p style={{ margin: "0 0 16px", color: "#8B1E1E" }}>
          {sessionState.error?.message ?? "Không thể kết nối tới Zalo lúc này. Vui lòng thử lại sau."}
        </p>
        {sessionState.error?.retryable !== false ? (
          <button type="button" onClick={onRetrySession}>
            Thử lại
          </button>
        ) : null}
      </main>
    );
  }

  const registrationLabel = sessionState.me
    ? sessionState.me.registeredAt
      ? "Đã đăng ký"
      : "Chưa đăng ký thông tin"
    : sessionState.syncing
      ? "Đang đồng bộ tài khoản…"
      : "Chế độ ngoại tuyến (đang dùng phiên đã lưu)";

  return (
    <main style={shellStyle}>
      <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>
        WRMS Mini App
      </h1>
      <p style={{ margin: "0 0 8px" }}>
        React {React.version} · API {apiBaseUrl}
      </p>
      <p style={{ margin: "0 0 12px" }}>
        Trạng thái: {registrationLabel}
      </p>
      {sessionState.error ? (
        <div
          role="status"
          style={{
            margin: "0 0 12px",
            padding: "8px 12px",
            borderRadius: 8,
            background: "#FFF3E0",
            color: "#8B1E1E",
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            gap: 8,
          }}
        >
          <span>{sessionState.error.message}</span>
          {sessionState.error.retryable ? (
            <button type="button" onClick={onRetrySession}>
              Thử lại
            </button>
          ) : null}
        </div>
      ) : null}
      <nav style={{ display: "flex", gap: 8, marginBottom: 16 }}>
        <button type="button" onClick={() => setTab("home")}>
          Trang chủ
        </button>
        <button type="button" onClick={() => setTab("about")}>
          Giới thiệu
        </button>
      </nav>
      {tab === "about" ? (
        <AboutPanel />
      ) : consentPrompt ? (
        <ConsentStep
          initialConsent={consentPrompt.consent}
          onAgree={(accepted) => {
            const pending = consentPrompt;
            setConsentPrompt(null);
            pending.resolve({ agreed: true, consent: accepted });
          }}
          onDecline={() => {
            const pending = consentPrompt;
            setConsentPrompt(null);
            pending.resolve({ agreed: false });
          }}
        />
      ) : (
        <section aria-label="Nháp">
          <p style={{ margin: "0 0 8px" }}>{draftNote}</p>
          <label style={{ display: "block", marginBottom: 8 }}>
            Chữ nháp
            <textarea
              value={draftText}
              onChange={(event) => setDraftText(event.target.value)}
              rows={3}
              style={{ display: "block", width: "100%", marginTop: 4 }}
            />
          </label>
          <p style={{ margin: "0 0 8px" }}>
            Vị trí:{" "}
            {draftLocation
              ? `${draftLocation.lat}, ${draftLocation.lng}`
              : "(chưa có)"}
          </p>
          <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
            <button type="button" onClick={onSaveDraftProbe}>
              Lưu nháp
            </button>
            <button type="button" onClick={onCheckConsentBeforeSubmit}>
              Kiểm tra đồng ý trước khi gửi
            </button>
          </div>
          {consentStatusNote ? (
            <p style={{ margin: "8px 0 0", fontSize: 14 }}>{consentStatusNote}</p>
          ) : null}
        </section>
      )}
    </main>
  );
}

createRoot(document.getElementById("app")).render(
  <App>
    <ShellHome />
  </App>,
);
