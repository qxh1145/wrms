# HANDOFF — Dự án WRMS (DATN) — 23/11/2026

Tài liệu bàn giao để một tài khoản Claude khác (Claude Code) tiếp quản dự án mà không phải đọc lại lịch sử chat. Đọc hết file này trước khi làm gì. Mọi đường dẫn tính từ gốc repo.

---

## 0. TL;DR

- **Dự án:** WRMS — Hệ thống tiếp nhận, phân công và xử lý phản ánh hiện trường về môi trường sống tại phường Hòa Xuân (Đà Nẵng). Đồ án tốt nghiệp SEP490 (FPT), nhóm 5 sinh viên, kỳ 01/01/2027 đến 30/04/2027. Có ý định pilot thật với UBND phường.
- **Repo:** `github.com/qxh1145/wrms` (PRIVATE). Local: `/Users/quan/HocTap/FPT/DATN`.
- **Phương pháp:** BMad Method v6.12.4 (module `core` + `bmm`), đã cài sẵn trong repo, có skill cho Claude Code / Codex / Antigravity.
- **Ngôn ngữ:** giao tiếp và tài liệu bằng **tiếng Việt**. Chủ dự án thích câu trả lời **ngắn**.
- **Trạng thái:** planning xong (brief, PRD, kiến trúc, UX 3 bề mặt, 13 epic / 146 story, sprint status). **Sprint 1 bắt đầu 23/11/2026 → 06/12/2026.** Story 0.1, 0.2 done; 0.3 ở `review`; 0.4 trở đi backlog. Chưa có code sản phẩm, chỉ có spike Zalo trong `spikes/zalo-login/`.
- **Nhánh hiện tại:** `docs/correct-course-2026-11-22` (đã push, đồng bộ origin, **chưa mở PR** vào `develop`). Chứa: correct-course 22/11 + 3 commit UX spine (Mini App, Web, Mobile).
- **Chưa commit trong cây làm việc:** một dòng mới ở `architecture/architecture-DATN-2026-11-11/.memlog.md`: "(event) Khởi động cập nhật architecture spine qua Coaching path: giải quyết các điểm mở kiến trúc từ ba bề mặt UX (đặc biệt MB1-MB5, MB24 của Flutter Mobile)". Một phiên `bmad-architecture` (update) vừa bắt đầu rồi bị ngắt; spine chưa đổi. Đây là việc đang dở: chạy lại `bmad-architecture` ở chế độ update để đóng MB1–MB5, MB24.
- **Việc kế tiếp hợp lý:** (1) mở PR `docs/correct-course-2026-11-22` → `develop`; (2) đóng Story 0.3; (3) chốt M2–M6, M16 trước khi viết Story 0.4 (khung backend).

---

## 1. Sản phẩm

### 1.1 Bài toán
Người dân phản ánh vấn đề môi trường (rác, thoát nước, …) bằng ảnh + vị trí. UBND phường duyệt, gom nhóm phản ánh trùng, phân luồng cho đơn vị xử lý, giao nhiệm vụ cho cán bộ phòng ban, nghiệm thu bằng ảnh trước/sau, báo kết quả cho người dân. AI hỗ trợ sàng lọc ảnh, gom nhóm, gợi ý mức ưu tiên, gắn nhãn nguy hại.

### 1.2 Vai trò và bề mặt

| Vai trò (thuật ngữ PRD §4) | Mã vai trò | Bề mặt |
| --- | --- | --- |
| Người dân (Resident) | `RESIDENT` | **Zalo Mini App** (React 18.2 + zmp-ui 1.11) |
| Cán bộ phòng ban (Task Assignee) | `TASK_ASSIGNEE` | **App Flutter** (Android trước, cài APK, không lên store) |
| Cán bộ phường / Cán bộ phụ trách (Ward Officer) | `WARD_OFFICER` | **Web** (React 19 + Ant Design 6, từ 1366px) |
| Lãnh đạo phường (Ward Leader, chỉ xem) | `WARD_LEADER` | Web |
| Admin (duyệt + quản trị; quyền ghi nghiệp vụ dừng ở lúc chuyển) | `ADMIN` | Web |
| AI Module, Notification Service, Map Service, System Timer | — | Actor phụ |

