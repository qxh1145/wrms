# Accessibility Review — WRMS Mobile (app Flutter cho Cán bộ phòng ban)

Phạm vi: các tiểu mục **Mobile** của `DESIGN.md` (frontmatter `spacing.mobile-tap-min` và 14 component `mobile-*`; Brand & Style, Colors, Typography, Layout & Spacing, Elevation, Shapes, Components Mobile — Material 3 theme / Khung màn / Nhiệm vụ / Hiện trường, Do's and Don'ts, Open Questions MB và Sổ giả định A20–A33) và `EXPERIENCE.md` (Foundation, IA, Voice and Tone, Component Patterns, State Patterns, Interaction Primitives, Accessibility Floor, Key Flows Mobile, Inspiration, Responsive & Platform, Copy Deck `mobile.*`, Open Questions MB1–MB22); `.memlog.md` từ "(event) Mở Update mode: thêm bề mặt Flutter"; `.working/flutter-m3-notes.md`, `.working/mobile-contract.md`. Component Mini App chỉ xét ở chỗ Mobile dùng lại (`snackbar`, `modal`, `photo-tile`, `wizard-footer`, `list-row`, `image-viewer`, `map-pin`).

Chuẩn: **WCAG 2.2 AA** cộng bốn điều chủ dự án đặt cho Android (TalkBack đọc mọi nút, vùng chạm 48dp, cỡ chữ hệ thống tới 200% với một ngoại lệ ở nhãn `NavigationBar`, không truyền tin chỉ bằng màu). Không bàn lại các quyết định đã chốt (light mode, Material 3 theo token, Lucide, hai kênh thông báo, ngoại lệ 130%); chỉ xét spine đã nêu đủ để dựng và kiểm hay chưa. Tỷ lệ tương phản tính lại bằng script theo công thức WCAG 2.x; lớp phủ tính bằng trộn alpha rồi làm tròn hex, như spine. Hành vi mặc định của Flutter/Material 3 nêu dưới đây là của nhánh `stable` theo hiểu biết của reviewer, **chưa đối chiếu mã nguồn trong lượt này**; mỗi chỗ dựa vào nó có ghi "kiểm trên 3.50" và được gom ở mục Cần kiểm khi dựng. Reviewer chỉ đọc spine, không sửa.

## Verdict

Ở phần nhìn, đây là phần chắc nhất trong ba bề mặt. Cả 16 cặp màu spine tự nêu đều khớp khi tính lại. Trạng thái, nhãn suy ra, chưa đọc, chip lọc đang chọn, dải đỏ và nút báo nguy hại đều có dấu hiệu ngoài màu. Mọi điều khiển có vùng chạm 48dp. Nút ẩn hẳn chứ không khóa xám. Ngoại lệ cỡ chữ gói gọn ở một chỗ, có phạm vi và có phần bù. Màn giải thích quyền đứng trước hộp hỏi của Android. Không có thao tác vuốt hay nhấn giữ. Chọn `Semantics(liveRegion: true)` thay cho `announce` là đúng với Android mới.

**Dựng được phần nhìn; chưa đủ để dựng và viết test phần TalkBack và xoay màn.** Không có lỗi critical: không việc chính nào bị chặn hẳn với TalkBack hay cỡ chữ 200%. Còn bốn nhóm vấn đề:

1. **Tên đọc gộp của dòng Nhiệm vụ** đánh rơi thông tin nhìn thấy trên dòng: sắp quá hạn, Minh chứng chờ gửi, câu Tạm dừng, Đơn vị, Mức cuối (H1).
2. **Chính sách "chỉ dùng `liveRegion`" chưa có cơ chế** cho ba loại sự kiện: sự kiện không làm đổi chữ, câu đọc bị át khi đổi màn (gồm câu ở ĐỈNH UJ-9 nhánh 1), và câu đọc lại mỗi lần tải lại. Thêm vào đó, dải đỏ có thứ tự đọc mâu thuẫn và đọc sai câu khi Nhiệm vụ đã thu hồi (H2, H3).
3. **Khóa xoay ngang** trượt 1.3.4 (AA). Đây là `[ASSUMPTION]`, không phải quyết định đã chốt (H4).
4. **Vài mặc định Material 3** mà spine để "giữ mặc định" không cho kết quả spine mong: tiêu điểm bàn phím chỉ tương phản 1.20–1.31:1, tiêu đề `AppBar` bị cắt ở 200%, huy hiệu bị cắt chữ, tooltip bù cho nhãn tab tắt sau khoảng 1.5 giây, `snackbar` có nút giữ chặn hàng đợi (M4–M7).

**Phán quyết ngoại lệ nhãn tab: đứng được như đã viết.** Ngoại lệ chỉ ở một chỗ, có phần bù, và TalkBack đọc đủ tên mục. Nhưng phần bù chưa kiểm được, và huy hiệu số không thuộc ngoại lệ mà lại bị cắt ở 200%. Chi tiết ở M7.

## Bảng tương phản Mobile (tính lại)

Ngưỡng: 4.5 cho chữ thường; 3 cho chữ lớn, thành phần giao diện và chỉ báo trạng thái (1.4.11).

| Cặp | Tỷ lệ | Kết quả |
| --- | --- | --- |
| 16 cặp ở § Colors, Mobile: dải đỏ 6.91; nút nguy hại 6.91 / 6.74; `onErrorContainer` 6.51; `accent`/`surface-selected` 4.78; tab đang chọn 5.27; `Badge`, `FilledButton` 5.40; camera, `snackbar` 16.23; `warning`/`surface-selected` 6.88; `status-in-progress` 5.58 / 5.06; viền chip sau ghi đè 3.57; nút khóa sau ghi đè 4.97; bốn mặc định M3 2.24 / 2.33 / 1.27 / 4.33; `FilledButton` khi nhấn 4.51 | khớp tới hai chữ số | Đúng như spine |
| Chip trạng thái và nhãn suy ra trên `surface-base` (dòng, đầu Mobile-6): Chờ nhận/Đã thu hồi 6.29, Đang xử lý 6.06, Chờ nghiệm thu và Minh chứng chờ gửi 5.58, Đã duyệt 6.37, Tạm dừng 6.74, Bị trả lại/Chờ xét/quá hạn 7.59, sắp quá hạn (`ink`) 16.23 | ≥ 5.58 | Đạt; spine chưa ghi |
| Cùng các chip khi dòng đang nhấn (`surface-selected`): 5.70 / 5.50 / 5.06 / 5.78 / 6.12 / 6.88; dòng 2 `ink-secondary` 5.70; chấm chưa đọc 4.78 | ≥ 4.78 | Đạt |
| Nút báo nguy hại khi nhấn: theo spine (nền `surface-selected`) / nếu giữ lớp phủ M3 (đỏ 10% trên trắng ≈ `#F6EAE9`) | 6.12 / 5.88 | Đạt |
| Trạng thái lỗi: viền `error` 2px trên `surface-card`; chữ lỗi trên `surface-base`; chữ gợi ý, chữ trợ giúp `onSurfaceVariant` trên trắng / kem | 6.91 / 6.74 / 6.44 / 6.29 | Đạt |
| Viền ô nhập có tiêu điểm (`accent` 2px) so với khi không (`border-input` 1px) | 1.48 | Màu gần như không đổi; nhận ra nhờ viền dày lên và con trỏ. Chấp nhận trên điện thoại (M5) |
| **Tiêu điểm mặc định M3:** `FilledButton` phủ `onPrimary` 10% (≈ `#BC5A35`) so với nút thường | **1.20** | **Trượt 1.4.11** (M5) |
| **`OutlinedButton`** phủ `ink` 10% trên trắng | **1.22** | **Trượt** (M5) |
| **`InkWell`** (dòng Nhiệm vụ, `list-row`): `focusColor` mặc định đen 12% trên `surface-base`; hoặc `surface-selected` nếu đặt giống lớp phủ nhấn | **1.31 / 1.10** | **Trượt** (M5) |
| Vòng tiêu điểm `accent` 2px spine định (A30) trên `surface-base` / trắng / nền `ink` của camera / dải đỏ | 5.27 / 5.40 / 3.08 / **1.28** | Đạt, trừ trên đỏ. Trên nền tối nên dùng `surface-base` (16.23), trên đỏ dùng `on-accent` (6.91) |
| Nút chụp `surface-base` trên nền `ink` / đặt thẳng trên khung ngắm sáng (trời, tường trắng ≈ `#F5F5F5`) | 16.23 / **1.06** | **Trượt 1.4.11** nếu khung ngắm chạy dưới nút (M10) |
| Chip lọc: nền chưa chọn (trắng) và nền đang chọn so với `surface-base` | 1.02 / 1.10 | Không phải ngưỡng: viền `border-input` 3.57, viền `accent` 5.27 và dấu tích mang trạng thái. Đạt |
| Nền nút khóa `line` trên `surface-base` | 1.27 | Điều khiển khóa được miễn; chữ 4.97 và dòng lý do mang trạng thái |
| Sheet, hộp thoại (trắng) trên lớp phủ `ink` 40% (≈ `#A9A29B`) | 2.52 | Khung chứa, không phải điều khiển. Đạt |

