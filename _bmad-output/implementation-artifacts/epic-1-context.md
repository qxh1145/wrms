# Epic 1 Context: Tài khoản, danh mục và Đơn vị xử lý

<!-- Compiled from planning artifacts. Edit freely. Regenerate with compile-epic-context if planning docs change. -->

## Goal

Người dân đăng ký bằng tài khoản Zalo trên Mini App. Cán bộ đăng nhập đúng nền tảng của mình (web hoặc app mobile). Admin tạo và khóa tài khoản cán bộ, quản lý Lĩnh vực, Loại phản ánh, Đơn vị xử lý và setting. Sau epic này hệ thống có đủ người dùng và danh mục để nhận phản ánh.
Cung cấp nền tảng danh tính, phiên đăng nhập và danh mục vận hành cho toàn hệ thống: Người dân đăng nhập bằng Zalo, cán bộ đăng nhập theo nền tảng và vai trò của mình, Admin quản trị tài khoản, Lĩnh vực, Loại phản ánh, Đơn vị xử lý và cấu hình. Epic này phải tạo dữ liệu khởi tạo an toàn, phân quyền rõ ràng và đủ tài khoản/danh mục để các epic nghiệp vụ tiếp nhận và xử lý phản ánh.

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

- Người dân phải có tài khoản Zalo WRMS trước khi gửi; mỗi ID Zalo ánh xạ đúng một tài khoản, không có mật khẩu, SMS xác minh hoặc nâng vai trò tự động.
- Tài khoản cán bộ chỉ do Admin tạo. Vai trò không đổi qua API hồ sơ; tài khoản Người dân không tham gia đăng nhập/màn hình cân bộ.
- Cán bộ dùng đúng nền tảng: web cho Admin, Cán bộ phường và Lãnh đạo; Flutter cho Cán bộ phòng ban. Đăng nhập sai nền tảng phải trả lỗi mô tả nền tảng đúng.
- Tài khoản bị khóa không đăng nhập được, kể cả còn phiên cũ. Khóa là trạng thái mềm, không xóa tài khoản có lịch sử.
- Phiên web hết sau 8 giờ không hoạt động; đăng nhập sai giới hạn 5 lần trong 15 phút. Mật khẩu mới phải tối thiểu 8 ký tự và khác mật khẩu hiện tại trong hướng triển khai hiện hành.
- Tài khoản Admin đầu tiên phải buộc đổi mật khẩu. Tài khoản cán bộ khác do Admin đặt lại mật khẩu cũng buộc đổi lần đầu.
- Danh mục khởi tạo có 5 Lĩnh vực môi trường và 16 Loại phản ánh; không tạo các danh mục vỉa hè, đường hoặc đèn. Có 5 Đơn vị mặc định với mã và chế độ trong hệ thống hoặc phối hợp ngoài hệ thống.
- Hàng ẩn không xuất hiện ở luồng gửi, chọn tài khoản hoặc giao việc mới; dữ liệu cũ vẫn hiện tên/ký danh được lưu.
- Lĩnh vực thí điểm được bảo vệ khỏi ẩn và đổi mã; không có công tắc AI trên giao diện Admin.
- Loại phản ánh mới nhận mã do backend tự sinh; mã Lĩnh vực và mã Đơn vị do seed/quản trị tạo, không đổi sau khi tạo.
- Số điện thoại Người dân là bắt buộc và có thể lấy qua Zalo hoặc nhập dự phòng theo cấu hình; không có bước xác minh SMS.
- Thay đổi danh mục và setting phải ghi lịch sử cấu hình; không được ghi đè giá trị đã quản trị sửa khi khởi động lại.

## Technical Decisions

