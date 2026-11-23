# Validation Report — WRMS Mobile (app Flutter cho Cán bộ phòng ban)

- **DESIGN.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/DESIGN.md` (tiểu mục Mobile)
- **EXPERIENCE.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md` (tiểu mục Mobile)
- **Run at:** 2026-11-23

> **Ghi chú triage.** Báo cáo ghi nguyên kết quả ba reviewer, đã gộp trùng; chưa triage. Không có điểm tổng.

## Overall verdict
Về cơ học, phần Mobile sạch: mọi tham chiếu token resolve, 53/53 id `mobile.*` có định nghĩa, 14 component `mobile-*` có ở cả hai spine, số MB và Sổ giả định khớp nhau. Phần này phủ đủ UJ-3, UJ-4, phía app của UJ-7, UJ-9 nhánh 1 và bảy nhánh phụ, nên dùng được làm hợp đồng cho phần lớn story phía app. Rủi ro dồn vào luồng chất thải nguy hại: khi Cờ được xác nhận, Key Flows và bảng thông báo đẩy ghi kênh và tiêu đề khác nhau; báo nguy hại bị xếp hàng thì Chi tiết Nhiệm vụ không có trạng thái; nhãn đọc của dải đỏ sai ở Nhiệm vụ đã thu hồi. Thêm nữa, chưa màn nào có hình (Visual reference coverage là mục duy nhất ở mức thin), và năm câu chặn build còn mở trong khi frontmatter ghi `final`.

Hai lens thêm làm đổi bức tranh. Lens An toàn và mất mạng kết luận **chưa đủ an toàn để dựng phần hiện trường**, với 2 critical có chung một gốc: mọi tín hiệu dừng trên app chỉ hiện sau khi backend trả thành công. Báo nguy hại lúc mất sóng không có trạng thái dừng tại chỗ và có thể mất im lặng khi Minh chứng xếp hàng gửi trước (C1, gộp finding high của rubric); khởi động lạnh lúc không có sóng thì không tới được nút báo nguy hại (C2). Tám high của lens này đều nằm trên đường dừng: On Hold không ngắt màn chụp đang mở, Chi tiết không tự tải lại, push tắt im lặng được, dải Tạm dừng thiếu "rời hiện trường", UJ-9 #5 tả thông báo không có trong bảng, ngõ cụt ở Chờ nghiệm thu, hàng đợi không phân loại lỗi, màn 426 chặn cả báo nguy hại. Lens Accessibility không có critical và đánh giá phần nhìn là chắc nhất trong ba bề mặt, nhưng **chưa đủ để dựng và viết test phần TalkBack và xoay màn**: tên đọc gộp của dòng Nhiệm vụ đánh rơi thông tin, `liveRegion` thiếu cơ chế nên câu ở ĐỈNH UJ-9 nhánh 1 không chắc được đọc, dải đỏ có thứ tự đọc mâu thuẫn, khóa xoay ngang trượt 1.3.4.

Nên xử lý nhóm critical và high trước khi dựng key screen (MB23 đề xuất) và trước khi giữ `status: final` cho phần Mobile. Nhiều fix cần quyết định ngoài UX: lens An toàn đề xuất bảy câu hỏi mở mới cho PRD và kiến trúc (MB-a…MB-f, bổ sung MB3). Sau gộp trùng: 77 finding (2 critical, 13 high, 35 medium, 27 low) từ 89 finding gốc.

## Category verdicts
- Flow coverage — adequate
- Token completeness — strong
- Component coverage — adequate
- State coverage — adequate
- Visual reference coverage — thin
- Bloat & overspecification — adequate
- Inheritance discipline — adequate
- Shape fit — adequate
- Accessibility (lens thêm) — gốc 0 critical, 4 high, 13 medium, 10 low
- An toàn và mất mạng (lens thêm) — gốc 2 critical, 8 high, 14 medium, 6 low

## Findings by severity

### Critical (2)
**[An toàn]** — C1. Báo nguy hại khi mất mạng không có trạng thái trên máy, không có lệnh dừng, có thể mất báo cáo (§ EXPERIENCE.md:858, 863–871, 1108–1120, 1164, 1340, 1765, 2334, 2368)
(1) Không có lệnh dừng: anh Tuấn ở bãi sóng yếu, thấy kim tiêm, gửi ở Mobile-10 thì mất sóng; snackbar `mobile.msg.queued` biến thể nguy hại chỉ nói "đã lưu trên máy và sẽ tự gửi khi có mạng", không bảo dừng. Dải đỏ chỉ hiện sau khi gửi thành công, nên Mobile-6 vẫn là Đang xử lý, vẫn có "Nộp Minh chứng…" và nút báo nguy hại; thành viên kia không nhận được gì. (2) Mất báo cáo vì thứ tự gửi: Nhiệm vụ đã có Minh chứng chờ gửi; có sóng lại, hàng đợi gửi Minh chứng trước, Nhiệm vụ sang Submitted, báo nguy hại gửi sau gặp 409 (Story 12.9) và thành nháp kẹt mà không component nào hiện. Nhóm không bị tạm dừng, Cán bộ phụ trách thấy Minh chứng và có thể duyệt. (3) Báo trùng: nút vẫn hiện, bấm lại tạo nháp thứ hai với khóa mới. (4) Mất khi đăng xuất: `mobile.modal.logout-draft` chỉ hỏi khi còn Minh chứng chờ gửi. Rubric (State coverage) ghi cùng lỗ và thêm: quy tắc "Mỗi Nhiệm vụ một nháp" chưa nói khi có cả nháp Minh chứng lẫn nháp nguy hại.
Nguồn: An toàn C1 (critical); rubric State coverage (high)
Fix: Thêm trạng thái "Báo nguy hại chờ gửi" ở bảng Vòng đời và một component riêng (hoặc biến thể nguy hại của `mobile-pending-evidence`): vừa có nháp thì Mobile-6 hiện ngay dải nền `{colors.status-rejected}`, dòng đầu là câu dừng đã duyệt (`web.hazard.onhold`), dòng sau id mới `mobile.hazard.queued` "Báo cáo chưa tới Cán bộ phụ trách; app sẽ gửi khi có mạng. Báo trực tiếp cho Cán bộ phụ trách nếu có thể."; ẩn "Nộp Minh chứng…" và nút nguy hại; dòng ở Cần xử lý có nhãn riêng và đứng đầu cùng nhóm Tạm dừng. Quy tắc hàng đợi: nháp nguy hại luôn gửi trước; còn nháp nguy hại thì nháp Minh chứng không tự gửi. `mobile.msg.queued` biến thể nguy hại mở đầu bằng câu dừng; `mobile.modal.logout-draft` có biến thể nguy hại, nút chính Ở lại. Nhánh dự phòng của MB2 ("giữ trong phiên") vẫn phải có trạng thái dừng tại chỗ.

**[An toàn]** — C2. Mở app lúc không có sóng thì không tới được nút báo nguy hại (và Nộp Minh chứng) (§ EXPERIENCE.md:166, 321, 1104)
App đã tắt (vuốt tắt, hoặc máy diệt chạy nền); tới bãi không có sóng, mở app: Cần xử lý chỉ có `err.list` + Thử lại, không có dòng nào, nên không mở được Mobile-6, không có nút báo nguy hại, không chụp được Minh chứng. Quyết định "mất mạng thì giữ nháp và tự gửi" không bao giờ tới được trong tình huống hiện trường hay gặp nhất là khởi động lạnh lúc mất sóng; ĐỈNH UJ-3 cũng chỉ chạy nếu Mobile-6 tình cờ còn trong bộ nhớ. Rubric thêm: người nhận không xác nhận được Minh chứng của mình còn trên máy. Việc không lưu dữ liệu đọc là `[ASSUMPTION]` của spine; A5 và AD-19 quy tắc 6 chỉ giới hạn hàng đợi gửi lại.
Nguồn: An toàn C2 (critical); rubric State coverage (medium)
Fix: Lưu trên máy bản tóm tắt Nhiệm vụ đang mở theo tài khoản (id, Loại phản ánh, Khu vực, trạng thái, vai trò, Hạn chót; không ảnh, mô tả, tên người). Không tải được thì Cần xử lý hiện bản tóm tắt kèm "Dữ liệu lúc {giờ}; chưa cập nhật được."; Mobile-6 mở được ở dạng rút gọn có nút báo nguy hại (và "Nộp Minh chứng…" ở Đang xử lý, Bị trả lại); bản tóm tắt ghi Tạm dừng thì vẫn hiện dải đỏ. Xóa khi đăng xuất và khi server báo đã đóng. Thêm câu hỏi mở MB-a cho kiến trúc.


### High (13)
**[Visual reference coverage]** — Cả 14 màn Mobile chưa có hình, kể cả bản phác (§ DESIGN.md:788, 1631–1644; EXPERIENCE.md:105)
Mobile-6 (màn chồng nhiều lớp nhất: `top-bar`, dải đỏ dính, khối lý do, nút nguy hại, khối chờ gửi, sáu khối nội dung, thanh đáy) và Mobile-8 (màn hiện trường) chưa từng được dựng ở 360dp, 320dp và cỡ chữ 200%. A20–A29 và A31–A33 có cột "Xác nhận ở" là "Chưa nêu"; Open Questions, Mobile không có câu tương đương câu 1 của Mini App (dựng và duyệt key screen). Nhiều finding của Accessibility (M6, M7, M10, L1) và An toàn (M5) chỉ kiểm được khi có hình.
Fix: Thêm MB23 "Key screen Mobile", ít nhất Mobile-4, Mobile-6 ở Chờ nhận, Tạm dừng và có nháp, Mobile-8, Mobile-10; mỗi màn ở 360dp và 320dp, cỡ chữ 200%. Đặt MB23 làm nơi xác nhận A20–A28.

**[Accessibility]** — H1. Tên đọc gộp của `mobile-task-row` đánh rơi thông tin nhìn thấy trên dòng (§ EXPERIENCE.md:773, 2374; DESIGN.md:1459–1465, 1482–1486; WCAG 1.3.1, 4.1.2, 1.3.2)
Dòng có custom label thì TalkBack chỉ đọc đúng mẫu `"{Loại}, {Khu vực}, {trạng thái}, Hạn chót {ngày giờ}[, quá hạn][, chưa đọc]"`. UJ-3 #4: dòng đứng đầu vì "sắp quá hạn" nhưng anh Tuấn nghe "…, Đang xử lý, Hạn chót 25 tháng 11, 17 giờ" và không biết vì sao. Nhánh Nháp kẹt: dòng Đã thu hồi còn ở Cần xử lý vì "Minh chứng chờ gửi", TalkBack chỉ đọc "Đã thu hồi". Dòng Tạm dừng: không nghe "Dừng xử lý, không tiếp xúc chất thải", câu duy nhất nói phải làm gì. Đơn vị và Mức cuối cũng mất.
Nguồn: Accessibility H1 (high); rubric State coverage (medium)
Fix: Đổi mẫu theo thứ tự nhìn: `"{Loại phản ánh}, {Khu vực}, {Đơn vị}, Hạn chót {ngày giờ đọc}, Mức cuối {mức}, {trạng thái}[, quá hạn | sắp quá hạn][, Minh chứng chờ gửi][, Dừng xử lý, không tiếp xúc chất thải][, chưa đọc]"`. Dựng tên đọc và bốn dòng chữ từ cùng một view-model; widget test: `getSemantics(row).label` chứa mọi nhãn đang hiện. Cách ít mã hơn: bỏ custom label, dùng `MergeSemantics`, chỉ `ExcludeSemantics` cho chấm và icon.