## Findings

### Critical

Không có.

### High

- **[high] H1. Tên đọc gộp của `mobile-task-row` đánh rơi thông tin nhìn thấy trên dòng.**
  *WCAG:* 1.3.1 Info and Relationships, 4.1.2 Name, Role, Value; 1.3.2 (thứ tự).
  *Vị trí:* `EXPERIENCE.md` § Copy Deck, Mobile, bảng Nhãn đọc Mobile (`mobile.sr.task-row`, dòng 2374); § Component Patterns `mobile-task-row`, mục Đọc (dòng 773: "cả dòng là một nút gộp nghĩa… nhãn đọc `mobile.sr.task-row`"); `DESIGN.md` § Components, Mobile — Nhiệm vụ (bốn dòng, dòng 1459–1465; nhãn suy ra, dòng 1482–1486).
  *Hỏng:* Dòng có custom label thì TalkBack chỉ đọc đúng mẫu `"{Loại}, {Khu vực}, {trạng thái}, Hạn chót {ngày giờ}[, quá hạn][, chưa đọc]"`, bỏ hết chữ con. Ba tình huống:
  - UJ-3 #4: dòng đứng đầu Cần xử lý với nhãn "sắp quá hạn". Anh Tuấn bật TalkBack nghe "…, Đang xử lý, Hạn chót 25 tháng 11, 17 giờ" và không biết vì sao dòng đứng đầu.
  - Nhánh Nháp kẹt: dòng Đã thu hồi vẫn ở Cần xử lý vì còn "Minh chứng chờ gửi". TalkBack chỉ đọc "Đã thu hồi", nên người nghe không hiểu vì sao Nhiệm vụ đã đóng còn ở đây, cũng không biết có nháp cần bỏ.
  - Dòng Tạm dừng: nghe "Tạm dừng" nhưng không nghe "Dừng xử lý, không tiếp xúc chất thải", là câu duy nhất trên dòng nói phải làm gì.
  Dòng 2 (Đơn vị) và Mức cuối ở dòng 3 cũng mất.
  *Fix:* đổi mẫu theo đúng thứ tự nhìn: `"{Loại phản ánh}, {Khu vực}, {Đơn vị}, Hạn chót {ngày giờ đọc}, Mức cuối {mức}, {trạng thái}[, quá hạn | sắp quá hạn][, Minh chứng chờ gửi][, Dừng xử lý, không tiếp xúc chất thải][, chưa đọc]"`. Dựng tên đọc và bốn dòng chữ từ **cùng một** view-model, để thêm nhãn mới ở dòng 4 thì tên đọc tự có. Thêm một widget test nhỏ: với mỗi tổ hợp trạng thái và nhãn, `tester.getSemantics(row).label` phải chứa mọi chuỗi nhãn đang hiện. Cách khác ít mã hơn: bỏ custom label, dùng `MergeSemantics` gộp chữ con và chỉ đặt `ExcludeSemantics` cho chấm và icon. Khi đó nhãn "chưa đọc" là một `Text` ẩn với mắt.

- **[high] H2. Thông báo động chỉ dựa vào `liveRegion` nhưng thiếu cơ chế cho ba loại sự kiện; câu ở ĐỈNH UJ-9 nhánh 1 không chắc được đọc.**
  *WCAG:* 4.1.3 Status Messages, 3.3.1 Error Identification.
  *Vị trí:* `EXPERIENCE.md` § Accessibility Floor, Mobile, mục Thông báo động (dòng 1434–1444); `mobile-hazard-band` Đọc (dòng 826); `mobile-pending-evidence` Đọc (dòng 870); `mobile-action-bar` Trạng thái (lỗi mất mạng khi Nhận, dòng 808); § State Patterns, Mobile, Quy tắc chung (`skeleton` khi tải, tải lại khi quay về màn và khi app trở lại tiền cảnh, dòng 1104); Key Flows UJ-9 nhánh 1 #4 (dòng 1766: "TalkBack đọc `mobile.sr.onhold`"); `DESIGN.md` § Components, Mobile — Material 3 theme (dòng 1431).
  *Hỏng:*
  - **(a) Câu bị át khi đổi màn.** Theo tài liệu `SemanticsProperties.liveRegion` (kiểm trên 3.50), vùng live đọc ở mức lịch sự và có thể bị bỏ nếu TalkBack đang đọc câu khác. Gửi báo nguy hại xong, app đóng Mobile-10 và về Mobile-6. Cùng lúc đó TalkBack đọc tên màn ("Nhiệm vụ", vì `AppBar` đặt `namesRoute`) và dời tiêu điểm, nên câu `mobile.sr.onhold` của dải vừa hiện có thể không được đọc. Đây chính là bước ĐỈNH đã duyệt. `snackbar` hiện ngay sau khi đóng màn gặp cùng rủi ro: `mobile.msg.declined` sau khi sheet đóng, `mobile.msg.evidence-sent` khi về Mobile-6.
  - **(b) Sự kiện không làm đổi chữ.** Ngoài hiện trường, anh Tuấn bấm Nhận lúc mất sóng và thấy `mobile.err.offline-action`. Anh bấm lại, lại mất sóng: `inline-message` vẫn đúng câu đó, không có gì đổi, nên TalkBack im lặng và anh tưởng lần bấm thứ hai đã được nhận. Chạm nút chụp khi khóa cũng vậy: dòng `mobile.gps.none-evidence` đứng yên trên dải, vùng live không đọc lại.
  - **(c) Câu bị đọc lặp.** Mobile-6 tải lại khi quay về màn, khi app trở lại tiền cảnh và khi kéo để tải lại. Nếu lần tải lại hiện `skeleton` thì dải đỏ và khối Minh chứng chờ gửi bị gỡ rồi dựng lại, và vùng live đọc lại câu mỗi lần. Hàng đợi tự gửi khi có mạng: 4G chập chờn thì khối đổi qua lại giữa chờ và đang gửi nhiều lần, mỗi lần đổi là một câu đọc chen vào lúc người dùng đang nghe nội dung khác.
  *Fix (không chạm nghiệp vụ):*
  - **Sự kiện đi kèm đổi màn:** về Mobile-6 sau khi gửi báo nguy hại thì đưa tiêu điểm (`Focus(autofocus: true)` cho node có `Semantics(focusable)`; TalkBack đi theo tiêu điểm nhập) vào dải đỏ. Sau Nhận, Từ chối, Nộp thì đưa tiêu điểm vào chip trạng thái ở đầu màn (xem M2). `snackbar` chỉ hiện sau khi chuyển màn xong (gọi sau khung hình đầu của màn đích). `liveRegion` giữ làm lớp dự phòng.
  - **Sự kiện không đổi chữ:** xóa lỗi cũ khi lệnh bắt đầu (đang gửi). Lỗi mới là một node mới (`Key` mới), nên lần thất bại thứ hai cũng được đọc. Chạm nút khóa thì dời tiêu điểm tới phần còn thiếu: ô Lý do, ô Ghi chú, dải vị trí. Không dựa vào việc đọc lại một dòng chữ đứng yên (M1).
  - **Đọc lặp:** khi màn đã có dữ liệu thì tải lại không hiện `skeleton`; giữ nội dung và hiện chỉ báo nhỏ. Dải và khối giữ cùng `Key` qua các lần tải. Chỉ đọc dải khi Nhiệm vụ **chuyển sang** Tạm dừng hoặc Đã thu hồi vì nguy hại. Nhớ id Nhiệm vụ đã đọc trong bộ nhớ của phiên, như cách "một lần mỗi Cờ" của Web. Khối chờ gửi chỉ đọc trạng thái cuối (xong, kẹt); "đang gửi" chỉ đọc khi người dùng vừa bấm Thử lại.
  - **Kiểm:** ghi vào Accessibility Floor một bảng "sự kiện → cơ chế (tiêu điểm / node mới / liveRegion) → điều kiện đọc lại". Widget test kiểm cờ `isLiveRegion` trên các node này; TalkBack trên máy thật cho từng dòng của bảng.

