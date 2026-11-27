# Review Web update 27/11 — Lens 2: đối chiếu mock ↔ spine

- **Phạm vi:** 21 màn Web (Web-1 → Web-21) và khung `web-modal`, trong 14 mock `mockups/web-*.html` (trừ `web-density-options.html`), đối chiếu với `EXPERIENCE.md` (§ Information Architecture → ### Web, State Patterns → ### Web, Voice and Tone → ### Web, Copy Deck → ### Web kể cả bảng "Chuỗi lấy từ mock 27/11") và `DESIGN.md` (frontmatter `colors`, § Components "### Web — Trạng thái", `web-list-row`, `web-table`). Phạm vi update: 10 dòng cuối `.memlog.md` (27/11).
- **Ngày:** 2026-11-27
- **Cách làm:** Python Playwright + Chrome, khung nhìn 1420 × 900. Mỗi khung (`.frame`; `.br` ở Chi tiết Nhóm; `.vp` ở Nghiệm thu) được chụp ảnh, lấy chữ, liệt kê nút (màu nền, màu chữ, `disabled`, chữ ngay sau nút), đếm nút chính theo nền `{colors.accent}`, ghi thứ tự landmark. Hex: quét mã nguồn từng file và màu tính sẵn (`getComputedStyle`) của mọi phần tử trong khung, so với 16 hex của `colors` (20 key). So chữ Copy Deck từng chuỗi, nguyên văn. Dò dữ liệu mẫu chéo giữa các file: tên người, Đơn vị, Nhóm, giờ, Hạn chót, huy hiệu, số đếm. Xem ảnh chụp ở các khung cần kiểm bằng mắt: hộp hết phiên, Web-20 chi tiết, Cần xử lý. Script và ảnh nằm ngoài WS. Không sửa file nào khác.
- **Bỏ qua:** điều đã có ở `review-web-rubric.md`, `validation-report-web.md` (ví dụ nút `disabled` rời thứ tự Tab, ảnh nhỏ đầu dòng Hàng chờ) và các lệch mock B mà spine đã ghi "spine thắng" ở § Tham chiếu hình.

## Kết luận theo màn

| Màn | File / khung | Kết luận |
| --- | --- | --- |
| Web-1 Đăng nhập | `web-dang-nhap-ho-so.html` A, B | khớp |
| Web-2 Đổi mật khẩu lần đầu | `web-dang-nhap-ho-so.html` C | khớp |
| Web-3 Hồ sơ | `web-dang-nhap-ho-so.html` D | lệch nhỏ (L6) |
| Web-4 Hàng chờ | `web-hang-cho.html` A, B | lệch nhỏ (L2, L4) |
| Web-5 Tất cả Nhóm | `web-tat-ca-nhom.html` A, B | lệch nhỏ (L2, L7) |
| Web-6 Chi tiết Nhóm | `web-chi-tiet-nhom.html` A, B | lệch lớn (M4, L4, L9) |
| Web-7 Nghiệm thu | `web-nghiem-thu.html` A, B | lệch nhỏ (M4, L4, L10) |
| Web-8 Cần xử lý | `web-can-xu-ly.html` A, B | lệch nhỏ (L9) |
| Web-9 Nhóm của tôi | `web-nhom-cua-toi.html` A | lệch nhỏ (L1, L7) |
| Web-10 Nhiệm vụ | `web-nhiem-vu.html` A, B | lệch nhỏ (L3, L7) |
| Web-11 Nhóm nguy hại | `web-nhom-nguy-hai.html` A | khớp (dữ liệu dùng làm mốc cho L1) |
| Web-12 Thông báo | `web-thong-bao.html` A, B | lệch nhỏ (L6) |
| Web-13 Tổng quan | `web-tong-quan.html` A | lệch nhỏ (L2) |
| Web-14 Bản đồ | `web-ban-do.html` A | lệch nhỏ (L1, L8) |
| Web-15 Quản trị · Tài khoản | `web-quan-tri.html` khung 1 | lệch nhỏ (M3, L1) |
| Web-16 Quản trị · Danh mục | `web-quan-tri.html` khung 2 | lệch nhỏ (M3, L6) |
| Web-17 Quản trị · Đơn vị xử lý | `web-quan-tri.html` khung 3 | lệch nhỏ (M3, L6) |
| Web-18 Quản trị · Quy tắc phân luồng | `web-quan-tri.html` khung 4 | lệch nhỏ (M3, L6) |
| Web-19 Quản trị · Cài đặt | `web-quan-tri.html` khung 5; `web-hop-thoai.html` khung 10 | lệch lớn (M2) |
| Web-20 Quản trị · Dữ liệu ẩn | `web-quan-tri.html` khung 6, 6b | lệch lớn (M1) |
| Web-21 Quản trị · Xuất số liệu | `web-quan-tri.html` khung 7 | khớp |
| Hộp `web-modal` (ngoài 21 màn) | `web-hop-thoai.html` khung 1–10 | lệch nhỏ (L5) |
| Mọi màn | — | M5 (thứ tự Tab trong spine) |

**Đạt, không ghi thành phát hiện:**

- **Nút chính:** mỗi khung có không quá một nút chính. Có hai ngoại lệ, và cả hai đúng: nút chính của lớp dưới nằm sau lớp phủ (Nghiệm thu B; Hộp thoại khung 7, hai hộp chồng theo ngoại lệ `web.modal.session`). Nút chính luôn đứng cuối hàng.
- **Nút phá hủy:** "Từ chối Phản ánh…", "Từ chối Phản ánh", "Đóng Nhóm" và "Xóa quy tắc…" có chữ `{colors.status-rejected}`, không nền đặc.
- **Nút khóa:** cả 7 nút khóa có dòng lý do ngay sau, đúng nguyên văn `web.lock.*`.
- **Dấu "…":** đúng ở mọi nhãn. Nút mở hộp có "…"; nút ghi ngay ("Mở khóa", "Hiện lại", "Lưu họ tên", "Bật thông báo", "Mở lại dữ liệu đang ẩn", "Xuất CSV") không có.
- **Nhãn trạng thái:** không có enum tiếng Anh, "OK", "Thành công" hay "Bị từ chối". Mọi nhãn đều thuộc hai bảng nhãn Web và `web.hazard.flag-states`.
- **Quyết định 27/11 đã vào mock:**
  - `web.modal.session` có "Đăng xuất" đầu hàng, "Đăng nhập" cuối hàng, không Hủy, không nút đóng (đã xem ảnh).
  - Tên dòng `web-list-row` màu ink ở Cần xử lý, Thông báo, Bản đồ, Hộp thoại; không còn chữ accent trong dòng.
  - DOM theo thứ tự header → nav → main ở cả 14 file.
  - "Phan Văn Minh" không còn.
  - Web-19 có "Sửa…" trên mọi dòng; khung 10 khớp `web.modal.setting` và `web.err.setting-range` từng chữ.
  - Web-2 có `web.password.why`.
- **Bảng "Chuỗi lấy từ mock 27/11":** 17 id đều có trong mock, đúng nguyên văn. Mười tên setting của Web-19 khớp `web.setting.names` theo đúng thứ tự.
- **Hex:** không có hex ngoài token trong UI của 14 file, xét cả mã nguồn và màu tính sẵn. Các trường hợp còn lại ở L4 và L10.

## Phát hiện

### Medium

- **M1 [medium] — Web-20 chi tiết Phản ánh ẩn chưa thể hiện quyết định "chỉ để xem" 27/11.**
  - *Vị trí:* `web-quan-tri.html` khung 6b; `EXPERIENCE.md` IA Web-20, Copy Deck (`web.btn.reveal`, `web.hidden.note`).
  - *Mô tả:* Khung chỉ có câu `web.hidden.note` và nút chính "Mở lại dữ liệu đang ẩn". Có ba thiếu sót:
    - Không câu nào cho Admin biết đây chỉ là xem trong lần mở này, mỗi lần mở ghi một sự kiện lịch sử, tải lại trang thì dữ liệu ẩn lại, và lịch xóa 90 ngày không đổi.
    - Copy Deck không có id cho câu này.
    - Không có khung vẽ trạng thái sau khi mở (ảnh link ngắn hạn, mô tả, vị trí).

    Chữ "Mở lại" đặt trên nút chính nền đặc dễ bị hiểu là khôi phục Phản ánh, mà đây là thao tác về dữ liệu riêng tư (FR-41) có ghi lịch sử. Người dựng FE cũng không có hình cho trạng thái đã mở.
  - *Fix:* Thêm id `web.hidden.reveal-note`, đặt ngay trên nút, ví dụ "Chỉ hiện trong lần mở này và được ghi vào lịch sử. Tải lại trang thì dữ liệu ẩn lại; lịch xóa không đổi.". Vẽ thêm khung 6c cho trạng thái đã mở. Cân nhắc đổi nút thành nút phụ, vì trang này không có việc chính nào khác.

- **M2 [medium] — Web-19 không có dòng "khóa nội dung đồng ý" mà quyết định 27/11 và `web.modal.setting` mô tả.**
  - *Vị trí:* `web-quan-tri.html` khung 5; `web-hop-thoai.html` khung 10; Copy Deck `web.setting.names`, `web.setting.consent-version`.
  - *Mô tả:* Có hai chỗ ghi riêng cho khóa này:
    - IA Web-19 ghi "sửa khóa nội dung đồng ý thì phiên bản đồng ý tăng 1".
    - `web.modal.setting` ghi "khóa nội dung đồng ý: ô nhiều dòng" kèm `web.setting.consent-version`.

    Nhưng bảng Cài đặt (10 dòng) và `web.setting.names` không có dòng này. Khung 10 chỉ vẽ setting số; biến thể TextArea kèm dòng hệ quả chỉ được tả trong chú thích. Người dựng FE không biết tên hiển thị của khóa, ô Giá trị hiện văn bản dài ra sao trong bảng, và hộp ở biến thể ấy trông thế nào.
  - *Fix:* Thêm dòng "Nội dung đồng ý" vào `web.setting.names` và vào bảng Web-19, cột Giá trị hiện "Phiên bản {n} · sửa {thời điểm}" hoặc đoạn đầu cắt ngắn. Vẽ khung 10b cho biến thể TextArea có `web.setting.consent-version` ngay trên "Lưu setting".

- **M3 [medium] — Khoảng 11 nút "…" ở Quản trị mở hộp chưa có id `web.modal.*`, chưa có hình.**
  - *Vị trí:* `web-quan-tri.html` khung 1–4; `EXPERIENCE.md` IA "Hộp và biểu mẫu trong màn"; State Patterns, Quản trị.
  - *Mô tả:* Các nút "Khóa…", "Đặt lại mật khẩu…" (Web-15), "Thêm Lĩnh vực…", "Thêm Loại phản ánh…", "Đổi tên hiển thị…", "Ẩn…" (Web-16), "Thêm Đơn vị…", "Sửa…", "Ẩn…" (Web-17), "Thêm quy tắc…", "Sửa…", "Xóa quy tắc…" (Web-18) đều có "…", tức là mở hộp.
    - Danh sách hộp ở IA chỉ có "tạo và sửa tài khoản" và "Sửa setting". Copy Deck không có tiêu đề, thân, nút cho các hộp còn lại.
    - Hai hộp có hành vi riêng trong State Patterns cũng chưa có chữ: hộp xác nhận khóa nêu số Nhóm đang mở kèm liên kết, và hộp ẩn Đơn vị nêu số Nhiệm vụ đang mở.
    - "Xóa quy tắc…" là thao tác phá hủy mà chưa có câu "Không hoàn tác được." hay nhãn nút.
  - *Fix:* Thêm vào Copy Deck các id `web.modal.account-lock`, `web.modal.password-reset`, `web.modal.category-edit` (thêm, đổi tên), `web.modal.hide` (Lĩnh vực, Loại, Đơn vị), `web.modal.unit`, `web.modal.rule`, `web.modal.rule-delete` (phá hủy). Bổ sung danh sách "Hộp và biểu mẫu trong màn". Vẽ ít nhất hộp Khóa… (có số Nhóm) và Xóa quy tắc… trong `web-hop-thoai.html`.

- **M4 [medium] — Ba mock key 23/11 chưa đồng bộ dữ liệu mẫu với 11 mock 27/11, trái với câu "thống nhất giữa các file" ở § Tham chiếu hình.**
  - *Vị trí:* `web-chi-tiet-nhom.html` A, B; `web-nghiem-thu.html` A; `EXPERIENCE.md` § Tham chiếu hình, đoạn **Web.**
  - *Mô tả:* Cùng một Nhóm "Đổ rác, xà bần trái phép · 3 Phản ánh · Bãi đất trống cạnh kênh, tổ 5" có ba bộ dữ liệu khác nhau:
    - **Hàng chờ, Tất cả Nhóm, Nhóm của tôi, Bản đồ, Thông báo, Nhiệm vụ, Hộp thoại khung 1:** gửi 24/11/2026 · 06:40, Khu vực Hòa Phước, một Nhiệm vụ của Nguyễn Văn Tuấn, Hạn chót 26/11/2026 · 08:52.
    - **Chi tiết Nhóm:** gửi 14/11/2026 · 06:40, Khu vực Hòa Xuân, hai Nhiệm vụ, Hạn chót 16/11/2026 · 17:00. Phản ánh thứ ba có chữ khác ("Gạch vỡ và nệm cũ…", 07:30, 2 ảnh, so với "Bãi đất cạnh kênh lại có thêm gạch vụn…", 07:32). Phản ánh đại diện 3 ảnh (Hàng chờ ghi 2 ảnh).
    - **Nghiệm thu:** ảnh chụp 23/11/2026 · 06:40, Hạn chót 25/11/2026 · 14:00, "Nhiệm vụ duy nhất". Nhóm xử lý chỉ có Nguyễn Văn Tuấn (Chi tiết Nhóm có thêm Lê Văn Hùng).

    Người và Đơn vị cũng lệch:
    - Lịch sử ở Chi tiết Nhóm ghi Admin "Nguyễn Thị Hà" (2 chỗ). Spine và 11 file mới dùng "Trần Thị Hà"; update 27/11 đổi "Phan Văn Minh" nhưng sót tên này.
    - Chi tiết Nhóm xếp Lê Văn Hùng vào Nhóm xử lý của Phòng Kinh tế, Hạ tầng và Đô thị, và Phạm Thị Thu vào Trung tâm Cung ứng dịch vụ sự nghiệp công. Web-15, Nhiệm vụ và Cần xử lý xếp ngược lại: Hùng thuộc Trung tâm, Thu thuộc Phòng Kinh tế.
    - Chi tiết Nhóm B ghi Lĩnh vực "Rác và vệ sinh môi trường" và lý do gợi ý "lĩnh vực: …". Web-16, Web-18 và Hàng chờ ghi "Rác thải và vệ sinh môi trường"; quy tắc theo Loại phản ánh ("loại: Đổ rác, xà bần trái phép").

    Hai mock này là hình chuẩn cho UJ-2, UJ-5, UJ-7 và là nguồn của dữ liệu seed hay test e2e, nên một bộ dữ liệu ba phiên bản sẽ dẫn tới seed mâu thuẫn.
  - *Fix:* Đổi dữ liệu ở `web-chi-tiet-nhom.html` và `web-nghiem-thu.html` theo bộ 24/11, Hòa Phước:
    - Chi tiết Nhóm A đặt ở 24/11 khoảng 17:30, Hạn chót 26/11/2026 · 08:52.
    - Nghiệm thu đặt ở 25/11, Hạn chót 26/11/2026 · 08:52.
    - Thay "Nguyễn Thị Hà" bằng "Trần Thị Hà".
    - Gán Hùng và Thu đúng Đơn vị theo Web-15.
    - Thống nhất tên Lĩnh vực (xem L9).

    Nếu cố ý giữ dữ liệu 23/11, sửa câu "thống nhất giữa các file" ở § Tham chiếu hình.

- **M5 [medium] — Spine tự mâu thuẫn về thứ tự Tab sau quyết định header → nav → main.**
  - *Vị trí:* `EXPERIENCE.md` Interaction Primitives, Web, dòng phím "Tab / Shift+Tab" ("dải Cảnh báo đỏ → liên kết bỏ qua → Sider → thanh đầu trang → nội dung"); Accessibility Floor, Web, "Landmark và liên kết bỏ qua" (dải → `header` → `nav` → `main`); memlog 27/11 (decision).
  - *Mô tả:* Cả 14 mock đặt `header` trước `nav` trong DOM, nên Tab đi qua thanh đầu trang (chuông, menu tài khoản) trước Sider. Dòng Tab ở Interaction Primitives vẫn ghi Sider trước. Người dựng FE gặp hai quy tắc ngược nhau. Muốn theo dòng Tab thì phải dùng `tabindex` dương hoặc đảo DOM, làm vỡ quyết định 27/11.
  - *Fix:* Sửa dòng Tab thành "dải Cảnh báo đỏ → liên kết bỏ qua → thanh đầu trang → Sider → nội dung → `web-action-panel`" và ghi nguồn memlog 27/11.

### Low

- **L1 [low] — Hai Nhóm có Cờ Đã xác nhận của Trần Văn Minh ở Web-11 không có ở các màn của anh Minh.**
  - *Vị trí:* `web-nhom-nguy-hai.html` A; `web-nhom-cua-toi.html` A; `web-ban-do.html` A; `web-quan-tri.html` khung 1.
  - *Mô tả:* Web-11 (24/11 · 08:05) có "Rác tồn đọng · Đất trống sau trạm bơm, Hòa Phước" và "Đổ rác, xà bần trái phép · cạnh trường tiểu học, Hòa Xuân", cả hai Đang xử lý, phụ trách Trần Văn Minh. Ba màn sau đó không có hai Nhóm này:
    - Nhóm của tôi (10:30) ghi "10 Nhóm, trang 1 trên 1".
    - Bản đồ lọc Đang xử lý được 8 điểm của 6 Nhóm.
    - Web-15 ghi anh Minh có 8 Nhóm đang mở.
  - *Fix:* Thêm hai Nhóm vào Nhóm của tôi và Bản đồ, rồi sửa số ở Web-15 thành 10. Cách khác: đổi Cán bộ phụ trách hai Nhóm ở Web-11 thành Phan Văn Đức.

- **L2 [low] — Số đếm và danh sách mẫu lệch nhau giữa Hàng chờ, Tất cả Nhóm, Tổng quan và Dữ liệu ẩn.**
  - *Vị trí:* `web-hang-cho.html` A; `web-tat-ca-nhom.html` A; `web-tong-quan.html` A; `web-quan-tri.html` khung 6.
  - *Mô tả:*
    - Hàng chờ A có Nhóm gửi 08:01 nhưng thiếu Nhóm cô Hoa gửi 07:52, Nhóm mà khung B và Web-11 có.
    - Tất cả Nhóm A (10:30, sắp mới nhất trước) thiếu ba Nhóm Chờ tiếp nhận: 24/11 08:01, 24/11 06:20, 23/11 17:30. Huy hiệu "5" lại đúng là đã tính cả ba.
    - Tổng quan (24/11 07:50) ghi "4 Nhóm Chờ tiếp nhận" khi Hàng chờ đã có ít nhất 5 Nhóm gửi trong tháng 11. Tổng quan cũng ghi 62 Nhóm trong tháng 11, nhiều hơn tổng toàn thời gian ở Tất cả Nhóm (58 Nhóm).
    - Web-20 có Phản ánh "Rác tồn đọng, Hòa Xuân" bị từ chối 24/11 08:05, nhưng Nhóm "Rác tồn đọng · Kiệt 45 Nguyễn Phước Lan" vẫn ghi "2 Phản ánh" ở Hàng chờ B, Tất cả Nhóm và Hộp thoại khung 2.
  - *Fix:* Bổ sung ba dòng còn thiếu cho Tất cả Nhóm và Nhóm 07:52 cho Hàng chờ A (hoặc dời khung A về trước 07:52 và bỏ dòng 08:01). Sửa số ở Tổng quan cho khớp. Cho Web-20 trỏ tới một Nhóm khác.

- **L3 [low] — Web-10 B không sắp theo Hạn chót; `web.ext.notified` dùng hai dạng.**
  - *Vị trí:* `web-nhiem-vu.html` B, A; Copy Deck `web.ext.notified`.
  - *Mô tả:*
    - Ở khung B, dòng Hạn chót 21/11/2026 · 17:00 đứng sau ba dòng 23/11. Khung A sắp tăng dần, còn B không ghi cách sắp.
    - Trong cùng bảng A có hai dạng: "Đã báo · 18/11/2026 · 08:10 · gọi điện" và "Đã báo · 08:30 · trực tiếp". Mẫu Copy Deck không có ngày.
  - *Fix:* Đưa dòng 21/11 lên đầu khung B và ghi "sắp theo Hạn chót" ở chú thích. Chốt một dạng trong Copy Deck, ví dụ "Đã báo · {dd/mm/yyyy · HH:mm} · {kênh}", hoặc ghi rõ khi nào bỏ ngày (cùng ngày).

- **L4 [low] — Liên kết bỏ qua thiếu ở 3 mock key; ở 11 mock mới, liên kết này không bao giờ hiện khi có tiêu điểm.**
  - *Vị trí:* `web-hang-cho.html`, `web-chi-tiet-nhom.html`, `web-nghiem-thu.html`; 11 file còn lại (lớp `.sr`); Accessibility Floor, "Landmark và liên kết bỏ qua"; `web.sr.skip`.
  - *Mô tả:*
    - Ba mock key đã được dời DOM ngày 27/11 nhưng không thêm `web.sr.skip`.
    - Mười một file mới có `<a class="sr">Tới nội dung chính</a>`, nhưng `.sr` cắt cố định và không có kiểu `:focus`. Màu tính ra là mặc định trình duyệt `#0000EE` (ngoài token), nên khi có tiêu điểm vẫn không thấy.
  - *Fix:* Thêm liên kết bỏ qua cho ba mock key. Thêm `.sr:focus{position:static;clip:auto;width:auto;height:auto;color:var(--accent)}` hoặc kiểu tương đương, và ghi cách hiện liên kết khi có tiêu điểm ở `DESIGN.md` (chưa có hình).

- **L5 [low] — Chú thích cũ trong `web-hop-thoai.html` trái với quyết định 27/11.**
  - *Vị trí:* `web-hop-thoai.html` dòng 305 (chú thích khung 7), dòng 298 (mở đầu trang).
  - *Mô tả:* Chú thích khung 7 vẫn ghi "Copy Deck chỉ ghi nút 'Đăng nhập': không vẽ Hủy và nút đóng (xem báo cáo)". Mô tả dài đã đổi, nhưng chú thích ngắn chưa. Mở đầu trang ghi "Tám hộp thoại chính", trong khi đã có 9 hộp và một `message`.
  - *Fix:* Đổi chú thích khung 7 thành "…không Hủy, không nút đóng; liên kết Đăng xuất đầu hàng (memlog 27/11)". Đổi mở đầu thành "Chín hộp thoại và một message thành công".

- **L6 [low] — Chữ có trong mock nhưng chưa có id ở Copy Deck, hoặc lệch mẫu.**
  - *Vị trí:* Copy Deck Web, bảng "Chuỗi lấy từ mock 27/11"; `web-dang-nhap-ho-so.html` D; `web-thong-bao.html`; `web-quan-tri.html` khung 2–7; `web-nhom-nguy-hai.html`.
  - *Mô tả:*
    - **Web-3:** khối "Đổi mật khẩu" là tên khối thứ tư, ngoài `web.profile.sections` (chỉ có ba khối).
    - **Web-12 và Popover:** dòng phụ "Hòa Châu · Cờ Đã xác nhận · 24/11/2026 · 08:10" thêm "Cờ Đã xác nhận", ngoài mẫu `web.notif.titles` ("người liên quan · Khu vực · thời điểm").
    - **Web-17:** có "Sửa…", "Ẩn…", ngoài `web.admin.unit`.
    - **Web-18:** có "Sửa…", ngoài `web.admin.rules`.
    - **Web-16, Web-19, Web-20, Web-21:** tiêu đề cột và nhãn chưa có id: "Tên hiển thị / Cấp / Trạng thái / Thao tác"; "Tên / Giá trị / Đơn vị / Thao tác"; "Mục / Loại phản ánh / Khu vực / Lý do / Ẩn lúc / Xóa vào / Còn lại", "Lý do từ chối", "Xóa vào"; "Bộ số liệu", "Từ ngày", "Đến ngày".
    - **Web-11:** chip "Chờ xác nhận N / Đã xác nhận N" chưa ghi là dùng lại `web.hazard.flag-states`.
  - *Fix:* Bổ sung các chuỗi này vào bảng "Chuỗi lấy từ mock 27/11" (chờ duyệt), hoặc gộp vào id `web.admin.*`, `web.profile.sections` hiện có. Chốt dòng phụ thông báo có hay không có trạng thái Cờ.

- **L7 [low] — Tên ở ô đầu dòng `web-table` vẫn màu accent, còn `web-list-row` đã đổi sang ink; spine chưa nói `web-table`.**
  - *Vị trí:* `web-tat-ca-nhom.html`, `web-nhom-cua-toi.html`, `web-nhiem-vu.html`, `web-nhom-nguy-hai.html`, `web-quan-tri.html` khung 1 và 3; `DESIGN.md` frontmatter `web-table`.
  - *Mô tả:* Quyết định 27/11 chỉ nói `web-list-row`. Ô đầu dòng bảng là liên kết `{colors.accent}`, nhưng frontmatter `web-table` không có token màu cho ô liên kết. Hai dạng danh sách giờ khác nhau, và người dựng FE phải đoán.
  - *Fix:* Thêm `web-table.linkCellColor` (accent hoặc ink) kèm lý do. Nếu chọn ink như `web-list-row`, sửa 6 khung trên.

- **L8 [low] — Web-14 chưa có cách hiện "Phản ánh bị từ chối đã xóa chi tiết, hiện theo Khu vực".**
  - *Vị trí:* `web-ban-do.html` A; IA Web-14 (FR-36; Story 10.8, 10.9).
  - *Mô tả:* Nội dung chính của Web-14 có mục này, nhưng mock và State Patterns không cho biết nó hiện ra sao: điểm gộp theo Khu vực, hay chỉ một dòng trong danh sách.
  - *Fix:* Thêm vào khung A một dòng danh sách hoặc một chú thích, ví dụ "Hòa Xuân · 2 Phản ánh bị từ chối", và một dòng trong State Patterns, Bản đồ.

- **L9 [low] — Vai trò chủ trì và tên Lĩnh vực trong dữ liệu mẫu trái với Web-18 và PRD.**
  - *Vị trí:* `web-can-xu-ly.html` A (khối Minh chứng chờ nghiệm thu); `web-nhiem-vu.html` A, B; `web-hang-cho.html`, `web-quan-tri.html` khung 2, `web-hop-thoai.html`; PRD.
  - *Mô tả:*
    - Nhiệm vụ của Lê Văn Hùng ghi "Trung tâm Cung ứng dịch vụ sự nghiệp công · chủ trì". Web-18 ghi chủ trì mặc định của mọi Lĩnh vực là Phòng Kinh tế, Hạ tầng và Đô thị, còn Trung tâm là Đơn vị phối hợp theo Loại phản ánh. Muốn đúng thì phải có thao tác đổi radio chủ trì, mà mẫu không nói.
    - Tên Lĩnh vực thí điểm: mock mới dùng "Rác thải và vệ sinh môi trường". PRD dùng "Rác và vệ sinh môi trường" ở 9 chỗ và tên kia ở 1 chỗ; `epics.md` chỉ dùng "Rác và…".
  - *Fix:* Đổi dòng Hùng thành "phối hợp", hoặc đổi Đơn vị chủ trì sang Phòng Kinh tế. Chốt một tên Lĩnh vực theo danh mục seed và sửa tất cả mock theo đó.

- **L10 [low] — Màu ngoài token ở Nghiệm thu (có từ trước update).**
  - *Vị trí:* `web-nghiem-thu.html` `<style>` dòng 44–58 và 95.
  - *Mô tả:*
    - Bảy hex (`#d9d2c6`, `#4a3f35`, `#9c917f`, `#e9e5dd`, `#3b332b`, `#c6bcaa`, `#6f6558`) chỉ tô nền trang trình bày và khung trình duyệt giả, không thuộc UI.
    - Viên "Trước", "Sau" trên ảnh dùng `rgba(255,252,245,.92)`, tức `{colors.surface-base}` trong suốt 92%. Token không có độ trong suốt, và chữ trên viên đè lên ảnh sáng có thể thiếu tương phản.

    Mười ba file còn lại không có hex ngoài token, ngoài lớp phủ `rgba(39,28,20,.4)` là `{colors.ink}` 40%, đã có ở § Elevation & Depth.
  - *Fix:* Đổi nền viên sang `{colors.surface-base}` đặc. Hoặc ghi độ trong suốt vào token `web-compare` cùng tỉ lệ tương phản xấu nhất.

## Đếm

| Mức | Số |
| --- | --- |
| critical | 0 |
| high | 0 |
| medium | 5 (M1–M5) |
| low | 10 (L1–L10) |
| **Tổng** | **15** |

Theo màn: khớp 4 (Web-1, Web-2, Web-11, Web-21); lệch nhỏ 14; lệch lớn 3 (Web-6, Web-19, Web-20).
