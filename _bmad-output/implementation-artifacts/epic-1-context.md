# Epic 1 Context: Tài khoản, danh mục và Đơn vị xử lý

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Người dân đăng ký bằng tài khoản Zalo trên Mini App. Cán bộ đăng nhập đúng nền tảng của mình (web hoặc app mobile). Admin tạo và khóa tài khoản cán bộ, quản lý Lĩnh vực, Loại phản ánh, Đơn vị xử lý và setting. Sau epic này hệ thống có đủ người dùng và danh mục để nhận phản ánh.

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

- **Người dân (FR-1):** vào Mini App bằng Zalo, không mật khẩu/SMS; mỗi ID Zalo một tài khoản `RESIDENT`; đăng ký = xác nhận Zalo + số điện thoại trước khi gửi phản ánh; nguồn SĐT cấu hình triển khai `ZALO` (mặc định) hoặc `SELF_ENTRY`; tài khoản chưa đăng ký mở được Mini App nhưng không gửi phản ánh; không tự đổi vai trò.
- **Đăng nhập / hồ sơ (FR-2):** cán bộ đăng nhập mật khẩu đúng nền tảng (`WARD_OFFICER`/`WARD_LEADER`/`ADMIN` → web; `TASK_ASSIGNEE` → mobile); sai nền tảng → `WRONG_PLATFORM`; khóa Admin → không đăng nhập kể cả phiên cũ; quên mật khẩu → Admin đặt lại; Người dân sửa hồ sơ trên Mini App.
- **Admin tài khoản (FR-3):** tạo/sửa/khóa/mở khóa/đặt lại mật khẩu cho cán bộ và Admin khác; Cán bộ phòng ban phải gắn Đơn vị `IN_SYSTEM`; không xóa tài khoản (chỉ khóa); khóa Cán bộ phòng ban còn Nhiệm vụ đang mở → hiện số Nhiệm vụ và báo Cán bộ phụ trách.
- **Danh mục (FR-4):** thêm/sửa/ẩn Lĩnh vực và Loại phản ánh (mỗi Loại thuộc một Lĩnh vực); seed 5 Lĩnh vực môi trường sống + 16 Loại (không vỉa hè/đường/đèn); loại ẩn không hiện khi gửi mới nhưng phản ánh cũ vẫn đúng tên; Lĩnh vực thí điểm không ẩn được; không nút bật/tắt AI.
- **Đơn vị (FR-5):** thêm/sửa/ẩn, đặt chế độ `IN_SYSTEM`/`EXTERNAL`, xem cán bộ thuộc đơn vị; seed 4 đơn vị trong hệ thống + Công an phường `EXTERNAL`; chỉ đơn vị tại phường; đơn vị ẩn không vào giao việc/gợi ý mới; `IN_SYSTEM` chưa có cán bộ không khóa → cảnh báo.
- **Phân quyền / bảo mật (NFR-4, NFR-5):** kiểm vai trò mọi API; Lãnh đạo chỉ đổi mật khẩu/hồ sơ của mình; HTTPS; mật khẩu băm; phiên web hết sau 8 giờ không hoạt động; khóa đăng nhập 15 phút sau 5 lần sai liên tiếp.

## Technical Decisions

- **Nơi sở hữu:** `user` → `modules/accounts`; `domain`/`category`/`unit` → `modules/catalog`; `credential`/`session` → `core/auth`; Zalo Graph → `integrations/zalo`; setting → `core/settings`. Đổi `core/auth` gửi PR cho chủ `core`.
- **Phiên một cơ chế ba client:** token opaque, DB lưu băm; web cookie `HttpOnly`/`Secure`/`SameSite=Strict` + `X-Client` (CSRF); Mini App/mobile `Authorization: Bearer`; ánh xạ vai trò↔client cố định; thời hạn phiên mobile/Mini App là setting.
- **Zalo:** `POST /auth/zalo` — backend đổi access token lấy `id` (kèm `appsecret_proof`); không nhận `id` do client gửi; một `zaloId` duy nhất; tạo `RESIDENT` với `registeredAt` rỗng; đăng ký qua `POST /resident/phone`.
- **Seed / cấu hình:** `config/seed` nạp lúc khởi động chỉ chèn dòng thiếu theo mã, không ghi đè/không Flyway; sự kiện `CONFIG` tác nhân `SYSTEM`; Admin đầu tiên từ cấu hình triển khai (Argon2, buộc đổi mật khẩu); mã Lĩnh vực thí điểm và nguồn SĐT là cấu hình triển khai, không sửa qua UI.
- **Bất biến:** không xóa cứng `user`/`unit`/`domain`/`category` — khóa/ẩn bằng cột thời điểm; FK `RESTRICT`; danh sách `PageResult`; mật khẩu không vào log/sự kiện.
- **Admin quản trị:** route dưới `/admin`; tạo/khóa/đặt lại mật khẩu ghi sự kiện `ACCOUNT`; mật khẩu do Admin đặt phải đổi lần đăng nhập đầu (`PASSWORD_CHANGE_REQUIRED`).

## UX & Interaction Patterns

- **Web:** `web-login` (sai 5 lần → khóa 15 phút); buộc đổi mật khẩu chỉ thấy màn đổi; đăng xuất từ menu tài khoản trên `web-header`; Admin quản trị tài khoản/danh mục/Đơn vị/setting qua menu Quản trị và hộp thoại (tạo/sửa/khóa/đặt lại mật khẩu, thêm Lĩnh vực, sửa Đơn vị…).
- **Mobile:** `mobile-login`; token trong secure storage; buộc đổi mật khẩu khóa tới khi đổi xong; vai trò web → thông báo dùng web.
- **Mini App:** không màn đăng nhập — vào ngầm bằng Zalo; 401 → đăng nhập lại ngầm; bước đăng ký (SĐT) trước gửi lần đầu; hồ sơ: họ tên + SĐT, không mật khẩu; chỉ light mode, hướng “Giấy kem”.

## Cross-Story Dependencies

- Nền: vỏ web/Mini App/mobile và khung phiên/guard từ Epic 0; spike Zalo phải đạt trước đăng nhập Người dân.
- Trong epic: seed/danh mục và Admin đầu tiên trước đăng nhập web; tạo tài khoản trước mobile; Zalo vào trước đăng ký SĐT và hồ sơ Người dân; quản lý danh mục/Đơn vị sau seed; khóa mở rộng báo Nhiệm vụ sau khóa cơ bản.
- Ngoài epic: `GET /resident/categories` phục vụ Epic 2; bộ quy tắc phân luồng mặc định thuộc Epic 12; số Nhóm đang mở khi khóa Cán bộ phường thuộc Epic 4 (chỉ hiển thị ở đây); Story 1.14 cần bảng Nhiệm vụ/Epic 6 và làm sau Epic 6; câu chữ/màn thông báo thuộc Epic 9.
