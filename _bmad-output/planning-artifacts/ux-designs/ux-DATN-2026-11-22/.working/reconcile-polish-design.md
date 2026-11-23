# Reconcile polish — DESIGN.md (23/11)

Nguồn: `review-structure-design.md` (21 dòng), `review-prose-design.md` (18 dòng + 6 sửa nhỏ). Bản trước: `DESIGN.before-polish.md`. Script kiểm: `check-polish-design.py` (chạy bằng `/usr/bin/python3`, cần PyYAML).

**Tổng:** 45 khuyến nghị: 39 áp đủ, 6 áp một phần, 0 không áp. Frontmatter không đổi (comment giữ nguyên, `updated` đã là 2026-11-23). Không đổi tên khóa YAML, token hay component nào. Không đụng `EXPERIENCE.md`.

## Structure

| # | Khuyến nghị | Kết quả | Ghi chú |
| --- | --- | --- | --- |
| S1 | Phạm vi màu nhấn chỉ ở một nơi | Áp | Bốn nhóm chỉ còn ở § Colors; hàng `accent` trỏ xuống; Do's chỉ ghi "đúng bốn nhóm ở § Colors" |
| S2 | Bảng tương phản xuống cuối § Colors | Áp | Câu "Mọi cặp chữ/nền đạt WCAG AA; bảng tỷ lệ ở cuối mục" ở đầu |
| S3 | Rút đoạn mở § Colors | Áp | Bỏ ngày duyệt (đã có ở comment frontmatter), giữ ý ba màu spine tự chọn đã duyệt |
| S4 | Gộp "Viền ô nhập", "Màu trùng" vào bảng | Áp | 1.30:1 ở cột "Không dùng cho" của `line`; lý do họ nâu ở `border-input`; màu trùng ở hàng gộp `status-*` |
| S5 | Link Figma về một khối "Tham chiếu hình" | Áp một phần | Đặt **đầu file** (sau "Spine thắng hình" và "Phạm vi"), không cuối file: Open Questions phải là mục cuối và thứ tự section bị khóa. Mỗi section còn tối đa một link; link 2-4, 2-5 của Layout dời về khối này |
| S6 | Gộp đoạn "Hình tham chiếu" của § Components | Áp | Ba màn mock B chuyển về khối Tham chiếu hình; 6 link component đặt cạnh từng component |
| S7 | Bỏ giá trị số lặp frontmatter trong prose Components | Áp một phần | Bỏ số, **giữ tên token** (theo chỉ thị). Số không có trong frontmatter giữ nguyên (mũi tên 20px của `list-row`, icon tab 24px, huy hiệu 13px và viền 2px, đậm 600 ở `wizard-progress`, vòng tiêu điểm 2px, ô mô tả ba dòng). Độ đục và tỷ lệ chiều cao dùng đường dẫn `{components.…}` |
| S8 | Một bảng trạng thái → màu → icon | Áp | Bảng Chip trạng thái có cột "Token màu"; § Colors gộp 4 token chỉ dùng cho chip thành một hàng trỏ tới bảng; token có công dụng ngoài chip giữ hàng riêng |
| S9 | Rút Do's and Don'ts | Áp một phần | 14 → 10 hàng. Cắt: Font hệ thống, Một bộ icon, Viền ô nhập (đều đã ở section gốc); gộp Không họa tiết vào Nhận diện, Danh sách vào Phẳng. Giữ Phẳng, Chỉ light mode, Nhận diện vì theo S10 Do's giờ là nơi duy nhất chứa các điều cấm đó |
| S10 | Gom điều cấm hình thức về Do's | Áp | Từ Brand (logo, Quốc huy, họa tiết, light mode, giả iOS), Colors (đoạn "Cấm"), Elevation ("không bóng đổ") |
| S11 | Đoạn Icon sang § Components | Áp | Thành gạch "Icon" ở Quy tắc chung; Brand giữ "một bộ nét mảnh, không SF Symbols" |
| S12 | Quy tắc chung thành gạch riêng | Áp | Vòng tiêu điểm, Ghi đè zmp-ui, Icon |
| S13 | Bảng "Key screen cần dựng" | Áp | Bỏ khỏi § Components; danh sách màn và component chờ duyệt giữ ở Sổ giả định A1, trỏ từ Open Questions 1 |
| S14 | Gom [ASSUMPTION] thành bảng | Áp | "Sổ giả định" A1–A10 trong Open Questions; dấu ngắn tại chỗ dùng giữ nguyên (11 dấu cũ còn đủ, +1 ở câu dẫn của Sổ) |
| S15 | Phương án "Cỡ chữ" sang Open Questions | Áp một phần | Giữ ở § Typography, ghi là **dự phòng có điều kiện, chủ dự án đã duyệt** (memlog 23/11, theo chỉ thị); Open Questions 2 chỉ còn câu hỏi kiểm máy thật |
| S16 | Rút Layout, một bảng reflow | Áp | Bảng ngưỡng 360px / 125% duy nhất ở § Layout & Spacing; `photo-tile`, `before-after`, `button-call` trỏ tới |
| S17 | Nhóm § Components thành H3 | Áp | Quy tắc chung, Hành động, Khung màn, Danh sách và trạng thái, Gửi phản ánh, Theo dõi, Thông báo và lớp chồng |
| S18 | Bảng chip lên trước `list-row` | Áp | |
| S19 | Rút ô dài trong bảng § Colors | Áp một phần | Rút `warning`, `status-rejected`, `border-input`; `ink-secondary` giữ danh sách vì mỗi mục là một công dụng thật và đã ngắn |
| S20 | Open Questions dạng bảng, sắp theo mức chặn | Áp | Bảng # / Câu hỏi / Chủ / Chặn gì; nguồn giữ trong ô Câu hỏi, trước câu hỏi kết thúc "?". Giữ 1–3 (đã đúng mức chặn), đổi 4↔5 (B4 chạm hình component, ảnh thật chỉ là kiểm hình) |
| S21 | "Spine thắng hình" lên dòng đầu | Áp | |

