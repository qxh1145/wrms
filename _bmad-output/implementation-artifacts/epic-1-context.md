# Epic 1 Context: Tài khoản, danh mục và Đơn vị xử lý

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Cung cấp nền tảng danh tính, phiên đăng nhập, phân quyền và danh mục vận hành cho WRMS: Người dân vào Mini App và đăng ký qua Zalo, cán bộ đăng nhập đúng nền tảng, Admin quản trị tài khoản phẳng (vai trò + Đơn vị, không còn Nhóm xử lý), danh mục 2 cấp, Đơn vị cấp phường và setting.

## Stories

- Story 1.1: Nạp danh mục và Đơn vị xử lý mặc định
- Story 1.2: Tạo Admin đầu tiên khi cài hệ thống
- Story 1.3: Đăng nhập và đăng xuất trên web
- Story 1.4: Admin tạo và sửa tài khoản cán bộ
- Story 1.5: Admin khóa, mở khóa và đặt lại mật khẩu tài khoản cán bộ
- Story 1.6: Đăng nhập và đăng xuất trên app mobile
- Story 1.7: Cán bộ đổi mật khẩu và sửa hồ sơ cá nhân
- Story 1.8: Người dân vào Mini App bằng tài khoản Zalo
- Story 1.9: Người dân đăng ký tài khoản bằng số điện thoại
- Story 1.10: Người dân xem và sửa hồ sơ của mình
- Story 1.11: Admin quản lý Lĩnh vực và Loại phản ánh
- Story 1.12: Admin quản lý Đơn vị xử lý
- Story 1.13: Admin xem và sửa setting
- Story 1.14: Báo Cán bộ phụ trách khi khóa Cán bộ phòng ban còn Nhiệm vụ đang mở

## Requirements & Constraints

- **Người dân:** 1 tài khoản `RESIDENT` / ID Zalo; không mật khẩu, không SMS, không tự nâng quyền. Chưa đăng ký vẫn mở được app nhưng chưa gửi được; đăng ký bắt buộc SĐT kèm mục đích liên hệ (`ZALO` hoặc `SELF_ENTRY` theo cấu hình triển khai).
- **Cán bộ:** Chỉ Admin tạo/quản lý (kể cả Admin khác). `TASK_ASSIGNEE` gắn 1 Đơn vị `IN_SYSTEM` chưa ẩn; không cấp tài khoản cho Công ty môi trường (ngoài phường). Cấm đổi vai trò/tên đăng nhập; chỉ khóa mềm, cấm tự khóa.
- **Xác thực & phiên:** Web cho `ADMIN`, `WARD_OFFICER`, `WARD_LEADER`; mobile cho `TASK_ASSIGNEE`; sai nền tảng báo đúng nền tảng. Sai 5 lần liên tiếp khóa 15 phút (kèm giới hạn tần suất `/auth/login`); phiên web 8 giờ không hoạt động; khóa chặn cả phiên cũ. Admin đầu tiên, tài khoản cán bộ mới tạo và tài khoản vừa đặt lại mật khẩu buộc đổi (≥ 8 ký tự, khác mật khẩu cũ).
- **Khóa cán bộ còn việc:** Chỉ đếm Nhiệm vụ đang mở mà `TASK_ASSIGNEE` là **Người nhận** (`Assigned`, `Accepted`, `Submitted`, `Returned`, `On Hold`, `Declined` chưa xét) — không còn Nhóm xử lý hay thành viên — và báo từng Cán bộ phụ trách; không đổi trạng thái/Người nhận.
- **Danh mục & Đơn vị:** Mặc định 5 Lĩnh vực môi trường, 16 Loại (giữ đủ trong hệ thống; không có vỉa hè/đường/đèn). Mặc định 5 Đơn vị phường: `KTHTDT`, `VHXH`, `TTCU`, `TYT` (`IN_SYSTEM`) và `CA` (`EXTERNAL`); không cài cơ quan cấp thành phố (kể cả Công ty môi trường).
- **Quản trị:** Ẩn mềm (dữ liệu cũ giữ tên, cho bỏ ẩn). Lĩnh vực thí điểm cấm ẩn/đổi mã; không có công tắc AI. Mã Lĩnh vực/Đơn vị cố định; mã Loại tự sinh. Chặn chuyển `IN_SYSTEM` còn cán bộ hoạt động sang `EXTERNAL`; cảnh báo khi `IN_SYSTEM` trống cán bộ hoạt động. Thay đổi ghi lịch sử, không bị ghi đè khi khởi động lại; đổi nội dung đồng ý tăng phiên bản +1.
- **Quyền & bảo mật:** `/admin` chỉ `ADMIN`. `WARD_LEADER` chỉ đọc toàn phường (trừ dữ liệu ẩn), chỉ sửa họ tên/mật khẩu mình. Không lộ mật khẩu, hash, secret, SĐT ngoài phạm vi vào response/log.

## Technical Decisions

