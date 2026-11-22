# Accessibility Review — WRMS Mini App

Phạm vi: `DESIGN.md`, `EXPERIENCE.md`, `.memlog.md`, hướng B của mock, `source-digest.md` mục 6.1 và 7. Chuẩn: WCAG 2.2 AA (nhóm tự đặt). Tỷ lệ tương phản tính bằng script theo công thức WCAG 2.x. Reviewer chỉ đọc spine, không sửa.

## Verdict tổng

Nền tảng tốt: bảng màu chữ và nút đạt AA với biên độ rộng, trạng thái và lỗi đều có chữ kèm icon, vùng chạm 44px, có nhãn đọc cho icon, có quản lý tiêu điểm khi chuyển bước. Chưa đạt để chạy với dân thật ở ba chỗ: (1) lưu ý an toàn nguy hại có thể không tới được mắt người dùng đúng lúc họ chụp ảnh; (2) cỡ chữ hệ thống, reflow 200% và 320px chưa có cơ chế bảo đảm trong webview, trong khi spine dùng px cố định và chân wizard cố định; (3) người dùng đọc màn hình hoặc người không thể dùng bản đồ có thể bị kẹt ở B3, và người dùng chậm có thể gặp token số điện thoại hết hạn. Có một cặp tương phản thật sự trượt (chữ lỗi ảnh trên lớp phủ).

## Bảng tương phản

Ngưỡng: 4.5 chữ thường, 3 chữ lớn và thành phần giao diện/focus (1.4.11).

| Cặp | Tỷ lệ | Đạt? |
| --- | --- | --- |
| `ink` / `surface-base`, `surface-card`, `surface-selected`, `warning-surface` | 16.23 / 16.63 / 14.73 / 15.68 | Đạt |
| `ink-secondary` / base, card, selected, warning-surface | 6.29 / 6.44 / 5.70 / 6.07 | Đạt |
| `accent` (liên kết, tab 13px) / base, card | 5.27 / 5.40 | Đạt |
| `accent` (tên Lĩnh vực đang mở) / `surface-selected` | 4.78 | Đạt |
| `on-accent` / `accent` (nút, huy hiệu 13px) | 5.40 | Đạt |
| Phụ đề nút Gửi (trắng 92%) / `accent`, 14px | 4.81 | Đạt (sát) |
| `status-received` / base | 6.06 | Đạt |
| `status-in-progress` / base | 5.58 | Đạt |
| `status-completed` / base; / `status-completed-surface` | 6.37; 5.62 | Đạt |
| `status-rejected` / base; / card (lỗi ô nhập) | 6.74; 6.91 | Đạt |
| `status-submitted`, `status-closed` / base | 6.29 | Đạt |
| `warning` / base; / `warning-surface` | 7.59; 7.33 | Đạt |
| Trắng / mọi `status-*` (mốc hiện tại, ≥3) | 5.72 – 7.78 | Đạt |
| `border-input` `#94836F` / card; / base (1.4.11) | 3.66; 3.57 | Đạt (sát) |
| Vòng focus `accent` 2px / base, card, selected | 5.27 / 5.40 / 4.78 | Đạt |
| Viền radio `ink-secondary`, chấm `accent` / selected | 5.70; 4.78 | Đạt |
| Viền trái khối lưu ý (`accent`, `warning`) / base | 5.27; 7.59 | Đạt |
| Nhãn "Trước" `ink` trên nền 92% phủ ảnh tối / sáng | 13.59 / 16.24 | Đạt |
| Nhãn "Sau" `status-completed` trên nền 92% phủ ảnh tối / sáng | 5.33 / 6.37 | Đạt |
| Chữ khóa nút chính `ink-secondary` / `line-strong` | 4.44 | Không (thành phần bị vô hiệu được miễn, nhưng nên ≥4.5 vì chữ này là lý do khóa) |
| "Chưa tải lên được" `status-rejected` / lớp phủ base 70% trên ảnh tối; xám; sáng | 3.19; 4.80; 6.80 | **Không** trên ảnh tối (4.5) |
| `ink-secondary` (bộ đếm, chú thích) / lớp phủ base 70% trên ảnh tối | 2.97 | **Không** |
| `line` / card (viền ô nhập cũ) | 1.30 | Không, spine đã thay bằng `border-input` |
| `line-strong` / base (đoạn tiến độ chưa tới) | 1.42 | Miễn (có chữ "Bước N/4") |
| `line` / base (khung icon Lĩnh vực) | 1.27 | Miễn (trang trí, có icon bên trong) |
| `warning-surface` / base (nền khối nguy hại) | 1.04 | Không đủ để nhận ra khối (xem finding), viền trái 7.59 thì đạt |
| Ghim `accent`, nét đứt `ink` / nền bản đồ | Không tính được, phụ thuộc nền | Chưa biết |
| Placeholder (spine không định màu); xám thường gặp #A0A0A0 / card | 2.61 | Rủi ro nếu giữ mặc định zmp-ui |

