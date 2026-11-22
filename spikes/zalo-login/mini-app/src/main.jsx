import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import { getZaloAccessToken } from "./zalo/auth";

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

function App() {
  const [out, setOut] = useState("Chưa gọi");

  const run = (fn) => async () => {
    setOut("Đang gọi...");
    try {
      setOut(JSON.stringify(await fn(), null, 2));
    } catch (e) {
      setOut("Lỗi: " + (e?.message || JSON.stringify(e)));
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

  return (
    <div style={{ padding: 16, fontFamily: "sans-serif" }}>
      <p>Backend: {API || "(chưa đặt VITE_API_BASE)"}</p>
      <p>Trang: {location.origin}</p>
      <button onClick={run(ping)} style={{ marginRight: 8 }}>Ping</button>
      <button onClick={run(login)}>Đăng nhập</button>
      <pre style={{ whiteSpace: "pre-wrap", wordBreak: "break-all" }}>{out}</pre>
    </div>
  );
}

createRoot(document.getElementById("app")).render(<App />);
