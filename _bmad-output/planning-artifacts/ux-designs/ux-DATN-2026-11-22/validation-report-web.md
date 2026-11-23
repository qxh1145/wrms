# Validation Report — WRMS (Web cho cán bộ)

- **DESIGN.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/DESIGN.md` (tiểu mục Web)
- **EXPERIENCE.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md` (tiểu mục Web)
- **Run at:** 2026-11-23

> **Ghi chú triage.** Báo cáo này ghi nguyên kết quả hai reviewer. Các finding được triage sau báo cáo; bảng triage nằm ở [reconcile-web-reviews.md](reconcile-web-reviews.md) (đang viết, có thể chưa có).
>
> Quyết định của chủ dự án ngày 23/11: (1) reflow cho mọi vai trò (Accessibility H2, W3); (2) bỏ kéo vạch chia `Splitter` và bỏ đổi độ rộng cột bảng (H5); (3) giữ `Popover` thông báo dưới chuông, dựng thành hộp thoại không chặn có quản lý tiêu điểm (H5); (4) Cờ Đã xác nhận chỉ Cán bộ phụ trách gỡ được (PRD §4.1), áp cho finding high của Inheritance discipline.

## Overall verdict
Phần Web dùng được làm hợp đồng cho kiến trúc và story-dev. Về cơ học nó gần như sạch: 1.000 tham chiếu token đều resolve, 141 id `web.*` đều được định nghĩa, 20 component `web-*` trùng tên ở hai spine, W1–W14 khớp nhau, điểm ngắt và menu khớp memlog. Trạng thái và hành vi được viết sâu hiếm thấy. Tuy vậy còn bốn chỗ sẽ khiến người dựng làm sai hoặc phải đoán: (a) hai spine tả `web-routing-table` khác nhau; (b) `web-action-panel` nằm trong khung phải 726px của Hàng chờ, đúng màn đỉnh UJ-2, mà chưa có bố cục; (c) bảng theme Ant Design bỏ sót các màu chữ tự suy (chữ mờ trong ô nhập 1.70:1, chữ mô tả 2.83:1, nút khóa hiện khác spine); (d) Mini App và Web nói ngược nhau về việc Admin gỡ Cờ Đã xác nhận. EXPERIENCE phần Web (≈ 23k từ) lặp cùng một quy tắc ở 3–5 chỗ và chép lại số đo của DESIGN; kiểu lặp này đã gây lệch điểm ngắt một lần (memlog "(change) Thống nhất khoảng màn"), nên Bloat là mục duy nhất ở mức thin.

Lens Accessibility làm đổi bức tranh: 1 critical, 8 high và phán quyết "chưa sẵn sàng để dựng". Critical là một lệnh không hoàn tác được: ở `web-compare`, Enter trên nút "Ảnh tiếp theo" cũng chạy Duyệt, làm Nhóm xong và báo 3 Người gửi khi cán bộ chưa so xong; Kết thúc xử lý nguy hại trên điện thoại cũng không có bước xem lại. Reviewer bác ngoại lệ W3: 1.4.10 không miễn theo vai trò, và tỷ lệ hiển thị Windows 125–150% đã đưa laptop văn phòng xuống dưới 1366 CSS px mà không cần phóng to; màn Lãnh đạo đã có sẵn bố cục một cột của Cán bộ phường, chỉ Hàng chờ và Quản trị của Admin phải làm thêm. Các high còn lại: điều hướng bàn phím ở hai đỉnh UJ-2 và UJ-10 bị quy tắc URL và tiêu điểm phá; mặc định Ant Design (màu chữ tự suy, vòng tiêu điểm ô nhập, `Popover` là tooltip, `Splitter` không có bàn phím, bậc tiêu đề, chiều cao cố định không xuống dòng) trượt AA; bảng Gợi ý phân luồng không có tên ô. Nên xử lý nhóm critical/high trước khi dựng Figma. Sau gộp trùng: 62 finding (1 critical, 11 high, 23 medium, 27 low).

## Category verdicts
- Flow coverage — adequate
- Token completeness — adequate
- Component coverage — adequate
- State coverage — adequate
- Visual reference coverage — strong
- Bloat & overspecification — thin
- Inheritance discipline — adequate
- Shape fit — adequate
- Accessibility (lens thêm) — 1 critical, 8 high, 12 medium, 11 low

## Findings by severity

### Critical (1)
**[Accessibility]** — C1. Lệnh không hoàn tác được có thể bị kích hoạt nhầm ở Nghiệm thu và Kết thúc xử lý nguy hại (§ EXPERIENCE § Component Patterns Web web-compare; § Interaction Primitives Web (Phản hồi sau thao tác; Chất thải nguy hại); .memlog.md; WCAG 3.3.4, 2.1.1)
Anh Minh dùng bàn phím, Tab tới nút "Ảnh tiếp theo" của cột Sau và nhấn Enter để lật ảnh. Bộ bắt Enter cấp màn coi tiêu điểm "không ở ô chữ" nên Duyệt chạy cùng lúc: Nhiệm vụ cuối được duyệt, Nhóm sang Đã xử lý xong, 3 Người gửi nhận thông báo kèm ảnh, trong khi anh chưa so xong. Cùng lỗi xảy ra khi Enter trên "Các lần nộp trước (N)" hay "Trả lại…", và với người dùng trình đọc màn hình ở chế độ duyệt. Trên điện thoại, Kết thúc xử lý nguy hại chỉ có hai radio sát nhau và một nút Ghi; chọn nhầm "hiện trường sạch" là Nhóm xong và Người gửi được báo ngay, không có bước xem lại. Spine tự đặt quy tắc "chỉ hỏi lại khi việc không hoàn tác được", nhưng Duyệt làm Nhóm xong cũng không hoàn tác được.
Fix: (không chạm nghiệp vụ) Bỏ Enter cấp màn ở `web-compare`; Duyệt chỉ chạy khi chính nút Duyệt được kích hoạt. Trong `web-modal`, Enter chỉ gửi biểu mẫu khi tiêu điểm ở ô nhập một dòng hoặc ở nút chính (hành vi `<form>` gốc). Khi Nhiệm vụ đang nghiệm thu là Nhiệm vụ mở cuối cùng, đặt một dòng hệ quả ngay trên nút ("Duyệt xong, Nhóm sang Đã xử lý xong và 3 Người gửi được báo."). Nút Kết thúc xử lý nguy hại mang kết luận đang chọn trong nhãn ("Ghi Kết thúc: hiện trường sạch") kèm dòng hệ quả; muốn chắc hơn thì thêm `web-modal` xác nhận chỉ cho kết luận "hiện trường sạch".


### High (11)
**[Accessibility]** — H1. URL giữ trạng thái cộng "trang mới thì tiêu điểm tới h1" kéo tiêu điểm khỏi danh sách và chip; split view chọn theo tiêu điểm (§ EXPERIENCE § Accessibility Floor Web; § Component Patterns web-split-view, web-table, web-filter-chips; § IA Web; § Interaction Primitives Web; WCAG 2.4.3, 3.2.1, 2.1.1)
Bộ quản lý tiêu điểm theo route thường bám mọi thay đổi URL. Chị Phương (UJ-10, đỉnh) bấm Space trên chip "Chưa đọc": URL đổi query, tiêu điểm nhảy lên h1 "Nhiệm vụ", trình đọc đọc lại tiêu đề, chị phải Tab lại qua Sider và thanh đầu trang để tới bảng. Ở Hàng chờ (UJ-2), mỗi lần chị Hà nhấn ↓ thì URL đổi Nhóm, tiêu điểm rời `listbox`, ↓ tiếp theo hết tác dụng. Kể cả khi không mất tiêu điểm, chọn theo tiêu điểm làm mỗi ↓ tải lại khung phải (ảnh gốc, không có ảnh thu nhỏ) và mở Phản ánh đại diện, tức ghi một lượt xem SM-1 cho mọi Nhóm lướt qua; trình đọc màn hình cũng bị ngắt liên tục.
Fix: Ghi rõ: chỉ khi **đường dẫn** đổi (sang màn khác) tiêu điểm mới tới h1; đổi query (bộ lọc, trang, sắp, Nhóm đang chọn) thì tiêu điểm đứng yên và kết quả đọc qua `web.sr.table-result`. Ở `web-split-view`: ↑/↓ chỉ di chuyển tiêu điểm (kích hoạt thủ công), Enter hoặc Space mới chọn Nhóm và tải khung phải; hoặc giữ chọn theo tiêu điểm nhưng trễ khoảng 400 ms sau phím cuối. Lượt xem SM-1 chỉ ghi khi Nhóm thật sự được chọn: đổi thời điểm ghi lượt xem là **chạm nghiệp vụ** (SM-1, FR-38), cần chủ PRD duyệt.

