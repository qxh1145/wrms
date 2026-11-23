# Review structure — phần Mobile của DESIGN.md và EXPERIENCE.md

Lens `structure` của `bmad-review` (lượt chốt 23/11), chạy trên các khối `### Mobile…`, gạch `- **Mobile**:` ở Tham chiếu hình của `DESIGN.md`, đoạn `**Mobile.**`, các hàng `| M-` ở Tham chiếu hình và ba gạch Mobile ở Tóm tắt nhanh của `EXPERIENCE.md`. Nội dung xét lấy từ bản sau bước 1 (`.working/*.before-polish-mobile.md`). Người đọc: con người (designer, developer Flutter). Kiểu chữ: Microsoft Writing Style Guide, áp cho tiếng Việt theo giọng sẵn có. Số từ: `DESIGN.md` Mobile 8.471, `EXPERIENCE.md` Mobile 26.126. Mã dòng (DS-n, ES-n) dùng ở `reconcile-polish-mobile.md`.

## DESIGN.md

**Mục đích và người đọc.** Phần Mobile giúp designer và developer dựng app Flutter cho Cán bộ phòng ban: app trông ra sao, dùng token nào, ghi đè mặc định Material 3 ở đâu, 14 component `mobile-*` khác Mini App chỗ nào. **Mô hình: Reference/Database** (tra ngẫu nhiên, khuôn đồng nhất); đoạn mở § Brand & Style theo Explanation. Vấn đề chính là khó tra cứu, không phải thừa chữ.

