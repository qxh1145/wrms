# Spine Pair Review (phần Web) — DATN

## Overall verdict

Phần Web dùng được làm hợp đồng cho kiến trúc và story-dev. Về cơ học nó gần như sạch: 1.000 tham chiếu token đều resolve, 141 id `web.*` đều được định nghĩa, 20 component `web-*` trùng tên ở hai spine, W1–W14 khớp nhau, điểm ngắt và menu khớp memlog. Trạng thái và hành vi được viết sâu hiếm thấy. Tuy vậy còn bốn chỗ sẽ khiến người dựng làm sai hoặc phải đoán:

- Hai spine tả `web-routing-table` khác nhau.
- `web-action-panel` nằm trong khung phải 726px của Hàng chờ, đúng màn đỉnh UJ-2, mà chưa có bố cục.
- Bảng theme Ant Design bỏ sót các màu chữ tự suy. Chữ mờ trong ô nhập chỉ đạt 1.70:1, chữ mô tả 2.83:1, và nút khóa sẽ hiện khác spine.
- Mini App và Web nói ngược nhau về việc Admin gỡ Cờ Đã xác nhận.

EXPERIENCE phần Web (≈ 23k từ) lặp cùng một quy tắc ở 3–5 chỗ và chép lại số đo của DESIGN. Kiểu lặp này đã gây lệch điểm ngắt một lần (memlog "(change) Thống nhất khoảng màn").

## 1. Flow coverage — adequate

Đã kiểm: UJ-2, UJ-3 (phía web), UJ-4 đến UJ-10 với PRD dòng 123–166, và từng nhu cầu ở digest §2.2–2.5. Tên nhân vật đúng nguyên văn PRD. Năm hành trình chính (UJ-2, UJ-5, UJ-7, UJ-9, UJ-10) có bước đánh số, có ĐỈNH khớp memlog và có nhánh lỗi.

### Findings

- **[medium]** UJ-4, UJ-6 và UJ-8 là hành trình đầy đủ trong PRD, nhưng trên Web chỉ là nhánh phụ `[ASSUMPTION]`, không có ĐỈNH. Phía web của UJ-3 chỉ là một đoạn văn, không đánh số bước (EXPERIENCE.md:1116, 1144–1168). Người dựng không biết khoảnh khắc nào phải làm cho tốt. *Fix:* đánh dấu ĐỈNH cho UJ-8 (Giao 3 Nhiệm vụ, rồi Ghi kết quả) và UJ-4 (Chấp nhận lý do → Giao lại); tách UJ-3 thành các bước đánh số; hoặc ghi ở "Web — Quy ước" rằng việc để chúng ở mức nhánh là cố ý.
- **[medium]** Một số chức năng Web trong digest §2.2–2.3 không có hành trình nào đi qua:
  - Admin quyết định Ảnh bị gắn cờ trên Nhóm đã Received/In Progress. Đây là thay đổi scp 22/11, hiện chỉ có bộ lọc ở Web-5.
  - Chuyển lại quyền phụ trách (FR-18, Story 4.11).
  - Gắn Cờ nguy hại bằng tay (Story 12.16).
  - Cán bộ phụ trách gỡ Cờ bằng ảnh mới chụp trên điện thoại (Story 12.17–12.18). Đây là đường chụp ảnh rủi ro nhất (W10).
  - Cán bộ phụ trách Đóng Ngoài thẩm quyền.
  - Sửa Loại phản ánh của Cán bộ phụ trách (Story 12.7).
  - Đổi Hạn chót: chỉ có câu "anh nên dùng" (EXPERIENCE.md:1116).

  *Fix:* thêm 3–4 nhánh ngắn có đánh số bước, ưu tiên "anh Minh gỡ Cờ tại hiện trường trên điện thoại" và "chị Hà loại Ảnh bị gắn cờ ở Nhóm đã chuyển".
