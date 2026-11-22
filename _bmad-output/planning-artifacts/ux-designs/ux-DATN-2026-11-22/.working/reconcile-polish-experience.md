---
topic: Đối chiếu biên tập EXPERIENCE.md theo review structure và prose
updated: 2026-11-23
input: .working/review-structure-experience.md, .working/review-prose-experience.md
backup: .working/EXPERIENCE.before-polish.md
check: python3 .working/check-polish-experience.py <W> (đọc .working/assumption_anchors.txt)
---

# Đối chiếu biên tập EXPERIENCE.md

Số từ: 15.366 trước, 16.819 sau (+1.453, +9,5%). Phần trùng lặp giảm: Voice and Tone 2.399 → 558, State Patterns 2.401 → 1.932, Key Flows 2.180 → 1.813, IA 1.191 → 908, Responsive 698 → 332, Accessibility 839 → 690. Tổng vẫn tăng vì có các phần mới theo chỉ thị: Copy Deck 3.228 từ (cột Loại nguồn và Nguồn cho từng dòng, thêm bảng Nhãn nút và Nhãn đọc để mọi chuỗi trong ngoặc của bản cũ có một nguồn), bảng Tham chiếu hình 37 dòng, Tóm tắt nhanh, định nghĩa thuật ngữ, cột "Chặn mục nào" và danh sách Nguồn ở Open Questions, cùng 111 id chuỗi.

Tổng: 50 khuyến nghị (24 structure, 26 prose). Áp 47 (gồm 3 PRESERVE), áp một phần 2, không áp 1.

## Structure

