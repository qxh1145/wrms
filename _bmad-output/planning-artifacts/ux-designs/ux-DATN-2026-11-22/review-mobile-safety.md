# Review phần Mobile (Flutter) — lens An toàn và mất mạng

Ngày 23/11/2026. Review đối kháng, chỉ đọc; không sửa `DESIGN.md`, `EXPERIENCE.md`, `.memlog.md`.

**Phạm vi:** tiểu mục `### Mobile` của `EXPERIENCE.md` (Foundation, IA, Voice and Tone, Component Patterns, State Patterns, Interaction Primitives, Key Flows, Responsive & Platform, Copy Deck, Open Questions) và của `DESIGN.md` (Khung màn, Nhiệm vụ, Hiện trường, Sổ giả định A20–A33).

**Nguồn đối chiếu:** `.working/source-digest-flutter.md` (F-1..F-16); PRD FR-33, FR-42, FR-51–FR-53, NFR-6, NFR-10, §4; `epics.md` Story 0.14, 1.6, 6.5, 8.1, 8.2, 9.7, 12.9, 12.10, 12.15–12.17; `ARCHITECTURE-SPINE.md` AD-10, AD-14, AD-19, AD-20, A5.

**Quyết định của chủ dự án được coi là ràng buộc.** Review không chất vấn chúng, chỉ chỉ ra chỗ đặc tả còn hở. Các quyết định đó gồm: báo nguy hại không cần GPS, hàng đợi tự gửi lại, giữ nháp báo nguy hại, hai kênh thông báo, ĐỈNH UJ-3 là Minh chứng tự gửi, câu dải đỏ của ĐỈNH UJ-9 nhánh 1, và C-1..C-13.

**Quy ước vị trí:** `EXP:L…` là dòng của `EXPERIENCE.md`, `DES:L…` là dòng của `DESIGN.md` (bản 23/11).

---

## Kết luận chung

**Chưa đủ an toàn để dựng phần hiện trường.** Phần văn phòng (đọc, Nhận, Từ chối, 409 khi đua với Web, đăng nhập, sai nền tảng) đã chặt. Phần hiện trường thì hở. Cả hai phát hiện nghiêm trọng nhất có chung một gốc: **mọi tín hiệu dừng trên app chỉ hiện sau khi backend trả thành công.** Khi mất sóng, đúng lúc đứng cạnh chất thải, app không bảo người dùng dừng. App còn có thể làm mất báo cáo nguy hại một cách im lặng. Sau một lần khởi động lại lúc không có sóng, người dùng không tới được nút báo.

Bốn nhóm vấn đề:

1. **Báo nguy hại khi mất mạng chưa có trạng thái trên máy.** Không có khối "chờ gửi" cho báo nguy hại, không có lệnh dừng tại chỗ. Thứ tự gửi so với Minh chứng chưa định, và Minh chứng gửi trước thì báo nguy hại gặp 409. Đăng xuất xóa nháp báo nguy hại mà không hỏi.
2. **Tín hiệu dừng dựa hết vào push.** Push có thể tắt im lặng (Để sau, tắt kênh, máy diệt app chạy nền). Chi tiết Nhiệm vụ không tự tải lại, và On Hold không ngắt màn chụp ảnh đang mở.
3. **Hàng đợi Minh chứng không phân loại lỗi.** Chỉ có 409 và `UPLOAD_EXPIRED` được định nghĩa. Mọi lỗi khác (400, 401, 404, 413, 429, 426) hoặc lặp gửi mãi, hoặc nằm yên trong khi câu "Sẽ tự gửi khi có mạng" vẫn hiện.
4. **Mâu thuẫn trong chính spine trên đường an toàn.** UJ-9 #5 tả một thông báo không có trong bảng thông báo. Câu "rời hiện trường" chỉ hiện ở bước Đã thu hồi, không hiện ở bước Tạm dừng. Màn 426 chặn luôn cả việc báo nguy hại.

**Đã làm tốt:**
- Dải đỏ không đóng được, không tắt bằng "đã đọc".
- Nút báo nguy hại tách khỏi thanh đáy và có cho thành viên.
- Cùng `Idempotency-Key` cho mọi lần gửi lại.
- Nháp kẹt không tự xóa; Bỏ bản nháp có hộp xác nhận.
- Payload push không lộ gì trên màn khóa.
- Có hai kênh thông báo.
- Nhận và Từ chối không xếp hàng.
- 409 của Nhận và Từ chối có tải lại.

**Số phát hiện:** 2 critical · 8 high · 14 medium · 6 low.

| # | Mức | Tiêu đề |
| --- | --- | --- |
| C1 | critical | Báo nguy hại khi mất mạng không có trạng thái trên máy, không có lệnh dừng, có thể mất báo cáo |
| C2 | critical | Mở app lúc không có sóng thì không tới được nút báo nguy hại (và nút Nộp Minh chứng) |
| H1 | high | On Hold không ngắt màn Chụp ảnh, Nộp Minh chứng, Báo nguy hại, sheet Từ chối đang mở |
| H2 | high | Chi tiết Nhiệm vụ không tải lại khi app trở lại tiền cảnh hay trước khi mở máy ảnh |
| H3 | high | Tín hiệu dừng chỉ đi qua push, mà push có thể tắt im lặng |
| H4 | high | Dải đỏ Tạm dừng thiếu "rời hiện trường"; chỉ dẫn mạnh hơn lại đến muộn hơn (F-10) |
| H5 | high | UJ-9 #5 tả thông báo không tồn tại (kênh An toàn, tiêu đề `mobile.hazard.leave` khi xác nhận Cờ) |
| H6 | high | Ngõ cụt: ở Chờ nghiệm thu không báo được nguy hại, app không chỉ cách khác |
| H7 | high | Hàng đợi không phân loại lỗi; "Sẽ tự gửi khi có mạng" sai ở nhiều trạng thái |
| H8 | high | Màn 426 chặn cả báo nguy hại lẫn xem Nhiệm vụ Tạm dừng, ở mỗi lần phát hành có enum mới |
| M1 | medium | Ảnh đang chụp chưa thành nháp bị mất khi app chết, khi rời app, khi gặp 401 hoặc 426 |
| M2 | medium | Sau khi gửi thành công, app tự đặt chip thay vì đọc lại server; có thể giấu dải đỏ |
| M3 | medium | Bản nháp không gắn với tài khoản trên máy dùng chung |
| M4 | medium | "Nhận Nhiệm vụ" một chạm và không đảo ngược được |
| M5 | medium | Nút báo nguy hại bị khối lý do dài đẩy xuống xa |
| M6 | medium | Chụp ảnh báo nguy hại không có chỉ dẫn đứng xa, không phóng to được |
| M7 | medium | Câu chữ hứa sai: "được báo ngay", "phiên đã hết", "bản nháp vẫn được giữ", "Đã tải lại" |
| M8 | medium | Nhận biết "thu hồi vì nguy hại" bằng cách so chuỗi lý do |
| M9 | medium | Hạn chót trôi qua khi nháp chưa gửi; người dùng tưởng đã nộp |
| M10 | medium | Không rõ Nhiệm vụ của thành viên (và Tạm dừng của thành viên) có lên Cần xử lý không |
| M11 | medium | Vị trí cũ hoặc sai số lớn vẫn hiện "Đã có vị trí" |
| M12 | medium | Báo nguy hại thứ hai khi Cờ đang Chờ xác nhận bị 409, không được ghi thêm nguồn (FR-51 vs Story 12.9) |
| M13 | medium | Bộ nhớ đầy: "đã lưu trên máy" có thể sai |
| M14 | medium | Lệnh gửi treo không có thời hạn, Back bị khóa |
| L1 | low | Bảng vòng đời: sau gỡ Cờ, nút nguy hại ghi "Hiện" cả khi trạng thái trước là Chờ nghiệm thu |
| L2 | low | Thông báo cũ còn trên khay và push tới sai thứ tự |
| L3 | low | Đổi mật khẩu bắt buộc bị ngắt giữa chừng |
| L4 | low | `IDEMPOTENCY_KEY_REUSED` chưa có cách hiện; nội dung chưa khóa sau lần gửi đầu |
| L5 | low | "Đã gửi Minh chứng" khi gửi nền không nói Nhiệm vụ nào |
| L6 | low | Thấy dấu hiệu nguy hại trong ảnh trước lúc ở văn phòng: không có đường báo |

