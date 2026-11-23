# Spine Pair Review — DATN (Mobile)

Phạm vi: tiểu mục `### Mobile` / `### Mobile — …` của `DESIGN.md` và `EXPERIENCE.md` (component `mobile-*`, Copy Deck `mobile.*`, Mobile-1..14, MB1–MB22, A20–A33), cùng chỗ nối với phần Mini App, phần Web và nguồn. Quyết định Flutter trong `.memlog.md` từ dòng 127 là quyết định của chủ dự án. Bản review chỉ nêu khoảng trống, chỗ mâu thuẫn và rủi ro phía sau, không chấm lại các quyết định đó.

## Overall verdict

Về cơ học, phần Mobile sạch. Mọi tham chiếu token resolve, 53/53 id `mobile.*` có định nghĩa, 14 component `mobile-*` có ở cả hai spine, số MB và Sổ giả định khớp nhau. Phần này phủ đủ UJ-3, UJ-4, phía app của UJ-7, UJ-9 nhánh 1 và bảy nhánh phụ, nên dùng được làm hợp đồng cho phần lớn story phía app. Rủi ro dồn vào luồng chất thải nguy hại:
- Khi Cờ được xác nhận, Key Flows và bảng thông báo đẩy ghi kênh và tiêu đề khác nhau.
- Báo nguy hại bị xếp hàng thì Chi tiết Nhiệm vụ không có trạng thái.
- Nhãn đọc của dải đỏ sai ở Nhiệm vụ đã thu hồi.

Thêm nữa, chưa màn nào có hình, và năm câu chặn build còn mở trong khi frontmatter ghi `final`.

## 1. Flow coverage — adequate

Đã kiểm UJ-3, UJ-4, UJ-7 (nhánh chị Thu) và UJ-9 nhánh 1 với `prd.md` dòng 135–160, `.working/journeys-flutter.md` và memlog dòng 141–142, 147. Đã kiểm cả bảy nhánh phụ: Lần đầu đăng nhập, Đăng nhập nhầm, App cũ, Nháp kẹt, Hết phiên, Đọc lại thông báo, Đổi máy. Tên hành trình đúng nguyên văn PRD. Bốn hành trình chính đều có nhân vật, bước đánh số và nhánh lỗi. ĐỈNH đã duyệt ở UJ-3 #7 và UJ-9 #4, ĐỈNH đề xuất ở UJ-4 #4 và chị Thu #5. Cả 14 màn đều có hành trình đi qua (Information Architecture, Mobile, Đóng IA).

### Findings

- **[high]** Bước 5 của Mobile — UJ-9 nhánh 1 (EXPERIENCE.md:1767) ghi rằng khi anh Minh xác nhận Cờ, điện thoại anh Tuấn "kêu trên kênh An toàn — chất thải nguy hại, tiêu đề `mobile.hazard.leave`". Bước này sinh `TASK_CANCELLED`. Bảng Thông báo đẩy ở Interaction Primitives, Mobile (EXPERIENCE.md:1298–1302) tự nhận là "nơi duy nhất ghi quy tắc này" và ghi khác:
  - `TASK_CANCELLED` đi kênh Nhiệm vụ, tiêu đề cố định theo loại do backend đặt.
  - Chỉ `TASK_ON_HOLD` mang `mobile.hazard.leave` và đi kênh An toàn (cùng C-8 ở `.working/flutter-proposal.md`; Story 9.7 "các loại khác dùng mức ưu tiên thường").

  Web — UJ-9 nhánh lỗi 1 #3 (EXPERIENCE.md:1610) cũng ghi "anh Tuấn nhận thông báo phải rời hiện trường". Mâu thuẫn có từ `.working/journeys-flutter.md` dòng 41 và vẫn nằm ở `.working/mobile-contract.md` §7. Hệ quả: kiến trúc gán `channel_id` (MB4) và backend đặt tiêu đề theo hai câu trả lời khác nhau. Lệnh rời hiện trường có thể chỉ tới ở mức thường.

  *Fix:* chọn một trong hai cách.
  - (a) Sửa #5 thành "nhận `TASK_CANCELLED` trên kênh Nhiệm vụ; mở Mobile-6 thì dải đổi sang `mobile.hazard.leave`", và sửa Web #3 theo.
  - (b) Thêm vào bảng một dòng: `TASK_CANCELLED` có lý do `web.hazard.cancel-reason` đi kênh An toàn. Đưa vào MB4/MB6, vì cách này vượt Story 9.7.