- **[low]** Ở UJ-2 bước 10, anh Minh bấm "Giao 1 Nhiệm vụ" (EXPERIENCE.md:1080). Nhưng bảng quy tắc của Lĩnh vực Rác luôn thêm `TTCU`, và thêm `CA` khi có từ khóa "đổ trộm" (digest §3.6), nên bảng có sẵn ít nhất hai dòng đã chọn. Bước này không nói anh bỏ chọn dòng nào. *Fix:* ghi anh bỏ chọn dòng TTCU, hoặc đổi thành "Giao 2 Nhiệm vụ".
- **[low]** UJ-7 không có nhánh lỗi dù có tình huống áp dụng được: chị Thu chấp nhận đúng lúc anh Minh thu hồi thì gặp 409 (EXPERIENCE.md:1118–1127). *Fix:* thêm một dòng nhánh lỗi trỏ về `web.err.invalid-state`.

## 2. Token completeness — adequate

Đã kiểm: mọi key trong frontmatter, 946 tham chiếu `{…}` của DESIGN và 54 của EXPERIENCE (không tham chiếu nào hỏng), 20 màu đều có hex. Đã tính lại các màu Ant Design tự suy bằng thuật toán `@ant-design/colors`: `#C26940` 3.90 và `#DBAC8F` 1.99 khớp spine; hover của nút phá hủy `#B05343` đạt 5.04, không cần sửa. Tương phản của dải đỏ, dòng xen kẽ, dòng đang chọn và hover đều đã nêu.

### Findings

- **[high]** Bảng theme chỉ gán `colorText` và `colorTextSecondary` (DESIGN.md:1022–1053). Các token alias còn lại vẫn suy từ `colorTextBase` theo độ trong suốt:
  - `colorTextTertiary`, `colorTextDescription`, `colorIcon` ≈ 2.83:1 trên `#FFFFFF`. Đây là chữ trợ giúp của `Form`, mô tả, icon nội bộ.
  - `colorTextPlaceholder`, `colorTextDisabled` ≈ 1.70:1.
  - Nút khóa của Ant dùng `colorTextDisabled` trên `colorBgContainerDisabled`, không phải "nền `line`, chữ `ink-secondary`, 4.97:1" như spine viết (DESIGN.md:1075).

  Mini App đã sửa đúng lỗi này cho chữ mờ trong ô nhập (DESIGN.md:266, 987), Web thì chưa. *Fix:* thêm các dòng `colorTextTertiary` / `colorTextDescription` / `colorTextPlaceholder` / `colorIcon` = `{colors.ink-secondary}`, `colorTextDisabled` = `{colors.ink-secondary}`, `colorBgContainerDisabled` = `{colors.line}`; thêm các cặp này vào bảng tương phản Web.
- **[low]** Chưa gán `lineHeight` của Ant (mặc định 1.5714) trong khi `{typography.body.lineHeight}` là 1.45 (DESIGN.md:1036–1038). Nhịp dòng khi dựng sẽ khác token. *Fix:* gán `lineHeight` 1.45 (và `lineHeightHeading*`), hoặc ghi rõ là chấp nhận mặc định Ant.
- **[low]** Frontmatter của component có giá trị là chữ, không phải token: `web-layout.designFrame`, `web-routing-table.extends: web-table`, `web-compare.labels`, `web-chart.multiStatus` (DESIGN.md:406, 556, 574, 627). Bộ resolver sẽ nhận một chuỗi văn xuôi. *Fix:* chuyển sang key `note:` hoặc đưa xuống văn xuôi.
- **[low]** Chưa nêu tương phản của vòng tiêu điểm `accent` trên vùng ảnh nền `ink` của `web-compare` (3.08:1, vừa đủ). *Fix:* thêm một dòng vào bảng tương phản Web (DESIGN.md:778–789).

## 3. Component coverage — adequate

Đã kiểm: 20/20 `web-*` có token ở frontmatter và văn xuôi ở DESIGN, có dòng trong bảng EXPERIENCE. Chín component có thêm khối "Chi tiết theo component". Các component dùng lại từ Mini App được kê đủ. Có thêm `message` của Ant Design.

