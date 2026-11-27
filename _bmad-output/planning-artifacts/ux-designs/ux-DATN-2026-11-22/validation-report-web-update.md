# Validation Report — WRMS Web · Update 27/11

- **DESIGN.md:** `D:\02_Study\FPT_University\DATN\_bmad-output\planning-artifacts\ux-designs\ux-DATN-2026-11-22\DESIGN.md`
- **EXPERIENCE.md:** `D:\02_Study\FPT_University\DATN\_bmad-output\planning-artifacts\ux-designs\ux-DATN-2026-11-22\EXPERIENCE.md`
- **Mock:** 14 file `mockups/web-*.html` (trừ `web-density-options.html`)
- **Phạm vi:** 10 dòng cuối `.memlog.md` (27/11)
- **Run at:** 2026-11-27T17:08:53+07:00

## Overall verdict

Về cơ học, đợt Update Web 27/11 sạch: 194 id web.* mỗi id định nghĩa đúng một lần và không id nào dùng mà thiếu định nghĩa (cả trong mock), 0 tham chiếu token hỏng, 0 link hỏng, 0 file mồ côi, cột Hình của cả 15 dòng Web khớp đúng khung trong file, cả 14 mock theo thứ tự header → nav → main, không hex ngoài token trong UI. Các quyết định 27/11 (hộp hết phiên, tên dòng ink, Web-19 Sửa…, Web-20, DOM) đều đã vào mock.

Chỗ yếu là mock mới vẽ nhiều hơn spine đặc tả. Hai lỗi high: nút menu tài khoản là div/span ở 13/14 mock nên lối Đăng xuất không dùng được bằng bàn phím nếu FE chép mock (Lens 3), và khoảng 9–12 nút "…" ở Quản trị mở những hộp không có id, chữ hay hình (Lens 1 + 2). Ở mức medium, hộp hết phiên và Web-20 là hai hành vi mới chưa khép: DESIGN.md chưa biết ngoại lệ, câu "ngoại lệ duy nhất" sai, Đăng xuất bỏ nháp không hỏi, Web-20 chưa có câu "chỉ để xem". Ba mock key 23/11 còn lệch dữ liệu mẫu và thiếu liên kết bỏ qua. Không có lỗi critical; FE dựng được, nhưng phải tự đoán ở Quản trị và hộp hết phiên.

Sau khi gộp: 49 finding thô từ 3 lens còn 38 finding (2 high, 12 medium, 24 low). Đề bài ghi bảng "Chuỗi lấy từ mock 27/11" có 18 id; thực tế là 17, khớp memlog.

| Nguồn | critical | high | medium | low | Tổng |
| --- | --- | --- | --- | --- | --- |
| Lens 1 · Rubric (thô) | 0 | 1 | 8 | 9 | 18 |
| Lens 2 · Mock↔spine (thô) | 0 | 0 | 5 | 10 | 15 |
| Lens 3 · A11y (thô) | 0 | 1 | 5 | 10 | 16 |
| **Sau gộp** | 0 | 2 | 12 | 24 | 38 |

## Category verdicts

- Flow coverage — adequate
- Token completeness — strong
- Component coverage — adequate
- State coverage — adequate
- Visual reference coverage — adequate
- Bloat & overspecification — adequate
- Inheritance discipline — adequate
- Shape fit — strong

Lens phụ:
- Lens 2 · Đối chiếu mock ↔ spine — 4 khớp, 14 lệch nhỏ, 3 lệch lớn (Web-6, Web-19, Web-20)
- Lens 3 · Accessibility — sàn tĩnh đạt phần lớn; 1 high (menu tài khoản)

## Findings by severity

### Critical (0)

Không có.

### High (2)

**[Lens 3 · Accessibility · Lens 3 · A11y]** G1 — Nút mở menu tài khoản không phải điều khiển ở 13/14 mock (§ 12 mock: div.acct; web-chi-tiet-nhom: span.acct; EXPERIENCE.md § Component Patterns Web, dòng web-header)

