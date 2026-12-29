---
name: WRMS — Mini App Người dân, Web cán bộ và app Cán bộ phòng ban
description: Zalo Mini App cho Người dân phường Hòa Xuân gửi và theo dõi phản ánh rác thải (zmp-ui 1.11); Web cho Admin, Cán bộ phường, Lãnh đạo trên Ant Design 6, khung thiết kế 1366px, reflow tới 320px; và app Flutter cho Cán bộ phòng ban (Android, Material 3), khung 360dp, kiểm 320dp. Hướng hình ảnh B "Giấy kem", chỉ light mode. Token chữ tính bằng rem, gốc 16px; Web dùng giá trị px tương đương, Mobile dùng số tương đương bằng dp.
status: final
created: 2026-11-22
updated: 2026-12-29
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
  # Web: tiêu đề Nhóm ở khung chi tiết, tiêu đề khối lớn
  web-heading:
    fontFamily: '-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif'
    fontSize: 1.25rem # 20px
    fontWeight: '600'
    lineHeight: '1.3'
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
  # Web (phương án B "Thoáng")
  web-page-margin: 24px
  web-control-height: 44px # nút, ô nhập, ô chọn, mục menu
  web-control-height-sm: 36px # chip lọc nhanh, nút trong dòng bảng, vùng bấm ô chọn dòng
  web-row-min: 56px # cao tối thiểu của dòng bảng và dòng web-list-row
  # Mobile (Flutter Material 3, Android)
  mobile-tap-min: 48px # vùng chạm tối thiểu Android (C-4); MaterialTapTargetSize.padded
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
  # Web (Update 23/11, Ant Design 6). Tên dùng chung với EXPERIENCE.md.
  # Số đo ngoài quyết định (đệm, cỡ icon, cỡ điểm, bề rộng Popover) là [ASSUMPTION], Sổ giả định A13.
  web-layout:
    background: '{colors.surface-base}'
    designFrameWidth: 1366px
    designFrameHeight: 768px
    siderWidth: 240px
    siderCollapsedWidth: 72px
    siderBackground: '{colors.surface-base}'
    siderBorderRight: '1px solid {colors.line}'
    brandTitle: '{typography.body-strong}'
    brandSubtitle: '{typography.meta}'
    brandSubtitleColor: '{colors.ink-secondary}'
    headerHeight: 64px
    pageMargin: '{spacing.web-page-margin}'
  web-alert-band:
    background: '{colors.status-rejected}'
    foreground: '{colors.on-accent}'
    minHeight: 48px
    paddingX: '{spacing.5}'
    gap: '{spacing.3}'
    typography: '{typography.body-strong}'
    icon: triangle-alert
    iconSize: 20px
    linkDecoration: underline
    linkMinHeight: '{spacing.web-control-height}'
    focusRing: '2px solid {colors.on-accent}'
    position: sticky
  web-menu:
    itemHeight: '{spacing.web-control-height}'
    itemRadius: '0'
    typography: '{typography.body}'
    foreground: '{colors.ink}'
    iconSize: 20px
    iconStroke: 1.6px
    hoverBackground: '{colors.surface-selected}'
    selectedBackground: '{colors.surface-selected}'
    selectedForeground: '{colors.accent}'
    selectedFontWeight: '600'
    selectedBar: '3px solid {colors.accent}'
    badgeBackground: '{colors.accent}'
    badgeForeground: '{colors.on-accent}'
    badgeRadius: '{rounded.full}'
    maxDepth: '2'
  web-header:
    height: '{components.web-layout.headerHeight}'
    background: '{colors.surface-base}'
    borderBottom: '1px solid {colors.line}'
    paddingX: '{spacing.web-page-margin}'
    title: '{typography.h1}'
    titleOnDetail: '{typography.h2}'
    titleColor: '{colors.ink}'
    iconButtonSize: '{spacing.web-control-height}'
    bellColor: '{colors.ink}'
    badgeBackground: '{colors.accent}'
    badgeForeground: '{colors.on-accent}'
    accountName: '{typography.body}'
    accountRole: '{typography.meta}'
    accountRoleColor: '{colors.ink-secondary}'
  web-notification-popover:
    width: 400px
    background: '{colors.surface-card}'
    border: '1px solid {colors.line}'
    radius: '{rounded.lg}'
    shadow: none
    maxItems: '10'
    unreadDot: '{colors.accent}'
    unreadDotSize: 8px
    unreadTitle: '{typography.body-strong}'
    readTitle: '{typography.body}'
    time: '{typography.meta}'
    timeColor: '{colors.ink-secondary}'
    footerLink: '{typography.body-strong}'
    footerLinkColor: '{colors.accent}'
  web-split-view:
    listWidth: 400px
    divider: '1px solid {colors.line}'
    selectedBackground: '{colors.surface-selected}'
    selectedBar: '3px solid {colors.accent}'
    filterColumns: '2'
    filterLabel: '{typography.label}'
    filterBarPadding: '{spacing.3} {spacing.4}'
    filterBarBorderBottom: '1px solid {colors.line}'
    detailPadding: '{spacing.5}'
    detailTitle: '{typography.web-heading}'
    detailMeta: '{typography.meta}'
    detailMetaColor: '{colors.ink-secondary}'
    detailSectionBorder: '1px solid {colors.line}'
  web-list-row:
    background: transparent
    borderBottom: '1px solid {colors.line}'
    paddingY: '{spacing.row-padding-y}'
    paddingX: '{spacing.4}'
    minHeight: '{spacing.web-row-min}'
    title: '{typography.body-strong}'
    titleColor: '{colors.ink}' # không accent, kể cả khi tên là liên kết (memlog 27/11)
    meta: '{typography.meta}'
    metaColor: '{colors.ink-secondary}'
    hoverBackground: '{colors.surface-selected}'
    thumbSize: '{components.photo-tile.errorRowThumb}'
    thumbRadius: '{rounded.md}'
    unreadDot: '{colors.accent}'
    unreadDotSize: 8px
    aiTagBorder: '1px solid {colors.line-strong}'
    aiTagForeground: '{colors.ink-secondary}'
    aiTagTypography: '{typography.meta}'
    aiTagRadius: '{rounded.full}'
  web-queue-section: # tiêu đề khối ở Hàng chờ (quyết định 53, 55; mock W-Hàng chờ khung C; thêm 24/12)
    minHeight: '{spacing.web-control-height}'
    paddingX: '{spacing.4}'
    background: '{colors.surface-base}'
    borderBottom: '1px solid {colors.line}'
    hoverBackground: '{colors.surface-selected}' # chỉ khu thu gọn được
    title: '{typography.label}'
    titleColor: '{colors.ink}'
    count: '{typography.meta}'
    countColor: '{colors.ink-secondary}'
    toggleIcon: chevron-down
    toggleIconCollapsed: chevron-right
    toggleIconSize: 20px
    toggleIconColor: '{colors.ink-secondary}'
    pinnedTitleColor: '{colors.status-rejected}'
    pinnedIcon: triangle-alert
    pinnedIconSize: 16px
  web-table:
    headerBackground: '{colors.surface-base}'
    headerForeground: '{colors.ink-secondary}'
    headerTypography: '{typography.label}'
    rowBackground: '{colors.surface-card}'
    rowBackgroundAlt: '{colors.surface-base}'
    rowMinHeight: '{spacing.web-row-min}'
    rowBorder: '1px solid {colors.line}'
    cellTypography: '{typography.body}'
    rowLinkTypography: '{typography.body-strong}'
    rowLinkColor: '{colors.ink}' # ô đầu dòng là liên kết, cùng màu tên của web-list-row; gạch chân khi rê chuột hoặc có tiêu điểm (memlog 27/11)
    cellPaddingY: '{spacing.row-padding-y}'
    cellPaddingX: '{spacing.4}'
    hoverBackground: '{colors.surface-selected}'
    selectedBackground: '{colors.surface-selected}'
    inlineControlHeight: '{spacing.web-control-height-sm}'
  web-filter-chips:
    height: '{spacing.web-control-height-sm}'
    radius: '{rounded.full}'
    background: '{colors.surface-card}'
    border: '1px solid {colors.border-input}'
    foreground: '{colors.ink}'
    typography: '{typography.meta}'
    paddingX: '{spacing.3}'
    gap: '{spacing.2}'
    selectedBackground: '{colors.surface-selected}'
    selectedBorder: '1px solid {colors.accent}'
    selectedForeground: '{colors.accent}'
    selectedTypography: '{typography.label}'
    selectedIcon: check
    selectedIconSize: 16px
  web-page-header:
    backLink: '{typography.body-strong}'
    backLinkColor: '{colors.accent}'
    backIcon: arrow-left
    title: '{typography.h1}'
    titleColor: '{colors.ink}'
    meta: '{typography.meta}'
    metaColor: '{colors.ink-secondary}'
    gap: '{spacing.2}'
    marginBottom: '{spacing.section-gap}'
  web-action-panel:
    width: 400px
    twoColumnMinContainer: 904px # 400 + 24 + cột hiện trường tối thiểu 480
    sceneColumnMin: 480px
    position: sticky
    stickyTop: '{spacing.web-page-margin}'
    columnGap: '{spacing.web-page-margin}'
    background: '{colors.surface-card}'
    border: '1px solid {colors.line}'
    radius: '{rounded.lg}'
    padding: '{spacing.5}'
    shadow: none
    title: '{typography.h2}'
    stepTitle: '{typography.body-strong}'
    stepBody: '{typography.body}'
    stepDivider: '1px solid {colors.line}'
  web-routing-table:
    note: 'mở rộng web-table'
    rowSelectHitArea: '{spacing.web-control-height-sm}'
    leadRadio: '{colors.accent}'
    unitName: '{typography.body-strong}'
    unitRole: '{typography.meta}'
    reason: '{typography.meta}'
    reasonColor: '{colors.ink-secondary}'
    controlHeight: '{spacing.web-control-height}'
    externalUnitText: '{typography.meta}'
    externalUnitColor: '{colors.ink-secondary}'
    lockedReasonBorder: '3px solid {colors.warning}'
  web-compare:
    background: '{colors.surface-base}'
    columns: '2'
    gap: '{spacing.5}'
    imageAreaBackground: '{colors.ink}'
    imageAreaRadius: '{rounded.lg}'
    imageFit: contain
    note: 'nhãn Trước/Sau như before-after'
    caption: '{typography.meta}'
    captionColor: '{colors.ink-secondary}'
    flipBarBackground: '{colors.ink}'
    flipControlSize: '{spacing.web-control-height}'
    flipControlColor: '{colors.surface-base}'
    counter: '{typography.label}'
    consequence: '{typography.meta}'
    consequenceColor: '{colors.ink}'
    footerBackground: '{colors.surface-base}'
    footerBorderTop: '1px solid {colors.line}'
    footerPadding: '{spacing.4} {spacing.5}'
  web-hazard-tag:
    background: '{colors.status-rejected}'
    foreground: '{colors.on-accent}'
    radius: '{rounded.full}'
    typography: '{typography.label}'
    icon: triangle-alert
    iconSize: 16px
    iconStroke: 1.6px
    padding: '{spacing.1} {spacing.3} {spacing.1} {spacing.2}'
  web-modal:
    background: '{colors.surface-card}'
    border: '1px solid {colors.line}'
    radius: '{rounded.lg}'
    padding: '{spacing.5}'
    shadow: none
    title: '{typography.h2}'
    body: '{typography.body}'
    scrim: '{colors.ink}'
    scrimOpacity: '{components.modal.scrimOpacity}'
    scrimBlur: none
    note: 'nút một hàng, căn phải, Hủy đầu hàng, nút chính cuối hàng; dưới 768px xếp dọc rộng hết hộp, nút chính dưới cùng. Ngoại lệ web.modal.session: không Hủy, không nút đóng; đầu hàng là Button type=link web.btn.logout căn trái, cao {spacing.web-control-height}, gạch chân; dưới 768px xếp dọc, Đăng nhập dưới cùng (EXPERIENCE.md, web-modal)'
    actionGap: '{spacing.3}'
    destructiveForeground: '{colors.status-rejected}'
  web-stat-card:
    background: '{colors.surface-card}'
    border: '1px solid {colors.line}'
    radius: '{rounded.lg}'
    padding: '{spacing.5}'
    shadow: none
    value: '{typography.display}'
    valueColor: '{colors.ink}'
    label: '{typography.meta}'
    labelColor: '{colors.ink-secondary}'
    hoverBackground: '{colors.surface-selected}'
    gap: '{spacing.5}'
  web-chart:
    series: '{colors.ink-secondary}'
    grid: '1px solid {colors.line}'
    baseline: '0'
    title: '{typography.h2}'
    valueLabel: '{typography.label}'
    valueLabelColor: '{colors.ink}'
    axisLabel: '{typography.meta}'
    axisLabelColor: '{colors.ink-secondary}'
    segmentGap: 2px
    note: 'nhiều trạng thái: màu status-* kèm nhãn chữ [ASSUMPTION]'
  web-map:
    radius: '{rounded.lg}'
    border: '1px solid {colors.line}'
    point: '{colors.accent}'
    pointSize: 16px
    pointHaloInner: '{components.map-pin.pinHaloInner}'
    pointHaloOuter: '{components.map-pin.pinHaloOuter}'
    boundaryStroke: '{components.map-pin.boundaryStroke}'
    boundaryUnderlay: '{components.map-pin.boundaryUnderlay}'
    filterPanelBackground: '{colors.surface-card}'
    filterPanelBorder: '1px solid {colors.line}'
    filterPanelRadius: '{rounded.lg}'
    controlSize: '{spacing.web-control-height}'
    controlBackground: '{colors.surface-card}'
    controlBorder: '1px solid {colors.border-input}'
    controlRadius: '{rounded.md}'
  web-login:
    width: 400px
    pageBackground: '{colors.surface-base}'
    background: '{colors.surface-card}'
    border: '1px solid {colors.line}'
    radius: '{rounded.lg}'
    padding: '{spacing.5}'
    title: '{typography.h1}'
    fieldGap: '{spacing.4}'
    inputHeight: '{spacing.web-control-height}'
    inputRadius: '{rounded.md}'
    inputBorder: '1px solid {colors.border-input}'
    buttonWidth: '100%'
  web-mobile-shell:
    breakpoint: 768px
    columns: '1'
    pageMargin: '{spacing.web-page-margin}'
    menuButtonSize: '{spacing.tap-min}'
    drawerWidth: '{components.web-layout.siderWidth}'
    controlMinHeight: '{spacing.tap-min}'
  # Mobile (Update 23/11, Flutter Material 3)
  # Tên dùng chung với EXPERIENCE.md. Số đo đọc là dp (1px ở đây = 1dp). Mỗi component ghi "giống" một component có sẵn
  # và chỉ nêu phần khác; số ngoài quyết định là [ASSUMPTION], Sổ giả định A20–A44.
  # Vùng chạm: mọi khóa ...Size bằng {spacing.tap-min} của component Mini App dùng lại (top-bar.backButtonSize,
  # photo-tile.removeButtonSize, map-pin, image-viewer, snackbar, text-link) đọc là {spacing.mobile-tap-min} trên Mobile.
  mobile-tab-bar:
    note: 'giống bottom-tab-bar; NavigationBar'
    height: 80px
    borderTop: '1px solid {colors.line}'
    indicator: transparent
    labelLines: '1'
    labelMaxTextScale: '1.3'
    badgeBackground: '{colors.accent}'
    badgeForeground: '{colors.on-accent}'
    badgeTypography: '{typography.tab}'
    badgeFontWeight: '600'
    badgeLargeSize: 20px
    badgeMaxTextScale: '2'
    badgeMaxCount: '99'
    tooltipShowDuration: 5s
  mobile-task-row:
    note: 'giống list-row biến thể không icon; InkWell + Column, bốn dòng'
    deadlineTypography: '{typography.meta}'
    deadlineColor: '{colors.ink}'
    unreadDot: '{components.list-row.unreadDot}'
    unreadDotSize: '{components.list-row.unreadDotSize}'
    onHoldForeground: '{colors.status-rejected}'
    pressedBackground: '{colors.surface-selected}'
  mobile-filter-chips:
    note: 'giống web-filter-chips; FilterChip trong Wrap, không cuộn ngang'
    height: '{spacing.web-control-height-sm}'
    tapTarget: '{spacing.mobile-tap-min}'
    border: '1px solid {colors.border-input}'
  mobile-detail-section:
    note: 'Chi tiết Nhiệm vụ (Mobile-6); map-pin chỉ xem, không nhóm Dịch ghim'
    title: '{typography.h1}'
    deadline: '{typography.body-strong}'
    deadlineColor: '{colors.ink}'
    sectionTitle: '{typography.h2}'
    reasonBorderLeft: '{components.inline-message.borderLeftWarning}'
  mobile-action-bar:
    note: 'giống wizard-footer, tới hai nút; Scaffold.bottomNavigationBar + SafeArea'
    paddingX: '{components.wizard-footer.paddingX}'
    gap: '{spacing.3}'
    maxHeightRatio: '{components.wizard-footer.maxHeightRatio}'
    layout: OverflowBar
    overflowSpacing: '{spacing.3}'
    consequenceTypography: '{typography.meta}'
    consequenceColor: '{colors.ink}'
  mobile-hazard-button:
    note: 'giống button-secondary; OutlinedButton.icon, đứng ngoài mobile-action-bar'
    border: '1px solid {colors.status-rejected}'
    foreground: '{colors.status-rejected}'
    icon: triangle-alert
    iconColor: '{colors.status-rejected}'
  mobile-hazard-band:
    note: 'giống web-alert-band, dưới top-bar, không nút đóng; Semantics(liveRegion: true)'
    background: '{colors.status-rejected}'
    foreground: '{colors.on-accent}'
    minHeight: '{components.web-alert-band.minHeight}'
    position: 'ngay dưới top-bar, ngoài vùng cuộn'
    extraLineTypography: '{typography.body}'
  mobile-camera:
    note: 'giống image-viewer; gói camera + geolocator, không chọn ảnh từ thư viện'
    background: '{colors.ink}'
    gpsBandBackground: '{colors.ink}'
    gpsBandForeground: '{colors.surface-base}'
    shutterSize: 72px
    shutterColor: '{colors.surface-base}'
    shutterRingOuter: '2px {colors.ink}'
    shutterLocked: 'vòng rỗng 2px {colors.surface-base}'
    controlSize: '{spacing.mobile-tap-min}'
    bottomBarBackground: '{colors.ink}'
    thumbSize: 56px
    counterTypography: '{typography.meta}'
  mobile-evidence-review:
    note: 'giống bước B2 Ảnh và mô tả: photo-tile (ô cuối Chụp thêm) và text-input ghi chú'
    caption: '{typography.meta}'
    removeButtonSize: '{spacing.mobile-tap-min}'
  mobile-pending-evidence:
    note: 'giống inline-message biến thể thông tin; khi có khối này thì không có mobile-action-bar'
    borderLeft: '{components.inline-message.borderLeftInfo}'
    borderLeftStuck: '{components.inline-message.borderLeftError}'
    borderLeftHazard: '{components.inline-message.borderLeftError}'
  mobile-decline-sheet:
    note: 'giống modal; showModalBottomSheet(isScrollControlled: true, useSafeArea: true)'
    background: '{colors.surface-card}'
    radiusTop: '{rounded.lg}'
    padding: '{spacing.5}'
    scrim: '{components.modal.scrim}'
    scrimOpacity: '{components.modal.scrimOpacity}'
    closeButtonSize: '{spacing.mobile-tap-min}'
  # Thêm 24/12 (sprint-change-proposal-2026-12-24): Người đi cùng, Mốc đã báo Công ty môi trường; Sổ giả định A52
  mobile-companion-picker:
    note: 'giống text-input mở danh sách toàn màn; chip người đã chọn dưới mục; dòng danh sách là CheckboxListTile'
    fieldMinHeight: '{spacing.mobile-tap-min}'
    chipHeight: '{spacing.web-control-height-sm}'
    chipRadius: '{rounded.full}'
    chipBorder: '1px solid {colors.border-input}'
    chipErrorBorder: '1px solid {colors.status-rejected}'
    chipRemoveSize: '{spacing.mobile-tap-min}'
    rowMinHeight: '{spacing.mobile-tap-min}'
    checkboxSelected: '{colors.accent}'
  mobile-notice-sheet:
    note: 'giống mobile-decline-sheet; thêm nhóm Radio chọn kênh, ô ghi chú tùy chọn'
    radioRowMinHeight: '{spacing.mobile-tap-min}'
    radioSelected: '{colors.accent}'
  mobile-permission-explainer:
    note: 'giống consent-block; Mobile-3 thêm text-link Để sau; biến thể khối trong danh sách'
    blockBorderLeft: '{components.inline-message.borderLeftWarning}'
  mobile-update-blocker:
    note: 'giống consent-block, không thanh tab; PopScope(canPop: false)'
    version: '{typography.meta}'
  mobile-login:
    note: 'giống web-login nhưng không khung thẻ; ô nhập theo text-input'
    background: transparent
    border: none
    width: '100%'
    inputHeight: '{spacing.mobile-tap-min}'
    inputRadius: '{rounded.sm}'
    passwordToggleSize: '{spacing.mobile-tap-min}'
---

# WRMS — DESIGN.md (Zalo Mini App cho Người dân, Web cho cán bộ, app Flutter cho Cán bộ phòng ban)

> **Spine thắng hình.** Khi spine mâu thuẫn với Figma, mock hay wireframe, spine thắng.
>
> **Phạm vi.** Spine này phủ ba bề mặt: Zalo Mini App cho Người dân; Web cho Admin, Cán bộ phường (gồm Cán bộ phụ trách) và Lãnh đạo; app Flutter trên Android cho Cán bộ phòng ban. Web và app Flutter thêm qua Update mode 23/11. Phần Web nằm ở tiểu mục **Web**, phần app Flutter ở tiểu mục **Mobile** ngay sau Web, cuối mỗi section; mọi đoạn khác là Mini App. Hành vi, câu chữ và trạng thái nằm ở [`EXPERIENCE.md`](EXPERIENCE.md).
>
> **Viết tắt.** B1–B4: bốn bước của wizard Gửi phản ánh (tiêu đề ở `wizard-progress`). IA: information architecture, kiến trúc thông tin. memlog: nhật ký quyết định của dự án (`.memlog.md`).

**Tham chiếu hình.**

- **Figma** ([file Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC)): section [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) (13 frame), [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423) (12 frame), [Kiểm reflow 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2) (3 frame); trang [Foundations](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2) (biến, kiểu chữ, icon) và [Components](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) (component); khung [Mini App — 375](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-4) và [Mini App — 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-5).
- **`wireframes/`**: [`ia-2026-11-22.excalidraw`](wireframes/ia-2026-11-22.excalidraw) minh họa sơ đồ IA (bốn tab, hai ngăn xếp, yếu tố xuyên suốt); [`flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw) minh họa wireframe luồng gửi và theo dõi phản ánh. Cả hai là low-fi, vẽ trước các quyết định 23/11, chưa kiểm bằng mắt.
- **`mockups/`**: [`directions-mini-app.html`](mockups/directions-mini-app.html), chỉ hướng B "Giấy kem" (lớp `.dir-b`) được chọn; hướng A, C, D là phương án bị loại. Mock B chỉ còn làm gốc cho ba màn sau:
  - "Chi tiết phản ánh" Đã xử lý xong: `status-chip-header-completed`, `before-after`, `timeline`, `rating`, `top-bar`.
  - Trang chủ: `button-primary-hero`, `list-row`, `status-chip`, `bottom-tab-bar`. Mock ghi "Xin chào chị Lan"; spine thay bằng "WRMS · Phường Hòa Xuân".
  - "Gửi phản ánh" bước 1/4: `category-picker`, `wizard-progress`, `safety-note`, `button-primary`.

  Các component còn lại có hình trên Figma, chờ duyệt (Open Questions 1).
- **Web**: cả 21 màn Web có mock HTML trong 14 file `mockups/web-*.html` (3 mock key screen 23/11: [`web-hang-cho.html`](mockups/web-hang-cho.html) Web-4, [`web-chi-tiet-nhom.html`](mockups/web-chi-tiet-nhom.html) Web-6, [`web-nghiem-thu.html`](mockups/web-nghiem-thu.html) Web-7; 11 mock 27/11 cho 18 màn còn lại). [`mockups/web-density-options.html`](mockups/web-density-options.html) so hai mật độ cho Hàng chờ ở 1366 × 768: phương án B "Thoáng" và sắc đỏ `#A33224` được chọn. Figma Web dở dang (memlog 27/11), chưa dùng làm nguồn. Danh sách khung theo màn và điểm spine khác mock nằm một chỗ: `EXPERIENCE.md` § Tham chiếu hình, đoạn Web. Số đo mock tự chọn: Sổ giả định A50. Ngày 24/12 sửa ba mock Web ([`web-chi-tiet-nhom.html`](mockups/web-chi-tiet-nhom.html), [`web-nhiem-vu.html`](mockups/web-nhiem-vu.html), [`web-nghiem-thu.html`](mockups/web-nghiem-thu.html)): bỏ Nhóm xử lý, thêm Mốc đã báo Công ty môi trường và dòng Người đi cùng; phần sửa chưa duyệt (Sổ giả định A52).
- **Mobile**: chưa có Figma hay wireframe. Bốn mock HTML khung Android 360 × 800dp, light mode, chủ dự án duyệt 23/11 (Open Questions MB23, đã giải quyết): [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) minh họa Mobile-4 Cần xử lý lúc có sóng và lúc mất sóng có dải nhắc (`mobile-tab-bar`, `mobile-task-row`, chip trạng thái, nhãn suy ra); [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) minh họa Mobile-6 Đang xử lý (đầu màn và đã cuộn) và Tạm dừng (`mobile-detail-section`, `mobile-hazard-button`, `mobile-action-bar`, `mobile-hazard-band`); [`mobile-camera.html`](mockups/mobile-camera.html) minh họa Mobile-8 chế độ Minh chứng lúc đã có và chưa có vị trí (`mobile-camera`); [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) minh họa Mobile-9 rồi Mobile-6 lúc Minh chứng chờ gửi và lúc đã gửi (`mobile-evidence-review`, `mobile-pending-evidence`, `snackbar`). Ảnh và bản đồ trong mock là hình giữ chỗ vẽ bằng token. Mười màn còn lại (Mobile-1, 2, 3, 5, 7, 10, 11, 12, 13, 14) có mock HTML từ 28/11, chưa duyệt: [`mobile-dang-nhap.html`](mockups/mobile-dang-nhap.html) (Mobile-1, 2, 13), [`mobile-quyen.html`](mockups/mobile-quyen.html) (Mobile-3, 14), [`mobile-nhiem-vu.html`](mockups/mobile-nhiem-vu.html) (Mobile-5, 7), [`mobile-bao-nguy-hai.html`](mockups/mobile-bao-nguy-hai.html) (Mobile-10), [`mobile-thong-bao-ho-so.html`](mockups/mobile-thong-bao-ho-so.html) (Mobile-11, 12); danh sách khung ở `EXPERIENCE.md` § Tham chiếu hình. Số đo tự chọn: Sổ giả định A51. Chi tiết nhỏ mock chưa chốt: Sổ giả định A45–A49. Ngày 24/12 sửa hai mock đã duyệt: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) (bỏ khối Nhóm xử lý; thêm khối Công ty môi trường; dải đỏ thêm dòng gọi dừng và nút gọi) và [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) (mục Người đi cùng; khối Công ty môi trường); phần sửa chưa duyệt (Sổ giả định A52).