- **[high] H3. Dải đỏ: thứ tự đọc mâu thuẫn giữa các mục, nhãn đọc sai khi thu hồi, và không báo ở màn chụp/nộp của cùng Nhiệm vụ.**
  *WCAG:* 1.3.2 Meaningful Sequence, 1.3.1, 4.1.3; 2.4.11 Focus Not Obscured (phụ).
  *Vị trí:*
  - `DESIGN.md` § Components, Mobile — Khung màn, mục Dải đỏ (dòng 1452: "ngay dưới `top-bar`"), mâu thuẫn với § Mobile — Nhiệm vụ, Chi tiết Nhiệm vụ (dòng 1489–1491: dải là mục 2, sau đầu màn) và § Elevation & Depth, Mobile (dòng 1125, "dính khi cuộn", A21).
  - `EXPERIENCE.md` `mobile-detail-section` Hành vi ("đầu màn → `mobile-hazard-band`") mâu thuẫn với `mobile-hazard-band` Đọc (dòng 826: "khối đọc đầu tiên sau `top-bar`"). § Accessibility Floor, Thứ tự đọc (dòng 1431) để dải trước nội dung nhưng thứ tự Mobile-6 trong cùng câu lại bỏ dải.
  - Copy Deck `mobile.sr.onhold` (dòng 2377); § Interaction Primitives, Thông báo đẩy (dòng 1304).
  *Hỏng:*
  - Hai người dựng có thể ra hai kết quả: dải nằm ngoài vùng cuộn, ngay dưới `AppBar`; hoặc dải là sliver ghim sau đầu màn. Với cách thứ hai, TalkBack đọc "Đổ rác…, Tạm dừng, Hạn chót…" rồi mới tới "Dừng xử lý". QA không có chuẩn để kiểm.
  - Nhiệm vụ đã thu hồi vì chất thải nguy hại: mắt thấy `mobile.hazard.leave` ("…, rời hiện trường"), còn TalkBack đọc `mobile.sr.onhold` ("Nhiệm vụ đã tạm dừng. Dừng xử lý, không tiếp xúc chất thải"). Câu đọc sai trạng thái và thiếu đúng chỉ dẫn quan trọng nhất của trạng thái đó.
  - Nhánh lỗi của UJ-9 nhánh 1: thành viên kia báo trước trong lúc anh Tuấn đang ở Mobile-8 hoặc Mobile-9 của cùng Nhiệm vụ. Spine chỉ tải lại Mobile-6; màn đang mở không đổi, anh tiếp tục chụp và nộp, gặp 409, nháp thành kẹt. Ngoài một thông báo nổi, không có câu nào trong màn bảo anh dừng.
  *Fix (không chạm nghiệp vụ):*
  - Chốt một vị trí: dải nằm ngay dưới `top-bar` và **ngoài** vùng cuộn (`Column[AppBar, band, Expanded(scroll)]`). Cách này "dính" sẵn, không che nội dung đang có tiêu điểm (2.4.11), và luôn là khối đọc đầu tiên sau tiêu đề. Sửa danh sách Mobile-6 ở `DESIGN.md` (bỏ mục 2, ghi dải thuộc khung màn) và câu thứ tự đọc ở Accessibility Floor.
  - Ngữ nghĩa: `Semantics(container: true, header: true, liveRegion: true)` với nhãn bằng chính câu nhìn thấy. Thêm id `mobile.sr.cancelled-hazard` "Nhiệm vụ đã thu hồi. Dừng xử lý, không tiếp xúc chất thải, rời hiện trường".
  - `TASK_ON_HOLD` tới khi đang ở Mobile-7, 8, 9, 10 của cùng Nhiệm vụ: hiện cùng dải dưới `top-bar` (trên camera là vị trí của dải GPS), khóa nút gửi với lý do `web.hazard.onhold`, giữ ảnh và chữ thành nháp. Lệnh gửi lúc đó cũng sẽ gặp 409, nên đây chỉ là báo sớm.

- **[high] H4. Khóa xoay ngang trượt 1.3.4 Orientation (AA).**
  *WCAG:* 1.3.4 Orientation; 1.4.10 Reflow (khi xoay ngang ở 200%).
  *Vị trí:* `EXPERIENCE.md` § Responsive & Platform, Mobile (dòng 1910: "chiều dọc, khóa xoay ngang `[ASSUMPTION]`"); `mobile-camera` Ràng buộc (dòng 842: "chỉ chiều dọc"); `DESIGN.md` § Layout & Spacing, Mobile (dòng 1071, "cầm dọc (C-1)").
  *Hỏng:* Một cán bộ có điện thoại gắn cố định nằm ngang (giá đỡ trên xe máy hay xe lăn, hoặc người không xoay được tay) mở app và thấy toàn bộ màn quay 90°, không dùng được. 1.3.4 chỉ miễn khi hướng màn là thiết yếu (séc ngân hàng, đàn piano). Camera và danh sách không thuộc diện này. C-1 đã duyệt nói "khung 360dp, chỉ dọc" như phạm vi thiết kế; phần "khóa xoay" là `[ASSUMPTION]` riêng và đây là chỗ trượt.
  *Fix:* tách "khung thiết kế dọc" (giữ C-1, không thiết kế riêng cho màn ngang) khỏi "khóa xoay" (bỏ). Màn ngang dùng lại bố cục một cột, nội dung rộng tối đa khoảng 600dp và căn giữa. Khi khung nhìn thấp dưới 480dp (màn ngang, cỡ chữ lớn), chỉ `top-bar` còn cố định; `mobile-action-bar` về cuối nội dung theo quy tắc 25% sẵn có; dải đỏ giữ trên cùng nhưng xuống dòng thoải mái. Camera xoay theo máy, điều khiển nằm ở cạnh ngắn. Kiểm 14 màn ở cả hai hướng, ở 100% và 200%.

### Medium

- **[medium] M1. Nút khóa: "vẫn nhận chạm, lý do được đọc khi chạm" chưa dựng được với TalkBack; vị trí dòng lý do mâu thuẫn.**
  *WCAG:* 4.1.2, 3.3.1; 1.3.2.
  *Vị trí:* `EXPERIENCE.md` § Accessibility Floor, Mobile, Nút khóa (dòng 1429: "dòng lý do ngay **dưới** nút"); `DESIGN.md` § Components, Mobile — Khung màn (dòng 1448: "dòng lý do ngay **trên** nút như `wizard-footer`") và Nút trên Mobile (dòng 1437); `mobile-decline-sheet`, `mobile-evidence-review`, `mobile-camera` (nút chụp khóa).
  *Hỏng:* Có hai cách dựng nút khóa, và cách nào cũng làm mất một nửa yêu cầu (kiểm trên 3.50):
  - `onPressed: null`: TalkBack đọc "Gửi lý do từ chối, nút, đã tắt" mà không có lý do, chạm đúp không làm gì.
  - `onPressed` còn gắn, chỉ đổi hình: TalkBack không đọc "đã tắt".
  Android thường không gửi lệnh chạm tới node có trạng thái tắt, nên kế hoạch "chạm thì đọc lý do" không chạy với TalkBack. Thêm vào đó, hai tệp đặt dòng lý do ở hai phía của nút, nên thứ tự đọc khác nhau tùy người dựng.
  *Fix:* nút khóa giữ `onPressed` (chạm khi không dùng TalkBack thì dời tiêu điểm tới phần thiếu, H2) và bọc `Semantics(enabled: false, hint: <câu lý do>)`. Khi đó TalkBack đọc tên, "đã tắt" và lý do ngay lúc tiêu điểm tới nút, không cần chạm. Chốt một vị trí: dòng lý do **trên** nút, như `wizard-footer` và như dòng hệ quả ở Mobile-10; sửa câu ở Accessibility Floor. Widget test: `hint` của nút bằng chuỗi đang hiện.

