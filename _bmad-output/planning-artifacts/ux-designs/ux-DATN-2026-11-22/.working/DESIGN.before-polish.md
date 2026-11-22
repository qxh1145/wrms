---
name: WRMS Mini App Người dân
description: Zalo Mini App cho Người dân phường Hòa Xuân để gửi và theo dõi phản ánh hiện trường về môi trường sống. Hướng hình ảnh B "Giấy kem", chỉ light mode, dựng trên zmp-ui 1.11. Token chữ tính bằng rem, gốc 16px.
status: draft
created: 2026-11-22
updated: 2026-11-23
colors:
  # Màu nhấn duy nhất và chữ trên nó; phạm vi dùng ở § Colors (duyệt 23/11)
  accent: '#B4481F'
  on-accent: '#FFFFFF'
  # Nền và mặt
  surface-base: '#FFFCF5'
  surface-card: '#FFFFFF'
  surface-selected: '#FBEFE6'
  # Chữ
  ink: '#271C14'
  ink-secondary: '#6B5C4C'
  # Đường kẻ và viền
  line: '#EBE1CE'
  line-strong: '#E2D5BC'
  # Viền điều khiển nhập: 3.66:1 trên #FFFFFF, 3.57:1 trên #FFFCF5 (duyệt 23/11)
  border-input: '#94836F'
  # Trạng thái phản ánh; luôn đi kèm chữ và icon
  status-submitted: '#6B5C4C'
  status-received: '#256A72'
  status-in-progress: '#955800'
  status-completed: '#2A6A38'
  status-completed-surface: '#E6F1E6'
  status-rejected: '#A33224'
  # Ngoài thẩm quyền: cùng hex Đã gửi, phân biệt bằng icon và chữ (duyệt 23/11)
  status-closed: '#6B5C4C'
  # Cảnh báo; cũng là màu chip "Cần bổ sung thông tin" và nhãn nguy hại (duyệt 23/11)
  warning: '#8A3A1A'
  # [ASSUMPTION] nền khối nguy hại
  warning-surface: '#FFF7EE'
typography:
  display:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.875rem # 30px
    fontWeight: '600'
    lineHeight: '1.2'
  h1:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.625rem # 26px
    fontWeight: '600'
    lineHeight: '1.25'
  h2:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.0625rem # 17px
    fontWeight: '600'
    lineHeight: '1.3'
  body:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1rem # 16px
    fontWeight: '400'
    lineHeight: '1.45'
  body-strong:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1rem # 16px
    fontWeight: '600'
    lineHeight: '1.45'
  meta:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 0.875rem # 14px
    fontWeight: '400'
    lineHeight: '1.4'
  label:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 0.875rem # 14px
    fontWeight: '600'
    lineHeight: '1.2'
  button:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.0625rem # 17px
    fontWeight: '600'
    lineHeight: '1.2'
  button-hero:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.1875rem # 19px
    fontWeight: '600'
    lineHeight: '1.25'
  tab:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 0.8125rem # 13px
    fontWeight: '400'
    lineHeight: '1.2'
rounded:
  sm: 10px
  md: 12px
  lg: 14px
  full: 9999px
spacing:
  '1': 4px
  '2': 8px
  '3': 12px
  '4': 16px
  '5': 24px
  screen-margin: 24px
  section-gap: 28px
  row-padding-y: 14px
  tap-min: 44px