| # | Khuyến nghị | Kết quả | Ghi chú |
| --- | --- | --- | --- |
| S1 | Tách chuỗi khỏi Voice and Tone thành mục Copy Deck | Áp | Copy Deck đặt giữa Responsive và Open Questions (thứ tự chỉ thị). Bảng "Giải thích xin quyền" tách hai: chuỗi → Copy Deck (`perm.*`), hành vi → Interaction Primitives, Xin quyền Zalo |
| S2 | Chuỗi lặp ở nhiều mục: ngoài Copy Deck chỉ dùng id hoặc tên ngắn | Áp | 111 id, mọi id dùng đều được định nghĩa. Bảng Do/Don't (PRESERVE) và danh sách Lệch so với hình vẫn giữ ví dụ trong ngoặc vì đó là ví dụ giọng và mô tả lệch, không phải nơi dùng chuỗi |
| S3 | Gộp § Quyền riêng tư và § Offline vào mục bắt buộc | Áp | Đồng ý → `consent-block` + State 2a/2b; "Người dân chỉ thấy phản ánh của mình" → Foundation (Phạm vi dữ liệu); bản nháp → Interaction Primitives, Luồng gửi khi mất mạng; ảnh hết hạn → State B4 `UPLOAD_EXPIRED` |
| S4 | § An toàn chất thải nguy hại → Component, dạng bảng | Áp | Bảng Chỗ / Điều kiện hiện / Hiện gì dưới `safety-note`; giữ đủ các điều "không hiện", "không bao giờ hiện" |
| S5 | Rút gọn phần mở đầu H1 | Áp | Còn hai khối Phạm vi và Spine thắng hình; tham chiếu thành bảng. Ghi chú Inter vào danh sách Lệch (là lệch giữa hình và app); hướng B vào dòng Mock |
| S6 | Gộp ba khối "Hình:" thành một bảng | Áp | Bảng Tham chiếu hình; giữ và gộp hai danh sách "Chưa có khung cho" |
| S7 | Dời "Lệch so với hình" lên đầu | Áp | Ngay sau bảng tham chiếu |
| S8 | Rút gọn bảng State | Áp | Thêm Quy tắc chung cho danh sách và Chi tiết; bỏ 11 dòng lặp (đang tải, lỗi, rỗng của Thông báo, Phản ánh của tôi, Chi tiết, Hồ sơ, B1, Gửi đánh giá, B3 mất mạng) sau khi đưa số dòng `skeleton` và chuỗi rỗng vào quy tắc chung; giữ mọi dòng đặc thù |
| S9 | Accessibility chỉ giữ chuẩn, quy tắc chung, bảng role live | Áp | Nhãn đọc → Copy Deck (bảng Nhãn đọc); ngữ nghĩa, thứ tự đọc B1, cuộn khi bàn phím mở → component; bảng Mức đọc theo sự kiện giữ |
| S10 | Bỏ dòng Đà Nẵng, gộp hướng A/C/D, bỏ mục "Bị loại" trùng Do/Don't | Áp một phần | Dòng Đà Nẵng bỏ, nhưng quyết định "không lấy xanh dương chủ đạo, logo, biểu trưng" (memlog) và link gộp vào dòng Zalo, vì nội dung bất khả xâm phạm và điểm kiểm 2. Hướng A/C/D → dòng Mock. "Bị loại" chỉ giữ mục chưa có ở Do/Don't; "GPS", "ranh giới" chuyển vào Voice, Thuật ngữ |
| S11 | Responsive: link 320 lên tham chiếu; dòng kiến trúc sang Open Questions hoặc mục dùng | Áp một phần | Link 320 → bảng tham chiếu. Dòng kiến trúc (S6, S8, S10, M14, gói app, nguồn số điện thoại, PNG, không thông báo đẩy, light mode) chuyển tới mục dùng, không tạo câu Open Questions mới vì bản cũ không hỏi các câu đó; thêm một dòng chỉ chỗ ở Responsive |
| S12 | Open Questions thành bảng 4 cột, gộp câu trùng | Áp | Gộp 1-3, 6+16, 13+14. #10 thành dòng `[ASSUMPTION]` đầu Copy Deck, vẫn giữ một dòng ngắn trong bảng để đủ số cũ. #17 giữ; dòng Vị trí ở Xin quyền Zalo trỏ tới. Ngữ cảnh đứng trước câu hỏi trong ô; nguồn chuyển xuống danh sách Nguồn để bảng giữ đúng 4 cột |
| S13 | Bỏ cột link Figma ở bảng IA | Áp | Cột Frame ghi mã ngắn (F01…) |
| S14 | Nhánh lỗi Key Flows trỏ tới State | Áp | Giữ phần riêng của hành trình (EXIF ở UJ-1, đổi số bị từ chối ở 1e, 90 ngày ở 1d, đính chính ở UJ-9). `ALREADY_EXISTS` (chỉ có ở 1c) chuyển vào `rating` |
| S15 | Bỏ dòng link Figma ở từng hành trình | Áp | Thay bằng dòng "Frame:" mã ngắn, theo chỉ thị |
| S16 | Gộp ba bảng chuỗi thành một bảng có cột Loại nguồn | Áp | Ngoài ba loại chỉ thị (nguyên văn PRD, diễn đạt lại, chờ duyệt `[ASSUMPTION]`) thêm ba loại có thật ở bản cũ: chốt (chủ dự án duyệt 23/11), spine (nhãn nút, nhãn đọc, câu trạng thái ngắn bản cũ không gắn nhãn), backend (câu thông báo backend dựng). Định nghĩa ở đầu Copy Deck |
| S17 | Đưa Key Flows lên trước, Voice xuống sau State, Open Questions lên đầu | Không áp | Ngoại lệ của chỉ thị: giữ thứ tự 12 mục bắt buộc. Thay bằng đoạn Tóm tắt nhanh 3 dòng sau bảng tham chiếu; Open Questions có cột "Chặn mục nào" |
| S18 | Thống nhất ngôn ngữ tên mục | Áp | Hai mục tiếng Việt phát minh đã gộp. "Tham chiếu hình", "Tóm tắt nhanh" là phần mở đầu; "Copy Deck" theo chỉ thị |
| S19 | Bỏ nguồn lặp trong thân văn | Áp | Foundation thêm quy ước viết tắt nguồn (FR, NFR, § → `prd.md`; Story → `epics.md`; AD, S, M, R → `ARCHITECTURE-SPINE.md`); thân văn bỏ tiền tố tệp lặp |
| S20 | Ô bảng Component dài → gạch đầu dòng theo schema | Áp | 0 ô > 40 từ. Khối "Chi tiết theo component" theo thứ tự Hành vi · Trạng thái · Đọc · Ràng buộc |
| S21 | Sổ giả định hoặc cột trạng thái trong bảng chuỗi | Áp | Theo phương án cột: Loại nguồn trong Copy Deck. Giả định không phải chuỗi giữ tại chỗ, một dạng `[ASSUMPTION]` |
| S22 | PRESERVE Foundation, phần dẫn Key Flows | Giữ | Foundation dài hơn vì nhận quy tắc phạm vi dữ liệu, gói app, thông báo, thuật ngữ theo chỉ thị |
| S23 | PRESERVE Do/Don't | Giữ | Nguyên bảng |
| S24 | PRESERVE Phân vai nút, Chi tiết theo trạng thái | Giữ | Phân vai bỏ ngoặc nhãn (nhãn ở Copy Deck); Chi tiết theo trạng thái đổi cột đầu sang enum (prose P14) |