### Findings

- **[high]** `web-routing-table` có hai cấu tạo khác nhau:
  - DESIGN: "Bớt dòng bằng nút icon … cuối dòng", có `removeButtonSize`, danh sách cột không có ô chọn dòng (DESIGN.md:565, 1137).
  - EXPERIENCE: cột đầu là "ô chọn dòng", "bỏ một dòng bằng ô chọn dòng", N trong "Giao N Nhiệm vụ" là "số dòng đang chọn", Space bật tắt ô chọn dòng (EXPERIENCE.md:543, 548–549, 862).

  Memlog ghi "thêm/bớt dòng". Đây là màn của Story 12.6, nên hai người dựng sẽ làm ra hai thứ khác nhau. *Fix:* chọn một kiểu. Ô chọn dòng hợp với cách đếm N và cho chọn lại dòng vừa bỏ. Sau đó sửa danh sách cột và frontmatter ở DESIGN theo.
- **[high]** Chưa có bố cục cho `web-action-panel` trong khung phải của `web-split-view`. EXPERIENCE nói khung phải là "cùng nội dung Web-6", gồm cả `web-action-panel` (EXPERIENCE.md:499, 524). Ở 1366px khi Sider mở, khung phải rộng 726px; chia hai cột thì cột hiện trường chỉ còn 726 − 48 − 24 − 400 = 254px. Quy tắc xếp khung lên trên lại tính theo khung nhìn ("Dưới 1200px", EXPERIENCE.md:591), không theo khung chứa. DESIGN còn tả khung chi tiết là một cột với "hàng nút ở cuối" (DESIGN.md:1093). Đây là màn đỉnh UJ-2 và là màn duy nhất có mock. *Fix:* ghi rõ trong split view, `web-action-panel` nằm cùng cột với hiện trường (trên hoặc dưới), quyết định theo bề rộng khung chứa; sửa cấu tạo `web-split-view` ở DESIGN theo.
- **[medium]** `message` của Ant Design có hành vi ở EXPERIENCE (EXPERIENCE.md:510, 868) nhưng không có đặc tả hình ở DESIGN. Theme đặt `boxShadow` = `none`, nên hộp `message` trắng nằm trên nền `#FFFCF5` (1.02:1) không có viền. Nó còn cố định ở mép trên, đè lên `web-alert-band` đang dính. *Fix:* thêm mục ở DESIGN (viền `{colors.line}`, hoặc nền `{colors.ink}` như `snackbar`) và đặt `message` dưới dải đỏ.
- **[medium]** Dòng Hàng chờ ở EXPERIENCE có "ảnh đầu tiên" (EXPERIENCE.md:196, 1249). Đặc tả hình của `web-list-row` không có ảnh nhỏ, không có cỡ, góc bo hay vị trí, và mock B cũng không vẽ (DESIGN.md:488–503, 1094). *Fix:* thêm token ảnh nhỏ, ví dụ 56px bo `{rounded.md}` như `photo-tile.errorRowThumb`, hoặc bỏ ảnh khỏi IA.
- **[medium]** Nút khóa trên Web không nói dùng `aria-disabled` hay `disabled`. `Button disabled` của Ant đặt thuộc tính `disabled` gốc, nên nút rời khỏi thứ tự Tab. Trong khi đó EXPERIENCE gắn lý do khóa bằng `aria-describedby` (EXPERIENCE.md:590), và Mini App bắt buộc `aria-disabled` (EXPERIENCE.md:385, 891). *Fix:* ghi Web dùng mẫu `aria-disabled` (bọc `Button`) để nút vẫn nhận tiêu điểm.
- **[low]** `web-filter-chips` ghi "`Tag.CheckableTag` hoặc `Segmented`" (DESIGN.md:1096). `Segmented` chỉ chọn một, trái với cách bật nhiều chip theo "và" và `aria-pressed` (EXPERIENCE.md:536–538). *Fix:* bỏ `Segmented`.
- **[low]** Bản đồ nhỏ ở Chi tiết Nhóm: DESIGN tả theo `map-pin` (DESIGN.md:1135), EXPERIENCE xếp nó vào `web-map` (EXPERIENCE.md:506). *Fix:* gọi một tên.
- **[low]** "Khối mời" `web.band.invite` và các khối của Cần xử lý chưa gắn với component nào và chưa có hình (EXPERIENCE.md:200, 518). *Fix:* ghi rõ là `inline-message` biến thể thông tin kèm nút, và tiêu đề khối dùng `{typography.h2}` trên `web-list-row`.

