# Bàn giao: kiến trúc WRMS (11/11/2026)

Phiên kiến trúc đã xong. Không commit, không sửa PRD, không đổi branch.

## File

- Tài liệu: `_bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md` (status `final`, 27 AD, lint 0 phát hiện).
- Lý do của từng quyết định và các phương án đã loại: `.memlog.md` cùng thư mục.
- Chín bản rà soát độc lập: thư mục `reviews/` cùng chỗ.

## Cập nhật cuối ngày 11/11: backend đổi sang Java Spring Boot

Người dùng chốt backend dùng Java Spring Boot (thay NestJS + Drizzle của bản đầu). Bản đầu đã có trong git; bản Spring Boot là thay đổi chưa commit trên `ARCHITECTURE-SPINE.md` và `.memlog.md`. Những gì đổi:

- Backend: Java 25 + Spring Boot 4.1 + Spring Data JPA + Flyway, build bằng Maven.
- Hợp đồng API: bỏ gói zod dùng chung. Backend sinh `contracts/openapi.json` (springdoc); `packages/api-client` sinh từ file đó bằng orval cho ba client.
- Thêm AD-27 (quy tắc Spring và JPA dùng chung): một entity mỗi bảng ở gói của nơi ghi; gói khác đọc bằng SQL; nơi đặt `@Transactional`; lỗi nào thì rollback; một nơi viết thân lỗi; giờ theo UTC.
- Sprint đầu có bảy việc phải chạy được trên khung `apps/api` (rủi ro R1 trong tài liệu).

## Đã chốt

- Stack: Java 25 + Spring Boot 4.1 + PostgreSQL 18 (backend); React 19 + Vite 8 + Ant Design 6 (web); zmp-sdk + zmp-ui, React 18, Vite 5 (Mini App); Expo SDK 58 (mobile Android); FastAPI + Python 3.14 (AI Module). Phiên bản đã kiểm trên web ngày 11/11/2026.
- Một repo: `apps/api` (Maven), `apps/web`, `apps/mini-app`, `apps/mobile`, `services/ai`, `packages/api-client`, `contracts/`. Ba client và `api-client` nằm trong workspace pnpm.
- Backend là monolith mô-đun. `core/lifecycle` là nơi duy nhất ghi Phản ánh, Nhóm, Nhiệm vụ, Cờ; tài liệu có danh sách tên lệnh làm giao diện giữa 12 nhóm nghiệp vụ.
- API chia theo đối tượng dùng (`/resident`, `/assignee`, `/officer`, `/admin`). Lãnh đạo chỉ gọi được GET. Admin chỉ qua `/admin`.
- Phiên phía server, token mờ (không phải JWT tự chứa). Danh tính Zalo do backend xác thực qua `getAccessToken` + Zalo Graph.
- AI Module không trạng thái; backend gọi qua tác vụ quét; kết quả áp qua một lệnh lifecycle.
- System Timer, gửi AI, đẩy thông báo, xóa dữ liệu: cùng một cơ chế quét trạng thái DB, không Redis.
- Ảnh: tải lên từng ảnh qua `/uploads`, tải xuống qua URL có chữ ký HMAC hạn ngắn.
- FR-41: ẩn theo trường, xóa theo chủ dữ liệu; sao lưu mã hóa ngoài máy chủ, giữ 14 ngày.
- A1 đến A7: bảng riêng trong tài liệu.

## Việc phiên chủ PRD nên biết

1. **FR-8 cần sửa (M9).** Dữ liệu đã xóa còn nằm trong bản sao lưu tối đa 14 ngày sau mốc 90 ngày. Nội dung đồng ý chưa nêu điều này.
2. **Lệch chữ với chot mục 4 (M8).** File chốt ghi "JWT"; kiến trúc dùng token mờ có phiên ở server, vì FR-2 đòi khóa tài khoản có hiệu lực ngay.
3. **Người dân không có thông báo đẩy ở v1 (M7).** PRD §4 mô tả Notification Service đẩy tới điện thoại Người dân; quyết định 9 không dùng OA. SM-4 có thể thấp.
4. **NFR-5 (M11).** URL ảnh có chữ ký là quyền mang theo trong hạn của nó; quyền được kiểm lúc cấp URL.
5. **FR-12 (R7).** Nhóm được tiếp nhận trong lúc AI lỗi sẽ không có phát hiện chất thải nguy hại tự động.
6. **Môi trường.** Mini App bản Development chỉ mở được bằng tài khoản Developer hoặc Admin, nên `demo` chỉ có dữ liệu mẫu. Dữ liệu thật cần môi trường `pilot` riêng và Mini App đã phát hành qua OA; phần này nằm ngoài phạm vi xây dựng v1.

## Còn mở, cần người chốt

- M1: đã chốt Spring Boot. Còn Maven hay Gradle, JPA hay jOOQ (mặc định: Maven, JPA).
- M2: ai sở hữu `core/` (mặc định đề xuất: trưởng nhóm sinh viên giữ `core/lifecycle`), khung `jobs/`, phần vỏ của từng client.
- M3, M6: máy chủ, tên miền, người vận hành, chủ tài khoản Firebase, Expo, Zalo App.
- M4: nhà cung cấp bản đồ. M5: mã nguồn công bố hay giữ kín (quyết định có dùng được model AGPL không).

## Spike Zalo (chưa làm)

Tài liệu ghi 10 điểm kiểm S0 đến S9. **S0 phải làm trước**: `getAccessToken` trên bản Development rồi backend gọi `/v2.0/me` nhận `id`. Không có phương án dự phòng nào còn thỏa FR-1.

## Giới hạn của lần này

- Loạt sửa cuối của bản Spring Boot (sau `reviews/review-java-recheck.md`) chưa được reviewer độc lập đọc lại; chỉ qua lint.
- Bốn điểm của stack Java chưa xác nhận được trên tài liệu: springdoc 3.2.0 với Jackson 3, Flyway cộng đồng với PostgreSQL 18, Firebase Admin SDK trên Java 25, Thumbnailator có bỏ hết metadata không.
- Bốn sơ đồ mermaid chưa render thử bằng công cụ.
- Số liệu hạn mức của các nhà cung cấp bản đồ Việt Nam chưa kiểm chắc.
