import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { App } from "zmp-ui";
import "zmp-ui/zaui.css";

import { AboutPanel } from "./about/AboutPanel.jsx";
import {
  canSubmitDraft,
  imagesNeedingRepick,
  loadDraft,
  saveDraft,
} from "./draft/draft-store.js";
import { installMiniAppHttpAdapter } from "./http/adapter.js";
import { getApiBaseUrl } from "./http/base-url.js";
import { createZaloKvStore } from "./queue/kv-store.js";
import { bindZaloSdkStorage } from "./zalo/bind-sdk.js";
import * as zaloStorage from "./zalo/storage.js";

bindZaloSdkStorage();
installMiniAppHttpAdapter();

const draftKv = createZaloKvStore(zaloStorage);

function ShellHome() {
  const [tab, setTab] = useState("home");
  const [draftText, setDraftText] = useState("");
  const [draftLocation, setDraftLocation] = useState(null);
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

  async function onSaveDraftProbe() {
    const saved = await saveDraft(draftKv, {
      text: draftText,
      location: draftLocation ?? { lat: 15.98, lng: 108.215 },
      images: [],
    });
    setDraftLocation(saved.location);
    setDraftNote("Đã lưu nháp (chữ + vị trí; không lưu ảnh thô).");
  }

  return (
    <main
      style={{
        minHeight: "100vh",
        margin: 0,
        padding: "24px 20px",
        background: "#FFFCF5",
        color: "#271C14",
        fontFamily:
          '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif',
      }}
    >
      <h1 style={{ fontSize: 22, fontWeight: 600, margin: "0 0 16px" }}>
        WRMS Mini App
      </h1>
      <p style={{ margin: "0 0 12px" }}>
        React {React.version} · API {getApiBaseUrl()}
      </p>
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
              : "(chưa có — lần lưu sẽ ghi mẫu S8)"}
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