## Findings

- **[critical]** Lưu ý an toàn nguy hại có thể không được thấy trước khi chụp. Ở B1 khối "hiện ngay dưới danh sách" khi chọn Loại; với 5 Lĩnh vực và một Lĩnh vực đang mở, danh sách dài hơn một màn, khối có thể nằm ngoài màn hình, và người đọc màn hình không được thông báo khi khối chèn vào. Chân cố định cho bấm Tiếp mà không cuộn tới khối. Khối cũng biến mất ở B2, đúng bước mở camera (`EXPERIENCE.md` § An toàn chất thải nguy hại, § Component Patterns Mục chọn; WCAG 1.3.1, 4.1.3, 3.3.2). *Fix:* đặt khối ngay dưới dòng Loại đang chọn (không ở cuối danh sách) và cuộn khối vào vùng nhìn; báo qua vùng live `role="status"` kèm tiêu đề; lặp một dòng nhắc rút gọn ở B2 phía trên ô Thêm ảnh khi Loại thuộc Lĩnh vực thí điểm ("Không chạm, chụp từ xa, không tự thu dọn."); không đổi quy tắc không chặn đi tiếp.

- **[high]** Cỡ chữ hệ thống chưa có cơ chế thực thi. Token là `px` cố định, chồng font `-apple-system` không tự bật Dynamic Type trong webview; Android WebView co theo `textZoom` của Zalo chứ không nhất thiết theo hệ thống. NFR-7 và "không cắt chữ" khó đạt (`DESIGN.md` § Typography; Open Questions 6 và 13; WCAG 1.4.4). *Fix:* đổi token sang `rem` (gốc 16px) và dùng `font: -apple-system-body` làm gốc trên iOS; kiểm Android bằng cỡ chữ lớn nhất; nếu webview Zalo khóa cỡ chữ, thêm nút "Cỡ chữ lớn" trong Hồ sơ để nhân gốc 1.0 / 1.25 / 1.5 (lưu `nativeStorage`).

- **[high]** Reflow 320px và 200% chưa đảm bảo. Cặp ảnh trước/sau "luôn cạnh nhau" hai cột: ở 320px mỗi ảnh ~131px, ở 200% còn ~56px nên nhãn Trước/Sau đè ảnh và ảnh không còn đọc được. Chân wizard cố định (nút 52px + dòng lý do + đệm, ~130-150px) cộng thanh đầu trang 56px và tiến độ có thể chiếm hết khung nhìn ở 200% hoặc khi bàn phím mở. Chiều rộng tối thiểu chưa chốt (`DESIGN.md` § Components before-after, § Layout; `EXPERIENCE.md` § Accessibility Floor, Open Question 17; WCAG 1.4.10). *Fix:* chốt tối thiểu 320px; cặp ảnh xếp chồng một cột khi rộng dưới ~360px hoặc cỡ chữ ≥125%, thứ tự Trước rồi Sau; chân wizard chuyển sang `position: static` (cuối nội dung) khi chiều cao khung nhìn thấp hoặc cỡ chữ lớn hoặc bàn phím mở, hoặc giới hạn chiều cao chân ≤ 25% khung nhìn.