## Prose

| # | Khuyến nghị | Kết quả | Ghi chú |
| --- | --- | --- | --- |
| P1 | "Hình như nút phụ" | Áp | "Giống nút phụ" |
| P2 | "giữ ≥ 3:1" khẳng định quá mức | Áp | "nhắm tới ≥ 3:1 …, chưa đo" |
| P3 | "Lớp chồng duy nhất" | Áp | "Các lớp chồng:"; `wizard-footer` tách thành câu riêng; "gợi ý rằng còn nội dung bên dưới" |
| P4 | "Đã gửi" ở khối chấm sao | Áp | "Sau khi gửi đánh giá" |
| P5 | Hai nghĩa của "gợi ý" | Áp | "chữ mờ trong ô (placeholder)", "dòng hướng dẫn dưới ô (helper)" ở bảng `ink-secondary`, Quy tắc chung, `text-input` |
| P6 | "Cột px" không tồn tại | Áp | "Trong cột Cỡ, số thứ hai là giá trị px tương đương…" |
| P7 | "gốc thử dùng"; "Hồ sơ có mục" | Áp | "thử đặt … ở phần tử gốc"; mục "Cỡ chữ" ghi rõ là dự phòng có điều kiện |
| P8 | Biến thể Yêu cầu của `inline-message` | Áp | Cả ba biến thể cùng mẫu "Tên, viền màu: dùng khi …" |
| P9 | "nhãn nguyên văn" | Áp | Trỏ `EXPERIENCE.md` § An toàn chất thải nguy hại (không chép chuỗi, giữ một nguồn câu chữ) |
| P10 | "Không nút phải"; "màn thứ hai" | Áp | |
| P11 | "chân thành tĩnh" | Áp | "chân thôi cố định và nằm ở cuối nội dung" |
| P12 | B1–B4, IA, memlog chưa định nghĩa | Áp | Dòng "Viết tắt" ở đầu file; `wizard-progress` ghi "gọi tắt B1–B4" |
| P13 | "công tắc"; câu vòng tiêu điểm dài | Áp | "thiết bị chuyển mạch (switch control)"; tách hai câu |
| P14 | "ba màn đầu tiên" + gạch thứ tư | Áp | "ba màn sau:"; câu "Các component còn lại…" ra khỏi danh sách |
| P15 | Độ đục viết lẫn lộn; "trắng" | Áp | Prose ghi "độ đục `{components.…}`"; bảng tương phản "`on-accent` 92% độ đục"; "icon trắng" → `{colors.surface-card}` / `surface-card` |
| P16 | Chuỗi câu "Không logo…" | Áp | Một câu lý do ở Brand; phần cấm sang Do's |
| P17 | Tách mục dài theo trạng thái | Áp | `photo-tile`, `map-pin`, `consent-block`, `before-after` thành gạch con; "Ảnh lỗi tách khỏi lưới…", "viền trong / viền ngoài", "phần chờ người dùng chia sẻ số qua Zalo" |
| P18 | OQ2 "Kết quả quyết định"; OQ6 câu cụt | Áp | "Kết quả này quyết định…"; "Nên chấp nhận, hay rút gọn nhãn?" |
| M1 | "Ba từ định hướng" | Áp | "Ba tiêu chí định hướng" |
| M2 | "Phải: mũi tên phải" | Áp | "Bên phải: mũi tên chỉ sang phải" |
| M3 | "cao từ 52px" | Áp | Số bỏ khỏi prose (giá trị ở `minHeight`) |
| M4 | "mũi tên mở" | Áp | "mũi tên gập mở" |
| M5 | "chọn được" | Áp | "bôi chọn được để sao chép" |
| M6 | Ghi chú lịch sử "thay câu cũ …" | Áp một phần | Bỏ "thay câu cũ"; giữ chuỗi "chỉ ở nút chính và liên kết" dưới dạng "mở rộng so với quyết định ban đầu …", vì điểm kiểm 2 buộc giữ mọi chuỗi trong ngoặc kép |