- **[medium] M2. Sau lệnh thành công, nút vừa chạm biến mất và tiêu điểm TalkBack không có chỗ về; sheet chưa có cách đọc tiêu đề.**
  *WCAG:* 2.4.3 Focus Order, 2.4.6.
  *Vị trí:* `EXPERIENCE.md` `mobile-action-bar` Hành vi (dòng 807: Nhận xong thì thanh đổi sang "Nộp Minh chứng…"); `mobile-decline-sheet` Đọc (dòng 881: "đóng thì tiêu điểm về nút 'Từ chối…'"); `mobile-pending-evidence` Trạng thái (Xong: khối mất); § Accessibility Floor, Tiêu điểm (dòng 1432).
  *Hỏng:*
  - Tiêu điểm TalkBack ở "Nhận Nhiệm vụ", chạm đúp. Lệnh thành công, nút không còn, tiêu điểm rơi về đầu màn hoặc mất; người dùng phải dò lại cả màn để biết chuyện gì xảy ra.
  - Gửi lý do từ chối xong thì sheet đóng, nhưng "Từ chối…" đã ẩn (thanh không còn ở Chờ xét từ chối). Quy tắc "về nút Từ chối…" chỉ đúng khi đóng sheet mà không gửi.
  - Sheet không có `AppBar`. `AppBar` mới tự đặt `namesRoute` cho tiêu đề trên Android, nên khi sheet mở, nhiều khả năng TalkBack đọc tên mặc định của sheet do Material đặt chứ không phải "Từ chối Nhiệm vụ" (kiểm trên 3.50).
  *Fix:* thêm một quy tắc ở Accessibility Floor: "lệnh đổi trạng thái thành công → tiêu điểm vào chip trạng thái ở đầu Mobile-6 (chip đọc trạng thái mới), `snackbar` đọc câu thành công". Đóng sheet không gửi thì về "Từ chối…"; gửi xong thì về chip. Tiêu đề sheet: `Semantics(namesRoute: true, header: true)`. Khối chờ gửi biến mất khi đang có tiêu điểm thì tiêu điểm về chip.

- **[medium] M3. Sheet từ chối: không có nút đóng nhìn thấy; quy tắc "có chữ thì kéo và chạm lớp phủ không đóng, Back thì đóng" vừa thừa vừa khó dựng.**
  *WCAG:* 2.5.7 Dragging Movements, 2.5.1 Pointer Gestures (phụ), 4.1.2.
  *Vị trí:* `EXPERIENCE.md` `mobile-decline-sheet` Trạng thái (dòng 878); `DESIGN.md` § Components, Mobile — Nhiệm vụ, Sheet từ chối (dòng 1499); Sổ giả định A27 (dòng 1638).
  *Hỏng:* Khi đã gõ chữ, đường đóng duy nhất là Back. Với điều hướng cử chỉ, Back là thao tác vuốt từ mép, khó với người run tay. Mắt không thấy cách đóng nào trên sheet. Với TalkBack, lớp phủ có tên đọc kiểu "Bỏ qua" và chạm đúp vào đó vẫn đóng được sheet, trừ khi người dựng gỡ nó: ba đường đóng cư xử ba kiểu. Trong khi đó chữ đã gõ **vẫn được giữ** cho lần mở lại ("giữ cho lần mở lại trong phiên"), nên việc chặn kéo và chặn lớp phủ không bảo vệ gì.
  *Fix:* bỏ ngoại lệ. Mọi đường đóng (kéo, chạm lớp phủ, Back, nút) đều đóng sheet và giữ chữ. Thêm nút đóng icon `x` 48dp ở đầu sheet, nhãn đọc `sr.close` "Đóng" (id mới). Bỏ dòng A27 phần sheet. Không dùng tay kéo (`showDragHandle`); nếu dùng thì tay kéo có vùng chạm 48dp và tên đọc.

- **[medium] M4. `snackbar`: hàng đợi, thời gian tự tắt và câu xác nhận ở ĐỈNH UJ-3 chưa đủ quy tắc.**
  *WCAG:* 4.1.3, 2.2.1 Timing Adjustable, 2.4.11.
  *Vị trí:* `DESIGN.md` § Components, Mobile — Material 3 theme, `SnackBar` (dòng 1426) và A30; § Elevation & Depth, Mobile (dòng 1124); `EXPERIENCE.md` § Component Patterns, Mobile, dòng "Dùng lại từ Mini App" (`snackbar`); `mobile-evidence-review` (`b2.removed` có Hoàn tác); § Interaction Primitives, Hàng đợi, mục Xong (dòng 1327); § State Patterns, Quy tắc chung (dòng 1104: "thành công luôn kèm thay đổi nhìn thấy"); Copy `mobile.msg.password` (dòng 2335).
  *Hỏng:*
  - **(a) Hàng đợi bị chặn.** Ở Mobile-9, bỏ một ảnh thì `b2.removed` "Đã bỏ ảnh 2. Hoàn tác" hiện; vì có nút nên không tự tắt. Bấm Nộp lúc mất mạng: `mobile.msg.queued` xếp sau snackbar đó (`ScaffoldMessenger` hiện từng cái một) nên không hiện. Về Mobile-6, câu "Hoàn tác" của màn đã đóng vẫn nằm đó.
  - **(b) Câu xác nhận ở ĐỈNH UJ-3.** App gửi xong khi đang chạy nền. "Hiện ngay nếu app đang mở" không nói chạy nền có tính là "mở" không. Nếu tính, snackbar 5 giây hiện khi không ai nhìn và không ai nghe.
  - **(c)** `mobile.msg.password`: về Hồ sơ không có thay đổi nhìn thấy nào, trái chính quy tắc của spine.
  - **(d)** Thiết lập "Thời gian thực hiện hành động" của Android (Trợ năng) không được tôn trọng.
  - **(e)** Snackbar không tự tắt, cộng bàn phím đang mở, có thể che ô Ghi chú đang có tiêu điểm.
  *Fix:*
  - `clearSnackBars()` khi đổi màn và trước khi hiện snackbar mới.
  - Snackbar có Hoàn tác: giữ tới khi người dùng thao tác khi `MediaQuery.accessibleNavigationOf` là true; nếu không thì tắt sau 10 giây, và tắt ngay khi người dùng chạm điều khiển khác hay gửi.
  - Thời gian hiện = lớn hơn của 5 giây và `AccessibilityManager.getRecommendedTimeoutMillis` (một kênh nền tảng nhỏ).
  - (b) Gửi xong lúc app không ở tiền cảnh: đăng một thông báo hệ thống trên kênh Nhiệm vụ "Đã gửi Minh chứng". Thông báo bền, TalkBack đọc được trong khay. Snackbar hiện ở lần `resumed` kế tiếp. Phần đăng thông báo tại máy phụ thuộc MB4.
  - (c) Hồ sơ hiện `inline-message` thông tin "Đã đổi mật khẩu." tới khi rời màn.