---

## Critical

### C1. Báo nguy hại khi mất mạng không có trạng thái trên máy, không có lệnh dừng, có thể mất báo cáo

**Vị trí:**
- `EXP:L1340`, Interaction Primitives, Báo chất thải nguy hại, gạch "Mất mạng khi gửi".
- `EXP:L858`, `mobile-evidence-review`, Trạng thái, "Mất mạng…".
- `EXP:L863-871`, `mobile-pending-evidence`: chỉ cho Minh chứng.
- `EXP:L1108-1120`, State Patterns, Vòng đời Nhiệm vụ trên app: không có hàng cho nháp báo nguy hại.
- `EXP:L1164` và Copy Deck `mobile.modal.logout-draft` (`EXP:L2368`).
- Copy Deck `mobile.msg.queued` (`EXP:L2334`); Key Flows UJ-9 nhánh 1 #3 (`EXP:L1765`).

**Kịch bản hỏng:**

1. *Không có lệnh dừng.* Anh Tuấn ở bãi sóng yếu, thấy kim tiêm, báo ở Mobile-10, gửi thì mất sóng. App hiện snackbar `mobile.msg.queued` biến thể nguy hại: "đã lưu trên máy và sẽ tự gửi khi có mạng". Câu này không bảo dừng. Spine không nói app về màn nào. Dải đỏ chỉ hiện "ngay sau khi gửi" thành công (`EXP:L1338`), nên Mobile-6 vẫn là Đang xử lý, vẫn có "Nộp Minh chứng…" và nút báo nguy hại. Người dùng không thấy chữ "Dừng xử lý" ở đâu cả. Thành viên còn lại không nhận được gì cho tới khi máy anh Tuấn có sóng.
2. *Mất báo cáo vì thứ tự gửi.* Trước đó Nhiệm vụ đã có Minh chứng chờ gửi. Khối `mobile-pending-evidence` hiện, còn nút báo nguy hại vẫn hiện vì nó đứng trên khối đó. Có sóng lại, hàng đợi gửi Minh chứng trước, Nhiệm vụ sang Submitted. Báo nguy hại gửi sau thì bị 409, vì Story 12.9 trả 409 khi Nhiệm vụ ở Submitted. Theo `EXP:L859`, ảnh thành "nháp kẹt", nhưng không component nào hiện nháp kẹt của báo nguy hại. Kết quả: báo cáo biến mất khỏi mắt người dùng, Nhóm không bị tạm dừng, Cán bộ phụ trách thấy Minh chứng và có thể duyệt.
3. *Báo trùng.* Nút vẫn hiện nên anh bấm báo lại. App tạo nháp thứ hai với khóa mới. Một lần thành công, lần kia bị 409 và kẹt mà không ai thấy.
4. *Mất khi đăng xuất.* Hộp `mobile.modal.logout-draft` chỉ hỏi "khi còn Minh chứng chờ gửi". Nháp báo nguy hại bị xóa mà không hỏi.

**Nguồn:**
- PRD §4: Cán bộ phòng ban "báo qua app (FR-51) và dừng việc". Việc dừng không phụ thuộc server.
- Story 12.9: route trả 409 ở Submitted.
- FR-42: nút chỉ có ở Assigned, Accepted, Returned.
- Quyết định giữ nháp báo nguy hại và tự gửi (C-5, MB2) là ràng buộc; lỗ hổng nằm ở chỗ chưa đặc tả trạng thái của nháp đó.

**Sửa:**
- Thêm trạng thái "Báo nguy hại chờ gửi" ở bảng Vòng đời (`EXP:L1108`) và một component riêng, hoặc biến thể nguy hại của `mobile-pending-evidence`. Vừa có nháp thì Mobile-6 hiện ngay một dải nền đặc `{colors.status-rejected}`. Dòng đầu là câu dừng đã duyệt (`web.hazard.onhold`). Dòng sau là id mới, ví dụ `mobile.hazard.queued`: "Báo cáo chưa tới Cán bộ phụ trách; app sẽ gửi khi có mạng. Báo trực tiếp cho Cán bộ phụ trách nếu có thể."
- Trong lúc đó ẩn "Nộp Minh chứng…" và nút báo nguy hại của Nhiệm vụ này.
- Ở Cần xử lý, dòng có nhãn riêng (không phải "Minh chứng chờ gửi") và đứng đầu cùng nhóm Tạm dừng.
- Quy tắc hàng đợi: trên cùng một Nhiệm vụ, nháp báo nguy hại luôn gửi trước. Còn nháp báo nguy hại thì nháp Minh chứng dừng, không tự gửi.
- `mobile.msg.queued` biến thể nguy hại mở đầu bằng câu dừng.
- `mobile.modal.logout-draft` có biến thể cho nháp báo nguy hại. Nút chính là Ở lại; nút Đăng xuất đặt sau câu "Báo cáo chất thải nguy hại chưa gửi sẽ bị xóa".
- Nhánh dự phòng của MB2 ("giữ trong phiên") vẫn phải có trạng thái dừng tại chỗ như trên.

### C2. Mở app lúc không có sóng thì không tới được nút báo nguy hại (và nút Nộp Minh chứng)

**Vị trí:**
- `EXP:L1104`: "App không lưu danh sách hay Chi tiết qua lần khởi động lại; chỉ bản nháp nằm trên máy (A5) `[ASSUMPTION]`".
- IA, Đường đi (`EXP:L321`): nút báo nguy hại và "Nộp Minh chứng…" chỉ có trên Mobile-6.
- Foundation, Hai bối cảnh (`EXP:L166`): hiện trường "4G chập chờn".

**Kịch bản hỏng:** Anh Tuấn đi xe ra bãi, app đã tắt (anh vuốt tắt, hoặc máy diệt app chạy nền). Tới nơi không có sóng, anh mở app. Cần xử lý hiện `err.list` + Thử lại. Không có dòng nào, nên không mở được Mobile-6, không có nút "Báo chất thải nguy hại…", cũng không chụp được Minh chứng. Quyết định của chủ dự án "báo nguy hại khi mất mạng thì giữ nháp và tự gửi" không bao giờ tới được trong tình huống hiện trường hay gặp nhất là khởi động lạnh lúc mất sóng. ĐỈNH UJ-3 cũng chỉ chạy được nếu Mobile-6 tình cờ còn trong bộ nhớ.