Vai trò gắn cố định với client; sai client → lỗi `WRONG_PLATFORM`.

### 1.3 12 nhóm nghiệp vụ = Epic 1–12 (Epic 0 là kỹ thuật)

| Epic | Nhóm | Người sở hữu (theo addendum PRD) |
| --- | --- | --- |
| 0 | Nền tảng và khung hệ thống (kỹ thuật, không FR) | chưa chốt (M2) |
| 1 | Tài khoản, danh mục, Đơn vị xử lý (FR-1..5) | B |
| 2 | Gửi phản ánh (FR-6..8) | A |
| 3 | Phân tích tự động / AI (FR-9..12, 50, 60) | D |
| 4 | Duyệt và tiếp nhận (FR-13..18) | Leader (trưởng nhóm SV) |
| 5 | Xử lý của cán bộ phường (FR-19..22) | Leader |
| 6 | Phân công nhiệm vụ (FR-23..25, 43) | C |
| 7 | Nhận/từ chối nhiệm vụ (FR-26..28, 42) | C |
| 8 | Nghiệm thu (FR-29, 30) | Leader |
| 9 | Theo dõi và thông báo (FR-31..35, 44, 45, 61, 62) | A |
| 10 | Bản đồ và thống kê (FR-36..38) | D |
| 11 | Tác vụ tự động theo thời gian (FR-39..41, 63) | C |
| 12 | Phân luồng, ngoài thẩm quyền, chất thải nguy hại (FR-51..53, 55..59) | B (đề xuất) |

"Leader" ở bảng là trưởng nhóm sinh viên, KHÁC "Lãnh đạo phường" (Ward Leader). A, B, C, D là 4 thành viên còn lại (tên thật không ghi trong repo).

FR-46..49, FR-54 đã bỏ (29/10). FR mới lấy số tiếp theo (hiện tới FR-63). ID không đổi, không dùng lại.

### 1.4 Thứ tự làm (6 đợt, `epics.md` mục "Thứ tự làm và phụ thuộc")
1. Epic 0 (chốt M1–M6 trước; S0 trước mọi việc)
2. Epic 1, 2
3. Epic 3, 4; Story 9.1–9.3
4. Epic 5, 6; Story 12.1–12.7
5. Epic 7, 8, 11; Story 12.8 + phần nguy hại Epic 12; Story 9.4
6. Phần còn lại Epic 9; Epic 10

Có 20 story cần epic số lớn hơn — bảng ngay dưới mục đó trong `epics.md`.

---

## 2. Bản đồ tài liệu (đọc theo thứ tự này)

Tất cả trong `_bmad-output/planning-artifacts/` trừ khi ghi khác.

