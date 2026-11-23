# Hợp đồng chung cho phần Mobile (Update 23/11/2026)

Hai bước chưng cất dùng chung tên token, component, nhãn, id chuỗi và số MB ở đây. Quyết định gốc: `.memlog.md` mục 127–150. Căn cứ: `.working/flutter-m3-notes.md`, `.working/source-digest-flutter.md` (`sdf`), `.working/flutter-proposal.md` (C-1..C-13, đã duyệt), `.working/journeys-flutter.md`. Màn F-1..F-14 của proposal đổi thành Mobile-1..Mobile-14; F-x của `sdf` viết "mâu thuẫn F-x của source-digest-flutter".

## 1. Cách chèn vào spine

- `### Mobile` ngay sau `### Web` ở mỗi section; chỗ Web dùng `### Web — <chủ đề>` thì dùng `### Mobile — <chủ đề>` (DESIGN § Components: Material 3 theme, Khung màn, Nhiệm vụ, Hiện trường; EXPERIENCE: khối `#### mobile-…`, `### Mobile — UJ-3 …`). Component ghi "giống `<tên Mini App>`" rồi chỉ nêu phần khác.
- Frontmatter DESIGN: token sau khối Web của `spacing`; `mobile-*` sau `web-mobile-shell`, mở bằng `# Mobile (Update 23/11, Flutter Material 3)`.
- Số đo bằng dp; `[ASSUMPTION]` đánh số ở §10.

**Chỗ sửa ngoài phần Mobile** (Mobile không đổi hành vi Mini App hay Web):

1. DESIGN `name`, `description`, H1 (dòng 678), **Phạm vi** (dòng 682, bỏ "App Flutter… chưa thiết kế"), **Tham chiếu hình** (thêm "Mobile: chưa có hình").
2. EXPERIENCE `name`; `sources` thêm `apps/mobile/README.md`, `_bmad-output/planning-artifacts/gioi-thieu-he-thong.md`, `_bmad-output/planning-artifacts/report1-section6.md` (memlog 128); H1 (dòng 18); **Phạm vi** (dòng 20, bỏ "App Flutter… chưa thiết kế…"); **Tóm tắt nhanh** thêm ba gạch Mobile; **Tham chiếu hình** như trên.
3. EXPERIENCE dòng 1125 (Web — UJ-9, nhánh lỗi 1): "(Flutter, chưa thiết kế)" → trỏ tới Mobile — UJ-9 nhánh 1.
4. Có điều kiện: MB3 trả lời "nhận ảnh thiếu tọa độ" thì ảnh báo nguy hại trên Web thêm chú thích `mobile.hazard.no-location`.

## 2. Token mới

```yaml
spacing:
  # Mobile (Flutter Material 3, Android)
  mobile-tap-min: 48px # vùng chạm tối thiểu Android (C-4); MaterialTapTargetSize.padded
```

Mọi chỗ Mini App dùng `{spacing.tap-min}` (`top-bar`, `photo-tile`, `map-pin`, `image-viewer`, `snackbar`, `text-link`) đổi thành `{spacing.mobile-tap-min}` trên Mobile.

**Không thêm `mobile-screen-margin`:** lề `{spacing.screen-margin}` cho nội dung 312dp ở 360dp, 272dp ở 320dp, bằng Mini App ở 320px. Thanh hai nút dùng đệm `{components.wizard-footer.paddingX}`: mỗi nút (360 − 32 − 12) / 2 = 158dp, đủ cho "Nhận Nhiệm vụ" (~125dp ở 17px). Không thêm token chữ; font là Roboto mặc định của Flutter.

## 3. Component `mobile-*` (14 tên)

