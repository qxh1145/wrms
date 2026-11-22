# Kiểm lại lô sửa ngày 22/11/2026 của Architecture Spine WRMS

- **Ngày kiểm:** 22/11/2026
- **Đối tượng:** `ARCHITECTURE-SPINE.md` sau lô sửa 22/11 (806 dòng, `status: draft`), theo `git diff -U0` 107 dòng.
- **Phạm vi:** chỉ phần chữ đã sửa và những chỗ nó chạm tới. Hai lens: đối chiếu nguồn, và phản biện.
- **Nguồn đã đọc:** `prd.md` §4 (dòng 175 đến 300), FR-13 đến FR-20, FR-34, FR-41, FR-51, FR-52, FR-55, FR-56, FR-58 đến FR-61; `spikes/zalo-login/KET-QUA.md` (cả file), `spikes/zalo-login/backend/ZaloLoginSpike.java` (dòng 129 đến 142); `chot-2026-10-29.md` mục 4, 9, 10; `deferred-work.md` dòng 22, 23; `reviews/validation-report-2026-11-22.md`.
- **Không làm:** không chạy code, không tra web. Số dòng spine là số dòng của bản hiện tại.

## Kết luận

Năm mục sửa đều đóng được lỗ mà báo cáo validate nêu. Không có phát hiện nghiêm trọng hay cao. Có 4 phát hiện trung bình và 7 phát hiện thấp; ba trong bốn phát hiện trung bình nằm ở chính phần chữ mới (bảng "Lệnh theo vai trò" và AD-7 quy tắc 9), phát hiện còn lại là mâu thuẫn với chữ cũ chưa sửa (AD-11 quy tắc 7). Bảng S0 đến S10 khớp `KET-QUA.md` ở mọi ô, không ô nào nói quá kết quả.

## Năm mục sửa: đóng hay chưa

| Mục | Kết luận | Căn cứ |
| --- | --- | --- |
| 1. AD-2 quy tắc 8 | Đóng | Dòng 99 khớp `prd.md` dòng 501 ("Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách") và dòng 552 ("Cán bộ phường không thấy Hàng chờ"). Khớp AD-3 quy tắc 1, AD-4 quy tắc 1, AD-10 quy tắc 8 |
| 2. AD-4 quy tắc 2, 3, 5 và bảng | Đóng lỗ được báo (Cán bộ phường loại ảnh, đổi đại diện, mã 403/404/409). Còn tồn dư: P1, P4, P9, P10 | Vai trò ở cả 14 dòng của bảng khớp PRD (bảng đối chiếu bên dưới). Bốn ô không ghi trạng thái Nhóm |
| 3. AD-25 quy tắc 3 | Đóng | Dòng 389 ghi đủ dạng hàm, hai điều kiện chủ, mã lỗi và test. Bốn use case nêu ở đó chỉ có Cán bộ phường (FR-20, FR-21) và Người gửi (FR-21, FR-45) gọi, nên bỏ nhánh `TASK_ASSIGNEE` của báo cáo validate là đúng. Tồn dư thấp: P9 |
| 4. AD-7 quy tắc 9 | Đóng lỗ được báo (epic 12 tự chép hoặc gọi thẳng `receiveGroup`). Còn tồn dư: P2, P3, P5 | Dòng 179, 118, 657 nhất quán với nhau; nội dung `receiveStep` khớp FR-16 (dòng 531, 533), FR-15 (dòng 524), AD-18 quy tắc 4 |
| 6. Kết quả spike, `status`, `binds`, ghi chú đầu file | Đóng | Mọi ô S0 đến S10 khớp `KET-QUA.md`. Không còn câu "spike chưa làm" hay thẻ `[ASSUMPTION]` chờ S5, S10 ở chỗ nào khác (đã grep `spike`, `điểm kiểm`, `chờ điểm`). Tồn dư thấp: P6, P7, P8, P11 |