Menu tài khoản là lối duy nhất tới Hồ sơ (Web-3) và Đăng xuất. Trong mock, nút mở menu là div/span, không có tabindex, role, aria-haspopup, aria-expanded; chỉ web-nghiem-thu dùng button. Memlog 27/11 nói mock để FE dựng ngay, nên dựng y mock thì người dùng bàn phím và trình đọc màn hình không đăng xuất được trên máy dùng chung. Spine chưa ghi vai trò cho nút này. WCAG 2.1.1, 4.1.2.

Fix: Spine web-header: "Menu tài khoản mở bằng button aria-haspopup=menu, aria-expanded; tên đọc gồm họ tên và vai trò; Esc đóng và trả tiêu điểm về nút" (Ant Design Dropdown trigger click). Mock: đổi 13 chỗ thành <button type="button" class="acct" …>.

**[Component coverage · Lens 1 · Rubric + Lens 2 · Mock↔spine]** G2 — Khoảng 9–12 nút "…" ở Quản trị (Web-15 → Web-18) mở hộp không có đặc tả (§ web-quan-tri.html khung 1–4; EXPERIENCE.md:305 (IA "Hộp và biểu mẫu trong màn"), :2440–2443 (web.admin.*); State Patterns Quản trị)

Các nút Khóa…, Đặt lại mật khẩu…, Thêm Lĩnh vực…, Thêm Loại phản ánh…, Đổi tên hiển thị…, Ẩn…, Thêm Đơn vị…, Sửa…, Thêm quy tắc…, Xóa quy tắc… mang dấu "…" (tức mở web-modal) nhưng không hộp nào có id web.modal.*, không có trong danh sách hộp của IA, không có khung ở W-Hộp thoại. FE không có tiêu đề, ô, nút, câu hệ quả. Hai hộp chạm nghiệp vụ: Đặt lại mật khẩu (mật khẩu tạm hiện ra hay giao ngoài? có bật PASSWORD_CHANGE_REQUIRED?) và Xóa quy tắc (phá hủy, chưa có "Không hoàn tác được."). Hộp Khóa (nêu số Nhóm đang mở) và Ẩn Đơn vị (nêu số Nhiệm vụ đang mở) có hành vi ở State Patterns mà không có chữ. Nặng lên từ review 23/11 (§4, medium) vì mock đã vẽ nút.

Fix: Thêm vào Copy Deck và danh sách IA: web.modal.account-lock, web.modal.password-reset, web.modal.category-edit, web.modal.hide (Lĩnh vực/Loại/Đơn vị), web.modal.unit, web.modal.rule, web.modal.rule-delete (phá hủy), mỗi hộp theo cấu tạo web-modal, đánh dấu chờ duyệt. Vẽ ít nhất Khóa… và Xóa quy tắc… trong web-hop-thoai.html.

### Medium (12)

**[Component coverage · Lens 1 · Rubric + Lens 3 · A11y]** G3 — DESIGN.md chưa biết ngoại lệ hộp hết phiên; Đăng xuất là liên kết 72×23px (§ DESIGN.md:617 (frontmatter web-modal.note), :1355 (Nút trên Web), :1616 (Do's and Don'ts); web-hop-thoai.html khung 7)

Ba chỗ của DESIGN.md vẫn ghi "Hủy đầu hàng", không tả liên kết Đăng xuất căn trái (mock dùng justify-content:space-between). Đăng xuất là lối ra duy nhất của hộp không có Hủy/Esc/nút đóng nhưng là điều khiển nhỏ nhất (72×23, đạt 2.5.8 nhờ khoảng cách ở 1366px), accent không gạch chân, chưa nói dưới 768px xếp dọc ra sao.

Fix: Thêm vào web-modal (frontmatter và prose): "web.modal.session: không Hủy, không nút đóng; đầu hàng là Button type=link web.btn.logout căn trái, cao {spacing.web-control-height}, gạch chân; dưới 768px xếp dọc, Đăng nhập dưới cùng; trỏ EXPERIENCE.md web-modal". Sửa mock khung 7 cho khớp.

**[State coverage · Lens 1 · Rubric + Lens 3 · A11y + Lens 2 · Mock↔spine]** G4 — Hộp hết phiên: hệ quả của hai lối ra và đích tiêu điểm chưa chốt (§ EXPERIENCE.md web-modal (Ngoại lệ, Đọc), State Patterns Web "Hết phiên", :2290; web-hop-thoai.html khung 7 (chú thích dòng 298, 305))