| Tên · giống | Là gì · Material 3 | Khác Mini App | Trạng thái |
| --- | --- | --- | --- |
| `mobile-tab-bar` · `bottom-tab-bar` | Bốn tab `mobile.tab.labels`; `NavigationBar`, `Badge.count` ở Thông báo | không viên chỉ báo; kẻ trên `{colors.line}`; cao 80; nhãn một dòng, giữ giới hạn cỡ chữ 130% mặc định (memlog: ngoại lệ C-10) | chọn · chưa chọn · huy hiệu |
| `mobile-task-row` · `list-row` không icon | Dòng Mobile-4, -5; `InkWell` + `Column` | dòng 1 Loại phản ánh `{typography.body-strong}`; 2 Khu vực · Đơn vị `{typography.meta}` `{colors.ink-secondary}`; 3 `mobile.row.meta`, Hạn chót `{colors.ink}` (C-3); 4 `status-chip` + nhãn suy ra | thường · chưa đọc `{components.list-row.unreadDot}` · Tạm dừng (thêm `web.hazard.onhold` `{colors.status-rejected}`) · đã đóng |
| `mobile-filter-chips` · `web-filter-chips` | Lọc Mobile-5; `FilterChip` trong `Wrap` | cao `{spacing.web-control-height-sm}`, chạm `{spacing.mobile-tap-min}`; viền `{colors.border-input}` | chọn · chưa chọn |
| `mobile-detail-section` · Chi tiết phản ánh | Mobile-6: đầu màn (Loại phản ánh `{typography.h1}`, `status-chip`, Hạn chót `{typography.body-strong}` `{colors.ink}`), rồi dải đỏ → lý do (mới nhất đầu) → nút nguy hại → Minh chứng chờ gửi → Hiện trường → Phản ánh → Vị trí → Đơn vị xử lý → Nhóm xử lý → Xác minh hiện trường | tiêu đề khối `{typography.h2}`; lý do `inline-message` viền `{colors.warning}`; `map-pin` chỉ xem, lỗi thì tọa độ dạng chữ | đầy đủ · rút gọn khi đã đóng (Story 7.2) · `skeleton` |
| `mobile-action-bar` · `wizard-footer` | Thanh đáy Mobile-6, -9, -10; `Scaffold.bottomNavigationBar` + `SafeArea` | hai nút cách `{spacing.3}`; cao tối đa `{components.wizard-footer.maxHeightRatio}` | Chờ nhận: "Từ chối…" + "Nhận Nhiệm vụ" · Đang xử lý, Bị trả lại: "Nộp Minh chứng…" · đang gửi · khóa kèm lý do · ẩn ở trạng thái khác, với thành viên |
| `mobile-hazard-button` · `button-secondary` | `mobile.btn.hazard`, tách thanh đáy (memlog 143); `OutlinedButton.icon` | viền 1px, chữ, icon `triangle-alert` `{colors.status-rejected}` | hiện ở Chờ nhận, Đang xử lý, Bị trả lại, cả thành viên (Story 12.9) · ẩn, không khóa xám |
| `mobile-hazard-band` · `web-alert-band` | Dải đỏ dưới `top-bar`; `Semantics(liveRegion: true)` | nền `{colors.status-rejected}`, chữ `{colors.on-accent}`; cao từ `{components.web-alert-band.minHeight}`; không đóng | Tạm dừng: `web.hazard.onhold` · thu hồi vì nguy hại: `mobile.hazard.leave` |
| `mobile-camera` · `image-viewer` | Mobile-8; `camera` + `geolocator`; không thư viện ảnh; GPS chỉ bật khi màn mở (C-6) | nền `{colors.ink}`; dải GPS đặc chữ `{colors.surface-base}`, không chữ trên ảnh; nút chụp 72dp | GPS đang lấy `b3.locating` · đã có `mobile.gps.ok` · chưa có: Minh chứng khóa chụp (Story 8.1), nguy hại vẫn chụp (memlog 144) |
| `mobile-evidence-review` · B2 Ảnh và mô tả | Mobile-9 (ghi chú tùy chọn), Mobile-10 (ghi chú bắt buộc, `mobile.hazard.consequence`) | `photo-tile`, ô cuối "Chụp thêm"; chú thích giờ chụp, vị trí | chưa có ảnh: khóa `web.err.need-photo` · ảnh lỗi · đang gửi · mất mạng: xếp hàng |
| `mobile-pending-evidence` · `inline-message` thông tin | Khối "Minh chứng chờ gửi", thay thanh đáy | "Thử lại"; kẹt: viền `{colors.status-rejected}`, `message`, "Bỏ bản nháp" + `modal` | chờ mạng (tự gửi, C-5) · đang gửi · kẹt 409 (C-13) · xong: `snackbar` |
| `mobile-decline-sheet` · `modal` | Mobile-7; `showModalBottomSheet(isScrollControlled: true, useSafeArea: true)` | bo trên `{rounded.lg}`; lớp phủ `{components.modal.scrim}` `{components.modal.scrimOpacity}` | trống: khóa `web.err.required-reason` · có chữ: chặn kéo đóng · mất mạng: giữ chữ |
| `mobile-permission-explainer` · `consent-block` | Mobile-3, Mobile-14, trước hộp hỏi quyền (C-7) | Mobile-3 có `text-link` "Để sau" | lần đầu · từ chối · từ chối vĩnh viễn: `mobile.perm.denied` + "Mở Cài đặt" |
| `mobile-update-blocker` · `consent-block` | Mobile-13 (426); `PopScope(canPop: false)`, không tab | `message` server; phiên bản `{typography.meta}` | một trạng thái; giữ nháp |
| `mobile-login` · `web-login` | Mobile-1, Mobile-2 | không khung thẻ; nút hiện mật khẩu `{spacing.mobile-tap-min}` | sai · khóa 15 phút · bị khóa · sai nền tảng · bàn phím mở |

**Dùng lại nguyên tên:** `button-primary`, `button-secondary`, `text-link`, `top-bar`, `status-chip`, `inline-message`, `text-input`, `photo-tile`, `image-viewer`, `map-pin` (bỏ Dịch ghim), `modal`, `snackbar`, `skeleton`, `list-row` (dòng thông báo Mobile-11, Hồ sơ, thành viên). Không `timeline`: `/assignee` không có lịch sử (Story 9.9). **Icon** Lucide; `Icons` của Flutter là Material Icons (Apache 2.0), trái MIT/ISC (memlog 57), xem MB5.

## 4. Ánh xạ theme Material 3

`ColorScheme(...)` ghi đủ hex, không `fromSeed`; vai trò để trống tự lấy màu khác (`outline`, `outlineVariant` → `onSurface`).