## Đối chiếu bảng "Lệnh theo vai trò" với PRD

| Dòng của bảng (dòng spine) | Nguồn PRD | Kết quả |
| --- | --- | --- |
| `decideMergeProposal`, `mergeGroups`, `splitReports` (127) | Dòng 261, 511, 512, 514 | Khớp |
| `receiveGroup` (128) | Dòng 250, 528, 531 | Khớp |
| `rejectReport` (129) | Dòng 252, 539 | Khớp |
| `transferOwner` (130) | Dòng 554: "một Nhóm đang mở"; dòng 201 định nghĩa "đang mở" gồm cả Submitted | Khớp. Bảng hẹp hơn chữ PRD (bỏ `SUBMITTED`), đúng vì Nhóm `SUBMITTED` chưa có Cán bộ phụ trách để "chuyển lại" |
| `decideFlaggedImage` (131) | Dòng 206, 261, 518 | Ô `ADMIN` không ghi trạng thái: P1 |
| `setRepresentative` (132) | Dòng 502 | Ô `WARD_OFFICER` "không" là giả định có ghi rõ (M16). Ô `ADMIN` không ghi trạng thái: P1 |
| `revealHidden` (133) | Dòng 890; AD-15 quy tắc 3 | Khớp về vai trò. Không ghi trạng thái: P1 |
| `changeCategory` (134) | Dòng 261, 504, 923, 925 | Khớp. Ghi chú: Hàng chờ (dòng 203) còn gồm Nhóm đã chuyển có Đề xuất gom chờ duyệt; bảng chọn cách đọc hẹp theo dòng 261, hợp lý |
| `raiseHazard` gắn tay, `confirmHazard` (135) | Dòng 294, 295, 960, 968, 972 | Khớp |
| `removeHazard` (136) | Dòng 296, 297, 968 | Khớp. Nhóm `SUBMITTED` không thể có Cờ `CONFIRMED`, vì xác nhận luôn tiếp nhận trước |
| `closeOutOfJurisdiction` (137) | Dòng 257, 945 | Khớp |
| `setFinalPriority` (138) | Dòng 565 | Khớp |
| `closeHazard` (139) | Dòng 256, 298, 991 | Khớp về vai trò. Không ghi trạng thái: P1 |
| Lệnh Nhiệm vụ (140) | Bảng ở dòng 269 đến 282; dòng 535 | Khớp về vai trò. `changeDeadline` và `setLeadTask` không phải chuyển trạng thái, nên "cột Ai ở §4.1" không che; cột Nguồn (FR-22 đến FR-30) che được |

Không có ô nào quá rộng. Không có lệnh nào một vai trò cần theo PRD mà bảng từ chối, trừ trường hợp ở P1.

## Đối chiếu bảng S0 đến S10 với `KET-QUA.md`

| Điểm (dòng spine) | `KET-QUA.md` | Kết quả |
| --- | --- | --- |
| S0 (782), AD-6 quy tắc 5 (164) | Dòng 28 | Khớp |
| S1 (783), AD-24 quy tắc 3 (380) | Dòng 65 | Khớp. "Chỉ dùng nếu đường chính hỏng trên Android" là suy luận của spine, không phải kết quả spike |
| S2 (784), M14 (758) | Dòng 61, 66, 67 | Khớp. "`demo` không cần phương án dự phòng" đứng được vì `demo` chỉ mở cho Developer hoặc Admin của Mini App (spine dòng 561) |
| S3 (785) | Dòng 29 | Khớp. Xem P7 về header của ngrok |
| S4 (786), AD-6 quy tắc 1 (160) | Dòng 30; `chot` dòng 105 | Khớp. Xem P6 |
| S5 (787), AD-22 quy tắc 2 (359) | Dòng 31 | Khớp. Spike còn ghi dev server cho phép `zbrowser://h5.zdn.vn`, chưa quan sát trên máy thật; nên nhắc khi kiểm Android |
| S6 (788) | Dòng 100; `deferred-work.md` dòng 23 | Khớp |
| S7 (789) | Dòng 83, 101 | Khớp, và nói thấp hơn spike: spike còn ghi `zmp deploy` từ trong workspace thành công (`zdev-ccf1c455`). Không có `workspace:` trong `package.json` nào của spike, đúng với câu "chưa thử" |
| S8 (790) | Dòng 102 | Khớp |
| S9 (791) | Dòng 103 | Khớp |
| S10 (792), AD-14 quy tắc 9 (267) | Dòng 68 | Khớp |