- **[medium] M5. Vòng tiêu điểm bàn phím không đặt được ở một chỗ trong theme; mặc định M3 chỉ phủ 10%; spine thiếu bảng trạng thái theo widget.**
  *WCAG:* 2.4.7 Focus Visible, 1.4.11 Non-text Contrast.
  *Vị trí:* `DESIGN.md` § Components, Mobile — Material 3 theme (dòng 1429: "Vòng tiêu điểm bàn phím: viền 2px `{colors.accent}` `[ASSUMPTION]`"; dòng 1428: lớp phủ nhấn bằng `splashColor`, `highlightColor`); A30; `EXPERIENCE.md` § Accessibility Floor, Mobile (không có mục vòng tiêu điểm).
  *Hỏng:* Người dùng bàn phím Bluetooth (người khó dùng màn cảm ứng) bấm Tab tới "Nhận Nhiệm vụ". Theo mặc định M3 (kiểm trên 3.50), nút chỉ sáng lên 1.20:1, không thấy được ngoài nắng. `OutlinedButton` đạt 1.22:1. Dòng `InkWell` dùng `focusColor` đen 12% đạt 1.31:1, và còn 1.10:1 nếu người dựng đặt `focusColor` giống lớp phủ nhấn. Flutter không có token "vòng tiêu điểm" chung. `splashColor`, `highlightColor` không chạm `ButtonStyle.overlayColor` của nút M3. Viền `accent` vẽ trên `FilledButton` nền `accent` thì không thấy. TalkBack và Switch Access tự vẽ khung riêng nên không bị ảnh hưởng.
  *Fix:* thay câu A30 bằng một bảng nhỏ widget × trạng thái (nhấn, tiêu điểm, khóa, đang chọn, lỗi), mỗi ô ghi đúng thuộc tính:
  - `FilledButton` tiêu điểm: `side` 2px `{colors.ink}` (3.08 so với `accent`, 16.23 so với nền).
  - `OutlinedButton`, nút nguy hại, `FilterChip`: `side` 2px `{colors.accent}` khi `WidgetState.focused`.
  - Dòng `InkWell`: `focusColor` `{colors.surface-selected}` cộng viền 2px `{colors.accent}` vẽ bằng `Focus` builder.
  - Trên nền `ink` của camera: vòng `{colors.surface-base}`.
  - `NavigationBar`: chấp nhận lớp phủ mặc định, ghi rõ là hạn chế đã biết.
  Kiểm bằng bàn phím trên emulator, `FocusManager.highlightMode` truyền thống, kèm golden test trạng thái tiêu điểm.

- **[medium] M6. Tiêu đề `top-bar` bị cắt ở cỡ chữ 200%.**
  *WCAG:* 1.4.4 Resize Text, 1.4.10.
  *Vị trí:* `DESIGN.md` § Components, Mobile — Material 3 theme, `AppBar` ("cao `{components.top-bar.minHeight}`"); § Mobile — Khung màn, Thanh đầu trang (dòng 1444); § Typography, Mobile, Quy tắc (danh sách "không cắt chữ" không có tiêu đề màn); `EXPERIENCE.md` § Accessibility Floor, Cỡ chữ hệ thống (dòng 1426: "không khung nào có chiều cao cố định chứa chữ"); Copy `mobile.page.titles` (dòng 2296).
  *Hỏng:* `AppBar` cao cố định, tiêu đề một dòng và cắt bằng dấu ba chấm (kiểm trên 3.50). Ở 200%, `h2` thành khoảng 34dp. "Báo chất thải nguy hại" rộng khoảng 400dp, trong khi chỗ cho tiêu đề khoảng 248dp ở 360dp (trừ nút quay lại và khoảng đối xứng), khoảng 208dp ở 320dp, nên chỉ còn "Báo chất thải…". "Máy ảnh và vị trí", "Từ chối Nhiệm vụ", "Tất cả Nhiệm vụ" cũng bị cắt. Câu "không khung nào cao cố định chứa chữ" không đúng với `AppBar`.
  *Fix:* tiêu đề `maxLines: 2`, `softWrap: true`. `toolbarHeight` tính từ `MediaQuery.textScalerOf` (ít nhất 56, đủ hai dòng cộng 8). Thêm tiêu đề màn vào danh sách "không cắt chữ" ở § Typography. Kiểm 14 tiêu đề ở 320dp × 200%.

- **[medium] M7. Ngoại lệ nhãn tab: phần bù chưa kiểm được; huy hiệu nằm ngoài ngoại lệ nhưng bị cắt ở 200%.**
  *WCAG:* 1.4.4 (phạm vi ngoại lệ); 1.4.13 (tham khảo).
  *Vị trí:* `DESIGN.md` § Typography, Mobile, Ngoại lệ duy nhất (dòng 1026); § Mobile — Khung màn, Thanh tab (dòng 1443); `Badge` (dòng 1421, `largeSize` 20, A30); `EXPERIENCE.md` § Accessibility Floor, Ngoại lệ duy nhất (dòng 1425).
  *Hỏng:*
  - **(a) Tooltip tắt quá nhanh.** Phần bù "nhấn giữ hiện tooltip chữ lớn" dùng `Tooltip` mặc định, tắt khoảng 1.5 giây sau khi nhấc tay (kiểm trên 3.50). Người nhìn kém chưa kịp đọc.
  - **(b) Huy hiệu bị cắt.** Huy hiệu gắn vào icon, không thuộc nhãn, nên không bị kẹp 130% mà theo tới 200%: chữ `tab` 13 thành 26dp trong viên cao cố định 20dp, số bị cắt. Đây là một chỗ lệch 1.4.4 thứ hai chưa được duyệt.
  - **(c) Nhãn sát mép ô ở 320dp.** Mỗi mục rộng 80dp; "Thông báo" đậm 600 ở 130% ước khoảng 78–82dp, sát hoặc tràn ô. `.working/flutter-m3-notes.md` đã ghi là chưa biết nhãn có xuống dòng không.
  *Fix:*
  - `TooltipThemeData(showDuration: Duration(seconds: 5))`.
  - Huy hiệu: `largeSize` = 20 × hệ số cỡ chữ (tối đa ×2), đệm ngang theo. Không kẹp chữ huy hiệu, vì kẹp là thêm ngoại lệ thứ hai. `maxCount` 99.
  - Huy hiệu bằng 0 thì nhãn đọc chỉ là "Thông báo".
  - Thêm vào mục Kiểm: 320dp × 130% với mục đang chọn; nếu tràn thì cho nhãn hai dòng trong khung 80dp.

- **[medium] M8. Kéo để tải lại là cách duy nhất làm mới danh sách theo ý người dùng.**
  *WCAG:* 2.5.1 Pointer Gestures (cử chỉ theo đường đi), 2.1.1.
  *Vị trí:* `EXPERIENCE.md` § State Patterns, Mobile, Quy tắc chung (dòng 1104: "Kéo xuống để tải lại ở Cần xử lý, Tất cả Nhiệm vụ, Thông báo"); § Information Architecture, Mobile-5 ("kéo để tải lại").
  *Hỏng:* Anh Minh vừa giao việc qua điện thoại; chị Thu đang ở Cần xử lý. Chị run tay hoặc dùng TalkBack nên không kéo được (`RefreshIndicator` không có thao tác ngữ nghĩa nào cho TalkBack). Cách duy nhất là rời màn rồi quay lại. Tải lại khi quay về màn hay khi app trở lại tiền cảnh không phải thao tác người dùng tự gọi.
  *Fix:* thêm cách làm mới bằng một chạm. Ở đầu danh sách, một dòng "Cập nhật lúc 10:42 · Tải lại" (`text-link` 48dp). Hoặc một `IconButton` `refresh-cw` ở `AppBar.actions`: đó không phải thao tác chính nên không trái C-4. Tải xong đọc một câu trạng thái (id mới `mobile.sr.list-result` "Đã tải lại, 5 Nhiệm vụ").

- **[medium] M9. Bản đồ Vị trí: phóng to, di chuyển chưa có cách một ngón không kéo; vị trí dạng chữ chỉ có khi bản đồ lỗi.**
  *WCAG:* 2.5.1, 2.5.7, 1.1.1.
  *Vị trí:* `EXPERIENCE.md` `mobile-detail-section` Hành vi (Vị trí) và Ràng buộc (dòng 793: "bản đồ không cuộn theo cử chỉ một ngón trong thân cuộn"); `DESIGN.md` § Mobile — Nhiệm vụ, khối Vị trí (dòng 1495: "bản đồ lỗi thì hiện tọa độ dạng chữ"); § Accessibility Floor, Vùng chạm ("ghim bản đồ").
  *Hỏng:* Ở hiện trường, một tay cầm máy, Nhóm có ba Phản ánh gần nhau; muốn phân biệt ghim thì phải phóng to, mà phóng to chỉ có bằng hai ngón. Địa chỉ dạng chữ "nếu có", tọa độ dạng chữ chỉ khi bản đồ lỗi. TalkBack gặp một khung bản đồ không có tên. Nút +/− mặc định của Google Maps không chắc đạt 48dp.
  *Fix:* luôn hiện vị trí từng Phản ánh bằng chữ dưới bản đồ (địa chỉ, không có thì tọa độ). Đây là nguồn chính cho TalkBack và là cách thay thế cho kéo. Thêm nút phóng to, thu nhỏ và "Xem cả khu" tự dựng 48dp, nhãn đọc rõ. Khung bản đồ `ExcludeSemantics` với nhãn "Bản đồ vị trí, {N} ghim; vị trí ghi bên dưới". Ghim chỉ xem thì không cần là đích chạm.