- Toàn bộ quy tắc nghiệp vụ và kiểm quyền thuộc backend; API nằm dưới `/api/v1`, chia route theo `/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me` và `/config`.
- Dùng phiên phía server, lưu tài khoản và phiên trong DB; web dùng cookie `HttpOnly`, `Secure`, `SameSite=Strict`, mobile/Mini App dùng bearer token/native secure storage. Không dùng JWT, `HttpSession` hoặc JWT tự chứa.
- Mật khẩu lưu bằng Argon2. Tên đăng nhập cán bộ và số điện thoại là bất biến/được kiểm tra theo story; chỉ mục duy nhất bảo đảm một tài khoản cho mỗi ID Zalo.
- Các bảng `domain`, `category`, `unit`, `user`, `credential`, `session`, `device_token` thuộc phạm vi account/catalog/core auth; không xóa cứng dữ liệu gốc. Khóa ngoại dùng `RESTRICT`.
- Đơn vị IN_SYSTEM chỉ chọn cho Cán bộ phòng ban. Không cho chuyển đơn vị còn cán bộ sang EXTERNAL; ẩn thay cho xóa.
- Phiên, danh mục và setting là dữ liệu cấu hình có use case riêng, mỗi use case ghi trong một giao dịch. Cập nhật session activity ngoài giao dịch chỉ-đọc của GET.
- Địa chỉ email/secret không xuất hiện trong response hay log. OpenAPI được sinh bởi backend và commit; client web/Mini App dùng API client sinh ra, mobile dùng Dart client sinh ra.
- Setting Admin sửa được và cấu hình triển khai không sửa qua UI. Giá trị mặc định thuộc seed/config, không nạp bằng Flyway.
- GET không được ghi dữ liệu nghiệp vụ hay lịch sử; ghi activity của phiên là exception riêng; mọi ghi nghiệp vụ/CONFIG dùng giao dịch use case một lần.

## UX & Interaction Patterns

- Web không dùng khung thẻ cho đăng nhập. Trình bày trang đầu theo vai trò sau đăng nhập; sai nền tảng và khóa tài khoản có thông báo rõ ràng.
- Màn đổi mật khẩu bắt buộc hiển thị trước các màn khác khi cờ đổi mật khẩu đang bật; lỗi hiển thị theo trường và giữ dữ liệu nhập.
- Mini App không có màn đăng nhập riêng: đăng nhập Zalo chạy ngầm. Lần đầu gửi mở cổng xác nhận số điện thoại, rồi bước đồng ý dữ liệu cá nhân; từ chối số điện thoại không cho gửi.
- Hồ sơ Mini App cho Người dân chỉnh họ tên và xem số điện thoại; hồ sơ cán bộ chỉ cho chỉnh họ tên, các trường vai trò/tài khoản/đơn vị do Admin quản lý.
- Màn quản trị web gồm tài khoản, danh mục, Đơn vị xử lý và setting. Luôn dùng xác nhận trước khóa tài khoản, ẩn dữ liệu và các thao tác bảo vệ; cho phép bỏ ẩn danh mục/đơn vị đã ẩn.
- Bố cục web thoáng, light mode, điều khiển 44px; Admin thấy cảnh báo khi Đơn vị IN_SYSTEM chưa có cán bộ; khóa tài khoản có hiện số Nhiệm vụ đang mở của cán bộ nếu dữ liệu Epic 4 đã sẵn sàng.

## Cross-Story Dependencies

- Story 1.1 cung cấp dữ liệu danh mục cho route Resident dùng ở Epic 2 và danh mục quản trị dùng ở Epic 12.
- Story 1.2 tạo Admin đầu tiên, phụ thuộc cấu hình triển khai và là tiền đề cho Story 1.3 và quản trị tài khoản.
- Story 1.3 sở hữu đăng nhập web, hồ sơ và đổi mật khẩu; Story 1.6 và 1.7 tái dùng cơ chế `/me/password`.
- Story 1.4 cung cấp tài khoản cán bộ cho Story 1.5, 1.6 và 1.12.
- Story 1.8 phải hoàn tất trước Story 1.9 và xác định tài khoản Zalo cho Mini App.
- Story 1.11 cung cấp danh mục cho luồng gửi Epic 2 và Gợi ý phân luồng Epic 12.
- Story 1.12 cung cấp Đơn vị cho tài khoản cán bộ, giao việc Epic 6 và phân luồng Epic 12.
- Story 1.14 đọc dữ liệu task/Nhiệm vụ thuộc Epic 4 nhưng chỉ khóa tài khoản và thông báo trong Epic 1; Story 4.11 cung cấp truy vấn số Nhóm khi khóa Cán bộ phường.