## Phát hiện

### P1. Bốn ô của bảng không ghi trạng thái Nhóm; `decideFlaggedImage` có hai cách dựng trái nhau

- **Mức:** trung bình. **Độ tin cậy:** cao về chỗ mơ hồ; trung bình về hướng sửa (cần nhóm quyết).
- **Spine dòng 119:** "Đúng vai trò, trong phạm vi, nhưng Nhóm không ở trạng thái ghi trong ô trả 409 với mã `INVALID_STATE`".
- **Spine dòng 131 đến 133, 139:** "`decideFlaggedImage` | Theo FR-15", "`setRepresentative` | Theo FR-13", "`revealHidden` | Theo FR-41", "`closeHazard` | không | Theo PRD §4.1".
- **Nguồn:** `prd.md` dòng 518 (FR-15) không nêu trạng thái nào. Dòng 206: "Chỉ Admin quyết định ảnh đó có bị loại không." Dòng 261: "Admin thao tác trên Nhóm ở Submitted; sau khi Nhóm được chuyển, Cán bộ phụ trách thao tác. Hai ngoại lệ luôn do Admin làm, kể cả với Nhóm đã chuyển: gom, tách, gộp nhóm (FR-14) và chuyển lại quyền phụ trách (FR-18)." Dòng 512: "một Nhóm ở Submitted được gộp vào Nhóm đã Received hoặc In Progress".
- **Lỗ:** quy tắc 2 nói quyền là "đúng các ô của bảng", quy tắc 3 đặt mã 409 theo "trạng thái ghi trong ô", nhưng bốn ô không ghi trạng thái và FR được trỏ tới cũng không ghi. Với `decideFlaggedImage` có hai cách dựng đều hợp chữ: (a) theo dòng 261 và tên của AD-4 ("quyền ghi nghiệp vụ của Admin dừng ở lúc chuyển"), Admin chỉ gọi khi Nhóm `SUBMITTED`; (b) theo dòng 206, Admin gọi ở mọi trạng thái đang mở. Ảnh bị gắn cờ có thể nằm trong Nhóm đã chuyển (gộp theo dòng 512, hoặc Admin tiếp nhận khi chưa quyết định). Theo cách (a), không ai quyết định được ảnh đó, vì ô của `WARD_OFFICER` là "không". Test "mỗi ô một test" cũng không viết được cho ô không có trạng thái.
- **Thay bằng** (bốn dòng của bảng):

```text
| `decideFlaggedImage` | `SUBMITTED`, `RECEIVED`, `IN_PROGRESS` `[ASSUMPTION: FR-15 không nêu trạng thái; PRD §4 ghi "Chỉ Admin quyết định", nên Admin quyết định cả trên Nhóm đã chuyển; M16]` | không | FR-15, PRD §4 |
| `setRepresentative` | `SUBMITTED` | không `[ASSUMPTION: PRD chỉ nêu Admin đổi Phản ánh đại diện; M16]` | FR-13 |
| `revealHidden` | Mọi trạng thái; chỉ dữ liệu đang ẩn và chưa xóa | không | FR-41, AD-15 |
| `closeHazard` | không | `IN_PROGRESS`; Cờ `CONFIRMED` | FR-55, PRD §4.1 |
```

  Thêm vào M16 (dòng 760), sau "Cán bộ phường không đổi Phản ánh đại diện": "; Admin quyết định Ảnh bị gắn cờ cả trên Nhóm đã chuyển (ngoại lệ thứ ba của quy tắc chung ở PRD §4.1, cần chủ PRD xác nhận)". Nếu nhóm chọn cách (a) thì ô `ADMIN` ghi `SUBMITTED` và PRD phải nói ai quyết định ảnh bị gắn cờ sau khi chuyển.

