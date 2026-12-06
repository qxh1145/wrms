# Kế hoạch Sprint 2 (07/12 – 20/12/2026)

Nguồn: Jira `SCRUM Sprint 1` (đọc ngày 06/12/2026), `epics.md` (thứ tự làm và dòng "Cần:" của từng story), lịch đợt ở `report2-sec1.3-sec3.md`, `deferred-work.md`.

## Quyết định ngày 06/12/2026

- Server tạm chạy trên máy local. Triển khai VPS làm sau, nên Story 0.16 ra khỏi Sprint 2.
- S6 (Google Maps trong webview Zalo) chạy sau.
- Cấp quyền dự án Firebase làm sau.
- Story mới (Epic 1) chưa phân người; người phân công sẽ gán sau.

## Mục tiêu

Xong đợt 1 trên môi trường `local`: Epic 0, trừ Story 0.16 và 0.17. Điều kiện xong: ba client (web, Mini App, app mobile) gọi được backend chạy trên máy local, trình diễn cho giảng viên ở sprint review.

Báo cáo 2 ghi đợt 1 gồm cả môi trường `demo` trên VPS. Vì 0.16 dời lại, nhóm cần báo giảng viên và sửa dòng đợt 1 trong báo cáo 2.

Hạn đợt 1 là 20/12/2026, trùng ngày cuối sprint. Vì vậy 7 story chuyển từ Sprint 1 được ưu tiên trước. Sprint 2 cũng kéo sớm Epic 1 (3 story cam kết, 8 story làm thêm) để giảm tải cho Sprint 3–4 (đợt 2 có 21 story).

## Năng lực

Có 5 người và 10 ngày làm việc (07/12 – 18/12). Sprint 1 xong 8/16 story. Sprint 2 cam kết 10 story: 7 story chuyển từ Sprint 1 (3 story chỉ còn bước review) và 3 story Epic 1. Có thêm 8 story Epic 1 làm nếu còn sức.

## Cam kết: 7 story chuyển từ Sprint 1

| Story | Jira | Trạng thái 06/12 | Người làm | Người review | Cần story chưa xong | Mốc merge |
| --- | --- | --- | --- | --- | --- | --- |
| 0.9 Cấu hình, dữ liệu mặc định, lịch làm việc, file ranh giới | SCRUM-20 | In Review | Trần Đức | Võ Nhật Duy | không | 08/12 |
| 0.14 Vỏ app mobile Flutter | SCRUM-25 | In Review | Quỳnh Châu Nguyễn | Nguyễn Tiến Dũng | không | 08/12 |
| 0.15 Khung AI Module và hợp đồng backend–AI | SCRUM-26 | In Review | Nguyễn Tiến Dũng | Võ Nhật Duy | không | 08/12 |
| 0.10 Tải ảnh lên, tải xuống có chữ ký | SCRUM-21 | In Progress | Trần Đức | Võ Nhật Duy | 0.9 | 10/12 |
| 0.13 Vỏ Zalo Mini App | SCRUM-24 | In Progress | Quỳnh Châu Nguyễn | Trần Anh Quân | 0.9 | 11/12 |
| 0.12 Vỏ web | SCRUM-23 | To Do | Nguyễn Tiến Dũng | Quỳnh Châu Nguyễn | 0.9 | 11/12 |
| 0.11 Thông báo, tác vụ nền, đẩy FCM | SCRUM-22 | In Progress | Võ Nhật Duy | Trần Đức | 0.9, 0.10 | 15/12 |

Người làm lấy theo Jira. Mỗi người làm có một người review khác, để không ai tự duyệt code của mình.

## Ra khỏi Sprint 2

| Story | Jira | Lý do | Làm lại khi |
| --- | --- | --- | --- |
| 0.16 Môi trường `demo`, triển khai, sao lưu | SCRUM-27 | Server tạm chạy local; VPS làm sau | Nhóm chốt phần còn mở của M3: nhà cung cấp VPS, cấu hình, tên miền, hai người giữ khóa sao lưu, nơi đặt bản sao lưu ngoài máy chủ. Story 2.6 (địa chỉ từ tọa độ) cần `demo` |

## Đường găng

- Chuỗi 1: 0.9, rồi 0.10, rồi 0.11.
- Chuỗi 2: 0.9, rồi 0.12 và 0.13, rồi chạy thử ba client với backend local.
- Review 0.9 phải xong trong ngày 08/12. Nếu 0.9 trễ thì cả sprint trễ theo.
- Story 0.11 cần bảng `image` của 0.10. Duy làm trước phần `core/notification` và `jobs/`. Phần dọn ảnh chưa gắn làm sau khi 0.10 merge.

## Lịch

**Tuần 1 (07–11/12)**

- 08/12: đóng review 0.9, 0.14, 0.15.
- 10/12: merge 0.10.
- 11/12: merge 0.12 và 0.13.

**Tuần 2 (14–18/12)**

- 15/12: merge 0.11.
- 16–17/12: chạy thử web, Mini App và app mobile cùng gọi backend trên máy local. Ngày 17/12 là ngày đệm.
- 18/12: sprint review với giảng viên. Sau đó làm retrospective Epic 0 (tùy chọn).

## Epic 1 kéo vào Sprint 2

Sau khi 0.16 ra khỏi sprint, nhóm còn khoảng 28 ngày-người rảnh:

| Người | Rảnh từ |
| --- | --- |
| Trần Anh Quân | 08/12 (không còn story cam kết, chỉ review 0.13) |
| Trần Đức | sau 0.10 (10/12) |
| Quỳnh Châu Nguyễn | sau 0.13 (11/12) |
| Nguyễn Tiến Dũng | sau 0.12 (11/12) |
| Võ Nhật Duy | sau 0.11 (15/12) |

