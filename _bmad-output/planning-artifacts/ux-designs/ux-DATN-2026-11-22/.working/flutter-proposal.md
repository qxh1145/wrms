# Đề xuất phát triển app Flutter — Cán bộ phòng ban (nháp, 23/11/2026)

Nguồn: brain dump của chủ dự án (memlog 125-128) + `.working/source-digest-flutter.md` (gọi tắt `sdf`). Mọi mục ở đây là **đề xuất chờ duyệt**; chỉ mục đã duyệt mới vào memlog dạng `decision`. Ràng buộc do chủ dự án giao suy luận nên gắn `[ASSUMPTION]`.

## 0. Đối chiếu brain dump với nguồn

| Brain dump | Nguồn | Xử lý đề xuất |
| --- | --- | --- |
| Cán bộ phòng ban chủ yếu ngồi văn phòng, một số ra hiện trường | PRD §4: "nhận nhiệm vụ và xử lý ngoài hiện trường"; UJ-3 "làm việc ngoài hiện trường bằng điện thoại" (`sdf` §1) | Thiết kế cho hai bối cảnh: **văn phòng** (đọc, nhận/từ chối nhanh) và **hiện trường** (chụp Minh chứng, báo nguy hại). Không đổi PRD; ghi Open Question cho PRD nếu cần sửa định nghĩa vai trò |
| Nhận việc qua thông báo đẩy, hiện trong mục "khiếu nại cần xử lý" | FR-33, Story 9.7: push mở thẳng chi tiết Nhiệm vụ; thuật ngữ PRD là "Nhiệm vụ", không dùng "khiếu nại" | Tên mục: **"Cần xử lý"** (giống menu Web của Cán bộ phường); đối tượng gọi là "Nhiệm vụ" |
| Giống Mini App cho đồng bộ | Hướng B "Giấy kem", token của DESIGN.md; Mini App dùng zmp-ui (không chạy được trên Flutter) | Dùng lại token và hình dáng component của Mini App, dựng bằng UI kit Flutter (xem Q1) |
| Người ra hiện trường tự chụp | F-11: chưa rõ ai cầm máy | Coi người có tài khoản là người chụp Minh chứng và bấm báo nguy hại |

## 1. Ràng buộc suy luận `[ASSUMPTION]`

- **C-1. Nền tảng.** Chỉ điện thoại Android, dọc, APK cài tay (`sdf` §5.1). Khung thiết kế 360dp, kiểm ở 320dp (Mini App kiểm 375 và 320). Không thiết kế máy tính bảng hay ngang màn.
- **C-2. Hai bối cảnh dùng.**
  - Văn phòng: Wi-Fi ổn, ngồi bàn, đọc kỹ. Việc chính là đọc chi tiết và Nhận hoặc Từ chối.
  - Hiện trường: 4G chập chờn, đứng ngoài nắng, một tay cầm máy. Việc chính là chụp, nộp, báo nguy hại.
- **C-3. Ngoài nắng.** Chỉ light mode như hai spine. Chữ và icon đạt tương phản AA của token hiện có. Không dùng chữ `ink-secondary` cho thông tin bắt buộc đọc ngoài trời (Hạn chót, cảnh báo).
- **C-4. Một tay.** Nút chính nằm ở thanh cố định cuối màn (giống `button-primary` của Mini App, cao 52). Vùng chạm tối thiểu 48dp theo Android (Mini App dùng 44). Không đặt thao tác chính ở góc trên.
- **C-5. Sóng yếu.**
  - Nộp Minh chứng có bản nháp và hàng đợi theo nguồn (Story 8.2).
  - Đề xuất hàng đợi **tự gửi lại** khi có mạng, kèm nút "Thử lại" (đóng F-6).
  - Đề xuất báo nguy hại cũng giữ nháp trên máy, vì đây là việc an toàn (F-5; cần kiến trúc xác nhận).
  - Nhận và Từ chối không xếp hàng. Mất mạng thì báo lỗi, giữ chữ đã gõ.
- **C-6. Pin.**
  - Chỉ bật GPS khi camera đang mở. Không định vị nền.
  - Không đồng bộ nền ngoài hàng đợi Minh chứng.
  - Màn camera hiện trạng thái GPS ("Đang lấy vị trí…" hoặc "Đã có vị trí").
- **C-7. Quyền Android.**
  - Quyền thông báo (Android 13+): xin sau lần đăng nhập đầu, có màn giải thích trước. Không xin lúc vừa mở app.
  - Quyền camera và vị trí: xin đúng lúc bấm "Nộp Minh chứng" hoặc "Báo chất thải nguy hại", có câu giải thích trước.
  - Quyền bị từ chối vĩnh viễn: hiện nút mở Cài đặt.
- **C-8. Kênh thông báo Android.** Hai kênh:
  - "Nhiệm vụ": mức thường.
  - "An toàn — chất thải nguy hại": mức cao, có âm thanh, dùng cho `TASK_ON_HOLD` (và `TASK_RESUMED` nếu F-1 chốt mức cao).
