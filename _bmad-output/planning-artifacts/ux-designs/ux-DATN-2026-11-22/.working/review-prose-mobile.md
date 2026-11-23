# Review prose — phần Mobile của DESIGN.md và EXPERIENCE.md

Lens `prose` của `bmad-review`, chạy sau lens `structure` (`review-structure-mobile.md`) trên cùng phạm vi. Sửa nằm trong đoạn đã MERGE hay CONDENSE thì gắn vào vị trí còn lại. Mã dòng (DP-n, EP-n) dùng ở `reconcile-polish-mobile.md`.

**Giọng được giữ.** Câu khai báo ngắn, không xưng hô, không cảm thán, không emoji. Chuỗi token viết liền (`{typography.meta}` `{colors.ink}`). Con trỏ dạng "X: Mục, Tiểu mục" không động từ. Mở mục bằng "Giống `x`:". Nguồn trong ngoặc (memlog, C-n, Story). Thuật ngữ PRD viết hoa. `[ASSUMPTION]` kèm số Sổ giả định. Không đụng bước đánh số của Key Flows, bảng Copy Deck và đoạn bị CUT.

## DESIGN.md

| Mã | Original Text | Revised Text | Changes |
| --- | --- | --- | --- |
| DP-1 | M3 là bộ khung: màu, chữ và bo góc đặt bằng token của spine qua `ThemeData` để màn nhìn như Mini App, và spine chỉ nêu phần khác mặc định M3 (§ Components, Mobile — Material 3 theme). | M3 là bộ khung. Màu, chữ và bo góc đặt bằng token của spine qua `ThemeData` để màn nhìn như Mini App. Spine chỉ nêu phần khác mặc định M3 (§ Components, Mobile — Material 3 theme). | Tách ba ý |
| DP-2 | và nút báo nguy hại viền đỏ luôn hiện ở Chi tiết Nhiệm vụ khi trạng thái cho phép. | và nút báo nguy hại viền đỏ hiện ở Chi tiết Nhiệm vụ mỗi khi trạng thái cho phép. | "luôn … khi" tự mâu thuẫn |
| DP-3 | (WCAG 2.x; các cặp ở hai bảng trên vẫn áp) | (WCAG 2.x; các cặp ở bảng tương phản chung và bảng của Web vẫn áp) | "hai bảng trên" không rõ |
| DP-4 | Điều khiển khóa được miễn; spine vẫn giữ như Mini App | Điều khiển khóa được miễn; spine vẫn giữ cặp này như Mini App | Thiếu tân ngữ |
| DP-5 | nhấn giữ hiện tooltip chữ lớn trong 5 giây; mọi chữ khác co giãn tới 200%, kể cả số trên huy hiệu (viên huy hiệu cao theo chữ) (memlog 23/11 `(override)`; MB9 đã giải quyết). | nhấn giữ hiện tooltip chữ lớn trong 5 giây. Mọi chữ khác co giãn tới 200%, kể cả số trên huy hiệu; viên huy hiệu cao theo chữ (memlog 23/11 `(override)`; MB9 đã giải quyết). | Bỏ hai ngoặc liền nhau |
| DP-6 | `mobile-action-bar` về cuối nội dung `[ASSUMPTION]` (A36) | Consider: `mobile-action-bar` chuyển xuống cuối vùng cuộn `[ASSUMPTION]` (A36)? | Rõ thanh thôi cố định |
| DP-7 | `inline-message`, khối Minh chứng chờ gửi và dải đỏ vuông góc. | `inline-message`, khối Minh chứng chờ gửi và dải đỏ có góc vuông, không bo. | "vuông góc" đa nghĩa |
| DP-8 | vai trò bỏ trống tự lấy màu khác (`outline`, `outlineVariant` thành `onSurface`), nên bảng dưới gán mọi vai trò. | vai trò nào bỏ trống thì Flutter tự điền màu khác (ví dụ `outline`, `outlineVariant` thành `onSurface`), nên bảng dưới gán mọi vai trò. | Nêu chủ thể |
| DP-9 | hành vi và điều kiện hiện, ẩn ở `EXPERIENCE.md`, cùng tên component; mục này chỉ giữ hình. | hành vi và điều kiện hiện, ẩn nằm ở `EXPERIENCE.md`, dưới cùng tên component; mục này chỉ giữ hình. | Thiếu động từ |
| DP-10 | (M3 đặt `bodyMedium` 14, và đây là chữ mặc định của `Text`, `SnackBar`, thân `Dialog`) | (M3 đặt `bodyMedium` 14, mà đây là chữ mặc định của `Text`, `SnackBar` và thân `Dialog`) | "mà" nêu lý do |
| DP-11 | Lớp phủ nhấn mặc định (≈ `#BC5A35`, 4.51:1 với chữ `on-accent`) giữ. | Giữ lớp phủ nhấn mặc định (≈ `#BC5A35`, 4.51:1 với chữ `on-accent`). | Động từ lên đầu |
| DP-12 | cao từ `{components.top-bar.minHeight}` (mặc định 64 cố định) và tính theo cỡ chữ (`toolbarHeight`) | `toolbarHeight` tối thiểu `{components.top-bar.minHeight}` và tăng theo cỡ chữ (mặc định M3 cố định 64) | Thuộc tính lên đầu |
| DP-13 | nền `{colors.surface-card}` (mặc định `surfaceContainerLow`, `surfaceContainerHigh`, đã ánh xạ về `surface-card`) | Consider: nền `{colors.surface-card}` (M3 lấy `surfaceContainerLow`, `surfaceContainerHigh`; hai vai trò này đã ánh xạ về `surface-card`, nên không cần đặt riêng)? | Rõ có phải đặt hay không |
| DP-14 | Trợ năng nhìn thấy được: mọi nút có nhãn đọc; | Consider: Trợ năng: mọi nút có nhãn đọc;? | "nhìn thấy được" mâu thuẫn |
| DP-15 | như nút phụ, chữ `{colors.status-rejected}`, như biến thể phá hủy của `modal`; không bao giờ là nút chính. | kiểu nút phụ, chữ `{colors.status-rejected}`, theo biến thể phá hủy của `modal`; không bao giờ là nút chính. | Hai chữ "như" |
| DP-16 | Hình giữ như các mục trên, vùng chạm đổi sang `{spacing.mobile-tap-min}`. | Consider: Hình giữ như mục Mini App cùng tên sau khi nhận theme; chỉ vùng chạm đổi sang `{spacing.mobile-tap-min}`.? | "các mục trên" không rõ |
| DP-17 | Nút nào hiện ở trạng thái nào: `EXPERIENCE.md`, `mobile-action-bar` và State Patterns, Vòng đời Nhiệm vụ trên app. | … và State Patterns (Vòng đời Nhiệm vụ trên app). | Dấu phẩy biến tiêu đề con thành mục thứ ba |
| DP-18 | **ngoài vùng cuộn** (khung `top-bar`, dải, vùng cuộn) | **ngoài vùng cuộn** (thứ tự từ trên xuống: `top-bar`, dải, vùng cuộn) | Nói rõ thứ tự |
| DP-19 | (đỉnh UJ-9 nhánh 1; hình: | Consider: (ĐỈNH UJ-9 nhánh 1; hình:? | Thống nhất thuật ngữ |
| DP-20 | Nhãn theo góc Người nhận, đã chốt (memlog 23/11) | Nhãn theo góc nhìn của Người nhận, đã chốt (memlog 23/11) | "góc" đa nghĩa |
| DP-21 | nên W12 đổi bảng Web thì bảng này đổi theo. | nên khi Open Questions W12 đổi bảng Web thì bảng này đổi theo. | W12 chưa giải nghĩa |
| DP-22 | dòng của thành viên thêm `mobile.row.member` | Consider: dòng Nhiệm vụ mà người dùng là thành viên Nhóm xử lý thêm `mobile.row.member`? | Chủ thể không rõ |
| DP-23 | ở Chờ nghiệm thu là dòng `mobile.hazard.safety` `{typography.body}` `{colors.ink}`. | ở Chờ nghiệm thu, dòng `mobile.hazard.safety` `{typography.body}` `{colors.ink}` thay cho nút. | Rõ dòng thay nút |
| DP-24 | Đã đóng (Story 7.2): bản rút gọn, không ảnh, mô tả, vị trí; | Đã đóng (Story 7.2): bản rút gọn, bỏ ảnh, mô tả và vị trí; | Tránh đọc ngược nghĩa |
| DP-25 | Khác nút chính (nền đặc cam đất) và dải đỏ (nền đặc đỏ) bằng hình: | Phân biệt với nút chính (nền đặc cam đất) và dải đỏ (nền đặc đỏ) bằng hình: | Hai chữ "Khác" hai nghĩa |
| DP-26 | Khác: viền 1px `{colors.status-rejected}` (memlog 23/11) | Khác `button-secondary`: viền 1px `{colors.status-rejected}` (memlog 23/11) | Nêu so với gì |
| DP-27 | thêm nút phá hủy "Bỏ bản nháp" (Nút trên Mobile) | thêm nút phá hủy "Bỏ bản nháp" (Nút trên Mobile, § Components, Mobile — Material 3 theme) | Con trỏ thiếu nơi |
| DP-28 | ở đây chỉ các câu chạm tới hình, cùng cột "Chặn build?" với `EXPERIENCE.md`. | ở đây chỉ ghi các câu chạm tới hình; cột "Chặn build?" khớp với `EXPERIENCE.md`. | Thiếu động từ |
| DP-29 | Mười màn còn lại dựng từ bảng spine theo lựa chọn của chủ dự án. | Mười màn còn lại dựng từ đặc tả chữ của spine theo lựa chọn của chủ dự án. | Đồng bộ với Tham chiếu hình |
| DP-30 | dải đáy chuyển sang cạnh ngắn (A36). | Consider: dải đáy chuyển sang cạnh ngắn `[ASSUMPTION]` (A36).? | Thiếu dấu giả định tại chỗ dùng |

Còn 4 lỗi nhỏ: thiếu đơn vị "Cao 80"; "lượt áp review"; "Chip lọc nhìn cao"; "theo Android, 48dp".

## EXPERIENCE.md

| Mã | Original Text | Revised Text | Changes |
| --- | --- | --- | --- |
| EP-1 | "Sau lần gửi đầu, ảnh và ghi chú khóa, để cùng khóa luôn đi với cùng nội dung"; cùng lỗi ở "rồi gửi lệnh với cùng khóa và cùng nội dung", "giữ ảnh, ghi chú và khóa trên máy", "Người nhận bấm gửi lại với cùng khóa" | "… ảnh và ghi chú không sửa được nữa, để cùng `Idempotency-Key` luôn đi với cùng nội dung"; "… với cùng `Idempotency-Key` và cùng nội dung"; "… và `Idempotency-Key` trên máy"; "… với cùng `Idempotency-Key`" | "khóa" hai nghĩa |
| EP-2 | (Mobile-n là F-n của `.working/flutter-proposal.md`) | (Mobile-n là màn F-n của `.working/flutter-proposal.md`, khác với mâu thuẫn F-n của source-digest-flutter) | Hai không gian tên F-n |
| EP-3 | MB1 đến MB28: Open Questions. | MB1 đến MB28: Open Questions. W-n (W6, W12): Open Questions của phần Web. | W-n chưa giải nghĩa |
| EP-4 | tham chiếu tới phần Mini App ghi §, tới phần Web ghi "phần Web". | tham chiếu tới phần Mini App và tới mục chung đầu tệp (§ Tham chiếu hình) ghi §, tới phần Web ghi "phần Web". | Khớp cách dùng |
| EP-5 | Back ở Mobile-2 bắt buộc hiện `mobile.err.password-required` | Back ở Mobile-2 khi bắt buộc đổi mật khẩu thì hiện `mobile.err.password-required` | Tách điều kiện |
| EP-6 | `status: final` ở frontmatter áp cho cả ba bề mặt; với Mobile, nghĩa là spine đã đủ … chưa phải mọi câu hỏi đã có trả lời. | `status: final` ở frontmatter áp cho cả ba bề mặt. Với Mobile, `final` chỉ có nghĩa là spine đủ để dựng Figma (…), không có nghĩa mọi câu hỏi đã có câu trả lời. | Thiếu chủ ngữ |
| EP-7 | Lúc duyệt, mock khớp spine; chi tiết nhỏ mock vẽ nhưng chưa chốt ghi `[ASSUMPTION]` | Lúc duyệt, mock khớp spine; chi tiết nhỏ mock có vẽ nhưng chưa chốt thì ghi `[ASSUMPTION]` | Thiếu quan hệ điều kiện |
| EP-8 | **Màn đỉnh của Mobile:** Chi tiết Nhiệm vụ lúc … (UJ-3 #7); Chi tiết Nhiệm vụ ngay khi bấm gửi … | **Màn đỉnh của Mobile:** (1) Chi tiết Nhiệm vụ lúc … (UJ-3 #7); (2) Chi tiết Nhiệm vụ ngay khi bấm gửi … | Ranh giới hai màn |
| EP-9 | Thời hạn phiên mobile 30 ngày, để bấm thông báo đẩy không phải đăng nhập lại | Thời hạn phiên mobile 30 ngày, để khi bấm thông báo đẩy, Cán bộ phòng ban không phải đăng nhập lại | Thiếu chủ ngữ |
| EP-10 | App chỉ thấy Nhiệm vụ mình là Người nhận hoặc thành viên, … (không nội dung của Nhiệm vụ đó). | Trên app, Cán bộ phòng ban chỉ thấy Nhiệm vụ mình là Người nhận hoặc thành viên, … (không thấy nội dung các Nhiệm vụ đó). | Lệch chủ ngữ, số ít |
| EP-11 | `google_maps_flutter`, `dio` và `flutter_riverpod` `[ASSUMPTION]` (Sổ giả định A41) | Cân nhắc: "…; thêm `dio` và `flutter_riverpod` `[ASSUMPTION]`"? | Phạm vi thẻ giả định |
| EP-12 | Hành vi trong màn ở component được nêu. | Hành vi trong từng màn nằm ở component ghi trong cột Nội dung chính. | Câu cụt |
| EP-13 | Việc nguồn không có (tìm kiếm | Các việc nguồn không nêu (tìm kiếm | Lặp "không có" |
| EP-14 | W12 đổi bảng Web thì icon và màu ở đây đổi theo, chữ giữ. | Nếu W12 đổi bảng Web thì icon và màu ở đây đổi theo, chữ giữ nguyên. | Thiếu "Nếu" |
| EP-15 | (Declined đã đóng, `user-x`) … lý do Web tránh "Bị từ chối"; Cán bộ phòng ban không thấy nhãn Phản ánh, nhưng khi trao đổi … (W12). | Cân nhắc tách câu: "…; đây là lý do Web tránh "Bị từ chối". Cán bộ phòng ban không thấy nhãn Phản ánh. Khi trao đổi …"? | Cụm treo |
| EP-16 | (chữ nguyên văn PRD, `web.label.task`) "Minh chứng chờ gửi" | (chữ nguyên văn PRD, `web.label.task`), "Minh chứng chờ gửi" | Thiếu dấu phẩy |
| EP-17 | Thanh cao quá `{components.wizard-footer.maxHeightRatio}` khung nhìn | Thanh cao hơn `{components.wizard-footer.maxHeightRatio}` chiều cao khung nhìn | Token là tỉ lệ |
| EP-18 | Mười chip chiếm bao nhiêu chiều cao ở 320dp và cỡ chữ 200%: đo khi dựng Figma | Chiều cao của mười chip ở 320dp và cỡ chữ 200%: đo khi dựng Figma | Theo kiểu "X: việc cần làm" |
| EP-19 | App nhận ra lý do này bằng chuỗi lý do tới khi backend trả mã nguyên nhân thu hồi (MB25). | Tới khi backend trả mã nguyên nhân thu hồi (MB25), app nhận ra lý do này bằng cách so chuỗi lý do. | Điều kiện lên đầu |
| EP-20 | Lỗi máy ảnh và định vị tắt hiện thay khung ngắm. | Lỗi máy ảnh và câu định vị tắt hiện ở chỗ khung ngắm. | Đọc nhầm "tắt hiện" |
| EP-21 | dòng lý do `web.err.required-reason` (người đọc là Cán bộ phụ trách) (Story 7.6) | Cân nhắc: "… (câu nêu người đọc lý do là Cán bộ phụ trách; Story 7.6)"? | Hai ngoặc liền |
| EP-22 | Mọi request trả 426 `APP_VERSION_TOO_OLD` (mọi route trừ `/files`, `/health`) thì app hiện màn chặn này | Khi một request bất kỳ nhận 426 `APP_VERSION_TOO_OLD` (mọi route trừ `/files`, `/health`), app hiện màn chặn này | "Mọi request" hiểu nhầm |
| EP-23 | App chết, máy diệt app, 401 hay 426 giữa chừng: khi quay lại Mobile-6, … Bắt buộc với báo nguy hại; áp cả cho Minh chứng. | Cân nhắc: "… khi người dùng mở lại Nhiệm vụ (Mobile-6), … Phiên chụp bắt buộc với báo nguy hại và cũng áp cho Minh chứng."? | Chủ ngữ |
| EP-24 | `snackbar` có Hoàn tác giữ tới khi bấm hoặc đổi màn khi TalkBack bật, nếu không thì 10 giây `[ASSUMPTION]` (Sổ giả định A30). | khi TalkBack bật, `snackbar` có Hoàn tác giữ tới khi bấm hoặc đổi màn; khi TalkBack tắt, giữ 10 giây `[ASSUMPTION]` (Sổ giả định A30). | "nếu không" hai nghĩa |
| EP-25 | Anh Minh thu hồi đúng lúc anh gửi → 409 | Anh Minh thu hồi đúng lúc anh Tuấn gửi → 409 | Đại từ mơ hồ (ngoài bước đánh số) |
| EP-26 | "của các loại khác `TASK_ON_HOLD`"; "Thu hồi vì lý do khác chất thải nguy hại" | "của các loại ngoài `TASK_ON_HOLD`"; "Thu hồi vì lý do ngoài chất thải nguy hại" | "ngoài" rõ nghĩa loại trừ |
| EP-27 | *Báo cáo nguy hại chờ gửi*: bản nháp báo chất thải nguy hại chỉ có trên máy (memlog 23/11). | Cân nhắc nối thêm: "*Báo nguy hại*: cách viết gọn của báo chất thải nguy hại. *Mất sóng*, *mất mạng*: cùng nghĩa."? | Thuật ngữ xen kẽ |
| EP-28 | Đã giải trước khi viết spine: | Đã giải quyết trước khi viết spine: | Thống nhất |
| EP-29 | cột "Chặn mục nào": tiểu mục Mobile sẽ đổi khi có câu trả lời | cột "Chặn mục nào" ghi các tiểu mục Mobile sẽ đổi khi có câu trả lời | Thiếu động từ |
| EP-30 | Mỗi nút một id (lượt áp review 23/11 tách các id cũ gánh nhiều nút). | Mỗi nút một id (lượt áp review 23/11 tách các id cũ dùng cho nhiều nút). | Khẩu ngữ |

Còn 6 sửa nhỏ (thêm chủ ngữ, nối câu bằng ";"); chưa mở rộng.
