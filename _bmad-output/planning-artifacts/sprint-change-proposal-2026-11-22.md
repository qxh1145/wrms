# Sprint Change Proposal — 22/11/2026

- **Dự án:** WRMS (DATN)
- **Người yêu cầu:** quan
- **Chế độ làm việc:** Incremental; cả 11 đề xuất ở mục 4 đã được duyệt từng cái trong phiên ngày 22/11/2026
- **Phạm vi thay đổi:** Minor (sửa tài liệu; không thêm, bớt hay đổi thứ tự epic và story)
- **Trạng thái:** đã duyệt cả bản và đã áp dụng ngày 22/11/2026, trên nhánh `docs/correct-course-2026-11-22`; mô tả `SCRUM-19` trên Jira đã cập nhật

## 1. Tóm tắt vấn đề

Ngày 22/11/2026, kiến trúc (`ARCHITECTURE-SPINE.md`) được kiểm độc lập rồi sửa (commit `8d91882`). Lần sửa đó siết bốn chỗ: bảng lệnh theo vai trò và mã lỗi (AD-4), bước nội bộ `receiveStep` và quy tắc "lệnh lifecycle không gọi lệnh lifecycle khác" (AD-7 quy tắc 9), `assertGroupState` kiểm người thao tác (AD-25 quy tắc 3), và gợi ý sửa Loại phản ánh ở cả hai tiền tố (AD-11 quy tắc 7). Spine lùi về `status: draft` vì còn ba quyết định chưa chốt: M13 (thông báo khi chuyển quyền phụ trách), M14 (số điện thoại tự nhập), M15 (đích gửi FCM).

`epics.md` được viết trước lần sửa đó, nên có hai loại lệch:

1. Story viết theo quy tắc cũ của spine, hoặc còn ghi "Cần chốt" cho điểm spine đã chốt.
2. Hai chỗ epics tự lệch nhau, lượt rà này mới thấy: mã lỗi khi Admin gọi lệnh trên Nhóm đã chuyển (Story 4.7 trả 409, Story 12.8, 12.15, 12.16, 12.17 trả 403), và trạng thái Nhóm mà Admin được quyết định Ảnh bị gắn cờ (Story 4.10 chỉ cho Submitted, spine giả định cả Nhóm đã chuyển).

**Bằng chứng:**

- `architecture/architecture-DATN-2026-11-11/reviews/validation-report-2026-11-22.md` và `review-2026-11-22-recheck-update.md`.
- `spikes/zalo-login/KET-QUA.md`: S2 chỉ đạt với tài khoản Developer; xét duyệt quyền `getPhoneNumber` cho Người dân thật chưa chạy.
- Nguồn Firebase tra ngày 22/11/2026: tài liệu FCM HTTP v1 ghi `token (deprecated)` và "Use `fid` instead"; ghi chú phát hành `firebase-admin-java` 9.10.0 ghi "Enable `fid` and deprecate `token` for Send API"; changelog `firebase_messaging` 17.0.0 ghi "add FID registration APIs" và không có dòng nào về việc bỏ `getToken()`. Không nguồn nào nêu ngày gỡ token.

## 2. Phân tích tác động

### Epic và story

| Epic | Story bị chạm | Việc phải sửa |
| --- | --- | --- |
| 0 | 0.8 | Chữ ký `assertGroupState`; tài liệu khung ghi quy tắc "lệnh không gọi lệnh" |
| 1 | 1.9 | Phương án số điện thoại theo cấu hình triển khai, không theo "kết quả S2" |
| 4 | 4.3, 4.7, 4.10 | `receiveStep`; đóng ghi chú "Cần chốt"; Admin quyết định Ảnh bị gắn cờ cả trên Nhóm đã chuyển |
| 9 | 9.8 | Phần "Cần xử lý" theo Cán bộ phụ trách hiện tại |
| 12 | 12.7, 12.8, 12.15, 12.16, 12.17 | Đóng ghi chú "Cần chốt"; mã lỗi 409; dùng bước nội bộ thay cho gọi lệnh |