## Brand & Style

WRMS Mini App là kênh của UBND phường Hòa Xuân để người dân báo rác, nước bẩn, mùi hôi, tiếng ồn, cống tắc và theo dõi đến khi xử lý xong. Người dân mở nó trong Zalo, nhưng phải nhận ra ngay đây là app của chính quyền phường, không phải một tính năng của Zalo.

Ba tiêu chí định hướng: **chuyên nghiệp, đơn giản, theo Human Interface Guidelines**. HIG ở đây là nguyên tắc, không phải hình thức: rõ ràng, tiết chế, phân cấp bằng chữ và khoảng trắng, vùng chạm từ `{spacing.tap-min}`. Các nguyên tắc này áp lên component zmp-ui; không bắt chước giao diện iOS trên Android (danh sách ở Do's and Don'ts).

Tông màu lấy cảm hứng từ Cổng Dịch vụ công quốc gia: ấm, nâu cam, nền kem. Hướng B dùng tông này ở mức tiết chế nhất. Màn gần như không tô màu: nền kem rất nhạt, chữ nâu đen, một màu nhấn cam đất. Danh sách là dòng kẻ mảnh, khoảng trắng rộng. Chất hành chính đến từ sự rành mạch, không từ họa tiết.

Nhận diện bằng chữ, không bằng logo (phường không có logo, WRMS không cần): tiêu đề lớn ở Trang chủ là "WRMS · Phường Hòa Xuân" (`{typography.display}`). Cá tính riêng: không dùng xanh Zalo, không dùng xanh dương của Cổng thông tin Đà Nẵng. Icon là một bộ nét mảnh, không SF Symbols (quy ước ở § Components). Những gì không dùng (Quốc huy, hoa văn của các cổng tham khảo, họa tiết, dark mode) gom ở Do's and Don'ts.

### Web

Web là chỗ làm việc của cán bộ: Admin duyệt Hàng chờ, Cán bộ phụ trách xử lý Nhóm và nghiệm thu, Lãnh đạo theo dõi. Cùng nhận diện với Mini App: hướng B "Giấy kem", nền kem, một màu nhấn cam đất, chỉ light mode, không logo, câu chữ không xưng hô. Nhận diện bằng chữ "WRMS · Phường Hòa Xuân" ở đầu Sider và ở trang đăng nhập.

Web áp nguyên tắc HIG cho máy tính, không bắt chước hình thức macOS: phân cấp bằng chữ và khoảng trắng; Sider tối đa hai cấp; split view giữ highlight dòng đang chọn; bảng rộng có nền dòng xen kẽ; nút chính cuối hàng; tô màu tiết chế, chỉ cho trạng thái và hành động chính. Không lấy cỡ chữ 13 pt của macOS: mật độ theo phương án B "Thoáng" (chữ thân 16px, điều khiển 44px, bo 12px), gần Mini App.

Web dựng trên Ant Design 6 (React 19); spine chỉ nêu phần khác mặc định (§ Components, Web — Ant Design 6 theme). Khung thiết kế 1366px; mọi màn reflow tới 320px (§ Layout & Spacing, Web). Một điểm khác Mini App có chủ đích: dải Cảnh báo đỏ nền đặc (§ Colors).

### Mobile

App Flutter là công cụ của Cán bộ phòng ban: nhận Nhiệm vụ, đọc chi tiết, nộp Minh chứng, báo chất thải nguy hại. Có hai bối cảnh dùng (C-2): ở văn phòng (Wi-Fi ổn, ngồi bàn, đọc kỹ rồi Nhận hoặc Từ chối) và ở hiện trường (4G chập chờn, ngoài nắng, một tay cầm máy, chụp và nộp). Hình theo Mini App, không theo Web (memlog 23/11): hướng B "Giấy kem", nền kem, một màu nhấn cam đất, chỉ light mode, không logo, câu chữ không xưng hô. Tên app trên máy là "WRMS" `[ASSUMPTION]` (A32).

App dựng trên Material 3 (gọi tắt M3) của Flutter; không tự dựng lại zmp-ui, không dùng Cupertino (memlog 23/11). M3 là bộ khung. Màu, chữ và bo góc đặt bằng token của spine qua `ThemeData` để màn nhìn như Mini App. Spine chỉ nêu phần khác mặc định M3 (§ Components, Mobile — Material 3 theme). Nguyên tắc HIG của Mini App giữ nguyên (rõ ràng, tiết chế, phân cấp bằng chữ và khoảng trắng); riêng vùng chạm theo Android, 48dp.

Hai điểm khác Mini App có chủ đích: dải đỏ nền đặc khi Nhiệm vụ Tạm dừng vì chất thải nguy hại (như dải của Web, § Colors), và nút báo nguy hại viền đỏ hiện ở Chi tiết Nhiệm vụ mỗi khi trạng thái cho phép.

## Colors