(a) Ô tên đăng nhập điền sẵn nhưng sửa được: đăng nhập tài khoản khác thì trang, bộ lọc, nháp sessionStorage của người trước vẫn giữ. (b) Đăng xuất bỏ nháp không hỏi, trái lời hứa "trang đang mở được giữ" của web.err.session; chưa nói về đâu (Web-1?). (c) Spine nói tiêu điểm vào "ô nhập đầu tiên", chú thích mock nói "ô mật khẩu". (d) Thân hộp không gắn aria-describedby; vùng alert gốc có thể đọc trùng. (e) Chú thích khung 7 và câu mở đầu "Tám hộp thoại" đã cũ so với quyết định 27/11.

Fix: Spine: ô tên đăng nhập chỉ đọc (hoặc đổi tài khoản thì tải lại về màn đầu, xóa nháp); tiêu điểm vào ô mật khẩu; thân hộp gắn aria-describedby, alert gốc không đọc thêm; Đăng xuất: còn nháp thì hỏi một câu ngay trong hộp, không còn thì về Web-1, tiêu điểm tới h1 [ASSUMPTION nếu chưa chốt]. Mock: sửa chú thích khung 7 và câu mở đầu ("Chín hộp thoại và một message").

**[Inheritance discipline · Lens 1 · Rubric]** G5 — Câu "ngoại lệ duy nhất" của web.modal.session sai: web.modal.discard cũng không có Hủy (§ EXPERIENCE.md:744 (Component Patterns), :2266 (Copy Deck), :2289 (web.modal.discard), :2395 (web.btn.cancel))

web.modal.discard có "Ở lại" (đầu hàng) và "Bỏ" (phá hủy), không có Hủy. FE theo quy tắc chung sẽ thêm Hủy, hộp có hai nút cùng nghĩa.

Fix: Hoặc ghi "Ở lại" là nhãn riêng của web.btn.cancel trong hộp này, hoặc ghi hai ngoại lệ ở cả ba chỗ. Sửa cột Dùng ở của web.btn.cancel thành "Mọi web-modal, trừ web.modal.session".

**[Component coverage · Lens 1 · Rubric + Lens 2 · Mock↔spine]** G6 — Màu tên ở ô đầu dòng web-table (accent) lệch web-list-row (ink); spine chưa nói (§ DESIGN.md:499, :1372, :1375; web-tat-ca-nhom, web-nhom-cua-toi, web-nhiem-vu, web-nhom-nguy-hai, web-quan-tri khung 1, 3)

Quyết định 27/11 chỉ áp cho web-list-row. Mọi bảng trong mock mới dựng ô đầu là th scope=row chứa a.lnk màu accent 600. Dưới 768px bảng thành web-list-row nên cùng tên đổi màu. Prose web-list-row cũng chưa ghi màu tên, chỉ frontmatter có.

Fix: Chốt một: thêm web-table.rowLinkColor (ink hay accent) kèm lý do, hoặc ghi ở prose web-table "ô đầu dòng là liên kết, chữ {colors.ink} như web-list-row" và sửa 6 khung. Thêm câu màu tên vào prose web-list-row.

**[State coverage · Lens 1 · Rubric + Lens 2 · Mock↔spine + Lens 3 · A11y]** G7 — Web-20 "Mở lại dữ liệu đang ẩn": chưa có trạng thái, câu báo "chỉ để xem", quy tắc tiêu điểm (§ EXPERIENCE.md:300 (IA Web-20); Copy Deck web.btn.reveal, web.hidden.note; web-quan-tri.html khung 6b)

Quyết định 27/11 chỉ nằm ở IA. Thiếu: dòng State Patterns cho đang mở / đã mở / link ảnh hết hạn / lỗi; câu cho Admin biết trước rằng mỗi lần mở ghi lịch sử, tải lại thì ẩn lại, lịch xóa 90 ngày không đổi; khung vẽ trạng thái đã mở; tiêu điểm đi đâu khi nút biến mất, câu role=status, alt ảnh. Nút chính nền đặc chữ "Mở lại" dễ hiểu nhầm là khôi phục Phản ánh (dữ liệu riêng tư FR-41). Trang chi tiết 6b chưa có mã màn/route.

