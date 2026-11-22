# Epic 0 Context: Nền tảng và khung hệ thống

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Dựng một khung WRMS chạy được từ đầu đến cuối trên môi trường `demo`: ba client (Zalo Mini App cho Người dân, app Flutter cho Cán bộ phòng ban, web cho Cán bộ phường/Lãnh đạo/Admin) mở được và gọi backend qua hợp đồng API sinh tự động; các điểm rủi ro của Zalo đã có câu trả lời bằng spike; khung `core/`, `jobs/`, hợp đồng AI, CI, triển khai và sao lưu đã sẵn. Đây là epic kỹ thuật, không phủ FR nào, nhưng là điều kiện để năm người viết tính năng của 12 epic còn lại song song trên cùng một khung mà không chờ nhau. Spike đăng nhập Zalo đi trước mọi việc, vì nếu không đạt thì không có phương án dự phòng cho đăng nhập Người dân.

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

- **Điều kiện xong của sprint đầu:** `apps/api` chạy được bảy việc: test có khóa dòng; chỉ mục duy nhất một phần tạo bằng Flyway; GET cố ghi DB bị từ chối; test kiến trúc ArchUnit; sinh `contracts/openapi.json` rồi `packages/api-client`, kèm test so tên trường JSON thật với hợp đồng; mã hóa lại ảnh bị xoay và kiểm metadata đã mất; gửi thử một thông báo FCM.
- **Spike Zalo:** mỗi điểm kiểm (đăng nhập, `appsecret_proof`, cách điện thoại gọi backend, origin webview/CORS, tải ảnh `chooseImage`, `getPhoneNumber`/`getLocation`, EXIF, Google Maps trong webview và giới hạn gói 10 MB/file 3 MB, `zmp-cli` trong workspace pnpm, bản nháp qua khởi động lại) ghi đạt/không đạt kèm bằng chứng và phương án chọn vào một file kết quả trong repo. Đăng nhập không đạt thì dừng mọi story phụ thuộc.
- **Phân quyền:** mọi API kiểm vai trò; Lãnh đạo chỉ GET/HEAD; dòng ngoài phạm vi trả 404. Mỗi tiền tố có test gọi từng GET với id ngoài phạm vi.
- **Bảo mật:** HTTPS; mật khẩu băm; ảnh chỉ tải qua URL có chữ ký, không có đường dẫn công khai; phiên web hết sau 8 giờ không hoạt động; khóa đăng nhập 15 phút sau 5 lần sai liên tiếp. Secret nằm ngoài repo, `deploy/` chỉ có danh sách tên.
- **AI nội bộ:** không gửi ảnh, vị trí, mô tả ra AI API ngoài; AI Module, PostgreSQL và kho ảnh chỉ nghe mạng nội bộ.
- **Quy mô:** khoảng 100 phản ánh/tháng, đỉnh 50/ngày, 20 cán bộ đồng thời; một máy chủ là đủ.
- **Nền tảng:** giao diện tiếng Việt; web trên Chrome/Edge từ 1366 px; app mobile Android trước, cài APK, không lên store; client nén ảnh tối đa 2 MB.
- **Sao lưu:** hằng ngày, mã hóa, đặt ngoài máy chủ, giữ 14 ngày; chạy thử khôi phục một lần và ghi kết quả.
- **Log:** JSON ra stdout, có id request, không ghi dữ liệu cá nhân (mô tả, số điện thoại, tọa độ, token, query của `/files`).

## Technical Decisions

