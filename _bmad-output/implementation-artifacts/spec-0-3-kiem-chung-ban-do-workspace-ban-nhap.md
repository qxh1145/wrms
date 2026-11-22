---
title: 'Story 0.3: Kiểm chứng bản đồ, workspace và bản nháp trong Mini App'
type: 'chore'
created: '2026-11-22'
status: 'in-review'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: 'eee92c77f08bda1bf09bac3234af4d8eb2ff7005'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-0-context.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Trước khi dựng vỏ Mini App (Story 0.13) chưa biết: Maps JavaScript API nạp qua `@googlemaps/js-api-loader` có chạy trong webview Zalo không, khóa giới hạn theo HTTP referrer có nhận origin của Mini App không, gói app có dưới 10 MB và mỗi file dưới 3 MB không (S6); `zmp-cli` có chạy và deploy được khi Mini App nằm trong workspace pnpm cạnh một gói React 19 không (S7); bản nháp gồm chữ, vị trí, ảnh lưu bằng `nativeStorage` còn gì sau khi tắt hẳn Mini App (S8).

**Approach:** Mở rộng bộ spike `spikes/zalo-login/` (cùng Mini App ID, backend một file, một lượt deploy Development): thêm nút bản đồ và nút bản nháp vào màn hình Mini App, đặt Mini App vào một workspace pnpm cùng một gói thử React 19. Người trong nhóm chạy trên điện thoại thật rồi ghi S6, S7, S8 vào `KET-QUA.md`; S9 ghi là không kiểm được bằng spike.

**Quyết định (22/11/2026, người dùng):**
- Workspace pnpm lồng trong spike: `spikes/zalo-login/pnpm-workspace.yaml`, thành viên `mini-app` và `react19-probe`; lockfile một file ở `spikes/zalo-login/`. Không chạm gốc repo và `apps/`; Story 0.12/0.13 dựng workspace gốc từ đầu.
- Giữ spec dài hơn 1.600 token, không tách: S6, S7, S8 dùng chung một bộ spike và một lượt deploy.

## Boundaries & Constraints

**Always:**
- Mọi lời gọi `zmp-sdk` nằm trong `src/zalo/` (AD-24).
- Khóa Maps không nằm trong repo, không đóng cứng vào bản build: backend đọc biến môi trường `GOOGLE_MAPS_KEY` mỗi lần gọi, không log khóa. Đổi khóa (có giới hạn / không giới hạn) chỉ cần chạy lại backend, không tốn lượt deploy.
- Màn hình không in `location.search`, `location.hash` (có thể chứa tham số của Zalo); chỉ in `origin` + `pathname`.
- `KET-QUA.md`: S6, S7, S8 có trạng thái `Đạt` / `Không đạt` / `Chưa chạy`, bằng chứng, phương án chọn; phiên này để `Chưa chạy`. S9 ghi "không kiểm được bằng spike" kèm hệ quả.
- Ghim chính xác phiên bản: `@googlemaps/js-api-loader` 2.1.3, `react`/`react-dom` 19.3.1 cho gói thử.

**Never:**
- Không sửa kết quả S0–S5, S1, S2, S10 đã ghi.
- Không dựng Leaflet; chỉ ghi phương án.
- Không tạo `apps/web`, không thêm thư viện cho backend spike.
- Agent không chạy `zmp deploy` (hạn mức 300 lượt/tháng); người chạy deploy theo README.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Lấy khóa Maps | `GET /spike/maps-key` | 200 `{"key":"…"}` từ `GOOGLE_MAPS_KEY` | Biến chưa đặt: 404 `{"error":"NO_MAPS_KEY"}` |
| Mở bản đồ | Nút "Bản đồ", có khóa | Bản đồ hiện ở khung phường Hòa Xuân; màn hình in `Trang:` (`origin`+`pathname`), bước nạp xong | `gm_authFailure` hoặc `importLibrary` lỗi: in nguyên văn, kèm gợi ý xem `RefererNotAllowedMapError` |
| Lưu nháp | Nút "Nháp: lưu": chữ trong ô, vị trí mẫu, ảnh từ `chooseImage` | `nativeStorage` có khóa nháp (chữ, vị trí, `filePath`) và khóa ảnh base64; in kích thước và `getStorageInfo()` | `setItem` ảnh lỗi (quá 5 MB…): in lỗi, nháp chữ vẫn lưu |
| Đọc nháp | Nút "Nháp: đọc" sau khi tắt hẳn rồi mở lại | In từng phần còn/mất: chữ, vị trí, `fetch(filePath)` status và `size`, độ dài base64 | Phần nào lỗi in lỗi phần đó, không dừng phần khác |

