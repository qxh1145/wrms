# Epic 0 Context: Nền tảng và khung hệ thống

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Dựng khung WRMS chạy end-to-end trên `demo`: ba client (Zalo Mini App cho Người dân, Flutter cho Cán bộ phòng ban, web cho Cán bộ phường/Lãnh đạo/Admin) mở được và gọi backend qua hợp đồng API sinh tự động; spike Zalo đã trả lời; khung `core/`, `jobs/`, hợp đồng AI, CI, triển khai và sao lưu sẵn sàng. Epic kỹ thuật, không phủ FR — để năm người làm 12 epic còn lại song song trên cùng khung. Spike đăng nhập Zalo đi trước mọi việc; không đạt thì không có phương án dự phòng cho đăng nhập Người dân.

## Stories

- Story 0.1: Kiểm chứng đăng nhập Zalo trên bản Development
- Story 0.2: Kiểm chứng ảnh, số điện thoại, vị trí và EXIF trong Mini App
- Story 0.3: Kiểm chứng bản đồ, workspace và bản nháp trong Mini App
- Story 0.4: Khung backend chạy được với PostgreSQL
- Story 0.5: Test kiến trúc và CI của backend
- Story 0.6: Hợp đồng API sinh từ backend cho ba client
- Story 0.7: Phiên phía server, guard theo tiền tố và phạm vi dòng
- Story 0.8: Khung `core/lifecycle`, lịch sử và idempotency
- Story 0.9: Cấu hình, dữ liệu mặc định, lịch làm việc và file ranh giới
- Story 0.10: Tải ảnh lên và tải ảnh xuống có chữ ký
- Story 0.11: Khung thông báo, tác vụ nền và đẩy FCM
- Story 0.12: Vỏ web cho Cán bộ phường, Lãnh đạo và Admin
- Story 0.13: Vỏ Zalo Mini App cho Người dân
- Story 0.14: Vỏ app mobile Flutter cho Cán bộ phòng ban
- Story 0.15: Khung AI Module và hợp đồng giữa backend với AI
- Story 0.16: Môi trường demo, triển khai và sao lưu
- Story 0.17: Dữ liệu mẫu và tài khoản đóng vai cho buổi bảo vệ

## Requirements & Constraints

- **Sprint đầu (R1):** khóa dòng; chỉ mục duy nhất một phần (Flyway); GET ghi DB bị từ chối; ArchUnit; sinh `openapi.json` + `api-client` kèm so tên trường JSON thật; mã hóa lại ảnh xoay / mất metadata; gửi thử một FCM.
- **Spike Zalo:** ghi đạt/không đạt + bằng chứng + phương án cho đăng nhập/`appsecret_proof`, cách máy gọi backend, CORS/origin, tải ảnh, SĐT/vị trí, EXIF, Maps + giới hạn gói 10 MB/file 3 MB, `zmp-cli` trong pnpm, bản nháp qua restart. Đăng nhập fail → dừng story phụ thuộc.
- **Phân quyền / bảo mật:** kiểm vai trò mọi API; Lãnh đạo chỉ GET/HEAD; ngoài phạm vi → 404. HTTPS; ảnh chỉ URL có chữ ký; phiên web 8 giờ idle; khóa 15 phút sau 5 lần sai; secret ngoài repo.
- **AI / quy mô / vận hành:** không gửi ảnh/vị trí/mô tả ra AI API ngoài; AI/DB/kho ảnh chỉ mạng nội bộ. ~100 phản ánh/tháng, đỉnh 50/ngày, 20 cán bộ; một máy chủ. UI tiếng Việt; web Chrome/Edge từ 1366 px; mobile Android APK, không store; nén ảnh ≤ 2 MB. Sao lưu hằng ngày, mã hóa, ngoài máy chủ, 14 ngày + thử khôi phục. Log JSON có request id, không PII.

## Technical Decisions