**Nguồn:** A5 và AD-19 quy tắc 6 chỉ giới hạn *hàng đợi gửi lại*, không cấm lưu dữ liệu đọc. Việc không lưu là `[ASSUMPTION]` của spine, không phải quy tắc nguồn. Mọi ảnh trước, mô tả và địa chỉ vẫn phải theo AD-2 quy tắc 7 và NFR-4.

**Sửa:**
- Lưu trên máy một bản tóm tắt của các Nhiệm vụ đang mở, theo tài khoản: id, Loại phản ánh, Khu vực, trạng thái, vai trò (Người nhận hay thành viên), Hạn chót. Không lưu ảnh, mô tả hay tên người.
- Khi không tải được, Cần xử lý hiện bản tóm tắt kèm dòng "Dữ liệu lúc {giờ}; chưa cập nhật được."
- Mobile-6 mở được ở dạng rút gọn từ bản tóm tắt, có nút báo nguy hại (và "Nộp Minh chứng…" ở Đang xử lý, Bị trả lại).
- Bản tóm tắt ghi Tạm dừng thì vẫn hiện dải đỏ.
- Xóa bản tóm tắt khi đăng xuất và khi server báo Nhiệm vụ đã đóng.
- Thêm câu hỏi mở cho kiến trúc (xem cuối file) về việc lưu dữ liệu này.

---

## High

### H1. On Hold không ngắt màn Chụp ảnh, Nộp Minh chứng, Báo nguy hại, sheet Từ chối đang mở

**Vị trí:**
- `EXP:L1304`: chỉ "nếu Mobile-6 của đúng Nhiệm vụ đó đang mở thì Mobile-6 tải lại".
- Quy tắc ngăn xếp (`EXP:L327`); `mobile-camera` (`EXP:L829-842`); `mobile-evidence-review` 409 (`EXP:L859`); `mobile-decline-sheet` 409 (`EXP:L880`).

**Kịch bản hỏng:** Anh Tuấn đang ở Mobile-8 chụp Minh chứng, máy ảnh phủ toàn màn nền tối. Thành viên kia vừa báo kim tiêm. `TASK_ON_HOLD` tới khi app đang mở. App hiện thông báo hệ thống (một dải heads-up thoáng qua), còn Mobile-6 tải lại *bên dưới* màn máy ảnh. Anh không thấy gì, chụp tiếp, lại gần đống rác, sang Mobile-9, bấm Nộp. Backend trả 409. Câu hiện ra là `mobile.err.invalid-state` dự phòng "Nhiệm vụ vừa được cập nhật. Đã tải lại trạng thái mới", một câu trung tính cho đúng tình huống phải dừng. Cũng vậy khi đang gõ ghi chú ở Mobile-10, hay đang gõ lý do ở sheet Mobile-7.

**Nguồn:** FR-42 và Story 12.10 (khi On Hold, "không có nút … nộp Minh chứng"; mục đích "để tôi rời hiện trường và không chạm vào chất thải").

**Sửa:**
- Mobile-7, 8, 9 hoặc 10 đang mở cho một Nhiệm vụ mà app biết Nhiệm vụ đó vừa sang Tạm dừng (qua push khi app đang mở, hoặc qua tải lại) thì app đóng lớp đang mở. Ảnh và chữ giữ thành nháp kẹt. App về Mobile-6 với dải đỏ và đặt tiêu điểm TalkBack vào dải.
- Báo nguy hại của chính người đó cũng đang dở thì giữ nháp và để người dùng gửi hay bỏ.
- On Hold của Nhiệm vụ *khác* thì hiện một dải trong app ở đầu màn đang mở (không chỉ thông báo hệ thống), chạm vào mở Mobile-6 của Nhiệm vụ đó.
- 409 của Minh chứng hay báo nguy hại mà kết quả tải lại là Tạm dừng thì không dùng câu dự phòng chung, mà hiện dải đỏ.

### H2. Chi tiết Nhiệm vụ không tải lại khi app trở lại tiền cảnh hay trước khi mở máy ảnh

**Vị trí:** `EXP:L1104`: "danh sách cũng tải lại khi quay về màn và khi app trở lại tiền cảnh". Chỉ danh sách; Mobile-6 không có quy tắc này.

**Kịch bản hỏng:** 8:10 anh Tuấn mở Mobile-6 ở văn phòng rồi cất máy, app vẫn chạy nền. Push On Hold không tới máy (H3). 14:00 ở bãi, anh mở máy: Mobile-6 cũ vẫn ghi Đang xử lý, không dải đỏ, có "Nộp Minh chứng…". Anh bắt đầu dọn và chụp.

**Nguồn:** FR-42, Story 12.10.

**Sửa:**
- Mobile-6 tải lại khi app trở lại tiền cảnh, và gọi lại trạng thái trước khi mở Mobile-8 nếu đang có mạng.
- Không tải được thì đầu màn hiện "Trạng thái lúc {giờ}; chưa cập nhật được" bằng chữ `{colors.ink}`.
- Ghi quy tắc này một lần ở State Patterns, Quy tắc chung.

### H3. Tín hiệu dừng chỉ đi qua push, mà push có thể tắt im lặng

**Vị trí:**
- Mobile-3 có "Để sau" (`EXP:L302`, `EXP:L887`); State Patterns Mobile-3 và Thông báo (`EXP:L1141`, `EXP:L1159`): khối mời chỉ ở tab Thông báo.
- Foundation, Thông báo (`EXP:L183`); Xin quyền (`EXP:L1346`); MB4 (`EXP:L2464`).

**Kịch bản hỏng:**
- Chị Thu bấm "Để sau" ở lần đăng nhập đầu và từ đó không nhận push nào, kể cả `TASK_ON_HOLD`. Lời nhắc duy nhất nằm ở tab Thông báo, nơi người ra hiện trường ít mở.
- Người dùng tắt kênh "An toàn — chất thải nguy hại" trong cài đặt Android, hay bật Không làm phiền (kênh mức cao không vượt được Không làm phiền nếu không có quyền riêng).
- APK cài tay trên Xiaomi, Oppo hay Vivo bị chặn tự khởi động hoặc tối ưu pin: app bị vuốt tắt thì FCM không tới.

Cả ba trường hợp đều không có cảnh báo nào trong app.

**Nguồn:** FR-33 (thông báo ưu tiên cao khi On Hold); NFR-6 chỉ bảo đảm thông báo có trong danh sách, mà danh sách thì phải mở app mới thấy.

**Sửa (giữ quyết định hai kênh):**
- Mỗi lần app trở lại tiền cảnh, kiểm quyền thông báo và mức quan trọng của kênh An toàn. Quyền tắt, hoặc kênh An toàn bị tắt hay hạ mức, thì Cần xử lý hiện một `inline-message` cảnh báo không đóng được, kèm `mobile.btn.open-settings`. Câu mới, ví dụ: "Thông báo An toàn đang tắt; app không báo được khi phải dừng xử lý."
- Hỏi lại quyền một lần ở lần đầu bấm "Nhận Nhiệm vụ" hoặc mở máy ảnh.
- Thêm một màn hướng dẫn tắt tối ưu pin cho app, theo hãng máy.
- MB4 phải nói rõ thông báo `TASK_ON_HOLD` lúc app đã tắt có vào đúng kênh An toàn không (backend gắn `channel_id`). Nếu không, nó rơi vào kênh mặc định của FCM.