## 4. State coverage — adequate

Đã kiểm: Web-1 đến Web-21 với các trạng thái tải lần đầu, rỗng, lỗi, 403/404, 409, hết phiên, `WRONG_PLATFORM`, Lãnh đạo chỉ xem, khóa vì nguy hại, AI chưa phân tích, ảnh chụp trên điện thoại. Phần lõi được phủ rất tốt: Hàng chờ, Chi tiết Nhóm theo trạng thái × vai trò, Nghiệm thu, Cần xử lý, Nhiệm vụ.

### Findings

- **[medium]** Web-16 đến Web-20 không có dòng trạng thái riêng nào (EXPERIENCE.md:690–730):
  - Danh mục: Lĩnh vực thí điểm không ẩn được thì ẩn nút, hay khóa nút kèm lý do?
  - Đơn vị xử lý: ẩn một Đơn vị còn Nhiệm vụ đang mở thì sao?
  - Quy tắc phân luồng: lỗi kiểm dữ liệu.
  - Cài đặt: giá trị không hợp lệ.
  - Dữ liệu ẩn: rỗng, mục sắp hết 90 ngày.

  Web-15 cũng thiếu trường hợp trùng tên đăng nhập và Admin tự khóa mình (digest 9.C). *Fix:* thêm 6–8 dòng; câu chữ thêm vào Copy Deck.
- **[medium]** Hai trạng thái chụp ảnh trên điện thoại còn thiếu:
  - Từ chối quyền máy ảnh: chỉ có từ chối vị trí (EXPERIENCE.md:729).
  - Mất mạng khi gửi Kết thúc xử lý nguy hại hoặc gỡ Cờ: chưa nói ảnh đã tải và kết luận đã chọn có được giữ không, khi tải lại trang thì sao (Web không có bản nháp; EXPERIENCE.md:873–879).

  Đây là ĐỈNH 2 của UJ-9. *Fix:* thêm hai dòng. Bị từ chối máy ảnh: `inline-message`, chọn ảnh từ máy, kèm W10. Gửi lỗi: giữ ảnh đã tải và lựa chọn, có Thử lại, báo trước rằng tải lại trang thì mất.
- **[low]** Web-3 Hồ sơ (lưu họ tên lỗi, trình duyệt đã chặn thông báo) và Web-14 khi không có điểm nào trong khoảng thời gian đã chọn chưa có trạng thái. Dòng "Lãnh đạo: không ô nhập ngoài bộ lọc" (EXPERIENCE.md:698) mâu thuẫn với Web-3, nơi Lãnh đạo sửa được họ tên và đổi mật khẩu (EXPERIENCE.md:131, 195). *Fix:* thêm hai dòng và ghi ngoại lệ Hồ sơ.

## 5. Visual reference coverage — strong

Đã kiểm: `mockups/web-density-options.html` có link và lời mô tả ở DESIGN.md:684 và EXPERIENCE.md:67, 90–98; phần lệch so với mock và câu "spine thắng" có ở cả hai file; không có hình mồ côi (`imports/` rỗng, `wireframes/` là của Mini App).

### Findings