components:
  button-primary:
    background: '{colors.accent}'
    foreground: '{colors.on-accent}'
    radius: '{rounded.lg}'
    minHeight: 52px
    typography: '{typography.button}'
    disabledBackground: '{colors.line}'
    disabledForeground: '{colors.ink-secondary}'
  button-primary-hero:
    background: '{colors.accent}'
    foreground: '{colors.on-accent}'
    radius: '{rounded.lg}'
    minHeight: 72px
    padding: 14px 16px
    typography: '{typography.button-hero}'
    subtitle: '{typography.meta}'
    subtitleOpacity: '0.92'
    iconCircleSize: '{spacing.tap-min}'
    iconCircleBackground: '{colors.on-accent}'
    iconCircleOpacity: '0.2'
  button-secondary:
    background: '{colors.surface-card}'
    foreground: '{colors.ink}'
    border: '1px solid {colors.border-input}'
    radius: '{rounded.lg}'
    minHeight: 52px
    typography: '{typography.button}'
    pressedBackground: '{colors.surface-selected}'
  button-call:
    background: '{colors.surface-card}'
    foreground: '{colors.ink}'
    border: '1px solid {colors.border-input}'
    radius: '{rounded.lg}'
    minHeight: 52px
    typography: '{typography.button}'
    iconStroke: 1.6px
    layout: 'một cột, rộng hết vùng nội dung'
    gap: '{spacing.3}'
    numberText: '{typography.meta}'
    numberColor: '{colors.ink-secondary}'
    pressedBackground: '{colors.surface-selected}'
  text-link:
    foreground: '{colors.accent}'
    typography: '{typography.body-strong}'
    minHeight: '{spacing.tap-min}'
  top-bar:
    background: '{colors.surface-base}'
    foreground: '{colors.ink}'
    minHeight: 56px
    typography: '{typography.h2}'
    backButtonSize: '{spacing.tap-min}'
  bottom-tab-bar:
    background: '{colors.surface-base}'
    borderTop: '1px solid {colors.line}'
    itemMinHeight: 52px
    typography: '{typography.tab}'
    foreground: '{colors.ink-secondary}'
    foregroundActive: '{colors.accent}'
    fontWeightActive: '600'
    badgeBackground: '{colors.accent}'
    badgeForeground: '{colors.on-accent}'
    badgeRadius: '{rounded.full}'
  list-row:
    background: transparent
    borderBottom: '1px solid {colors.line}'
    paddingY: '{spacing.row-padding-y}'
    minHeight: 76px
    title: '{typography.body-strong}'
    meta: '{typography.meta}'
    metaColor: '{colors.ink-secondary}'
    iconBox: 44px
    iconBoxBorder: '1px solid {colors.line}'
    iconBoxRadius: '{rounded.md}'
    unreadDot: '{colors.accent}'
    unreadDotSize: 8px
    pressedBackground: '{colors.surface-selected}'
    reviewLabel: '{typography.meta}'
    reviewValue: '{typography.body}'
  status-chip:
    background: transparent
    typography: '{typography.label}'
    iconSize: 16px
    iconStroke: 1.6px
    infoNeededForeground: '{colors.warning}'
    hazardForeground: '{colors.warning}'
  status-chip-header-completed:
    background: '{colors.status-completed-surface}'
    foreground: '{colors.status-completed}'
    padding: 5px 12px 5px 8px
    radius: '{rounded.full}'
    typography: '{typography.label}'
  category-picker:
    domainRowMinHeight: 60px
    domainTitle: '{typography.body-strong}'
    domainTitleColor: '{colors.ink}'
    domainBorderBottom: '1px solid {colors.line}'
    iconBox: 44px
    iconBoxBorder: '1px solid {colors.line}'
    iconBoxRadius: '{rounded.md}'
    iconStroke: 1.6px
    optionMinHeight: 48px
    optionRadius: '{rounded.sm}'
    optionTypography: '{typography.body}'
    optionSelectedBackground: '{colors.surface-selected}'
    optionSelectedTypography: '{typography.body-strong}'
    radioSize: 22px
    radioBorder: '2px solid {colors.ink-secondary}'
    radioSelected: '{colors.accent}'
  wizard-progress:
    label: '{typography.body}'
    segmentHeight: 6px
    segmentGap: 6px
    segmentRadius: 3px
    segmentDone: '{colors.accent}'
    segmentTodo: '{colors.line-strong}'
  wizard-footer:
    background: '{colors.surface-base}'
    paddingTop: '{spacing.3}'
    paddingX: '{spacing.4}'
    paddingBottom: 18px
    reasonTypography: '{typography.meta}'
    reasonColor: '{colors.ink-secondary}'
    reasonIconSize: 16px
    reasonGap: '{spacing.2}'
    scrollHintHeight: '{spacing.4}'
    scrollHintColor: '{colors.surface-base}'
    maxHeightRatio: '0.25'
  photo-tile:
    radius: '{rounded.lg}'
    border: '1px solid {colors.line}'
    aspectRatio: '1'
    columns: '3'
    columnsNarrow: '2'
    narrowBelow: 360px
    gap: '{spacing.2}'
    removeButtonSize: '{spacing.tap-min}'
    removeButtonBackground: '{colors.surface-base}'
    removeButtonOpacity: '0.92'
    loadingOverlay: '{colors.surface-base}'
    loadingOverlayOpacity: '0.7'
    spinnerColor: '{colors.ink}'
    addTileBorder: '1px dashed {colors.border-input}'
    counter: '{typography.meta}'
    errorRowThumb: 56px
    errorRowThumbRadius: '{rounded.md}'
    errorRowBackground: '{colors.surface-base}'
    errorRowBorderBottom: '1px solid {colors.line}'
    errorText: '{colors.status-rejected}'
    errorTypography: '{typography.body}'
  text-input:
    background: '{colors.surface-card}'
    foreground: '{colors.ink}'
    placeholder: '{colors.ink-secondary}'
    border: '1px solid {colors.border-input}'
    borderFocus: '2px solid {colors.accent}'
    borderError: '2px solid {colors.status-rejected}'
    radius: '{rounded.sm}'
    minHeight: 48px
    typography: '{typography.body}'
    label: '{typography.body-strong}'
    helper: '{typography.meta}'
  map-pin:
    radius: '{rounded.lg}'
    border: '1px solid {colors.line}'
    minHeight: 280px
    pin: '{colors.accent}'
    pinHaloInner: '2px solid {colors.surface-card}'
    pinHaloOuter: '1px solid {colors.ink}'
    boundaryStroke: '2px dashed {colors.ink}'
    boundaryUnderlay: '4px solid {colors.surface-card}'
    sourceLabel: '{typography.meta}'
    sourceLabelColor: '{colors.ink-secondary}'
    controlSize: '{spacing.tap-min}'
    controlBackground: '{colors.surface-card}'
    controlBorder: '1px solid {colors.border-input}'
    controlRadius: '{rounded.md}'
    controlGap: '{spacing.2}'
  safety-note:
    background: transparent
    borderLeft: '3px solid {colors.accent}'
    padding: 4px 0 4px 14px
    iconSize: 20px
    iconColor: '{colors.warning}'
    title: '{typography.body-strong}'
    titleColor: '{colors.warning}'
    body: '{typography.body}'
    bodyColor: '{colors.ink}'
  safety-note-hazard:
    background: '{colors.warning-surface}'
    border: '1px solid {colors.warning}'
    borderLeft: '3px solid {colors.warning}'
    padding: 14px 16px
    iconSize: 24px
    iconColor: '{colors.warning}'
    title: '{typography.body-strong}'
    titleColor: '{colors.warning}'
    body: '{typography.body}'
    bodyColor: '{colors.ink}'
    actionsGap: '{spacing.3}'
  inline-message:
    background: transparent
    borderLeftError: '3px solid {colors.status-rejected}'
    borderLeftInfo: '3px solid {colors.ink-secondary}'
    borderLeftWarning: '3px solid {colors.warning}'
    padding: 4px 0 4px 14px
    iconSize: 20px
    title: '{typography.body-strong}'
    body: '{typography.body}'
    bodyColor: '{colors.ink}'
  before-after:
    columns: '2'
    stackBelow: 360px
    stackAtTextScale: '1.25'
    gap: '{spacing.3}'
    aspectRatio: 4/3
    radius: '{rounded.lg}'
    labelBackground: '{colors.surface-base}'
    labelBackgroundOpacity: '0.92'
    labelBefore: '{colors.ink}'
    labelAfter: '{colors.status-completed}'
    labelTypography: '{typography.label}'
    labelRadius: '{rounded.full}'
    caption: '{typography.meta}'
    captionColor: '{colors.ink-secondary}'
    errorBackground: '{colors.line}'
  image-viewer:
    background: '{colors.ink}'
    foreground: '{colors.surface-base}'
    controlSize: '{spacing.tap-min}'
    counter: '{typography.label}'
  timeline:
    markerSize: 32px
    markerPastBorder: '1.5px solid {colors.ink}'
    markerPastIcon: '{colors.ink}'
    markerCurrentBackground: 'màu status của trạng thái hiện tại, như chip'
    markerCurrentIcon: '{colors.surface-card}'
    connector: '2px solid {colors.line-strong}'
    title: '{typography.body-strong}'
    time: '{typography.meta}'
    timeColor: '{colors.ink-secondary}'
    itemMinHeight: '{spacing.tap-min}'
  rating:
    title: '{typography.h2}'
    starButtonSize: 48px
    starColor: '{colors.accent}'
    starStroke: 1.6px
    helper: '{typography.meta}'
    helperColor: '{colors.ink-secondary}'
  consent-block:
    stepLabel: '{typography.meta}'
    stepLabelColor: '{colors.ink-secondary}'
    title: '{typography.h1}'
    body: '{typography.body}'
    bodyColor: '{colors.ink}'
    phoneValue: '{typography.body-strong}'
    summaryGap: '{spacing.3}'
    summaryIconSize: 20px
    detailsToggleMinHeight: 48px
    detailsToggleTypography: '{typography.body-strong}'
    detailsToggleBorder: '1px solid {colors.line}'
    detailsHeading: '{typography.body-strong}'
    detailsBody: '{typography.body}'
  modal:
    background: '{colors.surface-card}'
    radius: '{rounded.lg}'
    padding: '{spacing.5}'
    title: '{typography.h2}'
    body: '{typography.body}'
    scrim: '{colors.ink}'
    scrimOpacity: '0.4'
    actionGap: '{spacing.3}'
    destructiveForeground: '{colors.status-rejected}'
  snackbar:
    background: '{colors.ink}'
    foreground: '{colors.surface-base}'
    radius: '{rounded.lg}'
    minHeight: 52px
    padding: '{spacing.3} {spacing.4}'
    margin: '{spacing.4}'
    typography: '{typography.body}'
    action: '{typography.body-strong}'
    actionForeground: '{colors.surface-base}'
    actionMinSize: '{spacing.tap-min}'
  skeleton:
    block: '{colors.line}'
    radius: '{rounded.sm}'
    lineHeight: 14px
    animation: none
---

# WRMS — DESIGN.md (Zalo Mini App cho Người dân)