- **[medium] M10. Máy ảnh: nút chụp có thể nằm trên khung ngắm; chưa nói nút chụp là nút thật; trạng thái khóa chưa có hình; chưa có phản hồi rung khi chụp.**
  *WCAG:* 1.4.11, 4.1.2, 2.1.1; 1.3.3 (tham khảo cho phản hồi không chỉ bằng mắt).
  *Vị trí:* `DESIGN.md` § Components, Mobile — Hiện trường, Camera (dòng 1503); A26 (dòng 1637); frontmatter `mobile-camera`; `EXPERIENCE.md` `mobile-camera` (dòng 829–842).
  *Hỏng:*
  - `CameraPreview` thường phủ kín màn (`BoxFit.cover`). Nút chụp `#FFFCF5` nằm trên trời hay tường trắng chỉ còn 1.06:1; buổi trưa anh Tuấn không thấy nút.
  - Nút chụp khi khóa (chưa có vị trí) không có hình riêng. Lý do chỉ nằm ở dải trên cùng, xa ngón cái, nên người nhìn chạm mà không biết vì sao không chụp.
  - Nếu dựng bằng `GestureDetector` thì nút không có vai trò nút và không nhận tiêu điểm bàn phím.
  - Ngoài nắng, ảnh nhỏ ở hàng dưới khó thấy, nên người dùng không chắc đã chụp hay chưa.
  *Fix:*
  - Khung ngắm không chạy dưới vùng điều khiển: hàng nút nằm trên dải `ink` đặc, như dải GPS. Nếu vẫn chồng lên khung ngắm thì vẽ vòng kép (2px `ink` ngoài, 2px `surface-base` trong), đạt ≥ 3:1 trên mọi nền.
  - Nút chụp là `IconButton` hoặc `InkWell` có `Semantics(button: true, label: mobile.sr.shutter)`.
  - Khóa: vòng rỗng (không tô), kèm dòng lý do ngay trên nút (như M1).
  - Mỗi lần chụp: `HapticFeedback.mediumImpact()` và bộ đếm đọc "Đã chụp {N} ảnh". Không thêm âm riêng.

- **[medium] M11. Quyền máy ảnh và vị trí: bị từ chối một lần thì không có phản hồi; vị trí gần đúng nhận lời khuyên sai.**
  *WCAG:* 3.3.1, 3.3.3 Error Suggestion, 4.1.3.
  *Vị trí:* `EXPERIENCE.md` `mobile-permission-explainer` Trạng thái (dòng 890: "Bị từ chối một lần: ở lại màn, Tiếp tục hỏi lại"; dòng 893: "Chỉ cho vị trí gần đúng: Minh chứng coi như chưa có vị trí"); § Interaction Primitives, Xin quyền Android (dòng 1342–1350); Copy `mobile.gps.none-evidence`, `mobile.perm.denied`.
  *Hỏng:*
  - Anh Tuấn bấm Tiếp tục, lỡ chạm "Không cho phép". Hộp đóng, màn y như trước, TalkBack không đọc gì; anh không biết vì sao chưa sang máy ảnh. Bảng vùng live của Mini App có "từ chối quyền", bảng của Mobile thì không.
  - Từ Android 12, người dùng có thể chọn "Vị trí gần đúng". Khi đó Mobile-8 khóa nút chụp với câu "Chưa có vị trí… bật định vị hoặc ra chỗ thoáng". Định vị đã bật, ra chỗ thoáng cũng không giúp gì; cách sửa thật là bật "Vị trí chính xác" trong Cài đặt. App biết lỗi và biết cách sửa nhưng lại khuyên sai, tức là trượt 3.3.3.
  *Fix:* sau một lần từ chối, màn giải thích hiện `inline-message` lỗi (node mới, được đọc) với câu mới `mobile.perm.denied-once` "Chưa cho phép {quyền}. Bấm Tiếp tục để cho phép." Vị trí gần đúng: câu mới `mobile.gps.approximate` "Vị trí đang ở chế độ gần đúng. Minh chứng cần vị trí chính xác." kèm `mobile.btn.open-settings`, hiện trên dải vị trí ở Mobile-8 và ở Mobile-14. Từ Cài đặt quay về: tiêu điểm vào tiêu đề màn, rồi kiểm lại quyền như đã định.

- **[medium] M12. Đang gửi thì khóa nút quay lại và Back nhưng không có thời hạn; sóng yếu thì người dùng bị kẹt và không được báo gì.**
  *WCAG:* 4.1.3; 2.2.1 (tham khảo); 2.1.2 (tinh thần "không bẫy").
  *Vị trí:* `EXPERIENCE.md` `mobile-evidence-review` Trạng thái (dòng 857: "Đang gửi: `btn.sending`; nút quay lại và Back khóa"); `mobile-action-bar` Trạng thái (nút quay lại khóa khi gửi); § Interaction Primitives, Hàng đợi, mục Khi nào tạo ("không nhận được phản hồi", dòng 1323).
  *Hỏng:* Ba ảnh 2 MB trên 4G chập chờn. Nút ghi "Đang gửi..." một lần, rồi im lặng nhiều phút; Back khóa. Người dùng TalkBack không nghe thêm gì; người đứng ngoài nắng không biết app treo hay đang chạy. "Không nhận được phản hồi" chưa có con số. `dio` mặc định không đặt thời hạn (kiểm), nên lệnh có thể chờ mãi và hàng đợi không bao giờ được tạo.
  *Fix (không chạm nghiệp vụ):* ghi thời hạn phía app, ví dụ 15 giây chưa kết nối hoặc 30 giây không thêm byte nào. Hết hạn thì Minh chứng vào hàng đợi (quy tắc sẵn có); Nhận, Từ chối thì hiện `mobile.err.offline-action`. Tiến độ "Đang gửi ảnh 2/3" đọc mỗi khi xong một ảnh; bảng vùng live đã có "một ảnh tải xong". Với Minh chứng, cho Back khi đang gửi: rời màn thì lệnh thành nháp chờ gửi, không mất gì.

- **[medium] M13. "Nhận Nhiệm vụ" một chạm, không hoàn tác được, không nói hệ quả.**
  *WCAG:* 3.3.4 Error Prevention (tham khảo: đổi dữ liệu và cam kết việc); 2.5.8 đạt.
  *Vị trí:* `EXPERIENCE.md` `mobile-action-bar` Hành vi (dòng 807: "một chạm, không hỏi lại `[ASSUMPTION]`"); § Interaction Primitives, Nhận và từ chối (dòng 1310); `DESIGN.md` A22 ("Nhận Nhiệm vụ" bên phải).
  *Hỏng:* Ở hiện trường, một tay cầm máy, ngón cái tì vào góc phải dưới trong lúc đọc Mobile-6, đúng chỗ "Nhận Nhiệm vụ". Nhiệm vụ sang Đang xử lý, mọi Người gửi được báo, và Từ chối không còn (chỉ có ở Chờ nhận). Mobile-10 có dòng hệ quả cho lệnh không hoàn tác được; lệnh Nhận thì không.
  *Fix (không chạm nghiệp vụ, giữ một chạm):* ở Chờ nhận, đặt dòng hệ quả ngay trên thanh, id mới `mobile.accept.consequence` "Nhận xong thì không từ chối được nữa; Người gửi được báo đang xử lý." Gắn dòng này vào nút bằng `Semantics(hint)`, như Mobile-10.

### Low