Fix: Thêm 3–4 dòng "Quản trị · Dữ liệu ẩn" vào State Patterns; id web.hidden.reveal-note đặt trên nút; web.msg.revealed đọc qua status, tiêu điểm tới h2 phần vừa hiện, ảnh alt theo web.sr.photo; ghi 6b là route con của Web-20; vẽ khung 6c; cân nhắc hạ nút thành nút phụ.

**[Inheritance discipline · Lens 1 · Rubric + Lens 2 · Mock↔spine]** G8 — Web-19 thiếu dòng "khóa nội dung đồng ý" dù có hành vi riêng (§ EXPERIENCE.md:2444 (web.setting.names), IA Web-19, web.modal.setting, web.setting.consent-version; web-quan-tri.html khung 5; web-hop-thoai.html khung 10)

IA và web.modal.setting có hành vi riêng (ô nhiều dòng, tăng phiên bản đồng ý), nhưng web.setting.names (10 tên) và bảng mock không có khóa này; khung 10 chỉ vẽ biến thể số. FE không biết tên dòng, cách hiện văn bản dài ở cột Giá trị, hình hộp biến thể TextArea.

Fix: Thêm tên (vd "Nội dung đồng ý khi gửi phản ánh") vào web.setting.names và bảng Web-19, cột Giá trị hiện "Phiên bản {n} · sửa {thời điểm}"; vẽ khung 10b có web.setting.consent-version gắn aria-describedby với nút Lưu.

**[Inheritance discipline · Lens 1 · Rubric]** G9 — Chữ tiếng Anh "setting" trên giao diện (§ EXPERIENCE.md:2291 (web.modal.setting); web-hop-thoai.html khung 10)

Tiêu đề "Sửa setting", nút "Lưu setting" trái quy tắc "chỉ tiếng Việt" (EXPERIENCE.md:171) và lệch nhãn menu "Cài đặt".

Fix: Đổi thành "Sửa cài đặt" / "Lưu cài đặt" ở Copy Deck và mock.

**[Visual reference coverage · Lens 1 · Rubric]** G10 — Đoạn Tham chiếu hình của DESIGN.md vẫn ở trạng thái 23/11 (§ DESIGN.md:805)

Vẫn ghi "Web: chưa có Figma" và chỉ kê web-density-options cùng 3 mock key. Trái với EXPERIENCE.md:112 ("Cả 21 màn Web có mock HTML"). Người đọc DESIGN.md trước sẽ nghĩ 18 màn chưa có hình.

Fix: Viết lại bullet Web thành câu trỏ về EXPERIENCE.md § Tham chiếu hình (21 màn, 14 mock, Figma Web dở dang, chưa dùng làm nguồn), như bullet Mobile.

**[Visual reference coverage · Lens 3 · A11y + Lens 1 · Rubric + Lens 2 · Mock↔spine]** G11 — Ba mock cũ (đã sửa landmark 27/11) không có liên kết bỏ qua; liên kết .sr ở 11 mock mới không hiện khi có tiêu điểm (§ web-hang-cho.html, web-chi-tiet-nhom.html, web-nghiem-thu.html (6 khung); lớp .sr ở 11 mock mới; Accessibility Floor Web, web.sr.skip)

Ba màn hay dùng nhất (đỉnh UJ-2, UJ-5) không có web.sr.skip và main không có id, trong khi đoạn Web. ngầm coi chúng là chuẩn landmark. Ở 11 mock mới, .sr không có kiểu :focus và màu mặc định #0000EE nên khi Tab vào vẫn không thấy. WCAG 2.4.1, 2.4.7.

Fix: Thêm <a class="sr" href="#mainX">Tới nội dung chính</a> và id cho main ở 6 khung; thêm .sr:focus{position:static;clip:auto;width:auto;height:auto;color:var(--accent)} và ghi cách hiện khi có tiêu điểm ở DESIGN.md.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G12 — Ba mock key 23/11 lệch dữ liệu mẫu với 11 mock 27/11 (§ web-chi-tiet-nhom.html A, B; web-nghiem-thu.html A; EXPERIENCE.md § Tham chiếu hình, đoạn Web.)

