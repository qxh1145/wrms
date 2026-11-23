# Validation Report — WRMS (Zalo Mini App cho Người dân)

- **DESIGN.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/DESIGN.md`
- **EXPERIENCE.md:** `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md`
- **Run at:** 2026-11-23

## Overall verdict
Cặp spine chắc tay và dùng được làm hợp đồng cho story-dev: mọi token màu có hex, mọi tham chiếu {path} đều giải được, mọi nguồn trong frontmatter tồn tại, tên UJ khớp nguyên văn PRD, và các số tương phản đã tính lại đều khớp. Không có finding critical hay high ở rubric. Rủi ro chính nằm ở (a) phạm vi màu nhấn rộng hơn memlog mà chưa có mục override, (b) vài khối có hành vi nhưng không có hàng component (chân wizard, khối đồng ý/Đăng ký lần đầu, Modal/Snackbar, ô ảnh dạng lưới), và (c) hai trạng thái thiếu (đăng nhập ngầm đang chạy, từ chối quyền ảnh). Phạm vi chỉ Mini App được ghi rõ ở đầu cả hai file.

Lens Accessibility làm đổi bức tranh: 1 critical và 6 high. Spine đủ làm hợp đồng cho dev, nhưng chưa sẵn sàng cho người dân thật. Lưu ý nguy hại có thể không tới mắt người chụp ảnh đúng lúc; cỡ chữ hệ thống và reflow 320px/200% chưa có cơ chế bảo đảm; người đọc màn hình hoặc không dùng được bản đồ có thể kẹt ở B3; token số điện thoại 2 phút làm người chậm phải làm lại; nút gọi khẩn chưa rõ chức năng; lỗi ảnh trượt tương phản. Nên xử lý nhóm critical/high trước khi dựng Figma. Sau gộp trùng: 48 finding (1 critical, 6 high, 19 medium, 22 low).

## Category verdicts
- Flow coverage — strong
- Token completeness — adequate
- Component coverage — adequate
- State coverage — adequate
- Visual reference coverage — adequate
- Bloat & overspecification — adequate
- Inheritance discipline — adequate
- Shape fit — strong
- Accessibility (lens thêm) — 1 critical, 6 high, 9 medium, 4 low

## Findings by severity

### Critical (1)
**[Accessibility]** — Lưu ý an toàn nguy hại có thể không được thấy trước khi chụp (§ EXPERIENCE § An toàn chất thải nguy hại, § Component Patterns Mục chọn; WCAG 1.3.1, 4.1.3, 3.3.2)
Ở B1 khối "hiện ngay dưới danh sách" khi chọn Loại; với 5 Lĩnh vực và một đang mở, danh sách dài hơn một màn, khối có thể nằm ngoài màn hình và người đọc màn hình không được thông báo khi khối chèn vào. Chân cố định cho bấm Tiếp mà không cuộn tới khối. Khối cũng biến mất ở B2, đúng bước mở camera.
Fix: Đặt khối ngay dưới dòng Loại đang chọn và cuộn vào vùng nhìn; báo qua vùng live role="status" kèm tiêu đề; lặp dòng nhắc rút gọn ở B2 phía trên ô Thêm ảnh khi Loại thuộc Lĩnh vực thí điểm ("Không chạm, chụp từ xa, không tự thu dọn."); không đổi quy tắc không chặn đi tiếp.


### High (6)
**[Accessibility]** — Cỡ chữ hệ thống chưa có cơ chế thực thi (§ DESIGN § Typography; Open Questions 6, 13; WCAG 1.4.4)
Token là px cố định, chồng font -apple-system không tự bật Dynamic Type trong webview; Android WebView co theo textZoom của Zalo chứ không nhất thiết theo hệ thống. NFR-7 và "không cắt chữ" khó đạt.
Fix: Đổi token sang rem (gốc 16px) và dùng font: -apple-system-body làm gốc trên iOS; kiểm Android bằng cỡ chữ lớn nhất; nếu Zalo khóa cỡ chữ, thêm nút "Cỡ chữ lớn" trong Hồ sơ nhân gốc 1.0 / 1.25 / 1.5 (lưu nativeStorage).

**[Accessibility]** — Reflow 320px và 200% chưa đảm bảo (§ DESIGN § Components before-after, § Layout; EXPERIENCE § Accessibility Floor, Open Question 17; WCAG 1.4.10)
Cặp ảnh trước/sau "luôn cạnh nhau": ở 320px mỗi ảnh ~131px, ở 200% còn ~56px, nhãn đè ảnh. Chân wizard cố định (~130-150px) cộng thanh đầu 56px và tiến độ có thể chiếm hết khung nhìn ở 200% hoặc khi bàn phím mở. Chiều rộng tối thiểu chưa chốt.
Fix: Chốt tối thiểu 320px; cặp ảnh xếp chồng một cột khi dưới ~360px hoặc cỡ chữ ≥125%, thứ tự Trước rồi Sau; chân wizard chuyển position: static khi khung thấp, cỡ chữ lớn hoặc bàn phím mở, hoặc giới hạn chiều cao ≤ 25% khung nhìn.

**[Accessibility]** — Bước Vị trí có thể chặn hoàn toàn người không dùng được bản đồ trực quan (§ EXPERIENCE § Ghim kéo được; WCAG 2.5.1, 2.5.7, 1.1.1, 2.1.1)
Tiếp khóa tới khi có ghim; không có GPS và EXIF thì chỉ còn chạm bản đồ. Người đọc màn hình hoặc run tay không đặt ghim chính xác được; không có nút chỉnh ghim hay phóng to thu nhỏ; xác nhận chỉ có "Nguồn: GPS" không có độ chính xác. Chạm bản đồ đã thay cho kéo (đạt 2.5.7) nhưng câu lỗi ngoài ranh giới lại bảo "Kéo ghim".
Fix: Thêm nhóm nút "Dịch ghim" (bước 10 m) và nút +/−; sau mỗi lần đặt ghim báo qua vùng live "Ghim ở trong phường Hòa Xuân. Nguồn: GPS, sai số khoảng 15 m"; khi GPS bị từ chối, B3 cho chọn Khu vực (Hòa Xuân / Hòa Châu / Hòa Phước) làm vị trí thô (cần xác nhận với PRD FR-7, là quyết định nghiệp vụ).

**[Accessibility]** — Token getPhoneNumber hết hạn sau 2 phút và nằm trước bước đồng ý (§ EXPERIENCE § 1a, § State Patterns Đăng ký lần đầu, Open Question 8b; source-digest 6.1; WCAG 2.2.1, 3.3.7)
Nếu backend đổi token lúc bấm "Tiếp tục" ở cuối cổng (sau khi đọc nội dung đồng ý dài và gõ họ tên), người đọc chậm hoặc lớn tuổi gặp lỗi hết hạn và phải xin quyền lại. Bảng lỗi không có câu riêng cho token hết hạn.
Fix: Gọi backend đổi token ngay khi Zalo trả về, lưu số phía server hoặc nativeStorage. Nếu không được: câu riêng "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục.", giữ nguyên đồng ý và họ tên đã nhập.

**[Accessibility]** — Nút gọi khẩn cần rõ hơn và khó bấm nhầm hơn (§ DESIGN § Nút gọi điện; EXPERIENCE Component Patterns, Open Question 12; WCAG 2.5.8, 3.3.2, 1.3.1)
Nhãn nhìn thấy chỉ là "Gọi 115", "Gọi 114"; chức năng chỉ có ở nhãn đọc màn hình. Hai nút cạnh nhau, khoảng cách không định, ~132px mỗi nút ở 320px. tel: trong webview Zalo chưa kiểm, nếu hỏng không có phương án.
Fix: Nhãn gồm chức năng ("Gọi 115 · Cấp cứu", "Gọi 114 · Cứu nạn, cứu hộ", "Gọi 1022 · Tổng đài thành phố"); xếp chồng một cột, cách ≥ 12px; in số thành chữ chọn được dưới nút làm phương án khi tel: không mở; thử tel: và API zmp-sdk trên iOS và Android trước khi chốt.

**[Accessibility]** — Lỗi ảnh trên lớp phủ trượt tương phản và quá chật (§ DESIGN § Ô ảnh; WCAG 1.4.3, 2.5.8, 1.4.10)
"Chưa tải lên được" và bộ đếm trên lớp phủ 70% đạt 3.19 và 2.97 khi ảnh nền tối. Ô ảnh vuông phải chứa câu lỗi cộng hai nút chữ 44px: không vừa ở lưới 3 cột, tràn ở cỡ chữ lớn. (Gộp finding Token completeness #2 và Component coverage photo-tile của rubric.)
Fix: Ở trạng thái lỗi, lớp phủ đặc surface-base 100% cho chữ lỗi; hoặc chuyển tile lỗi thành dòng rộng hết bề ngang dưới lưới, có thumbnail nhỏ, câu lỗi và hai nút. Giữ tối thiểu hai cột ảnh ở 320px.


### Medium (19)
**[Accessibility]** — Thông báo trạng thái động chưa phủ đủ (§ EXPERIENCE § Accessibility Floor Thông báo động; WCAG 4.1.3)
Thiếu vùng aria-live cho: bộ đếm ảnh "3/5", dòng lý do phía trên nút Tiếp, "Đang lấy vị trí...", nguồn vị trí đổi, "Bản đồ chưa tải được", mất mạng và "đã giữ làm bản nháp", Snackbar, ô được bỏ. Chỉ nêu polite trong khi lỗi chặn nên là role="alert". Snackbar zmp-ui chưa rõ role. Khi thân B4 bị thay bằng thông báo mất mạng, tiêu điểm có thể lạc.
Fix: Lập bảng sự kiện → mức live: lỗi chặn, mất mạng, gửi thất bại dùng role="alert"; thành công, bộ đếm, tải ảnh dùng role="status"; chuyển tiêu điểm vào tiêu đề inline-message khi nó thay thân màn; xác nhận bằng TalkBack/VoiceOver (Open Question 13).

**[Accessibility]** — Nút chính "khóa" mất khỏi thứ tự tiêu điểm (§ DESIGN § Nút chính; EXPERIENCE § Component Patterns; WCAG 4.1.2, 3.3.1, 1.4.3)
Nếu dùng thuộc tính disabled, người đọc màn hình không biết có nút Tiếp và vì sao khóa; chữ khóa chỉ 4.44. Dòng lý do không gắn với nút.
Fix: Dùng aria-disabled="true", gắn lý do bằng aria-describedby, bấm khi khóa thì đọc lý do và đưa tiêu điểm tới phần thiếu; đổi chữ khóa sang ink hoặc nền khóa nhạt hơn để ≥ 4.5.

**[Accessibility]** — Tiêu điểm có thể bị chân cố định che (§ EXPERIENCE § Accessibility Floor, § Layout & Spacing; WCAG 2.4.11)
Chân wizard, dải mờ và thanh tab dưới là lớp cố định; ô mô tả, dòng Loại cuối danh sách và liên kết cuộn sát đáy có thể nằm dưới chân.
Fix: scroll-padding-bottom bằng chiều cao chân + 16px; scrollIntoView({block:'center'}) khi nhận tiêu điểm; đo chiều cao chân động.

**[Accessibility]** — Ảnh trước/sau, ô ảnh và ImageViewer thiếu mô tả và phương án không vuốt (§ EXPERIENCE § Khác; WCAG 1.1.1, 1.3.1, 2.5.1)
Không có văn bản thay thế; nhãn "Trước"/"Sau" trong ảnh trùng chú thích. ImageViewer vuốt ngang, mâu thuẫn "không vuốt".
Fix: Gộp role="group" "Hiện trường trước và sau xử lý"; alt = chú thích hiển thị, thêm ngày giờ nếu có; nhãn trong ảnh aria-hidden; ô ảnh "Ảnh 2 trên 5"; ImageViewer có nút "Ảnh trước"/"Ảnh sau" và bộ đếm.

**[Accessibility]** — Thuật ngữ và chữ khó với người lớn tuổi (§ EXPERIENCE § Voice and Tone, § Quyền riêng tư; WCAG 3.1.3)
"Nguồn: GPS / Ảnh / Ghim tay" khó hiểu; "Ngoài thẩm quyền" chỉ kèm ghi chú nếu có; "Ranh giới" trong câu lỗi; nội dung đồng ý dài, nhiều mệnh đề pháp lý.
Fix: Đổi nhãn thành "Vị trí lấy từ: định vị điện thoại / vị trí trong ảnh / chấm trên bản đồ"; Ngoài thẩm quyền thêm câu cố định "Việc này thuộc cấp thành phố, phường không xử lý được. Gọi 1022 để được hướng dẫn."; đồng ý có tóm tắt 3 dòng, chi tiết gập mở; "ranh giới" đổi "trong phường Hòa Xuân".

**[Accessibility]** — Khối nguy hại và nhãn danh sách thiếu độ nổi bật (§ DESIGN § safety-note-hazard; WCAG 1.3.3, 1.4.1)
warning-surface chỉ 1.04:1 so với nền; còn viền trái 3px và tiêu đề nâu gần ink; spec chỉ định icon cảnh báo cho khối lưu ý B1 nhưng không cho khối nguy hại và nhãn danh sách. Không in hoa, không còi là hợp lý nhưng cần dấu hiệu hình dạng.
Fix: Icon cảnh báo 24px nét mảnh ở đầu khối và nhãn danh sách; viền 1px warning bao quanh; role="region" nhãn đọc "Cảnh báo chất thải nguy hại".

**[Accessibility]** — Ngữ nghĩa mục chọn Lĩnh vực/Loại chưa nêu (§ EXPERIENCE § Component Patterns; WCAG 4.1.2, 1.3.1)
Chưa chỉ định aria-expanded, role="radiogroup" có nhãn, aria-checked, ngữ cảnh "Đổ rác, xà bần trái phép, thuộc Rác thải và vệ sinh môi trường".
Fix: Ghi vào spine: Lĩnh vực là button aria-expanded; Loại trong radiogroup có nhãn là tên Lĩnh vực; khi mở Lĩnh vực mới thông báo "Đã đóng X, mở Y".

**[Accessibility]** — Hết hạn ảnh và bản nháp làm người dùng chậm phải nhập lại (§ EXPERIENCE § Offline và bản nháp; ARCHITECTURE-SPINE AD-14; WCAG 2.2.1, 3.3.7)
UPLOAD_EXPIRED đưa về B2 chọn lại ảnh mà không nêu thời hạn uploadId; bản nháp mất ảnh chưa tải; người đứng ngoài trời chờ mạng dễ gặp.
Fix: Ghi thời hạn uploadId vào spine, hiển thị "Ảnh còn giữ đến HH:mm" khi gần hết hạn; khi hết hạn giữ thumbnail cục bộ chọn lại một chạm, không xóa mô tả/vị trí/Loại; báo qua role="alert".

**[Accessibility]** — Ghim và ranh giới có thể mờ trên nền bản đồ (§ DESIGN § Bản đồ và ghim; WCAG 1.4.11)
Ghim accent không viền, nét đứt ink 2px đè lên tile Google/Leaflet; trên nền xanh lá hoặc cam có thể dưới 3:1. (Gộp phần ghim của Token completeness #2 trong rubric.)
Fix: Ghim có viền ngoài trắng 2px và halo tối; nét ranh giới có lớp lót trắng 4px dưới nét ink 2px; kiểm ≥3:1 trên cả hai nguồn tile.

**[Token completeness]** — Token display mồ côi, tiêu đề Trang chủ chưa chốt (§ DESIGN Open Question 5; EXPERIENCE § IA, Voice and Tone)
typography.display (30px) dành cho tiêu đề lớn Trang chủ nhưng nội dung chưa chốt và EXPERIENCE không nêu. Màn đầu tiên thiếu một thành phần.
Fix: Chốt câu tiêu đề trung tính (ví dụ "WRMS · Phường Hòa Xuân") hoặc bỏ token display.

**[Component coverage]** — Chân wizard chưa có hàng component (§ DESIGN § Layout & Spacing; EXPERIENCE § Interaction Primitives)
Thành phần trung tâm (Tiếp/Gửi, dòng thiếu điều kiện, vùng an toàn, dải mờ) chỉ có trong prose, không có hàng ở cả hai file.
Fix: Thêm wizard-footer.

**[Component coverage]** — Đăng ký lần đầu / khối đồng ý không có hàng component và bố cục mơ hồ (§ EXPERIENCE § Component Patterns Nút chính; § Key Flows 1a; § Quyền riêng tư)
Cổng FR-8 (bắt buộc xét duyệt Zalo). "Phần 1/2/3" trong một màn nhưng không nói cuộn một trang hay hiện lần lượt. Ít nhất ba hành động trong khi quy tắc là tối đa một nút chính; kiểu nút của hai hành động đầu chưa gán.
Fix: Thêm consent-block và bảng phân vai nút cho màn này.

**[Component coverage]** — Component có hành vi nhưng không có hình (§ EXPERIENCE § Interaction Primitives, Component Patterns, State Patterns)
zmp-ui Modal (hộp "Bỏ phản ánh đang soạn?", nút phá hủy), Snackbar, ImageViewer, skeleton không có hàng DESIGN.
Fix: Thêm hàng DESIGN cho modal, snackbar, skeleton.

**[Component coverage]** — Khối không có hàng component ở cả hai file (§ EXPERIENCE § State Patterns B4, Chi tiết theo trạng thái)
Mục tóm tắt B4 (bốn mục chạm để về bước), khối "Cán bộ cần thêm thông tin", dòng "Đã trả lời", nhãn nguy hại ở danh sách.
Fix: Ghi rõ dựng bằng list-row / inline-message / safety-note-hazard nào, hoặc thêm hàng.

**[State coverage]** — Thiếu trạng thái cold-load khi đăng nhập ngầm đang chạy (§ EXPERIENCE § State Patterns "Mọi màn")
Chỉ có trường hợp thất bại; webview Zalo có thể mất vài giây trước khi có Trang chủ.
Fix: Nêu màn chờ (khung Trang chủ hay màn trống) và ngưỡng chuyển sang lỗi.

**[State coverage]** — Thiếu permission-denied cho quyền ảnh/camera (chooseImage) (§ EXPERIENCE § Giải thích xin quyền; addendum.md)
Chỉ có điện thoại và vị trí. Quyền này cũng bị Zalo xét duyệt.
Fix: Thêm hàng quyền ảnh (lời giải thích, hành vi khi từ chối, cách vào lại).

**[Visual reference coverage]** — Link hình chỉ ở khối đầu file, mô tả quá chung (§ EXPERIENCE § IA, Key Flows, State Patterns; DESIGN § Components)
IA không link sơ đồ IA; Key Flows và State Patterns không link wireframe; mô tả không nói khung nào minh họa trạng thái nào.
Fix: Link tại § IA, § Key Flows, § State Patterns kèm tên khung.

**[Visual reference coverage]** — Chỉ có ba màn mock (hướng B) cho 12 màn và ~20 component (§ DESIGN Open Question 4)
9+ component chưa có hình, hình của chúng là [ASSUMPTION]. Đây là nguồn cho bước dựng Figma.
Fix: Chốt key-screen mock cho Đăng ký lần đầu, B2, B3, Chi tiết các trạng thái trước khi dựng Figma.

**[Inheritance discipline]** — Màu nhấn lệch memlog, chưa có mục (override) (§ DESIGN § Colors, § Do's and Don'ts, Open Question 2; .memlog.md)
Memlog: cam đất #B4481F "chỉ ở nút chính và liên kết". Spine dùng thêm cho tab, radio, tiến độ, sao, huy hiệu, chấm chưa đọc, ghim, tên Lĩnh vực, viền ô nhập, viền khối an toàn, vòng tiêu điểm. Công khai nhưng: (1) memlog không có override; (2) câu "chỉ báo điều khiển đang chọn hoặc lời nhắc an toàn" chưa đúng với huy hiệu, chấm, ghim, sao; (3) Do's nói hẹp hơn và bỏ lời nhắc an toàn.
Fix: Người dùng duyệt rồi ghi (override) vào memlog; đồng bộ câu chữ Colors, Do's, Open Question 2.


### Low (22)
**[Accessibility]** — Mặc định zmp-ui lọt qua spine (§ DESIGN § Elevation, Components)
Placeholder (xám thường gặp 2.61:1), nút Modal/Snackbar mặc định xanh #0068FF (4.75:1, đạt nhưng trái "không xanh Zalo"), Spinner, BottomNavigation.
Fix: Ghi token ghi đè cho placeholder (ink-secondary), nút Modal (accent), Snackbar; kiểm từng component trên thiết bị.

**[Accessibility]** — Trạng thái dùng chung màu; icon ba trạng thái chưa vẽ (§ DESIGN § Chip trạng thái)
"Đã gửi" và "Ngoài thẩm quyền" cùng #6B5C4C; phân biệt chỉ bằng chữ (đạt 1.4.1) nhưng quét nhanh dễ nhầm. (Gộp finding Chip icon của rubric.)
Fix: Vẽ icon riêng cho cả sáu trạng thái trước khi dựng; icon Ngoài thẩm quyền khác Đã gửi.

**[Accessibility]** — Câu lỗi ngoài ranh giới dùng "Kéo ghim" trong khi phương án chính là chạm (§ EXPERIENCE § Voice and Tone (lỗi ngoài ranh giới); WCAG 2.5.7)
Phương án chính cho 2.5.7 là chạm.
Fix: "Chạm vào bản đồ trong phường Hòa Xuân để chuyển ghim." Giữ message server khi có.

**[Accessibility]** — "Bỏ ảnh" không có hoàn tác (§ EXPERIENCE § Component Patterns Ô ảnh)
Người run tay dễ chạm nhầm nút 44px ở góc ô.
Fix: Snackbar "Đã bỏ ảnh 2. Hoàn tác" 5 giây; hoặc nút ở dòng riêng dưới ô ảnh khi cỡ chữ lớn.

**[Flow coverage]** — Hồ sơ và nhánh Không được tiếp nhận không có beat riêng (§ § Key Flows 1d; § State Patterns Hồ sơ)
Sửa họ tên, đổi số điện thoại và nhánh Không được tiếp nhận ở 1d #5 chỉ xuất hiện trong bảng trạng thái.
Fix: Thêm hai dòng nhánh lỗi cho Hồ sơ hoặc ghi rõ "không có hành trình riêng, theo bảng trạng thái".

**[Token completeness]** — Giá trị chưa thành token (§ DESIGN § Components)
Độ đục 20%/70%/92%, vòng tiêu điểm 2px, dải mờ chân wizard, labelBackground, markerCurrentBackground viết bằng chữ tự do thay vì {path}.
Fix: Thêm colors.scrim / opacity.* hoặc ghi nhất quán "theo surface-base ở 92%".

**[Token completeness]** — Thang spacing và giá trị thô không khớp (§ DESIGN § Layout & Spacing; before-after.gap; status-chip-header-completed.padding)
Thang nêu 4/8/12/16/24 nhưng prose và component dùng 3, 5, 10, 14, 18, 28px; spacing.1 đến spacing.5 không được tham chiếu.
Fix: Dùng {spacing.*} hoặc mở rộng thang.

**[Token completeness]** — Bảng tương phản thiếu vài cặp thực dùng (§ DESIGN § Accessibility)
Thiếu status-completed trên surface-base (6.37, đạt), ink-secondary trên surface-selected (5.70), đường nối dòng thời gian line-strong (1.42:1, trang trí).
Fix: Thêm hàng; ghi "trang trí, thông tin nằm ở chữ" cho đường nối.

**[Token completeness]** — Mâu thuẫn nội bộ về chân wizard (§ DESIGN § Layout & Spacing vs § Elevation & Depth)
Layout nói nội dung "không bao giờ nằm dưới nút", Elevation nói "nội dung cuộn dưới chân bị cắt rõ" bằng dải mờ.
Fix: Thống nhất một mô hình: nội dung cuộn trong vùng trên chân, dải mờ chỉ là gợi ý cuộn.

**[Component coverage]** — wizard-progress thiếu tiêu đề B3, B4 (§ DESIGN § Components wizard-progress)
Chỉ có chữ bước 1 và ví dụ B2 trong a11y.
Fix: Một dòng liệt kê bốn tiêu đề bước.

**[State coverage]** — Thiếu trạng thái đang gửi/lỗi mạng cho "Gửi đánh giá"; lỗi tải thêm/hết danh sách (§ EXPERIENCE § Component Patterns Dòng danh sách; nhánh 1c)
Chỉ có ALREADY_EXISTS trong nhánh 1c.
Fix: Thêm các trạng thái còn thiếu.

**[State coverage]** — Chưa nêu nút Back cứng của Android và vuốt quay lại (§ EXPERIENCE § B1, B4)
Đặc biệt ở B1 (hộp "Bỏ phản ánh đang soạn?") và B4 đang gửi (nút quay lại khóa). Memlog ghi chưa quan sát Android.
Fix: Nêu hành vi Back phần cứng cho hai màn này.

**[State coverage]** — Ảnh Chi tiết/cặp trước-sau, bản đồ nhỏ ở B4 tải lỗi; trạng thái pressed (§ EXPERIENCE § State Patterns)
Chưa có trạng thái; trạng thái nhấn của dòng danh sách và nút cũng chưa nêu.
Fix: Thêm hàng trạng thái.

**[Visual reference coverage]** — Mọi file nằm trong .working/ (thư mục tạm) (§ DESIGN, EXPERIENCE (khối đầu))
Link sẽ hỏng khi dọn; spine đã tự ghi "chưa chuyển".
Fix: Chuyển sang wireframes/, mockups/ khi chốt.

**[Visual reference coverage]** — Wireframe "chưa kiểm bằng mắt" nhưng spine không nêu caveat (§ EXPERIENCE (khối đầu); .memlog.md)
Memlog ghi chưa kiểm; spine coi là tham chiếu.
Fix: Thêm một câu caveat.

**[Bloat & overspecification]** — Quy tắc nguy hại lặp ở năm nơi (§ EXPERIENCE § Voice and Tone, Component Patterns, State Patterns, An toàn chất thải nguy hại, UJ-9)
"Người dân chỉ thấy phản ánh của mình" lặp ba nơi. Nguy cơ lệch khi sửa một chỗ.
Fix: Giữ § An toàn làm nơi duy nhất, các nơi khác trỏ tới.

**[Bloat & overspecification]** — § Quyền riêng tư liệt kê lại nội dung đồng ý theo PRD §8.1 (§ EXPERIENCE § Quyền riêng tư)
Nội dung do server cấp (GET /resident/consent), Mini App không viết cứng.
Fix: Rút còn quy tắc hiển thị.

**[Bloat & overspecification]** — DESIGN lặp giá trị frontmatter, lẫn quy tắc hành vi; Open Questions 26 mục (§ DESIGN § prose; EXPERIENCE § State Patterns; Open Questions)
DESIGN prose lặp chiều cao, bo, đệm và chứa quy tắc hành vi; EXPERIENCE State Patterns chứa chi tiết hình; vài câu hỏi không quyết định gì (DESIGN 8, EXPERIENCE 16, 17).
Fix: Giữ giá trị ở một nơi; gom câu hỏi không chặn.

**[Inheritance discipline]** — Chuỗi "nguyên văn từ PRD" cho FR-6 không phải chuỗi UI (§ EXPERIENCE § Chuỗi nguyên văn từ PRD)
PRD FR-6 (dòng 376) là mô tả; spine chia ba dòng, viết hoa, thêm dấu chấm.
Fix: Chuyển sang bảng [ASSUMPTION] hoặc ghi "diễn đạt lại từ FR-6".

**[Inheritance discipline]** — "Loại" và "Loại phản ánh" dùng lẫn (§ EXPERIENCE ("Chưa chọn Loại", "B1 Loại"); DESIGN; PRD)
Thuật ngữ PRD là "Loại phản ánh".
Fix: Dùng "Loại phản ánh" ở văn bản UI; "Loại" chỉ làm tên màn nếu ghi chú.

**[Inheritance discipline]** — Tên Lĩnh vực trong spine là tên đầy đủ, PRD §4 dùng tên ngắn (§ EXPERIENCE § B1; source-digest §5.2)
Spine nói "lấy từ danh mục" nhưng không nêu ánh xạ.
Fix: Một dòng ghi chú ánh xạ.

**[Shape fit]** — Frontmatter không có trường phạm vi/bề mặt; name: WRMS nghe như hệ thống chung (§ Frontmatter DESIGN.md và EXPERIENCE.md)
Token chỉ cho Mini App (Web sẽ dùng Ant Design 6). Dễ nhầm khi thêm Web, Flutter bằng Update.
Fix: Thêm surface: zalo-mini-app hoặc đổi name.

## Ghi chú gộp trùng
Ba finding của rubric được gộp vào Accessibility và không tính lại: Token completeness (chữ lỗi/ghim trên nền thay đổi) và Component coverage (photo-tile) gộp vào lỗi ảnh (high) và ghim/ranh giới (medium); Component coverage (icon chip) gộp vào icon sáu trạng thái (low).

## Mechanical notes
- Tồn tại: 8/8 sources: có thật; .working/ có đủ 3 file hình và 2 file ghi chú. Không có Mermaid. Tham chiếu {path} không lỗi.
- Đối chiếu memlog nhất quán: nhãn trạng thái, wizard 4 bước, không xưng hô, đồng ý ở cổng Đăng ký lần đầu, B4 chỉ hỏi lại khi đổi phiên bản, tab ẩn ở màn xếp chồng, tổng đài dạng nút gọi, không dark mode, bo 14/12/10/chip, đậm tối đa 600, H1 26, H2 17, lề 24, nhóm 28, không bóng, không họa tiết.
- Lệch memlog: chỉ phạm vi màu nhấn (Inheritance discipline). status-closed, warning, warning-surface, border-input là bổ sung ngoài memlog, đều gắn [ASSUMPTION] và có trong Open Questions.
- Số liệu tương phản tính lại khớp bảng DESIGN (sai số ±0.01).
- Lưu ý: status-submitted, status-closed, ink-secondary cùng hex #6B5C4C; "Đã gửi" và "Ngoài thẩm quyền" chỉ phân biệt bằng chữ và icon (icon chưa vẽ).
- Phạm vi: Web và Flutter ngoài phạm vi có chủ đích, thêm qua Update mode; không tính là lỗ hổng.
- Accessibility, ngoài phạm vi kiểm được (cần thử trên máy thật): VoiceOver/TalkBack trong webview Zalo; cỡ chữ hệ thống lớn nhất; bàn phím ảo và nút Back Android; Google Maps JS/Leaflet trong webview và độ chói ngoài nắng; tel: trên iOS/Android; ảnh chụp thật tối/ngược sáng; Reduce Motion; thử với 5-8 người dân từ 55 tuổi.

## Reviewer files
- `review-rubric.md`
- `review-accessibility.md`