- **[high]** Bước Vị trí có thể chặn hoàn toàn người dùng không dùng được bản đồ trực quan. Tiếp khóa tới khi có ghim; không có GPS và EXIF thì chỉ còn "chạm bản đồ". Người dùng đọc màn hình hoặc cầm máy rung tay không đặt ghim chính xác được; không có nút chỉnh ghim hay nút phóng to thu nhỏ; xác nhận vị trí chỉ có "Nguồn: GPS" và không có độ chính xác (`EXPERIENCE.md` § Ghim kéo được; WCAG 2.5.1, 2.5.7, 1.1.1, 2.1.1). Chạm bản đồ đã là phương án thay cho kéo (đạt 2.5.7), nhưng câu lỗi ngoài ranh giới lại bảo "Kéo ghim". *Fix:* thêm nhóm nút "Dịch ghim" (lên/xuống/trái/phải, bước 10 m) và nút "+" "−" cho bản đồ; sau mỗi lần đặt ghim báo qua vùng live "Ghim ở trong phường Hòa Xuân. Nguồn: GPS, sai số khoảng 15 m" (hoặc "ngoài phường"); khi GPS bị từ chối thì Tiếp theo của B3 cho chọn Khu vực (Hòa Xuân / Hòa Châu / Hòa Phước) làm vị trí thô kèm ghi chú (cần xác nhận với PRD FR-7, hiện là quyết định nghiệp vụ).

- **[high]** Token `getPhoneNumber` hết hạn sau 2 phút và nằm trước bước đồng ý. Nếu backend đổi token lúc bấm "Tiếp tục" ở cuối cổng (sau khi người dùng đọc nội dung đồng ý dài và gõ họ tên), người đọc chậm hoặc lớn tuổi sẽ gặp lỗi hết hạn và phải xin quyền lại. Bảng lỗi không có câu riêng cho token hết hạn (`EXPERIENCE.md` § 1a, § State Patterns Đăng ký lần đầu, Open Question 8b; `source-digest.md` 6.1; WCAG 2.2.1, 3.3.7). *Fix:* gọi backend đổi token ngay khi Zalo trả về, lưu số ở trạng thái chờ phía server hoặc `nativeStorage`; màn chỉ phụ thuộc số đã đổi. Nếu không đổi sớm được: câu riêng "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục.", giữ nguyên tình trạng đã tích đồng ý và họ tên, không bắt đọc lại.

- **[high]** Nút gọi khẩn nên rõ hơn và khó bấm nhầm hơn. Nhãn nhìn thấy chỉ là "Gọi 115", "Gọi 114": người lớn tuổi không chắc 114 khác 115 thế nào; chức năng chỉ có ở nhãn đọc màn hình. Hai nút đứng cạnh nhau, khoảng cách không định, mỗi nút ~132px ở 320px. `tel:` trong webview Zalo chưa kiểm; nếu hỏng thì không có phương án (`DESIGN.md` § Nút gọi điện; `EXPERIENCE.md` Component Patterns, Open Question 12; WCAG 2.5.8, 3.3.2, 1.3.1). *Fix:* nhãn nhìn thấy gồm chức năng: "Gọi 115 · Cấp cứu", "Gọi 114 · Cứu nạn, cứu hộ", "Gọi 1022 · Tổng đài thành phố"; xếp chồng một cột rộng hết vùng nội dung, cách nhau ≥ 12px (không chia đôi); in số điện thoại thành chữ bôi chọn được ngay dưới nút làm phương án khi `tel:` không mở; thử `tel:` và API tương ứng của zmp-sdk trên cả iOS và Android trước khi chốt.