### H4. Dải đỏ Tạm dừng thiếu "rời hiện trường"; chỉ dẫn mạnh hơn lại đến muộn hơn (F-10)

**Vị trí:** Voice and Tone, Hai câu On Hold (`EXP:L447`); `mobile-hazard-band` (`EXP:L823-824`; `DES:L1452`); Copy Deck `mobile.hazard.leave` (`EXP:L2309`), `mobile.sr.onhold` (`EXP:L2377`).

**Kịch bản hỏng:** Khi Tạm dừng, lúc người dùng còn ở bãi, dải trong app chỉ ghi "Dừng xử lý, không tiếp xúc chất thải". TalkBack đọc đúng câu đó. Câu "rời hiện trường" chỉ có trong tiêu đề push (có thể không tới, xem H3) và trên dải của Nhiệm vụ *đã thu hồi*. Bước thu hồi xảy ra khi Cán bộ phụ trách xác nhận Cờ trên Web, có thể sau cả buổi (FR-51, NOTE FOR PM). Người mở app thay vì bấm push sẽ dừng tay nhưng đứng lại chờ tại chỗ. Mức chỉ dẫn bị đảo ngược: chỉ dẫn mạnh nhất đến muộn nhất.

**Nguồn:** Story 12.9: thông báo On Hold có "nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường". FR-33 cũng ghi như vậy. Câu dải đỏ là ĐỈNH UJ-9 nhánh 1 chủ dự án đã duyệt nên giữ nguyên.

**Sửa:**
- Giữ câu đã duyệt làm dòng đầu của dải. Thêm dòng thứ hai trong dải khi Tạm dừng: "Rời hiện trường." (id mới, hoặc dùng phần cuối của `mobile.hazard.leave`).
- `mobile.sr.onhold` đọc cả hai dòng.
- Ghi vào Sổ giả định A21 và hỏi chủ dự án xác nhận, vì việc này chạm ĐỈNH đã duyệt.

### H5. UJ-9 #5 tả thông báo không tồn tại (kênh An toàn, tiêu đề `mobile.hazard.leave` khi xác nhận Cờ)

**Vị trí:** Key Flows, UJ-9 nhánh 1 #5 (`EXP:L1767`) đối chiếu với bảng Thông báo đẩy (`EXP:L1298-1299`, `EXP:L1302`) và Cần xử lý (`EXP:L291`).

**Kịch bản hỏng:**
- #5 ghi rằng khi anh Minh xác nhận Cờ, "Điện thoại của anh Tuấn kêu trên kênh An toàn — chất thải nguy hại, tiêu đề `mobile.hazard.leave`". Nhưng xác nhận Cờ chỉ sinh `TASK_CANCELLED` (Story 12.15). Bảng spine xếp `TASK_CANCELLED` "kể cả vì chất thải nguy hại" vào kênh **Nhiệm vụ**, và tiêu đề cố định theo loại thì là tiêu đề thu hồi thường.
- Người dựng sẽ làm theo một trong hai chỗ. Nếu theo bảng: người đã tắt tiếng kênh Nhiệm vụ không nghe gì. Tiêu đề kiểu "Nhiệm vụ bị thu hồi" đọc như việc bị chuyển cho người khác. Nhiệm vụ Đã thu hồi cũng rời Cần xử lý, nên dải "rời hiện trường" chỉ còn trong Tất cả Nhiệm vụ.

**Nguồn:** Story 12.15; Story 9.7 (tiêu đề cố định theo loại); AD-10 quy tắc 5 (payload chỉ có loại, không có lý do).

**Sửa:**
- Sửa UJ-9 #5 cho khớp bảng: thông báo thu hồi trên kênh Nhiệm vụ.
- Thêm câu hỏi mở cho PRD và kiến trúc: tách một loại thông báo riêng cho "thu hồi vì chất thải nguy hại", đi kênh An toàn. Payload không mang được lý do, nên phải là một loại riêng.
- Trong lúc chờ, Nhiệm vụ đã thu hồi vì nguy hại ở lại đầu Cần xử lý tới khi người dùng mở Mobile-6 một lần `[ASSUMPTION]`.

### H6. Ngõ cụt: ở Chờ nghiệm thu không báo được nguy hại, app không chỉ cách khác

**Vị trí:** `mobile-hazard-button` Trạng thái (`EXP:L815`); bảng Vòng đời, hàng Chờ nghiệm thu và Chờ xét từ chối (`EXP:L1112`, `EXP:L1114`).

**Kịch bản hỏng:** Anh Tuấn (Trưởng nhóm) nộp Minh chứng ở bãi sóng yếu, rồi lên xe. Hàng đợi tự gửi, Nhiệm vụ sang Chờ nghiệm thu. Thành viên kia vẫn ở bãi dọn nốt thì lật ra một túi kim tiêm. Mobile-6 của người đó không còn nút báo nguy hại, vì nút ẩn ở Chờ nghiệm thu. App không nói phải làm gì. Cũng vậy khi Minh chứng vừa tự gửi lúc chính anh Tuấn còn ở bãi: báo nguy hại bị 409 và nút biến mất ngay sau khi tải lại.

**Nguồn:** FR-42 và Story 12.9 chỉ cho báo ở Assigned, Accepted, Returned. Đây là khoảng trống của nguồn; spine làm đúng nguồn nhưng không có lối thoát. PRD §4 vẫn đòi người dùng "dừng việc".

**Sửa:**
- Thêm câu hỏi mở cho PRD và epics: cho báo từ Submitted. Backend đã chuyển Submitted sang On Hold khi nguồn khác báo (Story 12.9), nên hệ quả đã được định nghĩa.
- Trong lúc chờ, Mobile-6 ở Chờ nghiệm thu (cho Người nhận và thành viên) có một dòng tĩnh, ví dụ: "Thấy chất thải nguy hại: dừng xử lý, rời hiện trường, báo trực tiếp Cán bộ phụ trách."
- 409 của báo nguy hại vì Nhiệm vụ đã ở Chờ nghiệm thu thì hiện chính câu này, không dùng câu dự phòng chung.

### H7. Hàng đợi không phân loại lỗi; "Sẽ tự gửi khi có mạng" sai ở nhiều trạng thái

**Vị trí:**
- Interaction Primitives, Hàng đợi Minh chứng chờ gửi (`EXP:L1321-1331`): chỉ có 409 và `UPLOAD_EXPIRED`.
- State Patterns 401 (`EXP:L1131`), 413 và 429 "ngay chỗ vừa bấm" (`EXP:L1136`). Khi hàng đợi gửi nền thì không có chỗ nào "vừa bấm".
- `mobile-pending-evidence` sau gỡ Cờ "app không tự gửi" (`EXP:L869`); Copy Deck `mobile.pending.body` (`EXP:L2315`); `mobile-update-blocker` (`EXP:L901`).