**[Accessibility]** — H2. W3: màn Admin và Lãnh đạo không reflow (§ DESIGN § Layout & Spacing Web, § Open Questions Web W3; EXPERIENCE § Accessibility Floor Web, § Responsive & Platform Web, web-mobile-shell; WCAG 1.4.10, 1.4.4)
Không cần người dùng phóng to mới gặp: laptop 1920×1080 đặt tỷ lệ hiển thị Windows 150% chỉ còn 1280 CSS px; máy 1366×768 ở 125% còn 1093 CSS px. Chị Phương phóng 200% trên laptop 1366: còn 683 CSS px, Sider 240px cộng danh sách tối thiểu 360px để lại khoảng 80px cho khung chi tiết; cả trang cuộn ngang, dải đỏ và thanh đầu trang dính chiếm thêm chiều cao. Đây là trượt AA thật, không phải ngoại lệ 1.4.10 cho phép (chỉ bảng dữ liệu, bản đồ, biểu đồ được cuộn hai chiều, và chỉ trong chính chúng).
Fix: (không chạm nghiệp vụ) Áp điểm ngắt của Cán bộ phường cho **mọi vai trò**: từ 1200px bố cục máy tính; 768–1199px một cột; dưới 768px `web-mobile-shell`. Admin: dưới 1200px `web-split-view` thành danh sách → Chi tiết Nhóm (liên kết quay lại giữ dòng đang chọn); bảng Quản trị cuộn ngang **bên trong khung bảng**, trang không cuộn ngang. Giữ "chỉ cam kết dùng trên điện thoại cho Cán bộ phường" như phạm vi sản phẩm; đổi W3 thành "đã làm reflow, không cam kết trải nghiệm điện thoại cho Admin và Lãnh đạo".

**[Accessibility]** — H3. Bảng ghi đè theme bỏ sót các token chữ và bóng Ant Design tự suy (§ DESIGN § Components Web — Ant Design 6 theme; § Elevation & Depth Web; § Do's and Don'ts Web; EXPERIENCE web-filter-chips; WCAG 1.4.3, 1.4.11)
Spine chỉ đặt `colorText`, `colorTextSecondary`; Ant Design vẫn suy `colorTextTertiary` (45%) và `colorTextQuaternary` (25%) từ `ink`. Chữ mờ "Chọn Người nhận" trong ô `Select` của bảng phân luồng (nhãn nhìn thấy duy nhất trong ô) đạt 1.70:1; dòng quy tắc mật khẩu ở Web-2 nếu dựng bằng `Form.Item extra`, chữ mô tả của `Empty`, icon nút đóng `Modal`, nút xóa ô chọn, icon lịch của `DatePicker` đạt 2.82:1. `Segmented`: mục đang chọn là nền trắng trên rãnh `#FFFCF5`, tách nhau nhờ `boxShadowTertiary` (đã đối chiếu); tắt mọi bóng thì còn 1.02:1, giữ bóng thì trái "phẳng". (Gộp finding Token completeness "token chữ alias" (high) và Component coverage "`Segmented`" (low) của rubric; rubric thêm: nút khóa của Ant dùng `colorTextDisabled` trên `colorBgContainerDisabled`, không phải 4.97:1 như spine viết.)
Fix: Thêm vào bảng theme: `colorTextPlaceholder`, `colorTextDescription`, `colorTextTertiary`, `colorIcon` = `{colors.ink-secondary}` (6.44:1 trên trắng); `colorIconHover` = `{colors.ink}`; để `colorTextQuaternary` chỉ cho chữ khóa (được miễn). Rubric đề xuất thêm `colorTextDisabled` = `{colors.ink-secondary}`, `colorBgContainerDisabled` = `{colors.line}` để nút khóa khớp spine. Bỏ `Segmented` khỏi `web-filter-chips`, chỉ dùng `Tag.CheckableTag` (hoặc nút tự dựng) có viền `accent` và dấu tích. Kiểm toàn bộ bằng `theme.getDesignToken()` kèm danh sách cặp này và thêm chúng vào bảng tương phản Web.

**[Accessibility]** — H4. Vòng tiêu điểm "2px accent cách mép 2px" chưa thực thi được cho ô nhập, ô chọn, ô ngày; dễ mất ở chế độ tương phản cao của Windows (§ DESIGN § Components Web — Ant Design 6 theme (Vòng tiêu điểm), § Do's and Don'ts Web; EXPERIENCE § Accessibility Floor Web; mock web-density-options.html; WCAG 2.4.7, 1.4.11)
Ant Design dùng hai cơ chế: nút, radio, checkbox, mục menu vẽ `outline` màu `colorPrimaryBorder`; còn `Input`, `Select`, `DatePicker`, `Input.TextArea` không có outline, chỉ đổi viền 1px sang `colorPrimary` và thêm quầng `controlOutline` (suy từ `#F5EDE6`, 1.16:1). Ô Lý do của Trả lại… hay ô Hạn chót khi có tiêu điểm chỉ khác lúc thường 1.48:1. Tiêu đề cột sắp được (`th` có `tabIndex` 0, đã đối chiếu) không có kiểu tiêu điểm riêng. Ở `forced-colors` của Windows mọi `box-shadow` bị bỏ: quầng ô nhập và vạch chọn kiểu `inset` trong mock mất hẳn.
Fix: Ghi tên token cụ thể: `colorPrimaryBorder` = `{colors.accent}`, `lineWidthFocus` = 2 (nút, radio, checkbox, menu, chip); `controlOutline` = `{colors.accent}`, `controlOutlineWidth` = 2 (ô nhập, ô chọn, ô ngày). Thêm quy tắc dự phòng toàn cục `:focus-visible { outline: 2px solid accent; outline-offset: 2px }` cho phần tử tự dựng và `th` sắp được; trong dải đỏ `outline-color: #FFFFFF`. Vạch dòng đang chọn và vạch mục menu dựng bằng `border`, không bằng `box-shadow`; thêm `outline: 2px solid transparent` để chế độ tương phản cao vẽ được vòng tiêu điểm.

**[Accessibility]** — H5. Danh sách "giữ mặc định Ant Design" mâu thuẫn với hành vi spine bắt buộc (§ EXPERIENCE § Inspiration & Anti-patterns Web; § Component Patterns (web-notification-popover, web-split-view, web-table); § Accessibility Floor Web; WCAG 2.1.1, 2.5.7, 4.1.2)
(Đã đối chiếu mã nguồn v6 trừ chỗ ghi khác.) `Popover` render `role="tooltip"` và không quản lý tiêu điểm: nội dung nằm cuối `body`, Tab từ chuông không vào được danh sách thông báo, nên bàn phím không tới được "Xem tất cả" và trang Thông báo (không có mục menu riêng). Thanh kéo của `Splitter` có `role="separator"`, `aria-valuenow` nhưng không có `tabIndex`, không có phím mũi tên. `Table` không có đổi độ rộng cột; spine vừa ghi "kéo mép tiêu đề" vừa ghi "chỉnh qua menu của tiêu đề cột", cả hai đều phải tự dựng. Sắp cột chỉ nhận Enter, chu kỳ mặc định tăng → giảm → **bỏ sắp**, khác "bấm lại đảo chiều". `Menu` dùng `role="menu"`/`menuitem`, không đặt `aria-current` (chưa đối chiếu).
Fix: Sửa câu "giữ mặc định": giữ `Modal`, `Drawer`, `Select`, `Form`; tự bổ sung cho `Popover` thông báo (vai trò `dialog` không chặn, tiêu điểm vào dòng đầu khi mở, ↑/↓, Esc trả về chuông), hoặc đơn giản hơn: chuông mở thẳng trang Thông báo ở mọi cỡ màn. Theo YAGNI, bỏ kéo vạch chia của `Splitter` và bỏ đổi độ rộng cột: mất hai việc tự dựng và hai rủi ro 2.1.1/2.5.7; nếu giữ vạch chia thì thêm `tabIndex` và ←/→. Đặt `sortDirections: ['ascend','descend']` cho mọi cột. Menu xem M10.

