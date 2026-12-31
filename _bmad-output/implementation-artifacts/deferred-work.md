# Việc hoãn lại

- source_spec: `_bmad-output/implementation-artifacts/spec-1-6-dang-nhap-dang-xuat-app-mobile.md`
  summary: Chạy `MobileAuthLoginLogoutIT` (và regen OpenAPI từ Springdoc) khi Docker Desktop daemon sẵn sàng.
  evidence: IT đã viết nhưng chưa chạy trên máy implement vì Docker API không kết nối được; unit test Docker-free đã phủ nhánh chính.
- source_spec: `_bmad-output/implementation-artifacts/spec-1-6-dang-nhap-dang-xuat-app-mobile.md`
  summary: Sửa generated Dart/TS AuthApi.logout khi body optional null bị `jsonEncode(null)` + Content-Type JSON; AuthSession hiện dùng Dio thô nên chưa bị.
  evidence: Review blind/edge/verification-gap; client sinh ra vẫn lệch encode — cần fix generator template hoặc wrapper khi chuyển sang generated API.
- source_spec: `_bmad-output/implementation-artifacts/spec-1-6-dang-nhap-dang-xuat-app-mobile.md`
  summary: M6 — khi phiên hết hạn/bị thu hồi (401), `AuthSession._clearToLogin()` chỉ xóa token local; bản ghi `device_token` của máy vẫn gắn tài khoản cũ trên server và `PushService.backendRegisteredToken` chưa được reset. Cần hủy liên kết FCM token (gọi `deleteToken()` của Firebase và/hoặc endpoint unregister không cần phiên, hoặc để lần đăng nhập sau gắn lại) khi tích hợp Firebase thật.
  evidence: Review Story 1.6 (`auth_session.dart` `_clearToLogin`). Story 1.6 chưa có Firebase: mặc định `FakeDeviceTokenRegistrar` nên chưa có token thật nào lên backend; hiện chỉ logout chủ động gửi `deviceToken` (khi registrar là backend). Không implement Firebase trong Story 1.6.