- **[medium]** ĐỈNH UJ-3 #7 (EXPERIENCE.md:1735) cần app tự gửi khi chạy nền, mà đây chính là MB1, câu chặn build. Hàng đợi (EXPERIENCE.md:1325) có ghi trường hợp app bị tắt hẳn. Hành trình thì chưa có bản ĐỈNH thay thế khi kiến trúc trả lời "chỉ gửi ở tiền cảnh" hay "chỉ khi bấm Thử lại". Câu "`snackbar` ở lần mở app kế tiếp" cũng chưa nói có tính lúc app trở lại tiền cảnh không. *Fix:* thêm hai dòng dưới #7, mỗi dòng là ĐỈNH ứng với một câu trả lời của MB1:
  - Chỉ tiền cảnh: khối chờ gửi chuyển sang đang gửi rồi biến mất khi anh mở app trên xe.
  - Chỉ bấm tay: ĐỈNH là bấm Thử lại ở `mobile-pending-evidence`.
- **[low]** Người báo nguy hại cũng là một Người nhận bị tạm dừng, nên nhận `TASK_ON_HOLD` kênh An toàn. Khi app đang mở, app tự hiện thông báo hệ thống (EXPERIENCE.md:1299, 1304), tức máy kêu ngay lúc anh đang nhìn dải đỏ. UJ-9 nhánh 1 #4 không nói chuyện này. *Fix:* ghi một câu: thông báo cho chính người báo vẫn hiện, hay bị bỏ khi Mobile-6 của Nhiệm vụ đó đang mở.
- **[low]** Trạng thái duyệt của các nhánh lệch memlog. Memlog dòng 142 ghi chủ dự án duyệt danh sách hành trình, gồm nhánh chị Thu và năm nhánh phụ (gắn `[ASSUMPTION]`); dòng 147 thêm hai nhánh. Mobile — Quy ước (EXPERIENCE.md:1723) và A33 (DESIGN.md:1644) lại ghi "chờ duyệt", "Chưa nêu". Ngoài ra, nhánh "không chấp nhận lý do" của UJ-4 là Edge case nguyên văn PRD (`prd.md`:141); chỉ phần chi tiết (về Đang xử lý cùng Hạn chót, câu `mobile.detail.decline-kept`) là giả định. *Fix:* ghi trạng thái theo memlog. Ở UJ-4 #5, chỉ gắn `[ASSUMPTION]` cho phần chi tiết.
- **[low]** Mâu thuẫn F-14 của source-digest-flutter (Đơn vị của anh Tuấn) không có số MB và không được nhắc ở đâu. UJ-3 #1 (EXPERIENCE.md:1729) đặt anh ở Phòng Kinh tế, Hạ tầng và Đô thị, đơn vị chủ trì mọi phản ánh môi trường (`prd.md`:86). UJ-4 lại lấy lý do Đơn vị của anh không có thiết bị thông cống. *Fix:* bỏ tên phòng ở UJ-3 #1, hoặc thêm F-14 vào Open Questions, Mobile.

## 2. Token completeness — strong

Đã kiểm bằng script đọc frontmatter: không tham chiếu `{…}` nào trong hai file hỏng. Có một token mới (`spacing.mobile-tap-min`) và 14 khối `mobile-*`. Mọi màu có hex. Chỉ có light mode nên không cần cặp dark. Bảng tương phản Mobile có 16 cặp; đã tính lại `accent`/`surface-selected` 4.78, `status-rejected`/`surface-card` 6.91, `border-input`/`surface-base` 3.57, `on-accent`/`status-rejected` 6.91, và cả bốn đều khớp.