- **Stack ghim:** Java 25, Spring Boot 4.1, Maven, Spring Data JPA, PostgreSQL 18, Flyway 12, springdoc 3.2, Testcontainers, ArchUnit; web React 19.3 + Vite 8 + React Router 8 + Ant Design 6 + TanStack Query 5; Mini App React 18.2 + Vite 5.4 + zmp-cli 4 + zmp-ui 1.11; Flutter 3.50 (ghim trong repo), dio, Riverpod, `flutter_secure_storage`, `firebase_messaging`; Python 3.14 + FastAPI + Pydantic 2; Caddy + Docker Compose. Ở lại Boot 4.1 suốt v1.
- **Monolith mô-đun:** gói `core/` (db, lifecycle, routing, history, notification, auth, scope, settings, storage, idempotency, calendar, error), `modules/`, `jobs/`, `integrations/` (zalo, ai, push, map). Module không import module khác; `core` không import `modules`/`integrations`. `core/routing` chỉ là gói trống ở epic này.
- **Ghi dữ liệu:** một use case một giao dịch; `@Transactional` chỉ ở lớp use case, hàm ghi của `core` dùng `MANDATORY`; không gọi dịch vụ ngoài khi giữ khóa Nhóm. Mỗi bảng đúng một nơi ghi và một `@Entity`; nơi khác đọc bằng SQL qua `JdbcClient`. Cấm `REQUIRES_NEW`, `noRollbackFor`, sự kiện Spring, `@Async`, `@SoftDelete`, `@Where`, `@Filter`, `@Version`, `cascade = REMOVE`, `orphanRemoval`. `open-in-view` tắt; Hibernate chỉ validate schema.
- **Thời gian:** `Instant` trong entity/DTO/hợp đồng AI, `LocalDate` cho ngày lịch; cấm `LocalDateTime`, `Date`, `OffsetDateTime`. JVM và DB chạy UTC; `Asia/Ho_Chi_Minh` chỉ trong `core/calendar` và lịch chạy tác vụ.
- **Migration:** tên `V<yyyyMMddHHmm>__mo_ta.sql`, bật `out-of-order`, không sửa sau khi vào nhánh chính; cột enum là `text` kèm `CHECK`; dữ liệu mặc định không nạp bằng Flyway mà do nơi ghi tự nạp lúc khởi động, chỉ chèn dòng thiếu.
- **API:** mọi route dưới `/api/v1`, thuộc đúng một tiền tố (`/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me`, `/config`, `/uploads`, `/files`, `/health`); guard mặc định từ chối route chưa ánh xạ. Mỗi tiền tố có DTO đầu ra riêng, tên DTO duy nhất, record không lồng. Lệnh đổi trạng thái là `POST /tiền-tố/tài-nguyên/:id/động-từ`. Danh sách dùng `PageResult` (`page` từ 1, `pageSize`, `items`, `total`). Id là UUID. Mọi request trừ `/files`, `/health` mang `X-Client` và `X-App-Version`.
- **Lỗi:** chỉ `core/error` viết thân `ApiError` (`code` enum, `message` tiếng Việt, `fields`); tắt `ProblemDetail` và `/error`. Mã HTTP: 400, 401, 403, 404, 409 (`INVALID_STATE`, `IDEMPOTENCY_KEY_REUSED`, `GROUP_MERGED`), 413, 426 (`APP_VERSION_TOO_OLD`), 429.
- **JSON:** một `JsonMapper` chặt (camelCase, ISO-8601 UTC, enum theo tên, từ chối trường lạ) cho API, AI và jsonb; bản nới lỏng chỉ cho response của Zalo, FCM, bản đồ. Mọi client gọi ra ngoài có timeout kết nối và đọc.
- **Phiên:** bảng `session`, token ngẫu nhiên, DB lưu băm; không `HttpSession`, không JWT. Web dùng cookie `HttpOnly`/`Secure`/`SameSite=Strict` cộng `X-Client` thay CSRF; Mini App và mobile dùng Bearer. Vai trò gắn cố định với client (`RESIDENT`–`mini_app`, `TASK_ASSIGNEE`–`mobile`, còn lại–`web`), sai thì `WRONG_PLATFORM`. Bộ lọc phiên đứng trước bộ lọc giao dịch chỉ-đọc bọc mọi GET/HEAD.
- **Lifecycle:** `core/lifecycle` là nơi duy nhất ghi `report`, `report_group`, `task`, `task_member`, `merge_proposal`, `hazard_flag`, `hazard_source`. Ba máy trạng thái trong một file bảng chuyển; lệnh dạng `(actor, input)`, mở đầu bằng `lockGroups` (khóa bi quan, id tăng dần), kết thúc bằng `settleGroup` (ở epic này chỉ là khung). Lệnh ghi trạng thái luôn ghi `history_event` cùng giao dịch; `history_event` chỉ-thêm, trigger chặn UPDATE/DELETE.
- **Idempotency:** lệnh gửi lại được dùng header `Idempotency-Key` do client sinh; dòng khóa chèn đầu giao dịch bằng `INSERT … ON CONFLICT DO NOTHING`.
- **Ảnh:** chỉ qua `POST /uploads` (một file, kiểm nội dung/dung lượng/điểm ảnh, mã hóa lại bằng Thumbnailator, bỏ metadata, lưu khóa ngẫu nhiên) và `GET /files/:id` với HMAC + hạn ngắn, không kiểm phiên. `/uploads` và `/auth` có giới hạn tần suất (Bucket4j) và hạn mức ngày. Lời gọi `/uploads` ở mỗi client tự viết, không dùng hàm sinh.
- **Thông báo và tác vụ nền:** thông báo là dòng DB chỉ chứa loại, id đối tượng, tham số, người nhận, không câu chữ; đẩy FCM HTTP v1 là phụ. Tác vụ quét trạng thái DB trong `jobs/`, không timer bộ nhớ, không broker; ba bước (nhận việc với `pg_try_advisory_xact_lock`, gọi ngoài ngoài giao dịch, ghi kết quả), ghi `job_run`, giới hạn số mục mỗi lượt theo setting.
- **Cấu hình:** giá trị chờ phường trả lời nằm trong bảng `setting` hoặc `config/seed`, không viết cứng; khóa lạ trong DB làm ứng dụng không khởi động. `config/boundary.geojson` có đúng ba Khu vực `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, không chồng nhau; gán Khu vực bằng JTS, điểm trên cạnh chung lấy mã đứng trước theo chữ cái.
- **Hợp đồng:** `contracts/openapi.json` sinh bằng test và commit; `packages/api-client` sinh bằng orval cho web và Mini App; client Dart (`dart-dio`) sinh vào `apps/mobile/lib/api/generated`. Không client nào tự khai kiểu. Hợp đồng AI: lớp Java ở `integrations/ai` và pydantic ở `services/ai`, cùng test trên `contracts/ai-fixtures` ở chế độ chặt; `ultralytics` chỉ trong `services/ai/pipelines`.
- **Vỏ client:** lớp HTTP (header, khóa idempotency, xử lý 401 và 426), đăng nhập, danh sách thông báo, hàng đợi gửi lại, `uploadImage`. Mọi lời gọi `zmp-sdk` nằm trong `apps/mini-app/src/zalo`. Dữ liệu server giữ bằng TanStack Query (web, Mini App) và Riverpod (mobile); enum lạ ở mobile coi là `UNKNOWN`.
- **CI bắt buộc:** build và test backend; test kiến trúc; kiểm tên migration; `openapi.json` khớp code; mã sinh khớp hợp đồng; lint, kiểm kiểu, test web và Mini App; `flutter analyze`/`flutter test`; test fixture AI hai phía; kiểm file ranh giới; kiểm import `zmp-sdk` và kích thước gói Mini App. File khóa phiên bản được commit. CI không tự deploy Mini App (hạn mức 300 lượt/tháng).
- **Triển khai:** một máy chủ Docker Compose: Caddy (chỉ cổng 443, web ở `/`, API ở `/api`, không phục vụ thư mục kho ảnh), `api` gồm `jobs`, `ai`, PostgreSQL, kho ảnh trên đĩa. Backend chỉ tin `X-Forwarded-For` từ Caddy. CORS chỉ cho origin Mini App, không credentials. springdoc tắt ngoài `local`. Môi trường: `local`, `demo`; `pilot` ngoài phạm vi v1.

## UX & Interaction Patterns

- Chưa có tài liệu UX. Vỏ web có bố cục chung với menu, vùng thông báo và vùng dành cho dải Cảnh báo đỏ; định tuyến theo vai trò `ADMIN`, `WARD_OFFICER`, `WARD_LEADER`; 401 đưa về màn hình đăng nhập; `ApiError` hiển thị theo một cách chung, kể cả lỗi theo trường.
- Mini App: mất token hoặc 401 thì đăng nhập lại ngầm, không hiện màn hình đăng nhập.
- App mobile: 426 hiện màn hình yêu cầu cập nhật và chặn thao tác; bỏ thông báo đẩy trùng theo id.

## Cross-Story Dependencies

- Làm theo số story; Story 0.1 trước mọi việc. Story 0.2, 0.3 cần 0.1. Story 0.4 cần chốt Maven/JPA và tên gói gốc Java trước khi tạo dự án.
- Chuỗi backend: 0.4 → 0.5 → 0.6; 0.7 cần 0.4; 0.8 cần 0.4, 0.7; 0.9 cần 0.5, 0.7, 0.8; 0.10 cần 0.7, 0.9; 0.11 cần 0.9, 0.10; 0.15 cần 0.4.
- Vỏ client: 0.12 cần 0.6, 0.7; 0.13 cần kết quả 0.1–0.3, 0.6, 0.7; 0.14 cần 0.6, 0.7, 0.9. Phiên thử `POST /auth/dev-session` (chỉ có ở `local`, không vào `openapi.json`) cho các vỏ kiểm trước khi Epic 1 có đăng nhập thật.
- 0.16 cần kết quả CORS của 0.1, cùng 0.4 và 0.12–0.15. 0.17 làm ở đợt cuối, sau khi Epic 1–12 có use case; dữ liệu mẫu tạo qua use case, không chèn thẳng bảng lifecycle.
- Với epic khác: Epic 1 thêm cột cho bảng `user` và nối đăng nhập thật (Zalo, web, mobile, đăng ký `device_token`); Epic 3 thay phản hồi AI giả bằng model thật; Epic 7 và 8 viết quy tắc thật trong `settleGroup`; Epic 9 giữ câu chữ thông báo; Epic 11 dùng khung `jobs/`; Epic 12 viết hàm trong `core/routing`. Chủ từng epic viết lệnh lifecycle của mình và gửi pull request cho người sở hữu `core/lifecycle` duyệt.
- Phụ thuộc bên ngoài cần chốt trước: tài khoản Zalo App, Google Cloud có thanh toán, Firebase (cùng `applicationId` Android); máy chủ, tên miền và nơi đặt bản sao lưu; người sở hữu `core/`, `jobs/` và vỏ từng client.