## Prose

| # | Khuyến nghị | Kết quả | Ghi chú |
| --- | --- | --- | --- |
| P1 | "chủ dự án" cho người duyệt, "Người dân" cho người dùng cuối | Áp | Còn một "người dùng cuối" trong định nghĩa |
| P2 | "bản nháp" chỉ dữ liệu lưu máy; "câu chờ duyệt" cho chữ chưa duyệt | Áp | "thay nháp" → "thay câu trong wireframe" |
| P3 | "đội dự án" thay "Nhóm" khi chỉ đội | Áp | Mức chuẩn, Open Questions 6, 13-14 |
| P4 | Chọn "backend" xuyên suốt | Áp | 0 "server" |
| P5 | Định nghĩa "nhãn đọc" | Áp | Foundation, Thuật ngữ của spine |
| P6 | Định nghĩa "vùng live"; đổi "Thông báo động" | Áp | Định nghĩa ở Foundation; bảng đổi tên "Mức đọc theo sự kiện" |
| P7 | Bỏ "hàng dưới", "bảng trên", "bảng dưới" | Áp | Thay bằng tên trạng thái, tên bảng, tên khối |
| P8 | Sửa câu cụt "nghe lý do và tiêu điểm tới" | Áp | |
| P9 | "Ghim hiện tại tọa độ GPS" | Áp | "Ghim hiện ở tọa độ GPS" |
| P10 | "riêng hình" | Áp | "chữ và icon có hình dạng riêng" |
| P11 | "tùy chọn, không bắt buộc" | Áp | "kéo ghim (không bắt buộc)" |
| P12 | Nhánh 1a-1d đã duyệt, 1e chưa | Áp | |
| P13 | Một dạng `[ASSUMPTION]` | Áp | Hai dạng có lý do đổi thành `[ASSUMPTION]` + câu lý do liền kề |
| P14 | Văn spec dùng nhãn Việt kèm enum lần đầu | Áp | Bảng Chi tiết theo trạng thái: enum ở cột đầu, nhãn ở cột Chip; Open Questions 1-3, 4 ghi nhãn kèm enum |
| P15 | Câu thiếu chủ ngữ "Đã chạy trên iPhone 13" | Áp | "Mini App bản Development đã chạy…" |
| P16 | Định nghĩa S6, S8, S10 ở lần dùng đầu | Áp | S6 ở Foundation, S8 ở Luồng gửi khi mất mạng, S10 ở Đặt và dời ghim |
| P17 | Gộp câu 320px | Áp | Một câu ba bản 320px ở Responsive; bỏ câu lặp |
| P18 | Khối nguy hại không tự nhận cả khối là nguyên văn | Áp | |
| P19 | Câu token hết hạn ở 2b | Áp | Viết lại thành quan hệ nguyên nhân ở nhánh lỗi 1a |
| P20 | Mỗi câu Open Questions kết thúc bằng "?" | Áp | |
| P21 | Q8 "đúng câu" | Áp | "đúng là điều Story 2.1 đã nêu ở mục "Cần chốt", điểm 5"; tách hai câu |
| P22 | Q13 "không có trong nguồn; …" | Áp | "không có trong tài liệu gốc; phát sinh từ…" |
| P23 | "Mười ba màn" | Áp | "13 màn, đánh số 1-12 (màn 2 tách thành 2a, 2b)" |
| P24 | Câu nhãn tab lặp 5 lần | Áp | Một lần ở `tab.labels`, một dòng ở Lệch so với hình |
| P25 | "chạm" thay "bấm" | Áp | Giữ "bấm" trong chuỗi giao diện `call.fallback` vì chuỗi bất khả xâm phạm |
| P26 | "tình trạng đã đồng ý" | Áp | "việc đã đồng ý" |