- **[low]** Danh sách điểm lệch so với W-Mật độ bị tách làm hai, không trùng nhau. DESIGN kê Sider, mục menu, cỡ tiêu đề, chiều cao dòng (DESIGN.md:684). EXPERIENCE kê Sider, `web-action-panel`, nhãn nút đóng, tên tài khoản, số bộ lọc (EXPERIENCE.md:93–98). Người dựng đối chiếu mock phải đọc cả hai. *Fix:* gộp thành một danh sách ở EXPERIENCE và để DESIGN trỏ về.
- **[low]** Spine dẫn `.working/web-contract.md` làm nguồn (EXPERIENCE.md:1405, 1419, 1535, 1610). Đó là hợp đồng trước bước chưng cất và đã cũ: vẫn trỏ `.working/web-density-options.html` (web-contract.md:3) và "mục 74". *Fix:* dẫn memlog thay cho hợp đồng, hoặc ghi ở đầu hợp đồng là đã được spine thay thế.

## 6. Bloat & overspecification — thin

Đã đếm: các khối `### Web` của EXPERIENCE ≈ 23,3k từ (Copy Deck 4,6k; Component Patterns 4,4k; IA 2,6k; State 2,0k; Interaction 1,8k; Key Flows ≈ 3,6k); DESIGN phần Web ≈ 5,3k từ.

### Findings

- **[medium]** EXPERIENCE chép lại số đo của DESIGN:
  - Sider 240/72px (EXPERIENCE.md:489).
  - Màu dải đỏ, 6.91:1, cao 48px (EXPERIENCE.md:519, 521).
  - Vạch chia 360–520/400px (EXPERIENCE.md:524).
  - Dòng xen kẽ, `web-row-min`, chiều cao nút trong dòng (EXPERIENCE.md:530).
  - Chiều cao chip (EXPERIENCE.md:539).
  - `web-action-panel` 400px, nền, viền, bo (EXPERIENCE.md:591).

  Memlog cho thấy kiểu lặp này đã gây lệch điểm ngắt một lần. *Fix:* EXPERIENCE chỉ giữ hành vi; số đo thay bằng `{token}` hoặc câu "hình ở DESIGN".
- **[medium]** Cùng một quy tắc được viết ở 3–5 chỗ:
  - Cảnh báo đỏ: EXPERIENCE.md:136–140, 514–521, 697, 847–851, 1211; DESIGN.md:768, 1084, 1170.
  - Giao một lần: EXPERIENCE.md:806–810 chép lại 541–556.
  - Tiếp nhận và chuyển: EXPERIENCE.md:800–804 chép lại 572.
  - Nghiệm thu: EXPERIENCE.md:812–817 chép lại 558–568.
  - Chuyển trạng thái nguy hại: EXPERIENCE.md:831–838, bảng 741–742, và UJ-9.

  Ước khoảng 1,2–1,5k trong 1,8k từ của Interaction Primitives (Web) là lặp. *Fix:* Interaction Primitives chỉ giữ quy tắc chung cho nhiều component (bàn phím, phản hồi sau thao tác, chụp ảnh); phần còn lại thay bằng link.
- **[medium]** Bảng nhãn trạng thái Web có ở hai file, cả hai đều có cột màu và icon (DESIGN.md:1100–1126; EXPERIENCE.md:303–323), còn `web.status.*` trỏ về Voice and Tone. *Fix:* DESIGN giữ màu và icon, EXPERIENCE giữ chữ nhãn; mỗi file một bảng, nối nhau bằng tên trạng thái gốc.
- **[low]** Bảng "Đóng IA" (EXPERIENCE.md:231–257, 24 dòng) chỉ ánh xạ lại digest §2.2–2.5 sang màn. Người dựng không đọc bảng này. *Fix:* chuyển sang báo cáo kiểm hoặc memlog.
- **[low]** Bảng "Chi tiết Nhóm theo trạng thái" có ô dài 80–120 từ (EXPERIENCE.md:736, 741). Một đoạn văn bị nhét vào ô bảng. *Fix:* tách mỗi vai trò thành một bảng con (trạng thái → bước → nút → khóa).

## 7. Inheritance discipline — adequate