**[Accessibility]** — H2. Thông báo động chỉ dựa vào `liveRegion`, thiếu cơ chế cho ba loại sự kiện; câu ở ĐỈNH UJ-9 nhánh 1 không chắc được đọc (§ EXPERIENCE.md:808, 826, 870, 1104, 1434–1444, 1766; DESIGN.md:1431; WCAG 4.1.3, 3.3.1)
(a) Câu bị át khi đổi màn: gửi báo nguy hại xong, app về Mobile-6, TalkBack đọc tên màn và dời tiêu điểm, nên `mobile.sr.onhold` của dải vừa hiện có thể bị bỏ, đúng bước ĐỈNH đã duyệt; `snackbar` ngay sau khi đóng màn cũng vậy. (b) Sự kiện không đổi chữ: bấm Nhận lúc mất sóng lần hai, `inline-message` vẫn đúng câu cũ nên TalkBack im lặng và anh Tuấn tưởng đã nhận; chạm nút chụp khi khóa cũng thế. (c) Đọc lặp: Mobile-6 tải lại khi quay về, khi trở lại tiền cảnh, khi kéo; nếu hiện `skeleton` thì dải và khối chờ gửi được dựng lại và đọc lại; 4G chập chờn làm khối đổi qua lại nhiều lần.
Fix: Sự kiện đi kèm đổi màn: đưa tiêu điểm vào dải đỏ (sau báo nguy hại) hoặc chip trạng thái (sau Nhận, Từ chối, Nộp); `snackbar` hiện sau khung hình đầu của màn đích; `liveRegion` làm dự phòng. Sự kiện không đổi chữ: xóa lỗi cũ khi lệnh bắt đầu, lỗi mới là node mới (`Key` mới); chạm nút khóa thì dời tiêu điểm tới phần còn thiếu. Đọc lặp: đã có dữ liệu thì tải lại không hiện `skeleton`, giữ `Key`; chỉ đọc dải khi Nhiệm vụ chuyển sang Tạm dừng hoặc Đã thu hồi vì nguy hại (nhớ id trong phiên); khối chờ gửi chỉ đọc trạng thái cuối. Ghi vào Accessibility Floor bảng "sự kiện → cơ chế → điều kiện đọc lại"; kiểm bằng widget test và TalkBack trên máy thật.

**[Accessibility]** — H3. Dải đỏ: thứ tự đọc mâu thuẫn, nhãn đọc sai khi thu hồi, không báo ở màn chụp/nộp của cùng Nhiệm vụ (§ DESIGN.md:1125, 1452, 1489–1491; EXPERIENCE.md:826, 1304, 1431, 2377; WCAG 1.3.2, 1.3.1, 4.1.3, 2.4.11)
DESIGN đặt dải "ngay dưới `top-bar`" ở Khung màn nhưng là mục 2 (sau đầu màn) ở Chi tiết Nhiệm vụ; EXPERIENCE cũng nói hai kiểu. Với kiểu sliver ghim sau đầu màn, TalkBack đọc "Đổ rác…, Tạm dừng, Hạn chót…" rồi mới tới "Dừng xử lý"; QA không có chuẩn để kiểm. Nhiệm vụ đã thu hồi vì nguy hại: mắt thấy `mobile.hazard.leave`, tai nghe `mobile.sr.onhold`, sai trạng thái và thiếu "rời hiện trường" (rubric cũng nêu). Thành viên kia báo trong lúc anh Tuấn đang ở Mobile-8/9 của cùng Nhiệm vụ: màn đang mở không đổi, anh nộp tiếp, gặp 409 (phần này trùng An toàn H1).
Nguồn: Accessibility H3 (high); rubric State coverage (medium)
Fix: Chốt dải nằm ngay dưới `top-bar` và ngoài vùng cuộn (`Column[AppBar, band, Expanded(scroll)]`); sửa danh sách Mobile-6 ở DESIGN và câu thứ tự đọc. Ngữ nghĩa `Semantics(container: true, header: true, liveRegion: true)`, nhãn bằng câu nhìn thấy; thêm id `mobile.sr.cancelled-hazard` (rubric gọi là `mobile.sr.leave`) "Nhiệm vụ đã thu hồi. Dừng xử lý, không tiếp xúc chất thải, rời hiện trường". `TASK_ON_HOLD` tới khi đang ở Mobile-7…10 của cùng Nhiệm vụ: hiện cùng dải dưới `top-bar`, khóa nút gửi với lý do `web.hazard.onhold`, giữ ảnh và chữ thành nháp.

**[Accessibility]** — H4. Khóa xoay ngang trượt 1.3.4 Orientation (AA) (§ EXPERIENCE.md:842, 1910; DESIGN.md:1071; WCAG 1.3.4, 1.4.10)
Cán bộ có điện thoại gắn cố định nằm ngang (giá đỡ trên xe máy hay xe lăn, hoặc không xoay được tay) mở app thấy cả màn quay 90°, không dùng được. 1.3.4 chỉ miễn khi hướng màn là thiết yếu; camera và danh sách không thuộc diện này. C-1 đã duyệt nói "khung 360dp, chỉ dọc" như phạm vi thiết kế; phần "khóa xoay" là `[ASSUMPTION]` riêng, và đây là chỗ trượt.
Fix: Tách "khung thiết kế dọc" (giữ C-1) khỏi "khóa xoay" (bỏ). Màn ngang dùng lại bố cục một cột, rộng tối đa khoảng 600dp, căn giữa; khung nhìn thấp dưới 480dp thì chỉ `top-bar` cố định, `mobile-action-bar` về cuối nội dung; camera xoay theo máy, điều khiển ở cạnh ngắn. Kiểm 14 màn ở hai hướng, 100% và 200%.

**[An toàn]** — H1. On Hold không ngắt màn Chụp ảnh, Nộp Minh chứng, Báo nguy hại, sheet Từ chối đang mở (§ EXPERIENCE.md:327, 829–842, 859, 880, 1304)
Anh Tuấn đang ở Mobile-8; thành viên kia vừa báo kim tiêm. `TASK_ON_HOLD` tới khi app đang mở: một dải heads-up thoáng qua, còn Mobile-6 tải lại bên dưới màn máy ảnh. Anh chụp tiếp, lại gần đống rác, bấm Nộp, nhận 409 với câu dự phòng trung tính `mobile.err.invalid-state`, cho đúng tình huống phải dừng. Cũng vậy ở Mobile-10 và sheet Mobile-7. (Accessibility H3 nêu cùng kịch bản ở gạch thứ ba.)
Fix: Mobile-7/8/9/10 đang mở cho Nhiệm vụ vừa sang Tạm dừng thì đóng lớp đang mở, giữ ảnh và chữ thành nháp kẹt, về Mobile-6 với dải đỏ, tiêu điểm TalkBack vào dải. On Hold của Nhiệm vụ khác: dải trong app ở đầu màn đang mở, chạm thì mở Mobile-6 đó. 409 mà kết quả tải lại là Tạm dừng thì hiện dải đỏ, không dùng câu dự phòng chung.

**[An toàn]** — H2. Chi tiết Nhiệm vụ không tải lại khi app trở lại tiền cảnh hay trước khi mở máy ảnh (§ EXPERIENCE.md:1104)
Quy tắc tải lại khi trở lại tiền cảnh chỉ áp cho danh sách. 8:10 mở Mobile-6 ở văn phòng rồi cất máy; push On Hold không tới (H3); 14:00 ở bãi mở máy: Mobile-6 cũ vẫn Đang xử lý, không dải đỏ, có "Nộp Minh chứng…"; anh bắt đầu dọn và chụp.
Fix: Mobile-6 tải lại khi trở lại tiền cảnh và gọi lại trạng thái trước khi mở Mobile-8 nếu có mạng; không tải được thì đầu màn hiện "Trạng thái lúc {giờ}; chưa cập nhật được" bằng `{colors.ink}`; ghi một lần ở State Patterns, Quy tắc chung.

**[An toàn]** — H3. Tín hiệu dừng chỉ đi qua push, mà push có thể tắt im lặng (§ EXPERIENCE.md:183, 302, 887, 1141, 1159, 1346, 2464 (MB4))
Chị Thu bấm "Để sau" ở lần đăng nhập đầu và từ đó không nhận push nào, kể cả `TASK_ON_HOLD`; lời nhắc duy nhất nằm ở tab Thông báo. Người dùng tắt kênh An toàn hay bật Không làm phiền. APK cài tay trên Xiaomi, Oppo, Vivo bị chặn tự khởi động hay tối ưu pin; app bị vuốt tắt thì FCM không tới. Cả ba không có cảnh báo trong app; NFR-6 chỉ bảo đảm thông báo có trong danh sách.
Fix: Mỗi lần trở lại tiền cảnh, kiểm quyền thông báo và mức quan trọng của kênh An toàn; tắt hay hạ mức thì Cần xử lý hiện `inline-message` cảnh báo không đóng được kèm `mobile.btn.open-settings` ("Thông báo An toàn đang tắt; app không báo được khi phải dừng xử lý."). Hỏi lại quyền một lần ở lần đầu Nhận hay mở máy ảnh; thêm màn hướng dẫn tắt tối ưu pin theo hãng; MB4 phải nói rõ `TASK_ON_HOLD` lúc app đã tắt có vào đúng kênh An toàn không (`channel_id`).

**[An toàn]** — H4. Dải đỏ Tạm dừng thiếu "rời hiện trường"; chỉ dẫn mạnh hơn lại đến muộn hơn (F-10) (§ EXPERIENCE.md:447, 823–824, 2309, 2377; DESIGN.md:1452)
Khi Tạm dừng, dải chỉ ghi "Dừng xử lý, không tiếp xúc chất thải"; "rời hiện trường" chỉ có trong tiêu đề push (có thể không tới) và trên dải của Nhiệm vụ đã thu hồi, mà bước thu hồi có thể sau cả buổi. Người mở app thay vì bấm push dừng tay nhưng đứng lại chờ tại chỗ. Story 12.9 và FR-33 ghi nội dung On Hold có "rời hiện trường". (Khác Accessibility H3: H3 về nhãn đọc ở Nhiệm vụ đã thu hồi, H4 về chữ nhìn thấy ở Tạm dừng.)
Fix: Giữ câu đã duyệt làm dòng đầu; thêm dòng thứ hai "Rời hiện trường." khi Tạm dừng; `mobile.sr.onhold` đọc cả hai dòng. Ghi vào A21 và hỏi chủ dự án vì chạm ĐỈNH đã duyệt.