**[Accessibility]** — H6. Bậc tiêu đề Ant Design ánh xạ theo cỡ chữ sẽ sinh sai thẻ h1–h5 (§ DESIGN § Typography Web; § Components Web — Khung trang, Chi tiết Nhóm; EXPERIENCE web-action-panel Đọc; WCAG 1.3.1, 2.4.6)
`Typography.Title level={n}` render đúng thẻ `<hn>`. Để có tiêu đề trang 26px, dev dùng cấp 2, nên mọi trang không có `<h1>`; số liệu `web-stat-card` (30px) nếu dựng bằng cấp 1 thành `<h1>` "12". Bước "Mức cuối" chữ 16/600 là cấp 5, mâu thuẫn "tiêu đề cấp ba". Ở Chi tiết Nhóm, `web-header` và `web-page-header` cùng in tên Loại phản ánh cỡ `h1`: hai h1 trùng chữ. Người dùng trình đọc màn hình nhảy theo tiêu đề (cách đi nhanh nhất trong màn quản trị dày) gặp cấu trúc vô nghĩa. (Gộp finding Inheritance discipline "hai tiêu đề 26px giống nhau ở Chi tiết Nhóm" (medium) của rubric.)
Fix: Tách cỡ khỏi bậc: `fontSizeHeading1` = 26 (h1 trang), `fontSizeHeading2` = 20, `fontSizeHeading3` = 17, `fontSizeHeading4` = 16; số liệu `display` là chữ thường có kiểu riêng, không phải tiêu đề. Mỗi trang đúng một h1 (ở `web-page-header` khi có, nếu không thì ở `web-header`; khi đó tiêu đề `web-header` không phải thẻ tiêu đề); ở trang chi tiết `web-header` hiện tên mục menu cha (rubric). Khung phải Hàng chờ: tiêu đề Nhóm là h2; "Việc cần làm" h2, các bước h3.

**[Accessibility]** — H7. Bảng Gợi ý phân luồng: ô trong dòng không có tên, nhóm radio xuyên dòng không dựng được, lỗi theo ô không có quy tắc, ô Hạn chót tràn trên điện thoại (§ EXPERIENCE § Component Patterns Web web-routing-table, § Interaction Primitives Web (Giao Nhiệm vụ một lần); DESIGN § Components Web — Chi tiết Nhóm và thao tác; WCAG 1.3.1, 4.1.2, 2.4.6, 3.3.1, 1.4.10)
Spine không đặt tên đọc cho từng ô; Tab qua bảng nghe "combobox, Chọn Người nhận" ba lần, không biết là của Phòng nào, dễ gán nhầm người cho nhầm Đơn vị (UJ-8, ba dòng). `radiogroup` "Đơn vị chủ trì" bọc các radio ở các `td` khác nhau thì không đặt được vai trò ARIA mà không phá ngữ nghĩa bảng. Bấm "Giao N Nhiệm vụ" khi dòng thiếu Hạn chót: spine chỉ nói "lỗi tại ô của dòng đó", không nói tiêu điểm đi đâu, không có câu lỗi trong Copy Deck. Bảng chọn của `DatePicker` có cột giờ rộng khoảng 450px, tràn khung 320px trên điện thoại của Cán bộ phường.
Fix: (không chạm nghiệp vụ) Tên đọc từng ô ghép tên Đơn vị và cột: "Người nhận cho Phòng Văn hóa - Xã hội", "Hạn chót cho …", "Chọn Phòng … để giao", "Chủ trì: Phòng …" (thêm id vào `web.sr.*`). Radio chủ trì là `input type="radio"` gốc cùng `name`, trình duyệt tự cho ↑/↓; bỏ chữ `radiogroup`. Bấm giao khi có lỗi: không gọi lệnh, tiêu điểm tới ô lỗi đầu tiên, ô có `aria-invalid` và câu lỗi gắn `aria-describedby`, `inline-message` trên nút đếm "2 dòng còn thiếu thông tin"; thêm `web.err.need-assignee`, `web.err.need-deadline`, `web.err.deadline-past`. Ô Hạn chót cho gõ theo mẫu nhìn thấy ("dd/mm/yyyy hh:mm"); dưới 768px dùng `<input type="datetime-local">` gốc.

**[Accessibility]** — H8. Chiều cao cố định và chữ không xuống dòng của Ant Design phá 1.4.12 và reflow 320px (§ DESIGN § Typography Web; § Components Web (Nút trên Web, web-layout headerHeight, web-menu itemHeight, web-hazard-tag, web-modal); EXPERIENCE web-modal Ràng buộc; WCAG 1.4.12, 1.4.10)
Mặc định Ant Design: `Button` cao đúng `controlHeight` và `white-space: nowrap`; `Layout.Header` đặt `line-height` bằng chiều cao 64px; mục `Menu` cao cố định, `nowrap`, cắt chữ bằng dấu ba chấm; `Tag`, giá trị đã chọn của `Select` cũng `nowrap`. Ở 320px, chân hộp `web.modal.confirm-hazard-admin` có "Hủy" và "Xác nhận Cờ và chuyển" trên một hàng cần khoảng 250px trong khi lòng hộp còn khoảng 224px: nút tràn. Khi bật giãn chữ, tên và vai trò tài khoản hai dòng trong thanh đầu trang 64px chồng lên nhau; mục "Quy tắc phân luồng" bị cắt; `web-hazard-tag` "Cờ nguy hại chờ xác nhận" tràn khỏi dòng Hàng chờ.
Fix: Thêm quy tắc ghi đè chung: nút `height: auto; min-height: 44px; white-space: normal`; `Layout.Header` `height: auto; min-height: 64px; line-height: normal`; mục menu `height: auto; min-height: 44px; white-space: normal`, không ellipsis; `Tag` và `web-hazard-tag` được xuống dòng. Dưới 768px hàng nút của `web-modal` xếp dọc rộng hết hộp, nút chính ở dưới cùng. Thêm lượt kiểm bằng bookmarklet text-spacing ở 320px vào tiêu chí xong của từng màn Cán bộ phường.

**[Component coverage]** — web-routing-table có hai cấu tạo khác nhau (§ DESIGN.md:565, 1137; EXPERIENCE.md:543, 548–549, 862)
DESIGN: bớt dòng bằng nút icon cuối dòng, có `removeButtonSize`, danh sách cột không có ô chọn dòng. EXPERIENCE: cột đầu là ô chọn dòng, bỏ dòng bằng ô chọn, N trong "Giao N Nhiệm vụ" là số dòng đang chọn, Space bật tắt ô chọn. Memlog ghi "thêm/bớt dòng". Đây là màn của Story 12.6; hai người dựng sẽ làm ra hai thứ khác nhau.
Fix: Chọn một kiểu. Ô chọn dòng hợp với cách đếm N và cho chọn lại dòng vừa bỏ; sau đó sửa danh sách cột và frontmatter ở DESIGN theo.

**[Component coverage]** — web-action-panel chưa có bố cục trong khung phải của web-split-view (§ EXPERIENCE.md:499, 524, 591; DESIGN.md:1093)
Khung phải là "cùng nội dung Web-6", gồm cả `web-action-panel`. Ở 1366px khi Sider mở, khung phải rộng 726px; chia hai cột thì cột hiện trường còn 726 − 48 − 24 − 400 = 254px. Quy tắc xếp khung lên trên tính theo khung nhìn ("Dưới 1200px"), không theo khung chứa; DESIGN lại tả khung chi tiết là một cột với "hàng nút ở cuối". Đây là màn đỉnh UJ-2 và là màn duy nhất có mock.
Fix: Ghi rõ trong split view `web-action-panel` nằm cùng cột với hiện trường (trên hoặc dưới), quyết định theo bề rộng khung chứa; sửa cấu tạo `web-split-view` ở DESIGN theo.

**[Inheritance discipline]** — Mini App và Web nói ngược nhau về việc Admin gỡ Cờ Đã xác nhận (§ EXPERIENCE.md:742, 1056, 1105)
Nhánh lỗi UJ-9 của Mini App: "Admin gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính". Web: "Admin gỡ Cờ Đã xác nhận nhận 403; Story 12.18", và edge 2 của Web là gỡ một Cờ Chờ xác nhận, không báo Người gửi. Người dựng đọc cả hai sẽ làm quyền và thông báo ngược nhau.
Fix: Sửa dòng của Mini App thành "Cán bộ phụ trách gỡ Cờ Đã xác nhận"; ghi thêm rằng Admin gỡ Cờ Chờ xác nhận thì không có thông báo nào.