Epic 5, 6, 7, 8 không phải sửa: các tiêu chí từ chối ở đó đã trả 404 cho Nhóm của Cán bộ phường khác và 403 cho sai vai trò, khớp AD-4 quy tắc 3. Epic 2, 3, 10, 11 không bị chạm.

Không epic nào bị thêm, bỏ hay đổi thứ tự. Không story nào bị thêm hay bỏ, nên `sprint-status.yaml` không đổi.

### Tài liệu khác

| Tài liệu | Tác động |
| --- | --- |
| PRD | Hai chỗ sửa câu chữ: FR-1 (điều kiện bật số tự nhập) và §4.1 cùng FR-15 (Admin quyết định Ảnh bị gắn cờ cả trên Nhóm đã chuyển). MVP không đổi |
| Kiến trúc | AD-4 (bảng lệnh), AD-6 quy tắc 4, AD-7 quy tắc 9, AD-10 quy tắc 6 và 7, AD-16 quy tắc 4, bảng Deferred, M13 đến M16, `status` |
| UX | Không có tài liệu UX |
| `chot-2026-10-29.md` | Thêm mục 11 ghi năm quyết định ngày 22/11 |
| `translations/epics.en.md` | Sửa cùng nội dung với `epics.md` |
| Jira | Story 0.8 là `SCRUM-19`; cập nhật mô tả theo story đã sửa |

### Kỹ thuật

Chưa có code nghiệp vụ, nên không có gì phải viết lại. Tác động duy nhất là người viết khung `core/lifecycle` (Story 0.8) và chủ các epic 4, 9, 12 đọc tiêu chí mới trước khi bắt đầu.

### Kết quả checklist

| Mục | Kết quả |
| --- | --- |
| 1.1 đến 1.3 Nguyên nhân và bằng chứng | Xong |
| 2.1 đến 2.5 Tác động lên epic | Xong; không đổi cấu trúc epic |
| 3.1 PRD | Cần sửa hai chỗ câu chữ |
| 3.2 Kiến trúc | Cần sửa, liệt kê ở mục 4 |
| 3.3 UX | Không áp dụng |
| 3.4 Tài liệu khác | File chốt, bản dịch, Jira |
| 4.1 Sửa trực tiếp | Khả thi; công ít, rủi ro thấp |
| 4.2 Rollback | Không cần |
| 4.3 Xét lại MVP | Không cần |
| 4.4 Hướng chọn | Phương án 1 |

## 3. Hướng xử lý đề xuất

**Sửa trực tiếp** tiêu chí của mười story, hai chỗ trong PRD và các quy tắc liên quan trong spine.

- **Lý do:** mọi thay đổi là làm rõ hoặc chốt một điểm còn mở; không điểm nào đổi phạm vi sản phẩm.
- **Công:** thấp. Chỉ sửa tài liệu.
- **Rủi ro:** thấp. Rủi ro còn lại là ba giả định ở M16 chưa qua cả nhóm.
- **Tiến độ:** không đổi. Sprint 1 (23/11 đến 06/12/2026) giữ nguyên mục tiêu.

## 4. Đề xuất sửa chi tiết

### Story

**Đề xuất 1 — Story 0.8: Khung core/lifecycle, lịch sử và idempotency**

Tiêu chí về `assertGroupState`:

- CŨ: `assertGroupState` có sẵn cho use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhóm
- MỚI: `assertGroupState(actor, id Nhóm hoặc id Phản ánh, các trạng thái cho phép)` có sẵn cho use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhóm. Ở story này nó chỉ kiểm trạng thái; phần kiểm `ownerOfficer` thêm ở Story 4.3, phần kiểm Người gửi thêm ở Story 5.7 (AD-25 quy tắc 3)

Tiêu chí về tài liệu khung:

- CŨ: có danh sách tên lệnh của `core/lifecycle` kèm epic sở hữu từng lệnh, và quy trình gửi pull request cho người sở hữu khung duyệt
- MỚI: có danh sách tên lệnh của `core/lifecycle` kèm epic sở hữu từng lệnh, danh sách bước nội bộ dùng chung, quy tắc lệnh lifecycle không gọi lệnh lifecycle khác (AD-7 quy tắc 9), và quy trình gửi pull request cho người sở hữu khung duyệt

Lý do: AD-25 quy tắc 3 và AD-7 quy tắc 9 đổi ngày 22/11. Cập nhật cả `SCRUM-19` trên Jira.

**Đề xuất 2 — Story 4.3: Tiếp nhận và chuyển Nhóm cho một Cán bộ phường**

Thêm hai tiêu chí sau tiêu chí "Cán bộ phụ trách có một dòng thông báo có Nhóm mới":

- MỚI: phần tiếp nhận (kiểm Cán bộ phụ trách, đặt Received và `ownerOfficer`, ghi sự kiện tiếp nhận, chèn thông báo có Nhóm mới) viết thành bước nội bộ `receiveStep` của `core/lifecycle`; `receiveGroup` gọi bước này. Story 12.15 và 12.16 gọi lại đúng bước đó, không gọi `receiveGroup` (AD-7 quy tắc 9)
- MỚI: story này thêm phần kiểm `ownerOfficer` vào `assertGroupState`, kèm một test từ chối với Cán bộ phường không phụ trách Nhóm (AD-25 quy tắc 3)

Lý do: tránh hai epic cài phần tiếp nhận theo hai cách.

**Đề xuất 3 — Story 4.7 và Story 12.7: sửa Loại phản ánh**

- Story 4.7, CŨ: ghi chú "Cần chốt" hỏi Cán bộ phụ trách có sửa được Loại phản ánh của Nhóm đã chuyển không
- Story 4.7, MỚI: "Đã chốt 22/11/2026 (AD-4, bảng "Lệnh theo vai trò"): Admin sửa khi Nhóm ở Submitted; Cán bộ phụ trách sửa khi Nhóm ở Received hoặc In Progress, qua route `/officer` của Story 12.7, cùng lệnh `changeCategory`"
- Story 12.7, CŨ: ghi chú "Cần chốt" hỏi Admin còn sửa được sau khi đã chuyển Nhóm hay không
- Story 12.7, MỚI: "Đã chốt 22/11/2026 (AD-4, bảng "Lệnh theo vai trò"): Cán bộ phụ trách sửa khi Nhóm ở Received hoặc In Progress; Admin không sửa sau khi đã chuyển Nhóm. Route này đặt ở `modules/intake`, cùng module với route của Admin (AD-4 quy tắc 5; giả định M16)"

Lý do: bảng lệnh của AD-4 đã trả lời cả hai câu hỏi. Tiêu chí của hai story vốn đã viết đúng như vậy.

**Đề xuất 4 — Story 12.15 và Story 12.16: dùng bước nội bộ**

- Story 12.15, CŨ: việc chuyển On Hold sang Cancelled dùng `cancelTask` đã mở rộng ở Story 12.10
- Story 12.15, MỚI: việc chuyển On Hold sang Cancelled dùng bước nội bộ thu hồi Nhiệm vụ của `core/lifecycle`, là bước mà `cancelTask` (Story 6.3, mở rộng ở Story 12.10) cũng gọi; `confirmHazard` không gọi lệnh `cancelTask` (AD-7 quy tắc 9)
- Story 12.15, CŨ: Nhóm được tiếp nhận trước với mọi điều kiện và hệ quả của `receiveGroup`
- Story 12.15, MỚI: Nhóm được tiếp nhận trước bằng bước `receiveStep` của Story 4.3 (AD-7 quy tắc 9), với mọi điều kiện và hệ quả của bước đó
- Story 12.16, CŨ: Nhóm được tiếp nhận trước như Story 12.15
- Story 12.16, MỚI: Nhóm được tiếp nhận trước bằng `receiveStep` như Story 12.15