| Vai trò | Token |
| --- | --- |
| `primary` / `onPrimary` | `{colors.accent}` / `{colors.on-accent}` |
| `primaryContainer`, `secondaryContainer` / `on…Container` | `{colors.surface-selected}` / `{colors.accent}` (4.78:1) |
| `secondary` / `onSecondary` | `{colors.ink-secondary}` / `{colors.surface-card}` |
| `error` / `onError` | `{colors.status-rejected}` / `{colors.on-accent}` |
| `errorContainer` / `onErrorContainer` | `{colors.warning-surface}` / `{colors.status-rejected}` (6.51:1) |
| `surface`, `surfaceContainer` / `onSurface` / `onSurfaceVariant` | `{colors.surface-base}` / `{colors.ink}` / `{colors.ink-secondary}` |
| `surfaceContainerLowest`, `Low`, `High` | `{colors.surface-card}` |
| `surfaceContainerHighest`, `outlineVariant` / `outline` | `{colors.line}` / `{colors.border-input}` |
| `inverseSurface` / `onInverseSurface`, `inversePrimary` | `{colors.ink}` / `{colors.surface-base}` |
| `scrim`, `shadow` / `surfaceTint` | `{colors.ink}` / trong suốt |

`TextTheme`: `headlineSmall` ← `{typography.h1}`; `titleLarge` (`AppBar`) ← `{typography.h2}`; `titleMedium` ← `{typography.body-strong}`; `bodyLarge`, `bodyMedium` ← `{typography.body}` (M3 `bodyMedium` là 14; đây là chữ mặc định của `Text`); `bodySmall` ← `{typography.meta}`; `labelLarge` ← `{typography.label}`; `labelMedium` (tab) ← `{typography.tab}`; `labelSmall` (`Badge`) ← `{typography.tab}` đậm 600; nút ← `{typography.button}`.

**Ghi đè bắt buộc:**

- `FilledButton`: viên thuốc 64×40 → bo `{rounded.lg}`, cao `{components.button-primary.minHeight}`. Khóa mặc định **2.24:1** → `{colors.line}` / `{colors.ink-secondary}` **4.97:1**. Lớp phủ nhấn `#BC5A35` **4.52:1**, giữ.
- `OutlinedButton`: chữ `primary` → `{colors.ink}`; khóa **2.33:1** → như nút chính; nhấn `{colors.surface-selected}`.
- `NavigationBar`: viên `secondaryContainer` → trong suốt; nhãn chọn `onSurface` → `{colors.accent}` (5.27:1).
- `Badge`: nền `error` → `{colors.accent}` (5.40:1); đỏ dành cho nguy hại, lỗi.
- `AppBar`: `centerTitle: true` (Android mặc định căn trái), `scrolledUnderElevation` 0, cao `{components.top-bar.minHeight}`.
- `Card`: elevation 1 có bóng → không dùng cho danh sách.
- `InputDecorationTheme`: `fillColor` `{colors.surface-card}` (mặc định `surfaceContainerHighest`), `OutlineInputBorder` bo `{rounded.sm}`, `floatingLabelBehavior: never`; viền, tiêu điểm 2px, lỗi đã đúng sau ánh xạ.
- `BottomSheet`, `Dialog`: bo 28, `black54` → bo `{rounded.lg}`, nền `{colors.surface-card}`, lớp phủ như `modal`.
- `SnackBar`: bo 4, 14px, `fixed`, 4 giây → `floating` như `snackbar`, từ 5 giây; có hành động thì không tự tắt.
- `Chip`: viền `outlineVariant` **1.27:1** → `{colors.border-input}` **3.57:1**.
- Lớp phủ nhấn `ink` 10% (`#E9E6DE`) làm `accent` còn **4.32:1** → `splashColor`, `highlightColor` `{colors.surface-selected}`.
- `ProgressIndicator` `{colors.ink}`; tiêu điểm bàn phím viền 2px `{colors.accent}`; giữ `materialTapTargetSize: padded`.

Cặp riêng Mobile: `on-accent`/`status-rejected` 6.91; `status-rejected` trên `surface-card`/`surface-base` 6.91/6.74; `surface-base`/`ink` 16.23; `warning` trên `surface-selected` 6.88; `status-in-progress` trên `surface-base`/`surface-selected` 5.58/5.06.

**Trợ năng** (memlog 148): nhãn đọc cho mọi nút; thông báo động bằng `Semantics(liveRegion: true)`, không `SemanticsService.announce` (deprecated); widget test `meetsGuideline` và TalkBack trên máy thật; cỡ chữ 200% qua `MediaQuery.textScalerOf`.

## 5. Nhãn trạng thái Mobile (memlog 138; icon, màu như bảng Web)

| Gốc | Nhãn | Lucide | Token |
| --- | --- | --- | --- |
| Assigned | Chờ nhận | `send` | `{colors.status-submitted}` |
| Accepted | Đang xử lý | `check` | `{colors.status-received}` |
| Declined chưa xét / đã đóng | Chờ xét từ chối / Đã từ chối | `user-x` | `{colors.warning}` |
| Submitted | Chờ nghiệm thu | `clipboard-check` | `{colors.status-in-progress}` |
| Approved | Đã duyệt | `circle-check` | `{colors.status-completed}` |
| Returned | Bị trả lại | `undo-2` | `{colors.warning}` |
| Cancelled | Đã thu hồi | `ban` | `{colors.status-closed}` |
| On Hold | Tạm dừng | `octagon-pause` | `{colors.status-rejected}` |

Nhãn suy ra: **quá hạn** `{colors.warning}` `clock-alert` (như Web; Chờ nhận, Đang xử lý, Bị trả lại qua Hạn chót) · **sắp quá hạn** dưới 24 giờ, chỉ hiển thị (memlog 149), `{colors.ink}` `hourglass` · **chưa đọc** Chờ nhận chưa có Mốc đã đọc, chấm `accent`, nhãn đọc `sr.unread` · **Minh chứng chờ gửi** `{colors.status-in-progress}` `cloud-upload`. Hai nhãn Declined chỉ khác chữ. W12 đổi bảng Web thì bảng này đổi theo.