Cùng Nhóm "Đổ rác, xà bần trái phép · Bãi đất trống cạnh kênh, tổ 5" có ba bộ ngày/Khu vực/Hạn chót: 11 mock mới (24/11 06:40, Hòa Phước, Hạn chót 26/11 08:52), Chi tiết Nhóm (14/11, Hòa Xuân, hai Nhiệm vụ, 16/11 17:00), Nghiệm thu (23/11, 25/11 14:00). Lịch sử Chi tiết Nhóm còn "Nguyễn Thị Hà" (spine dùng "Trần Thị Hà"). Đơn vị của Lê Văn Hùng và Phạm Thị Thu đảo so với Web-15. Tên Lĩnh vực "Rác và…" so với "Rác thải và…". Hai mock này là nguồn seed/e2e, nên câu "thống nhất giữa các file" không đúng.

Fix: Đổi dữ liệu web-chi-tiet-nhom và web-nghiem-thu theo bộ 24/11 Hòa Phước, thay "Nguyễn Thị Hà" bằng "Trần Thị Hà", gán Hùng/Thu đúng Web-15. Hoặc sửa câu "thống nhất giữa các file".

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G13 — Dòng Tab ở Interaction Primitives vẫn ghi Sider trước thanh đầu trang (§ EXPERIENCE.md Interaction Primitives Web, dòng "Tab / Shift+Tab"; Accessibility Floor Web)

Quyết định 27/11 và cả 14 mock: header → nav → main. Dòng Tab vẫn "dải → bỏ qua → Sider → thanh đầu trang → nội dung". FE gặp hai quy tắc ngược; theo dòng Tab phải dùng tabindex dương hoặc đảo DOM.

Fix: Sửa thành "dải Cảnh báo đỏ → liên kết bỏ qua → thanh đầu trang → Sider → nội dung → web-action-panel", ghi nguồn memlog 27/11.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G14 — Cột đang sắp chỉ phân biệt bằng màu mũi tên (1.19:1); Nhóm nguy hại không có aria-sort (§ web-nhom-cua-toi.html, web-tat-ca-nhom.html A, B; web-nhom-nguy-hai.html; DESIGN.md § Components Web (mũi tên sắp), EXPERIENCE.md web-table)

accent so với ink-secondary chỉ 1.19:1; cột chưa sắp và cột sắp giảm cùng icon #i-down nên trông như "đang giảm dần". Nhóm nguy hại có 5 nút sắp nhưng không th nào mang aria-sort, FE không biết thứ tự mặc định. WCAG 1.4.1, 1.3.1.

Fix: DESIGN.md web-table: cột chưa sắp không icon hoặc icon hai chiều trung tính; cột đang sắp icon một chiều và tiêu đề đậm ink. Nhóm nguy hại: chốt cột sắp mặc định (vd Gắn Cờ lúc, giảm dần) và đặt aria-sort.

### Low (24)

**[Component coverage · Lens 1 · Rubric]** G15 — Component chưa có đặc tả hình Web: Switch, Radio dạng thẻ, khoảng ngày (§ web-dang-nhap-ho-so.html khung D (âm báo); web-quan-tri.html khung 7 (Web-21))

§ Components Web không có Switch, Radio.Group dạng thẻ, RangePicker.

Fix: Thêm dòng "Dùng mặc định Ant Design Switch, Radio, DatePicker.RangePicker theo theme" hoặc tả phần lệch.

**[Component coverage · Lens 1 · Rubric]** G16 — web-table ghi "Bấm dòng mở Chi tiết Nhóm" nhưng bảng Quản trị không có đích (§ EXPERIENCE.md:694; web-quan-tri.html khung 1–5)

Bảng Web-15 → Web-19 có cột Thao tác, không có Chi tiết Nhóm.

Fix: Ghi "Bảng Quản trị: dòng không bấm được; thao tác ở cột Thao tác" (hoặc nêu đích).

**[State coverage · Lens 1 · Rubric]** G17 — web.err.setting-range không được State Patterns hay web.modal.setting trỏ tới (§ EXPERIENCE.md:1130, :2291)