### Medium (23)
**[Accessibility]** — M1. Vùng live chồng nhau và message sau khi chuyển màn có thể không được đọc (§ EXPERIENCE web-split-view Đọc; bảng Thông báo ngắn (message); § Interaction Primitives Web; § Accessibility Floor Web; web-alert-band Đọc; WCAG 4.1.3)
Sau "Tiếp nhận và chuyển", trong vài trăm mili giây có ba nguồn cùng nói: `message` `web.msg.received`, `web.sr.queue-left` và tên option mới có tiêu điểm; NVDA thường chỉ đọc cái cuối. Sau Duyệt, tiêu điểm tới h1 rồi mới có `message`. Vùng chứa `message` được tạo ở lần gọi đầu, cùng lúc với nội dung, nên lần đầu thường không được đọc. Nếu `web-alert-band` gắn trong layout của route, mỗi lần chuyển trang nó gắn lại và `role="alert"` bị đọc lại, trái chính sách "một lần mỗi Cờ".
Fix: Một vùng `role="status"` và một vùng `role="alert"` gắn sẵn ở gốc ứng dụng (ngoài router), mọi câu đi qua đó. Mỗi thao tác chỉ một câu: gộp `web.msg.received` và `web.sr.queue-left` ("Đã tiếp nhận và chuyển cho {họ tên}. Còn 5 Nhóm. Đang chọn: …"). Khi lệnh dẫn sang màn khác, câu thành công đọc sau khi tiêu điểm tới h1 (trễ khoảng 500 ms) hoặc in thành dòng ngay dưới h1 (M2). Tập "Cờ đã đọc" lưu theo id Cờ trong `sessionStorage`.

**[Accessibility]** — M2. Thông tin chỉ có trong message tự biến mất (§ EXPERIENCE § Interaction Primitives Web; Copy Deck web.msg.completed, web.msg.assigned, web.msg.cancelled; UJ-5 đỉnh, UJ-9 đỉnh 2; WCAG 2.2.1)
Đỉnh UJ-5 là câu "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi". Thay đổi nhìn thấy trong trang chỉ là chip và Mốc; con số "3 Người gửi đã được báo" chỉ nằm trong `message` 5 giây. Người đọc chậm, người phóng to đang xem chỗ khác, người dùng trình đọc bị ngắt (M1) mất đúng thông tin của đỉnh.
Fix: Câu thành công nào mang thông tin riêng thì cũng in thành `inline-message` thông tin ngay dưới `web-page-header`, mất khi rời màn; hoặc thêm mốc "Đã báo kết quả cho 3 Người gửi" vào `timeline`. `message` giữ làm lớp phụ, dừng đếm khi rê chuột hoặc có tiêu điểm.

**[Accessibility]** — M3. Nút khóa bằng disabled gốc giấu lý do khóa với bàn phím (§ DESIGN § Components Web (Nút trên Web); EXPERIENCE web-action-panel Trạng thái và Đọc, § Interaction Primitives Web (Tiếp nhận và chuyển); WCAG 4.1.2, 3.3.1, 1.3.1)
`Button disabled` của Ant Design đặt thuộc tính `disabled`: nút rời thứ tự Tab, nên `aria-describedby` không bao giờ được đọc. Người dùng Tab qua bước Phân luồng và giao không nghe thấy nút "Giao" lẫn câu FR-53. Trong hộp Tiếp nhận và chuyển, nút chính khóa không lời giải thích. Mini App đã chốt `aria-disabled`; Web chưa ghi. (Gộp finding Component coverage "nút khóa `aria-disabled` hay `disabled`" (medium) của rubric.)
Fix: Như Mini App: `aria-disabled="true"`, vẫn nhận tiêu điểm, lý do đứng ngay dưới và gắn `aria-describedby`; bấm khi khóa thì không gọi lệnh, đọc lý do và đưa tiêu điểm tới phần còn thiếu. Hộp chọn người: để nút bấm được, bấm khi chưa chọn thì hiện lỗi "Chọn một Cán bộ phường." dưới danh sách.

**[Accessibility]** — M4. Biểu mẫu thiếu câu lỗi theo trường, dấu bắt buộc và quy tắc tiêu điểm tới lỗi (§ EXPERIENCE web-modal Trạng thái; Copy Deck Web (Hộp thoại, Câu lỗi); State Patterns Web; WCAG 3.3.1, 3.3.2, 3.3.3)
Copy Deck Web không có câu lỗi theo trường nào ngoài đăng nhập và vị trí. "(bắt buộc)" là chú thích cho người viết, chưa phải chữ trên nhãn. Anh Minh bấm "Trả lại" khi ô Lý do trống: dev tự viết "Vui lòng nhập!" hoặc dùng câu mặc định tiếng Anh của Ant Design Form (M11). Ở Kết thúc xử lý nguy hại trên điện thoại, thiếu ảnh, ảnh chưa có vị trí, chưa chọn kết luận đều chưa có câu; câu lỗi có thể nằm ngoài màn dưới dải đỏ dính.
Fix: Nhãn ghi "(bắt buộc)" ngay trong chữ nhãn; thêm `web.err.required-reason`, `web.err.required-note`, `web.err.need-photo`, `web.err.photo-no-location`, `web.err.need-conclusion`, `web.err.password-rule`, `web.err.password-mismatch`. Bấm gửi khi có lỗi thì tiêu điểm tới trường lỗi đầu tiên (cuộn có tính dải và thanh đầu trang, M12), trường có `aria-invalid` và câu lỗi gắn `aria-describedby`; nhiều lỗi thì thêm một dòng đếm ở đầu biểu mẫu.

**[Accessibility]** — M5. Đăng nhập và đổi mật khẩu chưa nêu hỗ trợ trình quản lý mật khẩu và dán (§ EXPERIENCE Foundation Web (Phiên), State Patterns Web, web-login; Copy Deck web.modal.session, web.err.login, web.err.login-locked; WCAG 3.3.8, 1.3.5, 3.3.1)
Không có `autocomplete`, không nói cho dán; tài khoản bị chặn 15 phút sau 5 lần sai, nên người gõ khó (run tay, mắt kém, mật khẩu ban đầu dài do Admin đặt) dễ bị khóa. Câu "một câu cho cả hai trường hợp" đúng về bảo mật nhưng chưa nói gắn với ô nào và tiêu điểm đi đâu. Biểu tượng hiện mật khẩu của `Input.Password` cần kiểm có nhận Tab không.
Fix: `autocomplete="username"`, `current-password`, `new-password`; không chặn dán; `web.err.login` gắn `aria-describedby` vào cả hai ô, cả hai `aria-invalid`, tiêu điểm về ô mật khẩu (đã xóa); `web.err.login-locked` nêu giờ mở lại ("Thử lại sau 08:27"). Nút hiện mật khẩu là `button` thật có nhãn "Hiện mật khẩu"/"Ẩn mật khẩu". Hộp đăng nhập lại cũng có các `autocomplete` này.

**[Accessibility]** — M6. Hết phiên: tiêu điểm sau khi đăng nhập lại, hộp chồng hộp, dữ liệu chỉ nằm trong bộ nhớ (§ EXPERIENCE Foundation Web (Phiên), State Patterns Web (Hết phiên), IA Web (Quy tắc lớp chồng); Copy Deck web.modal.session, web.err.session; WCAG 2.2.1, 2.4.3)
Hướng "hộp đăng nhập lại, giữ trang" là đúng. Còn thiếu: (a) đóng hộp đăng nhập lại khi bên dưới là một `web-modal` đang mở thì tiêu điểm về đâu; (b) "chữ đang gõ được giữ" chỉ đúng khi tab còn sống, trên Android mở camera dễ làm trình duyệt dỡ tab nền (M7); (c) không có cảnh báo trước khi hết hạn (8 giờ dưới 20 giờ nên không được miễn 2.2.1).
Fix: (không chạm nghiệp vụ, giữ 8 giờ) Đóng hộp đăng nhập lại thì tiêu điểm trả về đúng phần tử có tiêu điểm trước khi hết phiên. Chữ đang gõ trong `web-modal` và các bước của `web-action-panel` lưu nháp vào `sessionStorage` theo Nhóm, xóa khi lệnh thành công. Tùy chọn: khi còn 2 phút, `inline-message` "Phiên sẽ hết lúc 16:05" kèm nút "Tiếp tục làm việc".

