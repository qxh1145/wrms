---
title: 'Story 0.1: Kiểm chứng đăng nhập Zalo trên bản Development'
type: 'chore'
created: '2026-11-22'
status: 'in-review'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: '6522e82a4e1328c5d1a2971ddac1d6a26e260230'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-0-context.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Chưa ai chạy thử luồng `getAccessToken` → backend gọi Zalo Graph `/v2.0/me` trên Mini App bản Development (S0). Nếu luồng này không chạy, FR-1 không có phương án dự phòng. Ba điểm phụ cũng chưa rõ: `appsecret_proof` (S4), cách điện thoại gọi backend khi phát triển (S3), origin thật của webview (S5).

**Approach:** Dựng một bộ spike vứt đi được, tách khỏi `apps/`: một backend Java một file chỉ dùng JDK, một Mini App tối thiểu một màn hình, một runbook và một file kết quả. Người trong nhóm chạy bộ này trên điện thoại thật, rồi ghi đạt/không đạt kèm bằng chứng cho S0, S3, S4, S5.

**Quyết định (22/11/2026, người dùng):**
- M6: nhóm **chưa có** Zalo App, Mini App và tài khoản Developer/Admin. Runbook phải có phần hướng dẫn tạo tài khoản. Phiên này chỉ dựng bộ spike; `KET-QUA.md` để mọi điểm `Chưa chạy`; story dừng ở `review` cho tới khi nhóm chạy xong trên điện thoại. Story 0.2, 0.3 chờ.
- Giữ spec dài hơn 1.600 token, không tách.
- **Cập nhật M6 (22/11/2026, người dùng):** đã tạo Mini App, ID `2834270151776967659` (trang quản lý: `https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/roles`). Nhóm chạy được spike trên điện thoại sau khi code xong; story đóng được khi `KET-QUA.md` có bằng chứng.

## Boundaries & Constraints

**Always:**
- App secret chỉ đọc từ biến môi trường `ZALO_APP_SECRET`; không ghi vào repo, log hay response.
- Không log access token, `appsecret_proof`, tên hay ảnh đại diện. Chỉ xin `fields=id`.
- Mọi lời gọi `zmp-sdk` nằm trong `src/zalo/` của Mini App spike (theo AD-24).
- Lời gọi ra Graph có timeout kết nối 5 s, đọc 10 s.
- Kết quả ghi tiếng Việt, mỗi điểm S0, S3, S4, S5 có trạng thái `Đạt` / `Không đạt` / `Chưa chạy` kèm bằng chứng.

**Never:**
- Không tạo `apps/api` hay `apps/mini-app` thật (thuộc Story 0.4 và 0.13); không thêm Spring, Maven hay thư viện JSON cho backend spike.
- Không dùng `getUserID` hay nhận `id` do client gửi.
- Không deploy Mini App trong spike trừ khi `zmp start -D` không chạy được (quota 300 lượt/tháng).
- Không làm S1, S2, S6 đến S10 (Story 0.2, 0.3).

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Ping | `GET /spike/ping` từ webview | JSON có `origin`, `host`, `forwardedProto` mà backend nhận | N/A |
| Preflight | `OPTIONS` có header `Origin` | 204, phản chiếu đúng `Origin` đó, cho phép `Content-Type` | N/A |
| Đổi token | `POST /spike/zalo/me` `{"accessToken":"…"}` | JSON có `origin` và ba kết quả: `header-proof`, `no-proof`, `query-proof`, mỗi cái gồm mã HTTP và thân trả về của Graph | Lỗi mạng hay timeout ghi vào kết quả của biến thể đó, không làm hỏng hai biến thể còn lại |
| Thiếu token | thân rỗng hoặc không có `accessToken` | 400 `{"error":"MISSING_TOKEN"}` | Không gọi Graph |
| Thiếu secret | khởi động không có `ZALO_APP_SECRET` | Thoát mã 1, in tên biến còn thiếu | N/A |

</frozen-after-approval>

## Code Map