Figma: [Foundations → WRMS / Color](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

Bảng màu là của hướng B, giữ nguyên hex đã chốt. Ba màu spine tự chọn (`border-input`, `status-closed`, `warning` cho chip "Cần bổ sung thông tin" và nhãn nguy hại) đã duyệt. Mọi cặp chữ/nền đạt WCAG AA; bảng tỷ lệ ở cuối mục.

| Token | Hex | Dùng cho | Không dùng cho |
| --- | --- | --- | --- |
| `accent` | `#B4481F` | Chỉ các chỗ ở đoạn **Màu nhấn** dưới bảng | Chữ tiêu đề, tên Lĩnh vực, chip trạng thái, icon trang trí, nền mảng |
| `on-accent` | `#FFFFFF` | Chữ và icon trên `accent` | — |
| `surface-base` | `#FFFCF5` | Nền mọi màn, thanh đầu trang, thanh tab, chân wizard | — |
| `surface-card` | `#FFFFFF` | Ô nhập, nút phụ, nút gọi, hộp thoại, nút điều khiển bản đồ | Thẻ bọc danh sách (danh sách không có khung) |
| `surface-selected` | `#FBEFE6` | Nền Loại phản ánh đang chọn; nền khi nhấn dòng danh sách, nút phụ, nút gọi | Hover, trạng thái phản ánh |
| `ink` | `#271C14` | Chữ chính, icon chính, nền `snackbar` và `image-viewer` | — |
| `ink-secondary` | `#6B5C4C` | Chữ phụ (thời điểm, Lĩnh vực, chú thích), chữ mờ trong ô nhập (placeholder), tab chưa chọn, viền radio, chữ nút chính khi khóa | Tiêu đề, nhãn nút đang dùng được |
| `line` | `#EBE1CE` | Đường kẻ dưới dòng danh sách, viền khung icon, đường trên thanh tab, nền nút chính khi khóa, khối `skeleton` | Viền điều khiển nhập: chỉ 1.30:1 trên `#FFFFFF`, không đủ 3:1 |
| `line-strong` | `#E2D5BC` | Đường nối dòng thời gian, đoạn chưa qua của thanh tiến độ | Viền điều khiển nhập |
| `border-input` | `#94836F` | Viền ô nhập, nút phụ, nút gọi, nút điều khiển bản đồ, viền nét đứt ô "Thêm ảnh". Thuộc họ nâu hướng B, nằm giữa `ink-secondary` và `line-strong`, đạt 3:1 cho thành phần giao diện | Đường kẻ danh sách |
| `status-submitted`, `status-received`, `status-in-progress`, `status-closed` | `#6B5C4C`, `#256A72`, `#955800`, `#6B5C4C` | Chữ và icon chip trạng thái; trạng thái nào dùng token nào xem bảng **Chip trạng thái** (§ Components). `status-submitted`, `status-closed` và `ink-secondary` cùng hex: "Đã gửi" và "Ngoài thẩm quyền" phân biệt bằng chữ và icon khác hình | — |
| `status-completed` | `#2A6A38` | Chip trạng thái (bảng Chip trạng thái), nhãn "Sau" trên ảnh | — |
| `status-completed-surface` | `#E6F1E6` | Nền chip Đã xử lý xong ở đầu Chi tiết phản ánh | Nền dòng danh sách |
| `status-rejected` | `#A33224` | Chip trạng thái (bảng Chip trạng thái); chữ lỗi theo trường, viền ô nhập lỗi, viền trái khối báo lỗi; chữ nút phá hủy trong hộp thoại | — |
| `warning` | `#8A3A1A` | Chip và nhãn nguy hại theo bảng Chip trạng thái; tiêu đề và icon khối lưu ý an toàn; viền và tiêu đề khối nguy hại; viền trái khối "Cán bộ cần thêm thông tin" | Lỗi nhập liệu |
| `warning-surface` | `#FFF7EE` | Nền khối nguy hại ở Chi tiết phản ánh `[ASSUMPTION]` | Khối lưu ý an toàn ở bước chọn Loại phản ánh (khối này không có nền) |

**Màu nhấn.** Phạm vi đã mở rộng so với quyết định ban đầu "chỉ ở nút chính và liên kết" (duyệt 23/11). Cam đất `{colors.accent}` dùng ở đúng các chỗ sau, gom thành bốn nhóm:

- **Hành động:** nút chính, nút Gửi phản ánh, liên kết.
- **Điều khiển đang chọn hoặc đang dùng:** tab đang chọn, radio đã chọn, đoạn đã qua của thanh tiến độ, sao, viền ô nhập khi đang nhập, vòng tiêu điểm.
- **Chỉ báo cần chú ý:** huy hiệu số chưa đọc, chấm chưa đọc ở dòng thông báo, ghim bản đồ.
- **Lời nhắc an toàn:** viền trái khối lưu ý an toàn ở B1.

Ngoài danh sách này không tô cam đất. Tên Lĩnh vực đang mở dùng `{colors.ink}` (trạng thái mở thể hiện bằng mũi tên quay xuống và danh sách Loại hiện ra). Icon ghim cạnh địa chỉ và icon chuông ở dòng thông báo dùng `{colors.ink-secondary}`, không dùng cam đất như mock B.

**Tỷ lệ tương phản đã tính** (WCAG 2.x):

| Cặp | Tỷ lệ | Ngưỡng |
| --- | --- | --- |
| `ink` trên `surface-base` / `surface-card` / `surface-selected` | 16.23 / 16.63 / 14.73 | 4.5 |
| `ink-secondary` trên `surface-base` / `surface-card` / `surface-selected` | 6.29 / 6.44 / 5.70 | 4.5 |
| `ink-secondary` trên `line` (chữ nút chính khi khóa) | 4.97 | 4.5 |
| `accent` (liên kết, tab) trên `surface-base` / `surface-card` | 5.27 / 5.40 | 4.5 |
| `on-accent` trên `accent` | 5.40 | 4.5 |
| Phụ đề nút Gửi phản ánh (`on-accent` 92% độ đục) trên `accent` | 4.81 | 4.5 |
| `status-submitted`, `status-closed` trên `surface-base` | 6.29 | 4.5 |
| `status-received` / `status-in-progress` / `status-rejected` trên `surface-base` | 6.06 / 5.58 / 6.74 | 4.5 |
| `status-completed` trên `surface-base` / `status-completed-surface` | 6.37 / 5.62 | 4.5 |
| `status-rejected` trên `surface-card` (lỗi ô nhập, nút phá hủy) | 6.91 | 4.5 |
| `warning` trên `surface-base` / `warning-surface` | 7.59 / 7.33 | 4.5 (chữ), 3 (viền khối nguy hại) |
| `surface-base` trên `ink` (`snackbar`, `image-viewer`) | 16.23 | 4.5 |
| Icon `surface-card` trên mọi màu `status-*` (mốc hiện tại của dòng thời gian) | 5.72 – 7.78 | 3 |
| `accent` (radio đã chọn) trên `surface-selected` | 4.78 | 3 |
| `border-input` trên `surface-card` / `surface-base` | 3.66 / 3.57 | 3 |
| Vòng tiêu điểm `accent` trên `surface-base` / `surface-card` / `surface-selected` | 5.27 / 5.40 / 4.78 | 3 |
| Ghim `accent` trên viền sáng `surface-card` | 5.40 | 3 |
| `line-strong` trên `surface-base` (đường nối dòng thời gian, đoạn chưa tới) | 1.42 | Trang trí; thông tin nằm ở chữ |
| `line` trên `surface-base` (khung icon, `skeleton`) | 1.27 | Trang trí |

Ghim và nét ranh giới nằm trên nền bản đồ do thư viện vẽ, không tính được trước; viền kép ở § Components nhắm tới ≥ 3:1 trên nền sáng lẫn tối, chưa đo (Open Questions 3).

### Web

Web dùng nguyên bảng màu trên, không thêm hex nào. Ánh xạ sang token Ant Design ở § Components (Web — Ant Design 6 theme).

- **Dải Cảnh báo đỏ** (`web-alert-band`): nền `{colors.status-rejected}`, chữ và icon `{colors.on-accent}` (6.91:1). Đây là mảng màu đặc duy nhất của Web, ngoại lệ có chủ đích của nguyên tắc "không mảng màu lớn" (memlog 23/11). Đỏ là màu ngữ nghĩa nguy hiểm, không tính là màu nhấn thứ hai. Viên `web-hazard-tag` dùng cùng cặp màu, cùng nghĩa, cỡ một nhãn. Ngoài hai chỗ này, `status-rejected` giữ vai trò như Mini App (chip, lỗi, chữ nút phá hủy).
- **Bảng nhiều cột** (`web-table`): nền dòng xen kẽ `{colors.surface-card}` / `{colors.surface-base}` theo HIG, cộng đường kẻ `{colors.line}`. Hai nền chỉ chênh 1.02:1: dòng tách nhau nhờ đường kẻ, nền xen kẽ chỉ giúp mắt dò theo hàng. Danh sách hẹp (`web-list-row`) không xen kẽ, chỉ dòng kẻ mảnh.
- **`surface-selected` trên Web** thêm vai trò nền khi rê chuột (dòng bảng, dòng danh sách, mục menu, mục trong ô chọn), qua `controlItemBgHover` và `rowHoverBg` của Ant Design. Dòng đang chọn ở `web-split-view` thêm vạch trái 3px `{colors.accent}` để khác trạng thái rê chuột.
- **Chữ phụ trong component Ant Design** (chữ mờ trong ô, chữ mô tả, chữ trợ giúp của `Form`, icon nội bộ): `{colors.ink-secondary}`, không để Ant Design tự suy từ `ink` theo độ trong suốt (tự suy ở 25% và 45% chỉ đạt 1.70:1 và 2.82:1). Ánh xạ ở bảng theme, § Components.
- **Nhãn đỏ và nút chính** (`web-hazard-tag` `#A33224`, nút chính `#B4481F`) chỉ chênh 1.28:1, nên người mù màu đỏ–lục dễ thấy hai màu như nhau. Giữ hex; phân biệt bằng hình: nhãn luôn có icon tam giác, bo `{rounded.full}`, không con trỏ tay; nút bo `{rounded.md}`, không icon tam giác. Kiểm bằng giả lập mù màu khi có key screen.
- **Màu nhấn** không thêm nhóm. Chỗ dùng trên Web xếp vào bốn nhóm của § Colors:
  - Hành động: nút chính, liên kết. Liên kết "Xem" trong dải đỏ dùng chữ `{colors.on-accent}` gạch chân, không dùng cam đất (cam đất trên đỏ chỉ 1.28:1).
  - Điều khiển đang chọn: mục menu đang chọn (chữ và vạch 3px), chip lọc đang chọn (viền và chữ), dòng đang chọn ở split view (vạch trái), radio Đơn vị chủ trì, mũi tên sắp của cột đang sắp, vòng tiêu điểm.
  - Chỉ báo cần chú ý: huy hiệu số ở menu và chuông, chấm chưa đọc, điểm trên bản đồ điểm nóng.
  - Lời nhắc an toàn: không có chỗ dùng mới.
- **Biểu đồ** (`web-chart`): một chuỗi một màu `{colors.ink-secondary}`, không dùng cam đất. Nhiều trạng thái thì dùng màu `status-*` theo bảng Chip trạng thái, kèm nhãn chữ `[ASSUMPTION]`.

**Tỷ lệ tương phản thêm cho Web** (WCAG 2.x; các cặp ở bảng trên vẫn áp):

| Cặp | Tỷ lệ | Ngưỡng |
| --- | --- | --- |
| `on-accent` trên `status-rejected` (dải Cảnh báo đỏ, `web-hazard-tag`, vòng tiêu điểm trong dải) | 6.91 | 4.5 (chữ), 3 (vòng tiêu điểm) |
| `accent` dạng chữ trên `surface-selected` (mục menu, chip lọc đang chọn) | 4.78 | 4.5 |
| `status-*` và `warning` trên `surface-selected` (chip ở dòng đang chọn hoặc đang rê chuột) | 5.06 – 6.88 | 4.5 |
| `border-input` trên `surface-selected` (viền ô chọn trong dòng đang chọn) | 3.24 | 3 |
| `surface-card` trên `surface-base` (dòng xen kẽ) | 1.02 | Trang trí; dòng tách bằng đường kẻ |
| Màu hover Ant Design tự suy từ `accent` (≈ `#C26940`, không phải token): `on-accent` trên nó / nó trên `surface-base` | 3.90 / 3.80 | 4.5: không đạt, ghi đè ở § Components |
| Vòng tiêu điểm mặc định của Ant Design (`colorPrimaryBorder`, tự suy ≈ `#DBAC8F`) trên `surface-base` | 1.99 | 3: không đạt, ghi đè ở § Components |
| Màu bấm Ant Design tự suy từ `accent` (≈ `#8F3111`) với chữ `on-accent` | 8.03 | 4.5 |
| Chữ mờ, chữ mô tả, icon nội bộ Ant Design tự suy từ `ink` (25% ≈ `#C9C6C4`; 45% ≈ `#9E9995`) trên `surface-card` | 1.70 / 2.82 | 4.5 (chữ), 3 (icon): không đạt, ghi đè bằng `ink-secondary` |
| `ink-secondary` (chữ mờ, chữ mô tả, icon nội bộ sau ghi đè) trên `surface-card` / `surface-base` | 6.44 / 6.29 | 4.5 |
| `ink-secondary` trên `line` (điều khiển khóa: `colorTextDisabled` trên `colorBgContainerDisabled`) | 4.97 | 4.5 |
| Vòng tiêu điểm `accent` trên vùng ảnh `ink` (`web-compare`) | 3.08 | 3 (sát ngưỡng) |
| `surface-base` trên `ink` (`message`, dải nút lật ảnh của `web-compare`) | 16.23 | 4.5 |
| Dấu tích và viền `accent` của chip lọc đang chọn trên `surface-selected` | 4.78 | 3 |

Các màu tự suy tính theo thuật toán bảng màu của Ant Design (`@ant-design/colors`); kiểm lại bằng `theme.getDesignToken()` khi dựng.

### Mobile

Mobile dùng nguyên bảng màu trên, không thêm hex nào. M3 nhận màu qua một `ColorScheme` ghi đủ hex, không sinh bằng `fromSeed` (bảng ánh xạ ở § Components, Mobile — Material 3 theme).

- **Dải đỏ** (`mobile-hazard-band`): nền `{colors.status-rejected}`, chữ và icon `{colors.on-accent}` (6.91:1), cùng cặp màu và cùng nghĩa với `web-alert-band`. Đây là mảng màu đặc duy nhất của Mobile.
- **Nút báo nguy hại** (`mobile-hazard-button`): viền, chữ và icon `{colors.status-rejected}` trên nền `{colors.surface-card}` (6.91:1).
- **Đỏ** trên Mobile chỉ dành cho nguy hại, lỗi và nhãn Tạm dừng; huy hiệu số dùng `{colors.accent}` như Mini App, thay nền đỏ mặc định của `Badge`.
- **Thông tin phải đọc ngoài nắng** (Hạn chót, cảnh báo, lý do trả lại) dùng `{colors.ink}` hoặc màu trạng thái, không dùng `{colors.ink-secondary}` (C-3). Chữ phụ khác vẫn dùng `{colors.ink-secondary}`.
- **Lớp phủ nhấn** của M3 (`onSurface` 10%) làm chữ `accent` trên nó tụt dưới 4.5:1, nên đổi thành `{colors.surface-selected}`, như nền khi nhấn của Mini App.
- **Màu nhấn** không thêm nhóm. Chỗ dùng trên Mobile xếp vào bốn nhóm của § Colors:
  - Hành động: nút chính, liên kết.
  - Điều khiển đang chọn: tab đang chọn (icon và nhãn), chip lọc đang chọn (viền, chữ, dấu tích), ô đánh dấu đã chọn ở `mobile-companion-picker`, radio đã chọn ở `mobile-notice-sheet`, viền ô nhập khi đang nhập, vòng tiêu điểm.
  - Chỉ báo cần chú ý: huy hiệu số ở tab Thông báo, chấm chưa đọc ở `mobile-task-row` và dòng thông báo, ghim bản đồ.
  - Lời nhắc an toàn: không có chỗ dùng mới.

**Tỷ lệ tương phản thêm cho Mobile** (WCAG 2.x; các cặp ở bảng tương phản của Mini App và của Web phía trên vẫn áp):

| Cặp | Tỷ lệ | Ngưỡng |
| --- | --- | --- |
| `on-accent` trên `status-rejected` (`mobile-hazard-band`) | 6.91 | 4.5 |
| `status-rejected` trên `surface-card` / `surface-base` (`mobile-hazard-button`, nhãn Tạm dừng) | 6.91 / 6.74 | 4.5 |
| `status-rejected` trên `warning-surface` (`onErrorContainer` trên `errorContainer`) | 6.51 | 4.5 |
| `status-rejected` trên `surface-selected` (`mobile-hazard-button` và dòng Tạm dừng khi nhấn) | 6.12 | 4.5 |
| `accent` trên `surface-selected` (`onPrimaryContainer` trên `primaryContainer`; chữ `accent` khi nhấn, chip lọc đang chọn) | 4.78 | 4.5 |
| `accent` trên `surface-base` (icon và nhãn tab đang chọn) | 5.27 | 4.5 |
| `on-accent` trên `accent` (`Badge`, `FilledButton`) | 5.40 | 4.5 |
| `surface-base` trên `ink` (`mobile-camera`, dải GPS, `snackbar`) | 16.23 | 4.5 |
| `warning` trên `surface-selected` (chip Bị trả lại, nhãn quá hạn ở dòng đang nhấn) | 6.88 | 4.5 |
| `status-in-progress` trên `surface-base` / `surface-selected` (Chờ nghiệm thu, Minh chứng chờ gửi) | 5.58 / 5.06 | 4.5 |
| `border-input` trên `surface-base` (viền `Chip` sau ghi đè) | 3.57 | 3 |
| `ink-secondary` trên `line` (`FilledButton`, `OutlinedButton` khóa sau ghi đè) | 4.97 | Điều khiển khóa được miễn; spine vẫn giữ như Mini App |

**Mặc định M3, để đối chiếu** (đã ghi đè, trừ lớp phủ nhấn trên `FilledButton`):

| Cặp | Tỷ lệ | Ngưỡng |
| --- | --- | --- |
| Mặc định M3, `FilledButton` khóa: chữ `onSurface` 38% (≈ `#9D968F`) trên nền `onSurface` 12% (≈ `#E5E1DA`) | 2.24 | Được miễn, nhưng khó đọc ngoài nắng: ghi đè |
| Mặc định M3, `OutlinedButton` khóa: chữ `onSurface` 38% (≈ `#ADA7A0`) trên `surface-base` | 2.33 | Như trên: ghi đè |
| Mặc định M3, viền `Chip` bằng `outlineVariant` (= `line`) trên `surface-base` | 1.27 | 3: không đạt, ghi đè |
| Mặc định M3, lớp phủ nhấn `onSurface` 10% trên `surface-base` (≈ `#E9E6DE`) dưới chữ `accent` | 4.33 | 4.5: không đạt, ghi đè |
| Mặc định M3, lớp phủ nhấn `onPrimary` 10% trên `FilledButton` (≈ `#BC5A35`) dưới chữ `on-accent` | 4.51 | 4.5: đạt sát ngưỡng, giữ |

Màu lớp phủ tính bằng trộn alpha rồi làm tròn về hex; kiểm lại trên máy khi dựng.

## Typography

Figma: [Foundations → 11 text style](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2). Figma dùng Inter làm font đại diện; app thật dùng font hệ thống (SF trên iPhone, Roboto trên Android).

Một chồng font hệ thống: `-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif`. Không nạp web font: gói Mini App giới hạn 10 MB, mỗi file 3 MB, và font hệ thống hiển thị đủ dấu tiếng Việt.

**Đơn vị.** Cỡ chữ tính bằng `rem`, gốc 16px (`html { font-size: 100% }`), để chữ co giãn theo cỡ chữ của webview. Trong cột Cỡ, số thứ hai là giá trị px tương đương ở cỡ mặc định, dùng cho Figma Variables.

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
- Chữ phải co giãn theo cỡ chữ hệ thống của điện thoại (NFR-7). iOS: thử đặt `font: -apple-system-body` ở phần tử gốc để nhận Dynamic Type (cỡ mặc định của iOS là 17px, chấp nhận chênh 1px) `[ASSUMPTION: kiểm trên máy thật]`. Android: theo `textZoom` của webview Zalo.
- **Dự phòng có điều kiện**, chủ dự án đã duyệt: chỉ bật khi kiểm máy thật thấy webview Zalo khóa cỡ chữ (Open Questions 2); khi đó Hồ sơ có mục "Cỡ chữ" ba mức nhân gốc: Chuẩn ×1.0, Lớn ×1.25, Rất lớn ×1.5 (hành vi ở `EXPERIENCE.md`).
- Không cắt chữ bằng dấu ba chấm ở tên Loại phản ánh, nhãn nút, nhãn trạng thái; chữ xuống dòng.
- Không viết hoa toàn bộ, không giãn chữ, không chữ nghiêng.

### Web

Cùng chồng font hệ thống, không nạp web font. Thang chữ Web dùng lại token trên, thêm một token `web-heading` (20px) cho bậc giữa tiêu đề trang (`h1`) và tiêu đề mục (`h2`).

**Đơn vị.** Theme Ant Design nhận cỡ chữ bằng số px: `fontSize` 16, `fontSizeSM` 14, `fontSizeHeading1` đến `fontSizeHeading5` là 26 / 20 / 17 / 16 / 16 (bảng theme ở § Components). Các số này bằng đúng token rem ở gốc 16px. Người dùng phóng chữ bằng zoom trình duyệt (yêu cầu zoom 200% và reflow: `EXPERIENCE.md` § Accessibility Floor, Web). Màn của Cán bộ phường dưới 768px dùng cùng cách nhận cỡ chữ iOS như Mini App (`font: -apple-system-body` ở phần tử gốc trên Safari iOS) `[ASSUMPTION: kiểm trên máy thật]`.

| Token | Cỡ (px) / đậm | Dùng cho trên Web |
| --- | --- | --- |
| `display` | 30 / 600 | Số liệu ở `web-stat-card`; là chữ có kiểu riêng, không phải thẻ tiêu đề |
| `h1` | 26 / 600 | Tiêu đề trang (`web-page-header` khi trang có, nếu không `web-header`); tiêu đề `web-login` |
| `web-heading` | 20 / 600 | Tiêu đề Nhóm ở khung chi tiết của `web-split-view` (thẻ `h2`), tiêu đề khối lớn |
| `h2` | 17 / 600 | Tiêu đề mục, tiêu đề `web-modal`, tiêu đề "Việc cần làm" của `web-action-panel`, tiêu đề `web-chart` |
| `body` | 16 / 400 | Thân, ô nhập, ô chọn, ô bảng, mục menu |
| `body-strong` | 16 / 600 | Nút (thay `button` 17 của Mini App), tên dòng `web-list-row`, liên kết, mục menu đang chọn |
| `meta` | 14 / 400 | Dòng phụ, thời điểm, chữ chip lọc, nhãn `web-stat-card`, nhãn trục biểu đồ |
| `label` | 14 / 600 | Tiêu đề cột `web-table`, chip trạng thái, `web-hazard-tag`, chip lọc đang chọn |

Quy tắc:

- Quy tắc chữ của Mini App giữ nguyên trên Web: đậm tối đa 600, không cắt chữ ở nhãn nút và nhãn trạng thái, không viết hoa toàn bộ, không chữ nghiêng. Ant Design mặc định đặt chiều cao cố định và không xuống dòng ở nút, thanh đầu trang, mục menu, `Tag`: ghi đè ở § Components (Web — Ant Design 6 theme, Ghi đè thêm ngoài bảng) để chữ xuống dòng khi giãn chữ (WCAG 1.4.12) và ở 320px.
- `button`, `button-hero` và `tab` không dùng trên Web.
- Bậc tiêu đề tách khỏi cỡ chữ. `Typography.Title level={n}` sinh đúng thẻ `<hn>`, nên: cấp 1 là `h1` (26, một mỗi trang), cấp 2 là `web-heading` (20), cấp 3 là `h2` (17), cấp 4 là `body-strong` (16). Số liệu `display` không dựng bằng `Typography.Title`. Cỡ tiêu đề `web-header` ở trang có `web-page-header`: § Components, `web-header`. Bậc trong từng màn: `EXPERIENCE.md` § Accessibility Floor, Web.

### Mobile

Font là Roboto, font mặc định của Flutter trên Android (đã có trong chồng font của spine); không nạp font, không thêm token chữ. Thang chữ dùng lại token của Mini App; ánh xạ sang `TextTheme` ở § Components, Mobile — Material 3 theme.

**Đơn vị.** `fontSize` của Flutter tính bằng dp và tự nhân theo cỡ chữ hệ thống (`MediaQuery.textScalerOf`), nên token rem đổi thẳng sang số tương đương ở gốc 16: `body` 16, `meta` 14, `h1` 26. Không chặn `textScaler` ở cấp app.

| Token | Cỡ (dp) / đậm | Dùng cho trên Mobile |
| --- | --- | --- |
| `h1` | 26 / 600 | Tên Loại phản ánh ở đầu Chi tiết Nhiệm vụ; tiêu đề `mobile-login`, `mobile-permission-explainer`, `mobile-update-blocker` |
| `h2` | 17 / 600 | Tiêu đề `top-bar` (`AppBar`), tiêu đề khối của `mobile-detail-section`, tiêu đề `mobile-decline-sheet` và hộp thoại |
| `body` | 16 / 400 | Thân, ô nhập, `snackbar`, chữ mặc định của `Text` |
| `body-strong` | 16 / 600 | Dòng 1 của `mobile-task-row`, Hạn chót ở đầu Chi tiết Nhiệm vụ, nhãn ô nhập, liên kết |
| `meta` | 14 / 400 | Dòng 2 và 3 của `mobile-task-row`, chú thích ảnh, chữ chip lọc chưa chọn, dòng phiên bản ở `mobile-update-blocker` |
| `label` | 14 / 600 | Chip trạng thái, chip lọc đang chọn |
| `button` | 17 / 600 | Nút chính, nút phụ, `mobile-hazard-button` |
| `tab` | 13 / 400, đang chọn 600 | Nhãn `mobile-tab-bar`; số trên huy hiệu (đậm 600) |

`display` và `button-hero` không dùng trên Mobile.

Quy tắc:

- Quy tắc chữ của Mini App giữ nguyên: đậm tối đa 600; không cắt chữ bằng dấu ba chấm ở Loại phản ánh, nhãn nút, nhãn trạng thái, Hạn chót và tiêu đề màn (`top-bar`, tối đa hai dòng); không viết hoa toàn bộ, không chữ nghiêng.
- Bố cục chịu được cỡ chữ hệ thống 200% (C-10); từng component dàn lại theo bảng Reflow ở § Layout & Spacing, Mobile.
- **Ngoại lệ duy nhất:** nhãn `mobile-tab-bar` giữ giới hạn cỡ chữ 130% mặc định của `NavigationBar`. Icon vẫn rõ, TalkBack đọc đủ tên mục, nhấn giữ hiện tooltip chữ lớn trong 5 giây. Mọi chữ khác co giãn tới 200%, kể cả số trên huy hiệu; viên huy hiệu cao theo chữ (memlog 23/11 `(override)`; MB9 đã giải quyết). Cách kiểm: `EXPERIENCE.md` § Accessibility Floor, Mobile.

## Layout & Spacing

Figma: [Foundations → WRMS / Spacing](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

Một cột, cuộn dọc. Khung thiết kế trên Figma 375 × 812. Thêm bản 320px cho Chi tiết phản ánh Đã xử lý xong và B3 Vị trí để kiểm reflow. Chiều rộng tối thiểu hỗ trợ 320px, không cuộn ngang.

Lề trái phải `{spacing.screen-margin}`. Giữa các mục lớn `{spacing.section-gap}`. Thang khoảng cách là `{spacing.1}` đến `{spacing.5}`. Giá trị lẻ ngoài thang (đệm dòng, đệm đáy chân wizard, đệm chip) ghi ở frontmatter của component.

- **Danh sách:** các dòng nối liền, khoảng giữa dòng bằng 0, ngăn bằng một đường kẻ `{colors.line}`. Đầu danh sách có một đường kẻ trên.
- **Thanh đầu trang:** nút quay lại bên trái, tiêu đề giữa.
- **Chân wizard và thanh tab dưới:** cộng vùng an toàn đáy màn hình. Mô hình chân wizard ở `wizard-footer`.
- **Vùng chạm:** mọi điều khiển từ `{spacing.tap-min}` × `{spacing.tap-min}`, kể cả khi phần nhìn thấy nhỏ hơn (icon 20px, sao, nút bỏ ảnh).
- **Bản đồ** ở bước Vị trí rộng hết vùng nội dung, cao tối thiểu `{components.map-pin.minHeight}` `[ASSUMPTION]`.

**Reflow khi hẹp hoặc chữ lớn.** Áp khi khung dưới 360px hoặc cỡ chữ từ 125%.

| Component | Mặc định | Khi hẹp hoặc chữ lớn |
| --- | --- | --- |
| `before-after` | Hai cột bằng nhau, ảnh trước bên trái | Một cột, ảnh trước ở trên, cách `{spacing.3}` |
| `photo-tile` | Lưới ba cột | Lưới hai cột |
| `button-call` | Một cột | Vẫn một cột (một cột ở mọi cỡ) |

### Web

Khung thiết kế `{components.web-layout.designFrameWidth}` × `{components.web-layout.designFrameHeight}`. Ba vai trò dùng cùng ba khoảng màn dưới đây và reflow tới 320 CSS px; trang không bao giờ cuộn ngang (memlog 23/11 `(override)`; WCAG 1.4.10). Chỉ màn của Cán bộ phường được cam kết dùng trên điện thoại; màn của Admin và Lãnh đạo chỉ reflow (Open Questions W3, đã chốt).

- **Khung trang** (`web-layout`): dải Cảnh báo đỏ trên cùng khi có; dưới là Sider trái `{components.web-layout.siderWidth}` (thu gọn `{components.web-layout.siderCollapsedWidth}`) và vùng chính gồm thanh đầu trang cao tối thiểu `{components.web-layout.headerHeight}` và nội dung. Nội dung có lề `{spacing.web-page-margin}`; riêng `web-split-view` sát Sider và thanh đầu trang, không lề ngoài (mock B).
- **Split view** (`web-split-view`): danh sách trái rộng cố định `{components.web-split-view.listWidth}`; khung chi tiết chiếm phần còn lại (726px ở 1366px khi Sider mở) và hiện Chi tiết Nhóm ở bố cục một cột theo quy tắc khung chứa dưới đây.
- **Chi tiết Nhóm**: bố cục theo bề rộng khung chứa (CSS container query), không theo khung nhìn. Khung chứa rộng từ `{components.web-action-panel.twoColumnMinContainer}`: hai cột cách `{components.web-action-panel.columnGap}`, cột phải `web-action-panel` rộng `{components.web-action-panel.width}`, dính khi cuộn; cột trái co giãn, tối thiểu `{components.web-action-panel.sceneColumnMin}` (654px ở 1366px khi Sider mở, 822px khi thu gọn, 488px ở 1200px khi Sider mở). Hẹp hơn (khung phải của Hàng chờ; khung nhìn 768–1199px hoặc dưới 768px): một cột, `web-action-panel` đứng trên cột hiện trường, rộng hết khung, không dính `[ASSUMPTION]`.
- **Điều khiển**: cao `{spacing.web-control-height}` (nút, ô nhập, ô chọn, ô ngày, mục menu); `{spacing.web-control-height-sm}` chỉ cho chip lọc nhanh và nút trong dòng bảng, vẫn trên ngưỡng 24px của WCAG 2.5.8.
- **Dòng bảng** cao tối thiểu `{spacing.web-row-min}`, cao lên theo nội dung; dòng có ô nhập (`web-routing-table`) cao hơn.
- **Khoảng cách**: thang `{spacing.1}` đến `{spacing.5}` như Mini App; giữa các mục lớn `{spacing.section-gap}`.

Ba khoảng màn (hành vi từng khoảng: `EXPERIENCE.md` § Responsive & Platform, Web):

| Khung nhìn | Bố cục | Điều khiển và bảng |
| --- | --- | --- |
| Từ 1200px | Bố cục máy tính; dưới 1366px Sider có thể thu gọn `{components.web-layout.siderCollapsedWidth}` | Như các mục trên |
| 768–1199px | Một cột rộng tối đa 720px giữa vùng chính, Sider thu gọn, `web-action-panel` đứng trên cột hiện trường; Hàng chờ không chia đôi mà là danh sách `web-list-row` | Bảng giữ dạng bảng, ẩn cột phụ `[ASSUMPTION]`; bảng Quản trị cuộn ngang bên trong khung bảng |
| Dưới 768px (`web-mobile-shell`) | Một cột hẹp, Sider thành `Drawer`, lề `{spacing.web-page-margin}`; màn chụp ảnh `capture` chỉ có ở Cán bộ phường | Mọi điều khiển cao từ `{spacing.tap-min}`, không dùng cỡ `{spacing.web-control-height-sm}`; `web-table` thành danh sách `web-list-row` `[ASSUMPTION]`, trừ bảng Quản trị (giữ bảng, cuộn ngang trong khung) |

### Mobile

**Đơn vị.** Số đo ở frontmatter ghi bằng px; trên Flutter đọc là dp (logical pixel).

Chỉ điện thoại Android (C-1). Khung thiết kế 360dp dọc, kiểm ở 320dp; không thiết kế riêng cho máy tính bảng. Một cột, cuộn dọc, như Mini App.

- **Hướng màn:** không khóa (C-1 đổi 23/11 theo WCAG 1.3.4). Xoay ngang dùng cùng bố cục một cột, rộng tối đa 600dp, căn giữa; khung nhìn thấp dưới 480dp thì chỉ `top-bar` và `mobile-hazard-band` cố định, `mobile-action-bar` chuyển xuống cuối vùng cuộn `[ASSUMPTION]` (A36).
- **Lề** `{spacing.screen-margin}` như Mini App, không thêm token: nội dung rộng 312dp ở 360dp, 272dp ở 320dp (bằng Mini App ở 320px). Giữa các mục lớn `{spacing.section-gap}`.
- **Vùng chạm:** mọi điều khiển từ `{spacing.mobile-tap-min}` × `{spacing.mobile-tap-min}` (Android; Mini App dùng `{spacing.tap-min}`), giữ `materialTapTargetSize: padded`. Mọi chỗ component Mini App dùng `{spacing.tap-min}` (`top-bar`, `photo-tile`, `map-pin`, `image-viewer`, `snackbar`, `text-link`) đổi thành `{spacing.mobile-tap-min}` trên Mobile. Chip lọc nhìn cao `{spacing.web-control-height-sm}` nhưng vùng chạm vẫn `{spacing.mobile-tap-min}`.
- **Thao tác chính ở đáy** (C-4): nút chính nằm ở `mobile-action-bar` cố định cuối màn, cộng vùng an toàn đáy (`SafeArea`); không đặt thao tác chính ở góc trên. Hai nút đặt trong `OverflowBar`, cách `{spacing.3}`, đệm ngang `{components.wizard-footer.paddingX}`; khi không đủ chỗ: bảng Reflow bên dưới. Thanh cao tối đa `{components.wizard-footer.maxHeightRatio}` chiều cao khung nhìn, như `wizard-footer`.
- **Thanh tab** (`mobile-tab-bar`) chỉ hiện ở bốn màn tab; màn xếp chồng (Chi tiết Nhiệm vụ, Camera, Nộp Minh chứng…) ẩn thanh tab.

**Reflow khi hẹp hoặc chữ lớn.** Bảng reflow của Mini App vẫn áp cho `photo-tile`. Thêm:

| Component | Mặc định | Khi hẹp hoặc chữ lớn |
| --- | --- | --- |
| `mobile-action-bar` | Hai nút một hàng | Không đủ chỗ cho hai nhãn: `OverflowBar` xếp dọc, rộng hết vùng nội dung, nút chính dưới cùng `[ASSUMPTION]` (A22) |
| `top-bar` | Tiêu đề một dòng | Tiêu đề hai dòng, thanh cao theo chữ, tối thiểu `{components.top-bar.minHeight}` |
| `mobile-task-row` | Bốn dòng | Mỗi dòng xuống hàng, dòng cao lên; Hạn chót không bị cắt |
| `mobile-filter-chips` | `Wrap` | Thêm hàng chip, không cuộn ngang `[ASSUMPTION]` (A25); chiều cao ở 320dp × 200% đo khi dựng Figma (Mobile-5 không có mock; MB23) |
| `mobile-tab-bar` | Nhãn một dòng | Nhãn dừng ở 130% (ngoại lệ ở § Typography, Mobile) |

## Elevation & Depth

Phẳng. Phân cấp đến từ khoảng trắng, đường kẻ 1px và cỡ chữ, không từ bóng đổ.

Các lớp chồng:

- `modal` và Sheet của zmp-ui: lớp phủ `{colors.ink}` độ đục `{components.modal.scrimOpacity}`, không bóng `[ASSUMPTION]`.
- `image-viewer` phủ toàn màn nền `{colors.ink}`.
- `snackbar` nằm trên chân wizard hoặc thanh tab, không bóng; tách khỏi nền nhờ nền `{colors.ink}`.

`wizard-footer` không đè lên nội dung; dải mờ ở mép dưới vùng cuộn (§ Components) chỉ gợi ý rằng còn nội dung bên dưới, không che điều khiển nào.

### Web

Vẫn phẳng. Theme đặt mọi bóng của Ant Design bằng `none` (bảng theme, § Components), nên `Card`, `Modal`, `Popover`, `Dropdown`, nút, khung xổ của `Select` và `DatePicker` đều không bóng.

Các lớp chồng:

- `web-modal` và `Drawer` (kể cả Sider của `web-mobile-shell`): tách khỏi trang bằng viền 1px `{colors.line}` và lớp phủ `{colors.ink}` độ đục `{components.modal.scrimOpacity}`, như `modal` của Mini App. Lớp phủ không làm mờ: Ant Design 6.0–6.2 làm mờ mặc định, từ 6.3.0 tắt; spine giữ tắt. `web-compare` là route riêng, không phải lớp chồng.
- `web-notification-popover`, `Dropdown`, khung xổ của ô chọn: nền `{colors.surface-card}`, viền 1px `{colors.line}`, không lớp phủ.
- `web-alert-band` nằm trên cùng, dính khi cuộn, trên Sider và thanh đầu trang. Lớp phủ của `Modal` và `Drawer` che cả dải (mặc định Ant Design); dải vẫn đọc được dưới lớp phủ nhưng không bấm được khi hộp đang mở `[ASSUMPTION]`.
- `message` (thông báo ngắn): nằm ngay dưới dải và thanh đầu trang, không đè lên dải; hình ở § Components, Web — Ant Design 6 theme.
- `web-action-panel` dính khi cuộn (chỉ ở bố cục hai cột), không thêm bóng khi dính.
- Khung nhìn thấp dưới 500px (zoom lớn, điện thoại xoay ngang): chỉ dải còn dính; thanh đầu trang, `web-action-panel` và chân `web-compare` thành tĩnh `[ASSUMPTION]` (`EXPERIENCE.md` § Accessibility Floor, Web).

### Mobile

Vẫn phẳng. M3 mặc định có bóng hoặc tông nâng ở vài widget; theme tắt hết (§ Components, Mobile — Material 3 theme):

- `AppBar` (`top-bar`): `scrolledUnderElevation` 0, `surfaceTint` trong suốt, nên thanh không đổ bóng và không đổi màu khi nội dung cuộn dưới nó.
- `Card` (elevation 1, có bóng) không dùng cho danh sách; danh sách là dòng kẻ mảnh như Mini App.
- `NavigationBar` (`mobile-tab-bar`): không bóng (mặc định M3), tách khỏi nội dung bằng đường kẻ trên `{colors.line}`.

Các lớp chồng:

- `mobile-decline-sheet` và hộp thoại (`modal`): nền `{colors.surface-card}`, lớp phủ `{colors.ink}` độ đục `{components.modal.scrimOpacity}` thay `black54` của M3, không bóng.
- `mobile-camera` phủ toàn màn nền `{colors.ink}`, như `image-viewer`.
- `snackbar`: kiểu `floating` (thay `fixed` mặc định), nằm trên `mobile-action-bar` hoặc thanh tab, không bóng.
- `mobile-hazard-band` nằm ngay dưới `top-bar`, ngoài vùng cuộn, nên luôn thấy `[ASSUMPTION]` (A21).
- `mobile-update-blocker` là màn chặn toàn màn, không thanh tab, không lớp phủ.

## Shapes

Figma: [Foundations → WRMS / Radius](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2).

| Token | Giá trị | Dùng cho |
| --- | --- | --- |
| `rounded.lg` | 14px | Nút, ảnh hiện trường, ô ảnh, khung bản đồ, hộp thoại, `snackbar` |
| `rounded.md` | 12px | Khung icon Lĩnh vực, ảnh nhỏ ở hàng ảnh lỗi, nút điều khiển bản đồ |
| `rounded.sm` | 10px | Mục chọn Loại phản ánh, ô nhập `[ASSUMPTION cho ô nhập]`, khối `skeleton` |
| `rounded.full` | 9999px | Chip có nền (chỉ chip Đã xử lý xong ở đầu Chi tiết), huy hiệu số, nhãn Trước/Sau |

Dòng danh sách không có khung nên không bo. Khối lưu ý an toàn, khối nguy hại và `inline-message` vuông góc. Ảnh luôn theo góc khung chứa nó.

### Web

Cùng thang bo, gán theo vai trò thay vì theo component Mini App (phương án B):

| Token | Giá trị | Dùng cho trên Web |
| --- | --- | --- |
| `rounded.md` | 12px | Điều khiển: nút, ô nhập, ô chọn, ô ngày, nút điều khiển bản đồ (Ant Design `borderRadius`) |
| `rounded.lg` | 14px | Khung: `web-action-panel`, `web-stat-card`, `web-modal`, `web-notification-popover`, khung `web-login`, khung `web-map`, vùng ảnh `web-compare`, ảnh hiện trường (Ant Design `borderRadiusLG`) |
| `rounded.sm` | 10px | Phần nhỏ Ant Design tự dùng `borderRadiusSM` (điều khiển cỡ nhỏ, `Tag` thường) |
| `rounded.full` | 9999px | `web-filter-chips`, `web-hazard-tag`, nhãn AI ("đề xuất gom"...), huy hiệu số |

Khác Mini App: nút Web bo `{rounded.md}` (Mini App `{rounded.lg}`), ô nhập Web bo `{rounded.md}` (Mini App `{rounded.sm}`). Mục menu, dòng danh sách và dòng bảng vuông góc, rộng hết khung chứa (mock B). `Checkbox` 16px với `borderRadiusSM` 10px gần thành hình tròn, dễ lẫn `Radio`: hạ riêng bo `Checkbox` về khoảng 4px `[ASSUMPTION]`.

### Mobile

Cùng thang bo và cùng vai trò như Mini App, không theo Web: nút `{rounded.lg}`, ô nhập `{rounded.sm}`, hộp thoại và sheet `{rounded.lg}`. Hình mặc định của M3 đổi như sau:

| Widget M3 | Mặc định M3 | Trên Mobile |
| --- | --- | --- |
| `FilledButton`, `OutlinedButton` | Viên thuốc (`StadiumBorder`), tối thiểu 64 × 40 | `{rounded.lg}`, cao tối thiểu `{components.button-primary.minHeight}` |
| `BottomSheet` | Bo trên 28 | Bo trên `{rounded.lg}` |
| `Dialog` | Bo 28 | `{rounded.lg}` |
| `SnackBar` | Bo 4 | `{rounded.lg}`, như `snackbar` |
| `Chip`, `FilterChip` | Bo 8 | `{rounded.full}`, như `web-filter-chips` |
| `OutlineInputBorder` | Mặc định của widget | `{rounded.sm}`, như `text-input` |

Dòng Nhiệm vụ không có khung nên không bo. `inline-message`, khối Minh chứng chờ gửi và dải đỏ có góc vuông, không bo. Nút chụp của `mobile-camera` tròn `[ASSUMPTION]` (A26). Ảnh luôn theo góc khung chứa nó.

## Components

Component dựng trên zmp-ui 1.11. Spine chỉ nêu phần nhìn khác mặc định của zmp-ui; giá trị số nằm ở frontmatter. Hành vi ở `EXPERIENCE.md` § Component Patterns, cùng tên component. Figma: trang [Components](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) (21 component set, 11 component đơn).

### Quy tắc chung

- **Vòng tiêu điểm.** Mọi điều khiển có vòng tiêu điểm 2px `{colors.accent}`, cách mép 2px. Vòng hiện khi điều khiển nhận tiêu điểm từ bàn phím, thiết bị chuyển mạch (switch control) hay trình đọc màn hình `[ASSUMPTION]`.
- **Ghi đè mặc định zmp-ui:** chữ mờ trong ô nhập (placeholder), nút trong `Modal` và `Snackbar`, màu `Spinner`, màu `BottomNavigation`, theo các mục dưới. Không còn chỗ nào dùng xanh `#0068FF` của zmp-ui.
- **Icon.** Một bộ icon nét mảnh mã nguồn mở giấy phép MIT hoặc ISC, ví dụ Lucide (ISC). Nét 1.6px trên lưới 24. Chỉ nhúng icon dùng tới, không nhúng cả bộ (gói Mini App ≤ 10 MB). Không trộn hai bộ icon. Quy ước đã chốt trên Figma (Lucide): icon Lĩnh vực Thoát nước = `waves`, nút quay lại = `arrow-left`; 42 icon dùng tới nằm ở trang Foundations.

### Hành động

- **Nút chính** (`button-primary`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=4-12)) — Nền `{colors.accent}`, chữ `{colors.on-accent}` theo `{typography.button}`, rộng hết vùng nội dung, bo `{rounded.lg}`. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}` (4.97:1).
  - Biến thể **nút Gửi phản ánh** (`button-primary-hero`) ở Trang chủ: icon dấu cộng trong vòng tròn `{colors.on-accent}` độ đục `{components.button-primary-hero.iconCircleOpacity}`, tiêu đề `{typography.button-hero}`, phụ đề một dòng `{typography.meta}` `{colors.on-accent}` độ đục `{components.button-primary-hero.subtitleOpacity}`: "Rác, nước, mùi hôi, tiếng ồn" `[ASSUMPTION]`.
- **Nút phụ** (`button-secondary`) — Nền `{colors.surface-card}`, viền `{colors.border-input}`, chữ `{colors.ink}`, cùng kích thước nút chính. Khi nhấn: nền `{colors.surface-selected}`. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}`. Biến thể phá hủy trong hộp thoại ("Bỏ", "Xóa"): chữ `{colors.status-rejected}`.
- **Nút gọi điện** (`button-call`) — Giống nút phụ, thêm icon điện thoại nét mảnh bên trái; khi nhấn và khi khóa cũng như nút phụ. Nhãn gồm số và chức năng: "Gọi 115 · Cấp cứu", "Gọi 114 · Cứu nạn, cứu hộ", "Gọi 1022 · Tổng đài thành phố". Rộng hết vùng nội dung, không chia đôi hàng ở mọi cỡ. Dưới nhóm nút: một dòng số điện thoại dạng chữ `{typography.meta}` `{colors.ink-secondary}`, bôi chọn được để sao chép.
- **Liên kết** (`text-link`) — Chữ `{colors.accent}` theo `{typography.body-strong}`, không gạch chân, vùng chạm cao `{spacing.tap-min}`. Ví dụ: "Xem tất cả", "Mở lại".

### Khung màn

- **Thanh đầu trang** (`top-bar`) — Nền `{colors.surface-base}`, không đường kẻ dưới. Nút quay lại icon `arrow-left` nét mảnh. Tiêu đề `{typography.h2}`. Không có nút bên phải, trừ khi màn cần.
- **Thanh tab dưới** (`bottom-tab-bar`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=5-118)) — zmp-ui `BottomNavigation`. Bốn mục: Trang chủ, Phản ánh, Thông báo, Hồ sơ (tiêu đề màn của tab thứ hai vẫn là "Phản ánh của tôi"). Không hiện ở màn Xác nhận đã nhận. Icon nét mảnh 24px trên nhãn `{typography.tab}`. Mục đang chọn: icon và nhãn `{colors.accent}`, chữ đậm. Mục chưa chọn: `{colors.ink-secondary}`. Huy hiệu số chưa đọc trên icon Thông báo: nền `{colors.accent}`, chữ `{colors.on-accent}` 13px, viền 2px màu nền thanh. Cỡ chữ lớn: nhãn xuống hai dòng.
- **Thanh tiến độ 4 bước** (`wizard-progress`) — Dòng chữ "Bước N/4 · tiêu đề bước" (`{typography.body}`, phần "Bước N/4" đậm 600). Bốn tiêu đề, gọi tắt B1–B4: "Chọn loại phản ánh", "Ảnh và mô tả", "Vị trí", "Xem lại và gửi". Dưới là bốn đoạn; đoạn đã tới `{colors.accent}`, đoạn chưa tới `{colors.line-strong}`. Chữ mang thông tin; đoạn màu chỉ minh họa.
- **Chân wizard** (`wizard-footer`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=5-162)) — Nền `{colors.surface-base}`, chứa đúng một nút chính (Tiếp hoặc Gửi) và, khi nút khóa, một dòng lý do ngay trên nút: icon thông tin và chữ `{typography.meta}` `{colors.ink-secondary}`. Nội dung cuộn ở vùng phía trên chân, không bao giờ nằm dưới chân; mép dưới vùng cuộn có dải mờ cao `{spacing.4}`, từ trong suốt sang `{colors.surface-base}`, gợi ý rằng còn nội dung bên dưới. Chân cao tối đa `{components.wizard-footer.maxHeightRatio}` chiều cao khung nhìn; vượt quá thì chân thôi cố định và nằm ở cuối nội dung (điều kiện ở `EXPERIENCE.md`).

### Danh sách và trạng thái