**[Accessibility]** — M7. Chụp ảnh trên điện thoại: thiếu trạng thái khi camera bị từ chối hay bị hủy, vị trí hết giờ, tab bị dỡ (§ EXPERIENCE § Interaction Primitives Web (Chụp ảnh trên điện thoại); State Patterns Web; Copy Deck web.perm.capture, web.err.geo-denied, web.btn.capture; W10; WCAG 3.3.1, 3.3.3, 4.1.3, 2.1.1)
Chỉ có câu cho từ chối vị trí. Anh Minh ở bãi rác (UJ-9 đỉnh 2): trình duyệt đã chặn camera thì bấm "Chụp ảnh" không có gì xảy ra hoặc mở hộp chọn file, không câu nào giải thích. Geolocation ở chỗ khuất trả `TIMEOUT` hoặc `POSITION_UNAVAILABLE`: "đang lấy vị trí" quay mãi, nút Ghi khóa không lý do. `web.err.geo-denied` không nói cài đặt ở đâu. Nút "Chụp ảnh" dựng bằng input file ẩn `display:none` cộng một `div` bấm được thì không nhận bàn phím. Tab bị dỡ khi mở camera làm mất kết luận và ghi chú. (Gộp finding State coverage "thiếu hai trạng thái chụp ảnh" (medium) của rubric, gồm cả mất mạng khi gửi Kết thúc xử lý nguy hại hoặc gỡ Cờ.)
Fix: `label` hoặc `button` thật kích hoạt input (ẩn nhìn, không `display:none`). Thêm `web.err.camera-blocked` (kèm đường đi cài đặt cho Chrome Android và Safari iOS), `web.err.geo-timeout` có nút "Lấy lại vị trí" (`timeout` khoảng 15 giây), lý do khóa nút Ghi khi đang chờ vị trí. Lưu kết luận, ghi chú và `uploadId` đã tải vào `sessionStorage` trước khi mở camera, tải lại thì khôi phục; gửi lỗi thì giữ ảnh và lựa chọn, có Thử lại (rubric). Cho chọn ảnh từ thư viện khi camera bị chặn là **chạm nghiệp vụ** (NFR-7, W10).

**[Accessibility]** — M8. Bản đồ: danh sách thay thế còn là giả định; vị trí chụp Minh chứng chỉ có trên bản đồ nhỏ (§ EXPERIENCE web-map, § Accessibility Floor Web (Biểu đồ và bản đồ), web-compare Hành vi; Copy Deck web.sr.map; WCAG 1.1.1, 2.1.1, 1.3.1)
Nếu giả định bị bỏ, bàn phím và trình đọc không có cách nào mở Nhóm từ Bản đồ. Ở Nghiệm thu, kiểm Minh chứng chụp đúng chỗ là một phần việc quyết định, nhưng vị trí chụp chỉ là ghim trên bản đồ nhỏ: người không nhìn được bản đồ không kiểm được.
Fix: Bỏ `[ASSUMPTION]`, chốt danh sách điểm **nhìn thấy được** dưới bản đồ, áp cùng bộ lọc, mỗi dòng là liên kết mở Nhóm (dùng lại `web-list-row`). Ở `web-compare` và bản đồ nhỏ của Chi tiết Nhóm, thêm dòng chữ "Vị trí chụp cách điểm phản ánh khoảng 35 m" (tính ở client) cùng thời điểm chụp.

**[Accessibility]** — M9. web-compare: nút lật và bộ đếm đặt thẳng trên ảnh (§ DESIGN § Components Web — Chi tiết Nhóm và thao tác (Màn Nghiệm thu); frontmatter web-compare.flipControlColor; WCAG 1.4.11, 1.4.3)
Vùng ảnh nền `ink`, nhưng ảnh rộng ngang lấp gần hết chiều ngang; icon và chữ "1/3" màu kem rơi lên trời hay tường trắng của ảnh Minh chứng, còn khoảng 1:1.
Fix: Nút lật và bộ đếm có nền riêng: `ink` độ đục từ 0.7 (chữ kem 6.01:1 cả khi ảnh trắng; ở 0.6 chỉ còn 4.31:1), hoặc đặt ở dải dưới ảnh trên nền `ink` đặc (16.23:1).

**[Accessibility]** — M10. Landmark, menu và Sider thu gọn chưa có ngữ nghĩa (§ EXPERIENCE § Component Patterns Web (web-layout, web-menu, web-header), § Accessibility Floor Web; DESIGN § Components Web — Khung trang; WCAG 1.3.1, 2.4.1, 4.1.2, 1.4.13)
Spine chỉ đặt `region` cho dải và khung việc; chưa nói Sider là `nav` có tên, thanh đầu trang là `banner`, vùng chính là `main` (đích của liên kết bỏ qua). `Menu` nếu render `role="menu"` thì trình đọc chuyển sang chế độ ứng dụng, Tab rời menu sau mục đầu, mục đang chọn không có `aria-current="page"`. Sider thu gọn 72px chỉ còn icon; tên mục chỉ hiện bằng tooltip khi rê chuột.
Fix: `header` (banner), `nav aria-label="Menu chính"`, `main id` làm đích bỏ qua; dải đỏ đặt trước `header`. Menu dựng thành danh sách liên kết thường trong `nav` (hoặc ép `Menu` dùng `role` danh sách và tự đặt `aria-current="page"`); kiểm bằng NVDA. Sider thu gọn: tooltip hiện cả khi có tiêu điểm và Esc tắt được; hoặc không cho thu gọn ở ≥ 1200px.

**[Accessibility]** — M11. Chuỗi mặc định tiếng Anh của Ant Design và dayjs (§ EXPERIENCE Foundation Web (Ngôn ngữ và giờ), § Voice and Tone Web; DESIGN § Components Web — Ant Design 6 theme; WCAG 3.1.2, 3.3.2)
Không đặt `ConfigProvider locale={viVN}` thì `Table` hiện "No data", tooltip "Click to sort ascending", `aria-description` "sortable"; `Pagination` "/ page", "Go to"; `DatePicker` tên tháng, "Today", "OK"; câu lỗi mặc định của `Form` bằng tiếng Anh. Trang khai báo `lang="vi"` nên trình đọc đọc các chữ này bằng giọng Việt; cũng trái quy tắc "không chữ tiếng Anh" của spine.
Fix: Ghi vào bảng theme: `ConfigProvider locale={viVN}`, `dayjs.locale('vi')`, định dạng "DD/MM/YYYY · HH:mm" như `timeline`; `Form` dùng câu lỗi của Copy Deck (M4); rà chuỗi mặc định còn sót khi dựng.

**[Accessibility]** — M12. Dải đỏ, thanh đầu trang và chân dính chiếm khung nhìn khi phóng to hoặc xoay ngang (§ DESIGN frontmatter web-alert-band.position: sticky, § Elevation & Depth Web; EXPERIENCE § Accessibility Floor Web, web-compare (Chân màn cố định); WCAG 2.4.11, 1.4.10)
Spine nêu đúng yêu cầu "không được che điều khiển đang có tiêu điểm" nhưng không nêu cách. Ở 683 CSS px, câu `web.band.one` xuống hai, ba dòng, dải cao khoảng 100px; cộng thanh đầu trang 64px là khoảng 40% khung nhìn cao 384px. Trên điện thoại xoay ngang (cao khoảng 360px), dải, thanh đầu trang và chân `web-compare` dính cùng lúc.
Fix: `scroll-padding-top` bằng chiều cao thật của dải cộng thanh đầu trang (đo bằng `ResizeObserver`), `scroll-padding-bottom` cho chân dính. Khung nhìn thấp dưới khoảng 500px: chỉ dải còn dính, thanh đầu trang và chân `web-compare` thành tĩnh. Dải dài thì rút gọn ở khung hẹp (giữ "Cảnh báo đỏ · 1 Nhóm…" và liên kết Xem).