| # | File | Vai trò | Ghi chú |
| --- | --- | --- | --- |
| 1 | `prds/prd-DATN-2026-10-23/prd.md` (~200 KB) | PRD, `status: final`, cập nhật 22/11 | §4 thuật ngữ **bắt buộc**; §14 câu hỏi mở; §14.1 đã chốt; §15 giả định |
| 2 | `chot-2026-10-29.md` | **Sổ quyết định của nhóm** (mục 1–11, quyết định đánh số tới 45) | Quyết định mới ghi đây trước rồi mới vào PRD |
| 3 | `prds/prd-DATN-2026-10-23/addendum.md` | Chia việc theo người, hướng AI, kế hoạch dữ liệu | |
| 4 | `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md` (~120 KB) | Kiến trúc, `status: final` (22/11) | AD-1..AD-27, Stack, Structural Seed, Điểm còn mở M1–M16, Rủi ro |
| 5 | `epics.md` (~580 KB, tiếng Việt, `status: final`) | 13 epic (0–12), 146 story | **Nguồn duy nhất** cho story. KHÔNG dùng `translations/epics.en.md` làm `--epic-file` (bản dịch, sẽ nhân đôi story) |
| 6 | `ux-designs/ux-DATN-2026-11-22/DESIGN.md` + `EXPERIENCE.md` | UX spine, `status: final` (23/11), 3 bề mặt | `.memlog.md` cùng thư mục là log quyết định chuẩn |
| 7 | `sprint-change-proposal-2026-11-22.md` | Correct-course 22/11 (11 đề xuất, đã áp) | |
| 8 | `../implementation-artifacts/sprint-status.yaml` | Trạng thái sprint | `tracking_system: file-system` |
| 9 | `../implementation-artifacts/epic-0-context.md` | Bản nén mọi ràng buộc cho Epic 0 | **Đọc trước khi build bất kỳ story 0.x** |
| 10 | `../implementation-artifacts/spec-0-{1,2,3}-*.md` | Spec 3 spike đã làm | |
| 11 | `../implementation-artifacts/deferred-work.md` | Việc hoãn lại từ review | |
| 12 | `spikes/zalo-login/KET-QUA.md` + `README.md` (gốc repo) | Kết quả spike Zalo S0–S10, cách chạy | |
| 13 | `briefs/brief-DATN-2026-10-23/` | Brief gốc + addendum + đơn đăng ký đề tài | Ít cần |
| 14 | `research/domain-phong-ban-ubnd-phuong-hoa-xuan-2026-10-29/research.md` | Phòng ban cấp phường (NĐ 150/2025) | |
| 15 | `de-xuat-phan-luong-2026-10-29.md` | Bảng phân luồng mặc định | |
| 16 | `gioi-thieu-he-thong.md`, `cau-hoi-gap-can-bo-phuong*.md`, `report1-section6.md` | Tài liệu cho phường / báo cáo 1 | |
| 17 | `HUONG-DAN-BMAD.md` (gốc repo) | Hướng dẫn BMad cho thành viên | Mục 5 "dự án đang ở đâu" đã cũ (11/11) |

Tài liệu lớn: đọc theo mục (grep heading `^#`), đừng đọc nguyên file.

Doc ngoài repo: **"WRMS – Tóm tắt nghiệp vụ"** (Claude Docs, rev 62, 23/10) https://claude.ai/artifact/TCo4PkJ8LG8kGYh2rBBog2 — chia sẻ "anyone with the link". Đã cũ, PRD thay thế; chỉ tham khảo lịch sử (11 nhóm nghiệp vụ, 16 điểm chốt 22–23/10).

---

## 3. Quyết định kỹ thuật cốt lõi (tóm từ ARCHITECTURE-SPINE + epic-0-context)

**Stack ghim:** Java 25, Spring Boot 4.1 (ở lại 4.1 suốt v1), Maven, Spring Data JPA, PostgreSQL 18, Flyway 12, springdoc 3.2, Testcontainers, ArchUnit · Web: React 19.3 + Vite 8 + React Router 8 + Ant Design 6 + TanStack Query 5 · Mini App: React 18.2 + Vite 5.4 + zmp-cli 4 + zmp-ui 1.11 · Flutter 3.50, dio, Riverpod, flutter_secure_storage, firebase_messaging · AI: Python 3.14 + FastAPI + Pydantic 2 (CLIP `openai/clip-vit-base-patch32` sàng lọc + nhãn ảnh; YOLOv8n nhận diện rác) · Caddy + Docker Compose, một máy chủ.

**Kiến trúc:** monolith mô-đun. `core/` (db, lifecycle, routing, history, notification, auth, scope, settings, storage, idempotency, calendar, error), `modules/`, `jobs/`, `integrations/` (zalo, ai, push, map). Module không import module khác; `core` không import `modules`/`integrations`.

