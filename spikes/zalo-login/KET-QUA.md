# Kết quả spike Story 0.1: đăng nhập Zalo

Cách chạy: [`README.md`](README.md).

**Quy tắc:** nếu S0 `Không đạt` thì dừng mọi story phụ thuộc đăng nhập Zalo (Story 0.2, 0.3, 0.13 và FR-1 của Epic 1), hỏi Zalo, và đưa FR-1 về cho nhóm xét. Không có phương án dự phòng nào còn thỏa FR-1 (AD-6 quy tắc 5).

## Thông tin lần chạy

| Mục | Giá trị |
| --- | --- |
| Ngày chạy | `<dd/mm/yyyy>` |
| Người chạy | `<họ tên>` |
| Người đứng tên Zalo App / Mini App (M6) | `<họ tên>` |
| Mini App ID | `2834270151776967659` |
| Zalo App ID | `<điền>` |
| `zmp-sdk` | `2.53.4` (theo `mini-app/pnpm-lock.yaml`) |
| `zmp-cli` | `<zmp --version>` |
| Điện thoại | `<hãng, model, Android/iOS + phiên bản>` |
| Phiên bản Zalo | `<x.y.z>` |
| Cách mở Mini App | `zmp start -D` / deploy Development (ghi lý do) |

## Kết quả

Trạng thái: `Đạt` / `Không đạt` / `Chưa chạy`.

| Điểm | Câu hỏi | Trạng thái | Bằng chứng | Phương án chọn |
| --- | --- | --- | --- | --- |
| S0 | `getAccessToken` trên bản Development, backend gọi `/v2.0/me` nhận được `id` | Chưa chạy | | |
| S3 | Điện thoại gọi backend trên máy dev: IP LAN, ngrok | Chưa chạy | IP LAN: <br> ngrok: | |
| S4 | `appsecret_proof`: biến thể nào nhận `id` (`header-proof`, `no-proof`, `query-proof`) | Chưa chạy | header-proof: <br> no-proof: <br> query-proof: | |
| S5 | Origin thật webview gửi tới backend | Chưa chạy | `origin` backend nhận: <br> `Trang:` trên màn hình: | Danh sách CORS cho `deploy/`: |

## Ghi chú

- Graph trả HTTP 200 cả khi từ chối; phân biệt bằng `body` có `id` hay `error`. Thử với token giả từ máy dev (22/11/2026): cả ba biến thể trả `{"error":452,"message":"Session key invalid..."}`, tức backend gọi tới Graph được.
- Che token và secret trong mọi bằng chứng; `id` Zalo chỉ giữ 4 ký tự cuối.