- `spikes/` -- thư mục mới, ngoài `apps/` và ngoài lệnh đồng bộ sang `main` trong `README.md`; chỉ sống trên `develop`.
- `_bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md` -- bảng S0 đến S10 (dòng ~753), AD-6 (dòng 131), AD-24 (dòng 348). Không sửa ở story này.
- `.gitignore` -- đã bỏ qua `.env` và `.env.*`; file mẫu biến môi trường phải tên `env.example`.
- Công cụ máy dev: JDK 21 (kiến trúc ghim 25; chạy file nguồn đơn được trên cả hai), Node 26, pnpm 10, ngrok 3.35; chưa cài `zmp-cli`.
- Tài liệu Zalo (cập nhật 9/11/2026): `GET https://graph.zalo.me/v2.0/me?fields=id`, header `access_token` và `appsecret_proof` = HMAC-SHA256 hex, khóa là App Secret, dữ liệu là access token; bắt buộc từ 01/01/2024. `import { getAccessToken } from "zmp-sdk"` trả `Promise<string>`, không cần hỏi quyền từ SDK 2.35. CORS mẫu cho `https://h5.zdn.vn`. Chạy trên máy thật: `zmp start -D` rồi quét QR bằng Zalo.

## Tasks & Acceptance

**Execution:**
- [x] `spikes/zalo-login/backend/ZaloLoginSpike.java` -- server `com.sun.net.httpserver` + `java.net.http`, cổng từ `PORT` (mặc định 8080), ba route theo bảng I/O; CORS phản chiếu mọi `Origin` và log origin; hàm `appsecretProof(token, secret)`; cờ `--selftest` kiểm hàm proof bằng vector HMAC-SHA256 chuẩn rồi thoát -- một file, không phụ thuộc, chạy bằng `java ZaloLoginSpike.java`.
- [x] `spikes/zalo-login/mini-app/` -- `package.json` (React 18.2, Vite 5.4, `zmp-sdk` 2.53, `zmp-vite-plugin`), `pnpm-lock.yaml`, `vite.config.mjs`, `app-config.json` ở gốc, `index.html`, `src/zalo/auth.js` (bọc `getAccessToken`), `src/main.jsx` (nút Ping, nút Đăng nhập, in JSON trả về), `env.example` với `VITE_API_BASE` -- một màn hình, đủ để thu bằng chứng.
- [x] `spikes/zalo-login/README.md` -- runbook: tạo Zalo App ở developers.zalo.me (lấy App Secret), tạo Mini App ở mini.zalo.me/developers (lấy Mini App ID), thêm tài khoản Developer; ghi chỗ điền người đứng tên (M6); cài `zmp-cli`; chạy backend, `ngrok http 8080`, thử gọi thẳng IP LAN rồi qua ngrok (S3), `zmp start -D`, chụp gì làm bằng chứng cho từng điểm, cảnh báo quota deploy.
- [x] `spikes/zalo-login/KET-QUA.md` -- bảng S0, S3, S4, S5: trạng thái, bằng chứng, phương án chọn; ghi ngày chạy, phiên bản `zmp-sdk`, máy điện thoại; nêu quy tắc S0 không đạt thì dừng story phụ thuộc đăng nhập Zalo và đưa FR-1 về nhóm.

**Acceptance Criteria:**
- Given backend chạy với `ZALO_APP_SECRET` và một access token thật, when gọi `POST /spike/zalo/me`, then response cho biết biến thể nào nhận được `id` và biến thể nào bị từ chối, đủ để kết luận S0 và S4.
- Given Mini App spike mở trên điện thoại qua `zmp start -D`, when bấm Ping, then màn hình hiện origin mà backend nhận, đủ để kết luận S3 và S5.
- Given spike đã chạy, when nhóm đọc `KET-QUA.md`, then mỗi điểm S0, S3, S4, S5 có trạng thái và bằng chứng.

## Implementation Notes

## Spec Change Log

## Review Triage Log

Vòng 1 (22/11/2026), ba lớp: blind-hunter (BH), edge-case-hunter (EC), verification-gap (VG).