### P2. AD-7 quy tắc 9 liệt kê đúng ba bước nội bộ, trong khi còn phần dùng chung giữa các epic chưa có tên

- **Mức:** trung bình. **Độ tin cậy:** trung bình đến cao.
- **Spine dòng 179:** "Lệnh lifecycle không gọi lệnh lifecycle khác. Phần mà nhiều lệnh cùng cần là bước nội bộ có tên, do người sở hữu `core/lifecycle` viết và không lộ ra ngoài gói: `lockGroups`, `settleGroup`, `receiveStep`."
- **Chữ cũ chạm tới:** dòng 239 (AD-12 quy tắc 5): "Nó chỉ tạo Cờ `PENDING` trên Nhóm đang mở." Dòng 337 (AD-20 quy tắc 1): "hoặc các lệnh chấp nhận, từ chối, báo chất thải nguy hại khi người thao tác là Người nhận và mốc còn trống".
- **Nguồn:** `prd.md` dòng 280: "Nhóm của Nhiệm vụ nhận Cờ nguy hại Chờ xác nhận, từ bất kỳ nguồn nào, kể cả Cán bộ phường gắn tay hoặc gộp nhóm" (Nhiệm vụ sang On Hold). Dòng 294: "hệ thống tạo Cờ Chờ xác nhận rồi xác nhận ngay trong cùng thao tác".
- **Lỗ:** câu mới cấm lệnh gọi lệnh, và đọc theo chữ thì danh sách bước dùng chung đã đủ ba. Nhưng việc gắn Cờ `PENDING` kèm chuyển Nhiệm vụ sang `ON_HOLD` nằm ở ba lệnh của ba epic: `applyAnalysis` (epic 3), `mergeGroups` (epic 4), `raiseHazard` (epic 12). Phần xác nhận Cờ dùng chung giữa `confirmHazard` và `raiseHazard` gắn tay. Việc ghi `task.readAt` dùng chung giữa lệnh của epic 7 và `raiseHazard`. Trước lô sửa, cách tự nhiên là `applyAnalysis` gọi `raiseHazard`; nay bị cấm mà không có bước thay. Đây đúng là hệ quả dây chuyền mà phần Prevents của AD-7 nêu ("Cờ làm Nhiệm vụ sang On Hold rồi Cancelled; gộp nhóm làm lan Cờ").
- **Thay câu thứ hai của quy tắc 9 bằng:**

```text
Phần mà lệnh của hai epic cùng cần là bước nội bộ có tên, do người sở hữu `core/lifecycle` viết và không lộ ra ngoài gói. Đã có: `lockGroups`, `settleGroup`, `receiveStep`. Người sở hữu đặt tên và viết thêm khi dựng khung: bước gắn Cờ `PENDING` (tạo Cờ hoặc đưa Cờ về `PENDING`, ghi nguồn, chuyển Nhiệm vụ đang mở sang `ON_HOLD`; `applyAnalysis`, `mergeGroups` và `raiseHazard` cùng gọi; FR-51, FR-53), bước xác nhận Cờ (`confirmHazard` và `raiseHazard` gắn tay cùng gọi; FR-52), và bước ghi `task.readAt` khi còn trống (AD-20 quy tắc 1). Chủ epic cần một phần dùng chung chưa có tên thì đề nghị người sở hữu thêm bước; không gọi lệnh khác và không chép lại.
```

  Sửa kèm dòng 657: "(bảng chuyển và các bước nội bộ ở AD-7 quy tắc 9)".

### P3. `receiveStep` không nói bước nào chèn thông báo "trạng thái phản ánh đổi" cho Người gửi