- **[high]** Lỗi ảnh trên lớp phủ trượt tương phản và quá chật. "Chưa tải lên được" và bộ đếm trên lớp phủ 70% đạt 3.19 và 2.97 khi ảnh nền tối (cảnh ban đêm, ảnh chụp ngược sáng). Ô ảnh vuông phải chứa câu lỗi cộng hai nút chữ 44px "Thử lại", "Bỏ ảnh": không vừa ở lưới 3 cột, tràn ở cỡ chữ lớn (`DESIGN.md` § Ô ảnh; WCAG 1.4.3, 2.5.8, 1.4.10). *Fix:* ở trạng thái lỗi, lớp phủ đặc `surface-base` 100% (không trong suốt) cho chữ lỗi; hoặc chuyển tile lỗi thành dòng rộng hết bề ngang dưới lưới ảnh có thumbnail nhỏ, câu lỗi và hai nút bên dưới. Giữ tối thiểu hai cột ảnh ở 320px.

- **[medium]** Thông báo trạng thái động chưa phủ đủ (4.1.3). Danh sách vùng `aria-live` đã nêu thiếu: bộ đếm ảnh "3/5", dòng lý do thay đổi phía trên nút Tiếp, "Đang lấy vị trí...", nguồn vị trí đổi thành "Ghim tay", "Bản đồ chưa tải được", mất mạng và "đã giữ làm bản nháp", `Snackbar`, ô được bỏ. Chỉ nêu "lịch sự" (polite), trong khi lỗi chặn nên là `role="alert"`. Chưa rõ `Snackbar` của zmp-ui có role. Khi thân B4 bị thay bằng thông báo mất mạng, tiêu điểm có thể lạc (`EXPERIENCE.md` § Accessibility Floor Thông báo động). *Fix:* lập bảng sự kiện → mức live: lỗi chặn, mất mạng và gửi thất bại dùng `role="alert"`; thành công, bộ đếm và tải ảnh dùng `role="status"`; chuyển tiêu điểm vào tiêu đề của `inline-message` khi nó thay thân màn; xác nhận bằng TalkBack/VoiceOver (Open Question 13).

- **[medium]** Nút chính "khóa" khi chưa đủ điều kiện. Nếu dùng thuộc tính `disabled`, nút rời khỏi thứ tự tiêu điểm: người đọc màn hình không biết có nút Tiếp và vì sao khóa; chữ khóa đạt 4.44. Dòng lý do không gắn với nút (`DESIGN.md` § Nút chính; `EXPERIENCE.md` § Component Patterns; WCAG 4.1.2, 3.3.1, 1.4.3). *Fix:* dùng `aria-disabled="true"` giữ trong thứ tự tiêu điểm, gắn dòng lý do bằng `aria-describedby`, bấm khi khóa thì đọc lý do và đưa tiêu điểm tới phần còn thiếu; chữ khóa đổi sang `ink` hoặc nền khóa nhạt hơn để ≥ 4.5.

- **[medium]** Tiêu điểm có thể bị chân cố định che (2.4.11). Chân wizard, dải mờ dần và thanh tab dưới là lớp cố định; ô mô tả, dòng Loại cuối danh sách và bất kỳ liên kết nào cuộn sát đáy có thể nằm dưới chân (`EXPERIENCE.md` § Accessibility Floor, § Layout & Spacing). *Fix:* đặt `scroll-padding-bottom` bằng chiều cao chân + 16px cho vùng cuộn, `scrollIntoView({block:'center'})` khi tiêu điểm nhận, đo chiều cao chân động (cỡ chữ lớn).

- **[medium]** Ảnh trước/sau, ô ảnh và `ImageViewer` thiếu mô tả và phương án không vuốt. Không có văn bản thay thế cho ảnh; nhãn "Trước"/"Sau" trong ảnh trùng chú thích bên dưới. `ImageViewer` vuốt ngang, mâu thuẫn "không vuốt" (`EXPERIENCE.md` § Khác; WCAG 1.1.1, 1.3.1, 2.5.1). *Fix:* gộp thành một nhóm `role="group"` tên "Hiện trường trước và sau xử lý"; mỗi ảnh có `alt` = chú thích hiển thị ("Ảnh lúc gửi", "Ảnh sau xử lý"), thêm ngày giờ nếu có; nhãn Trước/Sau trong ảnh đặt `aria-hidden`; ô ảnh nhập "Ảnh 2 trên 5"; `ImageViewer` có nút "Ảnh trước"/"Ảnh sau" và bộ đếm "1/2".