## 6. IA Mobile đã chốt

- Android dọc, khung 360dp, kiểm 320dp, light mode, cỡ chữ 200% (C-1, C-3, C-10).
- Tab Cần xử lý · Nhiệm vụ · Thông báo · Hồ sơ (tiêu đề màn của tab hai là "Tất cả Nhiệm vụ"); mở app vào Cần xử lý; màn xếp chồng ẩn tab; huy hiệu chỉ ở Thông báo (Story 9.6).
- **Cần xử lý**: Chờ nhận, Đang xử lý, Bị trả lại, Tạm dừng, dòng có Minh chứng chờ gửi; thứ tự Tạm dừng → quá hạn → Hạn chót gần nhất; gửi xong thì sang Chờ nghiệm thu, rời tab; rỗng `web.empty.tasks`.
- **Tất cả Nhiệm vụ**: mọi trạng thái, Hạn chót gần nhất trước, lọc, kéo để tải lại, tải theo trang (Story 7.1).
- Push mở thẳng Mobile-6 chồng lên Cần xử lý; chưa có phiên thì qua Mobile-1 (Story 9.7).

| # | Màn | Loại | Nhu cầu → nguồn | Hành trình |
| --- | --- | --- | --- | --- |
| Mobile-1 | Đăng nhập | vào | sai nền tảng, khóa → Story 1.6 | Lần đầu; Đăng nhập nhầm; Hết phiên |
| Mobile-2 | Đổi mật khẩu | chồng | cờ phải đổi, từ Hồ sơ → Story 1.6, 1.7 | Lần đầu; Đổi máy |
| Mobile-3 | Mời bật thông báo | chồng | Android 13+ → C-7 | Lần đầu |
| Mobile-4 | Cần xử lý | tab | việc phải làm → memlog 146 | UJ-3 #4; chị Thu |
| Mobile-5 | Tất cả Nhiệm vụ | tab | mọi trạng thái → Story 7.1 | UJ-3 #11; UJ-4 |
| Mobile-6 | Chi tiết Nhiệm vụ | chồng | xem, thao tác → Story 7.2–7.8, 8.5, 12.10 | mọi hành trình |
| Mobile-7 | Từ chối | sheet | lý do → FR-27 | UJ-4 #3 |
| Mobile-8 | Camera | chồng | chụp, GPS → Story 8.1 | UJ-3 #5; UJ-9 #3 |
| Mobile-9 | Xem lại, nộp Minh chứng | chồng | hàng đợi → Story 8.1, 8.2 | UJ-3 #6, #9 |
| Mobile-10 | Báo chất thải nguy hại | chồng | ảnh, ghi chú → Story 12.9 | UJ-9 #2–3 |
| Mobile-11 | Thông báo | tab | danh sách → Story 9.6 | Đọc lại thông báo |
| Mobile-12 | Hồ sơ | tab | mật khẩu, đăng xuất → Story 1.7 | Đổi máy |
| Mobile-13 | Cần cập nhật app | chặn | 426 → Story 0.14, C-12 | App cũ |
| Mobile-14 | Giải thích quyền | chồng | máy ảnh, vị trí → C-7 | UJ-3 #5 |

## 7. Key Flows Mobile (anh Tuấn, chị Thu, anh Minh; bước của anh Minh trên Web)

- **UJ-3. Anh Tuấn dọn xong và bị trả lại một lần.** (1) 8:10, push kênh "Nhiệm vụ". (2) Mobile-6; Mốc đã đọc; ảnh, ghim, Hạn chót hai ngày, anh là Trưởng nhóm. (3) "Nhận Nhiệm vụ" → Đang xử lý. (4) Push "sắp quá hạn". (5) Ở bãi: "Nộp Minh chứng…" → Mobile-14 → Mobile-8 "Đã có vị trí", ba ảnh. (6) Mobile-9 nộp; sóng yếu: "Minh chứng chờ gửi". (7) **ĐỈNH:** lên xe có sóng, app tự gửi, `mobile.msg.evidence-sent`, chip Chờ nghiệm thu (MB1). (8) Push "bị trả lại"; lý do nguyên văn ở đầu Mobile-6. (9) Nộp lại. (10) Thành viên chỉ có nút nguy hại. (11) "Đã duyệt" ở Mobile-5, không push (mâu thuẫn F-4 của source-digest-flutter).
- **UJ-4. Anh Tuấn từ chối một nhiệm vụ không đúng chuyên môn.** "Từ chối…" → Mobile-7 → Chờ xét từ chối → push kết quả → Đã từ chối. Không chấp nhận `[ASSUMPTION]`: về Đang xử lý, `mobile.detail.decline-kept` (MB16).
- **UJ-9 nhánh 1. Anh Tuấn gặp kim tiêm ở bãi xà bần.** (2) Bấm nút nguy hại. (3) Mobile-10: ảnh (không GPS vẫn chụp), ghi chú, gửi; mất sóng thì xếp hàng (MB2, MB3). (4) **ĐỈNH:** dải "Dừng xử lý, không tiếp xúc chất thải" hiện, mọi nút biến mất. (5) Anh Minh xác nhận Cờ; push kênh "An toàn — chất thải nguy hại"; Đã thu hồi. (6) Anh nhận Nhiệm vụ mới cho phần xà bần còn lại.
- **Chị Thu bỏ lỡ một Nhiệm vụ** `[ASSUMPTION]`: chấm chưa đọc, Chờ nhận → nhắc sau 4 giờ (FR-63) → "quá hạn" → anh Minh thu hồi → chi tiết rút gọn có lý do. Lỗi: bấm Nhận đúng lúc thu hồi → 409, tải lại.
- **Nhánh phụ** `[ASSUMPTION]`: lần đầu (Mobile-1 → 2 → 3 → 4 rỗng); đăng nhập nhầm; app cũ (Mobile-13); nháp kẹt ("Bỏ bản nháp"); hết phiên; anh Tuấn đọc lại thông báo (lý do chỉ ở chi tiết); chị Thu đổi mật khẩu, đăng xuất trước khi đổi máy.

