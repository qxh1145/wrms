import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import exifr from "exifr";
import { getZaloAccessToken } from "./zalo/auth";
import { pickAndUploadImage, pickImage } from "./zalo/media";
import { getLocationToken, getPhoneToken } from "./zalo/permission";

const API = import.meta.env.VITE_API_BASE;
// Bỏ trang cảnh báo của ngrok bản miễn phí; backend cho phép header này ở preflight.
const HEADERS = { "ngrok-skip-browser-warning": "1" };

async function call(path, init = {}) {
  const res = await fetch(API + path, { ...init, headers: { ...HEADERS, ...init.headers } });
  const text = await res.text();
  try {
    return { status: res.status, body: JSON.parse(text) };
  } catch {
    return { status: res.status, body: text };
  }
}

// Lỗi của SDK Zalo có `code` và `message`; in nguyên văn cả hai.
const errText = (e) => JSON.stringify({ code: e?.code, message: e?.message ?? String(e) });
const STOP = {};

// Chạy một bước; lỗi thì ghi tên bước và dừng cả nút.
async function step(log, label, f) {
  try {
    return await f();
  } catch (e) {
    log("Lỗi ở bước " + label, errText(e));
    throw STOP;
  }
}

const photoFetch = async (log) => {
  const picked = await step(log, "chooseImage", pickImage);
  log("filePaths", picked.filePaths);
  log("tempFiles", picked.tempFiles);
  const path = picked.filePaths?.[0];
  const blob = await step(log, "fetch(path).blob()", async () => {
    const res = await fetch(path);
    log("fetch(path) status", res.status);
    if (!res.ok) throw { code: res.status, message: "fetch(path) không ok" };
    return res.blob();
  });
  log("blob", { size: blob.size, type: blob.type });
  try {
    const gps = await exifr.gps(await blob.arrayBuffer());
    log("EXIF GPS", gps ? `có: ${gps.latitude.toFixed(2)}, ${gps.longitude.toFixed(2)}` : "không");
  } catch (e) {
    // Vẫn tải lên: backend kiểm `Exif\0\0` trên byte nhận được.
    log("Lỗi ở bước exifr.gps", errText(e));
  }
  const form = new FormData();
  form.append("file", blob, path.split("/").pop() || "image.jpg");
  return step(log, "POST /spike/upload", () =>
    call("/spike/upload", { method: "POST", headers: { Authorization: "Bearer spike" }, body: form }));
};

const photoZalo = async (log) => {
  const url = `${API}/spike/upload-zalo?ticket=${Math.random().toString(36).slice(2, 10)}`;
  log("serverUploadUrl", url);
  const { data } = await step(log, "openMediaPicker", () => pickAndUploadImage(url));
  log("data (thô)", data === undefined ? "undefined" : String(data));
  try {
    return JSON.parse(data);
  } catch {
    return data;
  }
};

// getPhoneNumber/getLocation trả token dùng một lần; backend đổi token qua Graph /v2.0/me/info.
const exchange = (label, getToken) => async (log) => {
  const { token } = await step(log, label, getToken);
  log("token", token ? `có (${token.length} ký tự)` : "rỗng");
  const accessToken = await step(log, "getAccessToken", getZaloAccessToken);
  return call("/spike/zalo/info", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ accessToken, code: token }),
  });
};

function App() {
  const [out, setOut] = useState("Chưa gọi");

  const run = (fn) => async () => {
    const lines = [];
    const log = (label, v) => {
      lines.push(label + ": " + (typeof v === "string" ? v : JSON.stringify(v, null, 2)));
      setOut(lines.join("\n"));
    };
    setOut("Đang gọi...");
    try {
      const r = await fn(log);
      if (r !== undefined) log("Kết quả", r);
    } catch (e) {
      if (e !== STOP) log("Lỗi", errText(e));
    }
  };

  const ping = () => call("/spike/ping");
  const login = async () => {
    const accessToken = await getZaloAccessToken();
    return call("/spike/zalo/me", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ accessToken }),
    });
  };

  const btn = { marginRight: 8, marginBottom: 8 };
  return (
    <div style={{ padding: 16, fontFamily: "sans-serif" }}>
      <p>Backend: {API || "(chưa đặt VITE_API_BASE)"}</p>
      <p>Trang: {location.origin}</p>
      <button onClick={run(ping)} style={btn}>Ping</button>
      <button onClick={run(login)} style={btn}>Đăng nhập</button>
      <br />
      <button onClick={run(photoFetch)} style={btn}>Ảnh: fetch</button>
      <button onClick={run(photoZalo)} style={btn}>Ảnh: Zalo upload</button>
      <br />
      <button onClick={run(exchange("getPhoneNumber", getPhoneToken))} style={btn}>Số điện thoại</button>
      <button onClick={run(exchange("getLocation", getLocationToken))} style={btn}>Vị trí</button>
      <pre style={{ whiteSpace: "pre-wrap", wordBreak: "break-all" }}>{out}</pre>
    </div>
  );
}

createRoot(document.getElementById("app")).render(<App />);