Lý do: AD-7 quy tắc 9 cấm lệnh gọi lệnh. Spine thêm "bước thu hồi Nhiệm vụ" vào danh sách bước nội bộ (xem phần Kiến trúc).

**Đề xuất 5 — Story 12.8, 12.15, 12.16, 12.17: mã lỗi khi Admin gọi lệnh trên Nhóm đã chuyển**

- CŨ: Admin gọi trên Nhóm đã Received hoặc In Progress nhận 403
- MỚI: Admin gọi trên Nhóm đã Received hoặc In Progress nhận 409 với mã `INVALID_STATE` (AD-4 quy tắc 3)

Lý do: Admin đúng vai trò và Nhóm trong phạm vi; chỉ sai trạng thái. Dòng "Lỗi" ở Conventions và Story 4.7 đã dùng 409. Hai tiêu chí kề bên không đổi: Cán bộ phường ngoài phạm vi vẫn nhận 404, `WARD_LEADER` vẫn nhận 403.

**Đề xuất 6 — Story 4.10: Quyết định Ảnh bị gắn cờ**

- CŨ: **Given** một ảnh không bị gắn cờ, một ảnh đã bị loại, hoặc một ảnh thuộc Nhóm không ở Submitted
- MỚI: **Given** một ảnh không bị gắn cờ, một ảnh đã bị loại, hoặc một ảnh thuộc Nhóm ở Completed, Closed hay `REJECTED`

Thêm tiêu chí:

- MỚI: **Given** một Ảnh bị gắn cờ chưa có quyết định, thuộc Nhóm ở Received hoặc In Progress. **When** Admin mở chi tiết Nhóm từ danh sách toàn phường và quyết định. **Then** lệnh chạy như với Nhóm ở Submitted; Cán bộ phụ trách không có route này

Lý do: PRD §4 ghi "Chỉ Admin quyết định ảnh đó có bị loại không". Nếu chỉ cho quyết định khi Nhóm ở Submitted, ảnh bị gắn cờ của Phản ánh gộp vào một Nhóm đã chuyển không ai loại được.

**Đề xuất 7 — Story 9.8: Xem thông báo trên web và mục cần xử lý (chốt M13)**

Thêm vào tiêu chí "một Nhóm đã được Admin chuyển lại cho Cán bộ phường khác":

- MỚI: Cán bộ phụ trách mới thấy trong phần "Cần xử lý" mọi việc đang chờ của Nhóm đó, dù thông báo gốc đã gửi cho người cũ
- MỚI: phần "Cần xử lý" là truy vấn theo `ownerOfficer` hiện tại (AD-10 quy tắc 7)

Lý do: thông báo gắn với người nhận lúc sự kiện xảy ra. Sau khi chuyển quyền, chủ mới không có dòng nào, nên việc đang chờ không ai thấy.

**Đề xuất 8 — Story 1.9: Đăng ký và số điện thoại (chốt M14)**

- CŨ (hai tiêu chí): **Given** kết quả S2 ghi `getPhoneNumber` chạy được
- MỚI: **Given** cấu hình triển khai đặt nguồn số điện thoại là `ZALO` (mặc định)
- CŨ: **Given** kết quả S2 ghi `getPhoneNumber` không chạy trên bản Development
- MỚI: **Given** cấu hình triển khai đặt nguồn số điện thoại là `SELF_ENTRY`
- THÊM vào tiêu chí `SELF_ENTRY`: ở phương án này, request gửi token thay cho số bị trả 400
- CŨ (dòng Yêu cầu): kết quả Story 0.2 (S2) quyết định phương án nào được bật
- MỚI: cấu hình triển khai quyết định phương án nào được bật (AD-6 quy tắc 4); S2 ngày 22/11/2026 đạt với tài khoản Developer, nên `demo` dùng `ZALO`
- Story 1.10, CŨ: theo phương án S2 đang bật
- Story 1.10, MỚI: theo phương án đang bật trong cấu hình triển khai