| Mã | Pass | Original Text | Revised Text | Changes |
| --- | --- | --- | --- | --- |
| DS-1 | structure | Material 3 theme, danh sách **Ghi đè bắt buộc** (~600 từ, 14 gạch) lẫn 4 mục không phải ghi đè: gạch `Card`; câu "Giữ `materialTapTargetSize: padded`…" cuối gạch `ProgressIndicator`; gạch Icon; gạch "Trợ năng nhìn thấy được…" | **MOVE** câu vùng chạm, gạch Icon, gạch Trợ năng sang khối **Quy tắc chung** sau danh sách ghi đè. **CUT** gạch `Card` (đã có ở § Elevation & Depth, Mobile và Do's) | Danh sách hứa các widget cần đặt trong `ThemeData` (−9 từ) |
| DS-2 | structure | Bảng "Widget / Khi có tiêu điểm" lồng trong gạch **Tiêu điểm bàn phím.** | **MOVE** thành khối riêng ngang hàng **`TextTheme`.** | Bảng lồng trong gạch dễ vỡ thụt lề, bị chôn giữa 14 gạch (0 từ) |
| DS-3 | structure | Đoạn **`TextTheme`.** (~110 từ, chuỗi "←") | **CONDENSE** thành bảng "Kiểu M3 / Token spine / Ghi chú" | Cùng khuôn với bảng `ColorScheme` (~+8 từ) |
| DS-4 | structure | Đoạn mở Material 3 theme và đoạn **Dùng lại từ Mini App, cùng tên** ở cuối tiểu mục | **MOVE** "Dùng lại từ Mini App" lên sau đoạn mở. **QUESTION**: thêm chỉ mục 14 component `mobile-*` | Người đọc cần biết trước component nào giữ nguyên (0 từ; chỉ mục ~+25) |
| DS-5 | structure | Gạch "Khi khóa: nền `{colors.line}`…" ở **Nút trên Mobile** và câu Khóa ở gạch `FilledButton` | **MERGE** vào gạch `FilledButton` | Cùng giá trị ghi hai lần trong một tiểu mục (−10 từ) |
| DS-6 | structure | § Colors, Mobile: quy tắc "Đỏ trên Mobile chỉ dành cho…" nằm trong gạch **Nút báo nguy hại**; gạch `Badge` có "Đỏ chỉ dành cho nguy hại và lỗi." | **MOVE** thành gạch **Đỏ** riêng; **CUT** câu lặp ở `Badge` | Hai phiên bản của một quy tắc (−7 từ) |
| DS-7 | structure | Bảng `ColorScheme`, ô nhiều vai trò ("`surface`, `surfaceContainer` / `onSurface` / …") | **QUESTION**: thêm câu chú giải phẩy và gạch chéo | Quy ước chưa được nói ra (~+25 từ) |
| DS-8 | structure | Bảng **Tỷ lệ tương phản thêm cho Mobile**: năm hàng "Mặc định M3, …" lẫn với cặp dùng thật | **MOVE** năm hàng xuống bảng con có câu dẫn | Phân biệt cặp dùng và cặp bị thay (0 từ) |
| DS-9 | structure | § Typography, Mobile: "Bố cục chịu được cỡ chữ hệ thống 200% (C-10): dòng Nhiệm vụ xuống hàng…" | **CONDENSE**: trỏ sang bảng Reflow | Bốn ví dụ trùng bốn hàng của bảng Reflow (−20 từ) |
| DS-10 | structure | § Layout & Spacing, Mobile: câu "Số đo ở frontmatter ghi bằng px…" ở cuối đoạn mở | **MOVE** lên đầu thành **Đơn vị.**; tách xoay ngang (A36) thành gạch **Hướng màn** | Theo khuôn của § Typography, Mobile (0 từ) |
| DS-11 | structure | Gạch **Thao tác chính ở đáy**: "đủ chỗ thì một hàng chia đôi; không đủ … nút chính dưới cùng" | **CUT**, thay bằng "(bảng Reflow bên dưới)" | Lặp hàng `mobile-action-bar` của bảng Reflow (−15 từ) |
| DS-12 | structure | Gạch `- **Mobile**:` ở Tham chiếu hình (158 từ) | **CONDENSE** thành danh sách con bốn mock | Dễ dò mock theo component (~−10 từ) |
| DS-13 | structure | `mobile-task-row`: đoạn "Đầu danh sách ở Cần xử lý…" (A46) nằm trong định nghĩa dòng; đoạn trạng thái nhắc dòng 4 trước đoạn dàn dòng 4 | **MOVE** đầu danh sách thành gạch riêng; đưa `Wrap`, `chevron-right` lên trước trạng thái | Bố cục Mobile-4 trốn trong định nghĩa component (0 từ) |
| DS-14 | structure | Chi tiết Nhiệm vụ, mục 5 "Sáu khối…" (~180 từ) | **CONDENSE** thành gạch con theo khối | Dev dựng khối Vị trí phải lọc qua khối khác (0 từ) |
| DS-15 | structure | Camera, mục 3: hàng nút tả hai lần ("cạnh nó" và "chia ba phần"); đoạn "Nút chụp tròn…" sau dòng "Hình:" | **MERGE** thành một câu cho hàng ảnh, một câu cho hàng nút; **MOVE** đoạn nút chụp lên trước "Hình:" | Hai cách tả khác chữ (~−30 từ) |
| DS-16 | structure | `mobile-evidence-review` (~250 từ một gạch) | **CONDENSE** thành gạch con: Bố cục chung; Mobile-9; Mobile-10; Trạng thái | Thứ tự đang nhảy (0 từ) |
| DS-17 | structure | `mobile-pending-evidence` (~230 từ, 4–5 biến thể) | **CONDENSE** biến thể thành bảng | Dữ liệu cùng khuôn (~−25 từ) |
| DS-18 | structure | § Do's and Don'ts, Mobile; ngoặc "(nút gửi ở Mobile-10 là `button-primary`, không phải nút này)" | **PRESERVE** bảng; **CUT** ngoặc (lần thứ ba) | (−10 từ) |
| DS-19 | structure | Đoạn "Đã giải quyết 23/11…" có câu "Còn mở tới khi dựng Figma…" ở cuối | **CONDENSE** thành ba gạch MB9, MB10, MB23; tách "Còn mở" thành dòng riêng | Việc còn mở nằm trong đoạn "đã giải quyết" (0 từ) |
| DS-20 | structure | **Sổ giả định Mobile**, một bảng 30 hàng | **CONDENSE**: chia ba bảng con theo ba nhóm của câu dẫn, giữ mọi hàng | Lọc được năm dòng "chốt khi dựng Figma" (~+10 từ) |
| DS-21 | structure | Cột "Xác nhận ở" của A20–A28 ghi "Câu MB23" khi MB23 đã giải quyết | **QUESTION**: ghi rõ dòng nào đã minh họa bằng mock, dòng nào chưa | Tín hiệu lệch trong cùng mục (~+20 từ) |

**Tóm tắt.** 21 khuyến nghị: MOVE 7, CONDENSE 8, MERGE 2, CUT 1, QUESTION 2, PRESERVE 1 (vài dòng ghép hai thẻ). Cắt khoảng 135 từ, thêm khoảng 90, giảm ròng khoảng 45 từ (~0,5% của 8.471). Không có mục tiêu độ dài. Đánh đổi: bảng hóa `TextTheme` và khối chờ gửi mất nhịp văn xuôi "Giống X…"; bỏ gạch `Card` khỏi danh sách ghi đè thì người chỉ đọc mục theme không thấy, nhưng § Elevation và Do's vẫn giữ.

## EXPERIENCE.md

**Mục đích và người đọc.** Phần Mobile là nguồn hành vi duy nhất cho designer dựng Figma và developer dựng app Cán bộ phòng ban: màn, trạng thái, câu chữ, luồng, câu hỏi chặn build. Người đọc tra cứu, ít đọc liền mạch. **Mô hình:** Reference/Database cho IA, Component Patterns, State Patterns, Interaction Primitives, Copy Deck, Open Questions; Key Flows theo mô hình tuyến tính; Foundation theo định nghĩa trước khi dùng. Phần này đã theo kỷ luật "Nơi duy nhất ghi…"; trùng lặp thật còn ở 409, xin quyền, tiêu điểm TalkBack và đăng xuất khi còn nháp.

| Mã | Pass | Original Text | Revised Text | Changes |
| --- | --- | --- | --- | --- |
| ES-1 | structure | Foundation, khối **Thuật ngữ và quy ước của tiểu mục Mobile.** (~260 từ) ở cuối Foundation | **MOVE** lên đầu Foundation, sau khối "Trạng thái" | Ký hiệu C-n, MB, F-n dùng trước khi được giải nghĩa (0 từ) |
| ES-2 | structure | "Bảng tra nhanh (memlog 23/11): C-1 … · C-13 …" (~170 từ một dòng) trong gạch Hai bối cảnh dùng | **CONDENSE** (đổi hình thức): gạch riêng "Ràng buộc C-1 đến C-13" dạng bảng; sửa con trỏ ở Thuật ngữ | Bảng tra được gọi ở mọi mục (0 từ) |
| ES-3 | structure | Bảng Component: ô của `mobile-tab-bar` (~110 từ) và hàng "Dùng lại từ Mini App" (~150 từ) | **MOVE** quy tắc tab-bar xuống khối `#### mobile-tab-bar`; hàng "Dùng lại" thành danh sách dưới bảng | Bảng tự nhận là mục lục (0 từ) |
| ES-4 | structure | `mobile-detail-section`, gạch "Hiện trường: … Xác minh hiện trường: …" (~170 từ) | **CONDENSE**: mỗi khối một gạch con | Tra theo tên khối (0 từ) |
| ES-5 | structure | 409 lặp ở `mobile-action-bar`, `mobile-evidence-review`, `mobile-decline-sheet`, State Patterns và Interaction Primitives | **MERGE** về hàng 409 của State Patterns | Sửa một quy tắc ở 4–5 chỗ (~−50 từ) |
| ES-6 | structure | `mobile-permission-explainer`: "Không xin quyền lúc vừa mở app.", "không xin vị trí nền…", trạng thái vị trí gần đúng | **CONDENSE** thành con trỏ tới Interaction Primitives, Xin quyền Android; dời A39 | Trùng nơi duy nhất ghi thời điểm xin quyền (~−20 từ) |
| ES-7 | structure | `mobile-evidence-review`: "Bấm gửi báo nguy hại: app tạo nháp … (Interaction Primitives, Báo chất thải nguy hại)." | **CONDENSE** → "Bấm gửi báo nguy hại: Interaction Primitives, Báo chất thải nguy hại." | Lặp đoạn **Bấm gửi** (~−25 từ) |
| ES-8 | structure | Accessibility Floor, **Tiêu điểm.**: câu tiêu điểm sau lệnh thành công và khi khối chờ gửi biến mất | **MERGE** vào bảng Thông báo động | Hai nơi quy định đích tiêu điểm (~−40 từ) |
| ES-9 | structure | Accessibility Floor, **Thứ tự đọc**: chuỗi khối Mobile-6 | **CONDENSE** → trỏ thứ tự khối ở `mobile-detail-section` | Hai danh sách dễ lệch khi A20 đổi (~−30 từ) |
| ES-10 | structure | Interaction Primitives, Thông báo đẩy: "Thông báo đẩy có thể tắt im lặng; bù bằng …" | **CUT** | Đã ở Foundation và State Patterns (~−20 từ) |
| ES-11 | structure | State Patterns, hàng Hồ sơ đăng xuất khi còn nháp, và Interaction Primitives **Đăng xuất khi còn nháp hay phiên chụp** | **MERGE** về Interaction Primitives | Trùng ý (~−15 từ) |
| ES-12 | structure | `mobile-hazard-band`: "không theo loại thông báo đẩy vừa tới, vì FCM không bảo đảm thứ tự (Sổ giả định A44)" | **MERGE** → trỏ Interaction Primitives, Thông báo đẩy | (~−10 từ) |
| ES-13 | structure | IA, lời dẫn "Hình: Mobile-4, Mobile-6, Mobile-8 và Mobile-9 có mock …" | **CONDENSE** | Ý đã có ở bốn nơi (~−10 từ) |
| ES-14 | structure | Key Flows, Mobile — Quy ước (~200 từ, 9 câu) | **CONDENSE** (đổi hình thức) thành ba gạch: Nhân vật; Trạng thái duyệt; Cách đọc bước | Biết ngay bước nào đã chốt (~−10 từ) |
| ES-15 | structure | Copy Deck, lời dẫn "Quy tắc chung: không xưng hô, không "!" …" | **CONDENSE** → "Quy tắc giọng: Voice and Tone, Mobile." (hoặc PRESERVE) | Lặp Voice and Tone (~−25 từ) |
| ES-16 | structure | Open Questions, ô "Chặn mục nào" của MB3 (~75 từ hệ quả theo câu trả lời) | **MOVE** phần hệ quả sang ô Câu hỏi | Lệch khuôn cột (0 từ) |
| ES-17 | structure | Lời dẫn Open Questions; giá trị "Gán kênh", "Setting", "`mobile.update.body`" ở cột Chặn build? | **QUESTION**: giải nghĩa ba giá trị | Không rõ có chặn build không (+~20 từ) |
| ES-18 | structure | Foundation, Thuật ngữ: "Sổ giả định A20 đến A44: `DESIGN.md`." | **QUESTION**: sửa thành A20 đến A49 | Con trỏ sai phạm vi (0 từ) |
| ES-19 | structure | State Patterns, các hàng chỉ trỏ đi ("Theo `mobile-login`"…) | **PRESERVE** | Mục lục theo màn |
| ES-20 | structure | Ba gạch Mobile ở Tóm tắt nhanh; bảng Responsive & Platform; danh sách "Bị loại" ở Inspiration | **PRESERVE** | Tóm tắt và phản mẫu củng cố hiểu bài |
| ES-21 | structure | Khối "Trạng thái." đầu Foundation; bảng Vòng đời; bảng Kết quả gửi | **PRESERVE** | Thông tin chặn build ở đầu; lược đồ nhất quán |

**Tóm tắt.** 21 khuyến nghị: 18 hành động, 3 PRESERVE. Nếu chấp nhận hết, giảm khoảng 230–260 từ (~1% của 26.126); giá trị chính ở sáu thay đổi sắp xếp. Không có mục tiêu độ dài. Đánh đổi duy nhất: cắt lời dẫn Copy Deck làm người chỉ mở Copy Deck mất phần nhắc quy tắc giọng.