> **Phạm vi.** Spine này chỉ phủ Zalo Mini App cho Người dân. Web (Admin, Cán bộ phường, Lãnh đạo) và app Flutter (Cán bộ phòng ban) chưa thiết kế; sẽ thêm qua Update mode.
>
> **Spine thắng hình.** Khi spine mâu thuẫn với Figma, mock hay wireframe, spine thắng.
>
> **Tham chiếu hình.**
> - **Figma** ([file Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC)): ba section [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) (13 frame), [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423) (12 frame), [Kiểm reflow 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2) (3 frame); hai trang [Foundations](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2) (biến, kiểu chữ, icon) và [Components](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) (component).
> - **`wireframes/`**: [`ia-2026-11-22.excalidraw`](wireframes/ia-2026-11-22.excalidraw) minh họa sơ đồ IA (bốn tab, hai ngăn xếp, yếu tố xuyên suốt); [`flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw) minh họa wireframe luồng gửi và theo dõi phản ánh. Cả hai là low-fi, vẽ trước các quyết định 23/11, chưa kiểm bằng mắt.
> - **`mockups/`**: [`directions-mini-app.html`](mockups/directions-mini-app.html), chỉ hướng B "Giấy kem" (lớp `.dir-b`) được chọn; hướng A, C, D là phương án bị loại.
> - Figma dùng Inter làm font đại diện; app thật dùng font hệ thống.
>
> Hành vi, câu chữ và trạng thái nằm ở [`EXPERIENCE.md`](EXPERIENCE.md).

## Brand & Style

WRMS Mini App là kênh của UBND phường Hòa Xuân để người dân báo rác, nước bẩn, mùi hôi, tiếng ồn, cống tắc và theo dõi đến khi xử lý xong. Người dân mở nó trong Zalo, nhưng phải nhận ra ngay đây là app của chính quyền phường, không phải một tính năng của Zalo.

Ba từ định hướng: **chuyên nghiệp, đơn giản, theo Human Interface Guidelines**. HIG ở đây là nguyên tắc, không phải hình thức: rõ ràng, tiết chế, phân cấp bằng chữ và khoảng trắng, vùng chạm từ 44px. Các nguyên tắc này áp lên component zmp-ui. Không bắt chước giao diện iOS trên Android: không công tắc kiểu iOS, không tiêu đề lớn co lại khi cuộn, không bộ icon SF Symbols.

Tông màu lấy cảm hứng từ Cổng Dịch vụ công quốc gia: ấm, nâu cam, nền kem. Hướng B dùng tông này ở mức tiết chế nhất. Màn gần như không tô màu: nền kem rất nhạt, chữ nâu đen, một màu nhấn cam đất. Danh sách là dòng kẻ mảnh, khoảng trắng rộng. Chất hành chính đến từ sự rành mạch, không từ họa tiết.

Nhận diện bằng chữ: tiêu đề lớn ở Trang chủ là "WRMS · Phường Hòa Xuân" (`{typography.display}`). Cá tính riêng: không dùng xanh Zalo, không dùng xanh dương của Cổng thông tin Đà Nẵng. Không logo (phường không có, WRMS không cần). Không Quốc huy, không logo hay hoa văn nguyên bản của các cổng tham khảo `[ASSUMPTION]`. Không họa tiết nào, kể cả họa tiết tự vẽ. Chỉ light mode.

**Icon.** Một bộ icon nét mảnh mã nguồn mở giấy phép MIT hoặc ISC, ví dụ Lucide (ISC). Nét 1.6px trên lưới 24. Chỉ nhúng icon dùng tới, không nhúng cả bộ (gói Mini App ≤ 10 MB). Không trộn hai bộ icon. Quy ước đã chốt trên Figma (Lucide): icon Lĩnh vực Thoát nước = `waves`, nút quay lại = `arrow-left`; 42 icon dùng tới nằm ở [Foundations](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

## Colors

Figma: [Foundations → WRMS / Color](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

Bảng màu là của hướng B, giữ nguyên hex đã chốt. Ba màu spine tự chọn (`border-input`, `status-closed`, `warning` cho chip "Cần bổ sung thông tin" và nhãn nguy hại) được duyệt ngày 23/11. Chữ trạng thái và chữ cảnh báo đều đạt WCAG AA trên nền dùng chúng.

| Token | Hex | Dùng cho | Không dùng cho |
| --- | --- | --- | --- |
| `accent` | `#B4481F` | Các chỗ liệt kê ở đoạn **Màu nhấn** dưới bảng, và chỉ các chỗ đó | Chữ tiêu đề, tên Lĩnh vực, chip trạng thái, icon trang trí, nền mảng |
| `on-accent` | `#FFFFFF` | Chữ và icon trên `accent` | — |
| `surface-base` | `#FFFCF5` | Nền mọi màn, thanh đầu trang, thanh tab, chân wizard | — |
| `surface-card` | `#FFFFFF` | Ô nhập, nút phụ, nút gọi, hộp thoại, nút điều khiển bản đồ | Thẻ bọc danh sách (danh sách không có khung) |
| `surface-selected` | `#FBEFE6` | Nền Loại phản ánh đang chọn; nền khi nhấn dòng danh sách, nút phụ, nút gọi | Hover, trạng thái phản ánh |
| `ink` | `#271C14` | Chữ chính, icon chính, nền `snackbar` và `image-viewer` | — |
| `ink-secondary` | `#6B5C4C` | Chữ phụ (thời điểm, Lĩnh vực, chú thích), chữ gợi ý trong ô nhập, tab chưa chọn, viền radio, chữ nút chính khi khóa | Tiêu đề, nhãn nút đang dùng được |
| `line` | `#EBE1CE` | Đường kẻ dưới dòng danh sách, viền khung icon, đường trên thanh tab, nền nút chính khi khóa, khối `skeleton` | Viền điều khiển nhập (không đủ 3:1) |
| `line-strong` | `#E2D5BC` | Đường nối dòng thời gian, đoạn chưa qua của thanh tiến độ | Viền điều khiển nhập |
| `border-input` | `#94836F` | Viền ô nhập, nút phụ, nút gọi, nút điều khiển bản đồ, viền nét đứt ô "Thêm ảnh" | Đường kẻ danh sách |
| `status-submitted` | `#6B5C4C` | Chip "Đã gửi" | — |
| `status-received` | `#256A72` | Chip "Đã tiếp nhận" | — |
| `status-in-progress` | `#955800` | Chip "Đang xử lý" | — |
| `status-completed` | `#2A6A38` | Chip "Đã xử lý xong", nhãn "Sau" trên ảnh | — |
| `status-completed-surface` | `#E6F1E6` | Nền chip Đã xử lý xong ở đầu Chi tiết phản ánh | Nền dòng danh sách |
| `status-rejected` | `#A33224` | Chip "Không được tiếp nhận"; chữ lỗi theo trường, viền ô nhập lỗi, viền trái khối báo lỗi, chữ nút phá hủy trong hộp thoại | — |
| `status-closed` | `#6B5C4C` | Chip "Ngoài thẩm quyền" (icon khác Đã gửi) | — |
| `warning` | `#8A3A1A` | Tiêu đề và icon khối lưu ý an toàn, viền và tiêu đề khối nguy hại, chip "Cần bổ sung thông tin", nhãn nguy hại, viền trái khối "Cán bộ cần thêm thông tin" | Lỗi nhập liệu |
| `warning-surface` | `#FFF7EE` | Nền khối nguy hại ở Chi tiết phản ánh `[ASSUMPTION]` | Khối lưu ý an toàn ở bước chọn Loại phản ánh (khối này không có nền) |

**Màu nhấn** (duyệt 23/11, thay câu cũ "chỉ ở nút chính và liên kết"). Cam đất `{colors.accent}` dùng ở đúng các chỗ sau, gom thành bốn nhóm:

- **Hành động:** nút chính, nút Gửi phản ánh, liên kết.
- **Điều khiển đang chọn hoặc đang dùng:** tab đang chọn, radio đã chọn, đoạn đã qua của thanh tiến độ, sao, viền ô nhập khi đang nhập, vòng tiêu điểm.
- **Chỉ báo cần chú ý:** huy hiệu số chưa đọc, chấm chưa đọc ở dòng thông báo, ghim bản đồ.
- **Lời nhắc an toàn:** viền trái khối lưu ý an toàn ở B1.

Ngoài danh sách này không tô cam đất. Tên Lĩnh vực đang mở dùng `{colors.ink}` (trạng thái mở thể hiện bằng mũi tên quay xuống và danh sách Loại hiện ra). Icon ghim cạnh địa chỉ và icon chuông ở dòng thông báo dùng `{colors.ink-secondary}`, không dùng cam đất như mock B.

**Viền ô nhập.** `{colors.line}` chỉ đạt 1.30:1 trên `#FFFFFF`, không đủ để thấy ranh giới ô nhập. `{colors.border-input}` nằm trong họ nâu của hướng B, giữa `{colors.ink-secondary}` và `{colors.line-strong}`, đạt ngưỡng 3:1 cho thành phần giao diện.

**Màu trùng.** `status-submitted`, `status-closed` và `ink-secondary` cùng hex. "Đã gửi" và "Ngoài thẩm quyền" phân biệt bằng chữ và icon khác hình (§ Components, Chip trạng thái).

**Tỷ lệ tương phản đã tính** (WCAG 2.x):

| Cặp | Tỷ lệ | Ngưỡng |
| --- | --- | --- |
| `ink` trên `surface-base` / `surface-card` / `surface-selected` | 16.23 / 16.63 / 14.73 | 4.5 |
| `ink-secondary` trên `surface-base` / `surface-card` / `surface-selected` | 6.29 / 6.44 / 5.70 | 4.5 |
| `ink-secondary` trên `line` (chữ nút chính khi khóa) | 4.97 | 4.5 |
| `accent` (liên kết, tab) trên `surface-base` / `surface-card` | 5.27 / 5.40 | 4.5 |
| `on-accent` trên `accent` | 5.40 | 4.5 |
| Phụ đề nút Gửi phản ánh (trắng 92%) trên `accent` | 4.81 | 4.5 |
| `status-submitted`, `status-closed` trên `surface-base` | 6.29 | 4.5 |
| `status-received` / `status-in-progress` / `status-rejected` trên `surface-base` | 6.06 / 5.58 / 6.74 | 4.5 |
| `status-completed` trên `surface-base` / `status-completed-surface` | 6.37 / 5.62 | 4.5 |
| `status-rejected` trên `surface-card` (lỗi ô nhập, nút phá hủy) | 6.91 | 4.5 |
| `warning` trên `surface-base` / `warning-surface` | 7.59 / 7.33 | 4.5 (chữ), 3 (viền khối nguy hại) |
| `surface-base` trên `ink` (`snackbar`, `image-viewer`) | 16.23 | 4.5 |
| Icon trắng trên mọi màu `status-*` (mốc hiện tại của dòng thời gian) | 5.72 – 7.78 | 3 |
| `accent` (radio đã chọn) trên `surface-selected` | 4.78 | 3 |
| `border-input` trên `surface-card` / `surface-base` | 3.66 / 3.57 | 3 |
| Vòng tiêu điểm `accent` trên `surface-base` / `surface-card` / `surface-selected` | 5.27 / 5.40 / 4.78 | 3 |
| Ghim `accent` trên viền sáng `surface-card` | 5.40 | 3 |
| `line-strong` trên `surface-base` (đường nối dòng thời gian, đoạn chưa tới) | 1.42 | Trang trí; thông tin nằm ở chữ |
| `line` trên `surface-base` (khung icon, `skeleton`) | 1.27 | Trang trí |

Ghim và nét ranh giới nằm trên nền bản đồ do thư viện vẽ, không tính được trước; viền kép ở § Components giữ ≥ 3:1 trên nền sáng lẫn tối (Open Questions 3).

Cấm: gradient trang trí, mảng màu lớn, màu nhấn thứ hai, nền màu cho chip trạng thái trong danh sách, chữ đặt trên lớp phủ trong suốt đè ảnh.

## Typography

Figma: [Foundations → 11 text style](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2). Figma dùng Inter làm font đại diện; app thật dùng font hệ thống (SF trên iPhone, Roboto trên Android).

Một chồng font hệ thống: `-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif`. Không nạp web font: gói Mini App giới hạn 10 MB, mỗi file 3 MB, và font hệ thống hiển thị đủ dấu tiếng Việt.

**Đơn vị.** Cỡ chữ tính bằng `rem`, gốc 16px (`html { font-size: 100% }`), để chữ co giãn theo cỡ chữ của webview. Cột px là giá trị tương đương ở cỡ mặc định, dùng cho Figma Variables.

| Token | Cỡ (rem / px) / đậm | Dùng cho |
| --- | --- | --- |
| `display` | 1.875 / 30 / 600 | Tiêu đề lớn duy nhất của Trang chủ: "WRMS · Phường Hòa Xuân" |
| `h1` | 1.625 / 26 / 600 | Tiêu đề Chi tiết phản ánh (tên Loại phản ánh), tiêu đề màn Xác nhận đã nhận, tiêu đề hai màn Đăng ký lần đầu |
| `h2` | 1.0625 / 17 / 600 | Tiêu đề mục ("Hiện trường trước và sau", "Tiến trình xử lý"), tiêu đề thanh đầu trang, tiêu đề hộp thoại |
| `body` | 1 / 16 / 400 | Thân, mục chọn Loại phản ánh, ô nhập, nội dung lưu ý, `snackbar` |
| `body-strong` | 1 / 16 / 600 | Tên dòng danh sách, tên Lĩnh vực, nhãn ô nhập, mốc dòng thời gian, liên kết |
| `meta` | 0.875 / 14 / 400 | Thời điểm, Lĩnh vực dưới tiêu đề, chú thích ảnh, bộ đếm ảnh, nguồn vị trí, dòng lý do ở chân wizard |
| `label` | 0.875 / 14 / 600 | Chữ chip trạng thái, nhãn Trước/Sau, bộ đếm ở `image-viewer` |
| `button` | 1.0625 / 17 / 600 | Nút chính, nút phụ, nút gọi |
| `button-hero` | 1.1875 / 19 / 600 | Nút Gửi phản ánh ở Trang chủ |
| `tab` | 0.8125 / 13 / 400, đang chọn 600 | Nhãn thanh tab dưới |

Quy tắc:

- Thân chữ từ 16px. Chữ 14px chỉ cho thông tin phụ và chip. Chữ 13px chỉ cho nhãn tab, luôn đi cùng icon.
- Đậm tối đa 600. Mock hướng B còn chỗ 700 (tên dòng danh sách, tab đang chọn); spine hạ về 600.
- Chữ phải co giãn theo cỡ chữ hệ thống của điện thoại (NFR-7). iOS: gốc thử dùng `font: -apple-system-body` để nhận Dynamic Type (cỡ mặc định của iOS là 17px, chấp nhận chênh 1px) `[ASSUMPTION: kiểm trên máy thật]`. Android: theo `textZoom` của webview Zalo.
- Nếu kiểm máy thật thấy webview Zalo không theo cỡ chữ hệ thống, Hồ sơ có mục "Cỡ chữ" ba mức nhân gốc: Chuẩn ×1.0, Lớn ×1.25, Rất lớn ×1.5 (hành vi ở `EXPERIENCE.md`).
- Không cắt chữ bằng dấu ba chấm ở tên Loại phản ánh, nhãn nút, nhãn trạng thái; chữ xuống dòng.
- Không viết hoa toàn bộ, không giãn chữ, không chữ nghiêng.

## Layout & Spacing

Figma: [Foundations → WRMS / Spacing](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2); khung [Mini App — 375](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-4) và [Mini App — 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-5).

Một cột, cuộn dọc. Khung thiết kế trên Figma 375 × 812. Thêm bản 320px cho Chi tiết phản ánh Đã xử lý xong và B3 Vị trí để kiểm reflow. Chiều rộng tối thiểu hỗ trợ 320px, không cuộn ngang.

Lề trái phải `{spacing.screen-margin}`. Giữa các mục lớn `{spacing.section-gap}`. Thang khoảng cách là `{spacing.1}` đến `{spacing.5}` (4 / 8 / 12 / 16 / 24px). Giá trị lẻ còn lại (đệm dòng 14px, đệm đáy chân wizard 18px, đệm chip 5px) là chi tiết riêng của component, ghi ở frontmatter, không phải bước của thang.

- **Danh sách:** các dòng nối liền, khoảng giữa dòng bằng 0, ngăn bằng một đường kẻ `{colors.line}`. Đầu danh sách có một đường kẻ trên.
- **Thanh đầu trang:** nút quay lại bên trái, tiêu đề giữa.
- **Chân wizard và thanh tab dưới:** cộng vùng an toàn đáy màn hình. Mô hình chân wizard ở `wizard-footer`.
- **Vùng chạm:** mọi điều khiển từ `{spacing.tap-min}` × `{spacing.tap-min}`, kể cả khi phần nhìn thấy nhỏ hơn (icon 20px, sao, nút bỏ ảnh).
- **Bản đồ** ở bước Vị trí rộng hết vùng nội dung, cao tối thiểu 280px `[ASSUMPTION]`.
- **Khi hẹp hoặc chữ lớn** (khung dưới 360px, hoặc cỡ chữ từ 125%): cặp ảnh trước/sau xếp một cột; lưới ảnh còn hai cột. Nút gọi luôn một cột ở mọi cỡ.

## Elevation & Depth

Phẳng. Không bóng đổ ở bất kỳ đâu. Phân cấp đến từ khoảng trắng, đường kẻ 1px và cỡ chữ.

Lớp chồng duy nhất:

- `wizard-footer` không đè lên nội dung; dải mờ `{spacing.4}` ở mép dưới vùng cuộn chỉ là gợi ý còn nội dung, không che điều khiển nào.
- `modal` và Sheet của zmp-ui: lớp phủ `{colors.ink}` 40% độ đục, không bóng `[ASSUMPTION]`.
- `image-viewer` phủ toàn màn nền `{colors.ink}`.
- `snackbar` nằm trên chân wizard hoặc thanh tab, không bóng; tách khỏi nền nhờ nền `{colors.ink}`.

## Shapes

Figma: [Foundations → WRMS / Radius](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

| Token | Giá trị | Dùng cho |
| --- | --- | --- |
| `rounded.lg` | 14px | Nút, ảnh hiện trường, ô ảnh, khung bản đồ, hộp thoại, `snackbar` |
| `rounded.md` | 12px | Khung icon Lĩnh vực, ảnh nhỏ ở hàng ảnh lỗi, nút điều khiển bản đồ |
| `rounded.sm` | 10px | Mục chọn Loại phản ánh, ô nhập `[ASSUMPTION cho ô nhập]`, khối `skeleton` |
| `rounded.full` | 9999px | Chip có nền (chỉ chip Đã xử lý xong ở đầu Chi tiết), huy hiệu số, nhãn Trước/Sau |

Dòng danh sách không có khung nên không bo. Khối lưu ý an toàn, khối nguy hại và `inline-message` vuông góc. Ảnh luôn theo góc khung chứa nó.

## Components

Component dựng trên zmp-ui 1.11. Spine chỉ nêu phần nhìn khác mặc định của zmp-ui; giá trị số nằm ở frontmatter. Hành vi ở `EXPERIENCE.md` § Component Patterns, cùng tên component. Mọi điều khiển có vòng tiêu điểm 2px `{colors.accent}` cách mép 2px khi nhận tiêu điểm từ bàn phím, công tắc hay trình đọc màn hình `[ASSUMPTION]`. Mặc định của zmp-ui bị ghi đè: chữ gợi ý trong ô nhập, nút trong `Modal` và `Snackbar`, màu `Spinner`, màu `BottomNavigation` theo các hàng dưới; không còn chỗ nào dùng xanh `#0068FF` của zmp-ui.

**Hình tham chiếu.** Figma: trang [Components](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) (21 component set, 11 component đơn); từng component quan trọng: [button-primary](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=4-12), [status-chip](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=6-70), [before-after](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=9-217), [safety-note](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=7-118), [bottom-tab-bar](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=5-118), [wizard-footer](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=5-162). Màn ghép từ component ở các section [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214), [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423), [Kiểm reflow 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2). Mock hướng B ([`mockups/directions-mini-app.html`](mockups/directions-mini-app.html)) chỉ còn làm gốc cho ba màn đầu tiên:

- Màn "Chi tiết phản ánh" Đã xử lý xong: `status-chip-header-completed`, `before-after`, `timeline`, `rating`, `top-bar`.
- Màn Trang chủ: `button-primary-hero`, `list-row`, `status-chip`, `bottom-tab-bar`. Mock ghi "Xin chào chị Lan"; spine thay bằng "WRMS · Phường Hòa Xuân".
- Màn "Gửi phản ánh" bước 1/4: `category-picker`, `wizard-progress`, `safety-note`, `button-primary`.
- Các component còn lại có hình trên Figma, chờ duyệt (Open Questions 1).

**Hành động**

- **Nút chính** (`button-primary`) — Nền `{colors.accent}`, chữ `{colors.on-accent}` theo `{typography.button}`, rộng hết vùng nội dung, bo `{rounded.lg}`. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}` (4.97:1). Biến thể **nút Gửi phản ánh** (`button-primary-hero`) ở Trang chủ: icon dấu cộng trong vòng tròn `{colors.on-accent}` 20% độ đục, tiêu đề `{typography.button-hero}`, phụ đề một dòng `{typography.meta}` trắng 92%: "Rác, nước, mùi hôi, tiếng ồn" `[ASSUMPTION]`.
- **Nút phụ** (`button-secondary`) — Nền `{colors.surface-card}`, viền `{colors.border-input}`, chữ `{colors.ink}`, cùng kích thước nút chính. Khi nhấn: nền `{colors.surface-selected}`. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}`. Biến thể phá hủy trong hộp thoại ("Bỏ", "Xóa"): chữ `{colors.status-rejected}`.
- **Nút gọi điện** (`button-call`) — Hình như nút phụ, thêm icon điện thoại nét mảnh bên trái. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}`. Nhãn gồm số và chức năng: "Gọi 115 · Cấp cứu", "Gọi 114 · Cứu nạn, cứu hộ", "Gọi 1022 · Tổng đài thành phố". Luôn xếp một cột rộng hết vùng nội dung, cách nhau `{spacing.3}`; không chia đôi hàng. Dưới nhóm nút: một dòng số điện thoại dạng chữ `{typography.meta}` `{colors.ink-secondary}` chọn được.
- **Liên kết** (`text-link`) — Chữ `{colors.accent}` theo `{typography.body-strong}`, không gạch chân, vùng chạm cao `{spacing.tap-min}`. Ví dụ: "Xem tất cả", "Mở lại".

**Khung màn**

- **Thanh đầu trang** (`top-bar`) — Nền `{colors.surface-base}`, không đường kẻ dưới. Nút quay lại icon `arrow-left` (Lucide) nét mảnh. Tiêu đề `{typography.h2}`. Không nút phải trừ khi màn cần.
- **Thanh tab dưới** (`bottom-tab-bar`) — zmp-ui `BottomNavigation`. Bốn mục: Trang chủ, Phản ánh, Thông báo, Hồ sơ (tiêu đề màn thứ hai vẫn là "Phản ánh của tôi"). Không hiện ở màn Xác nhận đã nhận. Icon nét mảnh 24px trên nhãn `{typography.tab}`. Mục đang chọn: icon và nhãn `{colors.accent}`, đậm 600. Mục chưa chọn: `{colors.ink-secondary}`. Huy hiệu số chưa đọc trên icon Thông báo: nền `{colors.accent}`, chữ `{colors.on-accent}` 13px, viền 2px màu nền thanh. Cỡ chữ lớn: nhãn xuống hai dòng.
- **Thanh tiến độ 4 bước** (`wizard-progress`) — Dòng chữ "Bước N/4 · tiêu đề bước" (`{typography.body}`, phần "Bước N/4" đậm 600). Bốn tiêu đề: "Chọn loại phản ánh", "Ảnh và mô tả", "Vị trí", "Xem lại và gửi". Dưới là bốn đoạn; đoạn đã tới `{colors.accent}`, đoạn chưa tới `{colors.line-strong}`. Chữ mang thông tin; đoạn màu chỉ minh họa.
- **Chân wizard** (`wizard-footer`) — Nền `{colors.surface-base}`, chứa đúng một nút chính (Tiếp hoặc Gửi) và, khi nút khóa, một dòng lý do ngay trên nút: icon thông tin 16px và chữ `{typography.meta}` `{colors.ink-secondary}`. Nội dung cuộn ở vùng phía trên chân, không bao giờ nằm dưới chân; mép dưới vùng cuộn có dải mờ `{spacing.4}` từ trong suốt sang `{colors.surface-base}` làm gợi ý còn nội dung. Chân chiếm tối đa 25% chiều cao khung nhìn; vượt quá thì chân thành tĩnh ở cuối nội dung (điều kiện ở `EXPERIENCE.md`).

**Danh sách và trạng thái**

- **Dòng danh sách** (`list-row`) — Không nền, không khung, đường kẻ dưới `{colors.line}`. Trái: khung icon 44px viền `{colors.line}` bo `{rounded.md}`, chứa icon Lĩnh vực. Giữa: tên Loại phản ánh `{typography.body-strong}`, dòng phụ (nơi chốn hoặc thời điểm) `{typography.meta}` `{colors.ink-secondary}`, chip trạng thái, và nhãn nguy hại ở dòng riêng khi có. Phải: mũi tên phải 20px `{colors.ink-secondary}`. Khi nhấn: nền `{colors.surface-selected}`. Biến thể:
  - Không icon: dòng thông báo, dòng "N thông báo chưa đọc", dòng bản nháp, dòng Hồ sơ. Dòng thông báo chưa đọc có chấm 8px `{colors.accent}` bên trái tiêu đề, tiêu đề `{typography.body-strong}`; đã đọc thì tiêu đề `{typography.body}`, không chấm.
  - **Dòng xem lại** ở B4 (bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí): nhãn `{typography.meta}` `{colors.ink-secondary}` ở trên, giá trị `{typography.body}` ở dưới (ảnh nhỏ cho Ảnh, bản đồ nhỏ và nguồn cho Vị trí), mũi tên phải.
  - Dòng "Chưa tải thêm được." ở cuối danh sách: chữ `{typography.body}` và liên kết Thử lại.
- **Chip trạng thái** (`status-chip`) — Icon 16px nét mảnh và nhãn `{typography.label}`, cùng màu `status-*` của trạng thái. Không nền, không viền. Mỗi trạng thái một hình icon riêng `[ASSUMPTION]`; tên ví dụ theo Lucide, đổi theo bản thư viện được chọn:

  | Nhãn | Hình icon | Ví dụ Lucide | Màu |
  | --- | --- | --- | --- |
  | Đã gửi | Máy bay giấy | `send` | `{colors.status-submitted}` |
  | Đã tiếp nhận | Dấu tích | `check` | `{colors.status-received}` |
  | Đang xử lý | Đồng hồ | `clock` | `{colors.status-in-progress}` |
  | Đã xử lý xong | Vòng tròn có dấu tích | `circle-check` | `{colors.status-completed}` |
  | Không được tiếp nhận | Vòng tròn có dấu nhân | `circle-x` | `{colors.status-rejected}` |
  | Ngoài thẩm quyền | Mũi tên chỉ ra khỏi vòng tròn | `circle-arrow-out-up-right` | `{colors.status-closed}` |
  | Cần bổ sung thông tin | Bóng thoại có dấu hỏi | `message-circle-question` | `{colors.warning}` |
  | Nhãn nguy hại | Tam giác cảnh báo | `triangle-alert` | `{colors.warning}` |

  Riêng chip ở đầu Chi tiết khi Đã xử lý xong (`status-chip-header-completed`) có nền `{colors.status-completed-surface}`, bo `{rounded.full}`, để đánh dấu đỉnh hành trình.
- **Dòng thời gian** (`timeline`) — Danh sách dọc. Mốc đã qua: dấu mốc tròn trong suốt, viền 1.5px `{colors.ink}`, icon dấu tích `{colors.ink}`. Mốc hiện tại: nền màu status của trạng thái hiện tại (như chip), icon trắng. Đường nối `{colors.line-strong}` (trang trí). Tên mốc `{typography.body-strong}`, thời điểm `{typography.meta}` `{colors.ink-secondary}` dạng "14/11/2026 · 16:05".
- **Khung chờ** (`skeleton`) — Khối chữ nhật `{colors.line}` bo `{rounded.sm}`, cao 14px cho mỗi dòng chữ, sắp theo bố cục thật của màn (dòng danh sách, tiêu đề, ảnh). Không chuyển động, không hiệu ứng lấp lánh.

**Gửi phản ánh**

- **Mục chọn Lĩnh vực/Loại phản ánh** (`category-picker`) — Năm dòng Lĩnh vực: khung icon 44px viền `{colors.line}` bo `{rounded.md}`, icon nét mảnh, tên Lĩnh vực `{typography.body-strong}` `{colors.ink}`, mũi tên mở. Lĩnh vực đang mở: mũi tên quay xuống, các Loại hiện dưới; tên giữ `{colors.ink}`. Mỗi Loại là một dòng radio bo `{rounded.sm}`: vòng tròn 22px viền 2px `{colors.ink-secondary}`. Loại đang chọn: nền `{colors.surface-selected}`, chữ `{typography.body-strong}`, vòng tròn viền và chấm giữa `{colors.accent}`. Loại phản ánh không có icon riêng. Khối `safety-note` nằm ngay dưới dòng Loại đang chọn, thụt theo lề của dòng.
- **Ô ảnh** (`photo-tile`) — Lưới ba cột, cách `{spacing.2}`; khung dưới 360px hoặc cỡ chữ từ 125% thì hai cột. Ô vuông bo `{rounded.lg}`, viền `{colors.line}`, ảnh phủ kín. Góc phải trên: nút bỏ ảnh (icon dấu nhân trên vòng tròn `{colors.surface-base}` 92%), vùng chạm 44px. Đang tải: lớp phủ `{colors.surface-base}` 70% và `Spinner` màu `{colors.ink}`, không có chữ trên lớp phủ. Ô cuối là "Thêm ảnh": viền nét đứt `{colors.border-input}`, icon dấu cộng, chữ `{typography.meta}`. Bộ đếm "2/5 ảnh" `{typography.meta}` ở đầu khối, ngoài lưới. **Ảnh lỗi rời lưới**, thành một hàng rộng hết vùng nội dung dưới lưới, nền đặc `{colors.surface-base}`, đường kẻ dưới `{colors.line}`: ảnh nhỏ 56px bo `{rounded.md}` bên trái, câu lỗi `{typography.body}` `{colors.status-rejected}` kèm icon lỗi bên phải, dưới là hai `button-secondary` "Thử lại" và "Bỏ ảnh" chia đôi hàng (xếp chồng khi chữ xuống dòng).
- **Ô nhập** (`text-input`) — zmp-ui `Input` và `Input.TextArea`. Nhãn trên ô `{typography.body-strong}`; chữ trong ô `{typography.body}`; chữ gợi ý trong ô `{colors.ink-secondary}`; gợi ý dưới ô `{typography.meta}` `{colors.ink-secondary}`. Nền `{colors.surface-card}`, viền `{colors.border-input}`, bo `{rounded.sm}`. Đang nhập: viền 2px `{colors.accent}`. Lỗi: viền 2px `{colors.status-rejected}`, câu lỗi dưới ô cùng màu, có icon. Ô mô tả cao tối thiểu ba dòng.
- **Bản đồ và ghim** (`map-pin`) — Khung bản đồ bo `{rounded.lg}`, viền `{colors.line}`. Ghim `{colors.accent}` có chân nhọn chỉ đúng điểm, viền kép: trong 2px `{colors.surface-card}`, ngoài 1px `{colors.ink}`, để nổi trên nền bản đồ sáng lẫn tối. Ranh giới phường: nét đứt 2px `{colors.ink}` trên lớp lót liền 4px `{colors.surface-card}`. Góc phải trên bản đồ: hai nút "+" và "−" chồng dọc. Dưới bản đồ: dòng nguồn "Vị trí lấy từ: ..." `{typography.meta}` `{colors.ink-secondary}`; nhóm "Dịch ghim" gồm bốn nút mũi tên lên, xuống, trái, phải xếp một hàng cách `{spacing.2}`; nút phụ "Dùng vị trí hiện tại" (và "Đặt ghim ở giữa bản đồ" khi chưa có ghim). Mọi nút điều khiển bản đồ: 44 × 44px, nền `{colors.surface-card}`, viền `{colors.border-input}`, bo `{rounded.md}`, icon `{colors.ink}`. Phần nền bản đồ do Google Maps hoặc Leaflet vẽ, spine không định màu.
- **Khối lưu ý an toàn** (`safety-note`) — Ở B1, ngay dưới dòng Loại đang chọn. Không nền, viền trái 3px `{colors.accent}`, đệm trái 14px. Icon cảnh báo 20px và tiêu đề "Lưu ý an toàn" `{typography.body-strong}` màu `{colors.warning}`. Ba ý `{typography.body}` màu `{colors.ink}`. Biến thể một dòng ở B2, phía trên ô Thêm ảnh: cùng viền trái và icon, chỉ một câu nhắc `{typography.body}`.
- **Đăng ký lần đầu** (`consent-block`) — Hai màn, cùng bố cục: dòng "Đăng ký lần đầu · 1/2" (hoặc "2/2") `{typography.meta}` `{colors.ink-secondary}`, tiêu đề `{typography.h1}`, thân `{typography.body}`, một `button-primary` ở cuối nội dung. Màn 1: tiêu đề "Vì sao cần số điện thoại", đoạn giải thích, nút chính (biến thể `SELF_ENTRY`: một `text-input` số điện thoại thay đoạn chờ chia sẻ). Màn 2: dòng số đã nhận `{typography.body-strong}` (chỉ khi đã có số); tóm tắt ba dòng, mỗi dòng một icon dấu tích 20px `{colors.ink-secondary}`, cách nhau `{spacing.3}`; dòng gập mở "Xem đầy đủ nội dung" cao 48px, chữ `{typography.body-strong}`, mũi tên, đường kẻ trên dưới `{colors.line}`; phần chi tiết mở ra: mỗi mục một tiêu đề nhỏ `{typography.body-strong}` và đoạn `{typography.body}`; nút chính "Tôi đồng ý". Không ô đánh dấu.

**Theo dõi**

- **Cặp ảnh trước/sau** (`before-after`) — Hai cột bằng nhau cách `{spacing.3}`, ảnh tỉ lệ 4:3 bo `{rounded.lg}`, không viền; ảnh trước bên trái, ảnh sau bên phải. Khung dưới 360px hoặc cỡ chữ từ 125%: xếp một cột, ảnh trước ở trên, cách `{spacing.3}`. Nhãn "Trước" và "Sau" ở góc trái trên mỗi ảnh: viên `{rounded.full}`, nền `{colors.surface-base}` 92% độ đục, chữ `{typography.label}`; "Trước" màu `{colors.ink}`, "Sau" màu `{colors.status-completed}`. Chú thích dưới ảnh, căn giữa, `{typography.meta}` `{colors.ink-secondary}`. Ảnh tải lỗi: ô cùng tỉ lệ nền `{colors.line}`, icon ảnh lỗi `{colors.ink-secondary}` và chữ "Ảnh chưa tải được." `{typography.meta}` `{colors.ink}` ở giữa.
- **Xem ảnh toàn màn** (`image-viewer`) — zmp-ui `ImageViewer`, nền `{colors.ink}`. Thanh trên: nút Đóng (icon dấu nhân) và bộ đếm "1/2" `{typography.label}` `{colors.surface-base}`. Hai nút mũi tên trái, phải ở mép dưới, 44 × 44px, icon `{colors.surface-base}`.
- **Khối chấm sao** (`rating`) — Tiêu đề `{typography.h2}`. Năm nút sao 48 × 48px, icon sao nét mảnh `{colors.accent}`; sao đã chọn tô đặc `{colors.accent}`. Dòng phụ `{typography.meta}` `{colors.ink-secondary}`. Nút chính "Gửi đánh giá" bên dưới. Đã gửi: năm sao cố định, không còn là nút.
- **Khối nguy hại** (`safety-note-hazard`) — Ở Chi tiết, ngay dưới đầu trang. Nền `{colors.warning-surface}`, viền 1px `{colors.warning}` bao quanh và viền trái 3px `{colors.warning}`, đệm 14 × 16px. Đầu khối: icon tam giác cảnh báo 24px `{colors.warning}` và nhãn nguyên văn `{typography.body-strong}` `{colors.warning}`. Thân: lời khuyên an toàn `{typography.body}` `{colors.ink}`. Cuối khối: hai `button-call` xếp một cột cách `{spacing.3}`, rồi dòng số điện thoại dạng chữ.

**Thông báo và lớp chồng**

- **Khối thông báo trong màn** (`inline-message`) — Không nền, viền trái 3px, đệm trái 14px, icon 20px cùng màu viền, tiêu đề tùy chọn `{typography.body-strong}`, thân `{typography.body}` `{colors.ink}`. Ba biến thể theo màu viền trái:
  - Lỗi chặn (ngoài phường, mất mạng, từ chối quyền, token hết hạn): `{colors.status-rejected}`.
  - Thông tin (bản đồ không hiện, đã giữ bản nháp, nội dung đồng ý vừa cập nhật, dòng "Đã trả lời · thời điểm"): `{colors.ink-secondary}`.
  - Yêu cầu: khối "Cán bộ cần thêm thông tin" ở Chi tiết, tiêu đề, nội dung yêu cầu nguyên văn, thời điểm `{typography.meta}`, nút chính "Trả lời" dưới khối: `{colors.warning}`.
- **Hộp thoại xác nhận** (`modal`) — zmp-ui `Modal`. Nền `{colors.surface-card}`, bo `{rounded.lg}`, đệm `{spacing.5}`, lớp phủ `{colors.ink}` 40%. Tiêu đề `{typography.h2}`, thân `{typography.body}`. Hai nút xếp một cột cách `{spacing.3}`: trên là `button-primary` "Ở lại", dưới là `button-secondary` chữ `{colors.status-rejected}` ("Bỏ", "Xóa").
- **Thanh báo ngắn** (`snackbar`) — zmp-ui `Snackbar`. Nền `{colors.ink}`, chữ `{typography.body}` `{colors.surface-base}`, bo `{rounded.lg}`, cao từ 52px, cách lề và cách mép trên chân wizard hoặc thanh tab `{spacing.4}`. Nút hành động ("Hoàn tác") bên phải: chữ `{typography.body-strong}` `{colors.surface-base}`, vùng chạm 44px. Không dùng `{colors.accent}` trên nền này (3.08:1, không đạt).

**Key screen cần dựng trên Figma** (khung 375 × 812; bản 320px ghi ở cột phải):

| Màn | Component chưa có hình chính | Bản 320 |
| --- | --- | --- |
| Đăng ký lần đầu 1/2 và 2/2 | `consent-block`, `inline-message` lỗi | — |
| B2 Ảnh và mô tả | `photo-tile` (lưới, hàng ảnh lỗi), `text-input`, `snackbar`, `safety-note` một dòng | — |
| B3 Vị trí | `map-pin` (ghim, ranh giới, nút điều khiển), `inline-message` ngoài phường, `wizard-footer` khóa | Có |
| B4 Xem lại và gửi | `list-row` dòng xem lại, `wizard-footer` | — |
| Chi tiết Đã xử lý xong | `before-after`, `timeline`, `rating` | Có (ảnh xếp dọc) |
| Chi tiết Ngoài thẩm quyền, Có chất thải nguy hại, Cần bổ sung thông tin, Không được tiếp nhận | `button-call`, `safety-note-hazard`, `inline-message` yêu cầu, chip đủ tám icon | — |
| Hộp thoại "Bỏ phản ánh đang soạn?" | `modal` | — |

## Do's and Don'ts

| Do | Don't |
| --- | --- |
| Trạng thái luôn có chữ và icon riêng hình, màu chỉ là lớp thứ ba | Truyền đạt trạng thái, lỗi hay lựa chọn chỉ bằng màu; dùng chung icon cho Đã gửi và Ngoài thẩm quyền |
| Một màu nhấn duy nhất `{colors.accent}`, chỉ ở bốn nhóm chỗ liệt kê ở § Colors: hành động, điều khiển đang chọn hoặc đang dùng, chỉ báo cần chú ý, viền khối lưu ý an toàn | Thêm màu nhấn thứ hai; tô cam đất cho icon trang trí, tiêu đề, tên Lĩnh vực, nền mảng, nút trên nền `{colors.ink}` |
| Vùng chạm từ 44 × 44px cho mọi điều khiển | Nút, sao, nút bỏ ảnh, nút điều khiển bản đồ nhỏ hơn 44px vùng chạm |
| Nút gọi ghi cả số và chức năng, xếp một cột | Nút chỉ ghi "Gọi 115"; hai nút gọi chia đôi một hàng |
| Phẳng: đường kẻ 1px, khoảng trắng, cỡ chữ | Bóng đổ, gradient trang trí, thẻ nổi |
| Danh sách là dòng kẻ mảnh, không khung | Bọc từng dòng trong thẻ có viền và bo |
| Chữ lỗi trên nền đặc; ảnh lỗi thành hàng dưới lưới | Chữ đặt trên lớp phủ trong suốt đè ảnh |
| Đậm tối đa 600 | Đậm 700 hoặc 800 |
| Nhận diện bằng chữ: "WRMS · Phường Hòa Xuân" | Dùng Quốc huy, logo hay hoa văn của Cổng Dịch vụ công quốc gia hoặc Cổng thông tin Đà Nẵng |
| Không họa tiết | Họa tiết hình học, dải trang trí đầu trang (hướng A, D) |
| Font hệ thống, cỡ chữ bằng `rem`, co giãn theo cỡ chữ hệ thống; hỗ trợ từ 320px | Nạp web font; cỡ chữ `px` cố định; khóa cỡ chữ; cắt chữ bằng dấu ba chấm ở nhãn nút và trạng thái |
| Một bộ icon mã nguồn mở MIT/ISC, chỉ nhúng icon dùng tới | Trộn hai bộ icon; SF Symbols; nhúng cả bộ icon |
| Chỉ light mode | Theo dark mode của hệ thống hay của Zalo |
| Nguyên tắc HIG trên component zmp-ui, ghi đè mặc định màu của zmp-ui | Giả giao diện iOS trên Android; dùng xanh Zalo, xanh dương hay xanh mặc định `#0068FF` của zmp-ui |
| Viền ô nhập `{colors.border-input}` | Viền ô nhập bằng `{colors.line}` (1.30:1) |

