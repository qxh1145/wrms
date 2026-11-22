# Spine Pair Review — WRMS (Zalo Mini App cho Người dân)

Phạm vi review: `DESIGN.md` + `EXPERIENCE.md` (bản draft, cập nhật 23/11/2026). Đối chiếu `.memlog.md` (mục override thắng mục cũ), `.working/journeys-mini-app.md`, `.working/source-digest.md`, và các file `sources:` (kiểm tồn tại; grep tên UJ, FR, Story). Web và Flutter ngoài phạm vi có chủ đích, không tính là lỗ hổng.

## Overall verdict

Cặp spine chắc tay và dùng được làm hợp đồng cho story-dev: mọi token màu có hex, mọi tham chiếu `{path}` đều giải được, mọi nguồn trong frontmatter tồn tại, tên UJ khớp nguyên văn PRD, và các số tương phản đã tính lại đều khớp. Không có finding critical hay high. Rủi ro chính nằm ở (a) phạm vi màu nhấn rộng hơn memlog mà chưa có mục override, (b) vài khối có hành vi nhưng không có hàng component (chân wizard, khối đồng ý/Đăng ký lần đầu, Modal/Snackbar, ô ảnh dạng lưới), và (c) hai trạng thái thiếu (đăng nhập ngầm đang chạy, từ chối quyền ảnh). Phạm vi chỉ Mini App được ghi rõ ở đầu cả hai file.

**Tổng: 0 critical, 0 high, 12 medium, 19 low.**

## 1. Flow coverage — strong