Giới hạn thật là chuỗi phụ thuộc, không phải số người. Hầu hết màn hình của Epic 1 cần Story 1.3 (đăng nhập web), và 1.3 cần vỏ web 0.12 (11/12). Vì vậy nhóm làm phần backend trước, rồi làm màn hình khi 1.3 merge. Người làm gán sau.

**Cam kết thêm (3 story).** Một người có thể bắt đầu ngay ngày 08/12, nên ba story này làm kịp.

| Story | Bắt đầu sau | Ghi chú |
| --- | --- | --- |
| 1.1 Nạp danh mục và Đơn vị xử lý mặc định | 0.9 | Chỉ backend; dùng cơ chế dữ liệu mặc định của 0.9 |
| 1.2 Tạo Admin đầu tiên khi cài hệ thống | 0.9 | Chỉ backend; bảng `credential` trong `core/auth` (0.7) |
| 1.3 Đăng nhập và đăng xuất trên web | 0.12, 1.2 | Mục tiêu merge 14/12. Mở đường cho các màn hình Admin và cho 1.8 |

**Làm thêm nếu còn sức (8 story).** Làm theo thứ tự. Phần backend của mỗi story bắt đầu được trước khi 1.3 merge.

| Thứ tự | Story | Bắt đầu sau | Ghi chú |
| --- | --- | --- | --- |
| 1 | 1.4 Admin tạo và sửa tài khoản cán bộ | 1.3 | 1.5 và 1.6 cần story này |
| 2 | 1.8 Người dân vào Mini App bằng tài khoản Zalo | 1.3 (`GET /me`), 0.13 | Mở đường cho 1.9 và cả Epic 2 |
| 3 | 1.12 Admin quản lý Đơn vị xử lý | 1.1, 1.3 | Dùng cột `hiddenAt` của 1.1 |
| 4 | 1.11 Admin quản lý Lĩnh vực và Loại phản ánh | 1.1, 1.3 | Dùng cột `hiddenAt` của 1.1 |
| 5 | 1.13 Admin xem và sửa setting | 1.3 | 2.1 cần story này |
| 6 | 1.5 Admin khóa, mở khóa, đặt lại mật khẩu | 1.4 | Tiêu chí số Nhóm còn phụ trách kiểm ở đợt 3 (cần 4.11) |
| 7 | 1.6 Đăng nhập và đăng xuất trên app mobile | 1.3, 1.4, 0.14 | Đăng ký token FCM chờ quyền Firebase |
| 8 | 1.9 Người dân đăng ký tài khoản bằng số điện thoại | 1.8 | Kiểm lại `maskInfo` của spike 0.2 |

**Để lại Sprint 3:**
- 1.7 cần 1.6.
- 1.10 cần 1.7 và 1.9.
- 1.14 cần Epic 4 và Epic 6, làm ở đợt 4.

Trên Jira (06/12/2026), Epic 1 là `SCRUM-28`. Các story có nhãn `sprint2-cam-ket` hoặc `sprint2-lam-them`:
- 1.1 `SCRUM-29`, 1.2 `SCRUM-30`, 1.3 `SCRUM-31`
- 1.4 `SCRUM-32`, 1.8 `SCRUM-33`, 1.12 `SCRUM-34`, 1.11 `SCRUM-35`
- 1.13 `SCRUM-36`, 1.5 `SCRUM-37`, 1.6 `SCRUM-38`, 1.9 `SCRUM-39`

## Việc hoãn lại và điểm còn mở

| Việc | Xử lý |
| --- | --- |
| S6 (Google Maps trong webview Zalo) ghi "Chưa chạy" trong `spikes/zalo-login/KET-QUA.md`, dù Story 0.3 đã đóng | Hoãn. Phải chạy trước Story 2.3 (ghim vị trí, đợt 2) |
| Nguồn tile cho phương án dự phòng Leaflet | Chỉ chọn nếu S6 không đạt |
| S7: Mini App dùng gói `workspace:*` khi `zmp build` và `zmp deploy` | Kiểm trong 0.13, vì vỏ Mini App import `packages/api-client` (0.6). Ghi kết quả vào `deferred-work.md` |
| Xin Zalo duyệt quyền `getPhoneNumber`, `getLocation` | Không chặn đợt 1 và 2, vì môi trường thử dùng tài khoản Developer. Cần chốt đơn vị đứng tên xác thực Mini App |
| `maskInfo` của spike 0.2 có thể để lọt số điện thoại hoặc tọa độ | Không làm trong Sprint 2. Kiểm lại khi viết Story 1.9 |
| Selftest còn thiếu ca kiểm ở spike 0.1 và 0.2 | Không làm. Đây là code spike, không vào sản phẩm |

## Rủi ro

- **Firebase chưa cấp quyền.** Story 0.11 (đẩy FCM) và 0.14 (lấy token FCM) cần dự án Firebase. Tiêu chí về FCM của hai story này chỉ kiểm được sau khi Quân cấp quyền, hoặc khi Quân tự chạy phần kiểm đó. Nếu chưa kiểm được trước 18/12, hai story để ở review hoặc tách tiêu chí FCM ra story sau.
- **Điện thoại thật gọi backend local.** Mini App và app mobile chạy trên điện thoại phải gọi tới được máy local (cùng mạng LAN, hoặc tunnel HTTPS nếu Zalo đòi HTTPS). 0.13 và 0.14 ghi lại cách làm để cả nhóm chạy thử giống nhau.
- Nếu 0.12 hoặc 0.13 trễ quá 14/12, buổi review 18/12 sẽ thiếu client. Dũng và Châu báo trong daily trước 12/12 nếu thấy sẽ trễ.