## 8. Chuỗi chữ (`mobile.*`)

Không xưng hô, không "!", không emoji; nút bắt đầu bằng động từ, "…" khi chỉ mở sheet hay màn; hiện nguyên văn `message` của server. Id không ghi loại là **chờ duyệt** `[ASSUMPTION]`.

**Dùng lại:** `web.login.title`, `web.btn.login`, `web.btn.logout`, `web.err.login`, `web.err.login-locked`, `web.err.account-locked`, `web.err.password-rule`, `web.err.password-mismatch`, `web.err.need-photo`, `web.err.required-reason` (người đọc "Cán bộ phụ trách"), `web.hazard.onhold`, `web.hazard.cancel-reason`, `web.label.task`, `web.empty.tasks`, `btn.retry`, `btn.sending`, `btn.continue`, `btn.modal`, `notif.empty`, `err.list`, `err.list-more`, `err.detail-photo`, `err.map`, `err.photo-upload`, `b3.locating`, `sr.back`, `sr.loading`, `sr.unread`, `sr.tab-notif`, `sr.hazard`, `sr.photo`.

| id | Chuỗi |
| --- | --- |
| `mobile.tab.labels` | "Cần xử lý" / "Nhiệm vụ" / "Thông báo" / "Hồ sơ" (chốt; tiêu đề màn tab hai "Tất cả Nhiệm vụ") |
| `mobile.status.task` | bảng §5 (chốt, memlog 138) |
| `mobile.label.pending` | "Minh chứng chờ gửi" (nguyên văn Story 8.2) |
| `mobile.btn.hazard` | "Báo chất thải nguy hại…" (Mobile-6); "Báo chất thải nguy hại" (nút gửi Mobile-10) (nguyên văn FR-51) |
| `mobile.hazard.leave` | "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường" (nguyên văn Story 9.7; cũng là tiêu đề push `TASK_ON_HOLD`) |
| `mobile.channel.names` | "Nhiệm vụ" / "An toàn — chất thải nguy hại" (chốt, C-8) |
| `mobile.gps.ok` | "Đã có vị trí" (chốt, C-6) |
| `mobile.hazard.no-location` | "chưa có vị trí" (chốt, memlog 144) |
| `mobile.update.title` | "Cần cập nhật app" (chốt, C-12) |
| `mobile.btn.discard-draft` | "Bỏ bản nháp" (chốt, C-13) |
| `mobile.msg.evidence-sent` | "Đã gửi Minh chứng" (chốt, memlog 141) |
| `mobile.page.titles` | Mobile-6 "Nhiệm vụ"; -7 "Từ chối Nhiệm vụ"; -8 "Chụp ảnh"; -9 "Nộp Minh chứng"; -10 "Báo chất thải nguy hại"; -2 "Đổi mật khẩu"; -3 "Bật thông báo"; -14 "Máy ảnh và vị trí" |
| `mobile.row.meta` | "Hạn chót 25/11/2026 · 17:00 · Mức cuối: Cao" |
| `mobile.detail.sections` | "Hiện trường" / "Phản ánh" / "Vị trí" / "Đơn vị xử lý" / "Nhóm xử lý" / "Xác minh hiện trường"; "Trưởng nhóm" nguyên văn PRD |
| `mobile.detail.reason` | "Bị trả lại · 24/11/2026 · 09:30" (hoặc "Đã thu hồi · …"), rồi lý do nguyên văn |
| `mobile.detail.decline-kept` | "Lý do từ chối không được chấp nhận. Nhiệm vụ tiếp tục với Hạn chót cũ." |
| `mobile.detail.closed` | "Nhiệm vụ đã đóng; ảnh, mô tả và vị trí không còn hiển thị." |
| `mobile.detail.member` | "Trưởng nhóm {họ tên} nhận và nộp Minh chứng cho Nhóm xử lý." |
| `mobile.hazard.consequence` | "Sau khi gửi, mọi Nhiệm vụ của Nhóm này tạm dừng và Cán bộ phụ trách được báo ngay." |
| `mobile.gps.none-evidence` | "Chưa có vị trí. Minh chứng cần vị trí lúc chụp; bật định vị hoặc ra chỗ thoáng." |
| `mobile.gps.none-hazard` | "Chưa có vị trí. Vẫn chụp và gửi được; ảnh ghi chưa có vị trí." |
| `mobile.pending.body` | "Sẽ tự gửi khi có mạng. 3 ảnh · lưu lúc 10:42." |
| `mobile.pending.stuck` | `message`, rồi "Minh chứng chưa gửi được và vẫn giữ trên máy." |
| `mobile.perm.notif` | "Bật thông báo Nhiệm vụ"; "Điện thoại báo khi có Nhiệm vụ mới, bị trả lại, sắp quá hạn, và khi phải dừng xử lý vì chất thải nguy hại. Màn khóa chỉ hiện tiêu đề." |
| `mobile.perm.camera` | "Minh chứng và báo chất thải nguy hại cần ảnh chụp tại chỗ, kèm vị trí và thời điểm. App chỉ lấy vị trí khi máy ảnh đang mở." |
| `mobile.perm.denied` | "Quyền {máy ảnh / vị trí / thông báo} đang tắt. Mở Cài đặt của điện thoại để bật." |
| `mobile.update.body` | "Liên hệ Admin của phường để nhận bản cài đặt mới. Bản nháp trên máy vẫn được giữ." |
| `mobile.empty.filter` | "Không có Nhiệm vụ nào khớp bộ lọc." |
| `mobile.profile.fields` | "Họ tên" / "Tên đăng nhập" / "Vai trò" / "Đơn vị xử lý" (spine, Story 1.7) |
| `mobile.msg.accepted` | "Đã nhận Nhiệm vụ." |
| `mobile.msg.declined` | "Đã gửi lý do từ chối. Chờ Cán bộ phụ trách xét." |
| `mobile.msg.queued` | "Chưa có mạng. Minh chứng đã lưu trên máy và sẽ tự gửi khi có mạng." (nguy hại: "Báo cáo chất thải nguy hại đã lưu…") |
| `mobile.msg.password` | "Đã đổi mật khẩu." |
| `mobile.err.wrong-platform` | `message`; khi không có: "Tài khoản này dùng WRMS trên web, không đăng nhập trên app." (diễn đạt lại Story 1.6) |
| `mobile.err.invalid-state` | `message`; khi không có: "Nhiệm vụ vừa được cập nhật. Đã tải lại trạng thái mới." |
| `mobile.err.offline-action` | "Không có kết nối mạng. Chưa gửi được; chữ đã nhập vẫn giữ." |
| `mobile.err.required-note` | "Nhập ghi chú về chất thải nguy hại đã thấy." |
| `mobile.err.camera` | "Chưa mở được máy ảnh." |
| `mobile.err.location-off` | "Định vị của điện thoại đang tắt." |
| `mobile.err.not-found` | "Nhiệm vụ này không còn trong danh sách của tài khoản." |
| `mobile.err.session` | "Phiên đăng nhập đã hết. Đăng nhập lại để mở tiếp." |
| `mobile.btn.accept` | "Nhận Nhiệm vụ" (hành trình ghi "Nhận nhiệm vụ"; viết hoa thuật ngữ) |
| `mobile.btn.decline` | "Từ chối…" / "Gửi lý do từ chối" |
| `mobile.btn.evidence` | "Nộp Minh chứng…" / "Nộp Minh chứng" / "Chụp thêm" / "Xong" |
| `mobile.btn.open-settings` | "Mở Cài đặt" |
| `mobile.btn.later` | "Để sau" |
| `mobile.btn.password` | "Đổi mật khẩu…" |
| `mobile.modal.discard-draft` | "Bỏ bản nháp Minh chứng?"; "Ảnh và ghi chú trên máy sẽ bị xóa. Không hoàn tác được." |
| `mobile.modal.logout-draft` | "Đăng xuất khi còn Minh chứng chờ gửi?"; "Bản nháp trên máy sẽ bị xóa." |
| `mobile.sr.task-row` | "{Loại phản ánh}, {Khu vực}, {trạng thái}, Hạn chót {ngày giờ}[, quá hạn][, chưa đọc]" (spine) |
| `mobile.sr.shutter` | "Chụp ảnh"; khóa: "Chụp ảnh, chưa dùng được vì chưa có vị trí" (spine) |
| `mobile.sr.password-toggle` | "Hiện mật khẩu" / "Ẩn mật khẩu" (spine) |
| `mobile.sr.onhold` | "Nhiệm vụ đã tạm dừng. Dừng xử lý, không tiếp xúc chất thải" (spine) |