</frozen-after-approval>

## Code Map

- `spikes/zalo-login/backend/ZaloLoginSpike.java` -- `handle` (dòng 61–114) là bộ định tuyến if/else; thêm nhánh `GET /spike/maps-key` cạnh `/spike/ping`, dùng `send`, `json`. `--selftest` không cần đổi.
- `spikes/zalo-login/mini-app/src/main.jsx` -- tái dùng `call`, `step`, `STOP`, `run(fn)`/`log`, `errText`; thêm nút và một `<div>` cho bản đồ. In `React.version` ở đầu màn hình (bằng chứng S7 phía React 18).
- `spikes/zalo-login/mini-app/src/zalo/media.js` -- `pickImage` dùng lại cho nháp. Thêm `src/zalo/storage.js` bọc `nativeStorage` (`setItem`, `getItem`, `removeItem`, `getStorageInfo` đồng bộ; zmp-sdk 2.53.4 ghi: giới hạn 5 MB, đầy thì xóa dữ liệu cũ nhất, ở môi trường dev rơi về Local Storage).
- `@googlemaps/js-api-loader` 2.1.3: `setOptions({ key, v: "weekly" })`, `await importLibrary("maps")` trả `{ Map }`. Lỗi khóa/referrer: Google gọi `window.gm_authFailure()`.
- zmp-vite-plugin 1.1.6 build ra `www/` (đã `.gitignore`); đo kích thước trên `www/`.
- `spikes/zalo-login/README.md` mục 1–7, `KET-QUA.md` -- thêm mục 8 và bảng Story 0.3; không viết lại phần cũ. README mục 5: iPhone 13 không chạy `zmp start -D`, nên cần một lượt deploy.
- Máy dev: pnpm 10.32.1 (kiến trúc ghim pnpm 12), Node 26.13.0, zmp-cli 4.0.7; ghi phiên bản thật vào `KET-QUA.md`.
- Kiến trúc S6–S9 (ARCHITECTURE-SPINE mục "Rủi ro và điểm cần kiểm"): S6 dự phòng Leaflet 1.9.4 raster chỉ trong `apps/mini-app`, lệch đơn đăng ký nên báo GVHD; S7 dự phòng đưa `apps/mini-app` ra ngoài workspace và tự sinh kiểu từ `contracts/openapi.json`; S8 dự phòng nháp chỉ giữ chữ, vị trí, `uploadId`.

## Tasks & Acceptance

**Execution:**
- [x] `spikes/zalo-login/backend/ZaloLoginSpike.java` -- thêm `GET /spike/maps-key` theo bảng I/O -- đổi khóa không cần deploy lại.
- [x] `spikes/zalo-login/pnpm-workspace.yaml`, `spikes/zalo-login/react19-probe/` -- workspace và gói thử `react19-probe` (`package.json` ghim React 19.3.1, `check.mjs` in `React.version` và thoát lỗi nếu không bắt đầu bằng `19.`); lockfile một file ở gốc workspace, xóa `mini-app/pnpm-lock.yaml` -- S7.
- [x] `spikes/zalo-login/mini-app/package.json` -- thêm `@googlemaps/js-api-loader` 2.1.3; script `size` chạy `size.mjs`: in tổng dung lượng `www/` và file lớn nhất, thoát lỗi nếu ≥ 10 MB hoặc có file ≥ 3 MB -- S6.
- [x] `spikes/zalo-login/mini-app/src/zalo/storage.js` -- bọc `nativeStorage` -- AD-24.
- [x] `spikes/zalo-login/mini-app/src/main.jsx` -- nút "Bản đồ", "Nháp: lưu", "Nháp: đọc", "Nháp: xóa", ô chữ nháp; dòng `React:` và `Trang:` (`origin`+`pathname`) -- S6, S7, S8.
- [x] `spikes/zalo-login/README.md` -- mục 8: tạo khóa Maps (Google Cloud có thanh toán, chỉ bật Maps JavaScript API, thử khóa giới hạn referrer theo đúng dòng `Trang:` trước, không được thì khóa không giới hạn để tách "Maps chạy" khỏi "referrer"); chạy workspace (`pnpm install`, `pnpm -r build`, `zmp start` trên trình duyệt máy dev, `zmp deploy` từ `mini-app/` trong workspace); đo kích thước; cách tắt hẳn (đóng Mini App, và vuốt tắt Zalo) rồi đọc nháp; bảng bằng chứng S6–S8; xóa gói thử sau spike.
- [x] `spikes/zalo-login/KET-QUA.md` -- bảng Story 0.3: S6, S7, S8 `Chưa chạy`, S9 "không kiểm được bằng spike: nếu `id` đổi, Người dân mất liên kết với phản ánh cũ"; quy tắc: S6 không đạt thì ghi phương án Leaflet 1.9.4 và việc báo GVHD; S7 không đạt thì ghi phương án đưa Mini App ra ngoài workspace.