- **API & DB:** Dưới `/api/v1` (`/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me`, `/config`); mặc định từ chối, DTO riêng theo tiền tố. GET/HEAD chạy giao dịch chỉ-đọc DB; cập nhật thời điểm hoạt động phiên chạy ngoài GET.
- **Phiên & mật khẩu:** Lưu hash phiên trong `session` (không JWT, không `HttpSession`). Web: cookie `HttpOnly`, `Secure`, `SameSite=Strict` + `X-Client`. Mobile/Mini App: `Authorization: Bearer` (`flutter_secure_storage` / `nativeStorage`). Argon2; bộ đếm sai tăng nguyên tử; IP rate-limit lấy từ header proxy tin cậy.
- **Zalo:** `modules/accounts` qua `integrations/zalo` gọi `/v2.0/me` (kèm `appsecret_proof`), từ chối `id`/`zaloId` từ client; unique index `zaloId` chống tạo trùng đồng thời. Chế độ `ZALO` đổi token SĐT qua `/v2.0/me/info` (`phoneVerified = true`), `SELF_ENTRY` lưu `false`; giữ nguyên `registeredAt` khi đổi số.
- **Sở hữu bảng:** `user` (`modules/accounts`); `domain`, `category`, `unit` (`modules/catalog`); `credential`, `session` (`core/auth`); khóa ngoại `RESTRICT`. Bỏ `task_member`; khi khóa cán bộ, `modules/accounts` chỉ đọc `task`, `report_group` bằng SQL. `device_token` unique theo FCM token, gắn lại khi đăng nhập, xóa khi đăng xuất/khóa.
- **Cấu hình & seed:** Tách danh mục DB, `setting` (enum Java `core/settings`; DB có khóa lạ không khởi động; ghi sau thắng; chiếu qua `/config` — gồm `ENV_COMPANY_PHONE` để trống được cho `TASK_ASSIGNEE` khi bổ sung) và cấu hình triển khai (không sửa UI). Seed ở `config/seed`, chèn thiếu theo mã kèm `CONFIG`, không dùng Flyway.
- **Sự kiện & hợp đồng:** Thay đổi tài khoản ghi `ACCOUNT` (`ADMIN`, `WARD_OFFICER`, `WARD_LEADER` đọc, không mật khẩu); danh mục/setting ghi `CONFIG`; thông báo khóa chèn qua `core/notification` cùng giao dịch (không câu chữ). OpenAPI sinh từ backend và commit; client TS/Dart sinh tự động.
- **Mã lỗi:** `LOGIN_LOCKED`, `ACCOUNT_LOCKED`, `WRONG_PLATFORM`, `PASSWORD_CHANGE_REQUIRED`, `CANNOT_LOCK_SELF`, `PILOT_DOMAIN_PROTECTED`, `UNIT_HAS_ASSIGNEES`, `ZALO_UNAVAILABLE`, `ALREADY_EXISTS`, `INVALID_STATE`.

## UX & Interaction Patterns

- **Đăng nhập:** Tiếng Việt, light mode; web ≥ 1366px (màn Cán bộ phường dùng được trên điện thoại), mobile Android theo cỡ chữ hệ thống. Web **có khung thẻ** (viền, bo góc, không bóng); mobile **không khung thẻ**; có hiện/ẩn mật khẩu và báo đúng nền tảng khi sai vai trò.
- **Trang đầu & phiên:** Web: `ADMIN` vào Tổng quan (chưa có hoặc cắt thống kê thì vào Hàng chờ), `WARD_OFFICER` Cần xử lý, `WARD_LEADER` Nhiệm vụ. Hết phiên web mở hộp đăng nhập lại giữ trang (báo trước 2 phút); 401 mobile về đăng nhập, giữ bản nháp. Cờ buộc đổi mật khẩu chặn mọi màn; lỗi theo trường và giữ dữ liệu nhập.
- **Mini App & hồ sơ:** Vào ngầm qua Zalo (không màn đăng nhập/mật khẩu); gửi lần đầu mở bước xin SĐT. Cán bộ sửa họ tên, đổi mật khẩu; Người dân sửa họ tên, đổi SĐT qua luồng đăng ký.
- **Quản trị web:** Xác nhận trước khóa/ẩn; mở khóa/hiện lại trực tiếp. Cảnh báo `IN_SYSTEM` trống cán bộ; hộp khóa hiện số Nhóm (Cán bộ phường) hoặc Nhiệm vụ mở (Cán bộ phòng ban). Cài đặt hiển thị động theo `core/settings` (gồm dòng SĐT Công ty môi trường không đơn vị, xóa trắng được).

## Cross-Story Dependencies

- 1.1 → cấp danh mục mặc định cho Epic 2, 6, 12; 1.2 → tiền đề 1.3 và quản trị tài khoản.
- 1.3 sở hữu `GET /me`, `POST /me/password`, màn đổi mật khẩu (dùng ở 1.6, 1.7); 1.7 sở hữu `PATCH /me` (dùng ở 1.10).
- 1.4 cấp cán bộ cho 1.5, 1.6, 1.12; 1.6 nối đăng nhập/FCM vào vỏ mobile (Epic 0); 1.8 → tiền đề 1.9, nối vỏ Mini App (Epic 0).
- 1.11 → Epic 2, 12; 1.12 → Epic 6 và bảo vệ chủ trì mặc định (Epic 12); 1.13 → nền setting cho Epic 2 (đồng ý) và Epic 9 (`ENV_COMPANY_PHONE`).
- 1.5 hiện số Nhóm khi khóa Cán bộ phường (Epic 4); 1.14 mở rộng 1.5, đọc `task` (Epic 6) và `report_group` (Epic 4) nên làm sau Epic 6; câu chữ/màn thông báo ở Epic 9.
