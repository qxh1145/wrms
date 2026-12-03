# Spine Pair Review (Web, Update 27/11) — DATN

- **Lens:** 1 · Rubric walker (`.claude/skills/bmad-ux/references/validate.md`, đủ 8 mục)
- **Ngày chạy:** 2026-11-27
- **Phạm vi:** chỉ phần Web; ưu tiên những gì Update 27/11 chạm tới (10 dòng memlog 27/11): 11 mock mới (`web-dang-nhap-ho-so`, `web-tat-ca-nhom`, `web-can-xu-ly`, `web-nhom-cua-toi`, `web-nhiem-vu`, `web-nhom-nguy-hai`, `web-thong-bao`, `web-tong-quan`, `web-ban-do`, `web-quan-tri`, `web-hop-thoai`) cùng 3 mock cũ đã sửa (`web-hang-cho`, `web-chi-tiet-nhom`, `web-nghiem-thu`); quyết định `web.modal.session`, `web-list-row.titleColor`, Web-19 "Sửa…", Web-20 chỉ để xem, thứ tự DOM header → nav → main; 12 dòng mới ở § Tham chiếu hình, đoạn **Web.**, Copy Deck (`web.modal.setting`, `web.err.setting-range`, bảng "Chuỗi lấy từ mock 27/11").
- **Đầu vào:** `EXPERIENCE.md` (các tiểu mục `### Web`, § Tham chiếu hình), `DESIGN.md` (frontmatter `web-*`, `### Web — …`), 14 file `mockups/web-*.html` (trừ `web-density-options.html`, chỉ kiểm có dòng trong bảng), `.memlog.md` (10 dòng cuối), `.working/before-update-2026-11-27/` (bản trước để so), `review-web-rubric.md` và `validation-report-web.md` (23/11, chỉ để biết phát hiện đã có).
- **Cách kiểm:** script Python ở scratchpad: (a) mọi id `web.*` trong hai spine và 14 mock so với cột id của Copy Deck; (b) mọi tham chiếu `{a.b.c}` trong hai spine so với frontmatter YAML của `DESIGN.md`; (c) mọi link `mockups/`, `wireframes/` có file thật; (d) tách tiêu đề khung (`p.cap`) của từng mock để so với cột Hình; (e) thứ tự `band → skip → header → nav → main` trong từng khung; (f) diff mock cũ với bản trước Update.

## Overall verdict

Về cơ học, Update 27/11 sạch: có 194 id `web.*`, mỗi id định nghĩa đúng một lần, không id nào dùng mà thiếu định nghĩa (cả trong mock), không tham chiếu token nào hỏng, không link hỏng, không file mồ côi. Cột Hình của 12 dòng mới khớp đúng các khung trong từng file. Cả 14 mock đặt `header` trước `nav` và `main`. Điểm yếu nằm ở chỗ mock mới vẽ nhiều hơn spine đặc tả. Có khoảng 9 nút "…" ở Web-15 → Web-18 mà không hộp nào có đặc tả. Quy tắc "ngoại lệ duy nhất" của `web.modal.session` bị chính `web.modal.discard` phủ nhận, và `DESIGN.md` chưa biết tới ngoại lệ đó. Đoạn Tham chiếu hình của `DESIGN.md` vẫn ở trạng thái 23/11. Chưa có lỗi nào chặn việc dựng, nhưng FE sẽ phải tự đoán ở các màn Quản trị và ở hộp hết phiên.

## 1. Flow coverage — adequate