**[Flow coverage]** — UJ-4, UJ-6, UJ-8 chỉ là nhánh phụ trên Web; phía web của UJ-3 không đánh số bước (§ EXPERIENCE.md:1116, 1144–1168)
Ba hành trình đầy đủ trong PRD chỉ là nhánh `[ASSUMPTION]`, không có ĐỈNH; phía web của UJ-3 là một đoạn văn. Người dựng không biết khoảnh khắc nào phải làm cho tốt.
Fix: Đánh dấu ĐỈNH cho UJ-8 (Giao 3 Nhiệm vụ, rồi Ghi kết quả) và UJ-4 (Chấp nhận lý do → Giao lại); tách UJ-3 thành các bước đánh số; hoặc ghi ở "Web — Quy ước" rằng để chúng ở mức nhánh là cố ý.

**[Flow coverage]** — Bảy chức năng Web trong digest không có hành trình nào đi qua (§ digest §2.2–2.3; EXPERIENCE.md:1116)
Admin quyết định Ảnh bị gắn cờ trên Nhóm đã Received/In Progress (thay đổi scp 22/11, chỉ có bộ lọc ở Web-5); chuyển lại quyền phụ trách (FR-18, Story 4.11); gắn Cờ nguy hại bằng tay (Story 12.16); Cán bộ phụ trách gỡ Cờ bằng ảnh mới chụp trên điện thoại (Story 12.17–12.18, đường chụp ảnh rủi ro nhất, W10); Cán bộ phụ trách Đóng Ngoài thẩm quyền; sửa Loại phản ánh (Story 12.7); đổi Hạn chót (chỉ có câu "anh nên dùng").
Fix: Thêm 3–4 nhánh ngắn có bước đánh số, ưu tiên "anh Minh gỡ Cờ tại hiện trường trên điện thoại" và "chị Hà loại Ảnh bị gắn cờ ở Nhóm đã chuyển".

**[Component coverage]** — message của Ant Design có hành vi nhưng không có đặc tả hình (§ EXPERIENCE.md:510, 868)
Theme đặt `boxShadow` = `none`, nên hộp `message` trắng nằm trên nền `#FFFCF5` (1.02:1) không có viền. Nó còn cố định ở mép trên, đè lên `web-alert-band` đang dính.
Fix: Thêm mục ở DESIGN (viền `{colors.line}`, hoặc nền `{colors.ink}` như `snackbar`) và đặt `message` dưới dải đỏ.

**[Component coverage]** — Ảnh đầu tiên trong dòng Hàng chờ không có đặc tả hình (§ EXPERIENCE.md:196, 1249; DESIGN.md:488–503, 1094)
`web-list-row` không có ảnh nhỏ, không có cỡ, góc bo hay vị trí; mock B cũng không vẽ. Quy tắc `alt` của ảnh này nằm ở Accessibility L6.
Fix: Thêm token ảnh nhỏ, ví dụ 56px bo `{rounded.md}` như `photo-tile.errorRowThumb`, hoặc bỏ ảnh khỏi IA.

**[State coverage]** — Web-16 đến Web-20 không có dòng trạng thái riêng; Web-15 thiếu hai trường hợp (§ EXPERIENCE.md:690–730; digest 9.C)
Danh mục: Lĩnh vực thí điểm không ẩn được thì ẩn nút hay khóa kèm lý do? Đơn vị xử lý: ẩn một Đơn vị còn Nhiệm vụ đang mở thì sao? Quy tắc phân luồng: lỗi kiểm dữ liệu. Cài đặt: giá trị không hợp lệ. Dữ liệu ẩn: rỗng, mục sắp hết 90 ngày. Web-15: trùng tên đăng nhập, Admin tự khóa mình.
Fix: Thêm 6–8 dòng trạng thái; câu chữ thêm vào Copy Deck.

**[Bloat & overspecification]** — EXPERIENCE chép lại số đo của DESIGN (§ EXPERIENCE.md:489, 519, 521, 524, 530, 539, 591)
Sider 240/72px; màu dải đỏ, 6.91:1, cao 48px; vạch chia 360–520/400px; dòng xen kẽ, `web-row-min`, chiều cao nút trong dòng; chiều cao chip; `web-action-panel` 400px, nền, viền, bo.
Fix: EXPERIENCE chỉ giữ hành vi; số đo thay bằng `{token}` hoặc câu "hình ở DESIGN".

**[Bloat & overspecification]** — Cùng một quy tắc được viết ở 3–5 chỗ (§ EXPERIENCE.md:136–140, 514–521, 541–572, 697, 800–851, 1211; DESIGN.md:768, 1084, 1170)
Cảnh báo đỏ: 5 chỗ ở EXPERIENCE, 3 chỗ ở DESIGN. Giao một lần: 806–810 chép lại 541–556. Tiếp nhận và chuyển: 800–804 chép lại 572. Nghiệm thu: 812–817 chép lại 558–568. Chuyển trạng thái nguy hại: 831–838, bảng 741–742 và UJ-9. Ước khoảng 1,2–1,5k trong 1,8k từ của Interaction Primitives (Web) là lặp.
Fix: Interaction Primitives chỉ giữ quy tắc chung cho nhiều component (bàn phím, phản hồi sau thao tác, chụp ảnh); phần còn lại thay bằng link.

**[Bloat & overspecification]** — Bảng nhãn trạng thái Web có ở cả hai file (§ DESIGN.md:1100–1126; EXPERIENCE.md:303–323)
Cả hai bảng đều có cột màu và icon, còn `web.status.*` trỏ về Voice and Tone.
Fix: DESIGN giữ màu và icon, EXPERIENCE giữ chữ nhãn; mỗi file một bảng, nối nhau bằng tên trạng thái gốc.

**[Inheritance discipline]** — "Bị từ chối" và "Đã từ chối" chỉ khác một chữ (§ DESIGN.md:1110, 1119; EXPERIENCE.md:87)
Nhiệm vụ Declined (`warning`, `circle-x`) và Phản ánh Rejected (`status-rejected`, `circle-x`) cùng icon, cùng hiện trên Chi tiết Nhóm. "Bị từ chối" lại đúng là nhãn Mini App đã bỏ.
Fix: (gắn với W12) Đổi một trong hai, ví dụ Declined thành "Người nhận từ chối" với icon `user-x`.

**[Inheritance discipline]** — Một điểm "Cần chốt" đã được ngầm chốt mà không có số W (§ EXPERIENCE.md:551, 1092; Story 12.14)
Khi Nhóm nguy hại, dòng phối hợp ngoài hệ thống vẫn giao được (Story 12.14 "Cần chốt" 1). Điều này trái với UJ-9 bước 5 "bước Phân luồng và giao khóa".
Fix: Thêm W15, hoặc sửa UJ-9 cho khớp.

**[Shape fit]** — Giả định A11–A17 của Web nằm trong Sổ giả định của Mini App (§ DESIGN.md:670, 1208–1214)
Phần Phạm vi viết "Phần Web nằm ở tiểu mục Web cuối mỗi section; mọi đoạn khác là Mini App". Người tách phần Web theo `### Web` sẽ mất A11–A17, trong khi W3, W11, W12 trỏ tới chúng.
Fix: Chuyển A11–A17 xuống `### Web` của Open Questions, hoặc sửa câu Phạm vi.


### Low (27)
**[Accessibility]** — L1. Liên kết trong dòng chữ chỉ phân biệt bằng màu (§ DESIGN § Components (text-link), § Components Web — Ant Design 6 theme; WCAG 1.4.1)
Liên kết trong câu chữ `ink` chỉ đạt 3.08:1 so với chữ quanh nó (sát ngưỡng G183), trong dòng phụ `ink-secondary` chỉ 1.19:1; gạch chân chỉ khi rê, không khi có tiêu điểm.
Fix: Liên kết đứng riêng (Xem tất cả, quay lại) giữ như hiện tại; liên kết nằm trong đoạn chữ (`web.err.merged`, câu trong `inline-message`) luôn gạch chân; mọi liên kết gạch chân khi có tiêu điểm.

