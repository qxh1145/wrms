# Sổ tài khoản nền tảng, người giữ khóa và ngân sách môi trường `demo`

> **Quy tắc bảo mật (AD-26, Story 0.16):** Không ghi email, số điện thoại, mật khẩu, token hoặc khóa mã hóa vào file này hay bất kỳ file nào trong repo. Môi trường `pilot` nằm ngoài phạm vi triển khai và sử dụng tài khoản, DB, kho ảnh, secret hoàn toàn tách biệt khi phường phê duyệt.

## 1. Tài khoản nền tảng cho `demo` (theo AD-26 quy tắc 6, chốt 27/11/2026)

| Nền tảng | Chủ sở hữu & quyền thanh toán | Quản trị viên (4 thành viên còn lại) | Ghi chú |
| --- | --- | --- | --- |
| **Zalo App** (Mini App) | Quân (`Owner`) | Bốn thành viên còn lại của nhóm (`Admin`) | Chỉ dùng cho bản Development/Testing của `demo` |
| **Google Cloud** (dự án của Firebase) | Quân (`Owner` & `Billing`) | Bốn thành viên còn lại của nhóm (`Admin`) | Chỉ Quân giữ quyền thanh toán và đặt ngân sách/cảnh báo. Không dùng Google Maps Platform từ 29/12/2026 (chốt, quyết định 63) |
| **VietMap** (đổi tọa độ thành địa chỉ) | `PENDING` | `PENDING` | Chưa có tài khoản; chủ tài khoản chưa chốt (M4). Khóa chỉ đặt ở backend |
| **Firebase** (FCM HTTP v1) | Quân (`Owner`) | Bốn thành viên còn lại của nhóm (`Admin`) | Tách riêng với `pilot` |

## 2. Ngân sách và cảnh báo chi phí GCP

Từ 29/12/2026 Google Cloud chỉ phục vụ Firebase, không còn Google Maps Platform. Mục này chỉ bắt buộc khi dự án có bật thanh toán.

- **Trạng thái:** `PENDING`
- **Ngày cấu hình thật trên Google Cloud:** `PENDING` (acceptance ngân sách/cảnh báo GCP chưa đạt cho tới khi Quân cấu hình hạn mức và cảnh báo chi phí thật trên Google Cloud và ghi ngày thực tế tại đây)

## 3. Người giữ khóa sao lưu mã hóa (AD-26 quy tắc 3, quyết định 13/12/2026)

BACKUP_KEY_HOLDERS_STATUS: PENDING

- **Người giữ khóa 1:** `PENDING`
- **Người giữ khóa 2:** `PENDING`
- **Trạng thái:** Chưa chỉ định đủ hai người giữ khóa. Script `deploy/backup.sh` chặn tạo mới hoặc xóa snapshot cho tới khi nhóm chỉ định hai người giữ khóa, cập nhật `BACKUP_KEY_HOLDERS_STATUS: DESIGNATED` (kèm tên hai người giữ khóa, không ghi email/SĐT) và truyền `CFRMS_BACKUP_KEY_HOLDER_1`, `CFRMS_BACKUP_KEY_HOLDER_2`.

## 4. Nhật ký diễn tập sao lưu và khôi phục

| Ngày | Phạm vi | Kết quả | Ghi chú |
| --- | --- | --- | --- |
| `PENDING` | Diễn tập thật `backup.sh` + `restore.sh` trên dữ liệu mẫu (PostgreSQL + kho ảnh + purge trước khi mở API) | `PENDING` | Chưa thực hiện được vì chưa có hạ tầng VPS/`RESTIC_REPOSITORY` và chưa chỉ định hai người giữ khóa. Kiểm thử script với mock CLI chạy qua `scripts/ci/test-deploy-scripts.sh`. |