Lý do: S2 chỉ đạt với tài khoản Developer. Quyền cho Người dân thật chỉ biết được khi Zalo xét duyệt, tức là khác nhau theo môi trường, không phải một kết quả spike cố định.

### PRD

**FR-1, gạch đầu dòng về số tự nhập (đề xuất 8)**

- CŨ: Nếu spike cho thấy `getPhoneNumber` không chạy trên bản Development chưa xét duyệt (`chot-2026-10-29.md` mục 4), Mini App cho Người dân tự nhập số điện thoại, không xác minh.
- MỚI: Nếu một môi trường không dùng được `getPhoneNumber` (ví dụ Zalo chưa duyệt quyền cho Người dân thật), môi trường đó bật phương án tự nhập: Mini App cho Người dân tự nhập số điện thoại, không xác minh. Spike ngày 22/11/2026 cho thấy `getPhoneNumber` chạy với tài khoản Developer, nên `demo` không bật phương án này.

**§4.1, quy tắc chung về người thao tác, và FR-15 (đề xuất 6)**

- CŨ: Hai ngoại lệ luôn do Admin làm, kể cả với Nhóm đã chuyển: gom, tách, gộp nhóm (FR-14) và chuyển lại quyền phụ trách (FR-18).
- MỚI: Ba ngoại lệ luôn do Admin làm, kể cả với Nhóm đã chuyển: gom, tách, gộp nhóm (FR-14), chuyển lại quyền phụ trách (FR-18), và quyết định Ảnh bị gắn cờ (FR-15; chốt 22/11/2026).
- FR-15, THÊM một hệ quả: Admin quyết định Ảnh bị gắn cờ cả khi Nhóm đã được chuyển cho Cán bộ phường (Received, In Progress); Cán bộ phụ trách không quyết định.

Tác động lên MVP: không.

### Kiến trúc (`ARCHITECTURE-SPINE.md`)

| Chỗ sửa | Nội dung | Từ đề xuất |
| --- | --- | --- |
| AD-4, bảng "Lệnh theo vai trò" | Gỡ thẻ `[ASSUMPTION]` ở ô `decideFlaggedImage`; nguồn thêm PRD §4.1 | 6 |
| AD-6 quy tắc 4 | Thêm: nguồn số điện thoại là một giá trị cấu hình triển khai, `ZALO` hoặc `SELF_ENTRY`, mặc định `ZALO`; `POST /resident/phone` chỉ nhận dạng của phương án đang bật và trả 400 cho dạng kia | 8 |
| AD-7 quy tắc 9 | Thêm vào danh sách bước nội bộ: bước thu hồi Nhiệm vụ (`cancelTask` và `confirmHazard` cùng gọi; FR-43, FR-52) | 4 |
| AD-10 quy tắc 6 | Thêm: FCM HTTP v1 và `firebase-admin` từ 9.10.0 đã đánh dấu đích gửi `token` là lỗi thời và khuyên dùng `fid`; chưa có ngày gỡ (kiểm 22/11/2026). v1 giữ token có chủ ý; việc chuyển sang FID nằm ở Deferred | 9 |
| AD-10 quy tắc 7, câu cuối | Thay bằng: phần "Cần xử lý" là truy vấn trên Nhiệm vụ của các Nhóm mà người gọi đang là `ownerOfficer`; danh sách thông báo và số chưa đọc lọc theo người nhận, dùng chung một truy vấn; dòng trỏ tới Nhóm đã ngoài phạm vi chỉ hiện câu chung theo loại; `transferOwner` chèn `GROUP_ASSIGNED` cho chủ mới và `GROUP_REASSIGNED_AWAY` cho chủ cũ | 7 |
| AD-10, dòng Binds; bảng Capability, dòng 4 | Thêm FR-18 vào Binds của AD-10 và AD-10 vào dòng "Duyệt và tiếp nhận", vì quy tắc 7 nay nói về `transferOwner` | 7 |
| AD-16 quy tắc 4 | Thêm "nguồn số điện thoại của Người dân" vào danh sách cấu hình triển khai | 8 |
| Deferred | Thêm dòng: chuyển đích gửi FCM từ token sang FID; xét lại khi Firebase công bố ngày gỡ, hoặc khi nâng dòng lớn của `firebase-admin` hay `firebase_messaging` | 9 |
| M13, M14, M15 | Ghi "Đã chốt 22/11/2026" kèm quyết định | 7, 8, 9 |
| M16 | Còn ba giả định: module đặt route của lệnh dùng chung; `setRepresentative` chỉ cho Admin khi Nhóm ở `SUBMITTED`; `settleGroup` chèn thông báo đổi trạng thái | 3, 6 |
| Frontmatter và ghi chú đầu file | `status: final`; ghi chú 22/11 nêu các chỗ sửa theo bản đề xuất này | 10 |

