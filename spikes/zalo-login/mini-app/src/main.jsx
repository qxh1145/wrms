import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import exifr from "exifr";
import { importLibrary, setOptions } from "@googlemaps/js-api-loader";
import { getZaloAccessToken } from "./zalo/auth";
import { pickAndUploadImage, pickImage } from "./zalo/media";
import { getLocationToken, getPhoneToken } from "./zalo/permission";
import { getItem, getStorageInfo, removeItem, setItem } from "./zalo/storage";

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

// step nhưng không dừng nút: lỗi in ra rồi làm phần tiếp theo.
const soft = (log, label, f) => step(log, label, f).catch(() => undefined);

// Tâm phường Hòa Xuân (gồm Hòa Xuân, Hòa Châu, Hòa Phước cũ), xấp xỉ; cũng là vị trí mẫu của nháp.
const HOA_XUAN = { lat: 15.98, lng: 108.215 };

// Lỗi khóa/referrer của Google chỉ có chi tiết ở console (RefererNotAllowedMapError, "Your site URL to be authorized"),
// nên chép các dòng console.error của Maps lên màn hình. Chỉ ghi vào lần bấm "Bản đồ" gần nhất.
let mapLog = null;
let mapKey = null; // khóa của lần setOptions đầu; loader bỏ qua các lần sau
const consoleError = console.error;
console.error = (...a) => {
  const text = a.map(String).join(" ");
  // Dòng "Your site URL to be authorized" chứa URL trang: cắt query/hash để không in tham số Zalo lên màn hình.
  if (mapLog && text.includes("Google Maps")) mapLog("console.error", text.replace(/[?#]\S*/g, ""));
  consoleError(...a);
};
window.gm_authFailure = () =>
  mapLog?.("gm_authFailure", "Google từ chối khóa. RefererNotAllowedMapError: thêm đúng dòng Trang: vào giới hạn referrer của khóa, hoặc thử khóa không giới hạn");

const showMap = async (log) => {
  mapLog = log;
  const r = await step(log, "GET /spike/maps-key", () => call("/spike/maps-key"));
  const key = r.body?.key;
  if (!key) return r;
  log("Khóa Maps", `có (${key.length} ký tự)`);
  if (mapKey === null) {
    mapKey = key;
    setOptions({ key, v: "weekly" });
  } else if (key !== mapKey) {
    log("Cảnh báo", `backend đã đổi khóa nhưng loader vẫn dùng khóa đầu (${mapKey.length} ký tự); kết quả dưới đây là của khóa đầu. Đóng hẳn rồi mở lại Mini App để thử khóa mới`);
  }
  const { Map } = await step(log, "importLibrary(maps)", () => importLibrary("maps"));
  log("importLibrary(maps)", "xong");
  const map = new Map(document.getElementById("map"), { center: HOA_XUAN, zoom: 13 });
  // Chỉ ghi một lần và chỉ khi chưa bấm nút khác (tilesloaded lặp lại mỗi lần kéo/zoom).
  const once = map.addListener("tilesloaded", () => {
    once.remove();
    if (mapLog === log) log("tilesloaded", "bản đồ đã vẽ");
  });
};

const DRAFT = "spike-draft";
const DRAFT_PHOTO = "spike-draft-photo";

const toDataUrl = (blob) =>
  new Promise((resolve, reject) => {
    const r = new FileReader();
    r.onload = () => resolve(r.result);
    r.onerror = () => reject(r.error);
    r.readAsDataURL(blob);
  });

const fetchBlob = async (log, path) => {
  const res = await fetch(path);
  log("fetch(filePath) status", res.status);
  if (!res.ok) throw { code: res.status, message: "fetch(filePath) không ok" };
  const blob = await res.blob();
  log("blob size", blob.size);
  return blob;
};

// S8: nháp chữ, vị trí, filePath ở một khóa; ảnh base64 ở khóa riêng để lỗi ảnh không kéo theo nháp chữ.
const saveDraft = (text) => async (log) => {
  // soft: removeItem lỗi (ví dụ khóa chưa tồn tại) không được chặn việc lưu nháp chữ.
  await soft(log, "removeItem ảnh cũ", () => removeItem(DRAFT_PHOTO));
  const picked = await soft(log, "chooseImage", pickImage);
  const filePath = picked?.filePaths?.[0] ?? null;
  const draft = JSON.stringify({ text, location: HOA_XUAN, filePath, savedAt: new Date().toISOString() });
  await step(log, "setItem nháp", () => setItem(DRAFT, draft));
  log("Nháp đã lưu", `${draft.length} ký tự, filePath: ${filePath ?? "không có"}`);
  if (filePath) {
    const dataUrl = await soft(log, "đọc ảnh thành base64", async () => toDataUrl(await fetchBlob(log, filePath)));
    if (dataUrl) {
      await soft(log, "setItem ảnh base64", () => {
        setItem(DRAFT_PHOTO, dataUrl);
        // setItem có thể bỏ giá trị quá lớn mà không báo lỗi: đọc lại rồi mới kết luận.
        const saved = getItem(DRAFT_PHOTO)?.length ?? 0;
        log("Ảnh base64", saved === dataUrl.length ? `đã lưu: ${saved} ký tự` : `KHÔNG lưu đủ: ghi ${dataUrl.length}, đọc lại ${saved} ký tự`);
      });
    }
  }
  // Đầy 5 MB thì Zalo xóa dữ liệu cũ nhất: kiểm nháp chữ còn sau khi ghi ảnh không.
  await soft(log, "getItem nháp", () => log("Nháp chữ còn sau khi ghi ảnh", Boolean(getItem(DRAFT))));
  return getStorageInfo();
};

// Từng phần kiểm riêng, phần lỗi không chặn phần khác.
const readDraft = async (log) => {
  const FAILED = {};
  const draft = await step(log, "getItem nháp", () => JSON.parse(getItem(DRAFT) || "null")).catch(() => FAILED);
  // Đọc lỗi khác với mất: không kết luận "mất" khi không đọc được.
  const show = (label, ok, v) => log(label, draft === FAILED ? "không đọc được (xem lỗi ở trên)" : ok ? `còn: ${v}` : "mất");
  show("Chữ", typeof draft?.text === "string", draft?.text);
  show("Vị trí", draft?.location, JSON.stringify(draft?.location));
  show("filePath", draft?.filePath, draft?.filePath);
  if (draft?.filePath) await soft(log, "fetch(filePath)", () => fetchBlob(log, draft.filePath));
  await soft(log, "getItem ảnh base64", () => {
    const b = getItem(DRAFT_PHOTO);
    log("Ảnh base64", b ? `còn: ${b.length} ký tự` : "mất");
  });
  await soft(log, "getStorageInfo", () => log("getStorageInfo", getStorageInfo()));
};

const clearDraft = async () => {
  removeItem(DRAFT);
  removeItem(DRAFT_PHOTO);
  return getStorageInfo();
};

function App() {
  const [out, setOut] = useState("Chưa gọi");
  const [draftText, setDraftText] = useState("");

  const run = (fn) => async () => {
    const lines = [];
    const log = (label, v) => {
      lines.push(label + ": " + (typeof v === "string" ? v : JSON.stringify(v, null, 2)));
      setOut(lines.join("\n"));
    };
    mapLog = null; // lần bấm trước của "Bản đồ" không được ghi đè màn hình của nút này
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
    <div style={{ padding: 16, fontFamily: "sans-serif", background: "#fff", color: "#000" }}>
      <p>Backend: {API || "(chưa đặt VITE_API_BASE)"}</p>
      <p>React: {React.version}</p>
      {/* Không in search/hash: có thể chứa tham số của Zalo. */}
      <p>Trang: {location.origin + location.pathname}</p>
      <button onClick={run(ping)} style={btn}>Ping</button>
      <button onClick={run(login)} style={btn}>Đăng nhập</button>
      <br />
      <button onClick={run(photoFetch)} style={btn}>Ảnh: fetch</button>
      <button onClick={run(photoZalo)} style={btn}>Ảnh: Zalo upload</button>
      <br />
      <button onClick={run(exchange("getPhoneNumber", getPhoneToken))} style={btn}>Số điện thoại</button>
      <button onClick={run(exchange("getLocation", getLocationToken))} style={btn}>Vị trí</button>
      <br />
      <button onClick={run(showMap)} style={btn}>Bản đồ</button>
      <br />
      <textarea value={draftText} onChange={(e) => setDraftText(e.target.value)} placeholder="Chữ nháp" rows={2} style={{ width: "100%" }} />
      <br />
      <button onClick={run(saveDraft(draftText))} style={btn}>Nháp: lưu</button>
      <button onClick={run(readDraft)} style={btn}>Nháp: đọc</button>
      <button onClick={run(clearDraft)} style={btn}>Nháp: xóa</button>
      <div id="map" style={{ height: 240 }} />
      <pre style={{ whiteSpace: "pre-wrap", wordBreak: "break-all" }}>{out}</pre>
    </div>
  );
}

createRoot(document.getElementById("app")).render(<App />);