**Acceptance Criteria:**
- Given Mini App bản Development deploy từ trong workspace, when bấm "Bản đồ" với khóa giới hạn referrer, then màn hình cho biết bản đồ hiện hay lỗi khóa/referrer, đủ kết luận S6 phần bản đồ.
- Given `pnpm -r build` trong workspace, when chạy `pnpm --filter zalo-login-spike size` và `node react19-probe/check.mjs`, then in tổng dung lượng, file lớn nhất và `19.3.1`; màn hình Mini App in `React: 18.2.0`.
- Given đã "Nháp: lưu", when tắt hẳn rồi mở lại Mini App và bấm "Nháp: đọc", then màn hình cho biết từng phần chữ, vị trí, đường dẫn ảnh, ảnh base64 còn hay mất.
- Given spike đã chạy, when nhóm đọc `KET-QUA.md`, then có S6, S7, S8 kèm trạng thái, bằng chứng, phương án chọn và dòng S9.

## Implementation Notes

- Kiểm trên máy dev (22/11/2026): `--selftest` in `selftest ok`; `pnpm install --frozen-lockfile`, `pnpm -r build` qua cả hai gói; `check.mjs` in `19.3.1`; `size` in tổng 346.790 byte, file lớn nhất 346.157 byte, mã thoát 0; `curl /spike/maps-key` trả 404 `NO_MAPS_KEY` khi chưa đặt biến, `{"key":"k"}` khi `GOOGLE_MAPS_KEY=k`.
- Matrix: hàng "Lấy khóa Maps" kiểm bằng `curl`. Ba hàng "Mở bản đồ", "Lưu nháp", "Đọc nháp" cần webview Zalo trên điện thoại: trình giả lập `zmp start` báo `nativeStorage` `-1404` và chưa có khóa Maps thật, nên chỉ kiểm tay theo README mục 8 khi người chạy deploy.
- Thêm ngoài spec: nền trắng chữ đen cho màn hình (trình giả lập in chữ đen trên nền đen); chép dòng `console.error` có chữ `Google Maps` lên màn hình (điện thoại không có devtools); "Nháp: lưu" in nháp chữ còn hay không sau khi ghi ảnh.

## Spec Change Log

## Review Triage Log

Vòng 1 (review_loop_iteration 0). Lớp: blind-hunter (BH), edge-case-hunter (EC), verification-gap (VG).