- **Chip trạng thái** (`status-chip`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=6-70)) — Icon nét mảnh và nhãn `{typography.label}`, cùng token màu của trạng thái. Không nền, không viền. Mỗi trạng thái một hình icon riêng `[ASSUMPTION]`; tên ví dụ theo Lucide, đổi theo bản thư viện được chọn:

  | Nhãn | Hình icon | Ví dụ Lucide | Token màu |
  | --- | --- | --- | --- |
  | "Đã gửi" | Máy bay giấy | `send` | `{colors.status-submitted}` |
  | "Đã tiếp nhận" | Dấu tích | `check` | `{colors.status-received}` |
  | "Đang xử lý" | Đồng hồ | `clock` | `{colors.status-in-progress}` |
  | "Đã xử lý xong" | Vòng tròn có dấu tích | `circle-check` | `{colors.status-completed}` |
  | "Không được tiếp nhận" | Vòng tròn có dấu nhân | `circle-x` | `{colors.status-rejected}` |
  | "Ngoài thẩm quyền" | Mũi tên chỉ ra khỏi vòng tròn | `circle-arrow-out-up-right` | `{colors.status-closed}` |
  | "Cần bổ sung thông tin" | Bóng thoại có dấu hỏi | `message-circle-question` | `{colors.warning}` |
  | Nhãn nguy hại | Tam giác cảnh báo | `triangle-alert` | `{colors.warning}` |

  Riêng chip ở đầu Chi tiết khi Đã xử lý xong (`status-chip-header-completed`) có nền `{colors.status-completed-surface}`, bo `{rounded.full}`, để đánh dấu đỉnh hành trình.
- **Dòng danh sách** (`list-row`) — Không nền, không khung, đường kẻ dưới `{colors.line}`. Bên trái: khung icon viền `{colors.line}` bo `{rounded.md}`, chứa icon Lĩnh vực. Ở giữa: tên Loại phản ánh `{typography.body-strong}`, dòng phụ (nơi chốn hoặc thời điểm) `{typography.meta}` `{colors.ink-secondary}`, chip trạng thái, và nhãn nguy hại ở dòng riêng khi có. Bên phải: mũi tên chỉ sang phải 20px `{colors.ink-secondary}`. Khi nhấn: nền `{colors.surface-selected}`. Biến thể:
  - Không icon: dòng thông báo, dòng "N thông báo chưa đọc", dòng bản nháp, dòng Hồ sơ. Dòng thông báo chưa đọc có chấm `{colors.accent}` bên trái tiêu đề, tiêu đề `{typography.body-strong}`; đã đọc thì tiêu đề `{typography.body}`, không chấm.
  - **Dòng xem lại** ở B4 (bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí): nhãn `{typography.meta}` `{colors.ink-secondary}` ở trên, giá trị `{typography.body}` ở dưới (ảnh nhỏ cho Ảnh, bản đồ nhỏ và nguồn cho Vị trí; vị trí nhập tay thì chữ đã nhập và nguồn), mũi tên chỉ sang phải.
  - Dòng "Chưa tải thêm được." ở cuối danh sách: chữ `{typography.body}` và liên kết Thử lại.
- **Dòng thời gian** (`timeline`) — Danh sách dọc. Mốc đã qua: dấu mốc tròn trong suốt, viền mảnh `{colors.ink}`, icon dấu tích `{colors.ink}`. Mốc hiện tại: nền theo token màu của trạng thái hiện tại (bảng Chip trạng thái), icon `{colors.surface-card}`. Đường nối `{colors.line-strong}` (trang trí). Tên mốc `{typography.body-strong}`, thời điểm `{typography.meta}` `{colors.ink-secondary}` dạng "14/11/2026 · 16:05".
- **Khung chờ** (`skeleton`) — Khối chữ nhật `{colors.line}` bo `{rounded.sm}`, mỗi dòng chữ một khối, sắp theo bố cục thật của màn (dòng danh sách, tiêu đề, ảnh). Không chuyển động, không hiệu ứng lấp lánh.

### Gửi phản ánh

- **Mục chọn Lĩnh vực/Loại phản ánh** (`category-picker`) — Năm dòng Lĩnh vực: khung icon viền `{colors.line}` bo `{rounded.md}`, icon nét mảnh, tên Lĩnh vực `{typography.body-strong}` `{colors.ink}`, mũi tên gập mở. Lĩnh vực đang mở: mũi tên quay xuống, các Loại hiện dưới; tên giữ `{colors.ink}`. Mỗi Loại là một dòng radio bo `{rounded.sm}`: vòng tròn viền `{colors.ink-secondary}`. Loại đang chọn: nền `{colors.surface-selected}`, chữ `{typography.body-strong}`, vòng tròn viền và chấm giữa `{colors.accent}`. Loại phản ánh không có icon riêng. Khối `safety-note` nằm ngay dưới dòng Loại đang chọn, thụt theo lề của dòng.
- **Ô ảnh** (`photo-tile`) — Lưới ô vuông cách `{spacing.2}`; số cột theo bảng reflow ở § Layout & Spacing. Bộ đếm "2/5 ảnh" `{typography.meta}` ở đầu khối, ngoài lưới.
  - Mặc định: bo `{rounded.lg}`, viền `{colors.line}`, ảnh phủ kín. Góc phải trên là nút bỏ ảnh: icon dấu nhân trên vòng tròn `{colors.surface-base}` độ đục `{components.photo-tile.removeButtonOpacity}`, vùng chạm `{spacing.tap-min}`.
  - Đang tải: lớp phủ `{colors.surface-base}` độ đục `{components.photo-tile.loadingOverlayOpacity}` và `Spinner` màu `{colors.ink}`; không có chữ trên lớp phủ.
  - Ô cuối là "Thêm ảnh": viền nét đứt `{colors.border-input}`, icon dấu cộng, chữ `{typography.meta}`.
  - Ảnh lỗi: tách khỏi lưới thành một hàng rộng hết vùng nội dung, nằm dưới lưới; nền đặc `{colors.surface-base}`, đường kẻ dưới `{colors.line}`. Trong hàng: ảnh nhỏ bo `{rounded.md}` bên trái, câu lỗi `{typography.body}` `{colors.status-rejected}` kèm icon lỗi bên phải; dưới là hai `button-secondary` "Thử lại" và "Bỏ ảnh" chia đôi hàng (xếp chồng khi chữ xuống dòng).
- **Ô nhập** (`text-input`) — zmp-ui `Input` và `Input.TextArea`. Nhãn trên ô `{typography.body-strong}`; chữ trong ô `{typography.body}`; chữ mờ trong ô (placeholder) `{colors.ink-secondary}`; dòng hướng dẫn dưới ô (helper) `{typography.meta}` `{colors.ink-secondary}`. Nền `{colors.surface-card}`, viền `{colors.border-input}`, bo `{rounded.sm}`. Đang nhập: viền dày `{colors.accent}`. Lỗi: viền dày `{colors.status-rejected}`, câu lỗi dưới ô cùng màu, có icon. Ô mô tả cao tối thiểu ba dòng.
- **Bản đồ và ghim** (`map-pin`) — Khung bản đồ bo `{rounded.lg}`, viền `{colors.line}`. Nền bản đồ do MapLibre vẽ (hoặc Leaflet nếu S6 không đạt), cùng một file dữ liệu; spine không định màu.
  - Ghim: `{colors.accent}`, chân nhọn chỉ đúng điểm; viền kép gồm viền trong `{colors.surface-card}` và viền ngoài `{colors.ink}`, để nổi trên nền bản đồ sáng lẫn tối.
  - Ranh giới phường: nét đứt `{colors.ink}` trên lớp lót liền `{colors.surface-card}`.
  - Góc phải trên bản đồ: hai nút "+" và "−" chồng dọc.
  - Dưới bản đồ, theo thứ tự: dòng nguồn "Vị trí lấy từ: ..." `{typography.meta}` `{colors.ink-secondary}`; nhóm "Dịch ghim" gồm bốn nút mũi tên lên, xuống, trái, phải xếp một hàng cách `{spacing.2}`; nút phụ "Dùng vị trí hiện tại" (và "Đặt ghim ở giữa bản đồ" khi chưa có ghim); ô nhập vị trí (`text-input` một dòng, nhãn `b3.text-label`), ở trạng thái khóa khi vị trí lấy từ GPS hoặc EXIF. Ô này thêm ngày 24/12/2026, chưa có hình trên Figma.
  - Mọi nút điều khiển bản đồ: `{spacing.tap-min}` × `{spacing.tap-min}`, nền `{colors.surface-card}`, viền `{colors.border-input}`, bo `{rounded.md}`, icon `{colors.ink}`.
- **Khối lưu ý an toàn** (`safety-note`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=7-118)) — Ở B1, ngay dưới dòng Loại đang chọn. Không nền, viền trái `{colors.accent}`. Icon cảnh báo và tiêu đề "Lưu ý an toàn" `{typography.body-strong}` màu `{colors.warning}`. Ba ý `{typography.body}` màu `{colors.ink}`. Biến thể một dòng ở B2, phía trên ô Thêm ảnh: cùng viền trái và icon, chỉ một câu nhắc `{typography.body}`.
- **Đăng ký lần đầu** (`consent-block`) — Hai màn, cùng bố cục: dòng "Đăng ký lần đầu · 1/2" (hoặc "2/2") `{typography.meta}` `{colors.ink-secondary}`, tiêu đề `{typography.h1}`, thân `{typography.body}`, một `button-primary` ở cuối nội dung. Không ô đánh dấu.
  - Màn 1: tiêu đề "Vì sao cần số điện thoại", đoạn giải thích, nút chính. Biến thể `SELF_ENTRY`: một `text-input` số điện thoại thay cho phần chờ người dùng chia sẻ số qua Zalo.
  - Màn 2: dòng số đã nhận `{typography.body-strong}` (chỉ khi đã có số); tóm tắt ba dòng, mỗi dòng một icon dấu tích `{colors.ink-secondary}`, cách nhau `{spacing.3}`; dòng gập mở "Xem đầy đủ nội dung" chữ `{typography.body-strong}`, mũi tên, đường kẻ trên và dưới `{colors.line}`; phần chi tiết mở ra gồm các mục, mỗi mục một tiêu đề nhỏ `{typography.body-strong}` và đoạn `{typography.body}`; nút chính "Tôi đồng ý".

### Theo dõi

- **Cặp ảnh trước/sau** (`before-after`, [Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=9-217)) — Hai ảnh cách `{spacing.3}`, bo `{rounded.lg}`, không viền; ảnh trước bên trái, ảnh sau bên phải (xếp một cột theo bảng reflow ở § Layout & Spacing).
  - Nhãn "Trước" và "Sau" ở góc trái trên mỗi ảnh: viên `{rounded.full}`, nền `{colors.surface-base}` độ đục `{components.before-after.labelBackgroundOpacity}`, chữ `{typography.label}`; "Trước" màu `{colors.ink}`, "Sau" màu `{colors.status-completed}`.
  - Chú thích dưới ảnh, căn giữa, `{typography.meta}` `{colors.ink-secondary}`.
  - Ảnh tải lỗi: ô cùng tỉ lệ nền `{colors.line}`, icon ảnh lỗi `{colors.ink-secondary}` và chữ "Ảnh chưa tải được." `{typography.meta}` `{colors.ink}` ở giữa.
- **Xem ảnh toàn màn** (`image-viewer`) — zmp-ui `ImageViewer`, nền `{colors.ink}`. Thanh trên: nút Đóng (icon dấu nhân) và bộ đếm "1/2" `{typography.label}` `{colors.surface-base}`. Hai nút mũi tên trái, phải ở mép dưới, `{spacing.tap-min}` × `{spacing.tap-min}`, icon `{colors.surface-base}`.
- **Khối chấm sao** (`rating`) — Tiêu đề `{typography.h2}`. Năm nút sao, icon sao nét mảnh `{colors.accent}`; sao đã chọn tô đặc `{colors.accent}`. Dòng phụ `{typography.meta}` `{colors.ink-secondary}`. Nút chính "Gửi đánh giá" bên dưới. Sau khi gửi đánh giá: năm sao cố định, không còn là nút.
- **Khối nguy hại** (`safety-note-hazard`) — Ở Chi tiết, ngay dưới đầu trang. Nền `{colors.warning-surface}`, viền `{colors.warning}` bao quanh và viền trái dày hơn cùng màu. Đầu khối: icon tam giác cảnh báo `{colors.warning}` và nhãn nguy hại nguyên văn (câu chữ ở `EXPERIENCE.md` § An toàn chất thải nguy hại) `{typography.body-strong}` `{colors.warning}`. Thân: lời khuyên an toàn `{typography.body}` `{colors.ink}`. Cuối khối: hai `button-call` cách `{spacing.3}`, rồi dòng số điện thoại dạng chữ.

### Thông báo và lớp chồng

- **Khối thông báo trong màn** (`inline-message`) — Không nền, viền trái, icon cùng màu viền, tiêu đề tùy chọn `{typography.body-strong}`, thân `{typography.body}` `{colors.ink}`. Ba biến thể theo màu viền trái:
  - Lỗi chặn, viền `{colors.status-rejected}`: ngoài phường, mất mạng, từ chối quyền, token hết hạn.
  - Thông tin, viền `{colors.ink-secondary}`: bản đồ không hiện, đã giữ bản nháp, nội dung đồng ý vừa cập nhật, dòng "Đã trả lời · thời điểm".
  - Yêu cầu, viền `{colors.warning}`: khối "Cán bộ cần thêm thông tin" ở Chi tiết, gồm tiêu đề, nội dung yêu cầu nguyên văn và thời điểm `{typography.meta}`; nút chính "Trả lời" nằm dưới khối.
- **Hộp thoại xác nhận** (`modal`) — zmp-ui `Modal`. Nền `{colors.surface-card}`, bo `{rounded.lg}`, đệm `{spacing.5}`, lớp phủ `{colors.ink}` (độ đục ở § Elevation & Depth). Tiêu đề `{typography.h2}`, thân `{typography.body}`. Hai nút xếp một cột cách `{spacing.3}`: trên là `button-primary` "Ở lại", dưới là `button-secondary` chữ `{colors.status-rejected}` ("Bỏ", "Xóa").
- **Thanh báo ngắn** (`snackbar`) — zmp-ui `Snackbar`. Nền `{colors.ink}`, chữ `{typography.body}` `{colors.surface-base}`, bo `{rounded.lg}`, cách lề và cách mép trên chân wizard hoặc thanh tab `{spacing.4}`. Nút hành động ("Hoàn tác") bên phải: chữ `{typography.body-strong}` `{colors.surface-base}`, vùng chạm `{spacing.tap-min}`. Không dùng `{colors.accent}` trên nền này (3.08:1, không đạt).

### Web — Ant Design 6 theme

Một `ConfigProvider` với một theme light và `locale={viVN}`; `dayjs.locale('vi')`, ngày giờ dạng "DD/MM/YYYY · HH:mm" như `timeline` (không còn chữ tiếng Anh mặc định của `Table`, `Pagination`, `DatePicker`, `Form`). Spine chỉ nêu phần nhìn khác mặc định; component Ant Design không nhắc tới thì giữ mặc định sau khi nhận theme. Giá trị số của 20 component `web-*` nằm ở frontmatter; hành vi ở `EXPERIENCE.md`, cùng tên component. Tên token dưới đây đã kiểm với tài liệu Ant Design 6 ngày 23/11. Dấu † đánh tên chưa có trong `.working/antd6-notes.md`: kiểm lại khi dựng.

| Token Ant Design 6 | Giá trị | Từ spine |
| --- | --- | --- |
| `colorPrimary`, `colorLink` | `#B4481F` | `{colors.accent}` |
| `colorPrimaryHover`, `colorLinkHover` † | `#B4481F` | `{colors.accent}` |
| `colorPrimaryBorder` † (vòng tiêu điểm của nút, radio, checkbox, mục menu) | `#B4481F` | `{colors.accent}` |
| `lineWidthFocus` † | 2 | Quy tắc chung (vòng tiêu điểm 2px) |
| `controlOutline` † / `controlOutlineWidth` † (quầng tiêu điểm của ô nhập, ô chọn, ô ngày) | `#B4481F` / 2 | `{colors.accent}`; viền 1px cộng quầng 2px thành 3px `accent` |
| `colorTextBase`, `colorText` | `#271C14` | `{colors.ink}` |
| `colorTextSecondary`, `colorTextTertiary` | `#6B5C4C` | `{colors.ink-secondary}` |
| `colorTextDescription` †, `colorTextPlaceholder` †, `colorIcon` † | `#6B5C4C` | `{colors.ink-secondary}` |
| `colorIconHover` † | `#271C14` | `{colors.ink}` |
| `colorTextDisabled` † / `colorBgContainerDisabled` † | `#6B5C4C` / `#EBE1CE` | `{colors.ink-secondary}` / `{colors.line}` |
| `colorBgLayout` | `#FFFCF5` | `{colors.surface-base}` |
| `colorBgContainer`, `colorBgElevated` | `#FFFFFF` | `{colors.surface-card}` |
| `colorBorder` | `#94836F` | `{colors.border-input}` |
| `colorBorderSecondary` | `#EBE1CE` | `{colors.line}` |
| `colorSuccess` | `#2A6A38` | `{colors.status-completed}` |
| `colorWarning` | `#8A3A1A` | `{colors.warning}` |
| `colorError` | `#A33224` | `{colors.status-rejected}` |
| `colorInfo` | `#256A72` | `{colors.status-received}` |
| `controlItemBgActive`, `controlItemBgHover` | `#FBEFE6` | `{colors.surface-selected}` |
| `fontFamily` | Chồng font hệ thống | `{typography.body.fontFamily}` |
| `fontSize` / `fontSizeSM` | 16 / 14 | `{typography.body}` / `{typography.meta}` |
| `fontSizeHeading1` … `fontSizeHeading5` | 26 / 20 / 17 / 16 / 16 | `h1` / `web-heading` / `h2` / `body-strong` / `body-strong` |
| `lineHeight` † | 1.45 | `{typography.body.lineHeight}` |
| `lineHeightHeading1` … `lineHeightHeading4` † | 1.25 / 1.3 / 1.3 / 1.45 | `{typography.h1.lineHeight}` / `{typography.web-heading.lineHeight}` / `{typography.h2.lineHeight}` / `{typography.body-strong.lineHeight}` |
| `controlHeight` / `controlHeightSM` / `controlHeightLG` | 44 / 36 / 52 | `{spacing.web-control-height}` / `{spacing.web-control-height-sm}` / `{components.button-primary.minHeight}` |
| `borderRadius` / `borderRadiusLG` / `borderRadiusSM` | 12 / 14 / 10 | `{rounded.md}` / `{rounded.lg}` / `{rounded.sm}` |
| `boxShadow`, `boxShadowSecondary`; Button `primaryShadow`, `defaultShadow`, `dangerShadow` | `none` | § Elevation & Depth |
| `wireframe` | `false` | — |
| `motion` | `false` khi người dùng bật giảm chuyển động | `EXPERIENCE.md` |
| Button `fontWeight` / `contentFontSize` | 600 / 16 | `{typography.body-strong}` |
| Layout `siderBg`, `headerBg`, `bodyBg` | `#FFFCF5` | `{colors.surface-base}` |
| Layout `headerHeight` | 64 | `{components.web-layout.headerHeight}` |
| Menu `itemHeight` | 44 | `{spacing.web-control-height}` |
| Menu `itemSelectedBg` / `itemSelectedColor` | `#FBEFE6` / `#B4481F` | `{colors.surface-selected}` / `{colors.accent}` |
| Table `headerBg` / `headerColor` | `#FFFCF5` / `#6B5C4C` | `{colors.surface-base}` / `{colors.ink-secondary}` |
| Table `rowHoverBg`, `rowSelectedBg` | `#FBEFE6` | `{colors.surface-selected}` |
| Table `borderColor` | `#EBE1CE` | `{colors.line}` |
| Table `cellPaddingBlock` / `cellPaddingInline` | 14 / 16 | `{spacing.row-padding-y}` / `{spacing.4}` |
| Modal `contentBg` | `#FFFFFF` | `{colors.surface-card}` |

Điểm riêng của v6 ảnh hưởng tới hình:

- `Table` không có prop hay token dòng xen kẽ: nền `{colors.surface-base}` cho dòng chẵn gán bằng `rowClassName` và CSS.
- `Tag`: `variant="solid"` cho `web-hazard-tag`; `bordered={false}` cũ đổi thành `variant="filled"`.
- `Alert` lấy màu từ token toàn cục, không cho nền đặc riêng, nên `web-alert-band` tự dựng.

Ghi đè thêm ngoài bảng:

- `Badge` mặc định nền `colorError`: huy hiệu số đặt nền `{colors.accent}`, chữ `{colors.on-accent}`. Đỏ trên Web chỉ cho nguy hại và lỗi.
- `Tag.CheckableTag` đang chọn mặc định nền `colorPrimary` đặc: đổi theo `web-filter-chips`.
- Hover của nút chính và liên kết: Ant Design tự suy màu sáng hơn `accent` (3.90:1 với chữ trắng, bảng ở § Colors), nên bảng giữ `colorPrimaryHover` và `colorLinkHover` bằng `{colors.accent}`. Liên kết đứng riêng ("Xem tất cả", liên kết quay lại) gạch chân khi rê chuột và khi có tiêu điểm; liên kết nằm trong đoạn chữ (`web.err.merged`, câu trong `inline-message`) luôn gạch chân, vì `accent` chỉ chênh 3.08:1 với chữ `ink` và 1.19:1 với chữ `ink-secondary` (WCAG 1.4.1).
- Vòng tiêu điểm: vòng mặc định (`colorPrimaryBorder` tự suy, 1.99:1) thay bằng token ở bảng trên. Thêm quy tắc dự phòng toàn cục `:focus-visible { outline: 2px solid {colors.accent}; outline-offset: 2px }` cho phần tử tự dựng và ô tiêu đề cột sắp được (`th` có `tabIndex`); trong `web-alert-band` `outline-color` là `{colors.on-accent}` (6.91:1 trên nền đỏ) `[ASSUMPTION]`. Điều khiển chỉ vẽ tiêu điểm bằng `box-shadow` (ô nhập, ô chọn) thêm `outline: 2px solid transparent`, để chế độ tương phản cao của Windows (`forced-colors`) vẫn vẽ được vòng.
- Vạch đang chọn (dòng `web-split-view`, mục `web-menu`) dựng bằng `border`, không bằng `box-shadow` (mock vẽ `box-shadow: inset`; `forced-colors` bỏ mọi bóng).
- Chiều cao và xuống dòng (WCAG 1.4.12, reflow 320px): `Button` `height: auto; min-height: {spacing.web-control-height}` (nút trong dòng `{spacing.web-control-height-sm}`), `white-space: normal`; `Layout.Header` `height: auto; min-height: {components.web-layout.headerHeight}; line-height: normal`; mục `Menu` `height: auto; min-height: {spacing.web-control-height}; white-space: normal`, không cắt chữ bằng dấu ba chấm; `Tag`, `web-hazard-tag` và giá trị đã chọn của `Select` được xuống dòng.
- `Switch` (âm báo ở Web-3), `Radio.Group` dạng thẻ (Web-21) và `DatePicker.RangePicker` (bộ lọc khoảng ngày): dùng mặc định Ant Design theo theme ở bảng trên, không tự dựng; mock vẽ phỏng theo, FE không chép điều khiển `span` của mock.
- `Table`: mọi cột sắp được đặt `sortDirections: ['ascend', 'descend']` (hành vi ở `EXPERIENCE.md`, `web-table`).
- Icon: icon trong nội dung và menu dùng cùng bộ nét mảnh với Mini App (Lucide, nét 1.6px); icon nội bộ của component Ant Design (mũi tên ô chọn, lịch, mũi tên sắp cột) giữ hình mặc định `[ASSUMPTION]`, màu theo `colorIcon` ở bảng trên.
- `message` (thông báo ngắn sau lệnh ghi): hình như `snackbar` của Mini App: nền `{components.snackbar.background}`, chữ `{components.snackbar.typography}` màu `{components.snackbar.foreground}`, icon cùng màu chữ, bo `{components.snackbar.radius}`, không bóng (16.23:1). Đặt `top` bằng chiều cao thật của dải đỏ cộng thanh đầu trang, để hộp nằm ngay dưới hai thanh, không đè dải. Không dùng cho lỗi.

**Nút trên Web.** Ant Design `Button`, không thêm tên component. Cao tối thiểu `{spacing.web-control-height}`, chữ dài thì xuống dòng và nút cao lên, bo `{rounded.md}`, chữ `{typography.body-strong}`, rộng theo chữ (trừ `web-login`).