Quy tắc bắt buộc (vi phạm = sai):
- Một use case một giao dịch; `@Transactional` chỉ ở use case; hàm ghi của `core` dùng `MANDATORY`. Mỗi bảng đúng một nơi ghi + một `@Entity`; nơi khác đọc bằng `JdbcClient`. **Cấm** `REQUIRES_NEW`, `noRollbackFor`, Spring events, `@Async`, `@SoftDelete`, `@Where`, `@Filter`, `@Version`, `cascade = REMOVE`, `orphanRemoval`. `open-in-view` tắt; Hibernate chỉ validate.
- Thời gian: `Instant` / `LocalDate`; **cấm** `LocalDateTime`, `Date`, `OffsetDateTime`. JVM + DB chạy UTC; `Asia/Ho_Chi_Minh` chỉ trong `core/calendar`.
- Migration `V<yyyyMMddHHmm>__mo_ta.sql`, out-of-order, không sửa sau khi merge; enum là `text` + `CHECK`; seed không qua Flyway.
- API dưới `/api/v1`, mỗi route thuộc đúng một tiền tố (`/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me`, `/config`, `/uploads`, `/files`, `/health`); guard mặc định từ chối. Lệnh = `POST /tiền-tố/tài-nguyên/:id/động-từ`. `PageResult` (page từ 1). Id UUID. Header `X-Client`, `X-App-Version`.
- Lỗi chỉ qua `core/error` → `ApiError {code, message (tiếng Việt), fields}`. Mã: 400/401/403/404/409 (`INVALID_STATE`, `IDEMPOTENCY_KEY_REUSED`, `GROUP_MERGED`)/413/426 (`APP_VERSION_TOO_OLD`)/429. Dòng ngoài phạm vi → 404. Lãnh đạo chỉ GET/HEAD.
- Phiên: bảng `session`, token ngẫu nhiên, DB lưu băm; **không JWT, không HttpSession**. Web: cookie HttpOnly/Secure/SameSite=Strict + `X-Client`; Mini App + mobile: Bearer.
- `core/lifecycle` là nơi duy nhất ghi `report`, `report_group`, `task`, `task_member`, `merge_proposal`, `hazard_flag`, `hazard_source`. Lệnh `(actor, input)`: `lockGroups` (khóa bi quan, id tăng dần) … `settleGroup`. Lệnh lifecycle **không gọi** lệnh lifecycle khác (dùng bước nội bộ như `receiveStep`, AD-7 quy tắc 9). `history_event` chỉ-thêm, trigger chặn UPDATE/DELETE.
- Idempotency: header `Idempotency-Key`, `INSERT … ON CONFLICT DO NOTHING`.
- Ảnh: `POST /uploads` (kiểm nội dung, mã hóa lại bằng Thumbnailator, bỏ metadata) + `GET /files/:id` HMAC hạn ngắn. Rate limit Bucket4j.
- Thông báo: dòng DB (loại, id, tham số, người nhận; không câu chữ); FCM HTTP v1 là phụ, giữ token FCM ở v1. Tác vụ nền quét DB trong `jobs/` (`pg_try_advisory_xact_lock`, ghi `job_run`), không broker.
- Hợp đồng: `contracts/openapi.json` sinh bằng test và commit → `packages/api-client` (orval) cho web + Mini App; Dart `dart-dio` vào `apps/mobile/lib/api/generated`. Hợp đồng AI: Java ở `integrations/ai` + pydantic ở `services/ai`, test chung trên `contracts/ai-fixtures`.
- Ranh giới: `config/boundary.geojson`, 3 Khu vực `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`; gán bằng JTS.
- AI chạy nội bộ, **không gửi ảnh/vị trí/mô tả ra AI API ngoài**. Bản đồ: Google Maps Platform, geocode qua backend.
- Mọi lời gọi `zmp-sdk` nằm trong `apps/mini-app/src/zalo`. CI không tự deploy Mini App (hạn mức 300 lượt/tháng).
- Log JSON stdout, có request id, không ghi dữ liệu cá nhân.
- Môi trường `local`, `demo`; `pilot` ngoài v1. Sao lưu hằng ngày, mã hóa, ngoài máy chủ, giữ 14 ngày.

Ẩn dữ liệu phản ánh bị từ chối sau 90 ngày (không xóa cứng ngay); chi tiết ở PRD + AD-15.

---

## 4. UX (đã final 23/11)

Workspace: `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/`.