| # | Nguồn | Vị trí | Phát hiện | Kết luận | Bằng chứng | Hướng |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | BH | `mini-app/src/zalo/storage.js` | Chú thích nói dev rơi về Local Storage | low | Trái với `-1404` ghi ở README 8.2 và KET-QUA S8; sửa trực tiếp chú thích | patch |
| 2 | BH, EC | `main.jsx` `showMap` | `mapLog` không xóa, `tilesloaded` bắn mỗi lần kéo/zoom, ghi đè màn hình của nút nháp | medium | `run()` tạo `lines`, `log` mới mỗi lần; closure cũ vẫn gọi `setOut` với `lines` cũ, thay toàn bộ màn hình bằng chứng S8 | patch |
| 3 | EC | `main.jsx` `showMap` | Bấm "Bản đồ" lần hai sau khi đổi khóa: loader bỏ qua `setOptions`, màn hình vẫn in độ dài khóa mới | medium | `js-api-loader` 2.1.3 có thông báo "setOptions() function should only be called once"; người chạy có thể kết luận sai khóa không giới hạn cũng lỗi | patch |
| 4 | EC | `main.jsx` `readDraft` | Đọc nháp lỗi thì in `mất` cho chữ, vị trí, `filePath` | medium | `soft` trả `undefined` khi lỗi; ba dòng sau in `mất`, trái matrix "phần nào lỗi in lỗi phần đó" | patch |
| 5 | BH, EC | `ZaloLoginSpike.java` `/spike/maps-key`, README 8.1 | Khóa không giới hạn phát công khai qua ngrok, CORS phản chiếu mọi Origin | medium | Dòng 64–75 phản chiếu Origin; không xác thực; khóa có thanh toán | patch (README: quota/ngày, cảnh báo ngân sách, gỡ biến ngay sau khi thử) |
| 6 | BH | README 8.5 | Ảnh 1–3 MB không chạm ngưỡng 5 MB, nhánh "setItem ảnh lỗi" của matrix không được chạy | low | base64 ≈ 1,33 lần: 1,3–4 MB < 5 MB | patch |
| 7 | BH | README 8.7 | Dọn sau spike thiếu `pnpm-lock.yaml` gốc và `.gitignore` | low | Hai file mới do diff này thêm | patch |
| 8 | BH | KET-QUA quy tắc S7 | Chạy pnpm 10.32.1, kiến trúc ghim pnpm 12; không nói S7 có chuyển được không | low | Bảng thông tin lần chạy ghi cả hai phiên bản, không có quy tắc | patch |
| 9 | BH | S7 tổng thể | Mini App không phụ thuộc `workspace:*` gói anh em; chưa thử `zmp deploy` đóng gói gói symlink ngoài `mini-app/` | maybe-false | Cần thử thêm một gói `workspace:*` vào Mini App rồi build/deploy; nếu lỗi là medium | defer |
| 10 | BH | KET-QUA quy tắc S6 | Phương án Leaflet không nêu nguồn tile | low | Có từ kiến trúc, không do diff này | defer |
| 11 | VG, BH | `ZaloLoginSpike.java` `/spike/maps-key` | Route không có selftest, chỉ `curl` tay | low | `selftest()` chỉ kiểm hàm thuần; muốn phủ phải dựng HTTP server; nhánh 5 dòng, `curl` trong Verification đã chạy | reject |
| 12 | BH | S8 vị trí, `uploadId` | Vị trí mẫu chung khóa với chữ; không lưu `uploadId` | false | Đúng như spec ("vị trí mẫu", một khóa nháp); sửa là sửa spec | reject |
| 13 | BH | README 8 / KET-QUA S8 | Lời câu hỏi S8 lệch; thiếu khởi động lại máy, cập nhật Zalo | low | Hai lượt đóng Mini App / tắt Zalo do spec định; thêm lượt là đổi spec | reject |
| 14 | BH, EC | `size.mjs` | Đo `www/` không phải gói deploy; `www/` thiếu thì ENOENT; rỗng thì qua | low | ENOENT là lỗi to, đúng; README luôn build trước; gói 0,35 MB xa ngưỡng nên khác biệt nếu có không đổi kết luận | reject |
| 15 | BH | diff | Diff thiếu spec và `sprint-status.yaml` | false | Có chủ ý: spec đưa riêng cho lớp edge-case | reject |
| 16 | EC | `main.jsx` `console.error` | `String(arg)` ném lỗi với object không prototype | low | Maps/React truyền chuỗi hoặc `Error`; hiếm gặp | reject |
| 17 | EC | `main.jsx` `saveDraft` | `getItem` sau khi ghi ảnh lỗi thì không có dòng "Nháp chữ còn" | low | `soft` vẫn in "Lỗi ở bước getItem nháp" | reject |
| 18 | EC | `main.jsx` `clearDraft` | `removeItem(DRAFT)` lỗi thì ảnh còn | low | Lỗi in qua `run`; bấm lại được | reject |

## Design Notes

Khóa Maps lấy qua backend thay vì `VITE_*` vì bản deploy đóng cứng biến build: muốn thử cả khóa có giới hạn lẫn không giới hạn mà chỉ tốn một lượt deploy. Nháp lưu thêm ảnh base64 ở khóa riêng để biết `nativeStorage` có giữ được ảnh (~2–4 MB base64) không; nếu được thì có phương án khác `uploadId` cho S8.

## Verification

**Commands:**
- `java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest` -- expected: `selftest ok`.
- Trong gốc workspace: `pnpm install --frozen-lockfile && pnpm -r build` -- expected: thành công cả hai gói; `node react19-probe/check.mjs` -- expected: `19.3.1`; `pnpm --filter zalo-login-spike size` -- expected: in tổng và file lớn nhất, mã thoát 0 nếu dưới ngưỡng.
- Backend chạy với `ZALO_APP_SECRET=x`: `curl localhost:8080/spike/maps-key` -- expected: 404 `NO_MAPS_KEY`; đặt `GOOGLE_MAPS_KEY=k` -- expected: `{"key":"k"}`.

**Manual checks (if no CLI):**
- `zmp start` mở được trên trình duyệt máy dev từ `mini-app/` trong workspace; trên điện thoại: bốn nút mới trả kết quả; điền `KET-QUA.md`.