### Findings

- **[low]** Việc đổi vùng chạm sang 48dp chỉ nằm ở văn xuôi (DESIGN.md:1074, § Layout & Spacing, Mobile). Frontmatter của component dùng lại vẫn trỏ `{spacing.tap-min}`, tức 44: `top-bar.backButtonSize` (DESIGN.md:166), `photo-tile.removeButtonSize` (DESIGN.md:251)… Code sinh theme theo frontmatter sẽ ra 44dp. Ở các `InkWell` tự dựng (nút bỏ ảnh, ghim), `materialTapTargetSize` không nới lên được. *Fix:* ghi giá trị đè cho Mobile ở frontmatter, hoặc thêm một dòng chú thích trong khối `# Mobile`.
- **[low]** Bảng thiếu cặp `status-rejected` trên `surface-selected`. Cặp này gặp ở `mobile-hazard-button` khi nhấn (`OutlinedButton` nhấn nền `{colors.surface-selected}`, § Components, Mobile — Material 3 theme) và ở dòng Tạm dừng khi nhấn. Tính lại được 6.12:1, đạt. *Fix:* thêm cặp này vào bảng tương phản Mobile.

## 3. Component coverage — adequate

Đã kiểm 14 component `mobile-*`. Mỗi cái có hình ở frontmatter và ở § Components, Mobile, có hành vi ở EXPERIENCE: 13 khối `####`, riêng `mobile-tab-bar` nằm đủ trong một dòng bảng. Không tên `mobile-*` nào dùng mà thiếu định nghĩa. 14 component dùng lại từ Mini App có cùng tên ở hai spine.

### Findings

- **[medium]** Nút gửi của Mobile-10 lẫn với `mobile-hazard-button`.
  - DESIGN.md:1451 đặt nút gửi ở Mobile-10 trong `mobile-action-bar`, là nút chính "Báo chất thải nguy hại" (`FilledButton` cam đất).
  - EXPERIENCE.md:817 ghi nút báo nguy hại "không bao giờ là nút chính, không bao giờ nằm trong `mobile-action-bar`". Do's and Don'ts, Mobile cũng cấm nút báo nguy hại "làm nút chính".
  - Copy Deck gán cùng một id `mobile.btn.hazard` cho cả hai nút (EXPERIENCE.md:2357).

  Người dò từ id sang component có thể dựng nút gửi ở Mobile-10 thành viền đỏ, hoặc bỏ vai nút chính của nó. *Fix:* tách id riêng cho nút gửi (ví dụ `mobile.btn.hazard-submit`). Ở § Components, Mobile — Hiện trường, ghi rõ nút gửi ở Mobile-10 là `button-primary`. Giới hạn câu "không bao giờ là nút chính" vào `mobile-hazard-button` ở Mobile-6.
- **[medium]** Hình của `mobile-camera` (DESIGN.md:1503) chỉ có dải GPS và nút chụp. Hành vi (EXPERIENCE.md:829–842) và bảng màn Mobile-8 còn cần những phần tử sau, nhưng chưa có chỗ đặt, cỡ hay màu trên nền `{colors.ink}`:
  - hàng ảnh nhỏ ở đáy kèm bộ đếm, nút "Xong", nút quay lại;
  - dòng `mobile.gps.none-*`;
  - `mobile.err.camera` + Thử lại, `mobile.err.location-off` + "Mở Cài đặt".

  Đây là màn hiện trường chính. *Fix:* thêm thứ tự từ trên xuống và token cho từng phần tử.