- **Mức:** trung bình. **Độ tin cậy:** trung bình (lỗ có từ trước; câu mới chạm vào mà không đóng).
- **Spine dòng 179:** "Thông báo "trạng thái phản ánh đổi" cho Người gửi vẫn theo AD-10 quy tắc 1: một dòng cho mỗi lần chạy lệnh, mang trạng thái cuối."
- **Spine dòng 174 (AD-7 quy tắc 4):** `settleGroup` "ghi Mốc đã trả lời công dân và chèn thông báo kết quả", tức chỉ nói về kết quả cuối.
- **Nguồn:** `prd.md` dòng 533: "Mọi Người gửi trong Nhóm nhận thông báo Received (FR-32)."
- **Lỗ:** quy tắc 9 liệt kê năm việc của `receiveStep` và loại riêng thông báo này ra, nhưng không giao cho ai. Ba lệnh thuộc hai epic (`receiveGroup` của epic 4; `confirmHazard`, `raiseHazard` của epic 12) mỗi lệnh phải tự nhớ chèn. Đây là dạng lỗi "tự chép thì dễ thiếu" mà mục 4 của báo cáo validate muốn tránh. Dòng mang "trạng thái cuối" chỉ biết được sau `settleGroup`.
- **Thay câu cuối của quy tắc 9 bằng:**

```text
`receiveStep` và ba lệnh gọi nó không chèn thông báo "trạng thái phản ánh đổi" cho Người gửi: `settleGroup` chèn dòng này ở cuối lệnh, một dòng cho mỗi Người gửi, mang trạng thái cuối của Nhóm (AD-10 quy tắc 1).
```

  Và thêm vào quy tắc 4, sau "chèn thông báo kết quả": ", và chèn thông báo "trạng thái phản ánh đổi" khi trạng thái Nhóm cuối lệnh khác đầu lệnh". Nếu nhóm muốn từng lệnh tự chèn thì ghi rõ điều đó trong quy tắc 9, kèm một test cho mỗi lệnh.

### P4. AD-11 quy tắc 7 chỉ nêu `/officer`, trái với ô `changeCategory` của `ADMIN`

- **Mức:** trung bình. **Độ tin cậy:** cao. Báo cáo validate đã liệt kê mục này ở mức trung bình (chưa xử lý); bảng mới và quy tắc 5 làm mâu thuẫn rõ hơn.
- **Spine dòng 228:** "Schema đầu ra của `/officer` suy ra nó lúc đọc, từ Nhãn ảnh đã lưu và ngưỡng trong setting."
- **Spine dòng 134, 121:** "`changeCategory` | `SUBMITTED` | `RECEIVED`, `IN_PROGRESS`"; `changeCategory` có route dưới `/admin` ở `modules/intake`.
- **Nguồn:** `prd.md` dòng 504: "Admin sửa được Loại phản ánh của một Phản ánh trong Hàng chờ, kể cả theo gợi ý từ Nhãn ảnh (FR-58, FR-60)." Dòng 483: "Nhãn ảnh chỉ dùng để gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh".
- **Lỗ:** người dựng DTO Hàng chờ của `/admin` theo AD-11 sẽ không có gợi ý sửa loại, trong khi Admin là người duy nhất gọi được `changeCategory` khi Nhóm còn `SUBMITTED`.
- **Thay câu đó bằng:**

```text
Schema đầu ra của `/admin` (Nhóm ở `SUBMITTED`) và của `/officer` (Nhóm đã chuyển) cùng suy ra nó lúc đọc, bằng một hàm thuần duy nhất đặt trong `core`, từ Nhãn ảnh đã lưu và ngưỡng trong setting.
```

### P5. Câu "nơi duy nhất đưa Nhóm từ `SUBMITTED` sang `RECEIVED`" chưa nói về đường gộp nhóm