- Nút chính: nền `{colors.accent}`, chữ `{colors.on-accent}`. Tối đa một nút chính mỗi vùng thao tác.
- Nút phụ: nền `{colors.surface-card}`, viền `{colors.border-input}`, chữ `{colors.ink}`.
- Nút phá hủy ("Từ chối Phản ánh…"): như nút phụ, chữ `{colors.status-rejected}` (mock B). Không bao giờ là nút chính.
- Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}` (4.97:1), như Mini App. Nút khóa dùng `aria-disabled="true"` (hành vi ở `EXPERIENCE.md` § Accessibility Floor, Web).
- Trên một hàng: nút chính cuối hàng (phải), Hủy đầu hàng. Ngoại lệ hộp hết phiên (`web.modal.session`): không Hủy, không nút đóng; đầu hàng là liên kết Đăng xuất (`Button type="link"`, `web.btn.logout`) căn trái, vùng bấm cao `{spacing.web-control-height}`, chữ `{colors.accent}` gạch chân vì là lối ra duy nhất của hộp; dưới 768px hai điều khiển xếp dọc, Đăng nhập dưới cùng (hành vi ở `EXPERIENCE.md`, `web-modal`). Nhãn có "…" theo `EXPERIENCE.md` § Voice and Tone, Web. Dưới 768px hàng nút của `web-modal` và chân `web-compare` xếp dọc, rộng hết khung, nút chính dưới cùng.

**Dùng lại từ Mini App, cùng tên:** `status-chip`, `photo-tile` (chụp ảnh trên điện thoại), nhãn Trước/Sau của `before-after`, `inline-message`, `skeleton`, `text-link`, `timeline` (lịch sử Nhóm). Hình giữ như các mục trên.

### Web — Khung trang

- **Khung trang** (`web-layout`) — `Layout` nền `{colors.surface-base}`. Sider trái, đường kẻ phải `{colors.line}`. Đầu Sider: "WRMS" `{typography.body-strong}`, dưới là "Phường Hòa Xuân" `{typography.meta}` `{colors.ink-secondary}`, ngăn với menu bằng đường kẻ `{colors.line}` (mock B). Sider thu gọn chỉ còn icon menu; tên mục hiện bằng tooltip (hành vi ở `EXPERIENCE.md`, `web-layout`).
- **Dải Cảnh báo đỏ** (`web-alert-band`) — tự dựng. Rộng hết cửa sổ, trên cùng, cao tối thiểu `{components.web-alert-band.minHeight}`, đệm ngang `{spacing.5}`. Nền `{colors.status-rejected}`. Một hàng: icon `triangle-alert` 20px, câu cảnh báo `{typography.body-strong}`, liên kết "Xem" ở cuối hàng (phải); tất cả `{colors.on-accent}`. Liên kết gạch chân vì không có màu riêng để báo là liên kết; vùng bấm cao `{spacing.web-control-height}`. Chữ dài thì xuống dòng và dải cao lên, không cắt chữ; dưới 768px dải chỉ in phần đầu câu và Xem (`EXPERIENCE.md`, `web-alert-band`). Không có nút đóng. Lãnh đạo không thấy dải (Open Questions W14).
- **Menu** (`web-menu`) — `Menu` chế độ inline, tối đa hai cấp; cấp hai thụt vào. Mục cao tối thiểu `{spacing.web-control-height}`, nhãn dài xuống dòng: icon 20px và nhãn `{typography.body}`, cùng `{colors.ink}`. Mục có cấp con ("Quản trị") có mũi tên gập mở `{colors.ink-secondary}`. Rê chuột: nền `{colors.surface-selected}`. Mục đang chọn: nền `{colors.surface-selected}`, icon và chữ `{colors.accent}` đậm 600 (4.78:1), vạch 3px `{colors.accent}` ở mép phải mục (mock B). Số đếm (Hàng chờ) là huy hiệu cuối hàng, nền `{colors.accent}` chữ `{colors.on-accent}` bo `{rounded.full}`.
- **Thanh đầu trang** (`web-header`) — `Layout.Header`, nền `{colors.surface-base}`, đường kẻ dưới `{colors.line}` (mock B), đệm ngang `{spacing.web-page-margin}`, cao tối thiểu `{components.web-layout.headerHeight}`, cao lên khi chữ xuống dòng. Trái: tiêu đề trang `{typography.h1}` (độ dài ở `EXPERIENCE.md`, `web-header`); ở trang có `web-page-header` (Chi tiết Nhóm, Nghiệm thu), tiêu đề là tên mục menu cha, cỡ `{components.web-header.titleOnDetail}` `[ASSUMPTION]`. Phải: chuông (chỉ Cán bộ phường) là nút icon vuông `{spacing.web-control-height}`, icon `bell` `{colors.ink}`, huy hiệu số chưa đọc như huy hiệu menu; sau chuông là tài khoản: tên `{typography.body}` `{colors.ink}`, vai trò `{typography.meta}` `{colors.ink-secondary}` (Lãnh đạo thêm chữ "Chỉ xem"), mũi tên mở `Dropdown`.
- **Popover thông báo** (`web-notification-popover`) — `Popover` dưới chuông, dựng thành hộp không chặn (hành vi ở `EXPERIENCE.md`), rộng `{components.web-notification-popover.width}`, nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`, không bóng. Thân: khoảng 10 dòng `web-list-row` biến thể thông báo. Dòng chưa đọc có chấm `{colors.accent}` 8px bên trái và tiêu đề `{typography.body-strong}`; dòng đã đọc tiêu đề `{typography.body}`, không chấm; thời điểm `{typography.meta}` `{colors.ink-secondary}`. Chân: `text-link` "Xem tất cả".
- **Liên kết bỏ qua** (`web.sr.skip`) — ẩn khỏi màn cho tới khi nhận tiêu điểm; khi có tiêu điểm hiện ở góc trên trái vùng nội dung, nền `{colors.surface-card}`, chữ `{typography.body-strong}` `{colors.accent}` gạch chân, đệm `{spacing.2}` `{spacing.3}`, có vòng tiêu điểm như mọi điều khiển. Mock dùng lớp `.sr` cùng kiểu `.sr:focus` này. Thứ tự tiêu điểm: `EXPERIENCE.md` § Interaction Primitives, Web.
- **Bố cục điện thoại** (`web-mobile-shell`) — dưới 768px, mọi vai trò (§ Layout & Spacing, Web). Nút menu (icon `menu`, vuông `{spacing.tap-min}`) ở đầu thanh đầu trang mở Sider dạng `Drawer` từ trái, rộng `{components.web-layout.siderWidth}`, lớp phủ như `web-modal`. Dải Cảnh báo đỏ vẫn trên cùng. Mọi khung thành một cột; thứ tự khối ở `EXPERIENCE.md`.
- **Đăng nhập** (`web-login`) — `Form` trong khung rộng `{components.web-login.width}` giữa màn (trên điện thoại rộng hết vùng nội dung), nền trang `{colors.surface-base}`. Khung nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`, đệm `{spacing.5}`, không bóng. Tiêu đề "WRMS · Phường Hòa Xuân" `{typography.h1}`. Hai ô nhập `Input` (ô mật khẩu có nút hiện, ẩn mật khẩu; hành vi ở `EXPERIENCE.md`, `web-login`): nhãn trên ô `{typography.body-strong}`, ô cao `{spacing.web-control-height}`, viền `{colors.border-input}`, bo `{rounded.md}`, cách nhau `{spacing.4}`. Nút chính rộng hết khung.

### Web — Danh sách và bảng

- **Split view** (`web-split-view`) — hai khung cố định dựng bằng CSS grid, không dùng `Splitter` vì không kéo vạch chia (memlog 23/11 `(override)`); vạch chia 1px `{colors.line}` (HIG). Đầu khung danh sách: bộ lọc bốn ô `Select` cao `{spacing.web-control-height}` xếp lưới `{components.web-split-view.filterColumns}` cột (mỗi ô khoảng 176px), mỗi ô có nhãn nhìn thấy ở trên `{typography.label}` ("Lĩnh vực", "Loại phản ánh", "Mức ưu tiên", "Đơn vị chủ trì gợi ý"), nhãn dài xuống dòng `[ASSUMPTION]`; đệm `{spacing.3}` `{spacing.4}`, đường kẻ dưới `{colors.line}` (mock B). Dòng đang chọn: nền `{colors.surface-selected}` và vạch trái 3px `{colors.accent}` (khi nào giữ: `EXPERIENCE.md`, `web-split-view`). Khung chi tiết đệm `{spacing.5}`: đầu khung là tiêu đề Nhóm `{typography.web-heading}` và dòng phụ `{typography.meta}` `{colors.ink-secondary}`; dưới là Chi tiết Nhóm ở bố cục một cột (§ Layout & Spacing, Web), các mục ngăn bằng đường kẻ `{colors.line}` `[ASSUMPTION]`.
- **Dòng danh sách Web** (`web-list-row`) — biến thể Web của `list-row`: không nền, không khung, đường kẻ dưới `{colors.line}`, đệm `{spacing.row-padding-y}` × `{spacing.4}`, cao tối thiểu `{spacing.web-row-min}`. Không khung icon Lĩnh vực, không mũi tên phải (mock B). Dòng Hàng chờ có ảnh nhỏ bên trái: vuông `{components.web-list-row.thumbSize}`, bo `{components.web-list-row.thumbRadius}`, ảnh phủ kín, cách chữ `{spacing.3}` (như ảnh nhỏ ở hàng ảnh lỗi của `photo-tile`) `[ASSUMPTION]`. Dòng đầu: tên Loại phản ánh và số Phản ánh `{typography.body-strong}` `{colors.ink}`, không accent kể cả khi tên là liên kết; liên kết gạch chân khi rê chuột hoặc có tiêu điểm. Dòng phụ `{typography.meta}` `{colors.ink-secondary}`: nơi chốn, thời điểm, Mức gợi ý, và nhãn khi có. Nhãn AI ("đang phân tích", "chưa phân tích", "đề xuất gom") là viên viền `{colors.line-strong}` bo `{rounded.full}`, chữ `{typography.meta}` `{colors.ink-secondary}` (mock B); `web-hazard-tag` cũng đứng ở dòng phụ. Rê chuột: nền `{colors.surface-selected}`. Biến thể thông báo: chấm chưa đọc như `list-row`.
- **Tiêu đề khối Hàng chờ** (`web-queue-section`) — thêm 24/12/2026 (quyết định 53, 55; mock W-Hàng chờ khung C). Một hàng rộng hết khung danh sách, cao tối thiểu `{spacing.web-control-height}`, đệm ngang `{spacing.4}`, nền `{colors.surface-base}`, đường kẻ dưới `{colors.line}`. Tên khu `{typography.label}` `{colors.ink}`; số Nhóm trong ngoặc ngay sau tên, `{typography.meta}` `{colors.ink-secondary}` ("Đã tiếp nhận (2)"). Khu thu gọn được (Đã tiếp nhận, Đang xử lý): cả hàng là nút, chevron 20px `{colors.ink-secondary}` ở mép phải, hướng xuống khi mở, sang phải khi thu gọn; rê chuột nền `{colors.surface-selected}`. Khu Chờ tiếp nhận không có chevron. Khối Nhóm ghim đứng trên cùng: icon `triangle-alert` 16px và chữ `{colors.status-rejected}` (6.75:1 trên `{colors.surface-base}`), không chevron; dòng trong khối vẫn mang `web-hazard-tag`. Không tô màu riêng cho từng khu: trạng thái đọc ở tên khu, không ở màu `[ASSUMPTION]`. Hành vi: `EXPERIENCE.md`, `web-split-view`.
- **Khối trong trang** — khối mời `web.band.invite` là `inline-message` biến thể thông tin kèm một nút phụ và một liên kết. Các khối của Cần xử lý: tiêu đề khối `{typography.h2}`, dưới là các dòng `web-list-row`; khối rỗng là một dòng `{typography.body}` `{colors.ink-secondary}`.
- **Bảng** (`web-table`) — `Table`. Tiêu đề cột `{typography.label}` `{colors.ink-secondary}` trên nền `{colors.surface-base}`, là danh từ ngắn, không dấu câu cuối (HIG). Ô `{typography.body}` `{colors.ink}`; ô đầu dòng mở chi tiết là liên kết `{typography.body-strong}` `{colors.ink}` như tên ở `web-list-row` (để dưới 768px tên không đổi màu), gạch chân khi rê chuột hoặc có tiêu điểm; đệm `{spacing.row-padding-y}` × `{spacing.4}`, dòng cao tối thiểu `{spacing.web-row-min}`. Nền dòng xen kẽ: dòng lẻ `{colors.surface-card}`, dòng chẵn `{colors.surface-base}`; đường kẻ ngang `{colors.line}`, không kẻ dọc. Rê chuột và dòng được chọn: `{colors.surface-selected}`. Cột sắp được: cột chưa sắp mang icon hai chiều trung tính `{colors.ink-secondary}`; cột đang sắp mang icon một chiều (lên hoặc xuống) `{colors.accent}` và tiêu đề đậm `{typography.body-strong}` `{colors.ink}`, để không chỉ dựa vào màu (accent so với ink-secondary chỉ 1.19:1). Nút sắp phủ cả chiều cao ô tiêu đề (cách sắp ở `EXPERIENCE.md`, `web-table`). Ô đầu dòng của bảng Quản trị Web-15 → Web-19 không phải liên kết (Web-20 là liên kết mở chi tiết). Độ rộng cột cố định (memlog 23/11 `(override)`). Nút trong dòng cao `{spacing.web-control-height-sm}`. Bảng rộng hơn khung (bảng Quản trị dưới 1200px) cuộn ngang bên trong khung bảng, trang không cuộn ngang. Phân trang (`Pagination`) dưới bảng, căn phải.
- **Chip lọc nhanh** (`web-filter-chips`) — `Tag.CheckableTag`; không dùng `Segmented` (chỉ chọn một, và mục đang chọn chỉ tách khỏi rãnh bằng bóng, 1.02:1 khi bỏ bóng). Viên cao `{spacing.web-control-height-sm}`, bo `{rounded.full}`, đệm ngang `{spacing.3}`, cách nhau `{spacing.2}`. Chưa chọn: nền `{colors.surface-card}`, viền `{colors.border-input}`, chữ `{typography.meta}` `{colors.ink}`. Đang chọn: nền `{colors.surface-selected}`, viền và chữ `{colors.accent}`, chữ `{typography.label}`, dấu tích (icon `check` 16px, `{colors.accent}`) đứng trước chữ (4.78:1). Số nằm trong nhãn ("Chưa đọc 2"), không thêm huy hiệu.

### Web — Trạng thái

- **Chip trạng thái** — dùng lại `status-chip`: icon nét mảnh và chữ `{typography.label}`, không nền. Nhãn tiếng Việt hoàn toàn cho cả Nhóm và Nhiệm vụ, không hiện enum tiếng Anh. Hai bảng dưới là nơi duy nhất ghi icon và màu của nhãn trạng thái Web; chữ nhãn chốt ở `EXPERIENCE.md` § Voice and Tone, Web (cột Nhãn Web ở đây chỉ để dò), nối hai file bằng cột trạng thái gốc. Nhãn là đề xuất `[ASSUMPTION]`, chờ chủ dự án duyệt (Open Questions W12); riêng "Ngoài thẩm quyền" là nguyên văn PRD. Tên icon là ví dụ theo Lucide.

  Trạng thái Nhóm (màu và icon như bảng Chip trạng thái của Mini App; "Chờ tiếp nhận" dùng token và icon của "Đã gửi"):

  | Trạng thái gốc | Nhãn Web | Ví dụ Lucide | Token màu |
  | --- | --- | --- | --- |
  | Submitted | "Chờ tiếp nhận" | `send` | `{colors.status-submitted}` |
  | Received | "Đã tiếp nhận" | `check` | `{colors.status-received}` |
  | In Progress | "Đang xử lý" | `clock` | `{colors.status-in-progress}` |
  | Completed | "Đã xử lý xong" | `circle-check` | `{colors.status-completed}` |
  | Rejected (từng Phản ánh) | "Đã từ chối" | `circle-x` | `{colors.status-rejected}` |
  | Closed | "Ngoài thẩm quyền" | `circle-arrow-out-up-right` | `{colors.status-closed}` |

  Trạng thái Nhiệm vụ:

  | Trạng thái gốc | Nhãn Web | Ví dụ Lucide | Token màu |
  | --- | --- | --- | --- |
  | Assigned | "Đã giao" | `send` | `{colors.status-submitted}` |
  | Accepted | "Đã nhận" | `check` | `{colors.status-received}` |
  | Declined | "Người nhận từ chối" | `user-x` | `{colors.warning}` |
  | Submitted | "Chờ nghiệm thu" | `clipboard-check` | `{colors.status-in-progress}` |
  | Approved | "Đã duyệt" | `circle-check` | `{colors.status-completed}` |
  | Returned | "Bị trả lại" | `undo-2` | `{colors.warning}` |
  | Cancelled | "Đã thu hồi" | `ban` | `{colors.status-closed}` |
  | On Hold | "Tạm dừng" | `octagon-pause` | `{colors.status-rejected}` |

  "Đã giao" và "Đã thu hồi" cùng hex (như "Đã gửi" và "Ngoài thẩm quyền"); "Người nhận từ chối" và "Bị trả lại" cùng `{colors.warning}`: phân biệt bằng chữ và icon khác hình. Declined không dùng "Bị từ chối" (chỉ khác "Đã từ chối" của Phản ánh một chữ, cùng hiện ở Chi tiết Nhóm) và không dùng `circle-x` (icon của "Đã từ chối").
- **Cờ nguy hại** — nhãn nguyên văn PRD. "Chờ xác nhận" dùng `web-hazard-tag`. Ba nhãn còn lại là `status-chip` `[ASSUMPTION]`: "Đã xác nhận" `{colors.warning}` `triangle-alert` (như nhãn nguy hại của Mini App), "Đã gỡ" `{colors.status-closed}` `flag-off`, "Đã xử lý" `{colors.status-completed}` `circle-check`.
- **Mức ưu tiên** — nhãn nguyên văn "Thấp", "Trung bình", "Cao", là chữ trong dòng phụ, không tô màu, không icon `[ASSUMPTION]`. Mức gợi ý luôn có chữ "Mức gợi ý" đứng trước giá trị, dạng "Mức gợi ý: Cao" (`EXPERIENCE.md` § Voice and Tone, Web; mock B ghi không dấu hai chấm).
- **Nhãn thời hạn và theo dõi** — nguyên văn PRD. "quá hạn", "quá hạn đọc": `status-chip` `{colors.warning}`, icon `clock-alert`; "chưa đọc", "chưa xử lý": chữ `{typography.meta}` `{colors.ink-secondary}` trong dòng phụ `[ASSUMPTION]`.
- **Nhãn Cờ nguy hại chờ xác nhận** (`web-hazard-tag`) — `Tag` `variant="solid"`: viên bo `{rounded.full}`, nền `{colors.status-rejected}`, chữ `{typography.label}` `{colors.on-accent}` (6.91:1), icon `triangle-alert` 16px cùng màu chữ. Nhãn đỏ FR-13; chỗ thứ hai được dùng nền đặc đỏ (§ Colors, Web). Nhãn chỉ để đọc: không con trỏ tay, không hover; icon tam giác bắt buộc (phân biệt với nút chính, § Colors, Web); chữ dài xuống dòng.

### Web — Chi tiết Nhóm và thao tác

- **Đầu trang chi tiết** (`web-page-header`) — tự dựng, đầu vùng nội dung, xếp dọc cách nhau `{spacing.2}`: liên kết quay lại (icon `arrow-left` và tên trang trước, `{typography.body-strong}` `{colors.accent}`); tiêu đề `{typography.h1}`; `status-chip`; dòng phụ `{typography.meta}` `{colors.ink-secondary}`. Cách khối dưới `{spacing.section-gap}`.
- **Chi tiết Nhóm** — cùng một trang cho ba vai trò, nút theo quyền. Cột trái là hiện trường: ảnh (bo `{rounded.lg}`, tỉ lệ 4:3 như `before-after`), Phản ánh, bản đồ nhỏ (`web-map` biến thể nhỏ: một ghim và ranh giới phường như `map-pin`, không bộ lọc), lịch sử dạng `timeline`. Cột phải là `web-action-panel`, rồi danh sách Nhiệm vụ dạng `web-list-row`. Khung chứa hẹp thì xếp một cột (§ Layout & Spacing, Web). Với Lãnh đạo, khung tên "Theo dõi" (nội dung ở `EXPERIENCE.md`, `web-action-panel`); mỗi mốc trong ba mốc theo dõi là nhãn `{typography.meta}` `{colors.ink-secondary}` trên giá trị `{typography.body}`, như dòng xem lại của `list-row`. Mục Nhiệm vụ của Lĩnh vực thí điểm có thêm mốc `web.label.env-notice`, cùng dạng nhãn trên giá trị với các mốc khác của mục; chưa ghi thì "—" như "chưa có". Lần nộp gần nhất có Người đi cùng thì mục thêm dòng `mobile.label.companions` như ở Màn Nghiệm thu `[ASSUMPTION]` (A52). Hình: [`web-chi-tiet-nhom.html`](mockups/web-chi-tiet-nhom.html), khung A.
- **Cột Việc cần làm** (`web-action-panel`) — `Card` không bóng; bề rộng và độ dính theo bố cục ở § Layout & Spacing, Web; khi dính cách mép trên `{components.web-action-panel.stickyTop}`. Nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`, đệm `{spacing.5}`. Tiêu đề "Việc cần làm" `{typography.h2}`. Nút khóa kèm dòng lý do ngay dưới nút `{typography.meta}` `{colors.ink-secondary}`. Nút ghi Kết thúc xử lý nguy hại có dòng hệ quả ngay trên nút, `{typography.meta}` `{colors.ink}`, như chân `web-compare`. Các bước đánh số theo trạng thái Nhóm (Mức cuối → Phân luồng → Giao): số và tên bước `{typography.body-strong}`, nội dung `{typography.body}`, các bước ngăn bằng đường kẻ `{colors.line}`; nút của bước ở cuối bước, nút chính cuối hàng.
- **Bảng Gợi ý phân luồng** (`web-routing-table`) — `web-table`, mỗi dòng một Đơn vị. Các cột, cùng thứ tự với `EXPERIENCE.md`: ô chọn dòng (`Checkbox`, vùng bấm `{components.web-routing-table.rowSelectHitArea}`); radio chủ trì (`Radio` gốc, đã chọn `{colors.accent}`); tên Đơn vị `{typography.body-strong}` với vai trò (Đơn vị chủ trì hoặc Đơn vị phối hợp) `{typography.meta}`; lý do gợi ý `{typography.meta}` `{colors.ink-secondary}`; ô chọn Người nhận (`Select`; mỗi Nhiệm vụ đúng một Người nhận, FR-23); ô Hạn chót (`DatePicker` có giờ). Ô trong dòng cao `{spacing.web-control-height}`. Đơn vị ngoài hệ thống: ô chọn người thay bằng chữ "phối hợp ngoài hệ thống" `{typography.meta}` `{colors.ink-secondary}`. Dòng bỏ chọn giữ màu chữ (hành vi ở `EXPERIENCE.md`, `web-routing-table`). Thêm dòng bằng `text-link` "Thêm Đơn vị…" dưới bảng. Nút chính "Giao N Nhiệm vụ" cuối hàng, dưới bảng. Trong `web-action-panel` (khung hẹp) bảng luôn ở dạng xếp khối, ô có nhãn hiện; quy tắc ở `EXPERIENCE.md`, `web-routing-table`, Ràng buộc. Ô lỗi: viền `{colors.status-rejected}`, câu lỗi dưới ô cùng màu, như `text-input`. Khi FR-53 khóa nút giao: nút ở trạng thái khóa, câu "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" nằm trong `inline-message` viền `{colors.warning}` ngay trên nút `[ASSUMPTION]`.
- **Màn Nghiệm thu** (`web-compare`) — route riêng toàn màn `[ASSUMPTION]`, nền `{colors.surface-base}`. Hai cột bằng nhau cách `{spacing.5}`: Trước (ảnh Phản ánh) bên trái, Sau (ảnh Minh chứng) bên phải. Vùng ảnh nền `{colors.ink}`, bo `{rounded.lg}`, ảnh vừa khung, không cắt; nhãn "Trước", "Sau" như `before-after`. Lật ảnh: hai nút mũi tên vuông `{spacing.web-control-height}`, icon `{colors.surface-base}`, và bộ đếm "1/3" `{typography.label}` `{colors.surface-base}` nằm ở dải ngay dưới ảnh, nền `{components.web-compare.flipBarBackground}` đặc (16.23:1), không đặt thẳng trên ảnh (ảnh sáng làm icon kem còn khoảng 1:1). Dưới dải: chú thích `{typography.meta}` `{colors.ink-secondary}` (ảnh Sau có thời điểm và khoảng cách vị trí chụp, `EXPERIENCE.md`). Dòng `mobile.label.companions` ("Người đi cùng: {họ tên}, {họ tên}") `{typography.meta}` `{colors.ink-secondary}`: ở cột Sau ngay dưới ghi chú của Người nhận; ở mỗi lần của "Các lần nộp trước" ngay dưới dòng lần nộp; không có ai thì không có dòng `[ASSUMPTION]` (A52); hình: [`web-nghiem-thu.html`](mockups/web-nghiem-thu.html), khung A. Ô Kiểm tra hiện trường (tùy chọn): ô ghi chú `Input.TextArea` và `photo-tile`. Chân màn: nền `{colors.surface-base}`, đường kẻ trên `{colors.line}`, đệm `{spacing.4}` `{spacing.5}`; dòng hệ quả `{components.web-compare.consequence}` `{colors.ink}` ngay trên Duyệt khi có; "Trả lại…" (nút phụ) rồi "Duyệt" (nút chính) ở cuối hàng.
- **Hộp thoại** (`web-modal`) — `Modal`: nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`, đệm `{spacing.5}`, không bóng, lớp phủ như § Elevation & Depth. Tiêu đề `{typography.h2}`, cụ thể (không chung chung "Lỗi"), tối đa hai dòng (HIG); thân `{typography.body}`. Nút một hàng, căn phải, cách `{spacing.3}` (thứ tự và cách xếp dưới 768px: Nút trên Web). Nhãn ô bắt buộc có chữ "(bắt buộc)". Hộp thoại xác nhận thao tác phá hủy: nút cuối hàng là nút phá hủy (chữ `{colors.status-rejected}`), không có nút chính nền đặc. Danh sách chọn người trong "Tiếp nhận và chuyển…": mỗi dòng một radio, tên Cán bộ phường `{typography.body-strong}`, số Nhóm đang mở `{typography.meta}` `{colors.ink-secondary}`; dòng đang chọn nền `{colors.surface-selected}`, như mục Loại của `category-picker`.

### Web — Tổng quan và bản đồ

- **Ô số liệu** (`web-stat-card`) — `Card` không bóng: nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`, đệm `{spacing.5}`; các ô xếp lưới cách `{spacing.5}`. Số `{typography.display}` `{colors.ink}`, nhãn `{typography.meta}` `{colors.ink-secondary}` dưới số. Cả ô là một liên kết (đích ở `EXPERIENCE.md`, `web-stat-card`): rê chuột nền `{colors.surface-selected}`; mũi tên chỉ sang phải `{colors.ink-secondary}` ở góc phải trên `[ASSUMPTION]`.
- **Biểu đồ** (`web-chart`) — thư viện chưa chọn (Open Questions W11). Tiêu đề `{typography.h2}` nêu ý chính (HIG). Màu chuỗi theo § Colors, Web; cột có gốc 0; lưới ngang mảnh, thưa, `{colors.line}`; nhãn giá trị ghi thẳng trên cột hoặc điểm `{typography.label}` `{colors.ink}`; nhãn trục `{typography.meta}` `{colors.ink-secondary}`. Cột chồng nhiều trạng thái có khe trắng `{components.web-chart.segmentGap}` giữa các đoạn ("Đã gửi" và "Ngoài thẩm quyền" cùng hex). Nút phụ "Xem dạng bảng" ở góc phải trên (hành vi ở `EXPERIENCE.md`, `web-chart`).
- **Bản đồ điểm nóng** (`web-map`) — MapLibre (AD-21). Khung bo `{rounded.lg}`, viền `{colors.line}`. Khu vực có Phản ánh bị từ chối (Admin, Lãnh đạo bật trạng thái Đã từ chối): ranh giới nét đứt 2px `{colors.ink-secondary}`, nhãn ở giữa nền `{colors.surface-card}` viền `{colors.line}` bo `{rounded.md}`, chữ `{typography.body-strong}` `{colors.ink}`; không tô màu vùng theo số (memlog 27/11). Hình: [`web-ban-do.html`](mockups/web-ban-do.html) khung B. Dưới bản đồ là danh sách điểm `web-list-row`, cùng bộ lọc. Điểm: chấm `{colors.accent}` 16px, viền kép như ghim `map-pin` (trong `{colors.surface-card}`, ngoài `{colors.ink}`). Ranh giới phường như `map-pin`. Bộ lọc nằm trên bản đồ, góc trái trên: `web-filter-chips` trên tấm nền `{colors.surface-card}`, viền `{colors.line}`, bo `{rounded.lg}`. Nút phóng to, thu nhỏ như nút điều khiển `map-pin`, vuông `{spacing.web-control-height}`.

### Mobile — Material 3 theme

Một `ThemeData` light với `useMaterial3: true`. Spine chỉ nêu phần nhìn khác mặc định M3; widget không nhắc tới thì giữ mặc định sau khi nhận theme. Giá trị số của 16 component `mobile-*` nằm ở frontmatter (`mobile-companion-picker` và `mobile-notice-sheet` thêm ngày 24/12); hành vi và điều kiện hiện, ẩn nằm ở `EXPERIENCE.md`, dưới cùng tên component; mục này chỉ giữ hình. Nguồn kiểm mặc định M3: `.working/flutter-m3-notes.md`; kiểm lại trên Flutter 3.50 khi dựng.

**Dùng lại từ Mini App, cùng tên:** `button-primary`, `button-secondary`, `text-link`, `top-bar`, `status-chip`, `inline-message`, `text-input`, `photo-tile`, `image-viewer`, `map-pin` (bỏ nhóm Dịch ghim), `modal`, `snackbar`, `skeleton`, `list-row` (dòng thông báo ở Mobile-11, dòng Hồ sơ, tên ở khối Người đi cùng), `button-call` (nút gọi Công ty môi trường). Hình giữ như mục Mini App cùng tên sau khi nhận theme; chỉ vùng chạm đổi sang `{spacing.mobile-tap-min}`. Không dùng `timeline`: `/assignee` không trả lịch sử (Story 9.9).