**[Accessibility]** — L2. Chip lọc: vai trò, tên đọc và dấu tích (§ EXPERIENCE web-filter-chips; Copy Deck web.sr.chip; WCAG 4.1.2, 2.5.3, 1.4.1)
`Tag.CheckableTag` render `role="checkbox"`, `aria-checked`, chỉ nhận Space (đã đối chiếu), khác "nút `aria-pressed`" của spine. Tên đọc "Lọc chưa đọc, 2 Nhiệm vụ" không chứa nguyên chuỗi nhìn thấy "Chưa đọc 2"; nếu bỏ dấu tích thì trạng thái bật chỉ còn màu và độ đậm.
Fix: Chấp nhận `checkbox` của `CheckableTag` và sửa câu Đọc; tên đọc bắt đầu bằng chữ nhìn thấy ("Chưa đọc 2, lọc Nhiệm vụ"); chốt dấu tích, bỏ `[ASSUMPTION]`.

**[Accessibility]** — L3. Lãnh đạo: ẩn nút là đúng; tên khung "Việc cần làm" thì sai (§ EXPERIENCE web-action-panel Ràng buộc, Copy Deck web.sr.action-panel, web.panel.steps; DESIGN § Do's and Don'ts Web; WCAG 2.4.6, 1.3.1)
Ẩn hẳn nút thay vì khóa xám là lựa chọn tốt cho trợ năng (không có nút chết trong thứ tự Tab); 3.2.3 và 3.2.4 đạt. Nhưng với Lãnh đạo, khung vẫn tên "Việc cần làm" (nhìn và đọc) dù không có việc nào.
Fix: Với Lãnh đạo đổi tên khung thành "Theo dõi" và thêm chữ "Chỉ xem" cạnh vai trò ở `web-header`.

**[Accessibility]** — L4. Lớp phủ không che dải đỏ: chuột bấm được Xem khi hộp đang mở, bàn phím thì không (§ DESIGN § Elevation & Depth Web (A15); WCAG 2.1.1)
Chị Hà đang gõ lý do trong `web.modal.reject`, bấm nhầm Xem trên dải còn sáng: trang chuyển, lý do mất; người dùng bàn phím thì không tới được Xem.
Fix: Lớp phủ che cả dải (dải vẫn đọc được dưới lớp phủ); Cờ mới trong lúc hộp mở vẫn báo qua `role="alert"`. Hoặc giữ dải trên lớp phủ nhưng đặt `inert` khi có hộp.

**[Accessibility]** — L5. Tiêu đề tab trình duyệt còn là giả định (§ EXPERIENCE § Accessibility Floor Web; WCAG 2.4.2)
Dòng "tiêu đề tab trình duyệt đổi theo trang" vẫn gắn `[ASSUMPTION]`.
Fix: Chốt dạng "{tiêu đề trang} · WRMS"; Chi tiết Nhóm thêm Loại phản ánh và Khu vực; hộp hết phiên không đổi tiêu đề tab.

**[Accessibility]** — L6. Ảnh nhỏ trong dòng làm tên option dài; ảnh hiện trường trên Web chưa có quy tắc alt (§ EXPERIENCE IA Web (Web-4), web-split-view Đọc; WCAG 1.1.1)
Ảnh đầu tiên của mỗi dòng nằm trong `option` nên kéo dài tên đọc; ảnh ở khung chi tiết chưa có mẫu `alt`. Hình của ảnh nhỏ nằm ở Component coverage (rubric).
Fix: Ảnh trong dòng `alt=""`; ảnh ở khung chi tiết và Chi tiết Nhóm `alt` theo mẫu `web.sr.compare` ("Ảnh 1 trên 3 của Phản ánh đại diện, 14/11/2026 · 06:40").

**[Accessibility]** — L7. Biểu đồ và ô số liệu (§ EXPERIENCE web-chart, web-stat-card; DESIGN web-chart (nhiều trạng thái [ASSUMPTION]); WCAG 1.3.1, 1.4.11, 2.4.4)
Chưa nói bảng số liệu thay thế có nhìn thấy được không, ô số liệu chưa có tên đọc đủ, và cột chồng nhiều trạng thái có hai trạng thái cùng hex ("Đã gửi" và "Ngoài thẩm quyền").
Fix: Bảng số liệu thay thế là `table` nhìn thấy được qua nút "Xem dạng bảng", không chỉ dành cho trình đọc; ô số liệu là liên kết có tên đủ ("12 Nhóm Đang xử lý, tháng 11"); cột chồng có khe trắng 2px giữa các đoạn.

**[Accessibility]** — L8. Phân trang (§ EXPERIENCE web-table (phân trang 20 dòng); WCAG 1.3.1, 4.1.2)
Phân trang chưa có ngữ nghĩa và quy tắc tiêu điểm sau khi đổi trang.
Fix: `Pagination` nằm trong `nav aria-label="Phân trang"`, trang hiện tại `aria-current="page"`; sau khi đổi trang tiêu điểm ở lại nút trang (H1) và `web.sr.table-result` đọc kết quả.

**[Accessibility]** — L9. Âm báo và thông báo trình duyệt (§ EXPERIENCE web-alert-band (khối mời); WCAG 1.4.2)
Mỗi Cờ mới có một âm báo; chưa nêu độ dài, có lặp không và cách tắt.
Fix: Âm báo ngắn dưới 3 giây, không lặp; Hồ sơ (Web-3) có công tắc tắt âm báo riêng với thông báo trình duyệt.

**[Accessibility]** — L10. Nhãn đỏ đặc và nút chính cam đất gần như cùng độ sáng (§ DESIGN § Colors Web; mock web-density-options.html; WCAG 1.4.1 (tham khảo), 3.2.4)
`#A33224` và `#B4481F` chỉ chênh 1.28:1; người mù màu đỏ–lục thấy `web-hazard-tag` (viên đặc chữ trắng) giống nút chính và thử bấm. Spine đã chọn không thêm hex.
Fix: Giữ hex; dựa vào hình: viên nhãn có icon tam giác bắt buộc, không có con trỏ tay, bo `full` khác nút bo `md`; xác nhận bằng giả lập mù màu khi có key screen Figma.

**[Accessibility]** — L11. Cỡ chữ lớn trên iPhone không theo vào web (§ DESIGN § Typography Web; WCAG 1.4.4 (tiện dụng))
Không có dòng tương đương `-apple-system-body` của Mini App; 1.4.4 vẫn đạt qua zoom trình duyệt.
Fix: Màn Cán bộ phường dưới 768px dùng `font: -apple-system-body` ở gốc trên iOS Safari để chữ lớn trong iOS theo vào web; kiểm không vỡ bố cục ở 200%.

**[Flow coverage]** — UJ-2 bước 10 "Giao 1 Nhiệm vụ" không khớp bảng quy tắc (§ EXPERIENCE.md:1080; digest §3.6)
Quy tắc của Lĩnh vực Rác luôn thêm `TTCU`, và thêm `CA` khi có từ khóa "đổ trộm", nên bảng có sẵn ít nhất hai dòng đã chọn. Bước này không nói anh Minh bỏ chọn dòng nào.
Fix: Ghi anh bỏ chọn dòng TTCU, hoặc đổi thành "Giao 2 Nhiệm vụ".

**[Flow coverage]** — UJ-7 không có nhánh lỗi (§ EXPERIENCE.md:1118–1127)
Có tình huống áp dụng được: chị Thu chấp nhận đúng lúc anh Minh thu hồi thì gặp 409.
Fix: Thêm một dòng nhánh lỗi trỏ về `web.err.invalid-state`.

**[Token completeness]** — Chưa gán lineHeight của Ant Design (§ DESIGN.md:1036–1038)
Mặc định 1.5714 trong khi `{typography.body.lineHeight}` là 1.45; nhịp dòng khi dựng sẽ khác token.
Fix: Gán `lineHeight` 1.45 (và `lineHeightHeading*`), hoặc ghi rõ là chấp nhận mặc định Ant.

**[Token completeness]** — Frontmatter của component có giá trị là văn xuôi (§ DESIGN.md:406, 556, 574, 627)
`web-layout.designFrame`, `web-routing-table.extends: web-table`, `web-compare.labels`, `web-chart.multiStatus` là chuỗi chữ, không phải token; resolver sẽ nhận văn xuôi.
Fix: Chuyển sang key `note:` hoặc đưa xuống văn xuôi.

**[Token completeness]** — Bảng tương phản thiếu vòng tiêu điểm accent trên vùng ảnh ink của web-compare (§ DESIGN.md:778–789)
3.08:1, vừa đủ, nhưng chưa nêu.
Fix: Thêm một dòng vào bảng tương phản Web.