- **[medium]** State Patterns, Mobile, dòng Thông báo (EXPERIENCE.md:1159) đặt một khối mời bật thông báo ở đầu Mobile-11 "theo `mobile-permission-explainer`". Component đó lại là một màn toàn màn, có tiêu đề `{typography.h1}` và `button-primary` cuối nội dung (DESIGN.md:1454). Chưa có biến thể khối nằm trong danh sách: hình (khung, nút, chỗ đứng trên các dòng `list-row`) và hành vi (đóng được không, khi nào hiện lại). *Fix:* định nghĩa biến thể khối (giống `inline-message` thông tin cộng `text-link`) hoặc một component riêng.
- **[medium]** Hồ sơ (Mobile-12): "họ tên sửa tại chỗ (`PATCH /me`)" (EXPERIENCE.md:1162) chưa có component. Chưa rõ vào chế độ sửa thế nào, nút Lưu ở đâu, hủy ra sao, lỗi hiện thế nào. DESIGN chỉ ghi `list-row` (dòng Hồ sơ). *Fix:* thêm một dòng Component Patterns cho dòng Họ tên sửa được, ví dụ chạm dòng mở màn xếp chồng có `text-input` và nút chính Lưu ở `mobile-action-bar`.
- **[low]** `sr.photo` (EXPERIENCE.md:2058) đọc ô cuối là "Thêm ảnh", trong khi Mobile hiện "Chụp thêm" (`mobile.btn.evidence`). Nhãn đọc khác chữ nhìn thấy (WCAG 2.5.3). *Fix:* thêm biến thể Mobile "Chụp thêm".
- **[low]** `mobile-filter-chips` có 10 chip (chín nhãn và "Quá hạn") trong `Wrap` (DESIGN.md:1466; A25). Ở 320dp và cỡ chữ 200%, chúng có thể chiếm phần lớn khung nhìn đầu Mobile-5. Chưa kiểm vì không có hình. *Fix:* đo khi dựng key screen; nếu quá cao, cân nhắc thu hàng chip khi cuộn.

## 4. State coverage — adequate

Đã đi qua 14 màn. Mỗi màn được kiểm các trạng thái: đang tải, rỗng, lỗi, mất mạng, 401/404/409/413/426/429, quyền, tiêu điểm (Accessibility Floor, Mobile). Đã kiểm 11 hàng của bảng Vòng đời Nhiệm vụ trên app. Lớp trạng thái được viết kỹ. Các lỗ còn lại nằm ở bản nháp và ở luồng an toàn.

### Findings

- **[high]** Báo nguy hại bị xếp hàng thì Mobile-6 không có trạng thái. `mobile-evidence-review` (EXPERIENCE.md:858) và Interaction Primitives, Báo chất thải nguy hại ghi app giữ nháp, tự gửi khi có mạng và hiện `mobile.msg.queued` biến thể nguy hại. UJ-9 nhánh 1 #3 (EXPERIENCE.md:1765) đi đúng nhánh này. Nhưng không chỗ nào nói sau đó Mobile-6 hiện gì:
  - `mobile-pending-evidence` chỉ dành cho Minh chứng.
  - Dải đỏ chỉ hiện khi backend đã Tạm dừng.
  - Vì vậy "Nộp Minh chứng…" và `mobile-hazard-button` vẫn còn.

  Người ở hiện trường không thấy báo cáo an toàn chưa tới, có thể báo lần hai hoặc dọn tiếp. Quy tắc "Mỗi Nhiệm vụ một nháp" (EXPERIENCE.md:1324) cũng chưa nói trường hợp có cùng lúc nháp Minh chứng và nháp nguy hại. *Fix:* thêm hàng "Báo nguy hại chờ gửi" vào bảng Vòng đời, gồm:
  - khối chờ gửi biến thể nguy hại (tiêu đề, thân, Thử lại, trạng thái kẹt 409);
  - ẩn thanh đáy và nút nguy hại;
  - câu an toàn hiện ngay trên máy (ví dụ `web.hazard.onhold`).

  Ghi luôn cách hai loại nháp cùng tồn tại. Nếu MB2 trả lời "không", ghi trạng thái lỗi giữ trong phiên.