- **Mức:** thấp. **Độ tin cậy:** cao.
- **Spine dòng 179:** "`receiveStep(group, ownerOfficer, actor)` là nơi duy nhất đưa một Nhóm từ `SUBMITTED` sang `RECEIVED`."
- **Nguồn:** `prd.md` dòng 251: "Submitted | Received hoặc In Progress | Phản ánh được gộp vào một Nhóm đang ở trạng thái đó | Admin".
- **Nhận xét:** câu của spine đúng ở mức Nhóm (Nhóm nguồn sang `MERGED`, AD-7 quy tắc 7), nên không cấm đường gộp. Nhưng Conventions đòi mỗi dòng của bảng §4.1 một test, và người viết `mergeGroups` có thể hiểu dòng 251 cũng phải qua `receiveStep`.
- **Thêm ngay sau câu trên:**

```text
Gộp một Nhóm `SUBMITTED` vào Nhóm `RECEIVED` hoặc `IN_PROGRESS` (PRD §4.1, FR-14) không qua bước này: Nhóm nguồn sang `MERGED` (quy tắc 7), Phản ánh nhận trạng thái của Nhóm đích, và `mergeGroups` không đổi `ownerOfficer` hay phiên bản bộ quy tắc của Nhóm đích.
```

### P6. AD-6 quy tắc 1: "Lời gọi Graph luôn kèm `appsecret_proof`" không rõ phạm vi và không ghi biến thể đã chọn

- **Mức:** thấp. **Độ tin cậy:** cao.
- **Spine dòng 160:** "Lời gọi Graph luôn kèm `appsecret_proof` (chot mục 4), dù Graph hiện không bắt buộc với Zalo App đang dùng (điểm kiểm S4)."
- **Nguồn:** `chot-2026-10-29.md` dòng 105 chỉ nói về `/v2.0/me`. `KET-QUA.md` dòng 66: đổi token qua `/v2.0/me/info` "với `access_token`, `code`, `secret_key`", không có proof (`ZaloLoginSpike.java` dòng 142). Dòng 30: "Vẫn gửi proof ở header `appsecret_proof` (HMAC-SHA256 hex, khóa App Secret, dữ liệu access token)".
- **Lỗ:** "Lời gọi Graph" đọc được là gồm cả `/v2.0/me/info` ở quy tắc 3, là lời gọi spike đã chạy đạt mà không có proof. Dòng S4 hỏi "đặt ở header hay tham số" nhưng spine không ghi lựa chọn của spike.
- **Thay bằng:**

```text
Lời gọi `/v2.0/me` luôn kèm `appsecret_proof` ở header (HMAC-SHA256 dạng hex của access token, khóa là app secret; chot mục 4), dù Graph hiện không bắt buộc với Zalo App đang dùng (điểm kiểm S4). Lời gọi `/v2.0/me/info` ở quy tắc 3 dùng `access_token`, `code` và `secret_key` như đã chạy ở điểm kiểm S2.
```

### P7. AD-22 quy tắc 2: danh sách header CORS đóng, thiếu header mà đường S3 dùng

- **Mức:** thấp. **Độ tin cậy:** trung bình (chỉ chạm môi trường `local`).
- **Spine dòng 359:** "CORS cho đúng các header mà client gửi: `Authorization`, `Content-Type`, `X-Client`, `X-App-Version`, `Idempotency-Key`." Dòng 785 (S3): "Không đổi code".
- **Nguồn:** `KET-QUA.md` dòng 29: "ngrok (HTTPS), gửi header `ngrok-skip-browser-warning`".
- **Thêm vào cuối quy tắc 2:**

```text
Danh sách header nằm trong cấu hình triển khai cùng danh sách origin (AD-16 quy tắc 4); `local` qua ngrok thêm `ngrok-skip-browser-warning` (điểm kiểm S3).
```

### P8. Frontmatter và ghi chú đầu file: thiếu chot mục 10, ba ghi chú cũ đã lỗi thời, ghi chú mới liệt kê thiếu