**`ColorScheme`.** `ColorScheme(...)` ghi đủ hex, không dùng `fromSeed`: vai trò nào bỏ trống thì Flutter tự điền màu khác (ví dụ `outline`, `outlineVariant` thành `onSurface`), nên bảng dưới gán mọi vai trò. Trong một ô, dấu phẩy nối các vai trò cùng màu, dấu gạch chéo tách các nhóm; cột Hex và cột Từ spine theo đúng thứ tự đó.

| Vai trò `ColorScheme` | Hex | Từ spine |
| --- | --- | --- |
| `primary` / `onPrimary` | `#B4481F` / `#FFFFFF` | `{colors.accent}` / `{colors.on-accent}` |
| `primaryContainer`, `secondaryContainer` / `onPrimaryContainer`, `onSecondaryContainer` | `#FBEFE6` / `#B4481F` | `{colors.surface-selected}` / `{colors.accent}` (4.78:1) |
| `secondary` / `onSecondary` | `#6B5C4C` / `#FFFFFF` | `{colors.ink-secondary}` / `{colors.surface-card}` |
| `error` / `onError` | `#A33224` / `#FFFFFF` | `{colors.status-rejected}` / `{colors.on-accent}` |
| `errorContainer` / `onErrorContainer` | `#FFF7EE` / `#A33224` | `{colors.warning-surface}` / `{colors.status-rejected}` (6.51:1) |
| `surface`, `surfaceContainer` / `onSurface` / `onSurfaceVariant` | `#FFFCF5` / `#271C14` / `#6B5C4C` | `{colors.surface-base}` / `{colors.ink}` / `{colors.ink-secondary}` |
| `surfaceContainerLowest`, `surfaceContainerLow`, `surfaceContainerHigh` | `#FFFFFF` | `{colors.surface-card}` |
| `surfaceContainerHighest`, `outlineVariant` / `outline` | `#EBE1CE` / `#94836F` | `{colors.line}` / `{colors.border-input}` |
| `inverseSurface` / `onInverseSurface`, `inversePrimary` | `#271C14` / `#FFFCF5` | `{colors.ink}` / `{colors.surface-base}` |
| `scrim`, `shadow` / `surfaceTint` | `#271C14` / trong suốt | `{colors.ink}` / — |

**`TextTheme`.** `fontFamily` để trống (Roboto); mọi kiểu đậm tối đa 600.

| Kiểu M3 | Token spine | Ghi chú |
| --- | --- | --- |
| `headlineSmall` | `{typography.h1}` | |
| `titleLarge` | `{typography.h2}` | Tiêu đề `AppBar` |
| `titleMedium` | `{typography.body-strong}` | |
| `bodyLarge`, `bodyMedium` | `{typography.body}` | M3 đặt `bodyMedium` 14, mà đây là chữ mặc định của `Text`, `SnackBar` và thân `Dialog` |
| `bodySmall` | `{typography.meta}` | |
| `labelLarge` | `{typography.label}` | |
| `labelMedium` | `{typography.tab}` | Nhãn tab |
| `labelSmall` | `{typography.tab}` đậm 600 | `Badge` |
| Nút chính, nút phụ | `{typography.button}` | Đặt qua `style` của từng loại nút, vì nút M3 mặc định lấy `labelLarge` (đã gán `label`) |

**Ghi đè bắt buộc** (mặc định M3 lệch hướng B hoặc không đạt tương phản; tỷ lệ ở § Colors, Mobile):

- `FilledButton` (nút chính): bỏ viên thuốc 64 × 40, bo `{rounded.lg}`, cao tối thiểu `{components.button-primary.minHeight}`. Khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}` (4.97:1) thay mặc định 2.24:1, dòng lý do ngay trên nút như `wizard-footer`. Giữ lớp phủ nhấn mặc định (≈ `#BC5A35`, 4.51:1 với chữ `on-accent`).
- `OutlinedButton` (nút phụ): chữ `primary` mặc định đổi thành `{colors.ink}` (`mobile-hazard-button` dùng `{colors.status-rejected}`); viền `outline` = `{colors.border-input}` đã đúng; khóa như nút chính (mặc định 2.33:1); nhấn nền `{colors.surface-selected}`.
- `NavigationBar` (`mobile-tab-bar`): viên chỉ báo `secondaryContainer` thành trong suốt; nhãn đang chọn `onSurface` mặc định đổi thành `{colors.accent}` (5.27:1); icon đang chọn `onSecondaryContainer` = `{colors.accent}`, chưa chọn `onSurfaceVariant` = `{colors.ink-secondary}`, đã đúng sau ánh xạ. Tooltip của nhãn hiện 5 giây (`TooltipThemeData`) thay khoảng 1.5 giây mặc định.
- `Badge`: nền `error` mặc định đổi thành `{colors.accent}`, chữ `{colors.on-accent}` (5.40:1); `largeSize` 20 nhân hệ số cỡ chữ (tối đa gấp đôi), chữ không kẹp, `maxCount` 99 `[ASSUMPTION]` (A30).
- `AppBar` (`top-bar`): `centerTitle: true` (Android mặc định căn trái; spine giữ tiêu đề giữa như Mini App), `scrolledUnderElevation` 0, `toolbarHeight` tối thiểu `{components.top-bar.minHeight}` và tăng theo cỡ chữ (mặc định M3 cố định 64), tiêu đề `maxLines: 2`, không cắt; nền `surface` = `{colors.surface-base}`.
- `InputDecorationTheme` (`text-input`): `filled`, `fillColor` `{colors.surface-card}` (mặc định `surfaceContainerHighest` = `{colors.line}`), `OutlineInputBorder` bo `{rounded.sm}`, `floatingLabelBehavior: never` (nhãn nằm trên ô như Mini App). Viền `outline`, tiêu điểm `primary` 2px, lỗi `error` đã khớp `text-input` sau ánh xạ.
- `BottomSheet`, `Dialog`: bo `{rounded.lg}` thay 28; nền `{colors.surface-card}` (M3 lấy `surfaceContainerLow`, `surfaceContainerHigh`; hai vai trò này đã ánh xạ về `surface-card`, nên không cần đặt riêng); lớp phủ như `modal` thay `black54`. `Dialog` mặc định lấy tiêu đề `headlineSmall` (sau ánh xạ thành `h1`): đặt `titleTextStyle` `{typography.h2}`, như `modal`.
- `SnackBar` (`snackbar`): bo `{rounded.lg}` thay 4, `floating` thay `fixed`, chữ `{typography.body}`; thời gian hiện và hàng đợi theo `EXPERIENCE.md` § Accessibility Floor, Mobile (Thông báo động) `[ASSUMPTION]` (A30). Nền `inverseSurface` = `{colors.ink}`, khớp `snackbar`.
- `Chip`, `FilterChip`: viền `outlineVariant` (1.27:1) đổi thành `{colors.border-input}` (3.57:1), bo `{rounded.full}`. Đang chọn: nền `secondaryContainer` = `{colors.surface-selected}`, chữ và dấu tích `onSecondaryContainer` = `{colors.accent}` (4.78:1), viền `{colors.accent}`.
- Lớp phủ nhấn (`splashColor`, `highlightColor`): `onSurface` 10% (≈ `#E9E6DE`, chữ `accent` trên nó 4.33:1) đổi thành `{colors.surface-selected}` (4.78:1) `[ASSUMPTION]` (A30).
- `ProgressIndicator`: `{colors.ink}`, như `Spinner` của Mini App.

**Tiêu điểm bàn phím.** M3 chỉ phủ lớp mờ khoảng 10% khi có tiêu điểm (nút có tiêu điểm chỉ khác nút thường khoảng 1.2:1) và không có token vòng tiêu điểm chung, nên đặt riêng theo widget khi `WidgetState.focused` `[ASSUMPTION]` (A30):

| Widget | Khi có tiêu điểm |
| --- | --- |
| `FilledButton` | viền 2px `{colors.ink}` |
| `OutlinedButton`, `mobile-hazard-button`, `FilterChip` | viền 2px `{colors.accent}` |
| Dòng `InkWell` (`mobile-task-row`, `list-row`) | nền `{colors.surface-selected}` và viền 2px `{colors.accent}` |
| Điều khiển trên nền `{colors.ink}` (`mobile-camera`) | vòng 2px `{colors.surface-base}` |
| Điều khiển trên `mobile-hazard-band` | vòng 2px `{colors.on-accent}` |

Kiểm bằng bàn phím trên emulator và golden test.

**Quy tắc chung.**

- Vùng chạm: giữ `materialTapTargetSize: padded`; điều khiển tự dựng bằng `InkWell` tự đặt 48dp.
- Icon: Lucide nét 1.6px như Mini App và Web (memlog 23/11), không dùng `Icons` của Flutter (Material Icons, giấy phép Apache 2.0, trái quy tắc MIT/ISC). Gói dựng Lucide trên Flutter chưa chọn (Open Questions MB5). Icon nội bộ của widget M3 giữ mặc định `[ASSUMPTION]` (A30).
- Trợ năng: mọi nút có nhãn đọc; cách đọc dải đỏ và khối chờ gửi (tiêu điểm, `liveRegion` dự phòng) ở `EXPERIENCE.md` § Accessibility Floor, Mobile; kiểm bằng widget test `meetsGuideline` và TalkBack trên máy thật.

**Nút trên Mobile.** `FilledButton` và `OutlinedButton`, không thêm tên component.

- Nút chính: như `button-primary`, rộng hết vùng nội dung (trong `mobile-action-bar` hai nút thì chia đôi hàng). Tối đa một nút chính mỗi màn. Khóa: như `FilledButton` ở trên.
- Nút phụ: như `button-secondary`. Nút phá hủy ("Bỏ bản nháp", ở khối nháp kẹt và trong hộp thoại): kiểu nút phụ, chữ `{colors.status-rejected}`, theo biến thể phá hủy của `modal`; không bao giờ là nút chính.

### Mobile — Khung màn

- **Thanh tab dưới** (`mobile-tab-bar`) — `NavigationBar`, giống `bottom-tab-bar`. Bốn mục: Cần xử lý, Nhiệm vụ, Thông báo, Hồ sơ (`mobile.tab.labels`; tiêu đề màn của tab thứ hai là "Tất cả Nhiệm vụ"). Cao 80dp (mặc định M3), nền `{colors.surface-base}`, đường kẻ trên `{colors.line}`, không viên chỉ báo. Icon Lucide 24px trên nhãn `{typography.tab}`: Cần xử lý `clipboard-list`, Nhiệm vụ `list` `[ASSUMPTION]` (A45), Thông báo `bell`, Hồ sơ `user`; huy hiệu đặt ở góc trên bên phải icon Thông báo (hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html)). Mục đang chọn: icon và nhãn `{colors.accent}`, chữ đậm 600; chưa chọn: `{colors.ink-secondary}`. Huy hiệu số chưa đọc chỉ ở Thông báo (`Badge.count`): nền `{colors.accent}`, chữ `{colors.on-accent}` `{typography.tab}` đậm 600. Nhãn một dòng; cỡ chữ lớn thì dừng ở 130% (§ Typography, Mobile), khác Mini App (nhãn xuống hai dòng); huy hiệu không kẹp, viên cao theo chữ.
- **Thanh đầu trang** — dùng lại `top-bar` qua `AppBar`: nền `{colors.surface-base}`, tiêu đề giữa `{typography.h2}` (`mobile.page.titles`), tối đa hai dòng, không cắt; nút quay lại icon `arrow-left` vùng chạm `{spacing.mobile-tap-min}`, không bóng, không đổi màu khi cuộn. Bốn màn tab không có nút quay lại; tiêu đề vẫn ở giữa.
- **Thanh thao tác đáy** (`mobile-action-bar`) — giống `wizard-footer`, chứa tới hai nút: `Scaffold.bottomNavigationBar` bọc `SafeArea`, nền `{colors.surface-base}`, đệm ngang `{components.wizard-footer.paddingX}`, hai nút trong `OverflowBar` cách `{spacing.3}`. Nút nào hiện ở trạng thái nào: `EXPERIENCE.md`, `mobile-action-bar` và State Patterns (Vòng đời Nhiệm vụ trên app). Hình:
  - Một nút: nút chính rộng hết vùng nội dung. Hai nút (Chờ nhận): "Từ chối…" (nút phụ) bên trái, "Nhận Nhiệm vụ" (nút chính) bên phải `[ASSUMPTION]` (A22); dòng hệ quả `mobile.accept.consequence` `{components.mobile-action-bar.consequenceTypography}` `{components.mobile-action-bar.consequenceColor}` ngay trên hàng nút.
  - Đang gửi: nút khóa, chữ `btn.sending`. Khóa: dòng lý do ngay trên nút như `wizard-footer`.
  - Mép trên thanh có dải mờ cao `{components.wizard-footer.scrollHintHeight}`, từ trong suốt sang `{components.wizard-footer.scrollHintColor}`, báo còn nội dung bên dưới, như `wizard-footer` (hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html), khung A và A').

  Mobile-9 và Mobile-10 dùng cùng thanh với một nút chính (`mobile.btn.evidence-submit`, `mobile.btn.hazard-submit`; nút gửi ở Mobile-10 là `button-primary`, không phải `mobile-hazard-button`). Không đủ chỗ thì hai nút xếp dọc (§ Layout & Spacing, Mobile).
- **Dải đỏ** (`mobile-hazard-band`) — giống `web-alert-band`: ngay dưới `top-bar` của Chi tiết Nhiệm vụ, **ngoài vùng cuộn** (thứ tự từ trên xuống: `top-bar`, dải, vùng cuộn), rộng hết màn, cao tối thiểu `{components.web-alert-band.minHeight}`, nền `{colors.status-rejected}`. Hàng đầu: icon `triangle-alert` 20px và câu `{typography.body-strong}`; các dòng sau `{components.mobile-hazard-band.extraLineTypography}`; mọi chữ và icon `{colors.on-accent}` (6.91:1). Tạm dừng: `web.hazard.onhold`, dòng sau `mobile.hazard.onhold-leave`; Nhiệm vụ thuộc Lĩnh vực thí điểm thêm dòng gọi dừng `mobile.hazard.call-stop` và, khi cấu hình có số, nút gọi; có báo cáo nguy hại chờ gửi thì dòng cuối là `mobile.label.pending-hazard` kèm icon `cloud-upload`; Nhiệm vụ đã thu hồi vì nguy hại: một câu `mobile.hazard.leave` `[ASSUMPTION]` (A21). Nút gọi trên dải: `button-call` `mobile.btn.call-env` giữ nguyên hình (nền `{colors.surface-card}`, chữ `{colors.ink}`, viền `{colors.border-input}`), rộng hết vùng chữ của dải, cách dòng trên `{spacing.3}`; ngay dưới nút là dòng số `{typography.meta}` `{colors.on-accent}`; không dùng nền cam đất trên dải `[ASSUMPTION]` (A52). Không nút đóng; chữ dài thì xuống dòng và dải cao lên. Khi dải hiện, `mobile-action-bar` và `mobile-hazard-button` biến mất; nút gọi là nút duy nhất còn lại (ĐỈNH UJ-9 nhánh 1; hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html), khung B Tạm dừng ở Lĩnh vực thí điểm). Trạng thái và cách đọc: `EXPERIENCE.md`, `mobile-hazard-band`.
- **Đăng nhập** (`mobile-login`) — Mobile-1 và Mobile-2. Giống `web-login` nhưng không khung thẻ `[ASSUMPTION]` (A27): nội dung nằm thẳng trên nền `{colors.surface-base}`, rộng hết vùng giữa hai lề. Tiêu đề `web.login.title` `{typography.h1}`. Ô nhập theo `text-input` (cao từ `{spacing.mobile-tap-min}`, bo `{rounded.sm}`), cách nhau `{spacing.4}`; ô mật khẩu có nút hiện, ẩn mật khẩu vuông `{spacing.mobile-tap-min}` (`mobile.sr.password-toggle`). Nút chính rộng hết vùng nội dung. Dòng `mobile.help.admin` `{typography.meta}` `{colors.ink}` ở cuối màn. Các trạng thái lỗi: `EXPERIENCE.md`, `mobile-login`.
- **Giải thích quyền** (`mobile-permission-explainer`) — Mobile-3 (thông báo) và Mobile-14 (máy ảnh và vị trí), hiện trước hộp hỏi quyền của Android (C-7). Giống `consent-block`: tiêu đề `{typography.h1}`, thân `{typography.body}` `{colors.ink}`, một `button-primary` ở cuối nội dung. Mobile-3 thêm `text-link` "Để sau" `[ASSUMPTION]` (A28). Bị từ chối vĩnh viễn: thân `mobile.perm.denied`, nút chính "Mở Cài đặt". **Biến thể khối** (dải nhắc đầu Cần xử lý `mobile.notif.off`, khối mời đầu Thông báo): `inline-message` biến thể cảnh báo (viền trái `{components.mobile-permission-explainer.blockBorderLeft}`), icon `bell-off` `{components.inline-message.iconSize}` màu `{colors.warning}` `[ASSUMPTION]` (A45), chữ `{typography.body}` `{colors.ink}`, `text-link` ở dòng cuối; đứng trên dòng đầu của danh sách, không nút đóng `[ASSUMPTION]` (A40). Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html), khung B.
- **Cần cập nhật app** (`mobile-update-blocker`) — Mobile-13, khi server trả 426: màn chặn toàn màn, không thanh tab, không quay lại được (`PopScope(canPop: false)`). Giống `consent-block`: tiêu đề `mobile.update.title` `{typography.h1}`; rồi `message` của server, câu an toàn `mobile.hazard.safety` `{typography.body-strong}` `{colors.ink}`, `mobile.update.body`, `mobile.update.drafts` khi còn nháp, dòng phiên bản `{typography.meta}`, `mobile.help.admin`; một `button-primary` Thử lại ở cuối nội dung. Hành vi: `EXPERIENCE.md`, `mobile-update-blocker` `[ASSUMPTION]` (A27).

### Mobile — Nhiệm vụ

- **Dòng Nhiệm vụ** (`mobile-task-row`) — ở Cần xử lý (Mobile-4) và Tất cả Nhiệm vụ (Mobile-5). Giống `list-row` biến thể không icon (`InkWell` + `Column`): không nền, không khung, đường kẻ dưới `{colors.line}`, đệm `{spacing.row-padding-y}`; không khung icon Lĩnh vực vì Story 7.1 không trả Lĩnh vực. Bốn dòng `[ASSUMPTION]` (A24):
  1. Loại phản ánh `{typography.body-strong}` `{colors.ink}`.
  2. Khu vực · Đơn vị `{typography.meta}` `{colors.ink-secondary}`.
  3. `mobile.row.meta` (Hạn chót, Mức cuối) `{typography.meta}` `{colors.ink}`, không dùng chữ phụ vì Hạn chót phải đọc được ngoài nắng (C-3).
  4. `status-chip` theo bảng dưới, rồi nhãn suy ra.

  Dòng 4 xếp chip và nhãn trong `Wrap`, cách ngang `{spacing.3}`, cách dọc `{spacing.1}`. Mép phải dòng có icon `chevron-right` 20px `{colors.ink-secondary}`, căn giữa theo chiều cao dòng, chỉ để báo dòng chạm được.

  Chưa đọc: chấm `{components.list-row.unreadDot}` cỡ `{components.list-row.unreadDotSize}` bên trái dòng 1, như dòng thông báo. Tạm dừng và báo cáo nguy hại chờ gửi: dòng 4 thêm câu `web.hazard.onhold` chữ `{colors.status-rejected}`, kèm icon `triangle-alert` cùng cỡ icon chip. Nhiệm vụ đã đóng: như dòng thường, chip theo trạng thái. Khi nhấn: nền `{colors.surface-selected}`. Nhãn đọc: `mobile.sr.task-row`. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html), khung A có sóng và khung B mất sóng.
- **Đầu danh sách Cần xử lý** — từ trên xuống: dòng `mobile.list.updated` (mất sóng thì `mobile.offline.stale`) `{typography.meta}` `{colors.ink}` bên trái và `text-link` `mobile.btn.reload` bên phải, cao tối thiểu `{spacing.mobile-tap-min}`; rồi dải nhắc (biến thể khối của `mobile-permission-explainer`, khi có); rồi dòng đầu `[ASSUMPTION]` (A46). Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html), khung B.
- **Chip lọc** (`mobile-filter-chips`) — ở đầu Tất cả Nhiệm vụ. `FilterChip` trong `Wrap`, giống `web-filter-chips`: viên bo `{rounded.full}`, cao `{spacing.web-control-height-sm}`, vùng chạm `{spacing.mobile-tap-min}`, cách nhau `{spacing.2}`. Chưa chọn: nền `{colors.surface-card}`, viền `{colors.border-input}`, chữ `{typography.meta}` `{colors.ink}`. Đang chọn: nền `{colors.surface-selected}`, viền và chữ `{colors.accent}` `{typography.label}`, dấu tích đứng trước chữ (4.78:1). Mỗi trạng thái một chip, thêm chip "Quá hạn"; không đủ chỗ thì thêm hàng, không cuộn ngang `[ASSUMPTION]` (A25).
- **Chip trạng thái Nhiệm vụ** — dùng lại `status-chip`: icon nét mảnh và chữ `{typography.label}`, không nền. Nhãn theo góc nhìn của Người nhận, đã chốt (memlog 23/11); icon và màu như bảng Nhiệm vụ của Web (§ Components, Web — Trạng thái), nên khi Open Questions W12 đổi bảng Web thì bảng này đổi theo. Chữ nhãn chốt ở `EXPERIENCE.md` § Voice and Tone, Mobile (`mobile.status.task`); cột Nhãn Mobile ở đây chỉ để dò.

  | Trạng thái gốc | Nhãn Mobile | Ví dụ Lucide | Token màu |
  | --- | --- | --- | --- |
  | Assigned | "Chờ nhận" | `send` | `{colors.status-submitted}` |
  | Accepted | "Đang xử lý" | `check` | `{colors.status-received}` |
  | Declined chưa xét / đã đóng | "Chờ xét từ chối" / "Đã từ chối" | `user-x` | `{colors.warning}` |
  | Submitted | "Chờ nghiệm thu" | `clipboard-check` | `{colors.status-in-progress}` |
  | Approved | "Đã duyệt" | `circle-check` | `{colors.status-completed}` |
  | Returned | "Bị trả lại" | `undo-2` | `{colors.warning}` |
  | Cancelled | "Đã thu hồi" | `ban` | `{colors.status-closed}` |
  | On Hold | "Tạm dừng" | `octagon-pause` | `{colors.status-rejected}` |

  Hai nhãn Declined cùng icon, cùng màu, chỉ khác chữ. "Chờ nhận" và "Đã thu hồi" cùng hex; "Chờ xét từ chối" và "Bị trả lại" cùng `{colors.warning}`: phân biệt bằng chữ và icon khác hình.

  Nhãn suy ra, đứng sau chip ở dòng 4 của `mobile-task-row`:
  - "quá hạn": `status-chip` `{colors.warning}`, icon `clock-alert` (như Web); cho Chờ nhận, Đang xử lý, Bị trả lại đã qua Hạn chót.
  - "sắp quá hạn" (còn dưới 24 giờ tới Hạn chót; chỉ hiển thị, không có bộ lọc): `{colors.ink}`, icon `hourglass` `[ASSUMPTION]` (A23).
  - "Minh chứng chờ gửi" (`mobile.label.pending`, bản nháp trên máy): `{colors.status-in-progress}`, icon `cloud-upload` `[ASSUMPTION]` (A23).
  - "Báo cáo nguy hại chờ gửi" (`mobile.label.pending-hazard`): `{colors.status-rejected}`, icon `cloud-upload` `[ASSUMPTION]` (A23).
  - Chưa đọc (Chờ nhận chưa có Mốc đã đọc): chỉ chấm `{colors.accent}` ở dòng 1, không chữ trên màn; nhãn đọc `sr.unread`.

  Tab Cần xử lý không có huy hiệu số `[ASSUMPTION]` (A23).