Đã kiểm: thuật ngữ với PRD §4 và digest §5.6–5.7, tên vai trò, tên component ở hai file, id Copy Deck, số W, điểm ngắt, menu, ai thấy dải đỏ, và các quyết định trong memlog. Tên component, id và số W khớp hết; điểm ngắt, menu và người thấy dải đỏ khớp ở cả hai spine và memlog.

### Findings

- **[high]** Nhánh lỗi UJ-9 của Mini App viết "Admin gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính" (EXPERIENCE.md:1056). Web lại ghi "Admin gỡ Cờ Đã xác nhận nhận 403; Story 12.18" (EXPERIENCE.md:742), và edge 2 của Web là gỡ một Cờ Chờ xác nhận, không báo Người gửi (EXPERIENCE.md:1105). Người dựng đọc cả hai sẽ làm quyền và thông báo ngược nhau. *Fix:* sửa dòng của Mini App thành "Cán bộ phụ trách gỡ Cờ Đã xác nhận"; ghi thêm rằng Admin gỡ Cờ Chờ xác nhận thì không có thông báo nào.
- **[medium]** Hai nhãn chỉ khác một chữ: "Bị từ chối" (Nhiệm vụ Declined, `warning`, `circle-x`) và "Đã từ chối" (Phản ánh Rejected, `status-rejected`, `circle-x`) (DESIGN.md:1110, 1119). Chúng cùng icon và cùng hiện trên Chi tiết Nhóm. "Bị từ chối" lại đúng là nhãn mà Mini App đã bỏ (EXPERIENCE.md:87). *Fix* (gắn với W12): đổi một trong hai, ví dụ Declined thành "Người nhận từ chối" với icon `user-x`.
- **[medium]** Ở Chi tiết Nhóm, `web.page.titles` đặt tiêu đề `web-header` là tên Loại phản ánh (EXPERIENCE.md:1404), trong khi `web-page-header` cũng là tên Loại phản ánh ở `{typography.h1}` (EXPERIENCE.md:498; DESIGN.md:832, 1086, 1134). Kết quả là hai tiêu đề 26px giống nhau xếp chồng. Điều này cũng phạm quy tắc "dưới 15 ký tự" ("Đổ rác, xà bần trái phép" có 24 ký tự) và làm câu "tiêu điểm tới `h1`" không rõ là tiêu đề nào (EXPERIENCE.md:935). *Fix:* ở trang chi tiết, `web-header` hiện tên mục menu cha; `web-page-header` là `h1` duy nhất.
- **[medium]** Một điểm "Cần chốt" đã được ngầm chốt mà không có số W: khi Nhóm nguy hại, dòng phối hợp ngoài hệ thống vẫn giao được (EXPERIENCE.md:551, Story 12.14 "Cần chốt" 1). Điều này trái với UJ-9 bước 5 "bước Phân luồng và giao khóa" (EXPERIENCE.md:1092). *Fix:* thêm W15, hoặc sửa UJ-9 cho khớp.
- **[low]** Cách viết Mức gợi ý chưa thống nhất: "Mức gợi ý: Cao" (EXPERIENCE.md:327, 1428) và "Mức gợi ý Cao" (DESIGN.md:1128). *Fix:* chọn một cách.
- **[low]** Cột phải của Lãnh đạo: DESIGN ghi "chỉ có Nhiệm vụ và ba mốc" (DESIGN.md:1135), EXPERIENCE thêm "Gợi ý phân luồng dạng đọc" (EXPERIENCE.md:554, 591). *Fix:* sửa DESIGN theo EXPERIENCE.
- **[low]** EXPERIENCE đã chốt `web-compare` là route riêng (EXPERIENCE.md:560, memlog), nhưng DESIGN vẫn để "`Modal` toàn màn hoặc route riêng" và tả lớp phủ cho trường hợp `Modal` (DESIGN.md:900, 1138). *Fix:* DESIGN theo EXPERIENCE.

## 8. Shape fit — adequate