Tiêu đề push loại khác do backend đặt (Story 9.7).

## 9. Open Questions Mobile

| # | Câu hỏi | Chủ | Chặn build? |
| --- | --- | --- | --- |
| MB1 | Hàng đợi Minh chứng tự gửi hay chờ bấm (F-6)? Đỉnh UJ-3 cần tự gửi | Kiến trúc AD-19 | **Có** |
| MB2 | Báo nguy hại giữ nháp, gửi lại sau khi tắt app (F-5; vượt A5, AD-19 quy tắc 6)? | Kiến trúc | **Có** |
| MB3 | Backend nhận ảnh `CAMERA` thiếu tọa độ khi báo nguy hại (F-2)? | Kiến trúc, Epics 12.9 | **Có** |
| MB4 | Hai kênh (C-8, chủ dự án giữ hai kênh), thông báo khi app đang mở: thêm `flutter_local_notifications` (chưa có trong `spine#Stack`) hay Kotlin? Backend gắn `channel_id`? | Kiến trúc AD-10 | **Có** |
| MB5 | Gói dựng icon Lucide (chủ dự án chọn Lucide, không Material Icons) trên Flutter (phụ thuộc mới)? | Kiến trúc | **Có** |
| MB6 | `TASK_RESUMED` ưu tiên cao hay thường (F-1)? | PRD, AD-10 | Gán kênh |
| MB7 | Phiên mobile 30 ngày (C-11, F-7)? | Kiến trúc AD-5 | Setting |
| MB8 | Lấy APK mới ở đâu sau 426; `applicationId`? | Đội dự án | `mobile.update.body` |
| MB9 | ~~Nhãn `NavigationBar` bị kẹp cỡ chữ 1.3~~ — đã giải quyết: chấp nhận giới hạn 130% chỉ ở nhãn tab, ghi ngoại lệ ở Accessibility Floor (memlog) | — | Không |
| MB10 | ~~Nhãn tab "Tất cả Nhiệm vụ" quá rộng~~ — đã giải quyết: nhãn tab "Nhiệm vụ", tiêu đề màn "Tất cả Nhiệm vụ" (memlog) | — | Không |
| MB11 | Báo Người nhận khi Approved (F-4)? | PRD | Không |
| MB12 | Nhiệm vụ đã đóng còn hiện Minh chứng của mình (F-3)? | Kiến trúc AD-2 | Không |
| MB13 | Số ảnh tối đa, độ dài ghi chú, lý do (F-15)? | PRD | Không |
| MB14 | Mốc đã đọc khi mở lúc mất mạng (F-13)? | Kiến trúc AD-20 | Không |
| MB15 | Thời gian giữ nháp so với hạn ảnh chưa gắn (AD-14 quy tắc 2)? | Kiến trúc | Không |
| MB16 | Không chấp nhận lý do từ chối thì có ghi lý do (Story 7.7)? | Epics | Không |
| MB17 | Người nhận thấy kết quả Kiểm tra hiện trường (Story 8.7)? | Epics | Không |
| MB18 | Chỉ đường, mở Google Maps ngoài? | PRD | Không |
| MB19 | Hồ sơ có số điện thoại (Story 1.7)? | Epics | Không |
| MB20 | Số người, Đơn vị, ai ra hiện trường (F-11), máy nào, có từ Android 7.0 (API 24)? | PRD, đội dự án | Không |
| MB21 | Giờ im lặng cho push; Hạn đọc theo đồng hồ hay giờ làm việc (W6)? | PRD | Không |
| MB22 | iOS trong v1? | Đội dự án | Không |