- source_spec: `_bmad-output/implementation-artifacts/spec-1-6-dang-nhap-dang-xuat-app-mobile.md`
  summary: M6 — đổi mặc định `ShellScope` sang `HttpDeviceTokenRegistrar(api.dio)` cùng lúc thay `FakePushTokenSource` bằng nguồn FCM thật.
  evidence: Review Story 1.6: `FakePushTokenSource` luôn trả `fake-fcm-token`, nên registrar HTTP mặc định sẽ ghi token giả vào `device_token`. Endpoint `POST /api/v1/assignee/device-token` và `HttpDeviceTokenRegistrar` đã sẵn sàng và có test.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-1-kiem-chung-dang-nhap-zalo.md`
  summary: Thêm kiểm tra trong `--selftest` rằng ba request S4 đặt proof đúng chỗ theo nhãn (`header-proof` có header, `query-proof` có tham số query, `no-proof` không có).
  evidence: Selftest chỉ kiểm HMAC; nếu proof gắn nhầm builder thì mọi lệnh Verification vẫn qua nhưng S4 ghi sai. Cần tách việc dựng request ra khỏi `callGraph`.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-1-kiem-chung-dang-nhap-zalo.md`
  summary: Thêm kiểm tra rằng một biến thể Graph lỗi mạng hay timeout không làm hỏng kết quả của hai biến thể còn lại.
  evidence: Chạy tay với proxy hỏng chỉ cho thấy cả ba cùng lỗi mà response vẫn 200; chưa có ca chỉ một biến thể lỗi.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-2-kiem-chung-anh-sdt-vi-tri-exif.md`
  summary: `maskInfo` của spike chỉ che các khóa `number`, `latitude`, `longitude` khi chúng đúng dạng mong đợi; nếu Graph trả dạng khác (số có dấu cách hoặc `+84 …`, khóa khác, số mũ) thì số điện thoại hoặc tọa độ có thể lọt ra màn hình.
  evidence: Mức medium, chưa kiểm. Tài liệu Graph cho `number` là chuỗi chữ số, tọa độ là chuỗi thập phân. Lần chạy S2 đầu tiên sẽ trả lời: thân `/v2.0/me/info` thật có đúng dạng đó không; nếu không đúng thì chuyển sang danh sách khóa cho phép.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-2-kiem-chung-anh-sdt-vi-tri-exif.md`
  summary: Dạng phản hồi của `/spike/upload-zalo` (`error`/`message`/`data.urls`/`ticket`) mới chỉ kiểm bằng curl chạy tay, selftest không kiểm.
  evidence: Reviewer verification-gap đã kiểm: viết sai `info.substring(1)` thì selftest vẫn qua. Muốn kiểm tự động phải tách handler ra hoặc giả lập HttpExchange, tốn công hơn giá trị của spike.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-2-kiem-chung-anh-sdt-vi-tri-exif.md`
  summary: Story riêng — xin Zalo duyệt quyền `getPhoneNumber`, `getLocation` cho Mini App `2834270151776967659` và ghi kết quả (ngày gửi, ngày trả lời, duyệt/từ chối, lý do) vào dòng S2 xét duyệt của `spikes/zalo-login/KET-QUA.md`.
  evidence: Tách khỏi Story 0.2 ngày 22/11/2026 theo quyết định người dùng. Zalo chỉ xét quyền cùng một phiên bản gửi xét duyệt (`zmp deploy -t` rồi gửi ở Danh sách phiên bản), và chỉ cho gửi khi Mini App đã xác thực chủ sở hữu (loại hình Doanh nghiệp/Hộ kinh doanh, qua OA đã xác thực hoặc tài liệu KYB). Trang Quản lý xác thực đang báo "Chưa được xác thực". Cần quyết định trước: đơn vị nào đứng tên xác thực, có OA hay giấy tờ nào; giao diện bản gửi phải đủ để qua tiêu chí UI/UX của Zalo. Các bước đã ghi ở `spikes/zalo-login/README.md` mục 7.5.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-3-kiem-chung-ban-do-workspace-ban-nhap.md`
  summary: S7 chưa thử Mini App phụ thuộc một gói `workspace:*` anh em (ví dụ kiểu sinh từ `contracts/openapi.json`) khi `zmp build`/`zmp deploy` đóng gói.
  evidence: Chưa kiểm (maybe-false, nếu đúng là medium). Bộ spike chỉ đặt Mini App cạnh gói React 19, không import gói nào ngoài `mini-app/`; cần thêm một gói `workspace:*` vào Mini App rồi build và deploy để biết Vite `fs.allow` và zmp-cli có xử lý symlink không.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-3-kiem-chung-ban-do-workspace-ban-nhap.md`
  summary: Phương án dự phòng S6 "Leaflet 1.9.4 với lớp raster" chưa nêu nguồn tile, điều khoản và chi phí.
  evidence: Có từ kiến trúc (ARCHITECTURE-SPINE, rủi ro S6), không do Story 0.3. Máy chủ tile công khai của OSM không cho lưu lượng app chính thức, nên phương án chưa dùng được như đang ghi. **Đã đóng 29/12/2026:** phương án dự phòng đọc file PMTiles tự host của dự án (AD-21, S6; `sprint-change-proposal-2026-12-29.md`).
- source_spec: `_bmad-output/implementation-artifacts/spec-0-13-vo-zalo-mini-app-s7.md`
  summary: Pin `zmp-cli@4.0.7` làm dependency workspace để chứng minh CLI nằm trong pnpm, không chỉ Vite build.
  evidence: S7 local đã PASS với `vite build` + `workspace:*`; spike và đợt này dùng CLI toàn cục. Deploy và kiểm trên điện thoại vẫn Chưa kiểm.
- source_spec: `_bmad-output/planning-artifacts/epics.md` (Story 1.3 — `SCRUM-31`)
  summary: Khóa đăng nhập tạm 15 phút (`429 LOGIN_LOCKED`) sau 5 lần sai mật khẩu có thể cho phép phân biệt username tồn tại đã bị khóa với username không tồn tại (`401 UNAUTHENTICATED`).
  evidence: Chấp nhận đánh đổi theo đúng AC 3 của Story 1.3 (bắt buộc báo rõ tài khoản tạm khóa 15 phút sau 5 lần sai mật khẩu). Đã cân bằng thời gian xử lý bằng `verifyDummyPassword` (Argon2id giả) ở nhánh đang bị khóa và giới hạn tần suất theo IP (`/64` cho IPv6) qua `LoginRateLimiter`. Nếu về sau yêu cầu bảo mật đổi sang không lộ trạng thái khóa, hợp nhất phản hồi khóa về `401` cùng thông báo chung.
- source_spec: `_bmad-output/implementation-artifacts/spec-1-9-dang-ky-tai-khoan-bang-so-dien-thoai.md`
  summary: SELF_ENTRY của Story 1.9 vẫn deferred: giữ AC/PRD/Architecture, chưa implement UI tự nhập, chuẩn hóa số tự nhập, hay cho process chạy khi `CFRMS_RESIDENT_PHONE_SOURCE=SELF_ENTRY`.
  evidence: Q11 ngày 31/12/2026. Đợt này chỉ ZALO; cấu hình SELF_ENTRY làm startup fail.
- source_spec: `_bmad-output/implementation-artifacts/spec-1-9-dang-ky-tai-khoan-bang-so-dien-thoai.md`
  summary: O1 CHECK `registered_at` kéo theo `phone`; O2 đổi tên LoginRateLimiter; O3 cờ đã đăng ký offline (Story 2.8); O4 ghi mã Graph thật vào KET-QUA.md sau kiểm thiết bị; O5 đưa rate limit lên trước bước đọc JSON.
  evidence: Các mục tùy chọn trong spec 1.9, không cần cho AC đợt ZALO.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-2-kiem-chung-anh-sdt-vi-tri-exif.md`
  summary: `maskInfo` của spike vẫn chỉ dùng cho spike; code thật Story 1.9 không log số điện thoại, token hay thân Graph.
  evidence: Spec 1.9 yêu cầu xử lý maskInfo cho code thật — production Graph client chỉ log mã/trạng thái. Spike 0.2 không sửa.