Đã kiểm: thứ tự section chuẩn của DESIGN còn nguyên; EXPERIENCE đủ tám section mặc định cộng Inspiration và Responsive; `### Web` đứng cuối mọi section; Components và Key Flows dùng `### Web — …` đúng như hợp đồng.

### Findings

- **[medium]** Phần "Phạm vi" của DESIGN viết "Phần Web nằm ở tiểu mục Web cuối mỗi section; mọi đoạn khác là Mini App" (DESIGN.md:670). Nhưng các giả định A11–A17 của Web lại nằm trong Sổ giả định của Mini App (DESIGN.md:1208–1214). Người tách phần Web theo `### Web` sẽ mất A11–A17, trong khi W3, W11, W12 trỏ tới chúng. *Fix:* chuyển A11–A17 xuống `### Web` của Open Questions, hoặc sửa câu Phạm vi.
- **[low]** Ở "Chi tiết theo component", mỗi component chỉ mở đầu bằng một dòng tên trong dấu `` ` `` (ví dụ EXPERIENCE.md:514, 523), không phải heading. Người dựng hay AI không có mốc để nhảy tới khối của một component. *Fix:* dùng `#### web-alert-band`… (đổi cả phần Mini App cho đồng bộ, nếu chấp nhận).

## Mechanical notes

- Token: DESIGN có 946 tham chiếu `{…}`, EXPERIENCE có 54, tất cả đều resolve. Chỗ duy nhất có vẻ hỏng là `bordered={false}` ở DESIGN.md:1059, nhưng đó là JSX, không phải token. 20 màu đều là hex 6 chữ số; Web không thêm màu nào.
- Component: 20 `web-*` trùng nhau ở frontmatter, văn xuôi DESIGN và bảng EXPERIENCE. `web-heading` là token chữ, không phải component.
- Copy Deck: 141 id `web.*` đã định nghĩa; không có id nào được dùng mà chưa định nghĩa. 33 id chỉ xuất hiện ở chỗ định nghĩa, vì văn xuôi dùng nhãn nguyên chữ (ví dụ `web.btn.receive`); không sai.
- W1–W14 khớp nhau ở EXPERIENCE.md:1612–1627, DESIGN.md:1220–1225 (W3, W11, W12, W14) và web-contract §8. EXPERIENCE.md:1625 (W12) ghi "(§5)", tức §5 của web-contract; trong spine đây là tham chiếu treo.
- Điểm ngắt khớp nhau (DESIGN.md:870–880; EXPERIENCE.md:1235–1240): từ 1200px là bố cục máy tính (Admin và Lãnh đạo chỉ cam kết từ 1366px), 768–1199px một cột rộng tối đa 720px (Cán bộ phường), dưới 768px là `web-mobile-shell`.
- Menu ba vai trò khớp memlog ↔ IA ↔ `web.menu.*`. Người thấy dải đỏ (Admin toàn phường, Cán bộ phường trong phạm vi, Lãnh đạo không) khớp ở DESIGN, EXPERIENCE và digest §2.2, §2.5, §6.3.
- Bộ lọc Hàng chờ có bốn ô `Select` cao 44px trong khoảng 368px dùng được của danh sách 400px (DESIGN.md:1093), tức ≈ 86px mỗi ô cho các nhãn như "Đơn vị chủ trì gợi ý". Một hàng không đủ chỗ. Nên ghi cách xuống dòng, hoặc gom vào một nút "Lọc".
- Nhãn trạng thái tiếng Việt trái với digest §5.5 ("giữ nguyên tiếng Anh"), nhưng memlog ghi việc này là `(decision)` chứ không phải `(override)`. Nên ghi thêm một `(override)` để nguồn gốc khớp nhau.
- DESIGN frontmatter không có `sources:` (EXPERIENCE thì có). Việc này nằm ngoài phần Web và có từ trước.
- Kiểm bằng script: `.working/check-polish-*.py` không dùng; các script tạm nằm ở scratchpad (resolve token, đối chiếu id, tính bảng màu Ant).
