# Epic 0 Context: Nền tảng và khung hệ thống

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Dựng một khung WRMS chạy được từ đầu đến cuối trên môi trường `demo`: ba client mở được, gọi backend qua hợp đồng sinh tự động, các điểm rủi ro Zalo đã được kiểm chứng, và các dịch vụ nền tảng sẵn sàng để các epic nghiệp vụ phát triển song song. Epic này là nền tảng kỹ thuật, không phủ FR riêng. Story 0.1 phải hoàn thành trước mọi story khác vì đăng nhập Zalo không có phương án dự phòng nếu không đạt.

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

- Kết quả spike Zalo phải ghi rõ `S0`, `S3`, `S4`, `S5`, `S1`, `S2`, `S6`, `S7`, `S8`, `S9`, `S10` đạt hay không, kèm bằng chứng và phương án chọn. Mini App và bản demo phải đáp ứng giới hạn gói dưới 10 MB và file dưới 3 MB.
- Sprint đầu phải chứng minh được khóa dòng, chỉ mục duy nhất một phần, GET chỉ-đọc, ArchUnit, hợp đồng sinh, mã hóa ảnh/bỏ metadata và FCM gửi thử.
- Backend sinh và commit `contracts/openapi.json`; CI từ chối hợp đồng hoặc mã client sinh ra bị thay đổi tay/lệch code. Enum, trường bắt buộc, giá trị `null`, khóa và response `ApiError` phải nhất quán.
- API dùng `/api/v1`, route thuộc đúng một tiền tố, có guard vai trò và phạm vi dòng; trạng thái ngoài phạm vi trả 404. Lỗi trả `ApiError` thống nhất; lệnh sai trạng thái, trùng khóa hoặc vượt giới hạn trả đúng mã lỗi đã quy định.
- Phiên chỉ là server-side, token băm trong DB, không JWT và không `HttpSession`. Mini App/mobile dùng Bearer; web dùng cookie bảo mật cùng header `X-Client`. Vai trò gắn cố định với nền tảng; sai nền tảng trả `WRONG_PLATFORM`.
- Ảnh và file xuống chỉ qua bộ hàm chung; kiểm loại, dung lượng, điểm ảnh, mã hóa lại và bỏ metadata. URL tải xuống có hạn và chữ ký HMAC. Dữ liệu cá nhân không được ghi ra log.
- CI bắt buộc build/test backend và ba client, kiểm kiến thư, migration, hợp đồng, ranh giới, fixture AI và kích thước Mini App.
- Môi trường `demo` dùng HTTPS, một VPS Việt Nam, Caddy/Docker Compose, chỉ cổng 443 mở ra ngoài; AI, PostgreSQL và kho ảnh chỉ ở mạng nội bộ. Sao lưu PostgreSQL và kho ảnh hằng ngày, mã hóa, ngoài máy chủ, giữ 14 ngày.

## Technical Decisions