Id chỉ xuất hiện ở Copy Deck và mock.

Fix: Thêm web.err.setting-range vào hai chỗ trên.

**[Visual reference coverage · Lens 1 · Rubric]** G18 — Dòng Figma Web (dở dang) trỏ gốc file, không tới node; lỗi web/input chưa ghi (§ EXPERIENCE.md:85)

Tham chiếu không cụ thể theo mục 5; chữ Value của web/input căn giữa (memlog).

Fix: Thêm node-id của Section Web khi có lượt MCP; ghi lỗi web/input ở cột Dùng ở.

**[Visual reference coverage · Lens 1 · Rubric]** G19 — Số đo [ASSUMPTION] của 11 mock mới không có trong Sổ giả định; A13 đã cũ (§ DESIGN.md:1689 (A13); chú thích <style> trong 11 mock)

A13 vẫn ghi "Web chưa có key screen".

Fix: Thêm A20 "Số đo tự chọn của 11 mock Web 27/11, chốt khi dựng Figma"; sửa cột Xác nhận ở của A13.

**[Bloat & overspecification · Lens 1 · Rubric]** G20 — "Tạo tài khoản…" có hai id (§ EXPERIENCE.md:2393 (web.btn.account-create), :2440 (web.admin.account))

Cùng chuỗi, cùng chỗ Web-15.

Fix: Bỏ khỏi web.admin.account, ghi "Tạo tài khoản… (web.btn.account-create)".

**[Inheritance discipline · Lens 1 · Rubric]** G21 — web.modal.session và web.btn.logout không trỏ nhau (§ EXPERIENCE.md:2367)

Hàng web.modal.session viết chữ "Đăng xuất" trực tiếp; Dùng ở của web.btn.logout chỉ "Menu tài khoản; Web-3".

Fix: Ghi "liên kết web.btn.logout" ở hàng web.modal.session; thêm web.modal.session vào Dùng ở của web.btn.logout.

**[Inheritance discipline · Lens 1 · Rubric]** G22 — Hai câu chung chưa ghi ngoại lệ hộp hết phiên (Esc; "Mở từ nút có …") (§ EXPERIENCE.md:1363 (bảng phím), web-modal câu mở đầu)

Hộp hết phiên không Esc, không có nút mở.

Fix: Thêm "(trừ web.modal.session)" ở hai chỗ.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G23 — Hai Nhóm có Cờ của Trần Văn Minh ở Web-11 không có ở các màn của anh Minh (§ web-nhom-nguy-hai.html A; web-nhom-cua-toi.html A; web-ban-do.html A; web-quan-tri.html khung 1)

Nhóm của tôi ghi 10 Nhóm, Bản đồ 6 Nhóm, Web-15 ghi 8 Nhóm đang mở, đều thiếu hai Nhóm này.

Fix: Thêm hai Nhóm vào Nhóm của tôi và Bản đồ, sửa Web-15 thành 10; hoặc đổi Cán bộ phụ trách ở Web-11.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G24 — Số đếm và danh sách mẫu lệch giữa Hàng chờ, Tất cả Nhóm, Tổng quan, Dữ liệu ẩn (§ web-hang-cho.html A; web-tat-ca-nhom.html A; web-tong-quan.html A; web-quan-tri.html khung 6)

Hàng chờ A thiếu Nhóm 07:52; Tất cả Nhóm A thiếu 3 Nhóm Chờ tiếp nhận (huy hiệu 5 vẫn đúng); Tổng quan ghi 4 Chờ tiếp nhận và 62 Nhóm tháng 11 > 58 toàn thời gian; Web-20 có Phản ánh bị từ chối mà Nhóm vẫn ghi "2 Phản ánh".

Fix: Bổ sung dòng thiếu, sửa số Tổng quan, cho Web-20 trỏ Nhóm khác.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G25 — Web-10 B không sắp theo Hạn chót; web.ext.notified dùng hai dạng (§ web-nhiem-vu.html A, B; Copy Deck web.ext.notified)

Dòng 21/11 đứng sau ba dòng 23/11; "Đã báo · 18/11/2026 · 08:10 · gọi điện" và "Đã báo · 08:30 · trực tiếp".

