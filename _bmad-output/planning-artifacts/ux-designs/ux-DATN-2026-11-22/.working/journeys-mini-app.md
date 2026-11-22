# Hành trình Mini App (Người dân) — bản làm việc

Nguồn: `prd.md#3.3 UJ-1, UJ-8, UJ-9` (nhân vật hư cấu, `[ASSUMPTION]` của PRD). Người dùng chốt 22/11: dùng nguyên UJ-1.

## UJ-1. Chị Lan báo một đống xà bần đổ trộm và biết nó đã được dọn

Chị Lan bán hàng ở chợ, đã có tài khoản Người dân.

| # | Nhịp | Màn hình |
| --- | --- | --- |
| 1 | Đi ngang bãi đất trống gần nhà, thấy xà bần lẫn nệm cũ mới đổ trộm | — |
| 2 | Mở Mini App | Trang chủ tổng hợp |
| 3 | Chọn Lĩnh vực "Rác và vệ sinh môi trường", Loại "Đổ rác, xà bần trái phép"; lưu ý an toàn hiện (Lĩnh vực thí điểm) | Gửi — bước Loại |
| 4 | Chụp hai ảnh | Gửi — bước Ảnh |
| 5 | Gõ một dòng mô tả | Gửi — bước Mô tả |
| 6 | App lấy vị trí từ GPS, hiện ghim trên bản đồ để chị xác nhận | Gửi — bước Vị trí |
| 7 | Đồng ý cho phường xử lý ảnh và vị trí, rồi gửi | Đồng ý xử lý dữ liệu |
| 8 | App báo đã nhận ngay, không chờ AI | Xác nhận đã nhận |
| 9 | Hai ngày sau mở Mini App, thấy thông báo phản ánh chuyển In Progress | Trang chủ / Thông báo |
| 10 | **Đỉnh:** thấy Completed kèm ảnh hiện trường sau khi dọn | Chi tiết phản ánh |

Edge case (UJ-1): ảnh chụp hôm qua, GPS tắt → lấy vị trí từ EXIF nếu còn, không thì yêu cầu ghim → ngoài phường Hòa Xuân thì không cho gửi, giải thích lý do. (Spine S10: EXIF chỉ có với ảnh chọn từ album.)

## Nhánh phụ đã có trong PRD

- UJ-8 (edge): anh Khoa báo "Nước sông, hồ đổi màu, cá chết" → Nhóm bị đóng "Ngoài thẩm quyền", anh nhận thông báo kèm ghi chú "đã báo tổng đài 1022 của thành phố".
- UJ-8: chị Mai báo "Karaoke, loa kéo" lúc 23:20 → Completed sau khi nghiệm thu, chị được báo.
- UJ-9: cô Hoa báo rác có kim tiêm, can hóa chất; chụp từ xa theo lưu ý an toàn → nhận thông báo có chất thải nguy hại, không tự tiếp xúc → Completed kèm ảnh sau xử lý.

## Nhánh phụ UJ-1 (người dùng duyệt 22/11, đều `[ASSUMPTION]`)

- **1a. Lần đầu dùng.** Trang chủ trống → bấm gửi → màn giải thích vì sao xin số điện thoại → Zalo hỏi quyền (`getPhoneNumber`) → đồng ý xử lý dữ liệu (mục đích, ai xem, ẩn/xóa 90 ngày, tọa độ đi tới Google Maps) + họ tên tùy chọn (sửa sau ở Hồ sơ) → vào bước Loại. Từ chối chia sẻ số → không gửi được, giải thích, cho thử lại.
- **1b. Mất mạng.** Sóng yếu ở bãi đất trống, bấm Gửi thì mất mạng → app giữ bản nháp (chữ, vị trí, ảnh đã tải lên; ảnh chưa tải phải chọn lại, theo S8) → về nhà mở app, Trang chủ báo có bản nháp chưa gửi → gửi lại, không tạo trùng (Idempotency-Key).
- **1c. Sau đỉnh.** Thấy ảnh trước/sau, chị chấm sao một lần (FR-45, cắt được) → mở "Phản ánh của tôi" từ Trang chủ để xem các phản ánh cũ.
- **1d. Phản ánh khác.** Một phản ánh khác nhận Yêu cầu bổ sung → chị trả lời bằng chữ và ảnh (FR-21, cắt được). Một phản ánh nữa bị từ chối → chị đọc lý do trong Chi tiết phản ánh.

## Bảng đóng IA (mỗi màn có hành trình đi tới)

| Màn | Hành trình |
| --- | --- |
| Trang chủ tổng hợp | UJ-1 #2, #9; 1a (trống); 1b (bản nháp); 1c |
| Đăng ký lần đầu (số điện thoại + đồng ý + họ tên tùy chọn) | 1a |
| Gửi — B1 Loại (+ lưu ý an toàn) | UJ-1 #3; UJ-9 |
| Gửi — B2 Ảnh + mô tả | UJ-1 #4-5 |
| Gửi — B3 Vị trí (GPS / EXIF / ghim; ngoài phường) | UJ-1 #6 + edge |
| Gửi — B4 Xem lại và Gửi | UJ-1 #7 |
| Xác nhận đã nhận (+ địa chỉ) | UJ-1 #8; 1b |
| Thông báo | UJ-1 #9; UJ-8; UJ-9; 1d |
| Phản ánh của tôi | 1c |
| Chi tiết phản ánh (dòng thời gian, trước/sau, sao, Closed, nguy hại, Rejected) | UJ-1 #10; 1c; 1d; UJ-8; UJ-9 |
| Trả lời Yêu cầu bổ sung | 1d |
| Hồ sơ | 1a |

## Màn hình chưa có hành trình đi tới (surface closure, trước khi duyệt nhánh)

- Đăng ký lần đầu (xin số điện thoại, FR-1) — UJ-1 giả định chị Lan đã có tài khoản.
- Phản ánh của tôi — danh sách đầy đủ (FR-31).
- Hồ sơ (họ tên, số điện thoại).
- Bản nháp khi mất mạng (NFR-10).
- Trả lời Yêu cầu bổ sung (FR-21, cắt được).
- Đánh giá sao sau Completed (FR-45, cắt được).
- Phản ánh bị từ chối (Rejected, kèm lý do).

## Điểm lệch cần chốt

- FR-8: đồng ý "trước khi gửi phản ánh đầu tiên" và khi đổi phiên bản; UJ-1 đặt bước đồng ý trong luồng gửi dù chị Lan đã có tài khoản.