Đã kiểm: Key Flows Web (UJ-2, 5, 7, 9, 10 và các nhánh phụ) so với số bước mà tiêu đề khung trong mock mới trích (UJ-2 #1, UJ-5 #1, UJ-7 #1–#2, UJ-9 #1, UJ-10 #1–#2, nhánh UJ-6 #1/#3/#4/#5, nhánh Dashboard, nhánh Yêu cầu bổ sung #1/#3, nhánh UJ-4 #2, nhánh Xác minh hiện trường). Mọi số bước mà mock trích đều có trong Key Flows. Update không đổi Key Flows. Phát hiện của 23/11 (UJ-4, 6, 8 chỉ là nhánh phụ; UJ-7 thiếu nhánh 409) vẫn còn nguyên, không nặng thêm, nên không nhắc lại.

### Findings

- Không có phát hiện mới.

## 2. Token completeness — strong

Đã kiểm: mọi key trong frontmatter `DESIGN.md`. Mọi tham chiếu `{…}` trong hai spine đều resolve (0 hỏng). Token mới `components.web-list-row.titleColor: '{colors.ink}'` tồn tại và có chú thích nguồn (memlog 27/11). Mock chỉ dùng biến hex của token (memlog đã kiểm; đối chiếu `--accent:#B4481F` khớp `colors.accent`).

### Findings

- Không có phát hiện mới. Phát hiện màu chữ tự suy của Ant Design (23/11, high) nằm ngoài phạm vi Update.

## 3. Component coverage — adequate

Đã kiểm: 20 component `web-*` có ở cả frontmatter `DESIGN.md` lẫn bảng Component Patterns. So các phần tử mock mới vẽ với đặc tả ở hai spine.

### Findings

- **[high]** Mock Quản trị và Copy Deck mới thêm khoảng 9 nút mở hộp, nhưng không hộp nào có id, có mặt trong danh sách "Hộp và biểu mẫu trong màn" hay có khung ở W-Hộp thoại. Các nút: Web-15 "Đặt lại mật khẩu…", "Khóa…"; Web-16 "Thêm Lĩnh vực…", "Thêm Loại phản ánh…", "Đổi tên hiển thị…", "Ẩn…"; Web-17 "Thêm Đơn vị…" (và ẩn Đơn vị); Web-18 "Thêm quy tắc…", "Xóa quy tắc…" (EXPERIENCE.md:2440–2443 `web.admin.*`; IA "Hộp và biểu mẫu trong màn", EXPERIENCE.md:305; `mockups/web-quan-tri.html` khung 1–4). Theo Voice and Tone, dấu "…" nghĩa là mở `web-modal`. FE không có tiêu đề, ô, nút hay câu hệ quả cho hộp nào trong số đó. Hai hộp chạm nghiệp vụ: "Đặt lại mật khẩu…" (mật khẩu tạm hiện ra hay giao ngoài hệ thống? có bật `PASSWORD_CHANGE_REQUIRED` không?) và "Xóa quy tắc…" (phá hủy). Phát hiện này nặng thêm từ "Web-16 đến Web-20 không có dòng trạng thái riêng" (review-web-rubric.md §4, medium), vì giờ mock đã vẽ nút. *Fix:* thêm `web.modal.reset-password`, `web.modal.lock-account` (gom câu "số Nhóm đang mở" đang nằm ở State Patterns), `web.modal.domain`, `web.modal.category-admin` (thêm, đổi tên, ẩn), `web.modal.unit`, `web.modal.rule`, `web.modal.rule-delete` (phá hủy) vào Copy Deck và vào danh sách IA. Mỗi hộp có cấu tạo theo `web-modal`. Đánh dấu chờ duyệt.
- **[medium]** `DESIGN.md` chưa có ngoại lệ hộp hết phiên. Frontmatter `web-modal.note` ghi "Hủy đầu hàng, nút chính cuối hàng" (DESIGN.md:617). § Components, Web — Ant Design 6 theme, Nút trên Web ghi "Hủy đầu hàng" (DESIGN.md:1355). Do's and Don'ts Web cũng ghi "Hủy đầu hàng" (DESIGN.md:1616). Không chỗ nào tả hình liên kết "Đăng xuất" đứng đầu hàng nút. Mock vẽ `text-link` căn trái, nút căn phải (`justify-content:space-between`, `mockups/web-hop-thoai.html` khung 7), trong khi hàng nút của các hộp khác "căn phải". *Fix:* thêm vào `web-modal` (frontmatter và prose) một câu: "`web.modal.session`: không Hủy, không nút đóng; đầu hàng là `text-link` `web.btn.logout` căn trái, nút chính căn phải; trỏ `EXPERIENCE.md` `web-modal`".
- **[medium]** `web-table` và `web-list-row` lệch nhau ở màu tên mục. Mọi bảng trong mock mới (`web-tat-ca-nhom`, `web-nhom-cua-toi`, `web-nhiem-vu`, `web-nhom-nguy-hai`, `web-quan-tri`) dựng ô đầu dòng là `th scope="row"` chứa `a.lnk`, tức chữ `{colors.accent}` đậm 600. Spine thì ghi ô bảng là `{colors.ink}` (DESIGN.md:1375) và không nói gì về ô liên kết. Quyết định 27/11 "tên dòng ink, kể cả khi tên là liên kết" chỉ áp cho `web-list-row` (DESIGN.md:499). Dưới 768px bảng thành `web-list-row`, nên cùng một tên đổi từ accent sang ink. Ngoài ra prose `web-list-row` (DESIGN.md:1372) chưa ghi màu tên, quyết định này chỉ nằm ở frontmatter. *Fix:* chốt một trong hai. Hoặc thêm `web-table.rowLinkColor` (ink hay accent), hoặc ghi ở prose `web-table`: "ô đầu dòng là liên kết, chữ `{colors.ink}` như `web-list-row`". Thêm câu màu tên vào prose `web-list-row`.
- **[low]** Mock mới có component chưa có đặc tả hình Web: công tắc âm báo ở Web-3 (`role="switch"`, `mockups/web-dang-nhap-ho-so.html` khung D); danh sách radio chọn bộ số liệu kèm mô tả, và cặp ô "Từ ngày" / "Đến ngày" ở Web-21 (`mockups/web-quan-tri.html` khung 7). § Components Web không có `Switch`, `Radio.Group` dạng thẻ hay khoảng ngày. *Fix:* thêm một dòng "Dùng mặc định Ant Design `Switch`, `Radio`, `DatePicker.RangePicker` theo theme" hoặc tả phần lệch.
- **[low]** `web-table` ghi "Bấm dòng mở Chi tiết Nhóm" (EXPERIENCE.md:694), nhưng các bảng Quản trị (Web-15 → Web-19) có cột "Thao tác" với nút trong dòng và không có Chi tiết Nhóm. Bấm dòng ở các bảng này làm gì thì chưa định nghĩa. *Fix:* ghi "Bảng Quản trị: dòng không bấm được; thao tác bằng nút ở cột Thao tác" (hoặc nêu đích).

## 4. State coverage — adequate

Đã kiểm: bảng State Patterns Web so với 21 màn, ưu tiên Web-1 → Web-3, Web-8 → Web-21 (màn mới có mock) và hai hành vi mới (hộp hết phiên, Web-19 Sửa…, Web-20 Mở lại). Web-3, Web-14 và các màn Quản trị đã có thêm dòng từ sau 23/11.

### Findings

- **[medium]** "Mở lại dữ liệu đang ẩn" (Web-20) chưa có trạng thái nào. Chỉ có hành vi ở IA (EXPERIENCE.md:300): xem trong lần mở đó, link ảnh sống ngắn, tải lại thì ẩn lại. Còn thiếu: đang mở, đã mở (hiện gì thay khung nét đứt), link ảnh hết hạn khi đang xem (`err.detail-photo` + Thử lại có xin link mới không?), lỗi, và câu báo "mỗi lần mở ghi lịch sử". Trang chi tiết (khung 6b) không có mã màn hay route: nó khác Web-6 thế nào, và dòng "Ảnh bị loại" ở Web-20 mở ra đâu? Mock không vẽ trạng thái đã mở. *Fix:* thêm 3–4 dòng "Quản trị · Dữ liệu ẩn" vào State Patterns (đang mở, đã mở, ảnh hết hạn, lỗi). Ghi trang chi tiết là route con của Web-20 (hoặc Web-20b) và nêu đích của dòng "Ảnh bị loại". Thêm câu nhắc ghi lịch sử vào Copy Deck nếu cần.
- **[medium]** Hộp hết phiên có hai lối ra mà hệ quả chưa được đặc tả (EXPERIENCE.md:2290; State Patterns "Hết phiên"). (a) Ô tên đăng nhập "điền sẵn" nhưng sửa được (mock khung 7 là ô thường). Đăng nhập bằng tài khoản khác thì trang của người trước, bộ lọc và nháp trong `sessionStorage` vẫn giữ, tức là dữ liệu ngoài phạm vi và lệnh ghi có thể đứng dưới tên người khác. (b) Liên kết "Đăng xuất" bỏ trang đang giữ và nháp, nhưng không có câu báo trước, trái với lời hứa "trang đang mở được giữ" của `web.err.session`. *Fix:* ghi ô tên đăng nhập chỉ đọc (hoặc đăng nhập khác tài khoản thì tải lại về màn đầu và xóa nháp). Ghi "Đăng xuất xóa nháp và về Web-1, không hỏi lại" `[ASSUMPTION]` (hoặc thêm một dòng hệ quả).
- **[low]** Dòng "Quản trị · Quy tắc phân luồng, Cài đặt" (EXPERIENCE.md:1130) chỉ ghi "câu của backend", không trỏ tới `web.err.setting-range` vừa thêm. Hàng `web.modal.setting` (EXPERIENCE.md:2291) cũng không trỏ tới id lỗi đó. Kết quả là id này chỉ xuất hiện ở Copy Deck và ở mock. *Fix:* thêm `web.err.setting-range` vào hai chỗ trên.

## 5. Visual reference coverage — adequate

Đã kiểm: 15 file `mockups/web-*.html` đều có một dòng ở § Tham chiếu hình (W-Mật độ, W-Hàng chờ, W-Chi tiết Nhóm, W-Nghiệm thu và 11 dòng W-Đăng nhập → W-Hộp thoại), không file mồ côi. Mọi link `mockups/` và `wireframes/` trong hai spine đều có file thật (0 hỏng). Đã so cột Hình với tiêu đề khung trong từng file:

| Mã | Khung trong file | Khớp |
| --- | --- | --- |
| W-Đăng nhập | A Web-1, B Web-1 khóa, C Web-2 lỗi nhập lại, D Web-3 | khớp |
| W-Tất cả Nhóm | A có dữ liệu, B lọc rỗng | khớp |
| W-Cần xử lý | A ba khối và khối mời, B rỗng | khớp |
| W-Nhóm của tôi | A | khớp |
| W-Nhiệm vụ | A Cán bộ phường, 4 chip; B Lãnh đạo, 3 chip, "Chỉ xem" | khớp |
| W-Nhóm nguy hại | A dải hai Cờ, chip Chờ xác nhận và Đã xác nhận | khớp |
| W-Thông báo | A Popover trên Cần xử lý, B Web-12 | khớp |
| W-Tổng quan | A năm `web-stat-card`, biểu đồ cột, biểu đồ dạng bảng (tổng 62 khớp bảng) | khớp |
| W-Bản đồ | A bộ lọc, bản đồ giữ chỗ, danh sách điểm | khớp |
| W-Quản trị | 1–7 (Web-15 → Web-21), thêm 6b chi tiết đang ẩn | khớp |
| W-Hộp thoại | 1–10, đúng mười hộp như cột Hình | khớp |
| W-Hàng chờ, W-Chi tiết Nhóm, W-Nghiệm thu | A/B như cột Hình | khớp |

Các điểm đoạn **Web.** khẳng định đều đúng: header trước nav ở cả 14 mock; họ tên thống nhất (Trần Thị Hà ×21, Trần Văn Minh ×20, Nguyễn Thị Phương ×2; không còn "Phan Văn Minh"); 4 file có `.lr .tx b .lnk{color:var(--ink)}`.

### Findings

- **[medium]** Đoạn Tham chiếu hình của `DESIGN.md` vẫn ở trạng thái 23/11. Nó ghi "**Web**: chưa có Figma" và chỉ kê `web-density-options` cùng ba mock key screen (DESIGN.md:805). 11 mock mới và dòng Figma Web (dở dang) không có ở đây, trái với đoạn **Web.** của `EXPERIENCE.md` (EXPERIENCE.md:112: "Cả 21 màn Web có mock HTML", "Figma Web mới có Web-1 đến Web-3"). Người đọc `DESIGN.md` trước sẽ nghĩ 18 màn chưa có hình. *Fix:* viết lại bullet Web của DESIGN.md:805 thành một câu trỏ về `EXPERIENCE.md` § Tham chiếu hình (21 màn, 14 mock, Figma Web dở dang, chưa dùng làm nguồn), giống cách bullet Mobile làm.
- **[low]** Dòng "Figma Web (dở dang)" link tới gốc file Figma, không tới node của Section "Web — 1366" hay "Section — Web" ở trang Components (EXPERIENCE.md:85). Đây là tham chiếu không cụ thể theo mục 5. Figma còn lỗi đã biết (chữ Value của `web/input` căn giữa, memlog 27/11). *Fix:* thêm node-id của hai Section khi có lượt MCP. Ghi lỗi `web/input` ở cột Dùng ở để không ai lấy làm mẫu.
- **[low]** Ba mock cũ thiếu liên kết bỏ qua `web.sr.skip`, trong khi 11 mock mới đều có (`web-hang-cho`, `web-chi-tiet-nhom`, `web-nghiem-thu`: 0 lần "Tới nội dung chính"). Chuông của `web-chi-tiet-nhom` là `span role="button"` do patch thêm, trái với "Chuông là nút" (`web-notification-popover`, Đọc). Spine thắng hình nên không chặn dựng, nhưng đoạn **Web.** đang ngầm coi ba file này là chuẩn landmark. *Fix:* lần sửa mock tới, thêm `<a class="sr" href="#main…">` và đổi chuông thành `button`. Hoặc ghi hai điểm này vào danh sách "Lệch so với hình".
- **[low]** Số đo `[ASSUMPTION]` của 11 mock mới chỉ nằm trong chú thích `<style>` từng file (memlog 27/11), không có dòng nào trong Sổ giả định Web. A13 vẫn ghi "Xác nhận ở: Chưa nêu (Web chưa có key screen)" (DESIGN.md:1689), giờ đã cũ. *Fix:* thêm một dòng A20 "Số đo tự chọn của 11 mock Web 27/11, ghi trong chú thích `<style>`; chốt khi dựng Figma". Sửa cột "Xác nhận ở" của A13.

## 6. Bloat & overspecification — adequate

Đã kiểm: phần Update thêm vào hai spine. 12 dòng Tham chiếu hình dài nhưng mỗi dòng nêu đúng khung và chỗ dùng. Bảng "Chuỗi lấy từ mock 27/11" là bảng, không phải văn xuôi. Phát hiện lặp quy tắc của 23/11 (medium) vẫn còn, không nặng thêm.

### Findings

- **[low]** Một chuỗi có hai id: "Tạo tài khoản…" ở cả `web.btn.account-create` (EXPERIENCE.md:2393) và `web.admin.account` (EXPERIENCE.md:2440), cùng chỗ là Web-15. *Fix:* bỏ "Tạo tài khoản…" khỏi `web.admin.account` và ghi "Tạo tài khoản… (`web.btn.account-create`)".

## 7. Inheritance discipline — adequate

Đã kiểm: 11 nguồn trong frontmatter `sources` đều có file thật. Tên component giống nhau ở hai spine. Ngoại lệ hộp hết phiên được đối chiếu ở Component Patterns `web-modal`, IA Quy tắc lớp chồng, State Patterns, Copy Deck, Interaction Primitives, `DESIGN.md` và mock `web-hop-thoai` khung 7. Mock khớp Copy Deck: liên kết Đăng xuất đầu hàng, nút Đăng nhập cuối hàng, không nút đóng, hộp dưới `inert`.

### Findings

- **[medium]** Câu "ngoại lệ duy nhất" sai. `web.modal.discard` cũng không có Hủy: nó có "Ở lại" (đầu hàng) và "Bỏ" (phá hủy) (EXPERIENCE.md:2289). Thế nhưng Component Patterns ghi "Ngoại lệ duy nhất: hộp đăng nhập lại…" (EXPERIENCE.md:744), Copy Deck ghi "Mọi hộp có Hủy…, trừ `web.modal.session`" (EXPERIENCE.md:2266), và `web.btn.cancel` có cột Dùng ở là "Mọi `web-modal`" (EXPERIENCE.md:2395). Người dựng thêm Hủy vào `web.modal.discard` theo quy tắc chung thì hộp có hai nút cùng nghĩa ("Hủy", "Ở lại"). *Fix:* hoặc đổi "Ở lại" thành `web.btn.cancel` với nhãn riêng ("Ở lại" đóng vai Hủy), hoặc ghi hai ngoại lệ ở cả ba chỗ trên. Sửa `web.btn.cancel` thành "Mọi `web-modal`, trừ `web.modal.session`".
- **[medium]** Chữ giao diện "setting" là tiếng Anh: tiêu đề `web.modal.setting` là "Sửa setting", nút là "Lưu setting" (EXPERIENCE.md:2291; mock `web-hop-thoai` khung 10). Foundation ghi "chỉ tiếng Việt" (EXPERIENCE.md:171), và nhãn menu của chính màn này là "Cài đặt" (`web.menu.admin`). *Fix:* đổi thành "Sửa cài đặt" và "Lưu cài đặt" (hoặc "Sửa giá trị") ở Copy Deck và mock. Bỏ chữ "setting" khỏi các chuỗi người dùng thấy (cột Chỗ thì vẫn ghi được).
- **[medium]** Khóa nội dung đồng ý ở Web-19 có hành vi nhưng không có tên. IA Web-19 và `web.modal.setting` có hành vi riêng cho khóa này (ô nhiều dòng, `web.setting.consent-version`). Nhưng `web.setting.names` kê 10 tên tiếng Việt mà không có khóa đó (EXPERIENCE.md:2444), bảng Web-19 trong mock không có dòng đó, và khung 10 của W-Hộp thoại chỉ vẽ biến thể số. FE không biết tên dòng là gì, và một giá trị văn bản dài hiện thế nào trong cột Giá trị của bảng. *Fix:* thêm tên (ví dụ "Nội dung đồng ý khi gửi phản ánh") vào `web.setting.names`. Ghi cách hiện ở bảng (cắt một dòng kèm "phiên bản N"). Nếu được, vẽ thêm dòng đó ở khung 5 của W-Quản trị.
- **[low]** Cùng một lối ra mà id không trỏ nhau: hàng `web.modal.session` viết chữ "Đăng xuất" trực tiếp, còn `web.btn.logout` có cột Dùng ở chỉ là "Menu tài khoản; Web-3" (EXPERIENCE.md:2367). *Fix:* ghi "liên kết `web.btn.logout`" ở hàng `web.modal.session` và thêm `web.modal.session` vào cột Dùng ở của `web.btn.logout`.
- **[low]** Hai câu chung chưa ghi ngoại lệ. Bảng phím ở Interaction Primitives ghi "Esc: Đóng `web-modal`" (EXPERIENCE.md:1363). `web-modal` mở đầu bằng "Mở từ nút có '…'". Cả hai không đúng với hộp hết phiên (không Esc, không có nút mở). *Fix:* thêm "(trừ `web.modal.session`)" ở hai chỗ.

## 8. Shape fit — strong

Đã kiểm: thứ tự section của `DESIGN.md` vẫn theo chuẩn (Brand & Style → … → Do's and Don'ts, rồi Open Questions). `EXPERIENCE.md` đủ các mục mặc định và mỗi mục có `### Web`. Update chỉ thêm dòng vào bảng có sẵn, không mở section mới. Bảng "Chuỗi lấy từ mock 27/11" là nhóm con hợp lệ của Copy Deck Web.

### Findings

- Không có phát hiện mới.

## Mechanical notes

- **Id `web.*`:** 194 id định nghĩa ở Copy Deck, 0 trùng, 0 id dùng trong hai spine mà thiếu định nghĩa. Trong 14 mock, mọi id nhắc tới đều có định nghĩa. Chỉ còn tiền tố dạng `web.sr.*`, `web.btn`, đó là lời chú thích, không phải id.
- **Bảng "Chuỗi lấy từ mock 27/11":** có **17** id (`web.login.fields`, `web.password.fields`, `web.password.hint`, `web.password.why`, `web.profile.sections`, `web.notif.titles`, `web.notif.moved`, `web.hazard.columns`, `web.chart.titles`, `web.admin.account`, `web.admin.category`, `web.admin.unit`, `web.admin.rules`, `web.setting.names`, `web.setting.consent-version`, `web.hidden.note`, `web.export.sets`), khớp memlog ("17 id mới"). Đề bài ghi 18 là lệch. Câu mẫu của các id này có nguyên văn trong mock, trừ `web.setting.consent-version` (không mock nào vẽ).
- **Id chỉ có ở Copy Deck, không mục nào khác trỏ tới** (không phải lỗi, chỉ để biết): mọi `web.admin.*`, `web.setting.names`, `web.hidden.note`, `web.export.sets`, `web.chart.titles`, `web.hazard.columns`, `web.err.setting-range` (xem mục 4), cùng phần lớn `web.btn.*`.
- **Token:** 0 tham chiếu `{…}` hỏng trong hai spine. `web-list-row.titleColor` có trong frontmatter.
- **Link:** 0 link `mockups/` hay `wireframes/` hỏng. Không có thư mục `imports/`.
- **DOM:** cả 14 mock theo thứ tự `[band] → [skip] → header → aside/nav → main`. Dải đỏ đứng trước liên kết bỏ qua ở `web-nhom-nguy-hai` và `web-hang-cho` B. Ba mock cũ không có liên kết bỏ qua (mục 5).
- **Diff mock cũ với bản trước:** chỉ có các thay đổi memlog nêu (dời header, "Trần Văn Minh", `.lr` ink ở 4 file, liên kết Đăng xuất và khung 10 ở `web-hop-thoai`, câu `web.password.why`). Không có thay đổi ngoài phạm vi.
- **Phát hiện cũ đã giải:** M6 của validation-report-web.md (hộp chồng hộp khi hết phiên) nay khớp quy tắc lớp chồng và mock khung 7.

## Tổng số phát hiện

| Mức | Số | Mục |
| --- | --- | --- |
| critical | 0 | — |
| high | 1 | 3 (hộp Quản trị không đặc tả) |
| medium | 8 | 3 ×2, 4 ×2, 5 ×1, 7 ×3 |
| low | 9 | 3 ×2, 4 ×1, 5 ×3, 6 ×1, 7 ×2 |
| **Tổng** | **18** | |

Phát hiện đã có trong review cũ và nặng thêm: hộp Quản trị không đặc tả (từ review-web-rubric.md §4, medium, lên high).