Fix: Đưa dòng 21/11 lên đầu; chốt một dạng trong Copy Deck hoặc ghi khi nào bỏ ngày.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine + Lens 3 · A11y]** G26 — Chữ và nhãn đọc trong mock chưa có id ở Copy Deck (§ Copy Deck Web, bảng "Chuỗi lấy từ mock 27/11"; web-dang-nhap-ho-so D; web-thong-bao; web-quan-tri khung 2–7; web-nhom-nguy-hai; 6 mock có phân trang)

Khối "Đổi mật khẩu" ngoài web.profile.sections; dòng phụ thông báo thêm "Cờ Đã xác nhận"; "Sửa…", "Ẩn…" ngoài web.admin.unit/rules; tiêu đề cột Web-16/19/20/21; chip Web-11. Nhãn đọc: Trang trước/sau, Hiện mật khẩu (Web), Bản đồ nhỏ, nhóm radio "Cán bộ phường phụ trách".

Fix: Bổ sung vào bảng "Chuỗi lấy từ mock 27/11" (chờ duyệt): kể cả web.sr.page-prev/next (hoặc ghi lấy theo locale vi), web.sr.password-toggle, web.sr.minimap, web.sr.officer-group.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G27 — Web-14 chưa có cách hiện "Phản ánh bị từ chối, hiện theo Khu vực" (§ web-ban-do.html A; IA Web-14 (FR-36))

Nội dung chính có mục này, mock và State Patterns không.

Fix: Thêm dòng ví dụ "Hòa Xuân · 2 Phản ánh bị từ chối" và một dòng State Patterns Bản đồ.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G28 — Vai trò chủ trì và tên Lĩnh vực trong dữ liệu mẫu trái Web-18 và PRD (§ web-can-xu-ly.html A; web-nhiem-vu.html A, B; web-hang-cho, web-quan-tri khung 2, web-hop-thoai; PRD)

Lê Văn Hùng (Trung tâm) ghi "chủ trì" trong khi Web-18 cho Phòng Kinh tế chủ trì. Mock mới dùng "Rác thải và vệ sinh môi trường", PRD dùng "Rác và…" 9/10 chỗ.

Fix: Đổi Hùng thành "phối hợp" (hoặc đổi Đơn vị chủ trì); chốt một tên Lĩnh vực theo seed và sửa mọi mock.

**[Lens 2 · Đối chiếu mock ↔ spine · Lens 2 · Mock↔spine]** G29 — Màu ngoài token ở Nghiệm thu (có từ trước Update) (§ web-nghiem-thu.html <style> dòng 44–58, 95)

7 hex khung trình bày (không thuộc UI) và viên Trước/Sau rgba(255,252,245,.92) đè trên ảnh.

Fix: Nền viên đặc {colors.surface-base}, hoặc ghi độ trong suốt vào token web-compare kèm tương phản xấu nhất.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G30 — web.modal.setting: lỗi không đứng ngay dưới ô; describedby đọc khoảng trước lỗi (§ web-hop-thoai.html khung 10; Copy Deck web.modal.setting, web.setting.consent-version)

Dòng Khoảng cho phép nằm giữa ô và lỗi; aria-describedby="in40h in40e"; label "Tên" không gắn điều khiển. WCAG 3.3.1, 1.3.1.

Fix: Lỗi ngay dưới ô, aria-describedby="in40e in40h"; "Tên" dùng dt/dd.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G31 — Mọi nút "Sửa…" ở Web-19 (và Web-15) cùng một tên đọc (§ web-quan-tri.html khung 1, 5)

Tab qua chỉ nghe "Sửa…" lặp lại. WCAG 2.4.6.

Fix: Thêm web.sr.row-edit "Sửa… {tên}"; tên hộp "Sửa cài đặt: {tên}".

**[Lens 3 · Accessibility · Lens 3 · A11y]** G32 — Nút sắp trong th cao 17px (§ web-nhiem-vu, web-nhom-cua-toi, web-nhom-nguy-hai, web-tat-ca-nhom, web-quan-tri (.sortb))

