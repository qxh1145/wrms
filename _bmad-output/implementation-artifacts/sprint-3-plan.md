# Kế hoạch Sprint 3 (21/12/2026 – 03/01/2027)

Nguồn: Jira dự án `SCRUM` (đọc ngày 21/12/2026), PR đang mở trên GitHub, `origin/develop` ngày 21/12/2026, `epics.md` (dòng "Cần:" và "Cần chốt:" của từng story), lịch đợt ở `report2-sec1.3-sec3.md`, `epic-0-retro-2026-12-14.md`, `deferred-work.md`.

## Quyết định ngày 21/12/2026

- Mỗi người làm 14 ngày, gồm cả cuối tuần và ngày 01/01.
- Retro Epic 0: Sprint 3 cam kết A1, A2, A3, A5. CI không cần xanh. Vì vậy:
  - A1 chỉ cần ba workflow đăng ký được và chạy được trên GitHub. Không bắt buộc kết quả xanh.
  - A2 bật branch protection cho `develop`: bắt buộc có review và cấm merge khi còn `CHANGES_REQUESTED`. Không đặt check CI bắt buộc, vì CI chưa cần xanh.
  - A8 bỏ ý "Định nghĩa xong cần link CI xanh". Phần còn lại của A8 vẫn áp dụng: mỗi story có file story hoặc link PR, và `sprint-status.yaml` cập nhật khi merge.
  - A7 vẫn áp dụng: PR Epic 2 chạm bảng `image` phải chạy `mvnw verify` cục bộ và dán kết quả vào PR.
- Epic 2: cam kết 2.1 đến 2.6. Làm thêm 2.7 và 2.8. Sửa ngày 21/12: ban đầu chỉ cam kết 2.1–2.4, nhưng Sprint 2 xong 14 story trong 10 ngày, nên 11 story cho 14 ngày là quá ít.
- Người rảnh ngoài chuỗi Epic 2 kéo sớm story đợt 3 không cần Phản ánh có sẵn: 9.1, rồi 4.1 và 9.2 sau khi 2.4 merge.
- Story 3.2 và 3.5 (dataset, huấn luyện YOLOv8n) làm song song, ngoài cam kết. Không tính vào mục tiêu sprint.

## Mục tiêu

Người dân gửi được một phản ánh có ảnh và vị trí từ Mini App, trên môi trường `demo`. Trình diễn cho giảng viên ở sprint review.

Đợt 2 (Sprint 3–4, hạn 17/01/2027) gồm Epic 1 và Epic 2. Sprint 3 khép phần Epic 1 thuộc đợt 2 và làm 6/8 story Epic 2. Nếu xong cả 2.7 và 2.8 thì đợt 2 xong ngay trong Sprint 3, và Sprint 4 dùng để ổn định và kéo sớm đợt 3. Đợt 3 có Tết trong Sprint 6, nên làm trước được phần nào thì đỡ phần đó.

## Trạng thái đầu sprint

Lấy theo Jira và GitHub ngày 21/12/2026.