Đã giải: UI kit (memlog 136), nhãn (138), mức sàn truy cập (148), "sắp quá hạn" (149), xin quyền (C-7), nháp kẹt (C-13).

## 10. Sổ giả định Mobile (nối tiếp A19 của `DESIGN.md`)

| # | Giả định |
| --- | --- |
| A20 | Thứ tự khối Mobile-6; nút nguy hại sau khối lý do; chữ, icon nút màu `{colors.status-rejected}` |
| A21 | Dải đỏ dính khi cuộn; Nhiệm vụ thu hồi vì nguy hại giữ dải `mobile.hazard.leave` |
| A22 | Thanh đáy: "Từ chối…" trái, "Nhận Nhiệm vụ" phải; xếp dọc từ cỡ chữ 1.3, nút chính dưới cùng; đệm nút 16 |
| A23 | "sắp quá hạn" `{colors.ink}` `hourglass`; "Minh chứng chờ gửi" `{colors.status-in-progress}` `cloud-upload`; Cần xử lý không huy hiệu |
| A24 | Dòng Nhiệm vụ bốn dòng, không khung icon Lĩnh vực (Story 7.1 không trả Lĩnh vực) |
| A25 | Chip lọc: mỗi trạng thái một chip, "hoặc" giữa trạng thái, "và" với "Quá hạn"; `Wrap`, không cuộn ngang |
| A26 | Camera: nút chụp 72dp, dải GPS đặc trên cùng |
| A27 | Sheet từ chối chặn đóng khi đã gõ; đăng nhập không khung thẻ; màn 426 giữ nháp |
| A28 | Mobile-3 có "Để sau"; Mobile-14 hiện trước hộp hệ thống lần đầu và sau mỗi lần bị từ chối |
| A29 | Push mở Mobile-6 chồng lên Cần xử lý; Mobile-2 dùng lại từ Hồ sơ; đăng xuất khi còn nháp thì hỏi |
| A30 | Theme: `Badge` `largeSize` 20; nhấn `{colors.surface-selected}`; tiêu điểm 2px `{colors.accent}`; `snackbar` từ 5 giây; icon nội bộ M3 giữ mặc định |
| A31 | Mọi chuỗi chờ duyệt ở §8; "Nhận Nhiệm vụ" viết hoa |
| A32 | Tên app trên máy "WRMS" (như `web.err.wrong-platform`) |
| A33 | Nhánh UJ-4 không chấp nhận, nhánh chị Thu, bảy nhánh phụ (§7) |

## 11. Bổ sung sau lượt áp review Mobile (23/11/2026)

Nguồn: `reconcile-mobile-reviews.md`; quyết định chủ dự án ở `.memlog.md` từ "Reviewer Gate phần Mobile". Spine thắng hợp đồng; bảng dưới chỉ để hai spine và bước mock dùng chung tên.