Đạt 2.5.8 nhờ khoảng cách nhưng trái câu sàn "ít nhất 24 × 24px ở mọi chỗ".

Fix: Nút sắp phủ cả chiều cao th (≥ 36px), hoặc sửa câu sàn theo ngoại lệ 2.5.8.

**[Lens 3 · Accessibility · Lens 3 · A11y + Lens 1 · Rubric]** G33 — Điều khiển ARIA tự dựng trong mock không nhận tiêu điểm hoặc không có tên (§ web-hop-thoai khung 1, web-quan-tri khung 7 (span role=radio 20×20); web-ban-do, web-chi-tiet-nhom (span role=button phóng to, chuông); web-chi-tiet-nhom B (span role=checkbox))

Không tabindex, không tên; chuông web-chi-tiet-nhom trái "Chuông là nút". WCAG 4.1.2, 2.1.1.

Fix: Mock dùng input/button gốc; ghi trong chú thích style: FE dùng Radio/Checkbox của Ant Design, không chép span.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G34 — aside.sider thêm landmark complementary không tên quanh nav (§ 13/14 mock (trừ web-nghiem-thu))

Sàn spine chỉ liệt kê region, header, nav, main. WCAG 1.3.1.

Fix: Sider là div (hoặc chính là nav).

**[Lens 3 · Accessibility · Lens 3 · A11y]** G35 — Id trùng trong một file mock (§ web-hop-thoai.html khung 7 (main30, mt29, in28l lặp khung 6); web-dang-nhap-ho-so.html (id=lgt ở A và B))

Liên kết bỏ qua khung 7 nhảy về khung 6; tên hộp lấy từ khung 6.

Fix: Đổi id; FE không chép id cứng.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G36 — Trang dưới hộp thoại không đặt inert nhất quán (§ web-hop-thoai.html khung 1–7, 10; web-nghiem-thu.html B; EXPERIENCE.md web-modal Đọc)

header/nav/main dưới hộp vẫn tương tác; Nghiệm thu dùng aria-hidden. Spine chỉ nói aria-modal.

Fix: Spine: "Khi hộp mở, phần tử anh em của lớp hộp đặt inert"; hai mock theo một cách.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G37 — Không bấm được "Tiếp tục làm việc" khi đang mở một web-modal (không do Update) (§ EXPERIENCE.md State Patterns Web, "Sắp hết phiên")

Nút web.btn.session-continue nằm ở trang dưới, tiêu điểm khóa trong hộp. WCAG 2.2.1.

Fix: Gõ trong hộp tính là hoạt động và tự gia hạn, hoặc hiện web.session.warn trong hộp đang mở.

**[Lens 3 · Accessibility · Lens 3 · A11y]** G38 — Mục cha "Quản trị" là liên kết href=# mang aria-expanded (§ web-quan-tri.html (8 khung), web-hop-thoai.html khung 8, 10; EXPERIENCE.md web-menu)

Enter đi theo href, không gập menu. WCAG 4.1.2.

Fix: Mục cha là button aria-expanded, mục con là liên kết; ghi vào web-menu.

## Mechanical notes

- Id web.*: 194 định nghĩa, 0 trùng, 0 thiếu (Lens 1, script).
- Bảng "Chuỗi lấy từ mock 27/11": 17 id (không phải 18 như đề bài), nguyên văn có trong mock trừ web.setting.consent-version (chưa mock nào vẽ).
- Không có thư mục imports/; 0 link mockups/ hay wireframes/ hỏng.
- Diff 3 mock cũ với .working/before-update-2026-11-27/: chỉ có thay đổi memlog nêu, không thay đổi ngoài phạm vi.
- Phát hiện cũ đã giải: M6 của validation-report-web.md (hộp chồng hộp khi hết phiên).
- Không kiểm được trên mock tĩnh: tiêu điểm thật, vùng live, forced-colors, zoom 200%/reflow 320px, 1.4.12, trình đọc màn hình thật.
- Script và ảnh chụp của các lens nằm ở scratchpad (lens1/, lens2/, lens3/), không ở WS.

## Reviewer files

- `review-web-update-rubric.md`
- `review-web-update-mock-match.md`
- `review-web-update-accessibility.md`