**Kịch bản hỏng:** Nháp tự gửi lúc chạy nền và gặp:
- **413** (ảnh vượt giới hạn backend): gửi lại không bao giờ được. Nếu coi là lỗi mạng thì hàng đợi lặp mãi, tốn pin và dữ liệu.
- **429 hạn mức ngày** (AD-14 quy tắc 3): lặp tới hôm sau.
- **400 thiếu tọa độ** hay `UPLOAD_EXPIRED` lần hai: lỗi vĩnh viễn.
- **401 do bị Admin khóa:** không bao giờ gửi được.
- **426:** hàng đợi dừng.
- **404** (ngoài phạm vi, máy dùng chung; xem M3): chưa có quy tắc.
- **Nhiệm vụ trở lại sau gỡ Cờ:** spine nói app không tự gửi, nhưng thân khối vẫn ghi "Sẽ tự gửi khi có mạng".

Ở mọi trường hợp trên, khối vẫn ghi "Sẽ tự gửi khi có mạng". Người dùng tin Minh chứng sẽ tới. Sau gỡ Cờ còn một vấn đề nữa: ảnh của nháp chụp trước khi Tạm dừng, có thể nhiều ngày trước, mà spine không nhắc người dùng kiểm lại.

**Nguồn:** NFR-10 ("giữ bản nháp … và cho thử lại"); AD-19 quy tắc 5 (chỉ 409 mới được nêu là lỗi "đã cũ").

**Sửa:** Thêm bảng kết quả gửi vào "Hàng đợi Minh chứng chờ gửi", mỗi lớp lỗi có chữ riêng ở `mobile.pending.*`. Áp chung cho nháp báo nguy hại (C1).

| Lớp | Lỗi | Khối hiện |
| --- | --- | --- |
| Tạm thời | Mất mạng, hết giờ chờ, 5xx, 429 tần suất (chờ dãn dần) | Chờ: "Sẽ tự gửi khi có mạng" |
| Cần người dùng | 401 | "Đăng nhập lại để gửi" |
| Cần người dùng | 426 | "Cập nhật app để gửi" |
| Cần người dùng | 429 hạn mức ngày | "Gửi lại được sau {giờ}" |
| Vĩnh viễn | 400, 403, 404, 409, 413, `IDEMPOTENCY_KEY_REUSED` | Kẹt: `message` của backend + Bỏ bản nháp |
| Sau gỡ Cờ | — | "Nhiệm vụ đã tiếp tục. Xem lại ảnh rồi bấm Thử lại", kèm nút Bỏ bản nháp |

### H8. Màn 426 chặn cả báo nguy hại lẫn xem Nhiệm vụ Tạm dừng, ở mỗi lần phát hành có enum mới

**Vị trí:** `mobile-update-blocker` (`EXP:L898-901`; `DES:L1455`); Responsive & Platform (`EXP:L1925`: "426 xảy ra ở mỗi lần phát hành có enum mới"); nhánh App cũ (`EXP:L1803-1807`); Copy Deck `mobile.update.body` (`EXP:L2324`).

**Kịch bản hỏng:** Đội dự án phát hành bản có loại thông báo mới, nên phiên bản app tối thiểu tăng. Cán bộ ở hiện trường chưa có APK mới, vì APK cài tay qua Admin (MB8). Anh thấy kim tiêm, mở app: Mobile-13 chặn mọi màn, không có nút báo nguy hại. Push `TASK_ON_HOLD` vẫn tới, vì FCM không đi qua kiểm phiên bản, nhưng bấm vào lại mở Mobile-13. Việc này kéo dài tới khi Admin phát được APK.

Thêm một chỗ hở: `mobile.update.body` hứa "Bản nháp trên máy vẫn được giữ". Câu này chỉ đúng khi cài đè. Nếu APK mới ký khác chữ ký và người dùng gỡ app để cài, nháp mất.

**Nguồn:** AD-1 quy tắc 6 và Story 0.9 (426 trên mọi route trừ `/files`, `/health`); Story 9.1 (enum mới thì tăng phiên bản tối thiểu).

**Sửa:**
- Mobile-13 thêm câu an toàn (cùng câu với H6) và số nháp còn trên máy theo loại, kể cả nháp báo nguy hại.
- `mobile.update.body` thêm "Cài đè bản mới, không gỡ app".
- Thêm câu hỏi mở cho kiến trúc: miễn 426 cho đọc Chi tiết Nhiệm vụ và `report-hazard`, hoặc chỉ tăng phiên bản tối thiểu khi thay đổi thật sự phá vỡ tương thích (client đã đọc enum lạ thành `UNKNOWN`).
- MB8 nên ghi rõ là việc trước thí điểm.

---

## Medium

### M1. Ảnh đang chụp chưa thành nháp bị mất khi app chết, khi rời app, khi gặp 401 hoặc 426

**Vị trí:** Hàng đợi, "Khi nào tạo" (`EXP:L1323`: thoát giữa chừng không tạo nháp); `mobile-camera` (`EXP:L835`); 401 (`EXP:L1131`); `mobile-evidence-review` tải từng ảnh ngay khi có mạng (`EXP:L849`).

**Kịch bản hỏng:**
- Ở Mobile-10, anh Tuấn đã chụp hai ảnh kim tiêm và đang gõ ghi chú thì chuyển sang gọi điện cho anh Minh. Máy yếu diệt app khi nó chạy nền. Mở lại thì ảnh và chữ mất, và anh phải lại gần đống rác để chụp lại.
- Tương tự với 401 (phiên hết) hay 426 trả về từ một lần tải ảnh lúc đang ở Mobile-8: app nhảy sang Mobile-1 hay Mobile-13 và bỏ phiên chụp.

**Sửa:**
- Ghi mỗi ảnh và siêu dữ liệu của nó xuống thư mục của app ngay khi chụp, thành một "phiên chụp" theo Nhiệm vụ. Khôi phục phiên chụp khi quay lại Mobile-6, đăng nhập lại hay cập nhật xong.
- Bỏ phiên chụp chỉ qua `mobile.modal.discard-draft`.
- Bắt buộc với báo nguy hại; nên có với Minh chứng.

### M2. Sau khi gửi thành công, app tự đặt chip thay vì đọc lại server; có thể giấu dải đỏ

**Vị trí:** `mobile-evidence-review` (`EXP:L851`); `mobile-pending-evidence` Xong (`EXP:L868`); Hàng đợi, Xong (`EXP:L1327`).

**Kịch bản hỏng:**
1. Lần nộp đầu tới backend nhưng mất phản hồi, nên app giữ nháp.
2. Sau đó thành viên khác báo nguy hại và Nhiệm vụ sang Tạm dừng. Hoặc anh Minh trả lại Minh chứng, Nhiệm vụ sang Bị trả lại.
3. Hàng đợi gửi lại cùng khóa. Theo AD-19 quy tắc 3, khóa được chèn *trước* khi kiểm trạng thái, nên backend trả kết quả cũ như một thành công.
4. App hiện "Đã gửi Minh chứng" và tự đặt chip Chờ nghiệm thu.

Trạng thái thật là Tạm dừng (dải đỏ không hiện) hoặc Bị trả lại (lý do không hiện).

**Nguồn:** AD-19 quy tắc 3.

**Sửa:** Sau mọi lần thành công, kể cả kết quả gửi lại, app tải lại Mobile-6 và danh sách, rồi lấy chip từ server. Snackbar vẫn hiện, nhưng chip và dải theo kết quả tải lại.

### M3. Bản nháp không gắn với tài khoản trên máy dùng chung

