import React, { useCallback, useEffect, useState } from "react";
import { getConfig } from "@cfrms/api-client";
import { openExternalLink } from "../zalo/open-link.js";

/**
 * Mục Giới thiệu: commit + liên kết mã nguồn từ GET /config (không hardcode URL).
 */
export function AboutPanel() {
  const [state, setState] = useState({
    status: "loading",
    commit: null,
    sourceUrl: null,
    error: null,
    openNote: null,
  });

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const result = await getConfig();
        if (cancelled) {
          return;
        }
        if (result.status !== 200) {
          setState({
            status: "error",
            commit: null,
            sourceUrl: null,
            error: `GET /config → HTTP ${result.status}`,
            openNote: null,
          });
          return;
        }
        setState({
          status: "ready",
          commit: result.data?.commit ?? "",
          sourceUrl: result.data?.sourceUrl ?? "",
          error: null,
          openNote: null,
        });
      } catch (error) {
        if (!cancelled) {
          setState({
            status: "error",
            commit: null,
            sourceUrl: null,
            error: error?.message ?? String(error),
            openNote: null,
          });
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  const onOpenSource = useCallback(async () => {
    const url = state.sourceUrl;
    if (typeof url !== "string" || url.trim() === "") {
      setState((prev) => ({
        ...prev,
        openNote: "Chưa có địa chỉ mã nguồn từ máy chủ.",
      }));
      return;
    }
    const outcome = await openExternalLink(url);
    if (!outcome.opened) {
      setState((prev) => ({
        ...prev,
        openNote:
          outcome.reason === "sdk_unavailable"
            ? "Mở liên kết bằng SDK Zalo chưa sẵn sàng trên môi trường này (chờ kiểm trên Zalo)."
            : "Không mở được liên kết.",
      }));
      return;
    }
    setState((prev) => ({ ...prev, openNote: null }));
  }, [state.sourceUrl]);

  if (state.status === "loading") {
    return <p style={{ margin: 0 }}>Đang tải Giới thiệu…</p>;
  }

  if (state.status === "error") {
    return (
      <p style={{ margin: 0, color: "#8B1E1E" }}>
        Không tải được Giới thiệu: {state.error}
      </p>
    );
  }

  const hasSource =
    typeof state.sourceUrl === "string" && state.sourceUrl.trim() !== "";

  return (
    <section aria-label="Giới thiệu">
      <p style={{ margin: "0 0 8px" }}>
        Phiên bản (commit): <code>{state.commit || "(trống)"}</code>
      </p>
      {hasSource ? (
        <p style={{ margin: "0 0 8px" }}>
          <button type="button" onClick={onOpenSource}>
            Mã nguồn (AGPL-3.0)
          </button>
        </p>
      ) : (
        <p style={{ margin: "0 0 8px" }}>
          Chưa có địa chỉ mã nguồn từ máy chủ.
        </p>
      )}
      {state.openNote ? (
        <p style={{ margin: 0, fontSize: 14 }}>{state.openNote}</p>
      ) : null}
    </section>
  );
}