## Kết quả 6 điểm kiểm

| # | Điểm kiểm | Kết quả |
| --- | --- | --- |
| 1 | YAML parse được, mọi khóa/giá trị giống bản cũ (bỏ qua comment, `updated`) | Đạt — dict giống hệt |
| 2 | Hex, tỷ lệ "N.NN:1", chuỗi ngoặc kép cũ còn đủ | Đạt — 17 hex, 5 tỷ lệ, 65 chuỗi; thiếu 0. Đã khôi phục "Key screen cần dựng trên Figma" (trong Sổ giả định A1) và "chỉ ở nút chính và liên kết" |
| 3 | Link cũ còn; link tương đối trỏ tới file có thật | Đạt — 18/18 URL còn; `EXPERIENCE.md`, 2 file `wireframes/`, `mockups/directions-mini-app.html` tồn tại |
| 4 | Mọi `{path.to.token}` resolve | Đạt — 50 tham chiếu, 0 lỗi |
| 5 | Thứ tự section | Đạt — Brand & Style > Colors > Typography > Layout & Spacing > Elevation & Depth > Shapes > Components > Do's and Don'ts > Open Questions |
| 6 | Mọi câu Open Questions cũ còn | Đạt — 6/6; tiêu đề, mã, chuỗi và 22 ý kiểm tay còn đủ; cả 6 ô Câu hỏi kết thúc "?" |

## Số từ

| Phần | Trước | Sau | Chênh |
| --- | --- | --- | --- |
| (đầu file) | 193 | 279 | +86 |
| Brand & Style | 336 | 265 | -71 |
| Colors | 1136 | 1073 | -63 |
| Typography | 524 | 546 | +22 |
| Layout & Spacing | 247 | 265 | +18 |
| Elevation & Depth | 93 | 91 | -2 |
| Shapes | 133 | 133 | 0 |
| Components | 2413 | 2281 | -132 |
| Do's and Don'ts | 421 | 347 | -74 |
| Open Questions | 312 | 824 | +512 |
| **Cả file** (kể frontmatter) | 6848 | 7144 | +296 |

Tăng ròng vì các phần bắt buộc thêm: Sổ giả định (10 dòng, gồm danh sách key screen chờ duyệt), câu hỏi kết thúc "?" cho từng dòng Open Questions, dòng Viết tắt, bảng reflow. Ước tính −18–22% của review structure giả định bỏ cả tên token khỏi prose; chỉ thị lần này giữ tên token, nên phần cắt ở Components nhỏ hơn.

## Ghi chú cho chủ dự án (chưa sửa)

- Open Questions 4 ghi "frame B4 trên Figma chưa vẽ", nhưng memlog (event "Figma sửa nhỏ") ghi B4 đã thêm 2 ảnh nhỏ và 1 bản đồ nhỏ đặt tuyệt đối, `list-row` chưa có slot. Giữ nguyên câu cũ; cần xác nhận câu hỏi còn đúng không.
- Sổ giả định A8–A10 (vòng tiêu điểm, phụ đề nút Gửi phản ánh, không dùng Quốc huy) chưa có đường xác nhận trong spine.