| # | Lớp | Phát hiện | Kết luận | Bằng chứng | Xử lý |
|---|-----|-----------|----------|------------|-------|
| 1 | EC, BH | `HttpServer` không có executor, xử lý tuần tự; POST chờ Graph ~10 s chặn Ping | low | Không gọi `setExecutor` thì dùng một luồng dispatcher; sửa một dòng | patch |
| 2 | BH | README coi `453` là "proof sai" mà chưa quan sát hay dẫn nguồn | low | Chỉ thấy `452` khi chạy token giả; S4 dựa vào đọc mã lỗi | patch |
| 3 | BH | Nút Đăng nhập không cho biết lỗi ở bước SDK hay backend | low | `getAccessToken` trả rỗng thì backend trả `MISSING_TOKEN`, dễ đọc nhầm; ghi cách đọc vào README | patch |
| 4 | BH | `KET-QUA.md` thiếu Zalo App ID để đối chiếu secret với app cấp token | low | Bảng chỉ có Mini App ID; thêm một dòng | patch |
| 5 | EC, BH | Handler ném lỗi trước `send` thì client nhận phản hồi rỗng | low | Chỉ xảy ra với token có ký tự điều khiển hoặc client ngắt; token thật từ SDK không có; sửa cần thêm nhánh | reject |
| 6 | EC | Token có ký tự điều khiển làm `header()` ném lỗi | low | Cùng điều kiện với #5; token SDK không chứa | reject |
| 7 | EC | `PORT` không phải số thì văng stack trace | false | Lỗi to, rõ khi cấu hình sai là hành vi đúng | reject |
| 8 | EC | Secret dán có khoảng trắng thừa làm proof sai | low | Có thể gặp nhưng sửa là thêm guard, chưa thấy xảy ra | reject |
| 9 | EC | Thân request không giới hạn khi mở qua ngrok | low | URL ngrok ngẫu nhiên, sống ngắn, spike vứt đi | reject |
| 10 | EC, BH | `VITE_API_BASE` rỗng vẫn gọi fetch | low | Màn hình đã in "(chưa đặt VITE_API_BASE)"; sửa cần guard | reject |
| 11 | EC | `VITE_API_BASE` có `/` cuối gây 404 | low | `env.example` đã ghi "không có dấu / ở cuối" | reject |
| 12 | EC | fetch không có timeout, UI treo "Đang gọi..." | low | Mixed content, tunnel tắt đều lỗi nhanh; sửa cần thêm tham số | reject |
| 13 | EC, BH | sprint-status `in-progress` lệch spec `in-review` | false | Trạng thái tạm; step-05 đồng bộ sprint-status sang `review` | reject |
| 14 | BH | Khối frozen bị sửa mà Spec Change Log trống | false | Dòng M6 do người dùng thêm (khoảng trống trước khi build); sửa là sửa spec | reject |
| 15 | BH | Implementation Notes trống | reject | Sửa là sửa spec của build này | reject |
| 16 | BH | Không có bằng chứng đã chạy Verification | false | Đã chạy selftest, thiếu secret, `pnpm install && pnpm build`, curl OPTIONS/POST/ping, token giả; kết quả đưa người dùng | reject |
| 17 | BH, VG | Diff không chứa `pnpm-lock.yaml` nên không kiểm được `zmp-sdk` 2.53.4 | false | Lockfile có `zmp-sdk@2.53.4` (dòng 712); chỉ bỏ khỏi diff review vì kích thước | reject |
| 18 | BH | S0 chạy bằng `zmp start -D` có thể không phải "bản Development" | false | Code Map chọn `zmp start -D`; `KET-QUA.md` có dòng "Cách mở Mini App" để ghi | reject |
| 19 | BH | Mini App ID lặp ở bốn nơi | low | Spike vứt đi; ID đổi thì sửa tay | reject |
| 20 | VG | Không có kiểm tra nhãn S4 khớp vị trí proof (header/không/query) | VG lọc sẵn | Code hiện đúng; kiểm cần tách hàm dựng request | defer |
| 21 | VG | Không có kiểm tra cô lập lỗi từng biến thể | VG lọc sẵn | Chạy tay với proxy hỏng: cả ba trả `error: ConnectException`, response 200; chưa có ca một biến thể lỗi | defer |

## Design Notes

Ba biến thể ở `/spike/zalo/me` để S4 có câu trả lời bằng thực nghiệm, không chỉ dựa vào tài liệu: proof ở header (theo tài liệu), không có proof (kiểm "bắt buộc"), proof ở query (kiểm "header hay tham số"). CORS phản chiếu mọi origin chỉ vì spike cần biết origin thật; bản chính thức dùng danh sách cố định (AD-24 quy tắc 3).

## Verification

**Commands:**
- `java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest` -- expected: in `selftest ok`, mã thoát 0.
- `cd spikes/zalo-login/mini-app && pnpm install && pnpm build` -- expected: build thành công.
- Chạy backend với secret giả, `curl -i -X OPTIONS -H 'Origin: https://h5.zdn.vn' localhost:8080/spike/zalo/me` và `curl -X POST localhost:8080/spike/zalo/me -d '{}'` -- expected: 204 phản chiếu origin; 400 `MISSING_TOKEN`.

**Manual checks (if no CLI):**
- Trên điện thoại thật: Ping và Đăng nhập trả JSON; điền `KET-QUA.md`.