## Kết quả 6 điểm kiểm

Chạy `python3 .working/check-polish-experience.py <W>`; mọi điểm ĐẠT.

| # | Điểm kiểm | Kết quả |
| --- | --- | --- |
| 1 | Chuỗi trong ngoặc của bản cũ còn trong bản mới | ĐẠT. 236 chuỗi; 229 còn nguyên trong ngoặc; 7 là dạng rút gọn ở bản cũ ("Bản đồ chưa tải được", "Bản đồ không hiển thị được...", "Cần ít nhất 1 ảnh...", "Không có kết nối mạng...", "Vị trí lấy từ: ...", "nằm ngoài", "Đã trả lời") nay nằm trong chuỗi đầy đủ ở Copy Deck; mất 0. Bản cũ không có ngoặc “…” |
| 2 | Link bản cũ còn; link tương đối trỏ tới file có thật | ĐẠT. 39 link cũ (33 Figma, Dịch vụ công, Đà Nẵng, `DESIGN.md` và 3 file hình), mất 0; 4 link tương đối đều tồn tại. Thêm 1 link: F31 Xem ảnh (node 22:1527, từ `.working/figma-screens-theo-doi.json`) |
| 3 | Token `{…}` resolve theo frontmatter `DESIGN.md` | ĐẠT. 11 token, 0 lỗi. `line`, `ink-secondary` ở bản cũ viết thành `{colors.line}`, `{colors.ink-secondary}` |
| 4 | Component EXPERIENCE ↔ `DESIGN.md` `components` | ĐẠT. 27/27 hai chiều; bảng Component Patterns nêu đủ 27. Token kebab không phải component (aria-*, `arrow-left`, `scroll-padding-bottom`) được loại khỏi phép so |
| 5 | Số `[ASSUMPTION]` | ĐẠT. Bản cũ 34 nhãn = 28 giả định thật sau gộp trùng (phụ đề nút hero 2 lần, "Chưa có ảnh sau xử lý." 3 lần, không lưu bản nháp khi thoát 2 lần, nhánh 1e 2 lần, Open Questions 10 nhắc lại nhãn của bảng câu chữ). Bản mới 81 nhãn, vì nhãn chung của ba bảng chuỗi nay gắn từng dòng. Cả 28 giả định đều còn nhãn trên cùng dòng (`.working/assumption_anchors.txt`) |
| 6 | Câu Open Questions cũ có mặt | ĐẠT. Cột # có đủ 1-17 (gộp: 1-3; 6, 16; 13, 14); mọi ô Câu hỏi kết thúc bằng "?" |

Kiểm thêm: thứ tự 12 mục bắt buộc đúng; frontmatter không đổi (`updated` đã là 2026-11-23); mọi bảng đúng số cột; mọi code span, mã FR/NFR/AD/S/M/Story và số đo của bản cũ còn, trừ hai dạng `[ASSUMPTION: …]` đã thống nhất.