- **[low] L1. Quy tắc "từ cỡ chữ 1.3 thì xếp dọc" tính sai; nên dùng `OverflowBar`.** *WCAG:* 1.4.10, 1.4.4. *Vị trí:* `DESIGN.md` § Layout & Spacing, Mobile (dòng 1075, phép tính 158dp; bảng reflow dòng 1082); frontmatter `mobile-action-bar.stackAtTextScale`; A22 (đệm nút 16); `EXPERIENCE.md` `mobile-action-bar` Ràng buộc. *Hỏng:* phép tính bỏ quên đệm nút. "Nhận Nhiệm vụ" khoảng 125dp cộng đệm 16 × 2 là 157dp trong ô 158dp ở 360dp, chỉ dư 1dp. Ở 320dp ô còn 138dp, nhãn đã xuống dòng ngay ở cỡ 100%. Ở bậc 115% của Android trên 360dp nhãn cũng xuống dòng. Không mất chữ, nhưng ngưỡng 1.3 không kiểm được và không đúng. *Fix:* `OverflowBar(spacing: 12, overflowSpacing: 12)`, con theo thứ tự [Từ chối…, Nhận Nhiệm vụ]: tràn thì Flutter tự xếp dọc, nút chính dưới cùng. Xóa `stackAtTextScale` và câu "từ 1.3".

- **[low] L2. Tiêu đề Mobile-6 "Nhiệm vụ" trùng nhãn tab thứ hai.** *WCAG:* 2.4.2 Page Titled, 2.4.6. *Vị trí:* Copy `mobile.page.titles` (dòng 2296). *Hỏng:* mở từ thông báo đẩy, TalkBack đọc "Nhiệm vụ", giống tên tab; người nghe không biết đang ở danh sách hay chi tiết. *Fix:* "Chi tiết Nhiệm vụ", là tên màn spine vẫn dùng ở IA. Tiêu đề dài hơn thì theo M6.

- **[low] L3. Thông báo đẩy: các thông báo cùng loại đọc giống hệt nhau; kênh An toàn chỉ có âm.** *WCAG:* 1.3.3 (tham khảo); 2.4.6. *Vị trí:* `EXPERIENCE.md` § Foundation, Mobile, Thông báo (dòng 182–184); § Interaction Primitives, Thông báo đẩy (dòng 1288–1306); Copy `mobile.channel.names`. *Hỏng:* ba "Nhiệm vụ mới" trong khay, TalkBack đọc giống nhau, không biết cái nào. Người nghe kém, hay đứng ở bãi ồn, có thể bỏ lỡ `TASK_ON_HOLD` vì kênh chỉ ghi "có âm". *Fix:* kênh An toàn có rung theo mẫu riêng, ngoài âm. Gộp thông báo theo Nhiệm vụ. Viết mô tả kênh bằng tiếng Việt. Tùy chọn (MB4, chạm kiến trúc): app tự dựng thông báo với `VISIBILITY_PRIVATE` và `publicVersion` chỉ có tiêu đề cố định, nên màn khóa vẫn đúng C-9, còn khi máy đã mở khóa thì thêm "Loại phản ánh · Khu vực".

- **[low] L4. Bộ đếm ảnh và `sr.photo` mượn chuỗi "N/5" của Mini App, trong khi Mobile không có số tối đa.** *WCAG:* 1.3.1, 3.3.2. *Vị trí:* `DESIGN.md` Xem lại ảnh (dòng 1504, "với bộ đếm"); `EXPERIENCE.md` `mobile-camera` ("kèm bộ đếm"); Copy `b2.counter` (dòng 1961), `sr.photo` (dòng 2058); MB13. *Fix:* id mới `mobile.counter` "{N} ảnh"; `sr.photo` dạng "Ảnh 2 trên {N}", với N là số ảnh hiện có. Đổi lại khi MB13 có số tối đa.

- **[low] L5. Ngày giờ chỉ có dạng đọc ở dòng Nhiệm vụ.** *WCAG:* 1.3.1 (tham khảo). *Vị trí:* Copy `mobile.row.meta`, `mobile.detail.reason`, `mobile.pending.body` ("lưu lúc 10:42"); Hạn chót ở đầu Mobile-6. *Hỏng:* "25/11/2026 · 17:00" đọc bằng giọng tiếng Việt có thể thành "25 trên 11…" kèm "chấm". *Fix:* một hàm định dạng trả cặp (chữ nhìn, chữ đọc), dùng `Semantics(label:)` ở mọi chỗ có ngày giờ, giống mẫu đã có ở `mobile.sr.task-row`.

- **[low] L6. Ô nhập: Mobile-2 và Hồ sơ chưa khai báo mục đích ô; chưa nêu cách đọc khi có hai lỗi cùng lúc.** *WCAG:* 1.3.5 Identify Input Purpose, 3.3.8 Accessible Authentication, 3.3.1. *Vị trí:* `EXPERIENCE.md` `mobile-login` (dòng 904–916; chỉ Mobile-1 có gợi ý tự điền); § State Patterns, Hồ sơ ("họ tên sửa tại chỗ"). *Fix:* Mobile-2 `AutofillGroup` với `AutofillHints.password` cho ô hiện tại, `newPassword` cho hai ô mới, không chặn dán, mỗi ô có nút hiện mật khẩu như Mobile-1. Họ tên ở Hồ sơ `AutofillHints.name`, có nút Lưu rõ ràng (không lưu khi rời ô). Hai lỗi cùng lúc ở Mobile-2: chỉ dời tiêu điểm tới ô lỗi đầu, không bật hai vùng live cùng lúc; kiểm TalkBack có đọc chữ lỗi khi tiêu điểm vào ô không.

- **[low] L7. "Xóa hiệu ứng động": Flutter không tự tắt, và danh sách chỗ phải tắt mới có hai mục.** *WCAG:* 2.3.3 (AAA, spine tự cam kết). *Vị trí:* `EXPERIENCE.md` § Accessibility Floor, Chuyển động (dòng 1445). *Fix:* khi `MediaQuery.disableAnimationsOf` là true:
  - `PageTransitionsTheme` không chuyển cảnh; `splashFactory: NoSplash.splashFactory`.
  - `showModalBottomSheet(sheetAnimationStyle: AnimationStyle.noAnimation)`; hộp thoại `transitionDuration: Duration.zero`.
  - Chạm tab để cuộn lên dùng `jumpTo`; bản đồ dùng `moveCamera` thay `animateCamera`.
  - `ProgressIndicator` giữ nguyên, vì là chỉ báo tải thiết yếu.

- **[low] L8. Trợ giúp "liên hệ Admin" chỉ có ở Mobile-13; Mobile-1 không nói quên mật khẩu thì làm gì.** *WCAG:* 3.2.6 Consistent Help (khi trợ giúp có ở nhiều màn), 3.3.3. *Vị trí:* `EXPERIENCE.md` § Foundation, Mobile, Phiên (dòng 170–175: "Quên mật khẩu: Admin đặt lại trên Web"); `mobile-login`; Copy `mobile.update.body`. *Fix:* một dòng cố định, id mới `mobile.help.admin` "Quên mật khẩu hoặc bị khóa: liên hệ Admin của phường.", đặt cuối nội dung ở Mobile-1, Hồ sơ và Mobile-13, cùng vị trí ở cả ba màn.

- **[low] L9. Back trên màn chặn (Mobile-13, Mobile-2 bắt buộc) không phản hồi gì.** *WCAG:* 2.1.2 (đạt; đây là tiện dụng), 4.1.3. *Vị trí:* `EXPERIENCE.md` § IA, Quy tắc ngăn xếp (dòng 327); `mobile-update-blocker`; `mobile-login` Ràng buộc. *Fix:* Back ở Mobile-13 đưa app về nền (`SystemNavigator.pop()`). Back ở Mobile-2 bắt buộc hiện `inline-message` thông tin "Đổi mật khẩu để tiếp tục." (được đọc) và có `text-link` Đăng xuất.

- **[low] L10. Lỗi 401 giữa chừng làm mất lý do đang gõ và ghi chú báo nguy hại.** *WCAG:* 2.2.1 đạt (phiên 30 ngày, quá ngưỡng 20 giờ); 2.2.5 (AAA, tham khảo). *Vị trí:* `EXPERIENCE.md` § State Patterns, Mọi màn, 401 (dòng 1131); `mobile-decline-sheet` ("giữ cho lần mở lại trong phiên"); § Interaction Primitives, Báo chất thải nguy hại (nhánh MB2 "không"). *Hỏng:* Admin đặt lại mật khẩu đúng lúc chị Thu đang gõ lý do từ chối; app về Mobile-1, đăng nhập lại xong thì lý do đã mất. *Fix:* chữ và ảnh đang soạn được giữ qua lần đăng nhập lại của cùng tài khoản, và mở lại đúng màn.

