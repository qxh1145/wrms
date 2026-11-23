# Reconcile — áp review phần Mobile vào hai spine (23/11/2026)

Đầu vào: `validation-report-mobile.md` (77 finding sau gộp trùng: 2 critical, 13 high, 35 medium, 27 low), ba review `review-mobile-rubric.md`, `review-mobile-accessibility.md`, `review-mobile-safety.md`, và quyết định của chủ dự án ở `.memlog.md` từ mục "Reviewer Gate phần Mobile" (ràng buộc). Áp vào tiểu mục Mobile của `EXPERIENCE.md` trước, rồi `DESIGN.md`. Bản trước: `.working/EXPERIENCE.before-mobile-reviews.md`, `.working/DESIGN.before-mobile-reviews.md`. Tên mới ghi thêm ở `.working/mobile-contract.md` §11.

**Mã finding.** `S-` lens An toàn và mất mạng, `A-` lens Accessibility (giữ số của review gốc). `R-` rubric, đặt theo mục: VR Visual reference, FC Flow coverage, CC Component coverage, SC State coverage, BL Bloat, IN Inheritance, SF Shape fit, TK Token, số theo thứ tự xuất hiện trong `validation-report-mobile.md`. Finding gốc đã gộp (A-L10, S-L1, S-M4, S-M14 và các finding rubric gộp vào lens) đi theo finding chính.

**Viết tắt chỗ sửa.** E = `EXPERIENCE.md`, D = `DESIGN.md`; FND Foundation, IA Information Architecture, VT Voice and Tone, CP Component Patterns, SP State Patterns, IP Interaction Primitives, AF Accessibility Floor, KF Key Flows, RP Responsive & Platform, CD Copy Deck, OQ Open Questions; tên component là khối `####` của nó ở E § CP, Mobile.

## Bảng