- Hướng hình ảnh "**Giấy kem**" tối giản, nhấn **cam đất `#B4481F`**, nền `#FFFCF5`, chữ `#271C14`. Nguyên tắc Apple HIG, không logo, chỉ light mode, câu chữ **không xưng hô**.
- **Mini App** (Người dân): final. Figma: "WRMS — Zalo Mini App Người dân" https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC (team "tran quan's team"), trang Foundations, Components (Variables + 32 component), "Mini App — 375", "Mini App — 320". Node-id map ở `.working/figma-*.json`.
- **Web** (Admin, Cán bộ phường, Lãnh đạo): subsection `### Web…` trong mọi mục; component `web-*`, Copy Deck `web.*`, Open Questions W1–W15. Ant Design 6, mật độ "B Thoáng" (body 16px, control 44px, radius 12). Ghi chú `.working/hig-web-notes.md`, `.working/antd6-notes.md`. **Chưa có Figma.**
- **Mobile Flutter** (Cán bộ phòng ban): subsection `### Mobile`; Material 3 theo token DESIGN.md, icon Lucide, component `mobile-*`, Copy Deck `mobile.*`, màn Mobile-1..14, Open Questions MB1–MB28. Mock HTML 360dp: `mockups/mobile-*.html` (4 màn). **Chưa có Figma.** **MB1–MB5 và MB24 chặn build** (chờ kiến trúc: hàng đợi tự gửi khi chạy nền, nháp báo nguy hại, ảnh thiếu GPS, hai kênh thông báo, gói Lucide, bản đọc trên máy). MB25–MB28 chờ kiến trúc/PRD.
- Báo cáo validate: `validation-report{,-web,-mobile}.{md,html}`.

---

## 5. Trạng thái thực thi

### 5.1 Sprint
- Sprint 1: 23/11 → 06/12/2026 (Jira "SCRUM Sprint 1", id 1).
- `sprint-status.yaml`: epic-0 `in-progress`; 0.1 `done`; 0.2 `done`; **0.3 `review`**; 0.4–0.17 backlog; epic 1–12 backlog.

### 5.2 Spike Zalo (`spikes/zalo-login/`) — Story 0.1–0.3
Cấu trúc: workspace pnpm; `mini-app/` (React, zmp-cli), `react19-probe/`, `backend/ZaloLoginSpike.java` (Java single-file, chạy `java …java`, có `--selftest`).

Kết quả chính (`KET-QUA.md`):
- **S0 Đạt**: `getAccessToken` → backend gọi `GET https://graph.zalo.me/v2.0/me?fields=id`. Phải kích hoạt Zalo App ở developers.zalo.me trước (lỗi "Zalo app has not been activated").
- **S3 Đạt** qua ngrok (header `ngrok-skip-browser-warning`). IP LAN chưa thử.
- **S4**: Graph **không bắt buộc** `appsecret_proof` với app này; vẫn gửi proof ở header (HMAC-SHA256 hex, khóa App Secret, dữ liệu access token).
- **S5**: origin webview thật `https://h5.zdn.vn` → danh sách CORS.
- **S1/S2/S10 (0.2)**: ảnh, SĐT, vị trí, EXIF. S2 (`getPhoneNumber`, `getLocation`) **chỉ đạt với tài khoản Developer**; xét duyệt quyền cho Người dân thật **chưa làm** (cần Mini App xác thực chủ sở hữu doanh nghiệp/hộ KD qua OA hoặc KYB; trang Quản lý xác thực đang "Chưa được xác thực"). Ảnh trong album có vị trí thì lấy được EXIF.
- **S6/S7/S8 (0.3)**: bản đồ Google Maps trong webview, workspace pnpm, bản nháp qua khởi động lại. Deploy Development `zdev-ccf1c455`.
- Kinh nghiệm: `zmp start -D` trên iPhone 13/iOS 18.7 kẹt → dùng `zmp deploy -p -m "<mô tả>"` (tốn quota 300/tháng; đã dùng ít nhất 3). Bản deploy đóng cứng `VITE_API_BASE`. zmp-cli 4.x cần `zmp-cli.json`. Cổng 8080 trên macOS có thể bị app khác giữ (`lsof -nP -iTCP:8080 -sTCP:LISTEN`).