- **[medium]** Hàng "Trở lại sau khi Cờ bị gỡ" (EXPERIENCE.md:1119) ghi nút báo nguy hại "Hiện". Nhưng Nhiệm vụ Chờ nghiệm thu cũng bị Tạm dừng (EXPERIENCE.md:1337; `.working/source-digest-flutter.md` §3) và quay về Chờ nghiệm thu, mà ở trạng thái này nút phải ẩn (EXPERIENCE.md:815; Story 12.9 trả 409). *Fix:* đổi ô thành "Như trạng thái trước".
- **[medium]** Dải đỏ ở mọi trạng thái đều đọc `mobile.sr.onhold` (EXPERIENCE.md:826). Dải của Nhiệm vụ đã thu hồi vì nguy hại lại hiện `mobile.hazard.leave`. TalkBack sẽ đọc "Nhiệm vụ đã tạm dừng…" ở một Nhiệm vụ đã thu hồi, mất phần "rời hiện trường". *Fix:* thêm `mobile.sr.leave` (ví dụ "Nhiệm vụ đã thu hồi. Dừng xử lý, không tiếp xúc chất thải, rời hiện trường") và ghi biến thể này ở mục Đọc của `mobile-hazard-band`.
- **[medium]** `mobile.sr.task-row` (EXPERIENCE.md:2374) đọc cả dòng như một nút, nhưng bỏ sót vài thông tin nhìn thấy trên dòng: câu `web.hazard.onhold` của dòng Tạm dừng, "sắp quá hạn", "Minh chứng chờ gửi", Đơn vị, Mức cuối. Người dùng TalkBack không nghe câu an toàn và không biết Minh chứng còn trên máy. *Fix:* thêm các đoạn tùy chọn `[, sắp quá hạn][, Minh chứng chờ gửi][, Dừng xử lý, không tiếp xúc chất thải]`.
- **[medium]** Mở lại app khi không có mạng, sau khi app đã bị tắt. Danh sách không được lưu qua lần khởi động (EXPERIENCE.md:1104), nên Cần xử lý chỉ hiện `err.list`, dù máy đang giữ nháp chờ gửi. Đây đúng là bối cảnh hiện trường (nhánh lỗi 1 của UJ-3). Người nhận không xác nhận được Minh chứng của mình còn trên máy. *Fix:* thêm trạng thái "mất mạng, có nháp": ít nhất hiện số nháp chờ gửi kèm Thử lại, hoặc lưu Loại phản ánh và Hạn chót của Nhiệm vụ có nháp.
- **[medium]** Máy dùng chung (C-9), và nháp được giữ qua 401 (EXPERIENCE.md:1131; Foundation, Mobile, Phiên). Spine chưa có quy tắc khi một tài khoản khác đăng nhập trên cùng máy. Chưa rõ nháp của người trước có hiện không, có bị gửi bằng token của người sau không (sẽ gặp 404), hay bị xóa. *Fix:* gắn nháp với tài khoản. Tài khoản khác đăng nhập thì không hiện, không gửi, hoặc hỏi người dùng.
- **[medium]** Chưa rõ Cần xử lý có Nhiệm vụ mà mình chỉ là thành viên Nhóm xử lý không. IA (EXPERIENCE.md:289) liệt kê Chờ nhận, Đang xử lý, Bị trả lại, Tạm dừng mà không nói "mình là Người nhận". Memlog dòng 146 ghi "chỉ chứa việc của mình", và thành viên không có việc gì ngoài báo nguy hại. *Fix:* ghi rõ. Nếu có, nêu dòng của thành viên khác gì (không chấm chưa đọc, có chữ thành viên).
- **[low]** Mobile-6 tải lỗi thì dùng `err.list` (EXPERIENCE.md:791), câu là "Chưa tải được danh sách." (EXPERIENCE.md:2016): sai ngữ cảnh ở màn chi tiết. *Fix:* thêm `mobile.err.detail`.
- **[low]** Responsive & Platform, Mobile có nêu "Máy cũ, bộ nhớ ít" (EXPERIENCE.md:1921), nhưng không có trạng thái hết bộ nhớ khi lưu ảnh hoặc nháp. *Fix:* thêm một dòng State Patterns: chụp hoặc lưu nháp lỗi vì hết bộ nhớ thì hiện câu lỗi và giữ các ảnh đã có.
- **[low]** `mobile-update-blocker` (Mobile-13) không có điều khiển nào: không có Thử lại để kiểm lại phiên bản, không đăng xuất được trên máy dùng chung (EXPERIENCE.md, `mobile-update-blocker`). *Fix:* thêm "Thử lại" để gửi lại request. Cân nhắc thêm Đăng xuất.