Đã trích UJ-1, UJ-8, UJ-9 (PRD §3.3) và các FR người dân nêu trong `source-digest.md` §2.1 (FR-1, 6, 7, 8, 21, 31, 32, 44, 45). Mỗi UJ có nhân vật, bước đánh số, một beat **ĐỈNH** và nhánh lỗi: UJ-1 (đỉnh #10, nhánh EXIF/ngoài ranh giới), UJ-8 (hai nhân vật, đỉnh riêng), UJ-9 (đỉnh #7, nhánh AI sai và "còn chất thải thông thường"). Nhánh 1a-1d phủ Đăng ký, đồng ý, mất mạng, bản nháp, chấm sao, Yêu cầu bổ sung, Không được tiếp nhận. Override memlog (đồng ý chuyển vào Đăng ký lần đầu) được áp đúng ở UJ-1 #7. Tên UJ-1, UJ-8, UJ-9 khớp nguyên văn `prd.md` dòng 127, 155, 159.

### Findings
- **[low]** Hồ sơ (sửa họ tên, đổi số điện thoại) và nhánh Không được tiếp nhận ở 1d #5 không có beat riêng; chỉ xuất hiện trong bảng trạng thái (§ Key Flows 1d, § State Patterns Hồ sơ). *Fix:* thêm hai dòng nhánh lỗi cho Hồ sơ hoặc ghi rõ "không có hành trình riêng, theo bảng trạng thái".

## 2. Token completeness — adequate

Đã trích 17 màu, 10 kiểu chữ, 4 bo góc, 9 spacing, 20 component trong frontmatter DESIGN.md. Mọi màu có hex; không cần cặp sáng/tối vì chỉ light mode (memlog). Mọi `{colors.*}`, `{typography.*}`, `{rounded.*}`, `{spacing.*}` trong DESIGN.md và EXPERIENCE.md đều giải được. Đã tính lại bằng WCAG 2.x: toàn bộ 11 hàng ở bảng tương phản khớp (ví dụ `border-input` 3.66/3.57, trắng 92% trên `accent` 4.81, `accent` trên `surface-selected` 4.78).

### Findings
- **[medium]** `typography.display` (30px) được định nghĩa nhưng dùng cho "tiêu đề lớn Trang chủ" mà nội dung chưa chốt (DESIGN Open Question 5), và EXPERIENCE không nêu tiêu đề Trang chủ ở IA hay Voice and Tone. Token mồ côi, và màn đầu tiên (memlog) thiếu một thành phần. *Fix:* chốt câu tiêu đề trung tính (ví dụ "WRMS · Phường Hòa Xuân") hoặc bỏ token `display`.
- **[medium]** Chữ lỗi `status-rejected` trên lớp phủ `surface-base` 70% đè lên ảnh (`photo-tile` lỗi), ghim `accent` và nét đứt ranh giới trên nền bản đồ do thư viện vẽ: không có tỷ lệ tương phản cho các cặp này, nền thay đổi (DESIGN § Components Ô ảnh, Bản đồ và ghim). *Fix:* dùng lớp phủ đặc (`surface-base` 92-100%) ở ô lỗi; nêu ngưỡng 3:1 cho ghim và ranh giới, kiểm trên cả Google Maps lẫn Leaflet.
- **[low]** Giá trị chưa thành token: độ đục 20%/70%/92%, vòng tiêu điểm 2px, dải mờ chân wizard, `labelBackground` và `markerCurrentBackground` viết bằng chữ tự do thay vì `{path}`. *Fix:* thêm `colors.scrim`/`opacity.*` hoặc ghi rõ "theo `surface-base` ở 92%" nhất quán.
- **[low]** Thang spacing nêu 4/8/12/16/24 nhưng prose và component dùng 3, 5, 10, 14, 18, 28 px thô; `spacing.1` đến `spacing.5` không được tham chiếu ở đâu (Layout & Spacing; `before-after.gap` 10px; `status-chip-header-completed.padding`). *Fix:* dùng `{spacing.*}` hoặc mở rộng thang.
- **[low]** Bảng tương phản thiếu vài cặp thực dùng: `status-completed` trên `surface-base` (chip ở danh sách; tính được 6.37, đạt), `ink-secondary` trên `surface-selected` (5.70), đường nối dòng thời gian `line-strong` (1.42:1, trang trí). *Fix:* thêm hàng, ghi "trang trí, thông tin nằm ở chữ" cho đường nối.
- **[low]** Mâu thuẫn nội bộ: Layout nói nội dung "không bao giờ nằm dưới nút" ở chân wizard, Elevation nói "nội dung cuộn dưới chân bị cắt rõ" bằng dải mờ (Layout & Spacing vs Elevation & Depth). *Fix:* thống nhất một mô hình (nội dung cuộn trong vùng trên chân, dải mờ chỉ là gợi ý cuộn).

## 3. Component coverage — adequate

Đã trích 20 tên component ở DESIGN § Components. Cả 20 có hàng ở EXPERIENCE § Component Patterns, cùng tên, quy tắc hành vi thật. Chiều ngược lại (EXPERIENCE dùng mà DESIGN chưa có hàng) còn thiếu:

### Findings
- **[medium]** **Chân wizard** là thành phần trung tâm (chứa Tiếp/Gửi, dòng thiếu điều kiện, vùng an toàn, dải mờ) nhưng chỉ có trong prose Layout/Elevation, không có hàng component ở cả hai file (DESIGN § Layout & Spacing; EXPERIENCE § Interaction Primitives). *Fix:* thêm `wizard-footer`.
- **[medium]** **Đăng ký lần đầu / khối đồng ý** (cổng FR-8, bắt buộc xét duyệt Zalo) không có hàng component, và bố cục mơ hồ: "Phần 1/2/3" trong một màn (IA #2) nhưng không nói cuộn một trang hay hiện lần lượt. Có ít nhất ba hành động ("Chia sẻ số điện thoại qua Zalo", "Tôi đồng ý", "Tiếp tục") trong khi quy tắc là tối đa một nút chính mỗi màn; kiểu nút của hai hành động đầu không được gán (EXPERIENCE § Component Patterns Nút chính; § Key Flows 1a; § Quyền riêng tư). *Fix:* thêm `consent-block` và bảng phân vai nút cho màn này.
- **[medium]** Component có hành vi nhưng không có hình: zmp-ui `Modal` (hộp "Bỏ phản ánh đang soạn?", nút "Bỏ/Xóa" so với "Ở lại", kiểu nút phá hủy), `Snackbar`, `ImageViewer`, khung chờ (skeleton) (EXPERIENCE § Interaction Primitives, § Component Patterns, § State Patterns). *Fix:* thêm hàng DESIGN cho `modal`, `snackbar`, `skeleton`.
- **[medium]** Khối không có hàng component ở cả hai file: mục tóm tắt ở B4 (bốn mục chạm để về bước), khối "Cán bộ cần thêm thông tin" (Yêu cầu bổ sung ở Chi tiết), dòng "Đã trả lời", nhãn nguy hại ở danh sách (§ State Patterns B4, Chi tiết theo trạng thái). *Fix:* ghi rõ chúng dựng bằng `list-row`/`inline-message`/`safety-note-hazard` nào, hoặc thêm hàng.
- **[medium]** `photo-tile` thiếu số cột, khoảng cách lưới. Với khung 375px và lề 24px, mỗi ô khoảng 100px, nhưng ô lỗi phải chứa nút bỏ ảnh 44px, chữ "Chưa tải lên được" và hai nút chữ "Thử lại", "Bỏ ảnh" (DESIGN § Components Ô ảnh; § Accessibility vùng chạm 44px). Không xếp vừa. *Fix:* nêu cột/gap và bố cục ô lỗi (ví dụ lỗi chuyển sang hàng đầy đủ bên dưới lưới).
- **[low]** Chip: "ba trạng thái còn lại chưa vẽ" đếm thiếu. Chưa có icon cho Đã gửi, Không được tiếp nhận, Ngoài thẩm quyền, **Cần bổ sung thông tin** và nhãn nguy hại, trong khi Do's yêu cầu mọi trạng thái có icon (DESIGN § Components Chip trạng thái). *Fix:* sửa đếm và liệt kê đủ.
- **[low]** `wizard-progress` chỉ có chữ bước 1 ("Chọn loại phản ánh") và ví dụ B2 trong a11y; tiêu đề B3, B4 chưa có. *Fix:* một dòng liệt kê bốn tiêu đề bước.

## 4. State coverage — adequate

Đã đi qua 12 màn IA. Trang chủ, B1-B4, Xác nhận, Thông báo, Phản ánh của tôi, Chi tiết (bảng theo trạng thái rất đầy đủ), Trả lời Yêu cầu bổ sung, Hồ sơ đều có rỗng/tải/lỗi/mất mạng phù hợp; vị trí, số điện thoại, mất mạng, offline, `UPLOAD_EXPIRED`, `CONSENT_REQUIRED` được phủ kỹ.

### Findings
- **[medium]** Cold-load: trong lúc đăng nhập ngầm đang chạy (trước khi có Trang chủ) không có trạng thái; chỉ có trường hợp thất bại ("Mọi màn", § State Patterns). Webview Zalo có thể mất vài giây. *Fix:* nêu màn chờ (khung Trang chủ hay màn trống) và ngưỡng chuyển sang lỗi.
- **[medium]** Từ chối quyền ảnh/camera của `chooseImage` (permission-denied) chưa có; chỉ có điện thoại và vị trí ở § Giải thích xin quyền. Quyền này cũng bị Zalo xét duyệt (`addendum.md`). *Fix:* thêm hàng quyền ảnh (lời giải thích, hành vi khi từ chối, cách vào lại).
- **[low]** Thiếu trạng thái đang gửi/lỗi mạng cho "Gửi đánh giá" (chỉ có `ALREADY_EXISTS` trong nhánh 1c), và lỗi tải thêm/hết danh sách khi phân trang (§ Component Patterns Dòng danh sách).
- **[low]** Nút quay lại cứng của Android và cử chỉ vuốt quay lại chưa được nêu, đặc biệt ở B1 (hộp "Bỏ phản ánh đang soạn?") và B4 đang gửi (nút quay lại khóa). Memlog ghi chưa quan sát Android.
- **[low]** Ảnh trong Chi tiết/cặp trước-sau tải lỗi, bản đồ nhỏ ở B4 lỗi: chưa có trạng thái; trạng thái nhấn (pressed) của dòng danh sách và nút cũng chưa nêu.

## 5. Visual reference coverage — adequate

`mockups/` và `wireframes/` không tồn tại; `imports/` rỗng. Toàn bộ tham chiếu nằm ở `.working/`: `directions-mini-app.html` (cả hai file link, nêu "chỉ hướng B, ba màn"), `ia-2026-11-22.excalidraw`, `flow-gui-phan-anh-2026-11-22.excalidraw` (EXPERIENCE link, nêu nội dung). `journeys-mini-app.md` và `source-digest.md` là ghi chú chữ, không phải hình, nên không mồ côi theo nghĩa này. Câu "spine thắng khi mâu thuẫn" có một lần ở mỗi file; có mục "Lệch so với wireframe" cụ thể (ba điểm).

### Findings
- **[medium]** Các link hình chỉ nằm ở khối đầu file, không đặt tại mục liên quan (IA không link sơ đồ IA; Key Flows và State Patterns không link wireframe; Components không link mock B theo từng component). Mô tả wireframe quá chung ("luồng gửi, theo dõi và các trạng thái Chi tiết"), không nói khung nào minh họa trạng thái nào. *Fix:* link tại § IA, § Key Flows, § State Patterns kèm tên khung.
- **[medium]** Chỉ có ba màn mock (hướng B) cho 12 màn và ~20 component; DESIGN Open Question 4 thừa nhận 9+ component chưa có hình và hình của chúng là `[ASSUMPTION]`. Đây là nguồn cho bước dựng Figma. *Fix:* chốt key-screen mock cho Đăng ký lần đầu, B2, B3, Chi tiết các trạng thái trước khi dựng Figma.
- **[low]** Mọi file nằm trong `.working/` (thư mục tạm); link sẽ hỏng khi dọn. Spine đã tự ghi "chưa chuyển". *Fix:* chuyển sang `wireframes/`, `mockups/` khi chốt.
- **[low]** Memlog ghi wireframe "chưa kiểm bằng mắt"; spine coi chúng là tham chiếu mà không nêu caveat này. *Fix:* thêm một câu.

## 6. Bloat & overspecification — adequate

EXPERIENCE dài (463 dòng) nhưng phần lớn mang quyết định. Ba mục thêm (Quyền riêng tư, An toàn chất thải nguy hại, Offline và bản nháp) có lý do tồn tại. DESIGN tiết chế, giọng biên tập vừa đủ.

### Findings
- **[low]** Quy tắc nguy hại lặp ở năm nơi (Voice and Tone bảng chuỗi, Component Patterns, State Patterns bảng Chi tiết, § An toàn chất thải nguy hại, UJ-9). "Người dân chỉ thấy phản ánh của mình" lặp ba nơi. Nguy cơ lệch khi sửa một chỗ. *Fix:* giữ § An toàn làm nơi duy nhất, các nơi khác trỏ tới.
- **[low]** § Quyền riêng tư liệt kê lại nội dung đồng ý theo PRD §8.1 dù nội dung do server cấp (`GET /resident/consent`) và Mini App không viết cứng. *Fix:* rút còn quy tắc hiển thị.
- **[low]** DESIGN prose lặp giá trị của frontmatter (chiều cao, bo, đệm) và chứa quy tắc hành vi ("tối đa một nút chính", trạng thái khóa); EXPERIENCE § State Patterns chứa chi tiết hình (khối xám `{colors.line}`). Open Questions 26 mục, vài mục không quyết định gì (DESIGN 8, EXPERIENCE 16, 17). *Fix:* giữ giá trị ở một nơi; gom câu hỏi không chặn.

## 7. Inheritance discipline — adequate

Cả 8 file `sources:` tồn tại. Tên UJ-1, UJ-8, UJ-9 khớp nguyên văn. Thuật ngữ PRD §4 (Phản ánh, Loại phản ánh, Lĩnh vực, Yêu cầu bổ sung, Khu vực, Chất thải nguy hại) dùng đúng; nhãn Người dân thấy ("Ngoài thẩm quyền của phường", nhãn nguy hại) khớp PRD dòng 725-726. Tên Lĩnh vực "Rác thải và vệ sinh môi trường" là tên hiển thị mặc định (`source-digest.md` §5.2), không phải lỗi. Các Story/FR được trích (1.8-1.10, 2.1-2.8, 5.7, 9.1-9.4, 12.21; FR-1, 6, 7, 8, 21, 31, 32, 41, 44, 45; NFR-1, 7, 10) đều có trong nguồn. Tên component giống nhau ở mọi mục hai file.

### Findings
- **[medium]** **Màu nhấn lệch memlog.** Memlog (decision, hướng hình ảnh B): cam đất `#B4481F` "chỉ ở nút chính và liên kết". Spine dùng thêm cho tab đang chọn, radio, thanh tiến độ, sao, huy hiệu, chấm chưa đọc, ghim bản đồ, tên Lĩnh vực đang mở, viền ô nhập khi nhập, viền trái khối lưu ý an toàn, vòng tiêu điểm. Việc này được công khai (DESIGN § Colors, Open Question 2) nhưng: (1) memlog không có mục `(override)`; (2) câu "tất cả là chỉ báo của điều khiển đang chọn hoặc lời nhắc an toàn" chưa đúng với huy hiệu, chấm chưa đọc, ghim, sao (không phải điều khiển đang chọn); (3) hàng Do's (§ Do's and Don'ts) nói hẹp hơn (nút chính, liên kết, chỉ báo điều khiển đang chọn) và bỏ lời nhắc an toàn. *Fix:* người dùng duyệt rồi ghi `(override)` vào memlog; đồng bộ câu chữ Colors, Do's, Open Question 2.
- **[low]** § Chuỗi nguyên văn từ PRD (không sửa chữ) liệt kê dòng FR-6 chia ba dòng, viết hoa và thêm dấu chấm; PRD FR-6 (dòng 376) là mô tả, không phải chuỗi UI. *Fix:* chuyển sang bảng `[ASSUMPTION]` hoặc ghi "diễn đạt lại từ FR-6".
- **[low]** "Loại" (EXPERIENCE: "Chưa chọn Loại", "B1 Loại") và "Loại phản ánh" (DESIGN, PRD) dùng lẫn lộn. *Fix:* dùng "Loại phản ánh" ở văn bản UI; "Loại" chỉ làm tên màn nếu ghi chú.
- **[low]** Tên Lĩnh vực trong spine là tên hiển thị đầy đủ, PRD §4 dùng tên ngắn; spine nói "lấy từ danh mục" nhưng không nêu ánh xạ. *Fix:* một dòng ghi chú.

## 8. Shape fit — strong

DESIGN.md đúng thứ tự: Brand & Style → Colors → Typography → Layout & Spacing → Elevation & Depth → Shapes → Components → Do's and Don'ts, thêm Open Questions (hợp lý). EXPERIENCE.md đủ 8 mục bắt buộc (Foundation, IA, Voice and Tone, Component Patterns, State Patterns, Interaction Primitives, Accessibility Floor, Key Flows), cùng Inspiration & Anti-patterns (có nguồn tham khảo và loại bỏ) và Responsive & Platform (có ràng buộc nền tảng). Ba mục thêm đều có lý do. Frontmatter đủ `name`, `status`, `created`, `updated`, `design`, `sources`. Phạm vi một bề mặt được ghi rõ ở đầu cả hai file.

### Findings
- **[low]** Frontmatter không có trường phạm vi/bề mặt, và `name: WRMS` nghe như hệ thống chung trong khi token chỉ cho Mini App (Web sẽ dùng Ant Design 6). Dễ nhầm khi thêm Web, Flutter bằng Update. *Fix:* thêm `surface: zalo-mini-app` hoặc đổi `name`.

## Mechanical notes

- **Tồn tại:** 8/8 `sources:` có thật; `.working/` có đủ 3 file hình và 2 file ghi chú. Không có Mermaid. Tham chiếu `{path}` không lỗi.
- **Đối chiếu memlog, nhất quán:** nhãn trạng thái (6 nhãn + "Cần bổ sung thông tin"), wizard 4 bước (Loại, Ảnh + mô tả, Vị trí, Xem lại và Gửi), không xưng hô (chỉ còn trong mock B, đã gắn cờ DESIGN Open Question 5; các câu spine không xưng hô), đồng ý ở cổng Đăng ký lần đầu, B4 chỉ hỏi lại khi đổi phiên bản, tab ẩn ở màn xếp chồng (spine mở rộng thêm sang Đăng ký lần đầu và Xác nhận đã nhận, hợp tinh thần và đã ghi ở mục "Lệch so với wireframe"), tổng đài dạng nút gọi, không dark mode, bo 14/12/10/chip, đậm tối đa 600, H1 26, H2 17, lề 24, nhóm 28, không bóng, không họa tiết.
- **Lệch memlog:** chỉ có phạm vi màu nhấn (finding §7). Ngoài ra `status-closed`, `warning` cho chip "Cần bổ sung thông tin", `warning-surface` cho khối nguy hại, `border-input` là bổ sung ngoài memlog, đều gắn `[ASSUMPTION]` và có trong Open Questions.
- **Số liệu tương phản** tính lại khớp bảng DESIGN (sai số ±0.01).
- **Điểm lưu ý:** `status-submitted`, `status-closed`, `ink-secondary` cùng hex `#6B5C4C`; "Đã gửi" và "Ngoài thẩm quyền" chỉ phân biệt bằng chữ và icon (icon chưa vẽ).
- **Phạm vi:** Web và Flutter được nêu là ngoài phạm vi và "thêm qua Update mode" ở cả hai file; không tính là lỗ hổng.
