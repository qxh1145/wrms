# Đối chiếu review → spine (23/11/2026)

Nguồn: `review-accessibility.md` (A1-A20), `review-rubric.md` (R1-R31, đánh số theo thứ tự xuất hiện), `validation-report.md` (danh sách gộp 48 finding), các mục memlog từ "Báo cáo tổng hợp review" trở xuống. Spine đã sửa: `DESIGN.md`, `EXPERIENCE.md` (`updated: 2026-11-23`, `status: draft`).

**Tổng (48 finding sau gộp trùng):** 44 áp hết · 3 áp phần UX, phần nghiệp vụ hoặc API chuyển Open Question (A4, A5, A15) · 1 bỏ qua (R22). Ba finding rubric gộp vào Accessibility theo `validation-report.md` (R3, R12, R13) không tính lại.

Viết tắt: D = `DESIGN.md`, E = `EXPERIENCE.md`, OQ = Open Questions.

## Accessibility

| ID | Mức | Finding | Kết quả | Nơi áp / ghi chú |
| --- | --- | --- | --- | --- |
| A1 | critical | Lưu ý an toàn có thể ngoài màn hình, không báo trình đọc màn hình, mất ở B2 | Đã áp | E § An toàn (khối ngay dưới Loại đang chọn, cuộn vào vùng nhìn, `role="status"`, `aria-describedby`; dòng nhắc ở B2), § Component Patterns, § State Patterns, § Accessibility Floor, UJ-1 #3-4, UJ-9 #2-3; D § Components `safety-note` |
| A2 | high | Cỡ chữ hệ thống không có cơ chế | Đã áp | D frontmatter `typography` sang rem (px ở chú thích), § Typography (iOS `-apple-system-body`, Android `textZoom`, mục Cỡ chữ ×1.0/1.25/1.5); E § Accessibility Floor, § State Patterns Hồ sơ, 1e. Kiểm máy thật giữ ở D OQ 2, E OQ 14 (không phải nghiệp vụ) |
| A3 | high | Reflow 320px / 200% | Đã áp | Tối thiểu 320px (D § Layout, E § Responsive); `before-after` xếp dọc dưới 360px hoặc chữ ≥125%; `wizard-footer` thành tĩnh khi vượt 25% khung nhìn; bỏ E OQ 17 cũ |
| A4 | high | B3 chặn người không dùng được bản đồ | Áp phần UX; chuyển OQ | Đã áp: Dịch ghim (10 m `[ASSUMPTION]`), "+" "−", "Đặt ghim ở giữa bản đồ", báo vùng live, câu lỗi theo chạm (D `map-pin`; E § Interaction Primitives, § Component Patterns, § State Patterns). Chọn Khu vực thô khi không có GPS → E OQ 9, chủ PRD (FR-7) |
| A5 | high | Token `getPhoneNumber` 2 phút | Áp phần UX; chuyển OQ | Đã áp: câu lỗi riêng, nút "Chia sẻ lại", giữ tình trạng đã đồng ý (E § Voice and Tone, § State Patterns 2a, § Quyền riêng tư, 1a). Backend đổi token ngay khi Zalo trả về → E OQ 8, chủ kiến trúc (AD-6), gộp câu cũ 8b về Story 2.1 |
| A6 | high | Nút gọi khẩn chưa rõ, dễ bấm nhầm | Đã áp | Nhãn gồm chức năng, một cột, cách `{spacing.3}`, dòng số dạng chữ (D `button-call`, `safety-note-hazard`; E § Voice and Tone, § Component Patterns, UJ-8, UJ-9). Thử `tel:`/zmp-sdk giữ ở E OQ 13 |
| A7 | high | Chữ lỗi ảnh trên lớp phủ 3.19:1, ô quá chật | Đã áp (gộp R3 phần ảnh, R12) | Ảnh lỗi rời lưới thành hàng nền đặc dưới lưới; lớp phủ đang tải không có chữ; lưới 3 cột, 2 cột khi hẹp, gap `{spacing.2}` (D `photo-tile`; E § Component Patterns, § State Patterns) |
| A8 | medium | Vùng live chưa phủ đủ, chỉ "polite" | Đã áp | E § Accessibility Floor: bảng sự kiện → `alert`/`status`; tiêu điểm vào tiêu đề `inline-message` khi thay thân màn |
| A9 | medium | Nút khóa rời thứ tự tiêu điểm, chữ khóa 4.44 | Đã áp | `aria-disabled`, `aria-describedby`, chạm khi khóa đọc lý do (E `button-primary`); nền khóa đổi `{colors.line}`, chữ 4.97:1 (D frontmatter, § Colors) |
| A10 | medium | Tiêu điểm bị chân cố định che | Đã áp | `scroll-padding-bottom`, `scrollIntoView` giữa, đo lại chiều cao chân (E `wizard-footer`, § Accessibility Floor) |
| A11 | medium | Ảnh thiếu mô tả; `ImageViewer` chỉ vuốt | Đã áp | `role="group"`, `alt` theo chú thích, nhãn Trước/Sau `aria-hidden`, "Ảnh 2 trên 5", component mới `image-viewer` có nút và bộ đếm. Nút đổi ảnh đặt tên "Ảnh trước đó"/"Ảnh tiếp theo" thay "Ảnh trước"/"Ảnh sau" của reviewer để không lẫn với ảnh Trước/Sau xử lý |
| A12 | medium | Thuật ngữ khó với người lớn tuổi | Đã áp | Nhãn nguồn vị trí dễ hiểu; câu cố định Ngoài thẩm quyền; tóm tắt đồng ý ba dòng không xưng hô + chi tiết gập mở; bỏ "ranh giới" khỏi câu cho Người dân (E § Voice and Tone, § Quyền riêng tư). Câu Ngoài thẩm quyền dùng "không thuộc thẩm quyền của phường" thay "thuộc cấp thành phố" của reviewer, vì nguồn không nói mọi việc Ngoài thẩm quyền đều thuộc thành phố (không bịa nghiệp vụ) |
| A13 | medium | Khối nguy hại, nhãn danh sách thiếu nổi bật | Đã áp | Icon 24px, viền 1px `{colors.warning}` bao quanh, `role="region"` có nhãn; nhãn danh sách có icon tam giác (D `safety-note-hazard`, `status-chip`; E § An toàn) |
| A14 | medium | Ngữ nghĩa Lĩnh vực/Loại chưa nêu | Đã áp | `aria-expanded`, `radiogroup` có nhãn, `aria-checked`, đọc "Đã đóng X, mở Y" (E `category-picker`) |
| A15 | medium | Hết hạn ảnh làm người chậm nhập lại | Áp phần UX; chuyển OQ | Đã áp: ghi thời hạn là setting theo AD-14 quy tắc 2, `role="alert"`, tải lại một chạm trong phiên, giữ Loại/mô tả/vị trí (E § Offline, § State Patterns B4). Hiện "Ảnh còn giữ đến HH:mm" cần client biết thời hạn `uploadId` → E OQ 12, chủ kiến trúc (AD-14) |
| A16 | medium | Ghim, ranh giới mờ trên nền bản đồ | Đã áp (gộp R3 phần ghim) | Viền kép cho ghim, lớp lót 4px dưới nét ranh giới (D `map-pin`). Đo trên tile thật → D OQ 3 (kiểm máy, không phải nghiệp vụ) |
| A17 | low | Mặc định zmp-ui lọt qua spine | Đã áp | Ghi đè placeholder, nút Modal/Snackbar, Spinner, BottomNavigation; cấm `#0068FF` (D § Components đầu mục, `text-input`, `modal`, `snackbar`, `photo-tile`, § Do's and Don'ts) |
| A18 | low | Đã gửi và Ngoài thẩm quyền chung màu; icon chưa vẽ | Đã áp (gộp R13) | Bảng tám icon riêng hình, ví dụ Lucide `[ASSUMPTION]` (D `status-chip`) |
| A19 | low | Câu lỗi bảo "Kéo ghim" | Đã áp | "Chạm vào bản đồ trong phường Hòa Xuân để chuyển ghim." (E § Voice and Tone) |
| A20 | low | "Bỏ ảnh" không hoàn tác | Đã áp | `snackbar` "Đã bỏ ảnh 2." + Hoàn tác, đếm giờ dừng khi có tiêu điểm (E `photo-tile`, `snackbar`) |