**[An toàn]** — H5. UJ-9 nhánh 1 #5 tả thông báo không tồn tại (kênh An toàn, tiêu đề `mobile.hazard.leave` khi xác nhận Cờ) (§ EXPERIENCE.md:291, 1298–1302, 1610, 1767)
Xác nhận Cờ chỉ sinh `TASK_CANCELLED` (Story 12.15); bảng Thông báo đẩy ("nơi duy nhất ghi quy tắc này") xếp `TASK_CANCELLED`, kể cả vì chất thải nguy hại, vào kênh Nhiệm vụ với tiêu đề cố định theo loại (Story 9.7). Chỉ `TASK_ON_HOLD` mang `mobile.hazard.leave` và đi kênh An toàn (C-8). Web UJ-9 nhánh lỗi 1 #3 cũng ghi theo #5; mâu thuẫn có từ `.working/journeys-flutter.md` dòng 41 và còn ở `mobile-contract.md` §7. Kiến trúc gán `channel_id` (MB4) và backend đặt tiêu đề sẽ theo hai câu trả lời khác nhau: người đã tắt tiếng kênh Nhiệm vụ không nghe gì, tiêu đề kiểu "Nhiệm vụ bị thu hồi" đọc như việc bị chuyển cho người khác, và Nhiệm vụ Đã thu hồi rời Cần xử lý.
Nguồn: An toàn H5 (high); rubric Flow coverage (high)
Fix: Chọn một: (a) sửa #5 (và Web #3) cho khớp bảng: `TASK_CANCELLED` trên kênh Nhiệm vụ, mở Mobile-6 thì dải đổi sang `mobile.hazard.leave`; trong lúc chờ, Nhiệm vụ đã thu hồi vì nguy hại ở lại đầu Cần xử lý tới khi mở Mobile-6 một lần `[ASSUMPTION]`. (b) Thêm loại thông báo riêng "thu hồi vì chất thải nguy hại" đi kênh An toàn; payload không mang được lý do (AD-10 quy tắc 5) nên phải là loại riêng; vượt Story 9.7, đưa vào MB4/MB6 và câu hỏi mở MB-d.

**[An toàn]** — H6. Ngõ cụt: ở Chờ nghiệm thu không báo được nguy hại, app không chỉ cách khác (§ EXPERIENCE.md:815, 1112, 1114)
Anh Tuấn nộp Minh chứng ở bãi sóng yếu rồi lên xe; hàng đợi tự gửi, Nhiệm vụ sang Chờ nghiệm thu. Thành viên còn ở bãi lật ra túi kim tiêm: nút báo nguy hại đã ẩn, app không nói phải làm gì. FR-42 và Story 12.9 chỉ cho báo ở Assigned, Accepted, Returned; spine làm đúng nguồn nhưng không có lối thoát, trong khi PRD §4 vẫn đòi "dừng việc".
Fix: Câu hỏi mở MB-b: cho báo từ Submitted (backend đã chuyển Submitted sang On Hold khi nguồn khác báo). Trong lúc chờ, Mobile-6 ở Chờ nghiệm thu có dòng tĩnh "Thấy chất thải nguy hại: dừng xử lý, rời hiện trường, báo trực tiếp Cán bộ phụ trách."; 409 của báo nguy hại vì đã Chờ nghiệm thu thì hiện chính câu này.

**[An toàn]** — H7. Hàng đợi không phân loại lỗi; "Sẽ tự gửi khi có mạng" sai ở nhiều trạng thái (§ EXPERIENCE.md:869, 901, 1131, 1136, 1321–1331, 2315)
Chỉ 409 và `UPLOAD_EXPIRED` được định nghĩa. Gửi nền gặp 413 (lặp mãi), 429 hạn mức ngày (lặp tới hôm sau), 400 thiếu tọa độ, 401 do bị khóa, 426, 404 (máy dùng chung): khối vẫn ghi "Sẽ tự gửi khi có mạng". Sau gỡ Cờ spine nói app không tự gửi nhưng thân khối vẫn hứa tự gửi, và không nhắc kiểm lại ảnh chụp trước khi Tạm dừng.
Fix: Thêm bảng kết quả gửi vào Hàng đợi, mỗi lớp lỗi một chữ riêng ở `mobile.pending.*`, áp chung cho nháp nguy hại: Tạm thời (mất mạng, hết giờ, 5xx, 429 tần suất) → "Sẽ tự gửi khi có mạng"; 401 → "Đăng nhập lại để gửi"; 426 → "Cập nhật app để gửi"; 429 hạn mức ngày → "Gửi lại được sau {giờ}"; Vĩnh viễn (400, 403, 404, 409, 413, `IDEMPOTENCY_KEY_REUSED`) → kẹt, `message` của backend + Bỏ bản nháp; Sau gỡ Cờ → "Nhiệm vụ đã tiếp tục. Xem lại ảnh rồi bấm Thử lại" kèm Bỏ bản nháp.

**[An toàn]** — H8. Màn 426 chặn cả báo nguy hại lẫn xem Nhiệm vụ Tạm dừng, ở mỗi lần phát hành có enum mới (§ EXPERIENCE.md:898–901, 1803–1807, 1925, 2324; DESIGN.md:1455)
Phát hành bản có loại thông báo mới thì phiên bản tối thiểu tăng; APK cài tay qua Admin (MB8), cán bộ hiện trường chưa có. Thấy kim tiêm, mở app: Mobile-13 chặn mọi màn; push `TASK_ON_HOLD` vẫn tới nhưng bấm vào lại mở Mobile-13. `mobile.update.body` hứa "Bản nháp trên máy vẫn được giữ", chỉ đúng khi cài đè; gỡ app để cài APK ký khác thì nháp mất.
Fix: Mobile-13 thêm câu an toàn (như H6) và số nháp còn trên máy theo loại; `mobile.update.body` thêm "Cài đè bản mới, không gỡ app"; câu hỏi mở MB-e; MB8 ghi rõ là việc trước thí điểm.


### Medium (35)
**[Flow coverage]** — ĐỈNH UJ-3 #7 chưa có bản thay thế khi MB1 trả lời khác (§ EXPERIENCE.md:1735, 1325)
ĐỈNH cần app tự gửi khi chạy nền, chính là MB1 (chặn build). Hành trình chưa có ĐỈNH thay thế nếu kiến trúc trả lời "chỉ gửi ở tiền cảnh" hay "chỉ khi bấm Thử lại"; câu "`snackbar` ở lần mở app kế tiếp" chưa nói lúc app trở lại tiền cảnh có tính không.
Fix: Thêm hai dòng dưới #7, mỗi dòng là ĐỈNH ứng với một câu trả lời của MB1: chỉ tiền cảnh (khối chờ gửi chuyển sang đang gửi rồi biến mất khi anh mở app trên xe); chỉ bấm tay (ĐỈNH là bấm Thử lại ở `mobile-pending-evidence`).

**[Component coverage]** — Nút gửi của Mobile-10 lẫn với `mobile-hazard-button`; cùng id `mobile.btn.hazard` (§ DESIGN.md:1451; EXPERIENCE.md:817, 2357)
DESIGN đặt nút gửi ở Mobile-10 trong `mobile-action-bar` là nút chính "Báo chất thải nguy hại" (`FilledButton` cam đất); EXPERIENCE ghi nút báo nguy hại "không bao giờ là nút chính, không bao giờ nằm trong `mobile-action-bar`", Do's and Don'ts cũng cấm. Người dò từ id sang component có thể dựng nút gửi thành viền đỏ, hoặc bỏ vai nút chính của nó.
Fix: Tách id riêng cho nút gửi (ví dụ `mobile.btn.hazard-submit`); ghi rõ nút gửi ở Mobile-10 là `button-primary`; giới hạn câu "không bao giờ là nút chính" vào `mobile-hazard-button` ở Mobile-6.

**[Component coverage]** — Hình của `mobile-camera` chỉ có dải GPS và nút chụp (§ DESIGN.md:1503; EXPERIENCE.md:829–842)
Hành vi và bảng màn Mobile-8 còn cần hàng ảnh nhỏ kèm bộ đếm, nút "Xong", nút quay lại, dòng `mobile.gps.none-*`, `mobile.err.camera` + Thử lại, `mobile.err.location-off` + "Mở Cài đặt", nhưng chưa có chỗ đặt, cỡ hay màu trên nền `{colors.ink}`. Đây là màn hiện trường chính. (Liên quan Accessibility M10 và An toàn M6; giữ riêng vì nói về bố cục.)
Fix: Thêm thứ tự từ trên xuống và token cho từng phần tử.

**[Component coverage]** — Khối mời bật thông báo ở đầu Mobile-11 chưa có biến thể (§ EXPERIENCE.md:1159; DESIGN.md:1454)
State Patterns đặt khối "theo `mobile-permission-explainer`", nhưng component đó là màn toàn màn với `{typography.h1}` và `button-primary`. Chưa có hình (khung, nút, chỗ đứng trên các dòng `list-row`) và hành vi (đóng được không, khi nào hiện lại). (Liên quan An toàn H3: lời nhắc chỉ nằm ở tab Thông báo.)
Fix: Định nghĩa biến thể khối (như `inline-message` thông tin cộng `text-link`) hoặc một component riêng.

**[Component coverage]** — Họ tên sửa tại chỗ ở Hồ sơ (Mobile-12) chưa có component (§ EXPERIENCE.md:1162)
Chưa rõ vào chế độ sửa thế nào, nút Lưu ở đâu, hủy ra sao, lỗi hiện thế nào; DESIGN chỉ ghi `list-row`. (Accessibility L6 thêm: ô cần `AutofillHints.name` và nút Lưu rõ ràng.)
Fix: Thêm một dòng Component Patterns, ví dụ chạm dòng mở màn xếp chồng có `text-input` và nút chính Lưu ở `mobile-action-bar`.

**[State coverage]** — Hàng "Trở lại sau khi Cờ bị gỡ" ghi nút báo nguy hại "Hiện" cả khi trạng thái trước là Chờ nghiệm thu (§ EXPERIENCE.md:1119, 815, 1337)
Nhiệm vụ Chờ nghiệm thu cũng bị Tạm dừng và quay về Chờ nghiệm thu, mà ở trạng thái này nút phải ẩn; bấm thì nhận 409 (Story 12.9). Đây là bản đã lệch của quy tắc hiện/ẩn nút được chép ở năm chỗ (Bloat).
Nguồn: rubric State coverage (medium); An toàn L1 (low)
Fix: Đổi ô thành "Như trạng thái trước".

**[Bloat & overspecification]** — § Components, Mobile của DESIGN chép lại hành vi đã có ở EXPERIENCE (§ DESIGN.md:1445–1451, 1455, 1498, 1503; EXPERIENCE.md:178, 815, 1110–1120, 1335)
Nút theo trạng thái của `mobile-action-bar`, khi nào nút nguy hại hiện/ẩn, sheet từ chối đóng ra sao, GPS khóa nút chụp, 426, Cần xử lý không có huy hiệu. Riêng quy tắc hiện/ẩn nút nguy hại nằm ở ít nhất năm chỗ, và một bản đã lệch (State coverage, hàng Trở lại sau khi Cờ bị gỡ).
Fix: DESIGN chỉ giữ hình; điều kiện hiện thì trỏ sang EXPERIENCE.

**[Inheritance discipline]** — Định danh C-n, F-n và cột "Chặn build?" trỏ vào tệp `.working/` chưa commit (§ .working/flutter-proposal.md §1; source-digest-flutter.md §6; mobile-contract.md §9)
Năm tệp Flutter trong `.working/` đều untracked và không nằm trong `sources`. Người đọc gặp "(C-8)" hay "mâu thuẫn F-6" sẽ không tra được nếu các tệp không đi cùng.
Fix: Commit chúng cùng spine (như `.working/source-digest.md` của Web), hoặc thêm vào Foundation, Mobile một bảng C-n, mỗi ràng buộc một dòng.