**Đề xuất 9 — M15:** giữ token ở v1. Token vẫn chạy và chưa có ngày gỡ; v1 kết thúc ngày 30/04/2027; API FID trên Flutter mới có từ `firebase_messaging` 17.0.0 và nhóm chưa thử. Story 0.11, 0.14, 1.6, 9.7 giữ nguyên.

**Đề xuất 10 — trạng thái spine:** đặt lại `final`. Spine lùi về `draft` chỉ để chờ M13 đến M15; M16 còn mở theo cùng cách M1 đến M12 vẫn mở khi spine là `final`.

### Tài liệu khác

**Đề xuất 11 — ghi nhận và đồng bộ**

- `chot-2026-10-29.md`: thêm mục 11 "Chốt ngày 22/11/2026 sau lượt kiểm kiến trúc", quyết định 41 đến 45: mã lỗi 409 (41), Admin quyết định Ảnh bị gắn cờ cả trên Nhóm đã chuyển (42), phần "Cần xử lý" theo Cán bộ phụ trách hiện tại (43), nguồn số điện thoại theo cấu hình triển khai (44), giữ token FCM ở v1 (45). Các quyết định này do một thành viên chốt trong phiên làm việc, chưa qua cả nhóm hay GVHD.
- `translations/epics.en.md`: sửa cùng nội dung với mười story ở trên.
- Memlog của kiến trúc: ghi các quyết định trên.

## 5. Bàn giao

**Phân loại:** Minor. Không tổ chức lại backlog, không lập lại kế hoạch.

| Việc | Ai làm |
| --- | --- |
| Sửa `epics.md`, `epics.en.md`, `prd.md`, `ARCHITECTURE-SPINE.md`, `chot-2026-10-29.md`, memlog | Developer agent, ngay sau khi bản này được duyệt |
| Cập nhật mô tả `SCRUM-19` (Story 0.8) trên Jira | Developer agent |
| Đọc tiêu chí mới trước khi bắt đầu story | Người viết khung `core/lifecycle` (Story 0.8); chủ epic 1, 4, 9, 12 |
| Xác nhận ba giả định ở M16 và năm quyết định 41 đến 45 | Cả nhóm; quyết định 42 và 44 chạm PRD nên cần chủ PRD |

**Tiêu chí hoàn thành:**

- `lint_spine.py` trả 0 phát hiện; spine ở `status: final`.
- `epics.md` không còn ghi chú "Cần chốt" nào về sửa Loại phản ánh, và không còn tiêu chí "Admin gọi trên Nhóm đã chuyển nhận 403".
- Mô tả `SCRUM-19` khớp Story 0.8 trong `epics.md`.
- `epics.en.md` khớp `epics.md` ở mười story đã sửa.

**Ngoài phạm vi bản này:** S6, S7, S8 chưa chạy trên điện thoại; story xin Zalo duyệt quyền `getPhoneNumber` và `getLocation` (đang ở `deferred-work.md`); các phát hiện mức trung bình và thấp còn lại của lượt kiểm 22/11; các dòng Stack đã trôi (Spring Boot 4.2, springdoc 3.2.1, PostgreSQL 18.7).
