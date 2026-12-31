import React, { useCallback, useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { App } from "zmp-ui";
import "zmp-ui/zaui.css";

import { AboutPanel } from "./about/AboutPanel.jsx";
import { HomePanel } from "./home/HomePanel.jsx";
import { shouldOpenRegistrationStep, shouldOpenSubmitDestination } from "./registration/registration-gate.js";
import { RegistrationStep } from "./registration/RegistrationStep.jsx";
import { resolveSubmitDestination } from "./registration/submit-destination.js";
import { installMiniAppHttpAdapter } from "./http/adapter.js";
import { getUpdateRequired, subscribeUpdateRequired } from "./http/update-gate.js";
import { ProfilePanel } from "./profile/ProfilePanel.jsx";
import { applyTextSize, readStoredTextSize, storeTextSize } from "./profile/text-size.js";
import {
  bootstrapResidentSession,
  createInitialSessionState,
  resolveSessionStateAfterBootstrap,
  sessionErrorHeading,
} from "./session/bootstrap.js";
import { readToken } from "./session/store.js";
import { BottomNav } from "./shell/BottomNav.jsx";
import { shellTheme } from "./shell/theme.js";
import { bindZaloSdk } from "./zalo/bind-sdk.js";

bindZaloSdk();

/** @type {string|null} */
let configError = null;
try {
  installMiniAppHttpAdapter();
} catch (error) {
  configError = error instanceof Error ? error.message : String(error);
}

if (typeof document !== "undefined") {
  document.body.style.margin = "0";
  document.body.style.background = shellTheme.bg;
}

/** @type {import("react").CSSProperties} */
const shellStyle = {
  minHeight: "100vh",
  margin: "0 auto",
  maxWidth: 448,
  padding: "24px 20px 88px",
  background: shellTheme.bg,
  color: shellTheme.ink,
  fontFamily: shellTheme.font,
  boxSizing: "border-box",
};

/** @type {import("react").CSSProperties} */
const registrationShellStyle = {
  ...shellStyle,
  padding: 0,
  maxWidth: 430,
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
  const [view, setView] = useState("shell");
  const [registrationFrom, setRegistrationFrom] = useState("home");
  const [aboutOpen, setAboutOpen] = useState(false);
  const [textSize, setTextSize] = useState(() => readStoredTextSize());

  useEffect(() => {
    applyTextSize(textSize);
  }, [textSize]);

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
      setSessionState((prev) => {
        const next = resolveSessionStateAfterBootstrap(outcome, {
          hasStoredToken: Boolean(readToken()),
          prevMe: prev.me,
        });
        if (next.me && prev.me?.phone && next.me.phone == null) {
          return { ...next, me: { ...next.me, phone: prev.me.phone } };
        }
        return next;
      });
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
        <HomePanel connecting canSend={false} onSend={() => {}} />
        <BottomNav tab="home" onChange={() => {}} />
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

  function applySubmitDestination() {
    const destination = resolveSubmitDestination();
    setView("shell");
    setTab(destination);
  }

  function openRegistration(from) {
    setRegistrationFrom(from);
    setView("registration");
  }

  function onSendReport() {
    if (shouldOpenRegistrationStep(sessionState.me)) {
      openRegistration("home");
      return;
    }
    if (shouldOpenSubmitDestination(sessionState.me)) {
      applySubmitDestination();
    }
  }

  function onRegistered(me) {
    setSessionState((prev) => ({ ...prev, me, syncing: false, error: null }));
    if (registrationFrom === "profile") {
      setView("shell");
      setTab("profile");
      return;
    }
    applySubmitDestination();
  }

  function onSaveName(fullName) {
    setSessionState((prev) => ({
      ...prev,
      me: prev.me ? { ...prev.me, fullName } : prev.me,
    }));
    return true;
  }

  function onTextSize(next) {
    storeTextSize(next);
    setTextSize(next);
  }

  if (view === "registration") {
    return (
      <main style={registrationShellStyle}>
        <RegistrationStep
          onRegistered={onRegistered}
          onBack={() => {
            setView("shell");
            setTab(registrationFrom === "profile" ? "profile" : "home");
          }}
        />
      </main>
    );
  }

  return (
    <main style={shellStyle}>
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

      {tab === "profile" ? (
        <ProfilePanel
          me={sessionState.me}
          textSize={textSize}
          onTextSize={onTextSize}
          onRegister={() => openRegistration("profile")}
          onChangePhone={() => openRegistration("profile")}
          onSaveName={onSaveName}
          aboutOpen={aboutOpen}
          onToggleAbout={() => setAboutOpen((open) => !open)}
          aboutPanel={<AboutPanel />}
        />
      ) : tab === "reports" ? (
        <PlaceholderTab title="Phản ánh" />
      ) : tab === "notifications" ? (
        <PlaceholderTab title="Thông báo" />
      ) : (
        <HomePanel
          connecting={sessionState.syncing || !sessionState.me}
          canSend={Boolean(sessionState.me)}
          onSend={onSendReport}
        />
      )}

      <BottomNav
        tab={tab}
        onChange={(next) => {
          setTab(next);
          setView("shell");
        }}
      />
    </main>
  );
}

/** @param {{ title: string }} props */
function PlaceholderTab({ title }) {
  return (
    <section>
      <h1 style={{ fontSize: 22, fontWeight: 700, margin: "8px 0 12px" }}>{title}</h1>
      <p style={{ margin: 0, color: shellTheme.muted }}>Màn này chưa dựng trong đợt giao diện Hồ sơ.</p>
    </section>
  );
}

createRoot(document.getElementById("app")).render(
  <App>
    <ShellHome />
  </App>,
);