- Stack bắt buộc: Java 25, Spring Boot 4.1, Maven, PostgreSQL 18, Flyway 12, Testcontainers và ArchUnit; web React 19.3/Vite 8/Ant Design 6; Mini App React 18.2/Vite 5.4/zmp-cli 4/zmp-ui 1.11; mobile Flutter 3.50; AI Python 3.14/FastAPI/Pydantic 2; Caddy/Docker Compose.
- Kiến trúc là modular monolith. Gói backend gồm `core/`, `modules/`, `jobs/`, `integrations/`; module tính năng không import module khác, `core` không import feature module.
- Một use case tương ứng một transaction. `@Transactional` chỉ dùng ở use case; ghi trong `core` dùng `MANDATORY`. Không dùng Spring Events, `REQUIRES_NEW`, `@Async`, soft delete hoặc cơ chế JPA giới hạn/xóa dần.
- Dữ liệu thời gian dùng `Instant` cho timestamp và `LocalDate` cho ngày; không dùng `LocalDateTime`, `Date` hoặc `OffsetDateTime`. JVM và DB chạy UTC.
- Migration Flyway đặt tên `V<yyyyMMddHHmm>__<mô_tả>.sql`, bật `out-of-order`, không sửa migration đã merge. Enum lưu `text` kèm `CHECK`. Hibernate chỉ validate schema.
- Mọi request đọc ngoại trừ `/files` và `/health` chạy trong giao dịch chỉ-đọc ở DB. `X-Client` và `X-App-Version` là header bắt buộc theo quy tắc client.
- `core/lifecycle` là nơi duy nhất thay đổi `report`, `report_group`, `task`, `task_member`, `merge_proposal`, `hazard_flag` và `hazard_source`. Mọi thay đổi tạo history event cùng giao dịch. `lockGroups` khóa dòng theo id tăng dần; `settleGroup` là cổng chuyển tiếp trạng thái.
- `core/history` ghi sự kiện append-only; `core/idempotency` chèn khóa đầu giao dịch bằng `INSERT … ON CONFLICT DO NOTHING`; lỗi lệnh cũ hoặc khóa gửi lại sai trả `409`.
- `core/settings` là nơi khởi tạo và đọc setting; không nạp seed bằng Flyway. `config/boundary.geojson` có ba feature `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, backend là nơi duy nhất gán Khu vực bằng JTS.
- `jobs/` quét DB, dùng `pg_try_advisory_xact_lock`, ghi `job_run` và không dùng broker; lời gọi AI/FCM nằm ngoài transaction, kết quả được ghi trong transaction sau.
- Hợp đồng REST sinh bằng springdoc/orval/OpenAPI Generator cho Dart. Hợp đồng AI dùng fixture JSON chung cho Java và Pydantic ở chế độ chặt. Client không tự sửa mã sinh.
- Web dùng TanStack Query, Mini App dùng TanStack Query và cô lập mọi `zmp-sdk` trong `apps/mini-app/src/zalo`, mobile dùng Riverpod và lưu token trong `flutter_secure_storage`. Yêu cầu 426 ở mobile hiện màn hình bắt cập nhật.

## UX & Interaction Patterns

- Web hỗ trợ vai trò `ADMIN`, `WARD_OFFICER`, `WARD_LEADER`, bố cục tiếng Việt với menu, vùng thông báo và dải cảnh báo đỏ, dùng được từ 1366 px trên Chrome và Edge.
- Mini App lưu token bằng `nativeStorage`; khi token mất hoặc 401 thì đăng nhập lại ngầm. Vỏ giữ hàng đợi gửi lại; mất mạng thì tải ảnh trước rồi gửi lệnh với cùng khóa idempotency.
- Mobile Android lưu phiên an toàn, nhận FCM, bỏ thông báo trùng theo id và có điểm mở tới đối tượng liên quan.

## Cross-Story Dependencies

- Story 0.1 trước mọi story. 0.2 và 0.3 phụ thuộc 0.1.
- Backend: 0.4 là nền của 0.5–0.7, 0.8 cần 0.4 và 0.7, 0.9 cần 0.5/0.7/0.8, 0.10 cần 0.7/0.9, 0.11 cần 0.9/0.10, 0.15 cần 0.4.
- Hợp đồng/vỏ: 0.6 cần 0.4/0.5 và là tiền đề của 0.12–0.14; 0.7 cung cấp phiên thử chỉ có ở `local`; 0.9 cung cấp setting và `/config`.
- 0.16 cần kết quả 0.1 cùng backend và ba vỏ. 0.17 làm ở đợt cuối sau Epic 1–12; dữ liệu mẫu phải đi qua use case và không chèn trực tiếp bảng lifecycle.
- Epic 1–12 chỉ bổ sung theo khung Epic 0; Epic 7/8 viết quy tắc lifecycle thật, Epic 9 viết câu chữ thông báo, Epic 11 dùng khung job, Epic 12 triển khai hàm `core/routing`.