- Epic 0: xong cả 16 story trên Jira, gồm 0.16 (môi trường `demo`, PR #36). Còn 0.17, làm ở đợt cuối.
- Epic 1 đã xong: 1.1, 1.2, 1.3, 1.4, 1.12, 1.13.
- Epic 1 chuyển từ Sprint 2: xem bảng dưới.
- Sprint 2 cam kết 3 story Epic 1 và xong cả 3. Trong 8 story làm thêm, xong 3 (1.4, 1.12, 1.13). Story 1.8 ghi Done trên Jira nhưng PR #33 vẫn mở.

**Tracking đang lệch nhau.** `sprint-status.yaml` trong repo còn ghi 0.11, 0.13, 0.14 ở `review` và 0.16 ở `backlog`, trong khi Jira ghi Done. `develop` trên máy Quân cũng chậm hơn `origin/develop` (thiếu merge của 0.16, 1.12, 1.13). Ngày 21/12 cần đồng bộ `sprint-status.yaml` với Jira (A8). Đã làm ngày 21/12: kéo `develop` về bằng `origin/develop`, `sprint-status.yaml` khớp Jira (1.8 để `review` tới khi PR #33 merge).

## Năng lực

5 người × 14 ngày = khoảng 70 ngày-người.

Sprint 2 có 10 ngày làm việc, cam kết 10 story và xong 14 story trên Jira (0.9–0.16, 1.1–1.4, 1.12, 1.13). Theo tốc độ đó, 14 ngày làm được khoảng 18–20 story. Sprint 3 cam kết 13 story. Trong đó 3 story gần xong (1.8 chờ merge, 1.5 và 1.6 đang review), nên phần việc mới là 10 story. Mức cam kết thấp hơn tốc độ vì hai lý do:
- Story Epic 2 nặng hơn story Epic 1: lệnh `submitReport` trong `core/lifecycle`, các luồng Mini App có ảnh và bản đồ.
- Giới hạn thật là chuỗi phụ thuộc của Epic 2, không phải số người. Hầu hết story Epic 2 cần 1.9, và 2.3 phải chạy S6 trước khi viết màn hình ghim. Thêm người vào chuỗi không làm chuỗi ngắn lại. Người rảnh nhận việc ngoài chuỗi (xem "Làm thêm").

Quỳnh Châu Nguyễn đang giữ ba story chuyển sang: 1.6, 1.9, 1.11. Trong đó 1.9 nằm trên đường găng. Nên chuyển 1.11 cho người khác nếu Châu chưa làm xa.

## Cam kết

### Chuyển từ Sprint 2 (5 story)

| Story | Jira | Trạng thái 21/12 | Người làm | PR | Cần story chưa xong | Mốc merge |
| --- | --- | --- | --- | --- | --- | --- |
| 1.8 Người dân vào Mini App bằng tài khoản Zalo | SCRUM-33 | Done trên Jira, PR còn mở | Võ Nhật Duy | #33 | không | 21/12 |
| 1.5 Admin khóa, mở khóa, đặt lại mật khẩu | SCRUM-37 | In Review | Võ Nhật Duy | #40 | không | 22/12 |
| 1.6 Đăng nhập và đăng xuất trên app mobile | SCRUM-38 | In Review | Quỳnh Châu Nguyễn | #39 | không | 22/12 |
| 1.9 Người dân đăng ký bằng số điện thoại | SCRUM-39 | In Progress | Quỳnh Châu Nguyễn | — | 1.8 | 23/12 |
| 1.11 Admin quản lý Lĩnh vực và Loại phản ánh | SCRUM-35 | In Progress | Quỳnh Châu Nguyễn | — | không | 24/12 |

Ghi chú:
- 1.8: kiểm vì sao Jira ghi Done khi PR #33 chưa merge. Merge PR hoặc trả Jira về In Review.
- 1.5: tiêu chí số Nhóm còn phụ trách kiểm ở đợt 3 (cần 4.11).
- 1.6: A9 (chuyển `/config` sang `ConfigApi` sinh) làm trong story này. Đăng ký token FCM vẫn chờ quyền Firebase.
- 1.9: kiểm lại `maskInfo` của spike 0.2 trước khi merge (Sprint 2 đã hoãn việc này về 1.9).

### Epic 1 còn lại của đợt 2 (2 story)

| Story | Bắt đầu sau | Mốc merge | Ghi chú |
| --- | --- | --- | --- |
| 1.7 Cán bộ đổi mật khẩu và sửa hồ sơ | 1.6 | 27/12 | Chủ của `PATCH /me`. Cần chốt trường hồ sơ cán bộ (story đang hiểu: chỉ họ tên) |
| 1.10 Người dân xem và sửa hồ sơ | 1.7, 1.9 | 30/12 | Chỉ thêm màn hình Mini App. Cần chốt trường hồ sơ Người dân |

1.14 không thuộc đợt 2. Story này cần Epic 4 và Epic 6, làm ở đợt 4.

### Action item của retro Epic 0 (4 item)

| Item | Việc | Người làm | Mốc | Vì sao trong Sprint 3 |
| --- | --- | --- | --- | --- |
| A1 | Sửa lỗi "workflow file issue" để ba workflow đăng ký và chạy được. Không cần xanh | duynhatvo05, qxh1145 | 22/12 | Không có CI thì A7 là cách kiểm duy nhất |
| A2 | Branch protection cho `develop`: bắt buộc review, cấm merge khi còn `CHANGES_REQUESTED`. Repo private cần công khai hoặc nâng gói mới bật được | qxh1145 | 22/12 | Retro F2: đã có PR merge khi còn yêu cầu sửa |
| A3 | Hợp đồng `POST /uploads`: `source` bắt buộc, schema enum `ImageSource`, một cách truyền cho ba client, web bỏ kiểu tự khai | DucNoob05 | 23/12 | Story 2.2 và 2.4 tải ảnh qua đường này |
| A5 | Hòa giải `X-App-Version` cho web: thêm header, hoặc sửa quy ước chỉ áp cho Mini App và app mobile | NTD0411, qxh1145 | 24/12 | Việc nhỏ, tránh lệch quy ước khi Epic 2 thêm endpoint |

Các item còn mở, không cam kết:
- A4 (hàng đợi mobile giữ lệnh 4xx ở `failed`): làm khi đụng hàng đợi mobile, muộn nhất ở Epic 8.
- A6 (kiểm trên thiết bị: FCM thật, Mini App trên điện thoại): chờ M6 và hạn mức Zalo.
- A7, A8: là quy tắc làm việc, áp dụng suốt sprint (xem phần quyết định).
- A9: làm trong 1.6.

### Epic 2 (6 story)

Người sở hữu Epic 2 là "A" theo `epics.md`. Người làm gán sau.

| Story | Bắt đầu sau | Mốc merge | Ghi chú |
| --- | --- | --- | --- |
| 2.1 Đồng ý xử lý dữ liệu cá nhân | 1.8, 1.13 (đã xong) | 26/12 | Bắt đầu được ngay 21/12. Bảng `consent` (`modules/submission`). Cấp hàm kiểm cho 2.4 và 2.8 |
| 2.2 Chọn Loại phản ánh, nhập mô tả, thêm ảnh | 1.9, A3 | 29/12 | Nén ảnh tối đa 2 MB. Chạm bảng `image` nên áp A7 |
| 2.3 Ghim vị trí trên bản đồ trong ranh giới phường | S6 | 29/12 | Trễ mốc (sửa 29/12). S6 là việc đầu tiên của story. Xem phần đường găng |
| 2.4 Gửi phản ánh | 1.9, 2.1 (và 2.2, 2.3 để có luồng đủ) | 31/12 | Lệnh `submitReport` trong `core/lifecycle`: chủ epic viết, gửi PR cho người sở hữu `core/lifecycle`. Chạm bảng `image` nên áp A7. Vị trí nhập tay gọi VietMap ngay trong story này (sửa 29/12), nên cần khóa VietMap trước khi thử trên `demo` |
| 2.5 Gửi lại không tạo trùng và kiểm ảnh tải lên | 2.4 | 02/01 | Idempotency của 0.8. Phần backend viết song song với 2.4 |
| 2.6 Địa chỉ từ tọa độ, màn hình xác nhận, thời gian nhận | 2.4, 0.16 (đã xong) | 02/01 | VietMap qua `integrations/map` (dựng ở 2.4), chạy trên `demo`. Cần chốt thời hạn gọi VietMap (mặc định 2 giây) |

Tổng cam kết: 13 story (5 chuyển từ Sprint 2, 2 Epic 1, 6 Epic 2) và 4 action item của retro.

## Làm thêm nếu còn sức

**Epic 2 (2 story).** Xong cả hai thì đợt 2 xong trong Sprint 3.

| Thứ tự | Story | Bắt đầu sau | Ghi chú |
| --- | --- | --- | --- |
| 1 | 2.7 Lấy vị trí từ GPS và EXIF của ảnh | 2.3 | Kết quả S2, S10 của spike 0.2. Nằm ngoài chuỗi 2.4, nên bắt đầu được từ 29/12 |
| 2 | 2.8 Giữ bản nháp và gửi lại khi mất mạng | 2.4, 2.5, 2.6 | Cuối chuỗi, chỉ còn 03/01. Dùng khung hàng đợi gửi lại của 0.13. Đã chốt 24/12: giữ bản nháp tối đa 24 giờ. Còn xác nhận thời hạn giữ ảnh chưa gắn (đang đặt 72 giờ) |

**Kéo sớm đợt 3 (3 story).** Cho người không có việc trên chuỗi Epic 2. Làm theo thứ tự.

| Thứ tự | Story | Bắt đầu sau | Ghi chú |
| --- | --- | --- | --- |
| 1 | 9.1 Cơ chế câu chữ thông báo theo từng tiền tố | 0.11 (đã xong) | Bắt đầu được ngay. `epics.md` ghi "làm đầu đợt 3", và 9.3 cần story này |
| 2 | 4.1 Xem Hàng chờ theo Nhóm phản ánh | Epic 2 (cần `report_group` của 2.4) | Bắt đầu sau 31/12. Mở đường cho cả Epic 4 |
| 3 | 9.2 Xem danh sách và chi tiết phản ánh của mình | Epic 2 (cần `report` của 2.4) | Bắt đầu sau 31/12. Mini App |

Không kéo sớm Epic 3 (trừ 3.2 và 3.5 đang làm): mọi story còn lại cần 3.1, mà 3.1 cần Epic 2.

## Đường găng

- Chuỗi 1 (dài nhất): 1.8, rồi 1.9, rồi 2.2 và 2.4, rồi 2.5 và 2.6, rồi 2.8. Story 1.9 trễ thì cả Epic 2 trễ. Story 2.4 trễ quá 31/12 thì 2.5 và 2.6 không kịp.
- Chuỗi 2: 2.3 (chạy S6 trước), rồi 2.7.
- Chuỗi 3: A3, rồi 2.2.
- Chuỗi 4: 2.1, rồi 2.4.

**S6 chưa chạy (sửa 29/12/2026).** Không lấy được Google Maps API, nên bản đồ đổi sang MapLibre và VietMap (`sprint-change-proposal-2026-12-29.md`). S6 nay kiểm MapLibre trong webview Zalo, là việc đầu tiên của Story 2.3.
- S6 đạt: làm 2.3 với MapLibre.
- S6 không đạt: dùng Leaflet 1.9.4 cùng `protomaps-leaflet`, đọc cùng file bản đồ, chỉ trong `apps/mini-app`.
- Cả hai cách đều lệch đơn đăng ký (Google Maps), nên phải báo GVHD và ghi ngày báo.
- Story 2.3 trễ mốc 29/12 vì lý do trên. Mốc mới do nhóm đặt trong daily. Phần backend của 2.4 không cần chờ 2.3.

## Điểm cần chốt trước khi làm story

Nhóm chốt trong daily 21–22/12. Chưa chốt thì story làm theo cách "đang hiểu" ghi trong `epics.md`.

| Story | Điểm cần chốt |
| --- | --- |
| 2.1 | Có đưa bước đồng ý lên trước bước đăng ký (1.9) và bước thêm ảnh (2.2) không. Hiện số điện thoại và ảnh tới trước bước đồng ý |
| 2.1 | Nội dung đồng ý có nêu bản sao lưu giữ thêm 14 ngày không (M9) |
| 2.2, 2.4 | Đã chốt 24/12: mô tả không bắt buộc, tối đa 300 từ. Còn: cách đếm từ; có lưu chữ vị trí nhập tay không |
| 2.6 | VietMap có cho lưu địa chỉ không (M4). Thời hạn gọi VietMap (mặc định 2 giây) và số lần đo tối thiểu (20) |
| 2.8 | Đã chốt 24/12: giữ bản nháp tối đa 24 giờ. Còn: xác nhận thời hạn giữ ảnh chưa gắn (đang đặt 72 giờ; AD-14 đòi không ngắn hơn 24 giờ) |
| 2.3 | Đã chốt 24/12: khi bản đồ không tải được và chưa có tọa độ, Người dân nhập vị trí bằng chữ để gửi |
| 1.7 | Đã chốt 24/12: các trường của hồ sơ cán bộ (quyết định 66). Còn: trường nào tự sửa được |
| 1.10 | Đã chốt 24/12: các trường của hồ sơ Người dân (quyết định 66). Còn: trường nào tự sửa được, đổi số điện thoại thế nào |

## Lịch

**Tuần 1 (21–27/12)**

- 21/12: đồng bộ `sprint-status.yaml` với Jira. Đẩy Epic 2 lên Jira (và 4.1, 9.1, 9.2). Xử lý PR #33 (1.8). Bắt đầu S6, 2.1 và 9.1.
- 22/12: merge 1.5, 1.6. Xong A1, A2.
- 23/12: merge 1.9. Xong A3. Có kết quả S6.
- 24/12: merge 1.11. Xong A5.
- 26/12: merge 2.1.
- 27/12: merge 1.7.

**Tuần 2 (28/12/2026 – 03/01/2027)**

- 29/12: merge 2.2, 2.3. Bắt đầu 2.7.
- 30/12: merge 1.10.
- 31/12: merge 2.4. Bắt đầu 4.1 và 9.2 nếu có người rảnh.
- 01/01: chạy thử luồng gửi phản ánh trên `demo` bằng Mini App. Merge 2.7 nếu kịp.
- 02/01: merge 2.5, 2.6.
- 03/01: merge 2.8 nếu kịp. Sprint review với giảng viên (nhóm chốt ngày với GVHD nếu 03/01 không hợp). Sau đó lập kế hoạch Sprint 4.

Lịch tuần 2 không còn ngày đệm. Nếu 2.4 trễ, ưu tiên 2.5 và 2.6 (cam kết), bỏ 2.8 và các story kéo sớm.

## Jira

Đẩy lên ngày 21/12/2026. Story là Task, nhãn `sprint3-cam-ket` hoặc `sprint3-lam-them`. Story mới chưa gán người.

Board: "SCRUM Sprint 2" (id 34) đóng ngày 21/12; "SCRUM Sprint 3" (id 36, 21/12/2026 – 03/01/2027) bắt đầu cùng ngày, gồm 17 story bên dưới. Story 1.8 (`SCRUM-33`) Done trên Jira nên ở lại Sprint 2, dù PR #33 còn mở.

- Epic 2 `SCRUM-40`: 2.1 `SCRUM-43`, 2.2 `SCRUM-44`, 2.3 `SCRUM-45`, 2.4 `SCRUM-46`, 2.5 `SCRUM-47`, 2.6 `SCRUM-48` (cam kết); 2.7 `SCRUM-49`, 2.8 `SCRUM-50` (làm thêm)
- Epic 4 `SCRUM-41`: 4.1 `SCRUM-52` (làm thêm)
- Epic 9 `SCRUM-42`: 9.1 `SCRUM-51`, 9.2 `SCRUM-53` (làm thêm)
- Story chuyển từ Sprint 2 giữ mã cũ: 1.5 `SCRUM-37`, 1.6 `SCRUM-38`, 1.8 `SCRUM-33`, 1.9 `SCRUM-39`, 1.11 `SCRUM-35`.
- Epic 1 thêm ngày 21/12: 1.7 `SCRUM-54`, 1.10 `SCRUM-55` (cam kết).

## Việc nền ngoài cam kết

| Story | Trạng thái | Ghi chú |
| --- | --- | --- |
| 3.2 Chốt giấy phép dataset và bộ ảnh đánh giá | in-progress | Chưa có trên Jira. Đẩy lên khi đẩy Epic 3 |
| 3.5 Huấn luyện model nhận diện loại rác | in-progress | PR #27 đến #32 đã merge. Người làm vẫn nhận story Epic 2 khi đường găng cần |

## Rủi ro

- **S6 không đạt.** 2.3 và 2.7 chậm vì Mini App phải chuyển sang Leaflet cùng `protomaps-leaflet` (sửa 29/12). Chạy S6 ngay ngày đầu của 2.3 để còn thời gian.
- **Châu giữ nhiều story.** 1.6, 1.9, 1.11 cùng một người, trong đó 1.9 nằm trên đường găng.
- **Không có CI xanh.** Lỗi hồi quy chỉ lộ ra khi người review chạy test cục bộ. A7 bắt buộc với PR chạm bảng `image`. Nên áp cho cả PR chạm `core/lifecycle` (2.4).
- **Branch protection cần đổi gói.** A2 không bật được trên repo private gói miễn phí. Nếu chưa công khai repo, nhóm tự giữ quy tắc "không merge khi còn yêu cầu sửa".
- **Lịch nghỉ lễ.** Kế hoạch tính 14 ngày làm việc. Ai nghỉ Giáng sinh hoặc 01/01 thì báo trong daily để dời mốc merge.
- **Điện thoại thật gọi `demo`.** Trình diễn cần Mini App trên điện thoại gọi được `demo` qua HTTPS. Kiểm trước 02/01.