**[Inheritance discipline]** — Sổ giả định Mobile nói gom "mọi `[ASSUMPTION]`" nhưng khoảng 35 dấu ở EXPERIENCE không trỏ về dòng A nào (§ DESIGN.md:1627)
Ví dụ Android API 24, khóa xoay ngang, `dio` và `flutter_riverpod`, sắp Cần xử lý trên máy, mỗi tab giữ ngăn xếp riêng, chờ GPS 15 giây, không có nút đèn flash, báo nguy hại không có hộp xác nhận, đăng xuất khi mất mạng. Vài giả định trong số này chính là chỗ các lens khác bắt lỗi (khóa xoay: Accessibility H4; không lưu dữ liệu đọc: An toàn C2).
Fix: Thêm các dòng này vào sổ, hoặc sửa câu mở thành "các giả định về hình" và đặt sổ riêng cho hành vi ở EXPERIENCE.

**[Shape fit]** — Frontmatter ghi `status: final` trong khi MB1–MB5 (chặn build) còn mở (§ DESIGN.md:4; EXPERIENCE.md:3)
Phần lớn 53 chuỗi `mobile.*` còn "chờ duyệt". Người dựng đọc frontmatter sẽ tưởng phần Mobile đã sẵn sàng. Lens An toàn còn đề xuất bảy câu hỏi mở mới (MB-a…MB-f, bổ sung MB3), làm khoảng cách này rộng hơn.
Fix: Thêm trạng thái theo bề mặt, hoặc một dòng đầu tiểu mục Mobile của Foundation: "Mobile chưa dựng được tới khi MB1–MB5 có câu trả lời".

**[Accessibility]** — M1. Nút khóa: "vẫn nhận chạm, lý do được đọc khi chạm" chưa dựng được với TalkBack; vị trí dòng lý do mâu thuẫn (§ EXPERIENCE.md:1429; DESIGN.md:1437, 1448; WCAG 4.1.2, 3.3.1, 1.3.2)
`onPressed: null` thì TalkBack đọc "đã tắt" mà không có lý do; giữ `onPressed` chỉ đổi hình thì không đọc "đã tắt". Android thường không gửi lệnh chạm tới node tắt, nên "chạm thì đọc lý do" không chạy. EXPERIENCE đặt dòng lý do dưới nút, DESIGN đặt trên nút.
Fix: Giữ `onPressed` (chạm khi không dùng TalkBack thì dời tiêu điểm tới phần thiếu) và bọc `Semantics(enabled: false, hint: <câu lý do>)`. Chốt dòng lý do trên nút, như `wizard-footer`; widget test: `hint` bằng chuỗi đang hiện.

**[Accessibility]** — M2. Sau lệnh thành công, nút vừa chạm biến mất và tiêu điểm không có chỗ về; sheet chưa có cách đọc tiêu đề (§ EXPERIENCE.md:807, 881, 1432; WCAG 2.4.3, 2.4.6)
Chạm đúp "Nhận Nhiệm vụ": nút không còn, tiêu điểm rơi về đầu màn hoặc mất. Gửi lý do từ chối xong thì "Từ chối…" đã ẩn, nên quy tắc "về nút Từ chối…" chỉ đúng khi đóng không gửi. Sheet không có `AppBar`, nên nhiều khả năng TalkBack đọc tên mặc định chứ không phải "Từ chối Nhiệm vụ" (kiểm trên 3.50).
Fix: Quy tắc mới: lệnh đổi trạng thái thành công thì tiêu điểm vào chip trạng thái đầu Mobile-6, `snackbar` đọc câu thành công. Đóng sheet không gửi thì về "Từ chối…". Tiêu đề sheet `Semantics(namesRoute: true, header: true)`. Khối chờ gửi biến mất khi đang có tiêu điểm thì tiêu điểm về chip.

**[Accessibility]** — M3. Sheet từ chối: không có nút đóng nhìn thấy; ngoại lệ "có chữ thì kéo và chạm lớp phủ không đóng" vừa thừa vừa khó dựng (§ EXPERIENCE.md:878; DESIGN.md:1499, 1638 (A27); WCAG 2.5.7, 2.5.1, 4.1.2)
Khi đã gõ chữ, đường đóng duy nhất là Back, mà với điều hướng cử chỉ Back là vuốt từ mép, khó với người run tay. Với TalkBack, lớp phủ vẫn đóng được sheet. Chữ đã gõ vẫn được giữ cho lần mở lại, nên chặn kéo và chặn lớp phủ không bảo vệ gì.
Fix: Bỏ ngoại lệ: mọi đường đóng đều đóng sheet và giữ chữ. Thêm nút đóng `x` 48dp ở đầu sheet, nhãn đọc `sr.close` "Đóng" (id mới). Bỏ phần sheet ở A27.

**[Accessibility]** — M4. `snackbar`: hàng đợi, thời gian tự tắt và câu xác nhận ở ĐỈNH UJ-3 chưa đủ quy tắc (§ DESIGN.md:1124, 1426 (A30); EXPERIENCE.md:1104, 1327, 2335; WCAG 4.1.3, 2.2.1, 2.4.11)
(a) `b2.removed` có Hoàn tác nên không tự tắt và chặn `mobile.msg.queued` phía sau (`ScaffoldMessenger` hiện từng cái một); về Mobile-6 câu Hoàn tác của màn đã đóng vẫn nằm đó. (b) Gửi xong khi app chạy nền: snackbar 5 giây hiện khi không ai nhìn. (c) `mobile.msg.password` không kèm thay đổi nhìn thấy, trái quy tắc của spine. (d) Không tôn trọng thiết lập "Thời gian thực hiện hành động" của Android. (e) Snackbar không tự tắt cộng bàn phím có thể che ô đang có tiêu điểm.
Fix: `clearSnackBars()` khi đổi màn và trước snackbar mới; snackbar có Hoàn tác giữ khi `accessibleNavigation`, nếu không thì 10 giây; thời gian hiện là lớn hơn của 5 giây và `getRecommendedTimeoutMillis`. Gửi xong lúc app không ở tiền cảnh: đăng thông báo hệ thống kênh Nhiệm vụ "Đã gửi Minh chứng" (phụ thuộc MB4), snackbar ở lần `resumed` kế tiếp. Hồ sơ hiện `inline-message` "Đã đổi mật khẩu.".

**[Accessibility]** — M5. Vòng tiêu điểm bàn phím không đặt được ở một chỗ trong theme; mặc định M3 chỉ phủ 10% (§ DESIGN.md:1428–1429 (A30); WCAG 2.4.7, 1.4.11)
Theo mặc định M3 (kiểm trên 3.50), `FilledButton` có tiêu điểm chỉ khác nút thường 1.20:1, `OutlinedButton` 1.22:1, dòng `InkWell` 1.31:1 (1.10:1 nếu `focusColor` giống lớp phủ nhấn). Flutter không có token "vòng tiêu điểm" chung; `splashColor`, `highlightColor` không chạm `ButtonStyle.overlayColor`; viền `accent` trên nền `accent` không thấy. Người dùng bàn phím Bluetooth không thấy tiêu điểm ngoài nắng.
Fix: Thay câu A30 bằng bảng widget × trạng thái: `FilledButton` tiêu điểm `side` 2px `{colors.ink}`; `OutlinedButton`, nút nguy hại, `FilterChip` `side` 2px `{colors.accent}` khi `WidgetState.focused`; dòng `InkWell` `focusColor` `{colors.surface-selected}` cộng viền `accent` 2px; trên nền `ink` của camera vòng `{colors.surface-base}`; trên dải đỏ vòng `on-accent`. Kiểm bằng bàn phím trên emulator và golden test.

**[Accessibility]** — M6. Tiêu đề `top-bar` bị cắt ở cỡ chữ 200% (§ DESIGN.md:1444; EXPERIENCE.md:1426, 2296; WCAG 1.4.4, 1.4.10)
`AppBar` cao cố định, tiêu đề một dòng cắt bằng dấu ba chấm (kiểm trên 3.50). Ở 200%, "Báo chất thải nguy hại" rộng khoảng 400dp trong chỗ khoảng 248dp (360dp) hay 208dp (320dp), còn "Báo chất thải…"; "Máy ảnh và vị trí", "Từ chối Nhiệm vụ", "Tất cả Nhiệm vụ" cũng bị cắt.
Fix: Tiêu đề `maxLines: 2`, `toolbarHeight` tính từ `textScaler` (ít nhất 56); thêm tiêu đề màn vào danh sách "không cắt chữ" ở § Typography; kiểm 14 tiêu đề ở 320dp × 200%.

**[Accessibility]** — M7. Ngoại lệ nhãn tab: phần bù chưa kiểm được; huy hiệu nằm ngoài ngoại lệ nhưng bị cắt ở 200% (§ DESIGN.md:1026, 1421, 1443; EXPERIENCE.md:1425; WCAG 1.4.4)
(a) Tooltip bù cho nhãn tắt khoảng 1.5 giây sau khi nhấc tay; người nhìn kém chưa kịp đọc. (b) Huy hiệu không bị kẹp 130%: chữ 13 thành 26dp trong viên cao cố định 20dp, số bị cắt; đây là chỗ lệch 1.4.4 thứ hai chưa được duyệt. (c) Ở 320dp mỗi mục rộng 80dp; "Thông báo" đậm ở 130% khoảng 78–82dp, sát hoặc tràn.
Fix: `TooltipThemeData(showDuration: 5 giây)`; huy hiệu `largeSize` = 20 × hệ số cỡ chữ (tối đa ×2), không kẹp chữ, `maxCount` 99; huy hiệu bằng 0 thì nhãn đọc chỉ là "Thông báo"; kiểm 320dp × 130%, tràn thì cho nhãn hai dòng.

**[Accessibility]** — M8. Kéo để tải lại là cách duy nhất làm mới danh sách theo ý người dùng (§ EXPERIENCE.md:1104; IA Mobile-5; WCAG 2.5.1, 2.1.1)
`RefreshIndicator` không có thao tác ngữ nghĩa cho TalkBack; chị Thu run tay hay dùng TalkBack chỉ còn cách rời màn rồi quay lại.
Fix: Thêm làm mới bằng một chạm: dòng "Cập nhật lúc 10:42 · Tải lại" (`text-link` 48dp) ở đầu danh sách, hoặc `IconButton` `refresh-cw` ở `AppBar.actions`; tải xong đọc `mobile.sr.list-result` "Đã tải lại, 5 Nhiệm vụ" (id mới).

**[Accessibility]** — M9. Bản đồ Vị trí: phóng to, di chuyển chưa có cách một ngón không kéo; vị trí dạng chữ chỉ có khi bản đồ lỗi (§ EXPERIENCE.md:793; DESIGN.md:1495; WCAG 2.5.1, 2.5.7, 1.1.1)
Nhóm có ba Phản ánh gần nhau, muốn phân biệt ghim phải phóng to bằng hai ngón; TalkBack gặp một khung bản đồ không tên; nút +/− mặc định của Google Maps không chắc đạt 48dp.
Fix: Luôn hiện vị trí từng Phản ánh bằng chữ dưới bản đồ; thêm nút phóng to, thu nhỏ, "Xem cả khu" tự dựng 48dp; khung bản đồ `ExcludeSemantics` với nhãn "Bản đồ vị trí, {N} ghim; vị trí ghi bên dưới".

