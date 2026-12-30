import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { App } from "zmp-ui";
import "zmp-ui/zaui.css";

import { AboutPanel } from "./about/AboutPanel.jsx";
import { ReportWizard } from "./location/ReportWizard.jsx";
import {
  canSubmitDraft,
  imagesNeedingRepick,
  loadDraft,
  saveDraft,
} from "./draft/draft-store.js";
import { installMiniAppHttpAdapter } from "./http/adapter.js";
import { getUpdateRequired, subscribeUpdateRequired } from "./http/update-gate.js";
import { createZaloKvStore } from "./queue/kv-store.js";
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
  const [tab, setTab] = useState("home");
  const [draftText, setDraftText] = useState("");
  const [draftLocation, setDraftLocation] = useState(null);
  const [draftImages, setDraftImages] = useState([]);
  const [draftNote, setDraftNote] = useState("Đang khôi phục nháp…");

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

  if (tab === "location") {
    return (
      <main style={{ minHeight: "100vh", margin: 0, background: "#FBF8F3" }}>
        <ReportWizard onExit={() => setTab("home")} />
      </main>
    );
  }

  return (
    <main style={shellStyle}>
      <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>
        WRMS Mini App
      </h1>
      <p style={{ margin: "0 0 12px" }}>
        React {React.version} · API {apiBaseUrl}
      </p>
      <nav style={{ display: "flex", gap: 8, marginBottom: 16 }}>
        <button type="button" onClick={() => setTab("home")}>
          Trang chủ
        </button>
        <button type="button" onClick={() => setTab("about")}>
          Giới thiệu
        </button>
        <button type="button" onClick={() => setTab("location")}>
          Vị trí
        </button>
      </nav>
      {tab === "about" ? (
        <AboutPanel />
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
          <button type="button" onClick={onSaveDraftProbe}>
            Lưu nháp
          </button>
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