**[Component coverage]** — Bản đồ nhỏ ở Chi tiết Nhóm có hai tên (§ DESIGN.md:1135; EXPERIENCE.md:506)
DESIGN tả theo `map-pin`, EXPERIENCE xếp nó vào `web-map`.
Fix: Gọi một tên.

**[Component coverage]** — Khối mời và các khối của Cần xử lý chưa gắn component (§ EXPERIENCE.md:200, 518)
`web.band.invite` và các khối của Cần xử lý chưa gắn với component nào và chưa có hình.
Fix: Ghi rõ là `inline-message` biến thể thông tin kèm nút; tiêu đề khối dùng `{typography.h2}` trên `web-list-row`.

**[State coverage]** — Web-3 Hồ sơ và Web-14 thiếu trạng thái; quy tắc Lãnh đạo mâu thuẫn với Hồ sơ (§ EXPERIENCE.md:131, 195, 698)
Thiếu lưu họ tên lỗi và trình duyệt đã chặn thông báo (Web-3), không có điểm nào trong khoảng thời gian đã chọn (Web-14). Dòng "Lãnh đạo: không ô nhập ngoài bộ lọc" trái Web-3, nơi Lãnh đạo sửa được họ tên và đổi mật khẩu.
Fix: Thêm hai dòng và ghi ngoại lệ Hồ sơ.

**[Visual reference coverage]** — Danh sách lệch so với W-Mật độ bị tách làm hai (§ DESIGN.md:684; EXPERIENCE.md:93–98)
DESIGN kê Sider, mục menu, cỡ tiêu đề, chiều cao dòng; EXPERIENCE kê Sider, `web-action-panel`, nhãn nút đóng, tên tài khoản, số bộ lọc. Người dựng đối chiếu mock phải đọc cả hai.
Fix: Gộp thành một danh sách ở EXPERIENCE và để DESIGN trỏ về.

**[Visual reference coverage]** — Spine dẫn .working/web-contract.md đã cũ làm nguồn (§ EXPERIENCE.md:1405, 1419, 1535, 1610; web-contract.md:3)
Đó là hợp đồng trước bước chưng cất: vẫn trỏ `.working/web-density-options.html` và "mục 74".
Fix: Dẫn memlog thay cho hợp đồng, hoặc ghi ở đầu hợp đồng là đã được spine thay thế.

**[Bloat & overspecification]** — Bảng "Đóng IA" chỉ ánh xạ lại digest (§ EXPERIENCE.md:231–257)
24 dòng ánh xạ digest §2.2–2.5 sang màn; người dựng không đọc bảng này.
Fix: Chuyển sang báo cáo kiểm hoặc memlog.

**[Bloat & overspecification]** — Ô bảng "Chi tiết Nhóm theo trạng thái" dài 80–120 từ (§ EXPERIENCE.md:736, 741)
Một đoạn văn bị nhét vào ô bảng.
Fix: Tách mỗi vai trò thành một bảng con (trạng thái → bước → nút → khóa).

**[Inheritance discipline]** — Cách viết Mức gợi ý chưa thống nhất (§ EXPERIENCE.md:327, 1428; DESIGN.md:1128)
"Mức gợi ý: Cao" và "Mức gợi ý Cao".
Fix: Chọn một cách.

**[Inheritance discipline]** — Cột phải của Lãnh đạo được tả khác nhau (§ DESIGN.md:1135; EXPERIENCE.md:554, 591)
DESIGN ghi "chỉ có Nhiệm vụ và ba mốc", EXPERIENCE thêm "Gợi ý phân luồng dạng đọc".
Fix: Sửa DESIGN theo EXPERIENCE.

**[Inheritance discipline]** — DESIGN chưa theo quyết định web-compare là route riêng (§ DESIGN.md:900, 1138; EXPERIENCE.md:560)
EXPERIENCE và memlog đã chốt route riêng; DESIGN vẫn để "`Modal` toàn màn hoặc route riêng" và tả lớp phủ cho trường hợp `Modal`.
Fix: DESIGN theo EXPERIENCE.

**[Shape fit]** — Khối "Chi tiết theo component" không có heading (§ EXPERIENCE.md:514, 523)
Mỗi component chỉ mở đầu bằng một dòng tên trong dấu backtick; người dựng hay AI không có mốc để nhảy tới khối của một component.
Fix: Dùng `#### web-alert-band`… (đổi cả phần Mini App cho đồng bộ, nếu chấp nhận).


## Ghi chú gộp trùng
Năm finding của rubric được gộp vào Accessibility và không tính lại: Token completeness (token chữ alias, high) và Component coverage (`Segmented`, low) gộp vào H3; Component coverage (nút khóa `aria-disabled`, medium) gộp vào M3; State coverage (hai trạng thái chụp ảnh, medium) gộp vào M7; Inheritance discipline (hai tiêu đề ở Chi tiết Nhóm, medium) gộp vào H6.
Hai cặp liên quan nhưng giữ riêng vì nói về hai mặt khác nhau: ảnh nhỏ trong dòng Hàng chờ (Component coverage, hình) và L6 (`alt`); `message` (Component coverage, hình và vị trí) và M1/M2 (vùng live, tự biến mất).

## Mechanical notes
- Token: DESIGN có 946 tham chiếu `{…}`, EXPERIENCE có 54, tất cả đều resolve; `bordered={false}` ở DESIGN.md:1059 là JSX, không phải token. 20 màu đều là hex 6 chữ số; Web không thêm màu nào.
- Component: 20 `web-*` trùng nhau ở frontmatter, văn xuôi DESIGN và bảng EXPERIENCE. `web-heading` là token chữ, không phải component.
- Copy Deck: 141 id `web.*` đã định nghĩa, không id nào được dùng mà chưa định nghĩa. 33 id chỉ xuất hiện ở chỗ định nghĩa vì văn xuôi dùng nhãn nguyên chữ; không sai.
- W1–W14 khớp ở EXPERIENCE.md:1612–1627, DESIGN.md:1220–1225 và web-contract §8. EXPERIENCE.md:1625 (W12) ghi "(§5)", tức §5 của web-contract; trong spine đây là tham chiếu treo.
- Điểm ngắt khớp (DESIGN.md:870–880; EXPERIENCE.md:1235–1240). Menu ba vai trò khớp memlog ↔ IA ↔ `web.menu.*`; người thấy dải đỏ (Admin toàn phường, Cán bộ phường trong phạm vi, Lãnh đạo không) khớp DESIGN, EXPERIENCE và digest §2.2, §2.5, §6.3.
- Bộ lọc Hàng chờ có bốn `Select` cao 44px trong 368px dùng được của danh sách 400px (DESIGN.md:1093), ≈ 86px mỗi ô: một hàng không đủ chỗ. Nên ghi cách xuống dòng, hoặc gom vào một nút "Lọc".
- Nhãn trạng thái tiếng Việt trái digest §5.5 ("giữ nguyên tiếng Anh") nhưng memlog ghi là `(decision)`, không phải `(override)`. Nên thêm một `(override)` để nguồn gốc khớp nhau.
- DESIGN frontmatter không có `sources:` (EXPERIENCE thì có). Việc này nằm ngoài phần Web và có từ trước.
- Accessibility, đã kiểm và đạt: mọi cặp màu Web spine tự nêu khớp khi tính lại; vùng bấm 36–44px cách nhau ≥ 8px (2.5.8); không chỉ bằng màu (dải đỏ, `web-hazard-tag`, quá hạn, chưa đọc, mục menu và dòng đang chọn); chính sách live của dải đỏ; `web-modal` (`aria-modal`, bẫy tiêu điểm, trả tiêu điểm, Esc); liên kết bỏ qua; `table` thật có `scope` và `aria-sort`; lỗi không dùng `message`; giảm chuyển động; `lang="vi"`; không phím tắt một chữ cái.
- Accessibility, cần kiểm khi dựng (chưa đối chiếu mã nguồn): cách suy `colorTextPlaceholder`/`colorTextDescription`/`colorIcon`, quầng `controlOutline` của ô nhập, `role` của `Menu` và `message`, nút hiện mật khẩu có nhận Tab không, độ rộng bảng chọn `DatePicker` có giờ. Kiểm bằng `theme.getDesignToken()` và NVDA.

## Reviewer files
- `review-web-rubric.md`
- `review-web-accessibility.md`