- **Mức:** thấp. **Độ tin cậy:** cao.
- **Spine dòng 14:** "mục 8 và mục 9 (quyết định 25 đến 33)". Spine không nhắc "mục 10" ở đâu.
- **Nguồn:** `chot-2026-10-29.md` dòng 193 đến 204 (mục 10, quyết định 35 đến 40) trỏ thẳng tới AD-2 quy tắc 8, AD-4 quy tắc 1 và 2, AD-10 quy tắc 7, AD-15 quy tắc 2, là lô sửa 16/11 của spine. Dòng 199 (quyết định 35): "hai route chỉ-đọc `GET /officer/queue` và `GET /officer/hazard-groups`, chỉ `WARD_LEADER` gọi được". Câu này nay trái AD-2 quy tắc 8 mới.
- **Spine dòng 27, 29, 31:** "chưa qua vòng kiểm lại độc lập", trong khi dòng 33 ghi lượt 22/11 "là vòng kiểm đầu tiên cho ba lô sửa 13/11 và 16/11".
- **Spine dòng 33:** phần "Đã sửa" không nhắc dòng Route của Conventions (442), câu ở Structural Seed (657) và `binds`.
- **Thay:**
  - Dòng 14: `'chot-2026-10-29.md mục 4, mục 6 (A1 đến A7), mục 7 (quyết định 17 đến 24), mục 8 (quyết định 25 đến 30), mục 9 (quyết định 31 đến 33), mục 10 (quyết định 35, 37 đến 40)'`.
  - Dòng 27, 29, 31: đổi câu cuối thành "Đã qua lượt kiểm độc lập ngày 22/11/2026 (xem ghi chú 22/11)."
  - Dòng 33: thêm sau "điểm mở M13 đến M16": "; dòng Route ở Conventions, câu về khung ở Structural Seed và `binds` ở frontmatter".
  - Ngoài spine: `chot` quyết định 35 cần một dòng "Sửa 22/11/2026: `GET /officer/hazard-groups` mở cho cả `WARD_OFFICER` trong phạm vi Nhóm mình phụ trách (PRD FR-13)".

### P9. Binds và bảng Capability chưa theo kịp bảng lệnh và AD-25 quy tắc 3

- **Mức:** thấp. **Độ tin cậy:** cao.
- **Spine dòng 114 (Binds của AD-4):** không có FR-19, FR-22 đến FR-30, FR-43, FR-55, FR-58, FR-59, là các FR mà cột Nguồn của bảng mới dùng (dòng 134, 138 đến 140). Dòng 384 (Binds của AD-25): "mọi lệnh ghi; FR-29, FR-30, FR-35", không có FR-20, FR-21.
- **Spine dòng 693:** "Cột cuối liệt kê mọi AD có nhắc tới FR của dòng đó trong phần Binds." Dòng 701 đến 704: các dòng 5, 6, 7, 8 không có AD-4; dòng 5 (`modules/casework`) không có AD-25.
- **Hệ quả:** chủ epic 5 đến 8 đi theo bảng Capability không được dẫn tới bảng lệnh (mã 403/404/409, test cho từng ô), và chủ `modules/casework` không được dẫn tới quy tắc kiểm chủ của `assertGroupState`. AD-7 quy tắc 3 có trỏ sang AD-4, nên mức là thấp.
- **Thay:** thêm "FR-19, FR-22 đến FR-30, FR-43, FR-55, FR-58, FR-59" vào Binds của AD-4; thêm "FR-20, FR-21, FR-45" vào Binds của AD-25; thêm AD-4 vào cột cuối của dòng 5, 6, 7, 8 và AD-25 vào dòng 5.

### P10. AD-4 quy tắc 2: hai lệnh từ chối chưa có mã; điều kiện về `ownerOfficer` chỉ nằm trong `receiveStep`