## 5. Visual reference coverage — thin

Đã kiểm các thư mục:
- `mockups/`: 2 tệp, của Mini App và Web.
- `wireframes/`: 2 tệp, của Mini App.
- `imports/`: trống.
- Figma: chỉ có cho Mini App.

Hai spine cùng ghi Mobile chưa có hình (DESIGN.md:788; EXPERIENCE.md:105, Information Architecture, Mobile và Responsive & Platform, Mobile). "Spine thắng hình" được ghi một lần ở mỗi file. Không có tham chiếu mồ côi.

### Findings

- **[high]** Cả 14 màn Mobile đều chưa có hình, kể cả bản phác.
  - Hai màn chưa từng được dựng ở 360dp, 320dp và cỡ chữ 200%. Mobile-6 là màn chồng nhiều lớp nhất: `top-bar`, dải đỏ dính, khối lý do, nút nguy hại, khối chờ gửi, sáu khối nội dung, thanh đáy. Mobile-8 là màn hiện trường.
  - Trong Sổ giả định, A20–A29 và A31–A33 có cột "Xác nhận ở" là "Chưa nêu" (DESIGN.md:1631–1644).
  - Open Questions, Mobile không có câu nào tương đương câu 1 của Mini App (dựng và duyệt key screen).

  Story-dev sẽ tự dàn bố cục từ chữ, và các giả định bố cục không có chỗ xác nhận. *Fix:* thêm MB23 "Key screen Mobile", ít nhất gồm Mobile-4, Mobile-6 ở Chờ nhận, Tạm dừng và có nháp, Mobile-8, Mobile-10; mỗi màn ở 360dp và 320dp, cỡ chữ 200%. Đặt MB23 làm nơi xác nhận A20–A28.

## 6. Bloat & overspecification — adequate

Phần Mobile thêm khoảng 6,3 nghìn từ vào DESIGN và 18 nghìn từ vào EXPERIENCE (memlog dòng 157–158). EXPERIENCE ghi "nơi duy nhất ghi…" và trỏ kiểu "Theo `mobile-login`" khá đều. Copy Deck và các bảng trạng thái dùng bảng đúng chỗ.

### Findings

- **[medium]** § Components, Mobile của DESIGN chép lại hành vi đã có ở EXPERIENCE:
  - nút theo trạng thái của `mobile-action-bar` (DESIGN.md:1445–1451);
  - khi nào nút nguy hại hiện, khi nào ẩn (DESIGN.md:1498);
  - sheet từ chối đóng ra sao, xử lý mất mạng thế nào;
  - GPS khóa nút chụp (DESIGN.md:1503);
  - 426 (DESIGN.md:1455);
  - Cần xử lý không có huy hiệu.

  Riêng quy tắc hiện, ẩn nút nguy hại nằm ở ít nhất năm chỗ (DESIGN.md:1498; EXPERIENCE.md:178, 815, 1110–1120, 1335), và một bản đã lệch (mục 4, hàng Trở lại sau khi Cờ bị gỡ). *Fix:* DESIGN chỉ giữ hình, điều kiện hiện thì trỏ sang EXPERIENCE.