- **C-9. Màn khóa.** Push chỉ có tiêu đề cố định (Story 9.7), nên màn khóa không lộ địa chỉ, lý do hay tên người. Đúng với máy có thể dùng chung.
- **C-10. Cỡ chữ hệ thống.** Theo NFR-7. Bố cục chịu được cỡ chữ 200%: dòng danh sách xuống hàng, không cắt Hạn chót.
- **C-11. Phiên dài.** Đề xuất phiên mobile 30 ngày để bấm push không phải đăng nhập lại (F-7; giá trị do kiến trúc chốt).
- **C-12. Cập nhật app.** Gặp 426 thì hiện màn chặn "Cần cập nhật app", kèm hướng dẫn lấy APK mới. Cách phát APK còn là Open Question.
- **C-13. Máy cũ, bộ nhớ ít.**
  - Ảnh nén ≤ 2 MB trước khi tải (nguồn).
  - Bản nháp lưu trong thư mục app.
  - Mỗi Nhiệm vụ một nháp.
  - Có nút "Bỏ bản nháp" cho nháp kẹt của Nhiệm vụ đã thu hồi (đóng F-16).

## 2. IA nháp — danh sách màn

| Id | Màn | Nhu cầu | Nguồn |
| --- | --- | --- | --- |
| F-1 | Đăng nhập | vào app, sai nền tảng, bị khóa | FR-2, Story 1.6 |
| F-2 | Đổi mật khẩu lần đầu | cờ phải đổi | Story 1.6 |
| F-3 | Mời bật thông báo | push Android 13+ | C-7 |
| F-4 | Cần xử lý | việc cần làm, mở từ push | brain dump, FR-42 |
| F-5 | Tất cả Nhiệm vụ | mọi trạng thái, lọc, quá hạn | FR-42, Story 7.1 |
| F-6 | Chi tiết Nhiệm vụ | ảnh trước, mô tả, bản đồ, Hạn chót, thành viên, Xác minh hiện trường, lịch sử trả lại, thanh thao tác | Story 7.2-7.4, 7.8, 8.5 |
| F-7 | Từ chối (sheet lý do) | lý do bắt buộc | FR-27 |
| F-8 | Camera Minh chứng | chụp trong app, GPS | FR-29, Story 8.1 |
| F-9 | Xem lại và nộp Minh chứng | ảnh, ghi chú, trạng thái chờ gửi | Story 8.1, 8.2 |
| F-10 | Báo chất thải nguy hại | ảnh + ghi chú bắt buộc | FR-51, Story 12.9 |
| F-11 | Thông báo | danh sách, chưa đọc | FR-44, Story 9.6 |
| F-12 | Hồ sơ | họ tên, Đơn vị, đổi mật khẩu, đăng xuất | Story 1.7 |
| F-13 | Cần cập nhật app | 426 | Story 0.14 |
| F-14 | Giải thích quyền camera/vị trí | xin quyền đúng lúc | C-7 |

Trạng thái của F-6 (không phải màn riêng): On Hold (dải đỏ "Dừng xử lý, không tiếp xúc chất thải"), đã đóng (rút gọn, không ảnh), thành viên không phải Trưởng nhóm (chỉ nút báo nguy hại), Declined chờ xét.

## 3. Hành trình nháp (tên giữ nguyên PRD)

- **UJ-3 (chính). Anh Tuấn dọn xong và bị trả lại một lần.** Phía hiện trường. Đỉnh chờ chọn (Q4 vòng sau).
- **Nhánh văn phòng (theo brain dump). Chị Thu nhận Nhiệm vụ lúc ngồi văn phòng.** Push tới → mở "Cần xử lý" → đọc → Nhận. Nhánh lỗi: để quá Hạn đọc, nhận nhắc chưa đọc (FR-63); nối với Web UJ-7. `[ASSUMPTION]`
- **UJ-4. Anh Tuấn từ chối một nhiệm vụ không đúng chuyên môn.** Từ chối kèm lý do → chờ xét → được báo kết quả.
- **UJ-9 nhánh 1. Anh Tuấn gặp kim tiêm ở bãi xà bần.** Bấm "Báo chất thải nguy hại" → dải đỏ → Cancelled → rời hiện trường.
- Nhánh phụ `[ASSUMPTION]`: lần đầu đăng nhập (UJ-6 phía app), mất sóng lúc nộp, thành viên Nhóm xử lý chỉ xem, gặp 426.

## 4. Nhãn trạng thái phía Người nhận (nháp, nếu Q3 chọn nhãn riêng)

| Gốc | Nhãn Web (W12) | Nhãn app đề xuất |
| --- | --- | --- |
| Assigned | Đã giao | Chờ nhận |
| Accepted | Đã nhận | Đang xử lý |
| Declined chưa xét | Người nhận từ chối | Chờ xét từ chối |
| Declined đã đóng | Người nhận từ chối | Đã từ chối |
| Submitted | Chờ nghiệm thu | Chờ nghiệm thu |
| Approved | Đã duyệt | Đã duyệt |
| Returned | Bị trả lại | Bị trả lại |
| Cancelled | Đã thu hồi | Đã thu hồi |
| On Hold | Tạm dừng | Tạm dừng |
| (suy ra) quá hạn | quá hạn | quá hạn |
| (máy) Minh chứng chờ gửi | — | Minh chứng chờ gửi |
