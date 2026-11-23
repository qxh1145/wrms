# Reconcile polish phần Mobile (lượt chốt 23/11)

Áp `review-structure-mobile.md` và `review-prose-mobile.md` vào khối Mobile của `DESIGN.md` và `EXPERIENCE.md`. Bản trước polish: `.working/DESIGN.before-polish-mobile.md`, `.working/EXPERIENCE.before-polish-mobile.md` (đã gồm bước 1: link mock, A45–A49, MB23 giải quyết). Gác bằng `.working/check-polish-mobile.py` (24/24 đạt).

Nguyên tắc: không đổi Mini App, Web, frontmatter (byte giống); không mất chuỗi, id Copy Deck, trích dẫn, hex, tỷ lệ, hàng bảng tỷ lệ, token, link, bước Key Flows, `[ASSUMPTION]`, dòng MB, dòng A. Khuyến nghị nào chạm các thứ đó thì bỏ.

## Tổng

| Nhóm | Khuyến nghị | Áp | Áp một phần | Giữ nguyên (PRESERVE) | Không áp |
| --- | --- | --- | --- | --- | --- |
| DESIGN structure (DS) | 21 | 18 | 2 | 0 | 1 |
| DESIGN prose (DP) | 30 | 29 | 0 | 0 | 1 |
| EXPERIENCE structure (ES) | 21 | 13 | 0 | 3 | 5 |
| EXPERIENCE prose (EP) | 30 | 29 | 0 | 0 | 1 |
| **Cộng** | **102** | **89** | **2** | **3** | **8** |

Thêm một trong bốn lỗi nhỏ của DESIGN ("Cao 80" thành "Cao 80dp"); sáu lỗi nhỏ chưa liệt kê của EXPERIENCE không mở rộng.

Số từ phần Mobile (sau bước 1 → sau polish): `DESIGN.md` 8.471 → 8.691 (+220), `EXPERIENCE.md` 26.126 → 26.273 (+147); cộng 34.597 → 34.964 (+367, +1,1%). Không tính dấu `|` của bảng: +116 và +77. Phần tăng đến từ bảng hóa (`TextTheme`, ràng buộc C-n, bảng tỷ lệ mặc định M3, ba bảng Sổ giả định) và chú giải thêm (quy ước ô `ColorScheme`, ba giá trị lạ của cột "Chặn build?", thuật ngữ W-n, F-n, báo nguy hại, mất sóng). Review dự kiến giảm ròng ~0,5–1%; lượt này ưu tiên tra cứu hơn số từ.

## Quyết định từng dòng không áp hoặc áp một phần

| Mã | Quyết định | Lý do |
| --- | --- | --- |
| DS-4 | Áp một phần | Dời "Dùng lại từ Mini App" lên đầu tiểu mục; không thêm chỉ mục 14 component (đã có ở `mobile-contract.md` và frontmatter; thêm lớp phải đồng bộ) |
| DS-12 | Không áp | Gạch `- **Mobile**:` giữ một dòng như gạch Web ngay trên; check-mobile-design.py phân loại khối Mobile theo dòng này |
| DS-17 | Áp một phần | Tách biến thể `mobile-pending-evidence` thành gạch con, không thành bảng (giữ nhịp "Giống `inline-message`…" và câu dài có id) |
| DP-4 | Không áp | Câu nằm trong hàng bảng tỷ lệ; hàng bảng tỷ lệ phải giữ nguyên chữ (bất biến của polish, như lượt Web) |
| ES-5 | Không áp | Câu 409 "tải lại ra Tạm dừng thì hiện dải đỏ" là quy tắc an toàn; giữ ở từng component để người dựng một component không bỏ sót |
| ES-6 | Không áp | Dời `[ASSUMPTION]` (A39) và gộp quy tắc xin quyền: lợi ít (~20 từ), rủi ro lệch neo |
| ES-8 | Không áp | Bullet Tiêu điểm là mục tra theo chủ đề; gộp vào bảng Thông báo động làm mất chỗ tra |
| ES-11 | Không áp | Ô State Patterns đã ngắn, có `[ASSUMPTION]` (A29) riêng |
| ES-15 | Giữ nguyên | Lời dẫn Copy Deck có chuỗi trích ("!", "…"); người chỉ mở Copy Deck cần nhắc nhanh (review tự nêu đánh đổi) |
| ES-19, ES-20, ES-21 | Giữ nguyên | PRESERVE theo review |
| EP-11 | Không áp | Thẻ `[ASSUMPTION]` (A41) áp cho `dio` và `flutter_riverpod` theo dòng A41; câu hiện tại không sai, sửa có thể đổi phạm vi giả định |