**[Accessibility]** — M10. Máy ảnh: nút chụp có thể nằm trên khung ngắm; trạng thái khóa chưa có hình; chưa có phản hồi rung (§ DESIGN.md:1503, 1637 (A26); EXPERIENCE.md:829–842; WCAG 1.4.11, 4.1.2, 2.1.1)
`CameraPreview` thường phủ kín màn; nút chụp `#FFFCF5` trên trời hay tường trắng chỉ còn 1.06:1. Nút khóa không có hình riêng, lý do chỉ ở dải trên cùng, xa ngón cái. Dựng bằng `GestureDetector` thì không có vai trò nút. Ngoài nắng người dùng không chắc đã chụp chưa.
Fix: Hàng nút nằm trên dải `ink` đặc, hoặc vòng kép (2px `ink` ngoài, 2px `surface-base` trong). Nút chụp là `IconButton`/`InkWell` có `Semantics(button: true, label: mobile.sr.shutter)`. Khóa: vòng rỗng kèm dòng lý do ngay trên nút. Mỗi lần chụp: `HapticFeedback.mediumImpact()` và bộ đếm đọc "Đã chụp {N} ảnh".

**[Accessibility]** — M11. Quyền máy ảnh và vị trí: từ chối một lần thì không phản hồi; vị trí gần đúng nhận lời khuyên sai (§ EXPERIENCE.md:890, 893, 1342–1350; WCAG 3.3.1, 3.3.3, 4.1.3)
Lỡ chạm "Không cho phép": hộp đóng, màn y như trước, TalkBack im lặng. Android 12+ cho chọn "Vị trí gần đúng"; khi đó Mobile-8 khuyên "bật định vị hoặc ra chỗ thoáng", trong khi cách sửa thật là bật "Vị trí chính xác". (Liên quan An toàn M11 về vị trí cũ; giữ riêng.)
Fix: Sau một lần từ chối: `inline-message` lỗi `mobile.perm.denied-once` "Chưa cho phép {quyền}. Bấm Tiếp tục để cho phép." Vị trí gần đúng: `mobile.gps.approximate` "Vị trí đang ở chế độ gần đúng. Minh chứng cần vị trí chính xác." kèm `mobile.btn.open-settings`, ở Mobile-8 và Mobile-14.

**[Accessibility]** — M12. Đang gửi thì khóa nút quay lại và Back nhưng không có thời hạn (§ EXPERIENCE.md:808, 857, 1323; WCAG 4.1.3, 2.2.1, 2.1.2)
Ba ảnh 2 MB trên 4G chập chờn, hoặc máy có vạch sóng mà không có dữ liệu: nút ghi "Đang gửi..." rồi im lặng nhiều phút, Back khóa. An toàn nhấn thêm: người dùng đứng ở Mobile-10, cạnh chất thải, không rời được màn. "Không nhận được phản hồi" chưa có con số; `dio` mặc định không đặt thời hạn, nên hàng đợi có thể không bao giờ được tạo.
Nguồn: Accessibility M12 (medium); An toàn M14 (medium)
Fix: Ghi thời hạn phía app (Accessibility gợi ý 15 giây chưa kết nối hoặc 30 giây không thêm byte; An toàn gợi ý 20 giây `[ASSUMPTION]`). Hết hạn thì Minh chứng vào hàng đợi (C-5); Nhận, Từ chối thì hiện `mobile.err.offline-action`. Tiến độ "Đang gửi ảnh 2/3" đọc mỗi khi xong một ảnh. Với Minh chứng, cho Back khi đang gửi: rời màn thì lệnh thành nháp chờ gửi.

**[Accessibility]** — M13. "Nhận Nhiệm vụ" một chạm, không hoàn tác được, không nói hệ quả (§ EXPERIENCE.md:807, 1310, 1356; DESIGN.md A22; WCAG 3.3.4)
Một tay cầm máy, ngón cái tì đúng góc phải dưới, chỗ "Nhận Nhiệm vụ"; hoặc định bấm "Từ chối…" (trái) mà trượt sang phải. Nhiệm vụ sang Đang xử lý, mọi Người gửi được báo, Từ chối không còn (FR-27); chỉ Cán bộ phụ trách thu hồi được. Mobile-10 có dòng hệ quả, lệnh Nhận thì không.
Nguồn: Accessibility M13 (medium); An toàn M4 (medium)
Fix: Giữ một chạm. Ở Chờ nhận đặt dòng hệ quả trên thanh, id mới `mobile.accept.consequence` "Nhận xong thì không từ chối được nữa; Người gửi được báo đang xử lý.", gắn vào nút bằng `Semantics(hint)`; có thể cách hai nút `{spacing.4}`.

**[An toàn]** — M1. Ảnh đang chụp chưa thành nháp bị mất khi app chết, khi rời app, khi gặp 401 hoặc 426 (§ EXPERIENCE.md:835, 849, 1131, 1323)
Ở Mobile-10 đã chụp hai ảnh kim tiêm, đang gõ ghi chú thì chuyển sang gọi điện; máy yếu diệt app; mở lại thì mất, phải lại gần đống rác chụp lại. 401 hay 426 lúc đang ở Mobile-8 thì app nhảy sang Mobile-1 hay Mobile-13 và bỏ phiên chụp. Accessibility L10 thêm: Admin đặt lại mật khẩu đúng lúc chị Thu gõ lý do từ chối, đăng nhập lại xong thì lý do mất.
Nguồn: An toàn M1 (medium); Accessibility L10 (low)
Fix: Ghi mỗi ảnh và siêu dữ liệu xuống thư mục app ngay khi chụp thành "phiên chụp" theo Nhiệm vụ; chữ đang soạn (lý do, ghi chú) giữ cùng; khôi phục khi quay lại Mobile-6, đăng nhập lại cùng tài khoản hay cập nhật xong, mở lại đúng màn. Bỏ chỉ qua `mobile.modal.discard-draft`. Bắt buộc với báo nguy hại, nên có với Minh chứng.

**[An toàn]** — M2. Sau khi gửi thành công, app tự đặt chip thay vì đọc lại server; có thể giấu dải đỏ (§ EXPERIENCE.md:851, 868, 1327)
Lần nộp đầu tới backend nhưng mất phản hồi; sau đó Nhiệm vụ sang Tạm dừng (hoặc Bị trả lại); hàng đợi gửi lại cùng khóa, theo AD-19 quy tắc 3 backend trả kết quả cũ như thành công; app hiện "Đã gửi Minh chứng" và tự đặt chip Chờ nghiệm thu, trong khi trạng thái thật là Tạm dừng (dải đỏ không hiện) hoặc Bị trả lại.
Fix: Sau mọi lần thành công, kể cả kết quả gửi lại, tải lại Mobile-6 và danh sách rồi lấy chip từ server; snackbar vẫn hiện.

**[An toàn]** — M3. Bản nháp không gắn với tài khoản trên máy dùng chung (§ EXPERIENCE.md:174, 1131, 1920)
Tài khoản A bị khóa hay hết phiên, B đăng nhập trên cùng máy: hàng đợi gửi nháp của A bằng phiên của B và nhận 404 (chưa định nghĩa, H7); B có thể thấy dòng "Minh chứng chờ gửi" và ảnh hiện trường của A; "mở lại Nhiệm vụ đang xem" mở Nhiệm vụ của A cho B. Rubric (State coverage) cũng nêu.
Nguồn: An toàn M3 (medium); rubric State coverage (medium)
Fix: Gắn nháp, phiên chụp (M1) và bản tóm tắt (C2) với id tài khoản; hàng đợi chỉ gửi bằng phiên của đúng tài khoản; tài khoản khác thì không hiện, không gửi; hộp đăng xuất nói rõ số nháp của tài khoản đang đăng xuất; "mở lại Nhiệm vụ đang xem" chỉ khi cùng tài khoản.

**[An toàn]** — M5. Nút báo nguy hại bị khối lý do dài đẩy xuống xa (§ EXPERIENCE.md:786, 814; DESIGN.md:1489–1494, 1631 (A20))
Nhiệm vụ đã bị trả lại hai lần, mỗi lý do hiện nguyên văn; ở 320dp và 200%, nút nằm dưới hai, ba màn cuộn. Đứng trước kim tiêm, một tay cầm máy, phải cuộn tìm nút. (Accessibility ghi cùng lưu ý ở mục đã kiểm, không thành finding.)
Fix: Đặt `mobile-hazard-button` ngay dưới đầu màn, trước khối lý do; hoặc chỉ mở sẵn lý do mới nhất. Thêm vào mục Kiểm: nút thấy được không cần cuộn ở 320dp × 200%.

**[An toàn]** — M6. Chụp ảnh báo nguy hại không có chỉ dẫn đứng xa, không phóng to được (§ EXPERIENCE.md:842, 1354, 1765)
Không phóng to được (chụm hai ngón cũng không được nêu), nên muốn ảnh rõ phải lại gần túi kim tiêm; chế độ báo nguy hại của Mobile-8, Mobile-10 không có câu an toàn nào.
Fix: Cho chụm hai ngón hoặc nút 1×/2×, ít nhất ở chế độ báo nguy hại; dải trên cùng Mobile-8 ở chế độ này thêm id mới "Chụp từ xa, không chạm vào chất thải."

**[An toàn]** — M7. Câu chữ hứa sai: "được báo ngay", "phiên đã hết", "bản nháp vẫn được giữ", "Đã tải lại" (§ EXPERIENCE.md:2311, 2314, 2324, 2342, 2348)
`mobile.hazard.consequence` hứa "Cán bộ phụ trách được báo ngay", trong khi cảnh báo trên web cập nhật theo truy vấn định kỳ và có thể trễ cả buổi; "Nhóm này" dễ hiểu thành Nhóm xử lý. `mobile.err.session` dùng cả khi tài khoản bị khóa. `mobile.err.invalid-state` nói "Đã tải lại" trước khi tải xong. `mobile.gps.none-hazard` hứa "Vẫn chụp và gửi được" trong khi MB3 còn mở, chưa có dự phòng.
Fix: `mobile.hazard.consequence`: "Sau khi gửi, mọi Nhiệm vụ của phản ánh này tạm dừng và Cán bộ phụ trách thấy cảnh báo trên web."; `mobile.err.session`: dùng `message` backend, dự phòng "Cần đăng nhập lại."; `mobile.err.invalid-state`: "Nhiệm vụ vừa được cập nhật."; ghi hành vi dự phòng của MB3 trong spine; `mobile.update.body` theo H8.

**[An toàn]** — M8. Nhận biết "thu hồi vì nguy hại" bằng cách so chuỗi lý do (§ EXPERIENCE.md:824, 1117)
Story 12.10 cho Cán bộ phường thu hồi Nhiệm vụ đang Tạm dừng với lý do tự gõ; khác chuỗi "Phát hiện chất thải nguy hại" thì không có dải đỏ; ngược lại gõ đúng chuỗi cho thu hồi thường thì dải hiện sai.
Fix: Câu hỏi mở MB-f: DTO `/assignee` trả nguyên nhân thu hồi dạng mã hoặc trạng thái Cờ của Nhóm; dải đỏ dựa vào mã, không dựa vào chữ.