ID: Mini App `2834270151776967659`, Zalo App `3500279034128203381`. Người đứng tên Zalo App/Mini App (M6): Trần Anh Quân. zmp-sdk 2.53.4, zmp-cli 4.0.7.

### 5.3 Việc hoãn (`deferred-work.md`)
Selftest S4 kiểm proof đúng chỗ; biến thể Graph lỗi mạng; `maskInfo` che SĐT/tọa độ chưa chắc; dạng phản hồi `/spike/upload-zalo` chưa tự kiểm; **story riêng xin Zalo duyệt quyền `getPhoneNumber`/`getLocation`**; S7 chưa thử gói `workspace:*` anh em khi `zmp build/deploy`; phương án dự phòng Leaflet chưa có nguồn tile (OSM công khai không cho app chính thức).

---

## 6. Điểm còn mở (chặn hoặc sắp chặn)

| Mã | Nội dung | Chặn gì |
| --- | --- | --- |
| M1 | Maven + Spring Data JPA (giả định) và **tên gói gốc Java** | Story 0.4 |
| M2 | Ai sở hữu `core/` (giả định: trưởng nhóm sở hữu `core/lifecycle`), `jobs/`, vỏ từng client | Epic 0 |
| M3 | Máy chủ ở đâu, cấu hình, tên miền, ai giữ khóa sao lưu | 0.16 |
| M4 | Tài khoản thanh toán Google Maps; điều khoản lưu địa chỉ geocode. **Chủ dự án chưa setup được billing** | S6, bản đồ |
| M5 | Công bố mã theo AGPL-3.0 hay mua license Ultralytics (YOLOv8n) | Epic 3 |
| M6 | Firebase, Google Cloud, Zalo App đứng tên ai | 0.11, 0.16 |
| M9–M12 | Đồng ý FR-8 về bản sao lưu; NFR-2 AI trên CPU; URL ký; tách quyền Admin | Không chặn ngay |
| M16 | 3 giả định 22/11 chờ nhóm xác nhận (route lệnh dùng chung ở `modules/intake`/`modules/hazard`; Cán bộ phường không đổi Phản ánh đại diện; `settleGroup` chèn thông báo …) | Epic 4, 12 |
| Q42 | Chủ PRD xác nhận quyết định 42 (Admin quyết định Ảnh bị gắn cờ cả khi Nhóm đã chuyển) | Story 4.10 |
| Zalo | Xét duyệt quyền SĐT/vị trí cho Người dân thật; xác thực chủ sở hữu Mini App | FR-1 thật, `SELF_ENTRY` là dự phòng (quyết định 44) |
| UX | MB1–MB5, MB24 (mobile), W1–W15 (web) | Build Epic 7/8, web |

`epics.md` từng có 72 dòng "Cần chốt" (đã giảm sau correct-course 22/11) — mỗi dòng ghi cách story đang hiểu.

Quyết định 41–45 (22/11) **chỉ do một thành viên chốt**, chưa qua cả nhóm hay GVHD.

---

## 7. Git và quy trình