## Điểm đã kiểm và đạt (không cần sửa)

- **Màu:** cả 16 cặp ở § Colors, Mobile khớp khi tính lại; các cặp spine chưa ghi (chip trạng thái trên nền và khi nhấn, nút nguy hại khi nhấn, trạng thái lỗi của ô nhập) đều ≥ 4.78 (bảng trên). Ghi đè nút khóa (2.24 → 4.97), viền chip (1.27 → 3.57), lớp phủ nhấn (4.33 → 4.78), huy hiệu đỏ → `accent`: đúng và cần.
- **Không chỉ bằng màu:**
  - Trạng thái có chữ và icon khác hình; hai cặp cùng màu ("Chờ nhận"/"Đã thu hồi", "Chờ xét từ chối"/"Bị trả lại") được phân biệt bằng icon và chữ.
  - "quá hạn", "sắp quá hạn" là chữ kèm icon; chip lọc đang chọn có dấu tích.
  - Tab đang chọn có chữ đậm. Bỏ viên chỉ báo vẫn đạt 1.4.1 nhờ chữ đậm, nhưng ở 13dp ngoài nắng dấu hiệu này mảnh.
  - Chấm chưa đọc là có/không có hình, không phải màu, nên đạt.
  - Dải đỏ và nút nguy hại phân biệt với nút chính bằng hình (nền đặc / viền / icon tam giác).
- **Vùng chạm** 48dp ở mọi điều khiển đã nêu, nút chụp 72dp, chip nhìn 36dp nhưng chạm 48dp; vượt xa 2.5.8 (24px). Nút Flutter chạy lệnh khi nhấc tay và hủy khi chuyển thành cuộn, nên đạt 2.5.2. Không có thao tác theo chuyển động máy (2.5.4).
- **Tách nút báo nguy hại khỏi thanh đáy:** đúng. Nút nằm trong thân, sau khối lý do, cách thanh đáy cả phần nội dung; không bao giờ là nút chính; ẩn hẳn thay vì khóa xám. Một lưu ý không thuộc WCAG: ở 200%, khối lý do có nhiều lần trả lại (mới nhất đầu) đẩy nút xuống dưới màn đầu. Nếu lens An toàn cần nút luôn ở màn đầu, hãy gập các lần trả lại cũ.
- **Ẩn hẳn nút với thành viên** cùng dòng `mobile.detail.member`: không có nút chết trong thứ tự đọc.
- **Ngoại lệ cỡ chữ** chỉ ở một chỗ, có lý do, có câu "Cách kiểm"; mọi chữ khác co giãn, không chặn `textScaler` cả app.
- **Hộp `modal` chỉ dùng khi mất dữ liệu trên máy**; nút Ở lại là nút chính; nút phá hủy không bao giờ là nút chính. Lớp phủ modal của Flutter chặn ngữ nghĩa phía sau, nên TalkBack không lọt ra ngoài sheet hay hộp thoại (kiểm trên 3.50).
- **Mobile-10:** dòng hệ quả trên nút, gắn vào nút bằng `Semantics(hint)`, cùng bước xem lại ảnh và ghi chú, thay cho hộp xác nhận: đạt tinh thần 3.3.4.
- **Đăng nhập:** gợi ý tự điền, không chặn dán, nút hiện mật khẩu là nút thật, nên đạt 3.3.8 cho Mobile-1. Câu lỗi nói việc gì xảy ra, cái gì còn giữ, làm gì tiếp (3.3.1, 3.3.3), không có mã lỗi.
- **Thời hạn:** phiên 30 ngày qua ngưỡng 20 giờ của 2.2.1; khóa 15 phút sau 5 lần sai là tính năng bảo mật. Hàng đợi không có thời hạn bắt người dùng làm gì; `UPLOAD_EXPIRED` tự tải lại ảnh từ máy.
- **Quyền:** luôn giải thích trước hộp của Android, hỏi đúng lúc dùng, có "Để sau", có đường "Mở Cài đặt" khi bị từ chối vĩnh viễn; không xin vị trí nền.
- **Không vuốt, không nhấn giữ để thao tác;** xem ảnh có nút mũi tên (2.5.1, 2.5.7), trừ hai chỗ ở M8 và M9.
- **Thông báo:** màn khóa chỉ có tiêu đề (C-9); hai kênh để tắt tiếng thông báo Nhiệm vụ mà không tắt cảnh báo an toàn; tên kênh tiếng Việt.
- `Locale('vi')` cho app và chuỗi Material; `skeleton` không hiệu ứng; dải đỏ không nhấp nháy (2.3.1); kiểm bằng `meetsGuideline` cộng TalkBack trên máy thật.

## Cần kiểm khi dựng

Các khẳng định về Flutter/Material 3 trong bản review này **chưa đối chiếu mã nguồn trong lượt này**; kiểm trên Flutter 3.50 trước khi sửa spine theo chúng:

- Nhãn `NavigationBar` kẹp 1.3; `Badge` trên icon không bị kẹp; `Badge.largeSize` cố định.
- `Tooltip` khi nhấn giữ tắt sau khoảng 1.5 giây.
- Tiêu đề `AppBar` một dòng, cắt bằng dấu ba chấm, `toolbarHeight` cố định; `AppBar` đặt `namesRoute` trên Android, còn sheet thì không.
- Trạng thái tiêu điểm của nút M3 là lớp phủ 10%; `InkWell.focusColor` mặc định đen 12%.
- `liveRegion` đọc khi node mới xuất hiện và khi nhãn đổi, ở mức lịch sự, có thể bị bỏ khi TalkBack đang đọc câu khác.
- Lớp phủ modal có tên đọc và đóng được bằng TalkBack.
- TalkBack không gửi lệnh chạm tới node có trạng thái tắt.
- `ScaffoldMessenger` hiện từng snackbar một; snackbar có nút thì giữ.
- `dio` không đặt thời hạn mặc định.

Bổ sung vào mục Kiểm của Accessibility Floor:

- **Cỡ chữ và kích thước hiển thị:**
  - Cỡ chữ ở mọi bậc của Android (85% tới 200%), trên cả Android 13 (tỷ lệ tuyến tính) và Android 14 trở lên (co giãn phi tuyến: chữ lớn tăng ít hơn).
  - "Kích thước hiển thị" ở mức lớn nhất: khung 360dp có thể còn dưới 320dp; kiểm ở bề rộng nhỏ nhất đạt được trên máy thử (MB20).
- **Xoay ngang:** 14 màn ở 100% và 200% (H4).
- **Ngôn ngữ đọc:** TalkBack trên máy đặt ngôn ngữ hệ thống là tiếng Anh, xem chữ tiếng Việt có được đọc bằng giọng tiếng Việt không. Nếu không, gắn `LocaleStringAttribute('vi')` cho nhãn.
- **Thiết bị trợ năng khác:** Switch Access và bàn phím Bluetooth đi hết luồng UJ-3 và UJ-9 nhánh 1 (M5); Voice Access gọi được dòng Nhiệm vụ bằng chữ nhìn thấy (2.5.3; H1 giữ chữ nhìn thấy ở đầu nhãn).
- **Golden test:** ở 320dp × 200% cho `top-bar`, `mobile-action-bar`, `mobile-hazard-band`, `mobile-task-row` đủ bốn dòng và mọi nhãn suy ra. `meetsGuideline` không bắt được chữ bị cắt hay vị trí chồng lên khung ngắm.
- **Chip đang chọn khi nhấn:** nếu `FilterChip` dùng lớp phủ trạng thái 10% của M3 (`accent` 10% trên `surface-selected` ≈ `#F4DED2`) thay vì `highlightColor` của theme, chữ `accent` trên đó chỉ còn 4.17. Kiểm chip dùng lớp phủ nào rồi ghi vào bảng trạng thái ở M5.