## Đã áp (tóm tắt theo chỗ)

- `DESIGN.md` § Components, Mobile — Material 3 theme: đoạn mở rút; "Dùng lại từ Mini App" lên đầu (DS-4); `ColorScheme` có chú giải phẩy và gạch chéo (DS-7, DP-8); `TextTheme` thành bảng (DS-3, DP-10); danh sách Ghi đè chỉ còn widget, bỏ gạch `Card` (DS-1), khóa gộp vào `FilledButton` (DS-5), bỏ câu đỏ lặp ở `Badge` (DS-6); Tiêu điểm bàn phím thành khối riêng (DS-2); khối Quy tắc chung (vùng chạm, Icon, Trợ năng; DP-14); DP-9, DP-11, DP-12, DP-13, DP-15, DP-16.
- `DESIGN.md` § Colors, Typography, Layout, Shapes, Khung màn: gạch **Đỏ** riêng (DS-6); bảng tỷ lệ mặc định M3 tách bảng con, hàng giữ nguyên chữ (DS-8); DS-9, DS-10 (**Đơn vị.**, gạch **Hướng màn**), DS-11; DP-1, DP-2, DP-3, DP-5, DP-6, DP-7, DP-17, DP-18, DP-19.
- `DESIGN.md` § Components, Mobile — Nhiệm vụ, Hiện trường: gạch **Đầu danh sách Cần xử lý** riêng, `Wrap` và `chevron-right` trước trạng thái (DS-13); sáu khối Chi tiết thành gạch con (DS-14); hàng ảnh và hàng nút camera tả một lần, đoạn nút chụp trước "Hình:" (DS-15, DP-30); `mobile-evidence-review` bốn gạch con (DS-16); DP-20 đến DP-27.
- `DESIGN.md` § Do's and Don'ts, Open Questions: bỏ ngoặc lặp (DS-18); MB9, MB10, MB23 thành gạch, "Còn mở tới khi dựng Figma" thành dòng riêng (DS-19, DP-29); Sổ giả định chia ba bảng A20–A33, A34–A44, A45–A49 (DS-20); cột "Xác nhận ở" của A20–A28 ghi rõ đã hay chưa minh họa ở mock (DS-21); DP-28.
- `EXPERIENCE.md` Foundation: Thuật ngữ lên đầu (ES-1); ràng buộc C-1 đến C-13 thành bảng (ES-2); Sổ giả định A20 đến A49 (ES-18); EP-2, EP-3, EP-4, EP-6, EP-9, EP-10, EP-27.
- `EXPERIENCE.md` Component Patterns: khối `#### mobile-tab-bar` mới, hàng bảng còn mục lục; "Dùng lại từ Mini App" thành danh sách dưới bảng (ES-3); sáu khối Chi tiết thành gạch con (ES-4); câu bấm gửi báo nguy hại thành con trỏ (ES-7); `mobile-hazard-band` trỏ Interaction Primitives (ES-12); EP-1, EP-14, EP-16 đến EP-22.
- `EXPERIENCE.md` các mục khác: IA lời dẫn hình rút (ES-13); Accessibility thứ tự đọc Mobile-6 trỏ `mobile-detail-section` (ES-9); bỏ câu lặp ở Thông báo đẩy (ES-10); Key Flows Quy ước thành ba gạch (ES-14); MB3 dời hệ quả sang cột Câu hỏi (ES-16); lời dẫn Open Questions giải nghĩa "Gán kênh", "Setting", `mobile.update.body` (ES-17, EP-29); EP-5, EP-7, EP-8, EP-12, EP-13, EP-15, EP-23 đến EP-26, EP-28, EP-30.

## Cập nhật check

- `check-mobile-design.py`: bỏ tên tệp `mobile-*.html` khi đếm component; Sổ giả định tới A49 (`LEDGER_END`).
- `check-mobile-experience.py`: hàng `| M-` ở Tham chiếu hình tính là khối Mobile; bỏ tên tệp mock khi đếm component.
- `check-polish-mobile.py` (mới): 24 bất biến, so với bản trước polish.
