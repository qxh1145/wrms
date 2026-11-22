# Việc hoãn lại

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