- `main`: **chỉ code dự án** (commit `b500d67 chore: keep only project code on main`). Không merge `develop` vào `main`; sync bằng `git checkout develop -- apps services packages contracts config deploy README.md .gitignore` (xem README).
- `develop`: code + tài liệu AI (`_bmad`, thư mục skill, `_bmad-output`, `HUONG-DAN-BMAD.md`). Làm việc trên branch tách từ `develop`; PR vào `develop` (PR #1–#3 đều merge vào `develop`).
- Đặt tên branch: `feat/0-1-zalo-login-spike`, `docs/correct-course-2026-11-22`, …
- Commit message kiểu conventional, tiếng Anh: `docs: …`, `chore: …`, `fix: …`, `feat: …`. **Không thêm Co-Authored-By / attribution** (settings của chủ dự án tắt).
- Chủ dự án từng muốn bảo vệ `main` trên GitHub (chưa rõ đã làm).
- Không commit `*.user.toml`, `.omc/`, `.env`, `.DS_Store`.
- Chỉ commit/push khi chủ dự án bảo.

### Quy ước tài liệu (bắt buộc)
- Sửa PRD qua skill `bmad-prd` (nói rõ "update" + đường dẫn), không sửa tay rồi quên ghi lại.
- `.memlog.md` chỉ ghi thêm bằng script, không sửa dòng cũ:
  `uv run _bmad/scripts/memlog.py append --workspace <thư mục workspace> --type decision --text "nội dung, kèm lý do"`
- Quyết định mới → `chot-2026-10-29.md` (hoặc file chốt mới theo ngày) trước, rồi mới vào PRD/kiến trúc/epics.
- Chỗ tự suy ra gắn `[ASSUMPTION: …]` và ghi vào sổ giả định (§15 PRD / bảng giả định spine).
- Dùng đúng thuật ngữ §4 PRD, kể cả trong code và story (Phản ánh, Nhóm phản ánh, Nhiệm vụ, Cán bộ phụ trách, Đơn vị xử lý, Lĩnh vực, Loại phản ánh, Mức gợi ý, Mức cuối, Cờ nguy hại, Cảnh báo đỏ, Khu vực…).
- Sửa `epics.md` thì sửa cùng nội dung ở `translations/epics.en.md`.
- Jira: story đổi nội dung thì cập nhật mô tả issue tương ứng.

---

## 8. Công cụ ngoài repo

| Hệ thống | Chi tiết | Cần làm ở tài khoản mới |
| --- | --- | --- |
| **Jira Cloud** | site `duynhatvo05.atlassian.net`, project `SCRUM` ("Hệ thống phản ánh, kiến nghị phường Hòa Xuân"), team-managed, board 1. Không có issue type Story → story đẩy lên dạng **Task** dưới **Epic**, summary `Story N.M: <tiêu đề>`, mô tả = thân story trong `epics.md`. Epic 0 = `SCRUM-11`; Story 0.1–0.15 = `SCRUM-12`..`SCRUM-26` (Story 0.8 = `SCRUM-19`). Story 0.16, 0.17 chưa thấy ghi trên Jira — kiểm lại | Bật connector **Atlassian** trên claude.ai (đăng nhập tài khoản có quyền vào site). Plugin `sales:atlassian` không dùng |
| **Figma** | file key `f7jpZyWzYK4uQsQOl19yYC`, team "tran quan's team" | Mời tài khoản mới vào team/file; bật Figma MCP |
| **GitHub** | `qxh1145/wrms` private | Thêm collaborator; `gh auth login` |
| **Zalo** | Mini App `2834270151776967659`; Zalo App `3500279034128203381`; trang vai trò https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/roles | Thêm tài khoản Zalo của người chạy thử làm Developer |
| **Google Cloud / Maps** | Chưa có billing | M4, M6 |
| **Firebase** | Chưa có | M6 |
| **Claude Docs** | "WRMS – Tóm tắt nghiệp vụ" (link mục 2) | Mở bằng link, không cần quyền |

### Secret (không có trong bộ bàn giao — xin chủ dự án qua kênh riêng)

| File (gitignored) | Khóa |
| --- | --- |
| `spikes/zalo-login/backend/.env` | `ZALO_APP_SECRET` (khuyên `export` ở terminal thay vì ghi file) |
| `spikes/zalo-login/mini-app/.env` | `APP_ID` (công khai, = Mini App ID), `VITE_API_BASE` (URL ngrok), `ZMP_TOKEN` (do `zmp login` tự ghi — mỗi người tự login, không chia sẻ) |
| `/.env`, `spikes/zalo-login/.env` | rỗng |
| Khóa Google Maps | Backend spike đọc `GOOGLE_MAPS_KEY` (route `/spike/maps-key`) |

---

## 9. Dựng môi trường trên máy mới

```bash
git clone https://github.com/qxh1145/wrms.git DATN && cd DATN
git switch develop          # hoặc nhánh đang làm: git switch docs/correct-course-2026-11-22
```

Cài: Git, `gh`, [uv](https://docs.astral.sh/uv/), Node 22 (chủ dự án dùng nvm v22.18.0), pnpm, JDK 21+ (spike) / JDK 25 (backend thật), `npm i -g zmp-cli`, ngrok (đã `ngrok config add-authtoken`). Sau này: Flutter 3.50, Python 3.14, Docker.

Cấu hình BMad cá nhân (bị gitignore):

```bash
cat > _bmad/custom/config.user.toml <<'EOF'
[core]
user_name = "quan"
communication_language = "Vietnamese"
EOF
uv run _bmad/scripts/resolve_config.py --project-root .
```

Chạy spike: xem `spikes/zalo-login/README.md` mục 2–8. Kiểm nhanh không cần điện thoại:

```bash
java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest   # selftest ok
cd spikes/zalo-login && pnpm install --frozen-lockfile && pnpm -r build
```

Nạp bộ nhớ Claude: `bash handoff/install-memory.sh` (xem `handoff/README.md`). Hoặc dán prompt trong `handoff/FIRST-PROMPT.md` để agent tự clone + nạp.

---

## 10. Cách làm việc với chủ dự án (rút từ các phiên trước)

- Tiếng Việt, câu ngắn, ít thuật ngữ tiếng Anh khi viết cho phường/cán bộ.
- Chạy BMad theo skill: `bmad-help` khi không rõ bước; `bmad-build` để làm story (đọc `epic-0-context.md` + spec); `bmad-code-review` sau khi xong; `bmad-correct-course` khi đổi hướng; `bmad-sprint-planning` để xem/validate sprint status.
- Story spike/build có vòng review nhiều lớp (blind hunter, edge case, verification gap) → triage bảng `patch/defer/reject` trong spec; việc `defer` ghi vào `deferred-work.md`.
- Story chỉ `done` khi đủ bằng chứng chạy thật (vd. 0.2 tách việc xin quyền Zalo ra story riêng để đóng).
- Đóng story = cập nhật spec + `sprint-status.yaml` + commit + push + mở PR vào `develop`.
- Các phiên dài thường giao việc lớn cho session phụ kèm "Background" tóm tắt (bản sao các ghi chú bàn giao cũ ở `handoff/side-session-notes/`).
- Môi trường Claude của chủ dự án (không bắt buộc sao chép): plugin oh-my-claudecode, RTK, caveman, ponytail, BMad skills — xem `handoff/global-claude-setup/`.

---

## 11. Lịch sử phiên (mốc chính)

| Ngày | Việc |
| --- | --- |
| 22/10 | Cài BMad (Claude Code, Codex, Antigravity); brainstorming, 16 quyết định nghiệp vụ |
| 23/10 | Product brief; PRD v1 (44 FR); câu hỏi gặp cán bộ phường; brief giới thiệu cho phường |
| 29/10 | Chốt với phường (anh Tài): bỏ chuyển cấp trên, phân luồng, Đơn vị xử lý, nguy hại rút gọn |
| 02/11 | Người dân dùng Zalo Mini App; Cán bộ phòng ban dùng app mobile riêng |
| 11/11 | Kiến trúc spine; backend Java Spring Boot; FR-60..63; vai trò Lãnh đạo |
| 12–13/11 | Chọn stack; AI theo đơn đăng ký (CLIP, YOLOv8n); Google Maps; phân quyền Admin |
| 16/11 | Review đồng bộ PRD + kiến trúc |
| 20/11 | Tách epic (146 story); sprint planning, readiness gate; đẩy Epic 0 lên Jira |
| 22/11 | Story 0.1, 0.2, 0.3 (spike Zalo, PR #1–#3); validate kiến trúc; correct-course |
| 22–23/11 | UX spine: Mini App (+Figma), Web, Mobile Flutter; final |
| 23/11 | Bắt đầu Sprint 1; bàn giao này |