**[An toàn]** — M9. Hạn chót trôi qua khi nháp chưa gửi; người dùng tưởng đã nộp (§ EXPERIENCE.md:771, 863–871, 1124–1125)
Nộp lúc 10:42 khi không có sóng rồi vuốt tắt app; Hạn chót 17:00 qua mà nháp chưa gửi; server tính quá hạn, Cán bộ phụ trách có thể thu hồi theo mẫu UJ-7, công việc thật bị bỏ. `TASK_DUE_SOON` vẫn tới dù anh "đã nộp"; spine không nói nhãn thời hạn có đi cùng "Minh chứng chờ gửi" không.
Fix: Còn nháp và Hạn chót dưới 24 giờ hoặc đã qua: khối chờ gửi thêm dòng `{colors.ink}` "Minh chứng chưa tới Cán bộ phụ trách. Hạn chót {ngày giờ}."; dòng Nhiệm vụ giữ nhãn thời hạn cạnh nhãn chờ gửi; nhận `TASK_DUE_SOON` cho Nhiệm vụ còn nháp thì thử gửi ngay.

**[An toàn]** — M10. Không rõ Nhiệm vụ của thành viên (và Tạm dừng của thành viên) có lên Cần xử lý không (§ EXPERIENCE.md:178, 287–291; memlog 146)
Cần xử lý "chỉ chứa việc của mình phải làm", mà thành viên không có thao tác nào ngoài báo nguy hại. Người dựng có thể loại Nhiệm vụ của thành viên; khi đó lúc Tạm dừng dòng "đứng đầu" không hiện cho thành viên, trong khi thành viên thường là người trực tiếp dọn. Rubric (State coverage) cũng nêu.
Nguồn: An toàn M10 (medium); rubric State coverage (medium)
Fix: Ghi rõ Cần xử lý gồm cả Nhiệm vụ mình là thành viên ở Chờ nhận, Đang xử lý, Bị trả lại, Tạm dừng; Tạm dừng luôn đứng đầu bất kể vai trò; nêu dòng của thành viên khác gì (không chấm chưa đọc, có chữ thành viên).

**[An toàn]** — M11. Vị trí cũ hoặc sai số lớn vẫn hiện "Đã có vị trí" (§ EXPERIENCE.md:833–834, 893)
`geolocator` trả vị trí biết lần cuối (văn phòng) hay điểm sai 800 m: dải vẫn ghi "Đã có vị trí" và Minh chứng mang tọa độ văn phòng; Cán bộ phụ trách nghi ảnh cũ và trả lại. Chụp nhiều ảnh khi đi quanh bãi mà chỉ lấy vị trí một lần.
Fix: Chỉ nhận vị trí lấy sau khi màn mở, sai số dưới ngưỡng đặt trong setting `[ASSUMPTION]`, lấy cho từng lần chụp; chú thích ảnh ghi sai số; vị trí cũ hay thô thì Minh chứng coi như chưa có vị trí, báo nguy hại ghi `mobile.hazard.no-location`.

**[An toàn]** — M12. Báo nguy hại thứ hai khi Cờ đang Chờ xác nhận bị 409, không được ghi thêm nguồn (FR-51 vs Story 12.9) (§ EXPERIENCE.md:859, 1157, 1772)
Hai thành viên cùng báo; người thứ hai gửi sau khi Nhiệm vụ đã Tạm dừng thì nhận 409; ảnh và ghi chú (có thể là loại chất thải khác) không vào Cờ và thành nháp kẹt không có chỗ hiện. Mâu thuẫn mới, chưa có trong F-1..F-16: FR-51 nói nguồn mới khi Cờ Chờ xác nhận hay Đã xác nhận được ghi thêm vào Cờ, còn Story 12.9 trả 409 khi On Hold.
Fix: Câu hỏi mở MB-c cho epics và kiến trúc. Trên app: 409 của báo nguy hại mà tải lại ra Tạm dừng thì hiện dải đỏ kèm "Ảnh và ghi chú này chưa gửi, vẫn giữ trên máy", có Bỏ bản nháp.

**[An toàn]** — M13. Bộ nhớ đầy: "đã lưu trên máy" có thể sai (§ EXPERIENCE.md:842, 1324, 1921, 2334)
Máy còn vài MB, ghi nháp thất bại nhưng snackbar vẫn báo "đã lưu trên máy"; người dùng cất máy, Minh chứng hay báo nguy hại mất. Rubric (State coverage) cũng ghi: chưa có trạng thái hết bộ nhớ khi chụp hay lưu nháp.
Nguồn: An toàn M13 (medium); rubric State coverage (low)
Fix: Chỉ hiện `mobile.msg.queued` sau khi ghi tệp thành công; ghi thất bại thì lỗi chặn "Bộ nhớ máy đầy; chưa lưu được. Giữ màn này mở và thử gửi lại.", giữ các ảnh đã có; cảnh báo trước khi mở máy ảnh nếu dung lượng trống dưới ngưỡng.