- **[medium]** Thuật ngữ và chữ khó với người lớn tuổi (3.1.3 AAA, mục tiêu rõ ràng của dịch vụ công). Dòng "Nguồn: GPS / Ảnh / Ghim tay" khó hiểu ("Ảnh" là nguồn gì?). "Ngoài thẩm quyền" chỉ kèm ghi chú cán bộ nếu có. "Ranh giới" trong câu lỗi. Nội dung đồng ý dài, nhiều mệnh đề pháp lý (`EXPERIENCE.md` § Voice and Tone, § Quyền riêng tư). *Fix:* đổi nhãn thành "Vị trí lấy từ: định vị điện thoại / vị trí trong ảnh / bạn chấm trên bản đồ" (giữ không xưng hô: "chấm trên bản đồ"); Ngoài thẩm quyền thêm câu cố định "Việc này thuộc cấp thành phố, phường không xử lý được. Gọi 1022 để được hướng dẫn."; đồng ý có đoạn tóm tắt 3 dòng ở đầu, chi tiết gập mở, mỗi mục một câu; "ranh giới" đổi "trong phường Hòa Xuân".

- **[medium]** Khối nguy hại và nhãn trong danh sách thiếu độ nổi bật. Nền `warning-surface` chỉ 1.04:1 so với nền trang; chỉ còn viền trái 3px và tiêu đề màu nâu gần `ink`; spec chỉ định icon cảnh báo cho khối lưu ý B1 nhưng không cho khối nguy hại và nhãn nguy hại ở danh sách (`DESIGN.md` § safety-note-hazard; WCAG 1.3.3, 1.4.1). Quyết định không dùng chữ in hoa và còi báo động là hợp lý, nhưng cần một dấu hiệu hình dạng. *Fix:* thêm icon cảnh báo 24px nét mảnh ở đầu khối và nhãn danh sách; viền khối 1px `warning` bao quanh (không chỉ viền trái); đặt khối ngay dưới đầu trang (đã có) kèm `role="region"` và nhãn đọc "Cảnh báo chất thải nguy hại".

- **[medium]** Ngữ nghĩa của mục chọn Lĩnh vực/Loại chưa nêu. Dòng Lĩnh vực là nút mở rộng, danh sách Loại là nhóm radio; chưa chỉ định `aria-expanded`, `role="radiogroup"` có nhãn, `aria-checked`, ngữ cảnh "Đổ rác, xà bần trái phép, thuộc Rác thải và vệ sinh môi trường" (`EXPERIENCE.md` Component Patterns; WCAG 4.1.2, 1.3.1). *Fix:* ghi vào spine: dòng Lĩnh vực là `button aria-expanded`; Loại trong `radiogroup` có nhãn là tên Lĩnh vực; khi mở Lĩnh vực mới, thông báo "Đã đóng X, mở Y".

- **[medium]** Hết hạn ảnh và bản nháp làm người dùng chậm phải nhập lại (2.2.1, 3.3.7). `UPLOAD_EXPIRED` đưa về B2 chọn lại ảnh mà không nêu thời hạn `uploadId`; bản nháp mất ảnh chưa tải; người đứng ngoài trời chụp rồi đứng chờ mạng dễ gặp (`EXPERIENCE.md` § Offline và bản nháp; `ARCHITECTURE-SPINE.md` AD-14). *Fix:* ghi thời hạn `uploadId` vào spine và hiển thị "Ảnh còn giữ đến HH:mm" khi gần hết hạn; khi hết hạn, giữ thumbnail cục bộ để chọn lại một chạm; không xóa mô tả, vị trí, Loại; thông báo hết hạn qua `role="alert"`.