- **Mức:** thấp. **Độ tin cậy:** trung bình.
- **Spine dòng 118:** "Thiếu `ownerOfficer` thì lệnh bị từ chối. Đầu vào có `ownerOfficer` khi Nhóm không ở `SUBMITTED` cũng bị từ chối. Mỗi điều có một test từ chối."
- **Nhận xét 1:** quy tắc 3 ghi mã cho ba trường hợp, quy tắc 2 không ghi mã cho hai trường hợp này. Trường hợp thứ hai với `ADMIN` đã là 409 theo quy tắc 3 (ô của `ADMIN` chỉ có `SUBMITTED`); với `WARD_OFFICER` thì chưa rõ 400 hay 409.
- **Thay bằng:** "Thiếu `ownerOfficer` thì lệnh trả 400. Đầu vào có `ownerOfficer` khi Nhóm không ở `SUBMITTED` trả 409 với mã `INVALID_STATE`. Mỗi điều có một test từ chối."
- **Nhận xét 2:** dòng 179 đặt việc kiểm "`ownerOfficer` là tài khoản `WARD_OFFICER` không bị khóa (FR-16)" trong `receiveStep`. `transferOwner` cũng đặt `ownerOfficer` nhưng không qua bước này (`prd.md` dòng 554, 555).
- **Thêm vào dòng `transferOwner` của bảng (130), cột Nguồn:** "FR-18; kiểm `ownerOfficer` mới như `receiveStep` (AD-7 quy tắc 9)".

### P11. Câu mở mục "Rủi ro và điểm cần kiểm" nói rộng hơn bản ghi spike một chút

- **Mức:** thấp. **Độ tin cậy:** trung bình.
- **Spine dòng 778:** "Spike Zalo (Epic 0, story 0.1 đến 0.3) chạy ngày 22/11/2026 trên một máy iPhone 13 (iOS 18.7), bản Development".
- **Nguồn:** `KET-QUA.md` dòng 18 ghi iPhone 13 cho story 0.1. Dòng 49 (story 0.2) và dòng 78, 81 (story 0.3) còn để trống ô điện thoại và ngày chạy; story 0.3 mới chạy trên máy dev và deploy (dòng 100 đến 102).
- **Thay bằng:** "Spike Zalo (Epic 0): story 0.1 và 0.2 chạy ngày 22/11/2026 trên một máy iPhone 13 (iOS 18.7), bản Development; story 0.3 mới chạy trên máy dev và deploy được bản Development, chưa chạy trên điện thoại. Chưa có quan sát trên Android."

## Điều đã kiểm và không thấy vấn đề

- Mã 403, 404, 409 ở AD-4 quy tắc 3 khớp dòng "Lỗi" của Conventions (443), AD-2 quy tắc 5 (96), AD-7 quy tắc 5 và 7 (175, 177). Nhóm `MERGED` luôn ngoài phạm vi của `WARD_OFFICER` (Nhóm nguồn khi gộp luôn `SUBMITTED`), nên 404 và `GROUP_MERGED` không tranh nhau.
- AD-4 quy tắc 5 (hai route cho một lệnh) khớp dòng Route đã sửa (442), AD-2 quy tắc 1, 3, 4 và AD-3 quy tắc 1. Module của route khớp bảng Capability dòng 4 và 12. `raiseHazard` còn route thứ ba dưới `/assignee`; dòng 442 đã che.
- Danh sách lệnh dưới bảng (dòng 142) cộng với bảng phủ đủ 34 lệnh ở Structural Seed (653 đến 655); không lệnh nào bị bỏ sót.
- `receiveStep` không đụng `applyAnalysis` (AD-12) và khớp AD-18 quy tắc 3, 4.
- M13, M14, M15 khớp mục 5, 7, 9 của báo cáo validate; M15 ghi rõ nguồn chưa được tra lại. M16 khớp hai thẻ `[ASSUMPTION]` ở dòng 121 và 132.
- `deferred-work.md` dòng 23 đúng như dòng S6 trích.