## Rubric

| ID | Mức | Finding | Kết quả | Nơi áp / ghi chú |
| --- | --- | --- | --- | --- |
| R1 | low | Hồ sơ và Không được tiếp nhận không có beat | Đã áp | E Key Flows 1e (Hồ sơ: họ tên, Cỡ chữ, đổi số), nhánh lỗi 1d (sau 90 ngày) |
| R2 | medium | `typography.display` mồ côi | Đã áp | Tiêu đề "WRMS · Phường Hòa Xuân" (D § Brand & Style, § Typography; E § IA, § Voice and Tone, UJ-1 #2); bỏ D OQ 5 cũ |
| R3 | medium | Chữ lỗi / ghim trên nền thay đổi | Gộp A7, A16 | — |
| R4 | low | Giá trị chưa thành token (độ đục, label, marker) | Đã áp | D frontmatter: `labelBackground` + `labelBackgroundOpacity`, `removeButton*`, `loadingOverlay*`, `iconCircle*`, `subtitleOpacity`; `markerCurrentBackground` ghi thống nhất |
| R5 | low | Thang spacing không khớp giá trị thô | Đã áp | Component dùng `{spacing.*}`; khoảng cặp ảnh 10px → `{spacing.3}` 12px; giá trị lẻ ghi rõ là chi tiết component (D § Layout & Spacing) |
| R6 | low | Bảng tương phản thiếu cặp | Đã áp | Thêm `ink-secondary`/`surface-selected`, `status-completed`/`surface-base`, `line-strong` (trang trí), chữ khóa, `snackbar`, vòng tiêu điểm, ghim (D § Colors) |
| R7 | low | Mâu thuẫn chân wizard | Đã áp | Một mô hình: nội dung cuộn trên chân, dải mờ chỉ là gợi ý (D `wizard-footer`, § Elevation & Depth) |
| R8 | medium | Thiếu `wizard-footer` | Đã áp | D frontmatter + § Components; E § Component Patterns |
| R9 | medium | Thiếu `consent-block`, bố cục và phân vai nút mơ hồ | Đã áp | Hai màn 2a/2b, mỗi màn một nút chính, bảng phân vai (D `consent-block`; E § IA, § Component Patterns, § State Patterns, 1a) |
| R10 | medium | `Modal`, `Snackbar`, `ImageViewer`, skeleton không có hình | Đã áp | Component mới `modal`, `snackbar`, `skeleton`, `image-viewer` ở cả D và E |
| R11 | medium | B4 tóm tắt, khối yêu cầu, "Đã trả lời", nhãn nguy hại chưa gán component | Đã áp | B4 = `list-row` dòng xem lại; khối yêu cầu = `inline-message` biến thể yêu cầu (`borderLeftWarning`); "Đã trả lời" = `inline-message` thông tin một dòng; nhãn nguy hại = biến thể `status-chip` |
| R12 | medium | `photo-tile` thiếu cột, gap, ô lỗi | Gộp A7 | Áp trong A7 |
| R13 | low | Đếm thiếu icon chip | Gộp A18 | — |
| R14 | low | `wizard-progress` thiếu tiêu đề B3, B4 | Đã áp | Bốn tiêu đề bước (D `wizard-progress`; E § Voice and Tone) |
| R15 | medium | Thiếu trạng thái cold-load | Đã áp | Trang chủ hiện ngay, `skeleton` ở khu gần đây, nút Gửi "Đang kết nối với Zalo...", ngưỡng 10 giây `[ASSUMPTION]` (E § State Patterns) |
| R16 | medium | Thiếu từ chối quyền ảnh/camera | Đã áp | Hàng quyền `chooseImage` (E § Voice and Tone, § State Patterns B2); cách mở lại quyền → E OQ 13 |
| R17 | low | Thiếu trạng thái gửi đánh giá, tải thêm danh sách | Đã áp | E `rating`, `list-row`, § State Patterns, 1c |
| R18 | low | Nút Back Android, vuốt quay lại | Đã áp | E `top-bar`, `modal`, § State Patterns B4, § Interaction Primitives (`[ASSUMPTION: chưa quan sát Android]`) |
| R19 | low | Ảnh Chi tiết, bản đồ nhỏ B4 lỗi; trạng thái nhấn | Đã áp | E § State Patterns; D `before-after` (ô lỗi), `pressedBackground` ở `list-row`, `button-secondary`, `button-call` |
| R20 | medium | Link hình chỉ ở đầu file | Đã áp | E § IA → sơ đồ IA (tên khối); § State Patterns, § Key Flows → wireframe (tên hàng, tên khung); D § Components → mock B theo từng màn và component |
| R21 | medium | Chỉ ba màn mock | Đã áp | D § Components bảng "Key screen cần dựng trên Figma" (khung 375 × 812, bản 320 cho B3 và Chi tiết Đã xử lý xong); D OQ 1. Mock dựng ở bước Figma |
| R22 | low | File hình ở `.working/` | Bỏ qua | Chuyển sang `wireframes/`, `mockups/` khi chốt; spine vẫn ghi rõ là thư mục tạm |
| R23 | low | Thiếu caveat "chưa kiểm bằng mắt" | Đã áp | E khối đầu file |
| R24 | low | Quy tắc nguy hại lặp năm nơi | Đã áp | E § An toàn là nơi duy nhất; Component Patterns, State Patterns trỏ về. "Chỉ thấy phản ánh của mình" chỉ còn ở § Quyền riêng tư |
| R25 | low | § Quyền riêng tư liệt kê lại nội dung đồng ý | Đã áp | Rút còn quy tắc hiển thị, trỏ `prd.md` FR-8 §8.1; thêm tóm tắt ba dòng |
| R26 | low | DESIGN lặp frontmatter, lẫn hành vi; nhiều OQ | Đã áp | D prose bỏ phần lớn số trùng frontmatter; "tối đa một nút chính" chỉ còn ở E; E § State Patterns bỏ chi tiết hình (trỏ `skeleton`). D OQ 8 → 3; E bỏ OQ 16 (Đà Nẵng), 17 (đã chốt 320px), 8a (họ tên đã bỏ) |
| R27 | medium | Phạm vi màu nhấn lệch memlog | Đã áp | Theo `(override)` 23/11: D § Colors (bốn nhóm chỗ dùng), § Do's and Don'ts; bỏ D OQ 2. Tên Lĩnh vực đang mở không có trong danh sách duyệt nên đổi về `{colors.ink}` |
| R28 | low | Chuỗi FR-6 ghi "nguyên văn" | Đã áp | Tách bảng "Diễn đạt lại từ PRD" (E § Voice and Tone) |
| R29 | low | "Loại" và "Loại phản ánh" lẫn lộn | Đã áp | Văn bản giao diện dùng "Loại phản ánh"; tên màn "B1 Loại phản ánh" |
| R30 | low | Chưa nêu ánh xạ tên Lĩnh vực | Đã áp | E § Voice and Tone, trỏ `source-digest.md` §5.2 |
| R31 | low | `name: WRMS` nghe như hệ thống chung | Đã áp | `name: WRMS Mini App Người dân` ở cả hai file |

## Quyết định memlog 23/11 đã áp (ngoài finding)

- Đăng ký lần đầu hai màn, bỏ họ tên khỏi cổng; họ tên chỉ sửa ở Hồ sơ (E § IA, 1a, 1e; thay E OQ 8a cũ).
- Tiêu đề Trang chủ "WRMS · Phường Hòa Xuân"; icon MIT/ISC, ví dụ Lucide, chỉ nhúng icon dùng tới (D § Brand & Style; bỏ D OQ 7).
- Duyệt `border-input`, `status-closed`, `warning` cho chip "Cần bổ sung thông tin" và nhãn nguy hại: bỏ `[ASSUMPTION]` và D OQ 1, 3. `warning-surface` chưa được nêu trong lần duyệt nên giữ `[ASSUMPTION]`.
- Mục "Cỡ chữ" ba mức ở Hồ sơ, chỉ bật nếu kiểm máy thật thấy webview không theo cỡ chữ hệ thống.
- Khung Figma 375 × 812, bản 320 cho Chi tiết và B3; tối thiểu 320px.
- Open Questions không chặn Figma giữ trong spine, có ghi chủ: D 3 câu, E 17 câu.