- **[medium]** Ghim và ranh giới có thể mờ trên nền bản đồ. Ghim `accent` không viền, nét đứt `ink` 2px đè lên tile Google/Leaflet chưa chọn; trên nền xanh lá hoặc cam của tile có thể dưới 3:1 (`DESIGN.md` § Bản đồ và ghim; WCAG 1.4.11). *Fix:* ghim có viền ngoài trắng 2px và bóng viền tối (halo); nét ranh giới có lớp lót trắng 4px dưới nét `ink` 2px; kiểm ≥3:1 trên cả hai nguồn tile.

- **[low]** Mặc định zmp-ui lọt qua spine. Placeholder (xám thường gặp 2.61:1), nút Modal/Snackbar mặc định xanh `#0068FF` (4.75:1 trên trắng, đạt nhưng trái "không xanh Zalo"), vòng quay `Spinner`, `BottomNavigation` (`DESIGN.md` § Elevation, Components). *Fix:* ghi token ghi đè cho placeholder (`ink-secondary`), nút Modal (`accent`), Snackbar; kiểm lại từng component trên thiết bị.

- **[low]** Trạng thái dùng chung màu: "Đã gửi" và "Ngoài thẩm quyền" cùng `#6B5C4C`; icon của ba trạng thái chưa vẽ. Phân biệt chỉ bằng chữ (đạt 1.4.1) nhưng khi quét nhanh dễ nhầm (`DESIGN.md` § Chip trạng thái). *Fix:* vẽ icon riêng cho cả sáu trạng thái trước khi dựng; icon Ngoài thẩm quyền khác Đã gửi.

- **[low]** Câu lỗi ngoài ranh giới dùng "Kéo ghim vào trong ranh giới" trong khi phương án chính cho 2.5.7 là chạm. *Fix:* "Chạm vào bản đồ trong phường Hòa Xuân để chuyển ghim." Giữ `message` server khi có.

- **[low]** "Bỏ ảnh" không có hoàn tác. Hành động rẻ, nhưng người run tay dễ chạm nhầm nút 44px ở góc ô. *Fix:* "Đã bỏ ảnh 2. Hoàn tác" qua `Snackbar` 5 giây; hoặc đặt nút ở dòng riêng dưới ô ảnh khi cỡ chữ lớn.

## Ngoài phạm vi kiểm được (cần thử trên máy thật)

- VoiceOver (iPhone) và TalkBack (Android) trong webview Zalo: thứ tự đọc, `aria-live`, vai trò của component zmp-ui (`BottomNavigation`, `Sheet`, `Modal`, `Snackbar`, `Input`), tiêu điểm khi đổi màn của zmp-ui (có đưa tiêu điểm vào tiêu đề không).
- Cỡ chữ hệ thống lớn nhất, "Cỡ chữ lớn hơn" của Android, Dynamic Type của iOS: webview Zalo có truyền xuống không, chữ px co giãn ra sao, chân wizard và nhãn tab có tràn không.
- Bàn phím ảo che ô mô tả và chân cố định; vùng an toàn đáy trên Android có gesture bar; nút Back phần cứng của Android so với hộp "Bỏ phản ánh đang soạn?".
- Bản đồ Google Maps JS hoặc Leaflet trong webview (S6): cử chỉ chụm hai ngón so với cuộn trang, độ chính xác GPS ngoài trời, ghim trên nền tile thật, tương phản ngoài nắng gắt (độ sáng màn hình, độ chói).
- `tel:` và hộp thoại gọi trên iOS và Android trong webview Zalo; hành vi của xin quyền `getPhoneNumber`, `getLocation` (token 2 phút) với người dùng chậm.
- Ảnh chụp thật: độ đọc của nhãn Trước/Sau và chữ lỗi trên ảnh tối, ngược sáng.
- Giảm chuyển động (Reduce Motion / Remove animations) có được webview truyền cho `prefers-reduced-motion` không.
- Thử nghiệm dùng thử với 5-8 người dân từ 55 tuổi: đọc hiểu câu chữ đồng ý, "Ngoài thẩm quyền", nhãn nguồn vị trí; thời gian hoàn thành Đăng ký lần đầu so với giới hạn 2 phút của token.