- **Stack:** Java 25 / Boot 4.1 / Maven / JPA / PostgreSQL 18 / Flyway; web React 19.3 + Vite 8 + Ant Design 6 + TanStack Query; Mini App React 18.2 + Vite 5.4 + zmp-cli/zmp-ui; Flutter 3.50 + dio + Riverpod; Python 3.14 + FastAPI; Caddy + Compose. Giữ Boot 4.1 suốt v1.
- **Cấu trúc:** `core/` (db, lifecycle, routing, history, notification, auth, scope, settings, storage, idempotency, calendar, error), `modules/`, `jobs/`, `integrations/`. Module không import module; `core` không import `modules`/`integrations`. `core/routing` trống ở epic này.
- **Ghi dữ liệu:** một use case một TX; `@Transactional` chỉ ở use case; hàm ghi `core` = `MANDATORY`; không gọi ngoài khi giữ khóa Nhóm. Mỗi bảng một nơi ghi + một `@Entity`; nơi khác đọc `JdbcClient`. Migration `V<yyyyMMddHHmm>__…`, `out-of-order`; seed không qua Flyway. Thời gian: `Instant` UTC; calendar dùng `Asia/Ho_Chi_Minh`.
- **API:** `/api/v1` + đúng một tiền tố; guard mặc định từ chối. DTO theo tiền tố; lệnh đổi trạng thái `POST …/:id/động-từ`; danh sách `PageResult`. Trừ `/files`/`/health`: bắt buộc `X-Client` + `X-App-Version`. Chỉ `ApiError` (code, message tiếng Việt, fields).
- **Phiên / lifecycle / idempotency:** opaque token (DB lưu băm). Web: cookie HttpOnly/Secure/SameSite=Strict + `X-Client`. Mini App/mobile: Bearer. Vai trò↔client cố định; sai → `WRONG_PLATFORM`. Lifecycle: `lockGroups` → lệnh → `settleGroup` (khung) + `history_event` chỉ-thêm. Lệnh gửi lại: `Idempotency-Key` do client sinh.
- **Ảnh / jobs / cấu hình:** `POST /uploads` + `GET /files/:id` (HMAC, hạn ngắn); client tự viết `uploadImage`. Notification = dòng DB không câu chữ; jobs quét với `pg_try_advisory_xact_lock`. Setting/`config/seed` cho giá trị chờ phường; `boundary.geojson` ba vùng Hòa Xuân/Châu/Phước.
- **Hợp đồng / CI / deploy:** `openapi.json` sinh + commit; orval → TS; `dart-dio` → mobile; AI fixture chặt hai phía. CI: backend/ArchUnit/migration/openapi/clients, lint web & Mini App, flutter analyze/test, boundary, kích thước Mini App; không auto-deploy Mini App. Một máy Compose — Caddy chỉ 443; `ai`/Postgres/kho ảnh nội bộ; CORS chỉ origin Mini App. `local` + `demo`; `pilot` ngoài v1.

## UX & Interaction Patterns

- **Chung:** hướng B “Giấy kem”, chỉ light mode; tiếng Việt có dấu; không xưng hô/chào tên/dấu chấm than/emoji. Hiện nguyên `message` backend. Mục Giới thiệu đọc `sourceUrl` + `commit` từ `/config` (AGPL).
- **Web:** Ant Design 6 theo token spine; sider + header, chỗ thông báo và dải Cảnh báo đỏ; route theo vai trò; 1366 → 320 px; màn Cán bộ phường dùng được trên điện thoại. 401 → đăng nhập; `ApiError` chung.
- **Mini App:** zmp-ui 1.11; không màn đăng nhập — 401 → đăng nhập lại ngầm; hàng đợi gửi lại + bản nháp theo spike.
- **Mobile:** Material 3 + token Giấy kem; 360/320 dp; 426 → màn chặn cập nhật; enum lạ → `UNKNOWN`; secure storage; dedupe push theo id.

## Cross-Story Dependencies

- Làm theo số story; **0.1 trước mọi việc**. 0.4 cần chốt Maven/JPA và tên gói gốc Java.
- Backend: 0.4→0.5→0.6; 0.7←0.4; 0.8←0.4+0.7; 0.9←0.5+0.7+0.8; 0.10←0.7+0.9; 0.11←0.9+0.10; 0.15←0.4.
- Vỏ: 0.12←0.6+0.7+0.9; 0.13←spike 0.1–0.3 + 0.6+0.7+0.9; 0.14←0.6+0.7+0.9. Kiểm bằng `POST /auth/dev-session` (chỉ `local`, không vào openapi).
- 0.16←CORS 0.1 + 0.4 + 0.12–0.15. **0.17 đợt cuối** sau Epic 1–12; seed qua use case.
- Epic sau: đăng nhập thật (1), model AI (3), `settleGroup` (7–8), câu chữ thông báo (9), jobs nghiệp vụ (11), `core/routing` (12). Lệnh lifecycle gửi PR cho chủ `core/lifecycle`.
- Còn mở: chủ `core/`/`jobs`/vỏ (M2); VPS/tên miền/nơi backup (M3); tên bảng `user`; quy ước UseCase; `applicationId` Android; cách kiểm vỏ trên máy thật nếu S3 chỉ tới `demo`.