| Finding | Mức | Hành động | Chỗ sửa |
| --- | --- | --- | --- |
| S-C1 Báo nguy hại khi mất mạng không có trạng thái trên máy, có thể mất | critical | áp (memlog: dải đỏ hiện ngay khi bấm gửi, "Báo cáo nguy hại chờ gửi", ẩn Nộp Minh chứng và nút báo lại, nguy hại gửi trước Minh chứng, đăng xuất hỏi) | E: `mobile-hazard-band`, `mobile-pending-evidence` (biến thể nguy hại), `mobile-evidence-review`, `mobile-hazard-button`; SP Vòng đời (hàng mới); IP Hàng đợi (Thứ tự gửi, Giữ gì), IP Báo chất thải nguy hại (Bấm gửi; nhánh dự phòng MB2 vẫn hiện dải); KF UJ-9 #4; CD `mobile.label.pending-hazard`, `mobile.hazard.queued`, `mobile.msg.queued`, `mobile.modal.logout-draft`. D: Khung màn (dải), Hiện trường (khối chờ gửi), Nhiệm vụ (nhãn suy ra); A35 |
| S-C2 Mở app lúc không sóng không tới được nút báo nguy hại | critical | áp (memlog: bản đọc trên máy, "Dữ liệu lúc HH:MM, chưa có mạng", xóa khi đăng xuất) + chuyển Open Question MB24 | E: SP Quy tắc chung (Bản đọc trên máy), SP bảng (Mọi màn, Cần xử lý, Chi tiết); FND Phiên, Thuật ngữ; IA Cần xử lý; KF UJ-3 và UJ-9 nhánh lỗi; CD `mobile.offline.stale`. D: Nhiệm vụ (dòng ở đầu màn); A34; MB24 |
| R-VR1 14 màn Mobile chưa có hình | high | áp (ghi kế hoạch mock của chủ dự án) + chuyển Open Question MB23 | E: Tham chiếu hình, IA, RP; OQ MB23. D: Tham chiếu hình, OQ MB23; A20–A28, A36 xác nhận ở MB23 |
| A-H1 Tên đọc gộp của `mobile-task-row` đánh rơi thông tin | high | áp | E: `mobile-task-row` (Đọc, widget test), CD `mobile.sr.task-row` (mẫu theo thứ tự nhìn) |
| A-H2 Thông báo động chỉ dựa `liveRegion` | high | áp | E: AF Thông báo động (bảng sự kiện → cơ chế → đọc lại khi), AF Tiêu điểm; SP Quy tắc chung (tải lại không hiện `skeleton`); `mobile-action-bar`, `mobile-pending-evidence` |
| A-H3 Dải đỏ: thứ tự đọc mâu thuẫn, nhãn đọc sai khi thu hồi | high | áp | E: `mobile-hazard-band` (ngoài vùng cuộn; `Semantics(container, header, liveRegion)`), `mobile-detail-section`, AF Thứ tự đọc; CD `mobile.sr.cancelled-hazard`. D: Khung màn, Nhiệm vụ (Chi tiết), Elevation; A21. Gạch thứ ba theo S-H1 |
| A-H4 Khóa xoay ngang trượt 1.3.4 | high | áp (memlog `(override)` C-1 đổi) | E: FND Bề mặt, bảng C-n; RP Mobile; AF Hướng màn; `mobile-camera` Ràng buộc; Inspiration Bị loại. D: Layout & Spacing; Hiện trường (camera xoay ngang); Do's and Don'ts; A36 |
| S-H1 On Hold không ngắt màn chụp, nộp, báo, sheet đang mở | high | áp | E: IP Báo chất thải nguy hại (đoạn Nhiệm vụ sang Tạm dừng khi đang ở Mobile-7 đến Mobile-10), IP Thông báo đẩy (Nhiệm vụ khác: `mobile.msg.onhold-other` + `web.link.view`); IA Quy tắc ngăn xếp; `mobile-camera`, `mobile-decline-sheet`; SP 409 |
| S-H2 Chi tiết không tải lại khi về tiền cảnh, trước khi mở máy ảnh | high | áp (memlog) | E: SP Quy tắc chung (Tải lại); `mobile-hazard-button`, `mobile-camera`; IP Chụp và nộp, Báo chất thải nguy hại |
| S-H3 Tín hiệu dừng chỉ qua push, push tắt im lặng được | high | áp một phần: tải lại khi về tiền cảnh và dải nhắc không chặn ở Cần xử lý (memlog); MB4 thêm câu `channel_id` của `TASK_ON_HOLD` lúc app đã tắt. Không áp: hỏi lại quyền ở lần đầu Nhận hay mở máy ảnh, màn hướng dẫn tắt tối ưu pin theo hãng (chủ dự án chọn dải nhắc) | E: FND Thông báo; `mobile-permission-explainer` (biến thể khối); SP Cần xử lý, Mobile-3; IP Thông báo đẩy, Xin quyền; RP; CD `mobile.notif.off`; OQ MB4. D: Khung màn (biến thể khối); A40 |
| S-H4 Dải Tạm dừng thiếu "rời hiện trường" | high | áp, dòng thêm là `[ASSUMPTION]` chờ chủ dự án duyệt vì chạm ĐỈNH đã duyệt | E: VT Hai câu On Hold; `mobile-hazard-band`; KF UJ-9 #4; CD `mobile.hazard.onhold-leave`, `mobile.sr.onhold`. D: Khung màn (dải); A21 |
| S-H5 UJ-9 #5 tả thông báo không có trong bảng | high | áp theo quyết định memlog (thu hồi vì nguy hại đi kênh An toàn, tiêu đề có "rời hiện trường") + chuyển Open Question MB25 (backend phân kênh theo lý do) | E: IP Thông báo đẩy (tách hai hàng `TASK_CANCELLED`); FND Thông báo; SP Vòng đời (Đã thu hồi); KF UJ-9 #5; **sửa chéo bề mặt**: phần Web, UJ-9 nhánh lỗi 1 bước 3. OQ MB25 |
| S-H6 Ngõ cụt ở Chờ nghiệm thu | high | áp (memlog: câu an toàn cố định) + chuyển Open Question MB26 | E: `mobile-hazard-button`, `mobile-detail-section`, `mobile-evidence-review` (409); SP Vòng đời; IP Báo chất thải nguy hại; KF UJ-9 nhánh lỗi; CD `mobile.hazard.safety`. D: Nhiệm vụ (Chi tiết) |
| S-H7 Hàng đợi không phân loại lỗi | high | áp | E: IP Hàng đợi (bảng Kết quả gửi), `mobile-pending-evidence`; CD `mobile.pending.login`, `.update`, `.quota`, `.resumed`, `.stuck` biến thể nguy hại; A37 |
| S-H8 Màn 426 chặn cả báo nguy hại | high | áp một phần: giữ chặn (memlog), thêm câu an toàn, số nháp còn trên máy, "cài đè, không gỡ app", chuyển miễn 426 thành MB27. Không áp: ghi MB8 là việc trước thí điểm (lịch do đội dự án) | E: `mobile-update-blocker`; KF nhánh App cũ; RP; CD `mobile.update.body`, `mobile.update.drafts`; OQ MB27. D: Khung màn (426) |
| R-FC1 ĐỈNH UJ-3 #7 chưa có bản thay thế theo MB1 | medium | áp | E: KF UJ-3 #7 (hai dòng con) |
| R-CC1 Nút gửi Mobile-10 trùng id `mobile.btn.hazard` | medium | áp | E: CD `mobile.btn.hazard-submit`; `mobile-hazard-button` (Ràng buộc), `mobile-action-bar`, `mobile-evidence-review`. D: Khung màn, Hiện trường, Do's and Don'ts |
| R-CC2 Hình `mobile-camera` thiếu nhiều phần tử | medium | áp | D: Hiện trường (thứ tự từ trên xuống, token), frontmatter `mobile-camera`; E: `mobile-camera` (Bố cục) |
| R-CC3 Khối mời bật thông báo chưa có biến thể | medium | áp | E: `mobile-permission-explainer` (Biến thể khối); SP Thông báo. D: Khung màn; frontmatter `blockBorderLeft`; A40 |
| R-CC4 Sửa họ tên ở Hồ sơ chưa có component | medium | áp (sửa tại chỗ bằng `text-input`, không thêm màn) | E: SP Hồ sơ (Sửa họ tên); CD `mobile.btn.save-name`, dùng lại `web.btn.cancel` |
| R-SC1 Hàng "Trở lại sau khi Cờ bị gỡ" ghi nút nguy hại "Hiện" | medium | áp | E: SP Vòng đời ("Như trạng thái trước") |
| R-BL1 DESIGN chép hành vi của EXPERIENCE | medium | áp một phần: DESIGN bỏ danh sách nút theo trạng thái, điều kiện hiện nút nguy hại, trạng thái sheet, điều kiện khóa nút chụp; trỏ sang EXPERIENCE. Giữ các câu hình gắn với trạng thái (dải, khối chờ gửi) | D: Material 3 theme (câu mở), Khung màn, Nhiệm vụ, Hiện trường |
| R-IN1 C-n, F-n trỏ vào tệp `.working/` chưa commit | medium | áp một phần: thêm bảng tra C-1..C-13 ở Foundation. F-n vẫn trỏ `.working/source-digest-flutter.md`; cần commit năm tệp Flutter ở `.working/` cùng spine (không commit trong lượt này) | E: FND Hai bối cảnh dùng, Thuật ngữ |
| R-IN2 Khoảng 35 `[ASSUMPTION]` không trỏ về dòng A | medium | áp | D: Sổ giả định A34–A44, câu mở sổ; E: mọi `[ASSUMPTION]` ngoài Copy Deck có số A (Copy Deck gom ở A31); check E[10], D[3b] |
| R-SF1 `status: final` trong khi MB1–MB5 còn mở | medium | áp một phần: thêm dòng Trạng thái đầu Foundation, Mobile; frontmatter giữ `final` vì áp cho Mini App và Web | E: FND Mobile |
| A-M1 Nút khóa: cơ chế đọc lý do và vị trí dòng lý do | medium | áp | E: AF Nút khóa (`onPressed` + `Semantics(enabled: false, hint)`, dòng lý do trên nút); `mobile-camera`. D: Nút trên Mobile |
| A-M2 Tiêu điểm sau lệnh thành công; tiêu đề sheet | medium | áp | E: AF Tiêu điểm; `mobile-action-bar`, `mobile-decline-sheet`, `mobile-evidence-review`, `mobile-pending-evidence` |
| A-M3 Sheet từ chối không có nút đóng; ngoại lệ chặn đóng | medium | áp | E: `mobile-decline-sheet`; CD `mobile.sr.close`. D: Nhiệm vụ (Sheet), frontmatter `closeButtonSize`; A27 bỏ phần chặn đóng |
| A-M4 Quy tắc `snackbar` | medium | áp một phần: (a) `clearSnackBars`, (b) thông báo hệ thống khi gửi xong lúc chạy nền (phụ thuộc MB4), (c) đổi mật khẩu có `inline-message` ở Hồ sơ, (d) thời gian theo thiết lập Android. Hoãn polish: (e) `snackbar` che ô đang có tiêu điểm khi bàn phím mở (kiểm ở mock) | E: AF Thông báo động; IP Hàng đợi (Xong); SP Hồ sơ; `mobile-login`. D: Material 3 theme (`SnackBar`); A30 |
| A-M5 Vòng tiêu điểm bàn phím | medium | áp | D: Material 3 theme (bảng tiêu điểm theo widget), Do's and Don'ts; E: AF Vòng tiêu điểm; A30 |
| A-M6 Tiêu đề `top-bar` bị cắt ở 200% | medium | áp | D: Typography, Layout (reflow), Material 3 theme (`AppBar`), Khung màn; E: CP bảng (`top-bar`), AF Cỡ chữ |
| A-M7 Ngoại lệ nhãn tab: tooltip, huy hiệu | medium | áp | D: frontmatter `mobile-tab-bar`, Typography, Material 3 theme (`NavigationBar`, `Badge`), Khung màn; E: CP bảng, AF; A30 |
| A-M8 Kéo để tải lại là cách duy nhất | medium | áp | E: SP Quy tắc chung (Tải lại), IA Cần xử lý, Tất cả Nhiệm vụ; CD `mobile.list.updated`, `mobile.btn.reload`, `mobile.sr.list-result` |
| A-M9 Bản đồ: phóng to cần hai ngón; vị trí chữ chỉ khi lỗi | medium | áp | E: `mobile-detail-section`; CD `mobile.sr.map`. D: Nhiệm vụ (Chi tiết) |
| A-M10 Máy ảnh: nút chụp trên khung ngắm, trạng thái khóa, rung | medium | áp | D: Hiện trường, frontmatter `mobile-camera`; E: `mobile-camera`; CD `mobile.counter`; A26 |
| A-M11 Quyền từ chối một lần; vị trí gần đúng | medium | áp | E: `mobile-permission-explainer`, `mobile-camera`, IP Xin quyền; CD `mobile.perm.denied-once`, `mobile.gps.approximate`; A39 |
| A-M12 Đang gửi khóa Back không thời hạn (gộp S-M14) | medium | áp | E: `mobile-evidence-review`, `mobile-action-bar`, IP Hàng đợi (Khi nào tạo nháp); CD `mobile.sending.progress`; A37 |
| A-M13 "Nhận Nhiệm vụ" một chạm không nói hệ quả (gộp S-M4) | medium | áp (dòng hệ quả). Không áp phần tùy chọn tăng khoảng cách hai nút lên `{spacing.4}` (đo ở mock) | E: `mobile-action-bar`, IP Nhận và từ chối, SP Vòng đời; CD `mobile.accept.consequence`. D: Khung màn, frontmatter `mobile-action-bar` |
| S-M1 Ảnh đang chụp mất khi app chết, 401, 426 (gộp A-L10) | medium | áp (phiên chụp) | E: IP Hàng đợi (Phiên chụp), SP 401, 426; `mobile-camera`, `mobile-update-blocker`; A38; kiến trúc ở MB24 |
| S-M2 App tự đặt chip sau khi gửi thành công | medium | áp | E: SP Quy tắc chung (Sau mọi lệnh thành công); `mobile-action-bar`, `mobile-evidence-review`, `mobile-pending-evidence`, IP Hàng đợi (Xong) |
| S-M3 Bản nháp không gắn tài khoản trên máy dùng chung | medium | áp | E: FND Phiên; IP Hàng đợi (Giữ gì, Tự gửi); SP 401; CD `mobile.modal.logout-draft` |
| S-M5 Nút báo nguy hại bị khối lý do đẩy xa | medium | áp (nút lên trước khối lý do; thêm mục Kiểm) | E: `mobile-detail-section`, `mobile-hazard-button`, AF Thứ tự đọc, Kiểm; KF UJ-9 #2. D: Nhiệm vụ (Chi tiết, nút); A20 |
| S-M6 Chụp báo nguy hại không có chỉ dẫn đứng xa, không phóng to | medium | áp | E: `mobile-camera`, IP Báo chất thải nguy hại, KF UJ-9 #3; CD `mobile.hazard.distance`, `mobile.sr.zoom`. D: Hiện trường; A26 |
| S-M7 Câu chữ hứa sai | medium | áp (bốn câu); hành vi dự phòng khi MB3 trả lời "không" ghi trong dòng MB3 | E: CD `mobile.hazard.consequence`, `mobile.err.session`, `mobile.err.invalid-state`, `mobile.gps.none-hazard`, `mobile.update.body`; OQ MB3 |
| S-M8 Nhận biết thu hồi vì nguy hại bằng so chuỗi | medium | chuyển Open Question MB25 (gộp với S-H5: mã nguyên nhân trong DTO) | E: OQ MB25; `mobile-hazard-band` ghi tạm dùng chuỗi tới khi có mã |
| S-M9 Hạn chót trôi qua khi nháp chưa gửi | medium | áp | E: `mobile-pending-evidence`, `mobile-task-row`, SP Nhãn suy ra, IP Hàng đợi (`TASK_DUE_SOON` thì thử gửi); CD `mobile.pending.deadline`. D: Hiện trường |
| S-M10 Nhiệm vụ của thành viên có lên Cần xử lý không | medium | áp | E: IA Cần xử lý, FND Thành viên, `mobile-task-row`; CD `mobile.row.member`. D: Nhiệm vụ (dòng 4) |
| S-M11 Vị trí cũ hoặc sai số lớn vẫn "Đã có vị trí" | medium | áp (ngưỡng sai số là setting do kiến trúc đặt) | E: `mobile-camera`, `mobile-evidence-review`, IP Chụp và nộp; A39 |
| S-M12 Báo nguy hại thứ hai khi đã Tạm dừng bị 409 | medium | chuyển Open Question MB28 + áp phía app (nháp kẹt biến thể nguy hại) | E: IP Báo chất thải nguy hại, `mobile-evidence-review`; CD `mobile.pending.stuck`; OQ MB28 |
| S-M13 Bộ nhớ đầy: "đã lưu trên máy" có thể sai | medium | áp | E: `mobile-evidence-review`, `mobile-camera`, SP Mọi màn, IP Hàng đợi, RP; CD `mobile.err.storage`; A38 |
| R-FC2 Người báo nhận chính `TASK_ON_HOLD` của mình | low | áp (không hiện thông báo hệ thống khi Mobile-6 của đúng Nhiệm vụ đang mở và dải đã hiện) | E: IP Thông báo đẩy; A40 |
| R-FC3 Trạng thái duyệt các nhánh lệch memlog | low | áp | E: KF Mobile — Quy ước, UJ-4 #5, Nhánh phụ; D: A33 |
| R-FC4 Đơn vị của anh Tuấn (F-14) | low | áp (bỏ tên phòng ở UJ-3 #1) | E: KF UJ-3 #1 |
| R-TK1 Vùng chạm 48dp chỉ ở văn xuôi | low | áp (chú thích trong khối `# Mobile` của frontmatter) | D: frontmatter |
| R-TK2 Bảng tương phản thiếu cặp | low | áp một phần: thêm `status-rejected` trên `surface-selected` 6.12 (đã kiểm lại). Hoãn polish: các cặp khác lens Accessibility tính (đều ≥ 4.78), ghi khi có mock | D: Colors, Mobile; check D[5] |
| R-CC5 `sr.photo` đọc "Thêm ảnh", Mobile hiện "Chụp thêm" | low | áp | E: CD `mobile.sr.photo`; `mobile-evidence-review`, `mobile-detail-section`, AF Nhãn đọc |
| R-CC6 10 chip lọc ở 320dp × 200% | low | chuyển Open Question MB23 (đo ở mock) | E: `mobile-filter-chips`; D: Layout (reflow); OQ MB23 |
| R-SC2 Mobile-6 tải lỗi dùng `err.list` | low | áp | E: CD `mobile.err.detail`; `mobile-detail-section`, SP |
| R-SC3 `mobile-update-blocker` không có điều khiển | low | áp một phần: Thử lại. Không áp: Đăng xuất, vì lệnh đăng xuất cũng nhận 426 | E: `mobile-update-blocker`. D: Khung màn |
| R-BL2 Phép tính 158dp và câu nguồn kiểm trong DESIGN | low | áp | D: Layout (bỏ phép tính, `OverflowBar`), Material 3 theme (câu nguồn rút thành trỏ `.working/flutter-m3-notes.md`) |
| R-IN3 "Đã từ chối" trùng nhãn Phản ánh Rejected | low | áp | E: VT Mobile |
| R-IN4 Một id gánh nhiều nút | low | áp | E: CD `mobile.btn.decline-submit`, `mobile.btn.evidence-submit`, `mobile.btn.capture-more`, `mobile.btn.done` |
| R-SF2 Bảng OQ Mobile khác cột; câu đã giải nằm trong bảng | low | áp | D: OQ Mobile (cột "Chặn build?", MB9 và MB10 thành ghi chú dưới bảng) |
| A-L1 Quy tắc xếp dọc từ 1.3 tính sai | low | áp (`OverflowBar`, bỏ `stackAtTextScale`) | D: frontmatter `mobile-action-bar`, Layout; E: `mobile-action-bar`, AF; A22 |
| A-L2 Tiêu đề Mobile-6 trùng nhãn tab | low | áp ("Chi tiết Nhiệm vụ") | E: CD `mobile.page.titles` |
| A-L3 Thông báo cùng loại đọc giống nhau; An toàn chỉ có âm | low | áp (rung riêng, mỗi Nhiệm vụ một thông báo, tên và mô tả kênh tiếng Việt; `VISIBILITY_PRIVATE` thành câu trong MB4) | E: IP Thông báo đẩy, FND Thông báo; OQ MB4; A40 |
| A-L4 Bộ đếm mượn "N/5" | low | áp | E: CD `mobile.counter`, `mobile.sr.photo`. D: Hiện trường |
| A-L5 Ngày giờ chỉ có dạng đọc ở dòng | low | áp | E: AF Ngày giờ; CD câu mở |
| A-L6 Ô nhập chưa khai báo mục đích | low | áp | E: `mobile-login` (Mobile-2 `AutofillGroup`), SP Hồ sơ (họ tên), AF Tiêu điểm |
| A-L7 "Xóa hiệu ứng động" chưa đủ chỗ | low | áp | E: AF Chuyển động |
| A-L8 Trợ giúp "liên hệ Admin" chỉ ở Mobile-13 | low | áp | E: CD `mobile.help.admin`; `mobile-login`, `mobile-update-blocker`, SP Hồ sơ, FND Phiên. D: Khung màn |
| A-L9 Back trên màn chặn không phản hồi | low | áp | E: `mobile-update-blocker` (`SystemNavigator.pop()`), `mobile-login`, IA Quy tắc ngăn xếp, SP Mobile-2; CD `mobile.err.password-required` |
| S-L2 Thông báo cũ trên khay, push sai thứ tự | low | áp | E: IP Thông báo đẩy; `mobile-hazard-band`; A40, A44 |
| S-L3 Đổi mật khẩu bắt buộc bị ngắt giữa chừng | low | áp | E: FND Phiên, SP Mobile-2, `mobile-login`; CD `mobile.err.password-retry` |
| S-L4 `IDEMPOTENCY_KEY_REUSED`; nội dung chưa khóa | low | áp | E: `mobile-evidence-review`, IP Hàng đợi (bảng Kết quả gửi); A37 |
| S-L5 "Đã gửi Minh chứng" khi gửi nền không nói Nhiệm vụ nào | low | hoãn polish: chạm chuỗi đã chốt `mobile.msg.evidence-sent`; một phần đã có thông báo hệ thống gắn Nhiệm vụ (A-M4 b) | — |
| S-L6 Thấy dấu hiệu nguy hại trong ảnh lúc ở văn phòng | low | chuyển Open Question MB26 (gộp câu thứ hai) | E: OQ MB26 |

## Đếm

| Hành động | Số |
| --- | --- |
| áp | 64 (gồm R-VR1, S-C2, S-H5, S-H6: áp kèm Open Question mới MB23–MB26) |
| áp một phần | 8 (S-H3, S-H8, R-BL1, R-IN1, R-SF1, A-M4, R-TK2, R-SC3) |
| chuyển Open Question | 4 (R-CC6 → MB23, S-M8 → MB25, S-L6 → MB26, S-M12 → MB28 kèm phần phía app) |
| hoãn polish | 1 (S-L5) |
| không áp (cả finding) | 0; phần không áp nằm trong dòng "áp một phần" và A-M13 (phần tùy chọn) |
| Cộng | 77 |

Theo mức: critical 2/2 áp; high 13/13 áp hoặc áp một phần (S-H3, S-H8 một phần theo quyết định chủ dự án).

## Sửa ngoài tiểu mục Mobile (sửa chéo bề mặt)

1. `EXPERIENCE.md`, phần Web, `### Web — UJ-9`, nhánh lỗi 1, bước 3: "anh Tuấn nhận thông báo phải rời hiện trường" → "anh Tuấn nhận thông báo trên kênh An toàn của app, tiêu đề có \"rời hiện trường\" (Mobile — UJ-9 nhánh 1 #5; MB25)" (S-H5; quyết định memlog về kênh của thông báo thu hồi vì nguy hại).

Không sửa dòng nào khác của Mini App hay Web. Các đoạn Mobile nằm ngoài `### Mobile` (gạch Mobile ở Tham chiếu hình của hai spine, ba gạch Mobile ở Tóm tắt nhanh của `EXPERIENCE.md`, khối `# Mobile` của frontmatter `DESIGN.md`) được tính là phần Mobile.

## Số mới

- **Open Questions:** MB23 key screen Mobile (kế hoạch mock HTML 360dp, nơi xác nhận A20–A28, A36) · MB24 bản đọc và phiên chụp trên máy (**chặn build**) · MB25 phân kênh `TASK_CANCELLED` theo lý do, mã nguyên nhân thu hồi · MB26 báo nguy hại từ Chờ nghiệm thu, báo khi chỉ thấy trong ảnh · MB27 miễn 426 cho route báo nguy hại · MB28 báo nguy hại thứ hai khi đã Tạm dừng. Sửa câu: MB3 (hành vi khi trả lời "không"), MB4 (`channel_id` lúc app tắt, `VISIBILITY_PRIVATE`).
- **Sổ giả định:** A34 bản đọc trên máy · A35 báo nguy hại trên máy · A36 hướng màn · A37 hàng đợi · A38 phiên chụp · A39 vị trí · A40 thông báo · A41 nền tảng · A42 danh sách và điều hướng · A43 chi tiết và thao tác · A44 phiên và tải lại. Sửa nội dung A20, A21, A22, A23, A26, A27, A30, A33.
- **Id `mobile.*`:** 53 → 92 (39 mới, danh sách ở `.working/mobile-contract.md` §11). Không bỏ id nào; `mobile.btn.decline`, `mobile.btn.evidence`, `mobile.btn.hazard` thu hẹp còn một nút. `sr.photo` không còn dùng ở Mobile (thay bằng `mobile.sr.photo`); thêm `web.btn.cancel`, `web.link.view` vào danh sách id dùng lại.
- **Component:** vẫn 14 tên `mobile-*`, trùng nhau ở hai spine.

## Kiểm

`/usr/bin/python3 .working/check-mobile-experience.py` và `/usr/bin/python3 .working/check-mobile-design.py`, mốc so là `.working/*.before-mobile-reviews.md`.

- `EXPERIENCE.md`: 13/13 đạt. Ngoài Mobile chỉ đổi đúng một dòng sửa chéo (Web UJ-9 #3); 92 id `mobile.*` có định nghĩa và được dùng, khớp hợp đồng; 34 id dùng lại có định nghĩa; 14 component; MB1–MB28 khớp hợp đồng; 14 màn có hành trình; link không hỏng; không "!", không "bạn"; mới: [10] 88 `[ASSUMPTION]` ngoài Copy Deck đều có số A, [11] mọi số A nhắc tới có ở sổ của `DESIGN.md`, [12] chéo `DESIGN.md` (14 tên trùng, MB dùng ở DESIGN có dòng, 45 id `mobile.*` của DESIGN có định nghĩa).
- `DESIGN.md`: 8/8 đạt. YAML parse, 116 tham chiếu token resolve; frontmatter chỉ đổi trong `mobile-*`; thân ngoài Mobile không đổi; 14 tên; sổ A20–A44, 28 `[ASSUMPTION]` đều có số A; link; 19 cặp tương phản tính lại đúng (thêm 6.12); mới: [6] chéo `EXPERIENCE.md` (tên, MB, cột "Chặn build?" khớp, id có định nghĩa).

## Còn lại

- Dòng "Rời hiện trường." trên dải Tạm dừng (S-H4) chạm ĐỈNH UJ-9 nhánh 1 đã duyệt: cần chủ dự án duyệt (A21).
- Năm tệp Flutter ở `.working/` (`flutter-proposal.md`, `source-digest-flutter.md`, `journeys-flutter.md`, `mobile-contract.md`, `flutter-m3-notes.md`) nên được commit cùng spine để tra C-n, F-n (R-IN1).
- Hành vi mặc định Flutter 3.50 mà lens Accessibility dựa vào chưa đối chiếu mã nguồn; spine ghi "kiểm lại trên Flutter 3.50 khi dựng" (AF Mức chuẩn).
- Mock HTML 360dp (MB23) dựng sau lượt này, theo spine đã sửa.