**Vị trí:** Foundation, Phiên (`EXP:L174`: hết phiên hay bị khóa thì "bản nháp trên máy giữ nguyên"); 401 "mở lại Nhiệm vụ đang xem" (`EXP:L1131`); Responsive "Máy có thể dùng chung" (`EXP:L1920`).

**Kịch bản hỏng:** Tài khoản A bị khóa hoặc hết phiên, và B đăng nhập trên cùng máy. Hàng đợi gửi nháp của A bằng phiên của B và nhận 404, mà lỗi này chưa được định nghĩa (H7). Có thể B còn thấy dòng "Minh chứng chờ gửi" của A, cùng ảnh hiện trường của A. Ngoài ra, "mở lại Nhiệm vụ đang xem" mở Nhiệm vụ của A cho B, và B nhận 404.

**Sửa:**
- Gắn nháp, phiên chụp (M1) và bản tóm tắt (C2) với id tài khoản. Hàng đợi chỉ gửi bằng phiên của đúng tài khoản đó.
- Tài khoản khác đăng nhập thì không hiện, không gửi nháp của A. Hộp đăng xuất nói rõ số nháp của tài khoản đang đăng xuất.
- "Mở lại Nhiệm vụ đang xem" chỉ khi cùng tài khoản.

### M4. "Nhận Nhiệm vụ" một chạm và không đảo ngược được

**Vị trí:** `mobile-action-bar` (`EXP:L807`: "một chạm, không hỏi lại `[ASSUMPTION]`"); Interaction Primitives, Khác (`EXP:L1356`).

**Kịch bản hỏng:** Ở UJ-4, anh Tuấn định bấm "Từ chối…" (nút trái), nhưng chạm trượt sang "Nhận Nhiệm vụ" (nút chính bên phải, đúng vùng ngón cái). Nhận là xong: mọi Người gửi được báo đang xử lý. FR-27 không cho từ chối Nhiệm vụ đã Accepted, nên chỉ Cán bộ phụ trách thu hồi được. Không có câu nào báo trước điều này.

**Nguồn:** FR-26, FR-27.

**Sửa:** Dùng mẫu "dòng hệ quả trên nút" như Mobile-10, không cần hộp: một dòng `{typography.meta}` trên thanh, ví dụ "Đã nhận thì không từ chối được nữa." (id mới). Có thể kèm cách hai nút một khoảng bằng `{spacing.4}`.

### M5. Nút báo nguy hại bị khối lý do dài đẩy xuống xa

**Vị trí:** `mobile-detail-section` thứ tự khối (`EXP:L786`); `mobile-hazard-button` "ngay sau khối lý do" (`EXP:L814`); `DES:L1489-1494`; Sổ giả định A20 (`DES:L1631`).

**Kịch bản hỏng:** Nhiệm vụ đã bị trả lại hai lần. Mỗi lý do hiện nguyên văn, không cắt. Ở 320dp và cỡ chữ 200%, nút "Báo chất thải nguy hại…" nằm dưới hai, ba màn cuộn. Đứng trước kim tiêm, một tay cầm máy, người dùng phải cuộn tìm nút.

**Sửa (A20 là giả định, sửa được):**
- Đặt `mobile-hazard-button` ngay dưới đầu màn, trước khối lý do. Hoặc chỉ mở sẵn lý do mới nhất, các lần cũ gập lại.
- Thêm vào mục Kiểm: nút phải thấy được mà không cuộn ở 320dp và cỡ chữ 200%.

### M6. Chụp ảnh báo nguy hại không có chỉ dẫn đứng xa, không phóng to được

**Vị trí:** `mobile-camera` Ràng buộc (`EXP:L842`: "không phóng to bằng nút ở v1"); Interaction Primitives, Khác (`EXP:L1354`: không nhấn giữ, không vuốt); UJ-9 #3 (`EXP:L1765`: "anh đứng xa và chụp").

**Kịch bản hỏng:** Không phóng to được (chụm hai ngón cũng không được nêu), nên muốn ảnh đủ rõ thì phải lại gần túi kim tiêm. Chế độ báo nguy hại của Mobile-8 và Mobile-10 không có câu an toàn nào.

**Sửa:**
- Cho chụm hai ngón để phóng to ở Mobile-8, hoặc nút 1× và 2×, ít nhất ở chế độ báo nguy hại.
- Dải trên cùng của Mobile-8 ở chế độ này thêm id mới, ví dụ "Chụp từ xa, không chạm vào chất thải."

### M7. Câu chữ hứa sai

**Vị trí và sửa:**
- `mobile.hazard.consequence` (`EXP:L2311`): "Cán bộ phụ trách được báo ngay".
  - Cảnh báo đỏ chỉ là dải trên web, cập nhật theo truy vấn định kỳ (AD-10 quy tắc 8). FR-51, NOTE FOR PM nói có thể trễ cả buổi. Khi xếp hàng thì càng không phải "ngay".
  - "mọi Nhiệm vụ của Nhóm này": trên app không có khái niệm Nhóm phản ánh, nên dễ hiểu thành Nhóm xử lý.
  - Sửa: "Sau khi gửi, mọi Nhiệm vụ của phản ánh này tạm dừng và Cán bộ phụ trách thấy cảnh báo trên web."
- `mobile.err.session` (`EXP:L2348`): "Phiên đăng nhập đã hết" cũng dùng khi tài khoản bị khóa. Sửa: dùng `message` của backend khi có; câu dự phòng trung tính "Cần đăng nhập lại."
- `mobile.update.body` (`EXP:L2324`): xem H8.
- `mobile.err.invalid-state` (`EXP:L2342`): "Đã tải lại trạng thái mới" hiện trước khi tải lại xong, và sai khi tải lại lỗi lúc mất mạng. Sửa: "Nhiệm vụ vừa được cập nhật." rồi để màn tự hiện kết quả tải lại.
- `mobile.gps.none-hazard` (`EXP:L2314`): "Vẫn chụp và gửi được". MB3 còn mở mà chưa có đường dự phòng (khác MB2). Nếu backend trả 400 vì thiếu tọa độ, báo cáo kẹt (H7). Sửa: ghi hành vi dự phòng của MB3 ngay trong spine, ví dụ gửi kèm vị trí gần đúng hay vị trí biết lần cuối có đánh dấu, hoặc ít nhất là trạng thái kẹt cùng câu an toàn của H6.

### M8. Nhận biết "thu hồi vì nguy hại" bằng cách so chuỗi lý do

**Vị trí:** `mobile-hazard-band` (`EXP:L824`: "Đã thu hồi với lý do `web.hazard.cancel-reason`"); bảng Vòng đời, hàng Đã thu hồi (`EXP:L1117`).

**Kịch bản hỏng:** Story 12.10 cho Cán bộ phường thu hồi Nhiệm vụ đang Tạm dừng kèm lý do tự gõ. Lý do khác chuỗi "Phát hiện chất thải nguy hại" thì Nhiệm vụ của một Nhóm nguy hại hiện như thu hồi thường, không dải đỏ. Ngược lại, ai đó gõ đúng chuỗi ấy cho một thu hồi thường thì dải đỏ hiện sai.

**Nguồn:** Story 12.10 (`cancelTask` từ On Hold, lý do bắt buộc); Story 12.15 (lý do cố định).