- **[low]** Vài dòng ở DESIGN không ai dựng cần đọc: phép tính (360 − 32 − 12) / 2 = 158dp (§ Layout & Spacing, Mobile), câu nguồn kiểm "đã kiểm với api.flutter.dev và mã nguồn Flutter nhánh `stable` ngày 23/11" (§ Components, Mobile — Material 3 theme). *Fix:* rút còn kết luận (mỗi nút ≥ 158dp); để nguồn kiểm ở `.working/flutter-m3-notes.md`.

## 7. Inheritance discipline — adequate

Đã kiểm:
- `sources`: 11 nguồn, đều có tệp, kể cả `apps/mobile/README.md`, `gioi-thieu-he-thong.md`, `report1-section6.md`.
- Tên hành trình đúng nguyên văn `prd.md` dòng 135, 139, 151, 159. Thuật ngữ đúng PRD §4.
- Tên component trùng nhau ở hai spine. 53 id `mobile.*` và 33 id dùng lại đều có định nghĩa.
- MB1–MB22 cùng số ở hai spine; A20 nối tiếp A19.
- Nhãn trạng thái app và icon, màu khớp bảng Web qua cột trạng thái gốc (DESIGN.md, Web — Trạng thái và Mobile — Nhiệm vụ).

### Findings

- **[medium]** Nhiều định danh trỏ vào tệp làm việc chưa commit:
  - C-1…C-13 chỉ có định nghĩa đầy đủ ở `.working/flutter-proposal.md` §1;
  - F-n ở `.working/source-digest-flutter.md` §6;
  - cột "Chặn build?" theo `.working/mobile-contract.md` §9.

  Năm tệp Flutter trong `.working/` đều đang untracked (git status) và không nằm trong `sources`. Spine có nêu ý của từng C-n ở chỗ dùng, nhưng người đọc gặp "(C-8)" hay "mâu thuẫn F-6" sẽ không tra được nếu các tệp này không đi cùng. *Fix:* commit chúng cùng spine (như `.working/source-digest.md` của Web), hoặc thêm vào Foundation, Mobile một bảng C-n, mỗi ràng buộc một dòng.
- **[medium]** Sổ giả định Mobile tự nhận là "Mọi `[ASSUMPTION]` của phần Mobile" (DESIGN.md:1627). Thực tế khoảng 35 dấu `[ASSUMPTION]` trong các tiểu mục Mobile của EXPERIENCE, ngoài Copy Deck (đã gom ở A31), không trỏ về dòng A nào. Ví dụ:
  - Android API 24, khóa xoay ngang (Foundation và Responsive & Platform);
  - `dio` và `flutter_riverpod`;
  - sắp Cần xử lý trên máy; mỗi tab giữ ngăn xếp riêng (Information Architecture);
  - chip lọc giữ nguyên khi đổi tab; Nhận không cập nhật trước; chờ GPS 15 giây; không có nút đèn flash;
  - báo nguy hại không có hộp xác nhận; mở lại Nhiệm vụ sau 401; đăng xuất khi mất mạng; vị trí gần đúng coi như chưa có.

  *Fix:* thêm các dòng này vào sổ, hoặc sửa câu mở thành "các giả định về hình" và đặt sổ riêng cho hành vi ở EXPERIENCE.
- **[low]** Nhãn app "Đã từ chối" (Declined đã đóng, `user-x`, `{colors.warning}`) trùng chữ với nhãn Phản ánh Rejected của Mini App và Web (`circle-x`). Đây đúng là lý do Web tránh dùng "Bị từ chối" (EXPERIENCE.md:390). Quyết định nhãn là của chủ dự án; rủi ro nằm ở lúc Cán bộ phụ trách và Cán bộ phòng ban trao đổi với nhau. Voice and Tone, Mobile mới ghi chỗ trùng của "Đang xử lý". *Fix:* thêm một câu ghi chỗ trùng này ngay cạnh câu về "Đang xử lý".
- **[low]** Một id gánh nhiều nút có vai khác nhau:
  - `mobile.btn.evidence` gồm "Nộp Minh chứng…", "Nộp Minh chứng", "Chụp thêm", "Xong" (EXPERIENCE.md:2356); "Chụp thêm" và "Xong" còn dùng ở chế độ báo nguy hại.
  - `mobile.btn.decline` gồm cả nút mở sheet lẫn nút gửi.

  *Fix:* tách mỗi nút một id (gộp với fix của `mobile.btn.hazard` ở mục 3).