## Open Questions

1. **Key screen trên Figma chưa duyệt.** Các component ngoài ba màn mock B (bảng "Key screen cần dựng trên Figma" ở § Components, đã dựng ở [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214), [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423)) và nền khối nguy hại `{colors.warning-surface}` là `[ASSUMPTION]` tới khi key screen trên Figma được duyệt. Không chặn. Chủ: nhóm UX. Nguồn: `mockups/directions-mini-app.html`; memlog (đưa lên Figma, khung 375 × 812 và bản 320).
2. **Cỡ chữ hệ thống trong webview Zalo.** Chưa kiểm webview Zalo trên iOS (Dynamic Type qua `-apple-system-body`) và Android (`textZoom`) ở cỡ chữ lớn nhất. Kết quả quyết định có bật mục "Cỡ chữ" ở Hồ sơ hay không. Chủ: nhóm dev, kiểm trên máy thật. Nguồn: `prd.md` NFR-7; `ARCHITECTURE-SPINE.md` (chưa quan sát Android); memlog 23/11.
3. **Tương phản ghim và nét ranh giới trên tile thật.** Viền kép nhắm ≥ 3:1 trên mọi nền, nhưng chưa đo trên Google Maps lẫn Leaflet và ngoài nắng gắt. Chủ: nhóm dev, cùng điểm kiểm S6. Nguồn: `review-accessibility.md`; `ARCHITECTURE-SPINE.md` S6.
4. **Ảnh hiện trường thật cho Figma.** Các frame đang dùng ô màu `{colors.line-strong}` làm chỗ đặt ảnh; chưa có ảnh thật nên chưa thấy tỉ lệ 4:3 và độ tương phản nhãn Trước/Sau trên ảnh. Chủ: nhóm UX. Nguồn: memlog 23/11 (Figma section 2).
5. **Dòng tóm tắt B4 có ảnh nhỏ và bản đồ nhỏ hay không.** `EXPERIENCE.md` § State Patterns mô tả dòng Ảnh và dòng Vị trí có hình nhỏ; frame B4 trên Figma chưa vẽ. Chủ: nhóm UX. Nguồn: memlog 23/11 (Figma section 1).
6. **Nút "Gọi 114 · Cứu nạn, cứu hộ" xuống hai dòng ở 320px.** Không cắt chữ nhưng nút cao hơn hai nút còn lại. Chấp nhận, hay rút gọn nhãn (nhãn là chuỗi đã chốt ở `EXPERIENCE.md` § Voice and Tone). Chủ: nhóm UX. Nguồn: memlog 23/11 (Figma Kiểm reflow 320).