**Sửa:** Thêm câu hỏi mở cho kiến trúc: DTO `/assignee` của Nhiệm vụ trả nguyên nhân thu hồi dạng mã, hoặc trạng thái Cờ của Nhóm. Dải đỏ dựa vào mã đó, không dựa vào chữ.

### M9. Hạn chót trôi qua khi nháp chưa gửi; người dùng tưởng đã nộp

**Vị trí:** `mobile-pending-evidence` (`EXP:L863-871`); Nhãn suy ra (`EXP:L1124-1125`); `mobile-task-row` (`EXP:L771`).

**Kịch bản hỏng:**
1. Anh Tuấn nộp lúc 10:42 khi không có sóng, rồi vuốt tắt app. Hạn chót 17:00 qua mà nháp chưa gửi.
2. Server tính quá hạn (FR-40), và Cán bộ phụ trách nhận `TASK_OVERDUE`.
3. Theo mẫu UJ-7, anh Minh thu hồi Nhiệm vụ. Nháp kẹt, công việc thật đã làm xong bị bỏ.
4. Trên máy anh Tuấn, `TASK_DUE_SOON` tới dù anh "đã nộp". Spine không nói nhãn "sắp quá hạn" hay "quá hạn" có đi cùng "Minh chứng chờ gửi" không.

**Sửa:**
- Còn nháp và Hạn chót dưới 24 giờ hoặc đã qua: khối chờ gửi thêm dòng chữ `{colors.ink}`, ví dụ "Minh chứng chưa tới Cán bộ phụ trách. Hạn chót {ngày giờ}."
- Dòng Nhiệm vụ giữ nhãn thời hạn cạnh nhãn chờ gửi.
- Nhận `TASK_DUE_SOON` cho Nhiệm vụ còn nháp thì app thử gửi ngay.

### M10. Không rõ Nhiệm vụ của thành viên (và Tạm dừng của thành viên) có lên Cần xử lý không

**Vị trí:** IA, Cần xử lý (`EXP:L287-291`: "chỉ chứa việc của mình phải làm"); Foundation, Vai trò con (`EXP:L178`).

**Kịch bản hỏng:** Thành viên không có thao tác nào nên không có "việc phải làm". Người dựng có thể loại Nhiệm vụ của thành viên khỏi Cần xử lý. Khi đó, lúc Tạm dừng, dòng "đứng đầu" không hiện cho thành viên, mà thành viên lại thường là người trực tiếp dọn (UJ-3: "anh cho người dọn").

**Sửa:** Ghi rõ Cần xử lý gồm cả Nhiệm vụ mình là thành viên, ở các trạng thái Chờ nhận, Đang xử lý, Bị trả lại, Tạm dừng. Tạm dừng luôn đứng đầu, bất kể vai trò.

### M11. Vị trí cũ hoặc sai số lớn vẫn hiện "Đã có vị trí"

**Vị trí:** `mobile-camera` (`EXP:L833-834`); `mobile-permission-explainer` vị trí gần đúng (`EXP:L893`).

**Kịch bản hỏng:**
- `geolocator` trả vị trí biết lần cuối (ở văn phòng) hay một điểm sai 800 m. Dải vẫn ghi "Đã có vị trí", và Minh chứng mang tọa độ văn phòng. Cán bộ phụ trách nghi ảnh cũ và trả lại.
- Chụp nhiều ảnh trong lúc đi quanh bãi mà chỉ lấy vị trí một lần.

**Sửa:**
- Chỉ nhận vị trí lấy được sau khi màn mở, có sai số dưới một ngưỡng đặt trong setting `[ASSUMPTION]`, lấy liên tục cho từng lần chụp.
- Chú thích ảnh ghi sai số.
- Vị trí cũ hoặc thô thì Minh chứng coi như chưa có vị trí; báo nguy hại ghi `mobile.hazard.no-location`.

### M12. Báo nguy hại thứ hai khi Cờ đang Chờ xác nhận bị 409, không được ghi thêm nguồn (FR-51 vs Story 12.9)

**Vị trí:** State Patterns, Báo chất thải nguy hại (`EXP:L1157`); `mobile-evidence-review` 409 (`EXP:L859`); UJ-9 nhánh lỗi (`EXP:L1772`).

**Kịch bản hỏng:** Hai thành viên cùng báo. Người thứ hai, đang ở Mobile-10 hay có nháp xếp hàng, gửi sau thì Nhiệm vụ đã Tạm dừng và nhận 409. Ảnh và ghi chú của người đó có thể là một loại chất thải khác, nhưng không vào Cờ. Trên app chúng thành "nháp kẹt" không có chỗ hiện (C1).

**Nguồn — mâu thuẫn mới, chưa có trong F-1..F-16:**
- FR-51: "Nguồn mới đến khi Cờ đang Chờ xác nhận hoặc Đã xác nhận chỉ được ghi thêm vào Cờ hiện có".
- Story 12.9 trả 409 khi Nhiệm vụ ở On Hold. Câu "lệnh chỉ thêm `hazard_source`" của story vì vậy gần như không có đường nào tới được từ app.

**Sửa:**
- Thêm câu hỏi mở cho epics và kiến trúc.
- Trên app: 409 của báo nguy hại mà kết quả tải lại là Tạm dừng thì hiện dải đỏ kèm "Ảnh và ghi chú này chưa gửi, vẫn giữ trên máy", có Bỏ bản nháp. Không dùng câu dự phòng chung.

### M13. Bộ nhớ đầy: "đã lưu trên máy" có thể sai

**Vị trí:** Hàng đợi, Giữ gì (`EXP:L1324`); `mobile.msg.queued` (`EXP:L2334`); Responsive "Máy cũ, bộ nhớ ít" (`EXP:L1921`); số ảnh không giới hạn tới khi có MB13 (`EXP:L842`).

**Kịch bản hỏng:** Máy còn vài MB. Ghi nháp thất bại, nhưng snackbar vẫn báo "đã lưu trên máy". Người dùng cất máy, và Minh chứng hay báo nguy hại mất.

**Sửa:**
- Chỉ hiện `mobile.msg.queued` sau khi ghi tệp thành công.
- Ghi thất bại thì hiện lỗi chặn, ví dụ "Bộ nhớ máy đầy; chưa lưu được. Giữ màn này mở và thử gửi lại." Ảnh giữ trong bộ nhớ của app.
- Cảnh báo trước khi mở máy ảnh nếu dung lượng trống dưới một ngưỡng.

### M14. Lệnh gửi treo không có thời hạn, Back bị khóa

**Vị trí:** `mobile-evidence-review` Đang gửi (`EXP:L857`: "nút quay lại và Back khóa"); `mobile-action-bar` (`EXP:L808`).

**Kịch bản hỏng:** Máy có vạch sóng 4G nhưng không có dữ liệu, và request treo. Spine không đặt giờ chờ. Người dùng đứng ở Mobile-10, cạnh chất thải, không rời được màn.

**Sửa:**
- Đặt giờ chờ, ví dụ 20 giây `[ASSUMPTION]`. Hết giờ thì coi là "không nhận được phản hồi" và vào hàng đợi, theo quyết định C-5.
- Back luôn dùng được sau khi hết giờ.

---

## Low

### L1. Bảng vòng đời: sau gỡ Cờ, nút nguy hại ghi "Hiện" cả khi trạng thái trước là Chờ nghiệm thu