- **C-1 đổi** (memlog 23/11 `(override)`): không khóa hướng màn; màn ngang dùng cùng bố cục một cột; chỉ thiết kế dọc, kiểm ngang khi dựng.
- **Component:** vẫn 14 tên `mobile-*`; thêm biến thể nguy hại của `mobile-pending-evidence`, biến thể khối của `mobile-permission-explainer`. `mobile-hazard-band` nằm ngoài vùng cuộn. `mobile-action-bar` dùng `OverflowBar`, bỏ `stackAtTextScale`.
- **Tách id nút:** `mobile.btn.decline` chỉ còn "Từ chối…", `mobile.btn.evidence` chỉ còn "Nộp Minh chứng…", `mobile.btn.hazard` chỉ còn "Báo chất thải nguy hại…". `mobile.page.titles` Mobile-6 đổi thành "Chi tiết Nhiệm vụ".
- **Id `mobile.*` mới** (39; chữ ở Copy Deck của `EXPERIENCE.md`):

| id | Ý |
| --- | --- |
| `mobile.accept.consequence` | dòng hệ quả trên nút Nhận |
| `mobile.btn.capture-more` | "Chụp thêm" |
| `mobile.btn.decline-submit` | "Gửi lý do từ chối" |
| `mobile.btn.done` | "Xong" |
| `mobile.btn.evidence-submit` | "Nộp Minh chứng" |
| `mobile.btn.hazard-submit` | "Báo chất thải nguy hại" (nút gửi Mobile-10) |
| `mobile.btn.reload` | "Tải lại" |
| `mobile.btn.save-name` | "Lưu" (họ tên) |
| `mobile.counter` | bộ đếm "{N} ảnh" |
| `mobile.err.detail` | Mobile-6 tải lỗi |
| `mobile.err.password-required` | Back ở Mobile-2 bắt buộc |
| `mobile.err.password-retry` | mật khẩu hiện tại sai sau lần đổi mất phản hồi |
| `mobile.err.storage` | bộ nhớ đầy |
| `mobile.gps.approximate` | vị trí gần đúng |
| `mobile.hazard.distance` | "Chụp từ xa, không chạm vào chất thải." |
| `mobile.hazard.onhold-leave` | dòng "Rời hiện trường." của dải |
| `mobile.hazard.queued` | thân khối báo cáo nguy hại chờ gửi |
| `mobile.hazard.safety` | câu an toàn ở Chờ nghiệm thu và Mobile-13 |
| `mobile.help.admin` | quên mật khẩu, bị khóa |
| `mobile.label.pending-hazard` | "Báo cáo nguy hại chờ gửi" |
| `mobile.list.updated` | "Cập nhật lúc {giờ}" |
| `mobile.msg.onhold-other` | Nhiệm vụ khác vừa Tạm dừng |
| `mobile.notif.off` | dải nhắc thông báo An toàn tắt |
| `mobile.offline.stale` | "Dữ liệu lúc {giờ}, chưa có mạng." |
| `mobile.pending.deadline` | Minh chứng chưa tới, Hạn chót gần |
| `mobile.pending.login` | lớp 401 |
| `mobile.pending.quota` | lớp 429 hạn mức ngày |
| `mobile.pending.resumed` | sau gỡ Cờ |
| `mobile.pending.update` | lớp 426 |
| `mobile.perm.denied-once` | từ chối quyền một lần |
| `mobile.row.member` | nhãn "Thành viên" trên dòng |
| `mobile.sending.progress` | "Đang gửi ảnh {i}/{N}" |
| `mobile.sr.cancelled-hazard` | nhãn đọc dải khi đã thu hồi vì nguy hại |
| `mobile.sr.close` | nút đóng sheet |
| `mobile.sr.list-result` | kết quả tải lại |
| `mobile.sr.map` | khung bản đồ |
| `mobile.sr.photo` | ô ảnh Mobile (thay `sr.photo`) |
| `mobile.sr.zoom` | nút thu phóng máy ảnh |
| `mobile.update.drafts` | số nháp còn trên máy ở Mobile-13 |

- **Open Questions mới:**

| # | Câu hỏi | Chủ | Chặn build? |
| --- | --- | --- | --- |
| MB23 | Key screen Mobile: mock HTML 360dp (Cần xử lý, Chi tiết thường và Tạm dừng, Máy ảnh Minh chứng, Xem lại Minh chứng chờ gửi) | Nhóm UX, chủ dự án | Không (kế hoạch) |
| MB24 | Bản đọc trên máy và phiên chụp (vượt A5) | Kiến trúc | **Có** |
| MB25 | Phân kênh `TASK_CANCELLED` theo lý do; mã nguyên nhân thu hồi trong DTO | Kiến trúc, Epics | Gán kênh |
| MB26 | Báo nguy hại từ Chờ nghiệm thu; báo khi chỉ thấy trong ảnh | PRD, Epics | Không |
| MB27 | Miễn 426 cho route báo nguy hại | Kiến trúc | Không |
| MB28 | Báo nguy hại thứ hai khi đã Tạm dừng: 409 hay ghi thêm nguồn | Epics, PRD | Không |

- **Sổ giả định mới:** A34 bản đọc trên máy · A35 báo nguy hại trên máy · A36 hướng màn · A37 hàng đợi (thời hạn, lớp kết quả, khóa nội dung) · A38 phiên chụp · A39 vị trí · A40 thông báo (dải nhắc, khay, rung) · A41 nền tảng · A42 danh sách và điều hướng · A43 chi tiết và thao tác · A44 phiên và tải lại.