- **Chi tiết Nhiệm vụ** (`mobile-detail-section`) — Mobile-6. `mobile-hazard-band` (khi có) nằm ngay dưới `top-bar`, ngoài vùng cuộn. Thứ tự trong vùng cuộn `[ASSUMPTION]` (A20):
  1. Đầu màn: Loại phản ánh `{typography.h1}`, `status-chip` và nhãn suy ra trên cùng một hàng `Wrap` như dòng 4 của `mobile-task-row`, Hạn chót `{typography.body-strong}` `{colors.ink}`, các hàng cách nhau `{spacing.2}`; dòng `mobile.offline.stale` `{typography.meta}` `{colors.ink}` khi dữ liệu lấy từ bản đọc trên máy.
  2. `mobile-hazard-button`, thấy được không cần cuộn ở 320dp × 200%; ở Chờ nghiệm thu, dòng `mobile.hazard.safety` `{typography.body}` `{colors.ink}` thay cho nút.
  3. `mobile-pending-evidence`, khi có bản nháp (biến thể nguy hại đứng trước).
  4. Khối lý do (Bị trả lại, Đã thu hồi; mới nhất đầu): `inline-message` viền trái `{colors.warning}`, dòng đầu `mobile.detail.reason`, rồi lý do nguyên văn.
  5. Bảy khối "Công ty môi trường" (khi có), "Hiện trường", "Phản ánh", "Vị trí", "Đơn vị xử lý", "Người đi cùng" (khi có), "Xác minh hiện trường" (`mobile.detail.sections`; thứ tự `[ASSUMPTION]` (A20, A52)):
     - Tiêu đề khối `{typography.h2}`, cách nội dung `{spacing.3}`; các khối cách nhau `{spacing.section-gap}`.
     - Công ty môi trường: dòng `web.label.env-notice` `{typography.body}` `{colors.ink}` ("—" khi chưa ghi lần nào), ghi chú của lần ghi ở dòng dưới `{typography.meta}` `{colors.ink}`; rồi `button-call` `mobile.btn.call-env` rộng hết vùng nội dung, dòng số `{typography.meta}` `{colors.ink}` ngay dưới nút; rồi `text-link` `mobile.btn.record-notice`, vùng chạm `{spacing.mobile-tap-min}`. Các phần cách nhau `{spacing.3}` `[ASSUMPTION]` (A52).
     - Phản ánh: Loại phản ánh `{typography.body-strong}`, rồi mô tả `{typography.body}`.
     - Vị trí: `map-pin` chỉ xem (không nhóm Dịch ghim, không nút "Dùng vị trí hiện tại"), cao `{components.map-pin.minHeight}`; dưới bản đồ luôn có vị trí từng Phản ánh bằng chữ `{typography.body}`. Nút phóng to, thu nhỏ, "Xem cả khu" như nút điều khiển của `map-pin`, vùng chạm `{spacing.mobile-tap-min}`: phóng to (`plus`) và thu nhỏ (`minus`) xếp dọc ở góc trên bên phải, "Xem cả khu" là nút chữ ở góc dưới bên phải khung bản đồ `[ASSUMPTION]` (A48).
     - Đơn vị xử lý: các dòng `list-row` không icon; tên `{typography.body-strong}`, vai trò chủ trì hoặc phối hợp ở dòng phụ `{typography.meta}` `{colors.ink-secondary}`.
     - Người đi cùng: mỗi người một dòng `list-row` không icon, chỉ có tên `{typography.body}` `{colors.ink}`.

  Đã đóng (Story 7.2): bản rút gọn, bỏ ảnh, mô tả, vị trí và khối Công ty môi trường; câu `mobile.detail.closed` `{typography.body}` thay các khối đó. Đang tải: `skeleton` theo bố cục thật. Nội dung từng khối: `EXPERIENCE.md`, `mobile-detail-section`.

  Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) (khung A đầu màn có khối Công ty môi trường, A' đã cuộn, B Tạm dừng có dòng gọi dừng và nút gọi); đầu màn có `mobile.offline.stale`, khối chờ gửi và dòng `mobile.hazard.safety` ở [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung B và C (khung C: Chờ nghiệm thu, khối Công ty môi trường chỉ còn dòng đã báo). Khối Người đi cùng chưa có hình, vì khối chỉ hiện sau lần nộp đầu (A52).
- **Nút báo nguy hại** (`mobile-hazard-button`) — `OutlinedButton.icon`, giống `button-secondary` (nền `{colors.surface-card}`, cao `{components.button-secondary.minHeight}`, bo `{rounded.lg}`, chữ `{typography.button}`). Khác `button-secondary`: viền 1px `{colors.status-rejected}` (memlog 23/11), chữ và icon `triangle-alert` cùng `{colors.status-rejected}` (6.91:1; khi nhấn trên `{colors.surface-selected}` 6.12:1) `[ASSUMPTION]` (A20). Nhãn `mobile.btn.hazard`. Nằm trong nội dung, ngay dưới đầu màn, trước khối lý do, tách khỏi `mobile-action-bar` (memlog 23/11). Khi nào hiện: `EXPERIENCE.md`, `mobile-hazard-button`; không hiện thì ẩn hẳn, không khóa xám. Phân biệt với nút chính (nền đặc cam đất) và dải đỏ (nền đặc đỏ) bằng hình: viền đỏ trên nền trắng, có icon tam giác. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html), khung A.
- **Sheet từ chối** (`mobile-decline-sheet`) — Mobile-7, `showModalBottomSheet(isScrollControlled: true, useSafeArea: true)`, giống `modal`: nền `{colors.surface-card}`, bo trên `{rounded.lg}`, đệm `{spacing.5}`, lớp phủ `{components.modal.scrim}` độ đục `{components.modal.scrimOpacity}`. Đầu sheet: tiêu đề "Từ chối Nhiệm vụ" `{typography.h2}` và nút đóng `x` vuông `{components.mobile-decline-sheet.closeButtonSize}` bên phải. Ô lý do `text-input` nhiều dòng, nút chính `mobile.btn.decline-submit` ở cuối sheet; sheet đẩy lên theo bàn phím. Ô trống: nút khóa kèm dòng lý do `web.err.required-reason`. Trạng thái khác: `EXPERIENCE.md`, `mobile-decline-sheet`.
- **Sheet ghi đã báo** (`mobile-notice-sheet`) — mở từ khối Công ty môi trường của Mobile-6; thêm 24/12 `[ASSUMPTION]` (A52). Giống Sheet từ chối: nền, bo trên, đệm, lớp phủ; đầu sheet là tiêu đề "Ghi đã báo Công ty môi trường" (`mobile.page.titles`) và nút đóng `x`. Chỉ khác phần thân:
  - Nhóm chọn một kênh: nhãn nhóm "Kênh" `{components.text-input.label}` (chuỗi chưa có id). Mỗi kênh của `web.ext.channels` một dòng `RadioListTile`, cao tối thiểu `{components.mobile-notice-sheet.radioRowMinHeight}`, chữ `{typography.body}` `{colors.ink}`, nút chọn đã chọn `{components.mobile-notice-sheet.radioSelected}`.
  - Ô Ghi chú: `text-input` nhiều dòng, tùy chọn.
  - Nút chính `mobile.btn.record-notice-submit` ở cuối sheet. Chưa chọn kênh: nút khóa kèm dòng lý do `mobile.err.need-channel`.

  Chưa có hình. Hành vi: `EXPERIENCE.md`, `mobile-notice-sheet`.
- **Sheet nội dung thông báo** — Mobile-11, khi chạm thông báo `TASK_ON_HOLD_COMPANION`; thêm 24/12 `[ASSUMPTION]` (A52). Giống Sheet từ chối: nền, bo trên, đệm, lớp phủ; đầu sheet là tiêu đề của thông báo và nút đóng `x`. Sheet chỉ đọc: không ô nhập, không nút chính. Thân là nội dung backend dựng, `{typography.body}` `{colors.ink}`, bôi chọn được (`SelectableText`) để chép số Công ty môi trường; số là chữ, không phải nút gọi. Chưa có hình. Hành vi: `EXPERIENCE.md` § Interaction Primitives, Mobile (Thông báo đẩy).

### Mobile — Hiện trường

- **Camera** (`mobile-camera`) — Mobile-8, gói `camera` và `geolocator`. Chỉ chụp trong app, không chọn ảnh từ thư viện (Story 8.1); GPS chỉ bật khi màn này mở (C-6). Giống `image-viewer`: phủ toàn màn nền `{colors.ink}`, điều khiển `{colors.surface-base}` vùng chạm `{components.mobile-camera.controlSize}`; không đặt chữ hay icon thẳng trên khung ngắm. Từ trên xuống `[ASSUMPTION]` (A26):
  1. Dải vị trí nền đặc `{colors.ink}`, chữ `{colors.surface-base}` `{typography.body-strong}` (16.23:1): `b3.locating`, `mobile.gps.ok`, `mobile.gps.none-evidence`, `mobile.gps.none-hazard` hoặc `mobile.gps.approximate`; chế độ báo nguy hại thêm dòng `mobile.hazard.distance` `{typography.body}`. Minh chứng chưa có vị trí: dải giữ `b3.locating` vì app vẫn đang lấy, câu `mobile.gps.none-evidence` nằm ở dòng lý do trên nút chụp `[ASSUMPTION]` (A47).
  2. Khung ngắm. Lỗi máy ảnh (`mobile.err.camera`) và định vị tắt (`mobile.err.location-off`) thay khung ngắm bằng khối chữ `{colors.surface-base}` trên `{colors.ink}` kèm nút.
  3. Dải đáy nền đặc `{components.mobile-camera.bottomBarBackground}`, từ trên xuống:
     - Hàng ảnh: bộ đếm `mobile.counter` `{components.mobile-camera.counterTypography}` bên trái, hiện cả lúc chưa chụp ("0 ảnh"); ảnh vừa chụp dồn về phải (ô vuông `{components.mobile-camera.thumbSize}`, bo `{rounded.md}`, ảnh mới nhất bên phải) `[ASSUMPTION]` (A47).
     - Dòng lý do khi nút chụp khóa (`{typography.body}`, chữ `{colors.surface-base}`), ngay trên nút chụp.
     - Hàng nút chia ba phần: quay lại `arrow-left` bên trái; nút chụp ở giữa; bên phải là nút thu phóng 1×/2× (nút chữ ghi mức đang dùng, "1×", chạm thành "2×") rồi "Xong" (`mobile.btn.done`, `text-link` chữ `{colors.surface-base}`) `[ASSUMPTION]` (A47).

  Nút chụp tròn `{components.mobile-camera.shutterSize}` màu `{colors.surface-base}`, vòng ngoài `{components.mobile-camera.shutterRingOuter}` để thấy được cả trên khung ngắm sáng; khóa thì thành `{components.mobile-camera.shutterLocked}`, nhãn đọc `mobile.sr.shutter`. Xoay ngang: khung ngắm theo hướng máy, dải đáy chuyển sang cạnh ngắn `[ASSUMPTION]` (A36). Khi nào nút chụp khóa: `EXPERIENCE.md`, `mobile-camera`.

  Hình: [`mobile-camera.html`](mockups/mobile-camera.html), khung A đã có vị trí và khung B Minh chứng chưa có vị trí (nút chụp khóa).
- **Xem lại ảnh** (`mobile-evidence-review`) — Mobile-9 (Nộp Minh chứng) và Mobile-10 (Báo chất thải nguy hại). Giống bước B2 "Ảnh và mô tả" của Mini App.
  - Bố cục chung: bộ đếm `mobile.counter` (không số tối đa, MB13) đứng trên lưới `photo-tile`; nút bỏ ảnh icon `x` như `photo-tile`, vùng chạm `{spacing.mobile-tap-min}`; ô cuối `mobile.btn.capture-more` thay "Thêm ảnh", viền `{components.photo-tile.addTileBorder}`, icon `plus` trên chữ. Dưới mỗi ảnh là giờ chụp, vị trí và sai số `{typography.meta}`, dạng "{giờ} · {vĩ độ}, {kinh độ} · sai số {N} m", ví dụ "15:24 · 16.0029, 108.2196 · sai số 6 m", xuống dòng khi hẹp `[ASSUMPTION]` (A49). Dưới lưới là `text-input` ghi chú nhiều dòng.
  - Mobile-9: ghi chú tùy chọn; dưới ô ghi chú là mục Người đi cùng (`mobile-companion-picker`, bên dưới); nút chính `mobile.btn.evidence-submit`. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung A.
  - Mobile-10: ghi chú bắt buộc, câu `mobile.hazard.consequence` `{typography.meta}` `{colors.ink}` nằm ngay trên nút chính `mobile.btn.hazard-submit` (`button-primary` trong `mobile-action-bar`), như dòng hệ quả của `web-action-panel` `[ASSUMPTION]` (A22).
  - Trạng thái: chưa có ảnh thì nút gửi khóa kèm lý do `web.err.need-photo`. Ảnh lỗi: hàng ảnh lỗi của `photo-tile`. Đang gửi: nút khóa ghi `mobile.sending.progress`. Trạng thái khác: `EXPERIENCE.md`, `mobile-evidence-review`.
- **Chọn Người đi cùng** (`mobile-companion-picker`) — mục ở Mobile-9, dưới ô ghi chú; thêm 24/12 `[ASSUMPTION]` (A52).
  - Mục: dựng như `text-input`. Nhãn `mobile.label.companions` `{components.text-input.label}` ở trên. Ô nền `{colors.surface-card}`, viền `{colors.border-input}`, bo `{rounded.sm}`, cao tối thiểu `{components.mobile-companion-picker.fieldMinHeight}`. Trong ô luôn là câu `mobile.companion.hint` `{typography.body}` `{colors.ink}`, không dùng màu placeholder vì câu này không mất khi đã chọn; mép phải có icon `chevron-right` 20px `{colors.ink-secondary}`. Cả ô là nút mở danh sách.
  - Chip người đã chọn: dưới ô, trong `Wrap` cách `{spacing.2}`. Cao `{components.mobile-companion-picker.chipHeight}`, bo `{components.mobile-companion-picker.chipRadius}`, nền `{colors.surface-card}`, viền `{components.mobile-companion-picker.chipBorder}`, tên `{typography.meta}` `{colors.ink}`. Nút bỏ icon `x` 16px `{colors.ink-secondary}`, vùng chạm `{components.mobile-companion-picker.chipRemoveSize}`.
  - Lỗi 400 vì Người đi cùng: chip của người đó viền `{components.mobile-companion-picker.chipErrorBorder}`; câu `mobile.err.companion` dưới mục, như câu lỗi của `text-input`.
  - Danh sách toàn màn: `top-bar` có nút quay lại và tiêu đề "Chọn Người đi cùng" (`mobile.page.titles`). Mỗi người một dòng `CheckboxListTile`, cao tối thiểu `{components.mobile-companion-picker.rowMinHeight}`, tên `{typography.body}` `{colors.ink}`, ô đánh dấu đã chọn `{components.mobile-companion-picker.checkboxSelected}`, đường kẻ dưới `{colors.line}` như `list-row`. `mobile.btn.done` là `button-primary` ở `mobile-action-bar`. Danh sách chưa có hình; dòng một hay hai dòng chữ tùy câu MB29.
  - Hình mục và chip: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung A. Hành vi: `EXPERIENCE.md`, `mobile-companion-picker`.
- **Khối chờ gửi** (`mobile-pending-evidence`) — khối ở Chi tiết Nhiệm vụ khi có bản nháp; khi khối này hiện thì không có `mobile-action-bar`. Giống `inline-message` biến thể thông tin (viền trái `{colors.ink-secondary}`): icon `cloud-upload` `{components.inline-message.iconSize}` `[ASSUMPTION]` (A45), tiêu đề `{typography.body-strong}`, thân `{typography.body}`, `text-link` "Thử lại". Biến thể:
  - Minh chứng: tiêu đề `mobile.label.pending`; khi Hạn chót dưới 24 giờ hoặc đã qua thì thêm dòng `mobile.pending.deadline` `{colors.ink}`. Chờ mạng và đang gửi giữ viền thông tin; chữ từng trạng thái ở `EXPERIENCE.md`, `mobile-pending-evidence`.
  - Nguy hại: tiêu đề `mobile.label.pending-hazard`, thân `mobile.hazard.queued`, viền trái `{components.mobile-pending-evidence.borderLeftHazard}`; đứng trên khối Minh chứng khi có cả hai.
  - Kẹt (C-13): viền trái `{colors.status-rejected}`, thân là `mobile.pending.stuck`, thêm nút phá hủy "Bỏ bản nháp" (Nút trên Mobile, § Components, Mobile — Material 3 theme), mở `modal` `mobile.modal.discard-draft`.

  Gửi xong: khối biến mất. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung B (chờ mạng, `snackbar` `floating` ngay trên thanh cử chỉ vì màn không có thanh đáy) và khung C (đã gửi).

## Do's and Don'ts

Nơi gom mọi điều cấm về hình thức.

| Do | Don't |
| --- | --- |
| Trạng thái luôn có chữ và icon riêng hình, màu chỉ là lớp thứ ba | Truyền đạt trạng thái, lỗi hay lựa chọn chỉ bằng màu; dùng chung icon cho Đã gửi và Ngoài thẩm quyền; nền màu cho chip trạng thái trong danh sách |
| Một màu nhấn duy nhất `{colors.accent}`, đúng bốn nhóm ở § Colors | Thêm màu nhấn thứ hai; tô cam đất ngoài bốn nhóm đó |
| Vùng chạm từ `{spacing.tap-min}` × `{spacing.tap-min}` cho mọi điều khiển | Nút, sao, nút bỏ ảnh, nút điều khiển bản đồ có vùng chạm nhỏ hơn `{spacing.tap-min}` |
| Nút gọi ghi cả số và chức năng, xếp một cột | Nút chỉ ghi "Gọi 115"; hai nút gọi chia đôi một hàng |
| Phẳng: đường kẻ 1px, khoảng trắng, cỡ chữ; danh sách là dòng kẻ mảnh, không khung | Bóng đổ ở bất kỳ đâu, gradient trang trí, mảng màu lớn, thẻ nổi; bọc từng dòng danh sách trong thẻ có viền và bo |
| Chữ lỗi trên nền đặc; ảnh lỗi thành hàng dưới lưới | Chữ đặt trên lớp phủ trong suốt đè ảnh |
| Đậm tối đa 600 | Đậm 700 hoặc 800 |
| Nhận diện bằng chữ: "WRMS · Phường Hòa Xuân" | Logo; Quốc huy, logo hay hoa văn gốc của Cổng Dịch vụ công quốc gia hoặc Cổng thông tin Đà Nẵng `[ASSUMPTION]`; họa tiết nào, kể cả tự vẽ (họa tiết hình học, dải trang trí đầu trang như hướng A, D) |
| Chỉ light mode | Theo dark mode của hệ thống hay của Zalo |
| Nguyên tắc HIG trên component zmp-ui, ghi đè mặc định màu của zmp-ui | Giả giao diện iOS trên Android (công tắc kiểu iOS, tiêu đề lớn co lại khi cuộn, bộ icon SF Symbols); dùng xanh Zalo, xanh dương hay xanh mặc định `#0068FF` của zmp-ui |

### Web

Các dòng trên vẫn áp cho Web; bảng này chỉ thêm điều riêng của Web.

| Do | Don't |
| --- | --- |
| Một mảng màu đặc duy nhất: `web-alert-band` nền `{colors.status-rejected}` chữ `{colors.on-accent}`; `web-hazard-tag` cùng màu, cùng nghĩa | Thêm mảng màu đặc khác (thanh đầu trang tô màu, Sider tối, ô số liệu tô màu); dùng nền đỏ đặc cho điều không phải nguy hại |
| Phẳng: mọi bóng của Ant Design bằng `none`; lớp chồng tách bằng viền `{colors.line}` và lớp phủ | Bóng mặc định của `Card`, `Modal`, `Popover`, `Dropdown`, nút; lớp phủ làm mờ |
| Nút chính cuối hàng (phải), Hủy đầu hàng (hộp hết phiên: liên kết Đăng xuất đầu hàng, không Hủy), tối đa một nút chính mỗi vùng thao tác | Nút chính đầu hàng; nút phá hủy ("Từ chối Phản ánh…") làm nút chính hay nền đặc đỏ |
| Nhãn tiếng Việt cho mọi trạng thái Nhóm và Nhiệm vụ | Enum tiếng Anh trên màn (Submitted, On Hold, `IN_PROGRESS`…) |
| Lãnh đạo: ẩn hẳn nút thao tác, thông tin hiện đầy đủ | Nút khóa xám cho Lãnh đạo; giấu thông tin sau nút không bấm được |
| Mật độ phương án B: chữ thân 16px, điều khiển `{spacing.web-control-height}`, bo `{rounded.md}` | Mật độ mặc định Ant Design (chữ 14px, điều khiển 32px, bo 6px, phương án A) |
| Màu nhấn trên Web đúng bốn nhóm ở § Colors; huy hiệu số nền `{colors.accent}` | Xanh mặc định của Ant Design; huy hiệu đỏ mặc định của `Badge`; cam đất trên nền đỏ của dải |
| Bảng rộng: nền dòng xen kẽ cộng đường kẻ; danh sách hẹp: dòng kẻ mảnh | Bọc từng dòng trong thẻ; kẻ ô dọc ngang kiểu bảng tính |
| Biểu đồ một chuỗi một màu `{colors.ink-secondary}`, nhãn giá trị trực tiếp, cột gốc 0 | Bảng màu nhiều sắc mặc định của thư viện biểu đồ; phân biệt chuỗi chỉ bằng màu |
| Vòng tiêu điểm và màu hover đạt tương phản, ghi đè mặc định Ant Design khi không đạt | Để nguyên vòng tiêu điểm và màu hover tự suy của Ant Design (dưới ngưỡng, § Colors) |

### Mobile

Các dòng của Mini App vẫn áp cho Mobile; bảng này chỉ thêm điều riêng của app Flutter.

| Do | Don't |
| --- | --- |
| M3 làm khung; màu, chữ, bo đặt bằng token spine qua `ThemeData`; `ColorScheme` ghi đủ hex | `ColorScheme.fromSeed` và bảng tông tự sinh; Cupertino; dựng lại zmp-ui; giống Web hơn Mini App |
| Phẳng: `scrolledUnderElevation` 0, danh sách là dòng kẻ mảnh, lớp phủ `{colors.ink}` như `modal` | Bóng của `Card`, `AppBar` đổi màu khi cuộn, lớp phủ `black54`, bo 28 của sheet và hộp thoại |
| Nút bo `{rounded.lg}`, cao `{components.button-primary.minHeight}`; thao tác chính ở `mobile-action-bar` dưới đáy | Nút viên thuốc mặc định M3; thao tác chính ở góc trên (`AppBar.actions`) |
| Vùng chạm từ `{spacing.mobile-tap-min}`, giữ `materialTapTargetSize: padded` | `MaterialTapTargetSize.shrinkWrap`; dùng `{spacing.tap-min}` của Mini App trên Android |
| Thanh tab không viên chỉ báo, mục đang chọn `{colors.accent}`; huy hiệu `{colors.accent}` | Viên chỉ báo `secondaryContainer`; huy hiệu đỏ mặc định của `Badge` |
| Nền đỏ đặc chỉ ở `mobile-hazard-band`, nằm ngay dưới `top-bar`, ngoài vùng cuộn; nút gọi trên dải giữ hình `button-call` (nền trắng, chữ `{colors.ink}`); `mobile-hazard-button` viền đỏ trên nền trắng, ẩn hẳn khi không dùng được | `mobile-hazard-button` nền đỏ đặc, làm nút chính, hay khóa xám; nút nền cam đất trên dải đỏ; dải đỏ cuộn đi cùng nội dung |
| Hạn chót, cảnh báo, lý do trả lại bằng `{colors.ink}` hoặc màu trạng thái | Thông tin phải đọc ngoài nắng bằng `{colors.ink-secondary}` |
| Chữ GPS trên dải nền đặc ở `mobile-camera`; nút chụp có vòng ngoài `{colors.ink}` | Chữ hay icon đặt thẳng trên khung ngắm; nút chụp một màu không viền |
| Lớp phủ nhấn `{colors.surface-selected}`; tiêu điểm bàn phím có viền 2px theo bảng ở § Components, Mobile — Material 3 theme | Lớp phủ nhấn `onSurface` 10% mặc định (chữ `accent` còn 4.33:1); để lớp phủ tiêu điểm mặc định của M3 làm dấu tiêu điểm duy nhất |
| Chữ co theo cỡ chữ hệ thống tới 200%; chỉ nhãn `mobile-tab-bar` dừng ở 130%; tiêu đề `top-bar` xuống hai dòng | Chặn `textScaler` cả app; cắt Hạn chót, Loại phản ánh hay tiêu đề màn bằng dấu ba chấm |
| Không khóa hướng màn; màn ngang dùng cùng bố cục một cột | Khóa dọc bằng `SystemChrome.setPreferredOrientations` |
| Icon Lucide như Mini App và Web | `Icons` của Flutter (Material Icons) cho icon nội dung |

## Open Questions

Sắp theo mức chặn, nặng trước.

| # | Câu hỏi | Chủ | Chặn gì |
| --- | --- | --- | --- |
| 1 | **Key screen trên Figma chưa duyệt.** Mọi key screen đã dựng ở section 1 · Gửi phản ánh và 2 · Theo dõi (Tham chiếu hình). Các component ngoài ba màn mock B và nền khối nguy hại `{colors.warning-surface}` là `[ASSUMPTION]` tới khi key screen trên Figma được duyệt; danh sách màn ở Sổ giả định A1. Nguồn: `mockups/directions-mini-app.html`; memlog (đưa lên Figma, khung 375 × 812 và bản 320). Key screen trên Figma đã được duyệt chưa? | Nhóm UX | Không chặn; các dòng Sổ giả định xác nhận bằng câu 1 treo tới khi duyệt |
| 2 | **Cỡ chữ hệ thống trong webview Zalo.** Chưa kiểm webview Zalo trên iOS (Dynamic Type qua `-apple-system-body`) và Android (`textZoom`) ở cỡ chữ lớn nhất. Nguồn: `prd.md` NFR-7; `ARCHITECTURE-SPINE.md` (chưa quan sát Android); memlog 23/11. Webview Zalo có theo cỡ chữ hệ thống ở cỡ lớn nhất không? | Nhóm dev, kiểm trên máy thật | Kết quả này quyết định có bật mục "Cỡ chữ" ở Hồ sơ hay không (dự phòng ở § Typography) |
| 3 | **Tương phản ghim và nét ranh giới trên tile thật.** Viền kép nhắm ≥ 3:1 trên mọi nền, nhưng chưa đo trên style bản đồ thật của dự án và ngoài nắng gắt. Nguồn: `review-accessibility.md`; `ARCHITECTURE-SPINE.md` S6. Viền kép của ghim và ranh giới có đạt ≥ 3:1 trên tile thật không? | Nhóm dev, cùng điểm kiểm S6 | Xác nhận tương phản `map-pin` |
| 4 | **Dòng tóm tắt B4. Đã giải quyết 28/11:** dòng Ảnh có tối đa ba ảnh nhỏ 40px, dòng Vị trí có bản đồ nhỏ 72 × 56 (memlog 28/11; hình S18 ở `mockups/mini-app-trang-thai-phu.html`). Câu cũ: `EXPERIENCE.md` § State Patterns mô tả dòng Ảnh và dòng Vị trí có hình nhỏ; frame B4 trên Figma chưa vẽ. Nguồn: memlog 23/11 (Figma section 1). Dòng tóm tắt B4 có ảnh nhỏ và bản đồ nhỏ hay không? | Nhóm UX | Hình biến thể dòng xem lại của `list-row` |
| 5 | **Ảnh hiện trường thật cho Figma.** Các frame đang dùng ô màu `{colors.line-strong}` làm chỗ đặt ảnh; chưa có ảnh thật nên chưa thấy tỉ lệ 4:3 và độ tương phản nhãn Trước/Sau trên ảnh. Nguồn: memlog 23/11 (Figma section 2). Tỉ lệ 4:3 và nhãn Trước/Sau có ổn trên ảnh hiện trường thật không? | Nhóm UX | Kiểm hình `before-after` trên ảnh thật |
| 6 | **Nút "Gọi 114 · Cứu nạn, cứu hộ" xuống hai dòng ở 320px.** Không cắt chữ nhưng nút cao hơn hai nút còn lại; nhãn là chuỗi đã chốt ở `EXPERIENCE.md` § Voice and Tone. Nguồn: memlog 23/11 (Figma Kiểm reflow 320). Nên chấp nhận, hay rút gọn nhãn? | Nhóm UX | Chiều cao đồng đều của nhóm `button-call` ở 320px |

**Sổ giả định.** Mọi `[ASSUMPTION]` trong spine; tại chỗ dùng chỉ giữ dấu ngắn.

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A1 | Hình các component ngoài ba màn mock B, theo danh sách key screen (trước đây là bảng "Key screen cần dựng trên Figma" ở § Components, khung 375 × 812): Đăng ký lần đầu 1/2 và 2/2 (`consent-block`, `inline-message` lỗi); B2 (`photo-tile` lưới và hàng ảnh lỗi, `text-input`, `snackbar`, `safety-note` một dòng); B3, có bản 320 (`map-pin` ghim, ranh giới, nút điều khiển; `inline-message` ngoài phường; `wizard-footer` khóa); B4 (`list-row` dòng xem lại, `wizard-footer`); Chi tiết Đã xử lý xong, bản 320 ảnh xếp dọc (`before-after`, `timeline`, `rating`); Chi tiết Ngoài thẩm quyền, Có chất thải nguy hại, Cần bổ sung thông tin, Không được tiếp nhận (`button-call`, `safety-note-hazard`, `inline-message` yêu cầu, chip đủ tám icon); hộp thoại "Bỏ phản ánh đang soạn?" (`modal`) | § Components | Câu 1 |
| A2 | Nền khối nguy hại `{colors.warning-surface}` | Frontmatter, § Colors | Câu 1 |
| A3 | Mỗi trạng thái một hình icon riêng; tên theo Lucide | § Components, Chip trạng thái | Câu 1 |
| A4 | Bản đồ cao tối thiểu `{components.map-pin.minHeight}` | § Layout & Spacing | Câu 1 (B3) |
| A5 | `{rounded.sm}` cho ô nhập | § Shapes | Câu 1 |
| A6 | Lớp phủ `modal` và Sheet không bóng | § Elevation & Depth | Câu 1 |
| A7 | `font: -apple-system-body` ở phần tử gốc nhận Dynamic Type | § Typography | Câu 2 (máy thật) |
| A8 | Vòng tiêu điểm 2px `{colors.accent}`, cách mép 2px | § Components, Quy tắc chung | Chưa nêu |
| A9 | Phụ đề nút Gửi phản ánh "Rác, nước, mùi hôi, tiếng ồn" | § Components, Nút chính | Chưa nêu |
| A10 | Không dùng Quốc huy, logo hay hoa văn gốc của các cổng tham khảo | § Do's and Don'ts | Chưa nêu |

