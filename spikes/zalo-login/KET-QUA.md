# Kết quả spike Story 0.1: đăng nhập Zalo

Cách chạy: [`README.md`](README.md).

**Quy tắc:** nếu S0 `Không đạt` thì dừng mọi story phụ thuộc đăng nhập Zalo (Story 0.2, 0.3, 0.13 và FR-1 của Epic 1), hỏi Zalo, và đưa FR-1 về cho nhóm xét. Không có phương án dự phòng nào còn thỏa FR-1 (AD-6 quy tắc 5).

## Thông tin lần chạy

| Mục | Giá trị |
| --- | --- |
| Ngày chạy | `22/11/2026` |
| Người chạy | `<họ tên>` |
| Người đứng tên Zalo App / Mini App (M6) | `Trần Anh Quân` |
| Mini App ID | `2834270151776967659` |
| Zalo App ID | `3500279034128203381` |
| `zmp-sdk` | `2.53.4` (theo `mini-app/pnpm-lock.yaml`) |
| `zmp-cli` | `4.0.7` |
| Điện thoại | `iPhone 13 , ios 18.7` |
| Phiên bản Zalo | `<x.y.z>` |
| Cách mở Mini App | Deploy Development `zdev-fa897b20` (22/11/2026, quota 1/300). Lý do: quét QR của `zmp start -D` (zmp-cli 4.0.7) trên iPhone 13 / iOS 18.7 thì kẹt ở màn khởi động; log dev server cho thấy Zalo không gọi tới tunnel `*.mini.123c.vn` lần nào |

## Kết quả

Trạng thái: `Đạt` / `Không đạt` / `Chưa chạy`.

| Điểm | Câu hỏi | Trạng thái | Bằng chứng | Phương án chọn |
| --- | --- | --- | --- | --- |
| S0 | `getAccessToken` trên bản Development, backend gọi `/v2.0/me` nhận được `id` | Đạt | Lần 1 (22/11/2026, `zdev-fa897b20`): `Lỗi: Login failed: Zalo app has not been activated`; lỗi ở bước SDK, backend không nhận POST. <br> Lần 2 (22/11/2026, sau khi kích hoạt Zalo App `3500279034128203381`): log backend `OPTIONS` rồi `POST /spike/zalo/me origin=https://h5.zdn.vn`; Graph trả `{"error":0,"message":"Success","id":"…2591","is_sensitive":false}` | Mini App gọi `getAccessToken`, gửi token lên backend; backend gọi `GET https://graph.zalo.me/v2.0/me?fields=id` lấy `id`, không tin `id` từ client |
| S3 | Điện thoại gọi backend trên máy dev: IP LAN, ngrok | Đạt | IP LAN: chưa thử <br> ngrok: Ping từ iPhone qua `https://<tên>.ngrok-free.dev` thành công; log backend `OPTIONS /spike/ping origin=https://h5.zdn.vn` rồi `GET /spike/ping origin=https://h5.zdn.vn` (22/11/2026) | ngrok (HTTPS), gửi header `ngrok-skip-browser-warning` |
| S4 | `appsecret_proof`: biến thể nào nhận `id` (`header-proof`, `no-proof`, `query-proof`) | Đạt | Cùng lần bấm ở S0 lần 2, cả ba HTTP 200 và cùng `id` `…2591`: <br> header-proof: `error 0, Success` <br> no-proof: `error 0, Success` <br> query-proof: `error 0, Success` <br> Kết luận: với Zalo App này, Graph **không bắt buộc** `appsecret_proof` (trái tài liệu "bắt buộc từ 01/01/2024"). Vì Graph nhận cả khi thiếu proof nên **chưa kiểm được** công thức proof có đúng không | Vẫn gửi proof ở header `appsecret_proof` (HMAC-SHA256 hex, khóa App Secret, dữ liệu access token) như tài liệu; không dựa vào việc Graph đang bỏ qua proof |
| S5 | Origin thật webview gửi tới backend | Đạt | `origin` backend nhận: `https://h5.zdn.vn` (bản deploy Development `zdev-fa897b20`, iPhone 13 / iOS 18.7, 22/11/2026) <br> `Trang:` trên màn hình: | Danh sách CORS cho `deploy/`: `https://h5.zdn.vn`. Dev server của zmp-cli còn cho phép `zbrowser://h5.zdn.vn` (chưa quan sát trên máy thật) |

## Ghi chú

- Graph trả HTTP 200 cả khi từ chối; phân biệt bằng `body` có `id` hay `error`. Thử với token giả từ máy dev (22/11/2026): cả ba biến thể trả `{"error":452,"message":"Session key invalid..."}`, tức backend gọi tới Graph được.
- Che token và secret trong mọi bằng chứng; `id` Zalo chỉ giữ 4 ký tự cuối.