## 8. Shape fit — adequate

Đã kiểm DESIGN: các section đúng thứ tự chuẩn (Brand & Style → … → Do's and Don'ts), Open Questions đứng sau. Tiểu mục Mobile đứng ngay sau Web ở cả 9 section. Đã kiểm EXPERIENCE: đủ các mục mặc định bắt buộc, mỗi mục có tiểu mục Mobile (12 section). Có Inspiration & Anti-patterns (Material 3, Mini App, Web, hướng dẫn thông báo Android) và Responsive & Platform, đúng khi có nhiều bề mặt. Các mục tự thêm (Tham chiếu hình, Tóm tắt nhanh, Copy Deck, Open Questions) đều có lý do tồn tại.

### Findings

- **[medium]** Cả hai frontmatter ghi `status: final` (DESIGN.md:4, EXPERIENCE.md:3), trong khi năm câu chặn build của Mobile (MB1–MB5) còn mở và phần lớn 53 chuỗi `mobile.*` còn "chờ duyệt". Người dựng đọc frontmatter sẽ tưởng phần Mobile đã sẵn sàng. *Fix:* thêm trạng thái theo bề mặt, hoặc một dòng đầu tiểu mục Mobile của Foundation: "Mobile chưa dựng được tới khi MB1–MB5 có câu trả lời".
- **[low]** Bảng Open Questions, Mobile ở DESIGN (DESIGN.md:1616) ghi "Chặn build" bằng chữ đậm trong cột "Chặn gì", còn EXPERIENCE có cột riêng "Chặn build?". MB9 và MB10 đã giải quyết nhưng vẫn nằm trong bảng câu hỏi. *Fix:* dùng cùng cột với EXPERIENCE; chuyển câu đã giải xuống một dòng ghi chú dưới bảng.

## Mechanical notes

- **Token:** script đọc frontmatter, không tham chiếu `{…}` nào trong hai file hỏng. Frontmatter có 14 `mobile-*`, mỗi cái có văn xuôi ở DESIGN và hành vi ở EXPERIENCE (13 khối `####`, `mobile-tab-bar` nằm ở dòng bảng). Không tên `mobile-*` nào dùng mà thiếu định nghĩa.
- **Copy Deck:** 53 id `mobile.*` có định nghĩa, không id nào dùng mà thiếu. 33 id dùng lại từ Mini App và Web đều có định nghĩa. `web.err.wrong-platform` chỉ được nhắc ở A32 để so sánh, không dùng trên app, nên không có trong danh sách dùng lại; đúng.
- **Open Questions:** MB1–MB22 cùng số ở hai spine. DESIGN nêu 8 câu chạm tới hình. Dấu chặn build khớp ở MB3 và MB5.
- **Sổ giả định:** A20–A33 nối tiếp A19 của Sổ giả định Web; không trùng số.
- **Hợp đồng lệch spine** (spine thắng; ghi để không ai lấy số từ hợp đồng):
  - `.working/mobile-contract.md` §4 ghi lớp phủ nhấn `FilledButton` 4.52:1, DESIGN ghi 4.51:1.
  - Hợp đồng và memlog dòng 151 ghi lớp phủ nhấn mặc định 4.32:1, DESIGN ghi 4.33:1.
  - Danh sách id dùng lại của hợp đồng thiếu `web.btn.password` và `b2.removed`, hai id spine có dùng.
- **Mermaid:** phần Mobile không có sơ đồ Mermaid.