**Vị trí:** `EXP:L1119`.

**Kịch bản hỏng:** Nhiệm vụ đang Chờ nghiệm thu thì bị Tạm dừng, rồi Cờ được gỡ. Nhiệm vụ trở về Chờ nghiệm thu, nhưng bảng ghi nút báo nguy hại "Hiện". Bấm thì nhận 409 (Story 12.9).

**Sửa:** Cột nút nguy hại ghi "Như trạng thái trước".

### L2. Thông báo cũ còn trên khay và push tới sai thứ tự

**Vị trí:** Interaction Primitives, Thông báo đẩy (`EXP:L1303-1305`).

**Kịch bản hỏng:**
- Sau Tạm dừng, thông báo "Nhiệm vụ sắp quá hạn" vẫn nằm trên khay, như mời làm tiếp.
- FCM không bảo đảm thứ tự: `TASK_RESUMED` có thể tới trước `TASK_ON_HOLD`. Nếu "dải đỏ hiện ngay khi là `TASK_ON_HOLD`" được làm theo loại push thay vì theo server, dải hiện sau khi đã gỡ Cờ.

**Sửa:**
- Mỗi Nhiệm vụ một thông báo trên khay, gắn theo id Nhiệm vụ; thông báo mới thay thông báo cũ.
- Dải đỏ chỉ dựa trên trạng thái server sau khi tải lại.

### L3. Đổi mật khẩu bắt buộc bị ngắt giữa chừng

**Vị trí:** Foundation, Phiên (`EXP:L171-172`); `mobile-login` (`EXP:L916`).

**Kịch bản hỏng:**
- App bị tắt lúc đang ở Mobile-2. Mở lại thì "phiên còn: vào thẳng Cần xử lý" dù cờ phải đổi mật khẩu vẫn còn.
- Hoặc lệnh đổi mật khẩu đã tới server nhưng mất phản hồi. Người dùng gửi lại với mật khẩu cũ và nhận "mật khẩu hiện tại sai", không hiểu vì sao.

**Sửa:**
- Khi khởi động, đọc cờ từ `GET /me` rồi mới chọn màn.
- Lỗi mật khẩu hiện tại sai ngay sau một lần hết giờ chờ thì thêm câu gợi ý rằng mật khẩu mới có thể đã có hiệu lực.

### L4. `IDEMPOTENCY_KEY_REUSED` chưa có cách hiện; nội dung chưa khóa sau lần gửi đầu

**Vị trí:** `mobile-evidence-review` (`EXP:L850`); nhánh dự phòng MB2 (`EXP:L1340`).

**Kịch bản hỏng:** Ở nhánh dự phòng (nháp giữ trong phiên), người dùng sửa ghi chú hoặc chụp thêm ảnh rồi gửi lại với cùng khóa. Nếu lần đầu thật ra đã tới, backend trả 409 `IDEMPOTENCY_KEY_REUSED`, và spine chưa có cách hiện lỗi này.

**Sửa:**
- Khóa nội dung sau lần gửi đầu.
- `IDEMPOTENCY_KEY_REUSED` thì tải lại Mobile-6; báo cáo đã có thì coi như xong.

### L5. "Đã gửi Minh chứng" khi gửi nền không nói Nhiệm vụ nào

**Vị trí:** Hàng đợi, Xong (`EXP:L1327`).

**Kịch bản hỏng:** Có nháp của hai Nhiệm vụ cùng được gửi lúc chạy nền. Lần mở app sau chỉ hiện một snackbar không tên, người dùng không biết nháp nào đã đi.

**Sửa:** Snackbar ghi Loại phản ánh của Nhiệm vụ, hoặc mỗi Nhiệm vụ một câu.

### L6. Thấy dấu hiệu nguy hại trong ảnh trước lúc ở văn phòng: không có đường báo

**Vị trí:** `mobile-hazard-button` (`EXP:L814-815`).

**Kịch bản hỏng:** Chị Thu ở văn phòng xem ảnh của Người gửi thì thấy can hóa chất. Báo nguy hại đòi ảnh chụp tại chỗ bằng máy ảnh trong app (FR-51, nguồn `CAMERA`), nên chị không báo được, mà spine không nói chị nên làm gì.

**Sửa:** Một dòng ở Mobile-6 hoặc Mobile-14, ví dụ "Thấy dấu hiệu trong ảnh: báo Cán bộ phụ trách để gắn Cờ." Có thể thêm câu hỏi mở cho PRD.

---

## Câu hỏi mở đề xuất thêm (chủ dự án đặt số, nối sau MB22)

| Đề xuất | Câu hỏi | Chủ | Từ phát hiện |
| --- | --- | --- | --- |
| MB-a | App có được lưu bản tóm tắt Nhiệm vụ đang mở (không ảnh, không mô tả) để mở Chi tiết và báo nguy hại khi không có sóng không? | Kiến trúc (AD-2, AD-19) | C2 |
| MB-b | Cho báo chất thải nguy hại từ Nhiệm vụ ở Submitted không? | PRD (FR-42, FR-51), Epics 12.9 | H6 |
| MB-c | Báo nguy hại trên Nhiệm vụ đã On Hold: trả 409 hay ghi thêm `hazard_source` như FR-51? | Epics 12.9, kiến trúc | M12 |
| MB-d | Có loại thông báo riêng cho "thu hồi vì chất thải nguy hại", đi kênh An toàn không? | PRD (FR-33), kiến trúc (AD-10) | H5 |
| MB-e | Miễn 426 cho đọc Chi tiết Nhiệm vụ và `report-hazard`, hay chỉ tăng phiên bản tối thiểu khi thay đổi phá vỡ tương thích? | Kiến trúc (AD-1 quy tắc 6) | H8 |
| MB-f | DTO `/assignee` có trả nguyên nhân thu hồi dạng mã, hoặc trạng thái Cờ của Nhóm không? | Kiến trúc | M8 |
| MB3 (bổ sung) | Nếu backend không nhận ảnh thiếu tọa độ, app làm gì (dự phòng như MB2)? | Kiến trúc | M7 |

## Đã kiểm, không thấy vấn đề

- `WRONG_PLATFORM`: ở lại Mobile-1, câu của backend.
- Thu hồi đúng lúc Nhận: 409, tải lại (nhánh chị Thu).
- Thu hồi đúng lúc gửi lý do từ chối: 409, sheet đóng.
- Đổi Hạn chót: tải lại khi Mobile-6 đang mở.
- Push của Nhiệm vụ ngoài phạm vi: `mobile.err.not-found`, câu không lộ việc Nhiệm vụ có tồn tại hay không.
- Push trùng: bỏ theo id. Payload không lộ dữ liệu trên màn khóa.
- Khởi động lại máy: như tắt hẳn app, nháp còn (Story 8.2).
- Bỏ nháp kẹt có hộp xác nhận và câu "Không hoàn tác được".
- Bỏ ảnh có Hoàn tác.
- `UPLOAD_EXPIRED`: tải lại từ tệp trên máy.
- Nhận và Từ chối không xếp hàng, chữ giữ (C-5).
- Declined chưa xét không sang On Hold; khi Nhóm nguy hại, Cán bộ phường chỉ chấp nhận được lý do (PRD §4.1, FR-53). Không có đường đưa Nhiệm vụ về Đang xử lý trong Nhóm nguy hại.