### Web

Sắp theo mức chặn, nặng trước. Số `W` dùng chung với `EXPERIENCE.md`; ở đây chỉ các câu chạm tới hình.

| # | Câu hỏi | Chủ | Chặn gì |
| --- | --- | --- | --- |
| W12 | **Nhãn trạng thái Web.** Bảng nhãn Nhóm và Nhiệm vụ ở § Components là đề xuất; memlog chỉ chốt "tiếng Việt hoàn toàn, không enum". Declined đổi thành "Người nhận từ chối", icon `user-x`, để không lẫn "Đã từ chối" của Phản ánh (review rubric 23/11). Nguồn: memlog 23/11. Chủ dự án duyệt bảng nhãn đề xuất chưa? | Chủ dự án | Chữ của `status-chip` trên Web; dòng A11, A12 của Sổ giả định Web |
| W11 | **Chỉ số dashboard và thư viện biểu đồ.** epics 10.8 ghi "Cần chốt"; spine chỉ đặc tả hình `web-stat-card` và `web-chart`. Nguồn: epics 10.8; memlog 23/11 (nhánh Dashboard và Bản đồ). Dashboard có những chỉ số nào, vẽ bằng thư viện nào? | Epics, đội dự án | Số ô `web-stat-card`, loại biểu đồ; dòng A17 của Sổ giả định Web |
| W14 | **Lãnh đạo không thấy dải Cảnh báo đỏ.** FR-61 là giả định của PRD (câu 33), nên Lãnh đạo không có dải và không có chuông. Nguồn: PRD FR-61; memlog 23/11. Lãnh đạo có cần thấy dải Cảnh báo đỏ và thông báo không? | PRD | Hiện `web-alert-band` và chuông ở `web-header` cho Lãnh đạo |
| W3 | **Reflow — đã chốt 23/11.** Mọi vai trò dùng cùng ba khoảng màn ở § Layout & Spacing, Web, reflow tới 320 CSS px, trang không cuộn ngang. Không cam kết trải nghiệm điện thoại cho Admin và Lãnh đạo. Nguồn: memlog 23/11 `(override)`; `review-web-accessibility.md` H2. Không còn câu hỏi; giữ số để tham chiếu cũ còn đúng. | Đội dự án (đã trả lời) | Không chặn; chi tiết trong khung còn ở dòng A16 của Sổ giả định Web |

**Sổ giả định Web.** Mọi `[ASSUMPTION]` của phần Web; số A11 trở đi, nối tiếp Sổ giả định ở trên.

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A11 | Nhãn trạng thái Web của Nhóm ("Chờ tiếp nhận", "Đã từ chối"…) và Nhiệm vụ ("Đã giao", "Người nhận từ chối"… "Tạm dừng"); icon và màu theo bảng | § Components, Web — Trạng thái | Câu W12 |
| A12 | Hình các nhãn phụ trên Web: Cờ nguy hại "Đã xác nhận", "Đã gỡ", "Đã xử lý" (icon, màu); Mức ưu tiên là chữ không tô màu; "quá hạn", "quá hạn đọc" màu `{colors.warning}`, icon `clock-alert`; "chưa đọc", "chưa xử lý" là chữ phụ | § Components, Web — Trạng thái | Câu W12 |
| A13 | Số đo và chi tiết hình của component Web ngoài quyết định: đệm, cỡ icon 20px ở menu và dải đỏ, điểm bản đồ 16px, Popover rộng 400px, chữ chip lọc, icon menu, mục menu và dòng vuông góc, tiêu đề `web-login` cỡ `h1`, vị trí câu FR-53 trong `inline-message`, mũi tên ở `web-stat-card`, ô chọn dòng và "Thêm Đơn vị…" ở `web-routing-table`, ba mốc theo dõi dạng dòng xem lại, ảnh nhỏ 56px ở dòng Hàng chờ, bộ lọc Hàng chờ lưới hai cột có nhãn trên ô, tiêu đề `web-header` cỡ `h2` ở trang có `web-page-header`; phần lấy từ mock B ghi rõ tại chỗ | Frontmatter `web-*`, § Components | Đã minh họa ở 14 mock `web-*.html` (27/11); chốt khi dựng Figma |
| A14 | Ghi đè theme vì trợ năng: giữ màu hover của nút chính và liên kết bằng `{colors.accent}`; vòng tiêu điểm 2px thay vòng mặc định, trong dải đỏ dùng `{colors.on-accent}`; bo `Checkbox` khoảng 4px; icon nội bộ Ant Design giữ hình mặc định | § Components, Web — Ant Design 6 theme; § Shapes | Kiểm khi dựng (`theme.getDesignToken()`) |
| A15 | Lớp phủ `Modal`, `Drawer` che cả `web-alert-band` (mặc định Ant Design); đảo giả định cũ "không che" theo `review-web-accessibility.md` L4 | § Elevation & Depth | Chưa nêu |
| A16 | Chi tiết trong ba khoảng màn đã chốt: 768–1199px bảng ẩn cột phụ; dưới 768px mọi điều khiển cao từ `{spacing.tap-min}` và `web-table` thành danh sách `web-list-row` (trừ bảng Quản trị) | § Layout & Spacing | Chưa nêu (W3 đã chốt khung) |
| A17 | Biểu đồ nhiều trạng thái dùng màu `status-*` kèm nhãn chữ | § Colors, Web; frontmatter `web-chart` | Câu W11 |
| A18 | Chi tiết Nhóm xếp theo khung chứa: hai cột từ `{components.web-action-panel.twoColumnMinContainer}`, hẹp hơn thì `web-action-panel` đứng trên cột hiện trường, không dính (gồm khung phải của Hàng chờ); khung nhìn thấp dưới 500px chỉ dải đỏ còn dính | § Layout & Spacing; § Elevation & Depth; § Components, Web — Danh sách và bảng | Chưa nêu (Web chưa có key screen) |
| A19 | `web-compare` là route riêng toàn màn, không phải `Modal`; màn Cán bộ phường dưới 768px nhận cỡ chữ iOS qua `-apple-system-body` | § Components, Web — Chi tiết Nhóm và thao tác; § Typography | Chưa nêu; cỡ chữ iOS kiểm trên máy thật |

### Mobile

Sắp theo mức chặn, nặng trước. Số `MB` dùng chung với `EXPERIENCE.md`; ở đây chỉ ghi các câu chạm tới hình; cột "Chặn build?" khớp với `EXPERIENCE.md`.

| # | Câu hỏi | Chủ | Chặn build? | Chặn gì |
| --- | --- | --- | --- | --- |
| MB5 | **Gói dựng icon Lucide trên Flutter.** Chủ dự án chọn Lucide, không Material Icons (memlog 23/11); chưa có gói nào trong `spine#Stack`, nên đây là phụ thuộc mới. Icon nội bộ của widget M3 lấy từ `Icons` (Material Icons, Apache 2.0), nên giả định A30 "giữ mặc định" còn vướng quy tắc giấy phép MIT/ISC. Nguồn: `.working/flutter-m3-notes.md`; memlog 23/11. Kiến trúc chọn gói nào, và icon nội bộ M3 được giữ hay phải thay? | Kiến trúc | **Có** | Mọi icon của Mobile; dòng A30 |
| MB3 | **Ảnh báo nguy hại thiếu tọa độ.** Mobile cho chụp và gửi khi chưa có vị trí, ảnh ghi `mobile.hazard.no-location` (memlog 23/11); chưa rõ backend Story 12.9 nhận ảnh `CAMERA` thiếu tọa độ (mâu thuẫn F-2 của source-digest-flutter). Nếu nhận, ảnh báo nguy hại trên Web cũng thêm chú thích này. Backend có nhận không? | Kiến trúc, Epics 12.9 | **Có** | Trạng thái chưa có vị trí của `mobile-camera` và `mobile-evidence-review` khi báo nguy hại |
| MB24 | **Bản đọc trên máy.** App lưu Cần xử lý và Chi tiết các Nhiệm vụ đang mở để mở được lúc mất sóng (memlog 23/11), vượt `ARCHITECTURE-SPINE.md` A5. Kiến trúc có nhận không? | Kiến trúc | **Có** | Dòng `mobile.offline.stale` ở đầu danh sách và đầu Chi tiết Nhiệm vụ; dòng A34 |
| MB12 | **Nhiệm vụ đã đóng còn hiện Minh chứng của mình không** (mâu thuẫn F-3 của source-digest-flutter)? | Kiến trúc AD-2 | Không | Bản rút gọn của `mobile-detail-section` |
| MB13 | **Số ảnh tối đa, độ dài ghi chú và lý do** (mâu thuẫn F-15 của source-digest-flutter)? | PRD | Không | Bộ đếm `mobile.counter` ở `mobile-camera` và `mobile-evidence-review`; chiều cao ô ghi chú, ô lý do của `mobile-decline-sheet` |
| MB20 | **Người dùng và máy.** Số người, Đơn vị, ai ra hiện trường (mâu thuẫn F-11 của source-digest-flutter), máy nào, có từ Android 7.0 (API 24) không? **Đã trả lời một phần 24/12:** với việc dọn rác, Công ty môi trường dọn; Cán bộ phòng ban ra chụp Minh chứng sau khi dọn (`chot-2026-10-29.md` quyết định 56). Vẫn hỏi phường. | PRD, đội dự án | Không | Máy kiểm khung 360dp và 320dp |
| MB22 | **iOS trong v1?** Spine hiện chỉ thiết kế Android. | Đội dự án | Không | Nếu có iOS: quyết định hình trên iOS (vùng chạm, thanh tab, hộp hỏi quyền) |
| MB29 | **Danh sách Người đi cùng.** Story 8.8 chưa nêu route và DTO của danh sách đồng nghiệp cùng Đơn vị. Nếu DTO có chức danh thì dòng danh sách có dòng phụ. Route và DTO là gì? | Epics 8.8, kiến trúc | Không | Dòng danh sách của `mobile-companion-picker` (một hay hai dòng chữ) |

Đã giải quyết 23/11, giữ số để tham chiếu cũ còn đúng:

- **MB9** nhãn `NavigationBar` bị kẹp cỡ chữ 130%, chấp nhận chỉ ở nhãn tab (§ Typography, Mobile; `EXPERIENCE.md` § Accessibility Floor, Mobile; memlog 23/11 `(override)`).
- **MB10** nhãn tab là "Nhiệm vụ", tiêu đề màn vẫn là "Tất cả Nhiệm vụ" (memlog 23/11).
- **MB23** key screen Mobile: bốn mock HTML 360dp được chủ dự án duyệt (§ Brand & Style, Tham chiếu hình; memlog 23/11). Mock minh họa A20, A21, A23, A24, A26; A22, A25, A27, A28 và A36 không có mock. Mười màn còn lại có mock HTML từ 28/11, chưa duyệt (§ Tham chiếu hình).

**Còn mở tới khi dựng Figma:** kiểm 320dp và cỡ chữ 200%, chiều cao chip lọc, chi tiết nhỏ A45–A49.

**Sổ giả định Mobile.** Mọi `[ASSUMPTION]` của phần Mobile ở hai spine; số A20 trở đi, nối tiếp Sổ giả định Web. A20–A33 chủ yếu về hình; A34–A44 về hành vi ở `EXPERIENCE.md` (thêm ở lượt áp review 23/11). A45–A49 là chi tiết nhỏ bốn mock vẽ nhưng chủ dự án chưa chốt, chốt khi dựng Figma (memlog 23/11). Chuỗi chờ duyệt gom ở A31; tại chỗ dùng chỉ giữ dấu ngắn và số dòng. A52 gom giả định của lượt sửa 24/12 (`sprint-change-proposal-2026-12-24.md`: Người đi cùng, Công ty môi trường).

**A20–A33: chủ yếu về hình.**

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A20 | Thứ tự khối Mobile-6: đầu màn, nút nguy hại (trước khối lý do, để thấy không cần cuộn ở 320dp × 200%), khối chờ gửi, khối lý do, các khối nội dung (sáu khối ở mock 23/11; từ 24/12 là bảy khối, xem A52); chữ, icon nút nguy hại màu `{colors.status-rejected}` (viền đỏ đã chốt) | § Components, Mobile — Nhiệm vụ; `EXPERIENCE.md` `mobile-detail-section`, `mobile-hazard-button` | Câu MB23 (đã minh họa ở mock) |
| A21 | Dải đỏ ngay dưới `top-bar`, ngoài vùng cuộn; dòng thứ hai "Rời hiện trường." khi Tạm dừng (chạm ĐỈNH UJ-9 nhánh 1, chờ chủ dự án duyệt); Nhiệm vụ thu hồi vì nguy hại giữ dải `mobile.hazard.leave` | § Elevation & Depth, Mobile; § Components, Mobile — Khung màn; `EXPERIENCE.md` `mobile-hazard-band` | Câu MB23 (đã minh họa ở mock); dòng "Rời hiện trường." chờ chủ dự án |
| A22 | Thanh đáy: "Từ chối…" trái, "Nhận Nhiệm vụ" phải, trong `OverflowBar` (không đủ chỗ thì xếp dọc, nút chính dưới cùng); Nhận một chạm có dòng hệ quả trên thanh; đệm nút 16; câu hệ quả của Mobile-10 ngay trên nút gửi | § Layout & Spacing, Mobile; § Components, Mobile — Khung màn, Hiện trường | Câu MB23 (mock 28/11 chưa duyệt; chốt khi dựng Figma) |
| A23 | "sắp quá hạn" `{colors.ink}` `hourglass`; "Minh chứng chờ gửi" `{colors.status-in-progress}` `cloud-upload`; "Báo cáo nguy hại chờ gửi" `{colors.status-rejected}` `cloud-upload`; Cần xử lý không huy hiệu | § Components, Mobile — Nhiệm vụ | Câu MB23 (đã minh họa ở mock) |
| A24 | Dòng Nhiệm vụ bốn dòng, không khung icon Lĩnh vực (Story 7.1 không trả Lĩnh vực) | § Components, Mobile — Nhiệm vụ | Câu MB23 (đã minh họa ở mock) |
| A25 | Chip lọc: mỗi trạng thái một chip, "hoặc" giữa trạng thái, "và" với "Quá hạn"; `Wrap`, không cuộn ngang | § Layout & Spacing, Mobile; § Components, Mobile — Nhiệm vụ | Câu MB23 (mock 28/11 chưa duyệt; chốt khi dựng Figma) |
| A26 | Camera: dải vị trí đặc trên cùng; dải đáy đặc chứa hàng ảnh, bộ đếm, dòng lý do, hàng nút; nút chụp tròn 72dp `{colors.surface-base}` có vòng ngoài `{colors.ink}`, khóa là vòng rỗng; nút thu phóng 1×/2× | § Shapes, Mobile; § Components, Mobile — Hiện trường; `EXPERIENCE.md` `mobile-camera` | Câu MB23 (đã minh họa ở mock) |
| A27 | Sheet từ chối: mọi đường đóng đều đóng và giữ chữ trong phiên, có nút đóng `x`; đăng nhập không khung thẻ; màn 426 giữ nháp, có Thử lại | § Components, Mobile — Khung màn, Nhiệm vụ; `EXPERIENCE.md` | Câu MB23 (mock 28/11 chưa duyệt; chốt khi dựng Figma) |
| A28 | Mobile-3 có "Để sau"; Mobile-14 hiện trước hộp hệ thống lần đầu và sau mỗi lần bị từ chối | § Components, Mobile — Khung màn; `EXPERIENCE.md` | Câu MB23 (mock 28/11 chưa duyệt; chốt khi dựng Figma) |
| A29 | Push mở Mobile-6 chồng lên Cần xử lý; Mobile-2 dùng lại từ Hồ sơ; đăng xuất khi còn nháp thì hỏi, đếm theo loại | `EXPERIENCE.md` | Chưa nêu |
| A30 | Theme: `Badge` `largeSize` 20 nhân hệ số cỡ chữ (tối đa gấp đôi), `maxCount` 99; tooltip nhãn tab 5 giây; nhấn `{colors.surface-selected}`; bảng tiêu điểm bàn phím theo widget; `snackbar` từ 5 giây (hoặc lâu hơn theo thiết lập Android), có Hoàn tác thì 10 giây hoặc giữ khi TalkBack bật; icon nội bộ M3 giữ mặc định | § Components, Mobile — Material 3 theme; `EXPERIENCE.md` § Accessibility Floor | Kiểm khi dựng; icon nội bộ: câu MB5 |
| A31 | Mọi chuỗi `mobile.*` chưa ghi "chốt" là chờ duyệt; "Nhận Nhiệm vụ" viết hoa | `EXPERIENCE.md` § Copy Deck, Mobile | Chưa nêu |
| A32 | Tên app trên máy "WRMS" (như `web.err.wrong-platform`) | § Brand & Style, Mobile | Chưa nêu |
| A33 | Chi tiết từng bước của nhánh UJ-4 không chấp nhận, nhánh chị Thu, bảy nhánh phụ và các ĐỈNH đề xuất (danh sách nhánh đã duyệt) | `EXPERIENCE.md` § Key Flows, Information Architecture | memlog 23/11 (danh sách); chi tiết: chưa nêu |

**A34–A44: hành vi ở `EXPERIENCE.md`.**

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A34 | Bản đọc trên máy: lưu mọi trường chữ, trạng thái, vai trò, Hạn chót, lý do, tọa độ, địa chỉ của Cần xử lý và Chi tiết các Nhiệm vụ đang mở, không ảnh gốc; gắn tài khoản; xóa khi đăng xuất, khi đổi tài khoản, khi Nhiệm vụ đóng hay ngoài phạm vi | `EXPERIENCE.md` § State Patterns, Mobile | Câu MB24 |
| A35 | Báo nguy hại trên máy: nháp tạo khi bấm gửi, dải đỏ hiện ngay; nháp nguy hại gửi trước nháp Minh chứng; nhánh dự phòng của MB2 vẫn hiện dải | `EXPERIENCE.md` § Interaction Primitives, Mobile; `mobile-hazard-band`; `mobile-evidence-review` | Câu MB2 |
| A36 | Hướng màn: không khóa; ngang một cột rộng tối đa 600dp căn giữa; khung nhìn thấp dưới 480dp chỉ `top-bar` và dải đỏ cố định; camera theo hướng máy, hàng nút ở cạnh ngắn | § Layout & Spacing, Mobile; `EXPERIENCE.md` § Responsive & Platform, Mobile | Kiểm khi dựng; câu MB23 |
| A37 | Hàng đợi: thời hạn chờ phản hồi phía app (15 giây chưa kết nối, 30 giây không nhận thêm dữ liệu); rời màn khi đang gửi thì thành nháp; bảng lớp kết quả gửi; khóa ảnh và ghi chú sau lần gửi đầu | `EXPERIENCE.md` § Interaction Primitives, Mobile; `mobile-evidence-review`; `mobile-action-bar` | Câu MB1 |
| A38 | Phiên chụp ghi xuống máy từng ảnh và chữ đang soạn, khôi phục sau app chết, 401, 426; mở lại đúng màn sau khi đăng nhập lại cùng tài khoản; ngưỡng dung lượng trống trước khi mở máy ảnh | `EXPERIENCE.md` § Interaction Primitives, State Patterns, `mobile-camera` | Câu MB24 |
| A39 | Vị trí: chỉ nhận vị trí lấy sau khi mở Mobile-8, sai số dưới ngưỡng đặt trong setting, lấy cho từng ảnh; vị trí gần đúng hay cũ coi như chưa có | `EXPERIENCE.md` `mobile-camera`, `mobile-permission-explainer` | Chưa nêu (setting do kiến trúc đặt) |
| A40 | Thông báo: dải nhắc ở Cần xử lý và khối mời ở Thông báo khi quyền hoặc kênh An toàn tắt, kiểm lại mỗi lần về tiền cảnh, không nút đóng; mỗi Nhiệm vụ một thông báo trên khay; không hiện thông báo hệ thống khi Mobile-6 đúng Nhiệm vụ đang mở và dải đã hiện; kênh An toàn rung riêng | `EXPERIENCE.md` § Interaction Primitives, State Patterns; `mobile-permission-explainer` | Câu MB4 |
| A41 | Nền tảng: Android tối thiểu 7.0 (API 24); `dio` và `flutter_riverpod` | `EXPERIENCE.md` § Foundation, Responsive & Platform | Câu MB20; kiến trúc |
| A42 | Danh sách và điều hướng: sắp Cần xử lý trên máy; Nhiệm vụ đóng còn nháp kẹt ở lại Cần xử lý; mỗi tab giữ ngăn xếp riêng; gửi xong rời màn chụp; chip lọc không số, giữ khi đổi tab, mất khi khởi động lại; lọc hai nhãn Declined trên máy; enum lạ không hiện chip. Ý "thành viên không có chấm chưa đọc" bỏ ngày 24/12 cùng Nhóm xử lý | `EXPERIENCE.md` § Information Architecture, Voice and Tone, Component Patterns, State Patterns | Chưa nêu |
| A43 | Chi tiết và thao tác: Nhiệm vụ đóng ẩn ảnh, mô tả, tọa độ; thử lại ảnh xin URL mới; bản đồ không kéo bằng một ngón; chip theo server sau khi tải lại; 409 trong sheet; chờ GPS khoảng 15 giây; không nút đèn flash; hỏi bỏ ảnh khi quay lại; Nhận, báo nguy hại không hộp xác nhận; `UPLOAD_EXPIRED` tải lại từ tệp; tự gửi ở lần mở kế tiếp; sau gỡ Cờ không tự gửi; thông báo hệ thống khi gửi xong lúc app chạy nền | `EXPERIENCE.md` § Foundation, Component Patterns, Interaction Primitives | Câu MB1 (tự gửi); còn lại chưa nêu |
| A44 | Phiên và tải lại: phiên 30 ngày; thông báo được bấm thì đánh dấu đã đọc; dải đỏ theo trạng thái server sau khi tải lại, không theo thứ tự thông báo; kiểm lại quyền khi về tiền cảnh; không cho đăng xuất khi mất mạng | `EXPERIENCE.md` § Foundation, Interaction Primitives, State Patterns, `mobile-hazard-band` | Câu MB7 (phiên); còn lại chưa nêu |

**A45–A49: chi tiết nhỏ của bốn mock, chốt khi dựng Figma.**

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A45 | Icon: tab Cần xử lý `clipboard-list`, tab Nhiệm vụ `list`; `inline-message` của dải nhắc `bell-off` màu `{colors.warning}`, của khối chờ gửi `cloud-upload` | § Components, Mobile — Khung màn, Hiện trường | Chốt khi dựng Figma |
| A46 | Đầu Cần xử lý: dòng cập nhật (hoặc `mobile.offline.stale`) kèm Tải lại đứng trên dải nhắc, dải nhắc đứng trên dòng đầu | § Components, Mobile — Nhiệm vụ; `EXPERIENCE.md` § Information Architecture, Mobile | Chốt khi dựng Figma |
| A47 | Camera: Minh chứng chưa có vị trí thì dải giữ `b3.locating`, câu `mobile.gps.none-evidence` ở dòng lý do trên nút chụp; bộ đếm hiện cả "0 ảnh"; nút thu phóng là nút chữ "1×"/"2×" đứng giữa nút chụp và "Xong" | § Components, Mobile — Hiện trường; `EXPERIENCE.md` `mobile-camera` | Chốt khi dựng Figma |
| A48 | Bản đồ ở Mobile-6: phóng to, thu nhỏ xếp dọc ở góc trên bên phải; "Xem cả khu" ở góc dưới bên phải khung bản đồ | § Components, Mobile — Nhiệm vụ | Chốt khi dựng Figma |
| A49 | Chú thích ảnh ở Mobile-9, Mobile-10: "{giờ} · {vĩ độ}, {kinh độ} · sai số {N} m" | § Components, Mobile — Hiện trường; `EXPERIENCE.md` `mobile-evidence-review` | Chốt khi dựng Figma |
| A50 | Số đo tự chọn của 11 mock Web 27/11 (ghi `[ASSUMPTION]` trong chú thích `<style>` của từng file): đệm, cỡ khung, bề rộng cột, cỡ biểu đồ và bản đồ giữ chỗ | `mockups/web-*.html` (11 file 27/11); § Tham chiếu hình | Chốt khi dựng Figma |
| A51 | Số đo, chuỗi chưa có id và chi tiết hình tự chọn của 5 mock Mobile 28/11 (ghi `[ASSUMPTION]` trong chú thích `<style>` của từng file), ví dụ tiêu đề Mobile-14 "Cần quyền máy ảnh và vị trí", nhãn "(bắt buộc)", loại thông báo ở Mobile-11 | `mockups/mobile-dang-nhap.html`, `mobile-quyen.html`, `mobile-nhiem-vu.html`, `mobile-bao-nguy-hai.html`, `mobile-thong-bao-ho-so.html` | Chủ dự án duyệt mock; chốt khi dựng Figma |

**A52: Người đi cùng và Công ty môi trường (24/12).**

| # | Giả định | Nơi dùng | Xác nhận ở |
| --- | --- | --- | --- |
| A52 | Khối Công ty môi trường đứng sau khối lý do, trước Hiện trường; đủ dòng, nút gọi, liên kết ở Đang xử lý và Bị trả lại; trạng thái mở khác chỉ còn dòng, khi đã có lần ghi. Nút gọi giữ nguyên văn nhãn Story 9.15; số ở dòng chữ ngay dưới nút (`{colors.ink}` trong nội dung, `{colors.on-accent}` trên dải); nhãn đọc là chữ nút kèm số. Gọi qua `tel:`; về tiền cảnh thì hỏi `mobile.modal.env-notified`. `mobile-notice-sheet` giống sheet từ chối; nhãn nhóm "Kênh" chưa có id. Dải đỏ ở Lĩnh vực thí điểm thêm dòng gọi dừng và nút gọi, cả lúc báo cáo nguy hại chờ gửi; số lấy từ cấu hình tải gần nhất; nút giữ hình `button-call`, không nền cam đất. Chọn Người đi cùng: mục trống mỗi lần mở Mobile-9; mục luôn ghi câu gợi ý; danh sách lưu cùng bản đọc trên máy; `mobile.btn.done` ở `mobile-action-bar`; 400 chỉ vì Người đi cùng thì bỏ người đó rồi gửi lại cùng `Idempotency-Key`. `TASK_ON_HOLD_COMPANION` mở Mobile-11 rồi sheet chỉ đọc; số trong sheet là chữ bôi chọn được, Người đi cùng không có nút gọi. Web: dòng "Người đi cùng: …" `{typography.meta}` `{colors.ink-secondary}` ở `web-compare` và Chi tiết Nhóm. Số đo mới ở frontmatter `mobile-companion-picker`, `mobile-notice-sheet`. Mock: số giữ chỗ "0236 3xxx xxx", kênh và giờ ví dụ, tên "Trần Văn Nam" | § Components, Mobile — Khung màn, Nhiệm vụ, Hiện trường; § Components, Web — Chi tiết Nhóm và thao tác; `EXPERIENCE.md` `mobile-detail-section`, `mobile-hazard-band`, `mobile-companion-picker`, `mobile-notice-sheet`, Interaction Primitives, Mobile; 5 mock sửa 24/12 | Chủ dự án duyệt; mock sửa 24/12 chưa duyệt; route và DTO của danh sách: câu MB29 |