### Low (27)
**[Flow coverage]** — Người báo nguy hại nhận chính `TASK_ON_HOLD` của mình khi đang nhìn dải đỏ (§ EXPERIENCE.md:1299, 1304; UJ-9 nhánh 1 #4)
Người báo cũng là Người nhận bị tạm dừng, nên nhận `TASK_ON_HOLD` kênh An toàn; app đang mở thì tự hiện thông báo hệ thống, tức máy kêu đúng lúc anh đang nhìn dải đỏ. UJ-9 nhánh 1 #4 không nói chuyện này.
Fix: Ghi một câu: thông báo cho chính người báo vẫn hiện, hay bị bỏ khi Mobile-6 của Nhiệm vụ đó đang mở.

**[Flow coverage]** — Trạng thái duyệt của các nhánh lệch memlog (§ EXPERIENCE.md:1723; DESIGN.md:1644 (A33); memlog 142, 147; prd.md:141)
Memlog ghi chủ dự án đã duyệt danh sách hành trình, gồm nhánh chị Thu và các nhánh phụ; Mobile — Quy ước và A33 vẫn ghi "chờ duyệt", "Chưa nêu". Nhánh "không chấp nhận lý do" của UJ-4 là Edge case nguyên văn PRD; chỉ phần chi tiết là giả định.
Fix: Ghi trạng thái theo memlog; ở UJ-4 #5 chỉ gắn `[ASSUMPTION]` cho phần chi tiết (về Đang xử lý cùng Hạn chót, `mobile.detail.decline-kept`).

**[Flow coverage]** — Mâu thuẫn F-14 (Đơn vị của anh Tuấn) không có số MB (§ EXPERIENCE.md:1729; prd.md:86; source-digest-flutter F-14)
UJ-3 #1 đặt anh ở Phòng Kinh tế, Hạ tầng và Đô thị, đơn vị chủ trì mọi phản ánh môi trường; UJ-4 lại lấy lý do Đơn vị của anh không có thiết bị thông cống.
Fix: Bỏ tên phòng ở UJ-3 #1, hoặc thêm F-14 vào Open Questions, Mobile.

**[Token completeness]** — Vùng chạm 48dp chỉ nằm ở văn xuôi; frontmatter component dùng lại vẫn trỏ `{spacing.tap-min}` (44) (§ DESIGN.md:1074, 166, 251)
`top-bar.backButtonSize`, `photo-tile.removeButtonSize`… vẫn là 44; code sinh theme theo frontmatter sẽ ra 44dp, và ở các `InkWell` tự dựng (nút bỏ ảnh, ghim) `materialTapTargetSize` không nới lên được.
Fix: Ghi giá trị đè cho Mobile ở frontmatter, hoặc thêm một dòng chú thích trong khối `# Mobile`.

**[Token completeness]** — Bảng tương phản thiếu cặp `status-rejected` trên `surface-selected` (§ DESIGN.md § Colors, Mobile)
Cặp gặp ở `mobile-hazard-button` và dòng Tạm dừng khi nhấn; tính lại 6.12:1, đạt. Lens Accessibility tính thêm các cặp spine chưa ghi (chip trạng thái trên nền và khi nhấn, trạng thái lỗi), đều ≥ 4.78.
Fix: Thêm cặp này, cùng các cặp Accessibility đã tính, vào bảng tương phản Mobile.

**[Component coverage]** — `sr.photo` đọc ô cuối là "Thêm ảnh", Mobile hiện "Chụp thêm" (§ EXPERIENCE.md:2058)
Nhãn đọc khác chữ nhìn thấy (WCAG 2.5.3).
Fix: Thêm biến thể Mobile "Chụp thêm"; làm cùng lượt với Accessibility L4 khi đổi `sr.photo`.

**[Component coverage]** — 10 chip lọc trong `Wrap` có thể chiếm phần lớn khung nhìn ở 320dp, 200% (§ DESIGN.md:1466; A25)
Chưa kiểm được vì không có hình.
Fix: Đo khi dựng key screen; nếu quá cao, cân nhắc thu hàng chip khi cuộn.

**[State coverage]** — Mobile-6 tải lỗi dùng `err.list` ("Chưa tải được danh sách.") (§ EXPERIENCE.md:791, 2016)
Câu sai ngữ cảnh ở màn chi tiết.
Fix: Thêm `mobile.err.detail`.

**[State coverage]** — `mobile-update-blocker` (Mobile-13) không có điều khiển nào (§ EXPERIENCE.md § mobile-update-blocker)
Không có Thử lại để kiểm lại phiên bản, không đăng xuất được trên máy dùng chung. (Liên quan An toàn H8 và Accessibility L9; giữ riêng vì H8 nói về việc chặn báo nguy hại, L9 về phím Back.)
Fix: Thêm "Thử lại" để gửi lại request; cân nhắc thêm Đăng xuất.

**[Bloat & overspecification]** — Phép tính 158dp và câu nguồn kiểm nằm trong DESIGN (§ DESIGN.md § Layout & Spacing, Mobile; § Components, Mobile — Material 3 theme)
(360 − 32 − 12) / 2 = 158dp và câu "đã kiểm với api.flutter.dev … ngày 23/11" không ai dựng cần đọc. Accessibility L1 thêm: chính phép tính này bỏ quên đệm nút.
Fix: Rút còn kết luận (hoặc thay bằng `OverflowBar` theo L1); để nguồn kiểm ở `.working/flutter-m3-notes.md`.

**[Inheritance discipline]** — Nhãn app "Đã từ chối" trùng chữ với nhãn Phản ánh Rejected của Mini App và Web (§ EXPERIENCE.md:390; Voice and Tone, Mobile)
Declined đã đóng (`user-x`, `{colors.warning}`) và Rejected (`circle-x`) cùng chữ; đây đúng là lý do Web tránh "Bị từ chối". Quyết định nhãn là của chủ dự án; rủi ro ở lúc Cán bộ phụ trách và Cán bộ phòng ban trao đổi.
Fix: Thêm một câu ghi chỗ trùng này ngay cạnh câu về "Đang xử lý" ở Voice and Tone, Mobile.

**[Inheritance discipline]** — Một id gánh nhiều nút có vai khác nhau (§ EXPERIENCE.md:2356)
`mobile.btn.evidence` gồm "Nộp Minh chứng…", "Nộp Minh chứng", "Chụp thêm", "Xong" (hai cái sau còn dùng ở chế độ báo nguy hại); `mobile.btn.decline` gồm cả nút mở sheet lẫn nút gửi.
Fix: Tách mỗi nút một id, cùng lượt với `mobile.btn.hazard` (Component coverage).

**[Shape fit]** — Bảng Open Questions, Mobile ở hai spine khác cột; câu đã giải vẫn nằm trong bảng (§ DESIGN.md:1616)
DESIGN ghi "Chặn build" bằng chữ đậm trong cột "Chặn gì", EXPERIENCE có cột riêng "Chặn build?"; MB9, MB10 đã giải quyết.
Fix: Dùng cùng cột với EXPERIENCE; chuyển câu đã giải xuống một dòng ghi chú dưới bảng.

**[Accessibility]** — L1. Quy tắc "từ cỡ chữ 1.3 thì xếp dọc" tính sai; nên dùng `OverflowBar` (§ DESIGN.md:1075, 1082; frontmatter mobile-action-bar.stackAtTextScale; WCAG 1.4.10, 1.4.4)
Phép tính bỏ quên đệm nút: "Nhận Nhiệm vụ" khoảng 125dp cộng đệm 32 là 157dp trong ô 158dp ở 360dp; ở 320dp ô còn 138dp nên nhãn xuống dòng ngay ở 100%. Không mất chữ, nhưng ngưỡng 1.3 không đúng và không kiểm được.
Fix: `OverflowBar(spacing: 12, overflowSpacing: 12)`, con [Từ chối…, Nhận Nhiệm vụ]; xóa `stackAtTextScale` và câu "từ 1.3".

**[Accessibility]** — L2. Tiêu đề Mobile-6 "Nhiệm vụ" trùng nhãn tab thứ hai (§ EXPERIENCE.md:2296; WCAG 2.4.2, 2.4.6)
Mở từ thông báo đẩy, TalkBack đọc "Nhiệm vụ"; người nghe không biết đang ở danh sách hay chi tiết.
Fix: "Chi tiết Nhiệm vụ" (tên màn spine vẫn dùng ở IA); dài hơn thì theo M6.

**[Accessibility]** — L3. Thông báo đẩy cùng loại đọc giống hệt nhau; kênh An toàn chỉ có âm (§ EXPERIENCE.md:182–184, 1288–1306; WCAG 1.3.3, 2.4.6)
Ba "Nhiệm vụ mới" trong khay đọc giống nhau; người nghe kém hay đứng ở bãi ồn có thể bỏ lỡ `TASK_ON_HOLD`.
Fix: Kênh An toàn rung theo mẫu riêng; gộp thông báo theo Nhiệm vụ; mô tả kênh bằng tiếng Việt. Tùy chọn (MB4): `VISIBILITY_PRIVATE` với `publicVersion` chỉ có tiêu đề cố định, đúng C-9.

**[Accessibility]** — L4. Bộ đếm ảnh và `sr.photo` mượn "N/5" của Mini App, trong khi Mobile không có số tối đa (§ DESIGN.md:1504; EXPERIENCE.md:1961, 2058; MB13; WCAG 1.3.1, 3.3.2)
Người nghe nhận một giới hạn không tồn tại trên Mobile.
Fix: Id mới `mobile.counter` "{N} ảnh"; `sr.photo` dạng "Ảnh 2 trên {N}"; đổi lại khi MB13 có số tối đa.

**[Accessibility]** — L5. Ngày giờ chỉ có dạng đọc ở dòng Nhiệm vụ (§ Copy mobile.row.meta, mobile.detail.reason, mobile.pending.body; WCAG 1.3.1)
"25/11/2026 · 17:00" đọc bằng giọng tiếng Việt có thể thành "25 trên 11…" kèm "chấm".
Fix: Một hàm định dạng trả cặp (chữ nhìn, chữ đọc), dùng `Semantics(label:)` ở mọi chỗ có ngày giờ.

**[Accessibility]** — L6. Ô nhập: Mobile-2 và Hồ sơ chưa khai báo mục đích ô; chưa nêu cách đọc hai lỗi cùng lúc (§ EXPERIENCE.md:904–916; State Patterns, Hồ sơ; WCAG 1.3.5, 3.3.8, 3.3.1)
Chỉ Mobile-1 có gợi ý tự điền.
Fix: Mobile-2 `AutofillGroup` với `AutofillHints.password`/`newPassword`, không chặn dán, nút hiện mật khẩu; Họ tên ở Hồ sơ `AutofillHints.name`, nút Lưu rõ ràng; hai lỗi cùng lúc thì chỉ dời tiêu điểm tới ô lỗi đầu.

**[Accessibility]** — L7. "Xóa hiệu ứng động": Flutter không tự tắt; danh sách chỗ phải tắt mới có hai mục (§ EXPERIENCE.md:1445; WCAG 2.3.3 (AAA, spine tự cam kết))
Bật "Xóa hiệu ứng động" trên Android không tự tắt chuyển cảnh, splash, sheet, hộp thoại của Flutter.
Fix: Khi `MediaQuery.disableAnimationsOf` là true: `PageTransitionsTheme` không chuyển cảnh, `NoSplash.splashFactory`, sheet `AnimationStyle.noAnimation`, hộp thoại `Duration.zero`, chạm tab cuộn lên bằng `jumpTo`, bản đồ `moveCamera`; giữ `ProgressIndicator`.

**[Accessibility]** — L8. Trợ giúp "liên hệ Admin" chỉ có ở Mobile-13; Mobile-1 không nói quên mật khẩu thì làm gì (§ EXPERIENCE.md:170–175; mobile-login; WCAG 3.2.6, 3.3.3)
Người quên mật khẩu hoặc bị khóa không có chỉ dẫn ở màn đăng nhập.
Fix: Dòng cố định `mobile.help.admin` "Quên mật khẩu hoặc bị khóa: liên hệ Admin của phường." ở cuối Mobile-1, Hồ sơ và Mobile-13, cùng vị trí.

**[Accessibility]** — L9. Back trên màn chặn (Mobile-13, Mobile-2 bắt buộc) không phản hồi gì (§ EXPERIENCE.md:327; mobile-update-blocker; mobile-login; WCAG 2.1.2, 4.1.3)
Đạt 2.1.2, nhưng người dùng bấm Back không được báo gì.
Fix: Back ở Mobile-13 đưa app về nền (`SystemNavigator.pop()`); Back ở Mobile-2 bắt buộc hiện `inline-message` "Đổi mật khẩu để tiếp tục." kèm `text-link` Đăng xuất.

**[An toàn]** — L2. Thông báo cũ còn trên khay và push tới sai thứ tự (§ EXPERIENCE.md:1303–1305)
Sau Tạm dừng, "Nhiệm vụ sắp quá hạn" vẫn trên khay như mời làm tiếp. FCM không bảo đảm thứ tự: `TASK_RESUMED` có thể tới trước `TASK_ON_HOLD`; dải đỏ làm theo loại push thì hiện sau khi đã gỡ Cờ.
Fix: Mỗi Nhiệm vụ một thông báo trên khay, gắn id Nhiệm vụ, mới thay cũ; dải đỏ chỉ dựa vào trạng thái server sau khi tải lại.

**[An toàn]** — L3. Đổi mật khẩu bắt buộc bị ngắt giữa chừng (§ EXPERIENCE.md:171–172, 916)
App bị tắt lúc ở Mobile-2: mở lại thì vào thẳng Cần xử lý dù cờ phải đổi mật khẩu còn. Lệnh đổi tới server nhưng mất phản hồi: gửi lại với mật khẩu cũ thì nhận "mật khẩu hiện tại sai".
Fix: Khởi động thì đọc cờ từ `GET /me` rồi mới chọn màn; lỗi mật khẩu hiện tại sai ngay sau một lần hết giờ chờ thì gợi ý mật khẩu mới có thể đã có hiệu lực.

**[An toàn]** — L4. `IDEMPOTENCY_KEY_REUSED` chưa có cách hiện; nội dung chưa khóa sau lần gửi đầu (§ EXPERIENCE.md:850, 1340)
Ở nhánh dự phòng MB2, sửa ghi chú hay chụp thêm rồi gửi lại cùng khóa; nếu lần đầu đã tới thì backend trả 409 `IDEMPOTENCY_KEY_REUSED`.
Fix: Khóa nội dung sau lần gửi đầu; `IDEMPOTENCY_KEY_REUSED` thì tải lại Mobile-6, báo cáo đã có thì coi như xong.

**[An toàn]** — L5. "Đã gửi Minh chứng" khi gửi nền không nói Nhiệm vụ nào (§ EXPERIENCE.md:1327)
Nháp của hai Nhiệm vụ cùng được gửi lúc chạy nền; lần mở sau chỉ có một snackbar không tên.
Fix: Snackbar ghi Loại phản ánh, hoặc mỗi Nhiệm vụ một câu; làm cùng Accessibility M4(b).

**[An toàn]** — L6. Thấy dấu hiệu nguy hại trong ảnh lúc ở văn phòng: không có đường báo (§ EXPERIENCE.md:814–815)
Báo nguy hại đòi ảnh chụp tại chỗ (FR-51, nguồn `CAMERA`); chị Thu xem ảnh của Người gửi thấy can hóa chất mà không báo được, spine không nói nên làm gì.
Fix: Một dòng ở Mobile-6 hoặc Mobile-14 "Thấy dấu hiệu trong ảnh: báo Cán bộ phụ trách để gắn Cờ."; có thể thêm câu hỏi mở cho PRD.


## Ghi chú gộp trùng
89 finding gốc (rubric 32, Accessibility 27, An toàn 30) → 77 sau gộp. Mỗi finding gộp giữ mức cao nhất và ghi đủ nguồn ở finding chính; bản gộp vẫn hiện trong section gốc với chỉ dẫn "Gộp vào".
Rubric → An toàn: Flow coverage (kênh push khi xác nhận Cờ, high) → H5; State coverage (báo nguy hại xếp hàng, high) → C1; (mở app lúc mất mạng, medium) → C2; (máy dùng chung, medium) → M3; (thành viên trong Cần xử lý, medium) → M10; (hết bộ nhớ, low) → M13.
Rubric → Accessibility: State coverage (`mobile.sr.task-row`, medium) → H1; (nhãn đọc dải đỏ khi thu hồi, medium) → H3.
Giữa hai lens: An toàn M14 (gửi treo, Back khóa) → Accessibility M12; An toàn M4 (Nhận một chạm) → Accessibility M13; Accessibility L10 (401 làm mất chữ đang gõ) → An toàn M1. Ngược chiều: An toàn L1 (nút nguy hại sau gỡ Cờ, low) → State coverage (medium), vì rubric chấm cao hơn.
Liên quan nhưng giữ riêng vì nói về hai mặt khác nhau: Accessibility H3 (thứ tự và nhãn đọc của dải, Nhiệm vụ đã thu hồi) và An toàn H4 (chữ nhìn thấy của dải Tạm dừng thiếu "rời hiện trường"); gạch thứ ba của Accessibility H3 và An toàn H1 (On Hold khi đang ở màn chụp, H1 là chỗ chính); Component coverage `mobile-camera` (bố cục) với Accessibility M10 và An toàn M6; State coverage `mobile-update-blocker` (Thử lại, Đăng xuất) với An toàn H8 và Accessibility L9; Accessibility M11 (vị trí gần đúng) và An toàn M11 (vị trí cũ); Bloat (phép tính 158dp) và Accessibility L1; Component coverage `sr.photo` và Accessibility L4; Accessibility M4(b) và An toàn L5.

## Lời dẫn của reviewer

### Accessibility
Giọng phản biện giữ nguyên. Ở phần nhìn, đây là phần chắc nhất trong ba bề mặt: cả 16 cặp màu spine tự nêu khớp khi tính lại; trạng thái, nhãn suy ra, chưa đọc, chip lọc đang chọn, dải đỏ và nút báo nguy hại đều có dấu hiệu ngoài màu; mọi điều khiển có vùng chạm 48dp; nút ẩn hẳn chứ không khóa xám; ngoại lệ cỡ chữ gói gọn ở một chỗ; màn giải thích quyền đứng trước hộp hỏi của Android; không có thao tác vuốt hay nhấn giữ; chọn `Semantics(liveRegion: true)` thay `announce` là đúng với Android mới.

**Dựng được phần nhìn; chưa đủ để dựng và viết test phần TalkBack và xoay màn.** Không có critical: không việc chính nào bị chặn hẳn với TalkBack hay cỡ chữ 200%. Bốn nhóm vấn đề: (1) tên đọc gộp của dòng Nhiệm vụ đánh rơi thông tin nhìn thấy; (2) chính sách "chỉ dùng `liveRegion`" chưa có cơ chế cho sự kiện không đổi chữ, câu bị át khi đổi màn (gồm câu ở ĐỈNH UJ-9 nhánh 1) và câu đọc lặp khi tải lại; dải đỏ có thứ tự đọc mâu thuẫn và đọc sai khi thu hồi; (3) khóa xoay ngang trượt 1.3.4 (AA), và đây là `[ASSUMPTION]`, không phải quyết định đã chốt; (4) vài mặc định Material 3 không cho kết quả spine mong: tiêu điểm bàn phím 1.20–1.31:1, tiêu đề `AppBar` bị cắt ở 200%, huy hiệu bị cắt chữ, tooltip bù cho nhãn tab tắt sau khoảng 1.5 giây, `snackbar` có nút chặn hàng đợi.

**Phán quyết ngoại lệ nhãn tab: đứng được như đã viết.** Ngoại lệ chỉ ở một chỗ, có phần bù, TalkBack đọc đủ tên mục; nhưng phần bù chưa kiểm được và huy hiệu số không thuộc ngoại lệ mà vẫn bị cắt ở 200% (M7).

Chuẩn: WCAG 2.2 AA cộng bốn điều chủ dự án đặt cho Android. Hành vi mặc định Flutter/Material 3 theo hiểu biết của reviewer, **chưa đối chiếu mã nguồn** trong lượt này; mỗi chỗ dựa vào nó ghi "kiểm trên 3.50" (gom ở Mechanical notes). Số liệu gốc: 0 critical, 4 high, 13 medium, 10 low. Sau gộp: H1 và H3 nhận thêm finding của rubric; M12 và M13 nhận finding của An toàn; L10 gộp vào An toàn M1.

### An toàn và mất mạng
Giọng đối kháng giữ nguyên. **Chưa đủ an toàn để dựng phần hiện trường.** Phần văn phòng (đọc, Nhận, Từ chối, 409 khi đua với Web, đăng nhập, sai nền tảng) đã chặt; phần hiện trường thì hở. Hai critical có chung một gốc: **mọi tín hiệu dừng trên app chỉ hiện sau khi backend trả thành công.** Khi mất sóng, đúng lúc đứng cạnh chất thải, app không bảo người dùng dừng; app còn có thể làm mất báo cáo nguy hại một cách im lặng; sau một lần khởi động lại lúc không có sóng, người dùng không tới được nút báo.

Bốn nhóm: (1) báo nguy hại khi mất mạng chưa có trạng thái trên máy, thứ tự gửi so với Minh chứng chưa định, đăng xuất xóa nháp nguy hại mà không hỏi; (2) tín hiệu dừng dựa hết vào push, mà push tắt im lặng được (Để sau, tắt kênh, máy diệt app chạy nền); Chi tiết Nhiệm vụ không tự tải lại, On Hold không ngắt màn chụp đang mở; (3) hàng đợi Minh chứng không phân loại lỗi, "Sẽ tự gửi khi có mạng" sai ở nhiều trạng thái; (4) mâu thuẫn trong chính spine trên đường an toàn: UJ-9 #5 tả một thông báo không có trong bảng, "rời hiện trường" chỉ hiện ở bước Đã thu hồi, màn 426 chặn cả việc báo nguy hại.

Đã làm tốt: dải đỏ không đóng được, không tắt bằng "đã đọc"; nút báo nguy hại tách khỏi thanh đáy và có cho thành viên; cùng `Idempotency-Key` cho mọi lần gửi lại; nháp kẹt không tự xóa, Bỏ bản nháp có hộp xác nhận; payload push không lộ gì trên màn khóa; hai kênh thông báo; Nhận và Từ chối không xếp hàng; 409 của Nhận và Từ chối có tải lại.

Câu hỏi mở reviewer đề xuất thêm (chủ dự án đặt số, nối sau MB22): **MB-a** lưu bản tóm tắt Nhiệm vụ đang mở (không ảnh, không mô tả) để mở Chi tiết và báo nguy hại khi không có sóng (C2; kiến trúc AD-2, AD-19). **MB-b** cho báo nguy hại từ Submitted (H6; PRD FR-42, FR-51, Story 12.9). **MB-c** báo nguy hại trên Nhiệm vụ đã On Hold trả 409 hay ghi thêm `hazard_source` như FR-51 (M12). **MB-d** loại thông báo riêng "thu hồi vì chất thải nguy hại" đi kênh An toàn (H5; FR-33, AD-10). **MB-e** miễn 426 cho đọc Chi tiết và `report-hazard`, hay chỉ tăng phiên bản tối thiểu khi phá vỡ tương thích (H8; AD-1 quy tắc 6). **MB-f** DTO `/assignee` trả nguyên nhân thu hồi dạng mã hoặc trạng thái Cờ (M8). **MB3 bổ sung:** backend không nhận ảnh thiếu tọa độ thì app làm gì (M7).

Quyết định của chủ dự án được coi là ràng buộc (báo nguy hại không cần GPS, hàng đợi tự gửi lại, giữ nháp báo nguy hại, hai kênh thông báo, ĐỈNH UJ-3 và UJ-9 nhánh 1, C-1..C-13); review chỉ chỉ ra chỗ đặc tả còn hở. Số liệu gốc: 2 critical, 8 high, 14 medium, 6 low. Sau gộp: C1, C2, H5, M1, M3, M10, M13 nhận thêm finding của rubric hoặc Accessibility; M4 và M14 gộp vào Accessibility M13 và M12; L1 gộp vào State coverage (medium).

## Mechanical notes
- Token: không tham chiếu `{…}` nào hỏng; frontmatter có 14 `mobile-*`, mỗi cái có văn xuôi ở DESIGN và hành vi ở EXPERIENCE. Copy Deck: 53 id `mobile.*` có định nghĩa; 33 id dùng lại đều có định nghĩa; `web.err.wrong-platform` chỉ nhắc ở A32 để so sánh, đúng. MB1–MB22 cùng số ở hai spine; DESIGN nêu 8 câu chạm tới hình; dấu chặn build khớp ở MB3 và MB5. A20–A33 nối tiếp A19, không trùng số. Phần Mobile không có sơ đồ Mermaid.
- Hợp đồng lệch spine (spine thắng; ghi để không ai lấy số từ hợp đồng): `.working/mobile-contract.md` §4 ghi lớp phủ nhấn `FilledButton` 4.52:1, DESIGN 4.51:1; hợp đồng và memlog dòng 151 ghi lớp phủ nhấn mặc định 4.32:1, DESIGN 4.33:1; danh sách id dùng lại của hợp đồng thiếu `web.btn.password` và `b2.removed`.
- Accessibility, cần kiểm trên Flutter 3.50 trước khi sửa spine theo review: nhãn `NavigationBar` kẹp 1.3 còn `Badge` không, `Badge.largeSize` cố định; `Tooltip` tắt sau khoảng 1.5 giây; tiêu đề `AppBar` một dòng, `toolbarHeight` cố định, `AppBar` đặt `namesRoute` còn sheet thì không; tiêu điểm nút M3 là lớp phủ 10%, `InkWell.focusColor` đen 12%; `liveRegion` đọc ở mức lịch sự và có thể bị bỏ; lớp phủ modal có tên đọc và đóng được bằng TalkBack; TalkBack không gửi lệnh chạm tới node tắt; `ScaffoldMessenger` hiện từng snackbar một, snackbar có nút thì giữ; `dio` không đặt thời hạn mặc định.
- Accessibility, bổ sung mục Kiểm của Accessibility Floor: cỡ chữ mọi bậc 85–200% trên Android 13 (tuyến tính) và 14+ (phi tuyến); "Kích thước hiển thị" lớn nhất (khung có thể dưới 320dp, MB20); xoay ngang 14 màn ở 100% và 200%; TalkBack trên máy đặt ngôn ngữ hệ thống tiếng Anh (gắn `LocaleStringAttribute('vi')` nếu cần); Switch Access và bàn phím Bluetooth đi hết UJ-3 và UJ-9 nhánh 1; Voice Access gọi dòng Nhiệm vụ bằng chữ nhìn thấy; golden test 320dp × 200% cho `top-bar`, `mobile-action-bar`, `mobile-hazard-band`, `mobile-task-row`; `FilterChip` đang chọn khi nhấn nếu dùng lớp phủ M3 10% thì chữ `accent` chỉ còn 4.17.
- Accessibility, đã kiểm và đạt: 16 cặp màu spine tự nêu khớp; các cặp chưa ghi (chip trạng thái trên nền và khi nhấn, nút nguy hại khi nhấn, trạng thái lỗi) ≥ 4.78; ghi đè nút khóa (2.24 → 4.97), viền chip (1.27 → 3.57), lớp phủ nhấn (4.33 → 4.78), huy hiệu đỏ → `accent` đúng và cần; không chỉ bằng màu; vùng chạm 48dp, nút chụp 72dp; tách nút báo nguy hại khỏi thanh đáy; `modal` chỉ khi mất dữ liệu; dòng hệ quả ở Mobile-10; đăng nhập đạt 3.3.8; phiên 30 ngày; quyền giải thích trước hộp hỏi; tên kênh tiếng Việt; `Locale('vi')`; dải đỏ không nhấp nháy.
- An toàn, đã kiểm không thấy vấn đề: `WRONG_PLATFORM` ở lại Mobile-1; thu hồi đúng lúc Nhận hay gửi lý do từ chối (409, tải lại, sheet đóng); đổi Hạn chót khi Mobile-6 đang mở; push của Nhiệm vụ ngoài phạm vi (`mobile.err.not-found`, không lộ tồn tại); push trùng bỏ theo id; khởi động lại máy như tắt hẳn app (nháp còn, Story 8.2); Bỏ nháp kẹt có hộp xác nhận; bỏ ảnh có Hoàn tác; `UPLOAD_EXPIRED` tải lại từ tệp trên máy; Nhận và Từ chối không xếp hàng; Declined chưa xét không sang On Hold, trong Nhóm nguy hại Cán bộ phường chỉ chấp nhận được lý do (PRD §4.1, FR-53).

## Reviewer files
- `review-mobile-rubric.md`
- `review-mobile-accessibility.md`
- `review-mobile-safety.md`
