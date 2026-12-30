# apps/mobile

Vỏ Flutter cho Cán bộ phòng ban (`TASK_ASSIGNEE`). Android trước. Nằm ngoài workspace pnpm.

## Story 0.14 — phạm vi

Lớp vỏ: HTTP (`Authorization: Bearer`, `X-Client: mobile`, `X-App-Version`), `flutter_secure_storage`, 426 force-update, enum lạ → `UNKNOWN`, FCM hook + đăng ký giả, hàng đợi `Idempotency-Key`, `uploadImage`, camera/GPS/nén ≤ 2 MB (A4), mục Giới thiệu từ `/config`.

Không gồm: màn Nhiệm vụ; đăng nhập thật + ghi `device_token` (Story **1.6**); màn chụp / nộp Minh chứng (Story **8.1**).

## Flutter pin (R2)

- FVM: `.fvmrc` → **3.50.0** (Dart 3.14).
- CI: `subosito/flutter-action` cùng bản.

```bash
# từ apps/mobile
fvm use
fvm flutter pub get
fvm flutter analyze
fvm flutter test
fvm flutter build apk
```

## Generated API client (Story 0.6)

- `lib/api/generated` (OpenAPI Generator `dart-dio`, `enumUnknownDefaultCase=true`).
- Enum lạ decode thành `unknownDefaultOpenApi` trên đường `fromJson` thật; shell map ra `UNKNOWN` (`healthStatusForApp` / `apiErrorCodeForApp`).
- Drift-check từ root: `pnpm check:dart-client`.
- Sau `pub get`, chạy `build_runner` trong `lib/api/generated` để sinh `*.g.dart`.

## applicationId tạm (chưa chốt)

| | |
| --- | --- |
| **Giá trị tạm** | `com.cfrms.wrms` |
| **Chỗ cấu hình** | `apps/mobile/android/app/build.gradle.kts` → khối `android { defaultConfig { applicationId = ... } }` |
| **Build types** | **debug** và **release** đều kế thừa `defaultConfig` (không override `applicationId`; `release` chỉ đổi `signingConfig`) |
| **Liên quan** | `namespace = "com.cfrms.wrms"` cùng file; `MainActivity` ở `android/app/src/main/kotlin/com/cfrms/wrms/` |

Nhóm chốt cùng lúc đăng ký app Firebase (M6); `applicationId` và package name Firebase phải trùng. Story 0.14 không tự đặt giá trị cuối.

## Firebase / FCM

> **Phạm vi hiện tại:** Mobile **chỉ lấy và đăng ký FCM token** (kèm xử lý refresh và xóa/gỡ token khi đăng xuất hoặc gặp 401). Hệ thống **chưa tích hợp gửi thông báo từ backend và hiển thị thông báo thật** trên thiết bị (chưa có handler hiển thị notification foreground/background).

### Thông tin Firebase Project dùng chung

- **Firebase Project:** `CFRMS`
- **App Android:** `CFRMS Mobile` (package name phải khớp `applicationId` trong `apps/mobile/android/app/build.gradle.kts`, hiện là `com.cfrms.wrms`)
- **Quyền truy cập:** Thành viên cần được cấp quyền truy cập vào Firebase Project `CFRMS` trước khi tải file cấu hình.

### Tải và đặt file cấu hình

1. Vào **Firebase Console** → **Project Settings** → **General** → **Your apps** → **CFRMS Mobile**.
2. Tải file `google-services.json`.
3. Đặt file tại:

   ```
   apps/mobile/android/app/google-services.json
   ```

4. **Bảo mật:** `apps/mobile/android/app/google-services.json` đã được gitignore trong `apps/mobile/.gitignore`. **Không commit file cấu hình Firebase (`google-services.json`) hoặc service account key** lên repository.

### Chạy mặc định (không cần cấu hình Firebase)

```bash
# từ apps/mobile
fvm flutter run
```

Mặc định `USE_REAL_FCM=false`:
- App dùng `FakePushTokenSource` (token giả `fake-fcm-token`) + `FakeDeviceTokenRegistrar`.
- Token giả **không** được gửi lên API backend.
- Có thể build và chạy bình thường ngay cả khi chưa có `google-services.json`.

### Chạy với FCM thật (`USE_REAL_FCM=true`)

Đảm bảo đã đặt `apps/mobile/android/app/google-services.json` trước khi chạy:

```bash
# từ apps/mobile
fvm flutter run --dart-define=USE_REAL_FCM=true
```

(Có thể kèm `--dart-define=API_BASE_URL=http://<host>:8080` nếu không dùng mặc định `http://10.0.2.2:8080` cho Android emulator.)

Hành vi khi bật `USE_REAL_FCM=true`:
- `FirebasePushTokenSource` khởi tạo Firebase lazily từ cấu hình native (`google-services.json`) và lấy token bằng `firebase_messaging`.
- `HttpDeviceTokenRegistrar` gửi `POST /api/v1/assignee/device-token` (body `{"token": "<fcmToken>"}`) sau khi vào trạng thái `authenticated` (đã qua cổng đổi mật khẩu).
- Khi FCM rotate token (`onTokenRefresh`), app tự động đăng ký lại nếu phiên còn hoạt động.
- Khi đăng xuất thành công, app gửi `deviceToken` trong `POST /api/v1/auth/logout` để server gỡ liên kết.
- Khi gặp `401` hoặc đăng xuất lỗi ở server, app gọi `deleteToken()` để xóa token FCM trên máy.
- Plugin Gradle `com.google.gms.google-services` trong `apps/mobile/android/app/build.gradle.kts` **chỉ áp dụng khi file `google-services.json` tồn tại**. Nếu thiếu file khi bật `USE_REAL_FCM=true`, app vẫn build được, `Firebase.initializeApp()` sẽ ghi log lỗi (`wrms.push`) một lần và trả token `null` (không crash app).

### Thay Firebase Project sau này

1. Đăng ký ứng dụng Android trên Firebase Project mới (lấy `google-services.json` mới).
2. Nếu giữ nguyên `applicationId`: chỉ cần thay file `apps/mobile/android/app/google-services.json` — **không cần sửa code Dart** vì `FirebasePushTokenSource` khởi tạo từ cấu hình native.
3. Nếu đổi `applicationId` / package name: cập nhật `applicationId` (và `namespace` / đường dẫn package nếu cần) trong `apps/mobile/android/app/build.gradle.kts` cho trùng với package name trên Firebase Project mới.
4. Build lại app (khuyến nghị `fvm flutter clean` nếu gặp cache Gradle cũ) rồi chạy lại với `--dart-define=USE_REAL_FCM=true`.

## Kiểm bằng phiên thử (Story 0.7 — đã có trong API)

Backend local: `POST /api/v1/auth/dev-session` với `{"role":"TASK_ASSIGNEE"}` trả Bearer (`DevSessionController`, `@Profile("local")`).

```dart
await scope.devSessionClient.issueTaskAssigneeSession();
await scope.pushService.syncTokenAfterSession(); // fake token khi USE_REAL_FCM=false; FCM thật khi true
```

## Phụ thuộc còn fake / chờ nghiệm thu thật

| Hạng mục | Trạng thái |
| --- | --- |
| `GET /api/v1/config` (`sourceUrl`, `commit`) | Dùng `HttpAppConfigSource` (gọi API với `skipUnauthenticated: true`) |
| Gate 426 từ backend | Client xử lý đủ; backend setting chờ **0.9** (có thể giả lập bằng mock adapter trong test) |
| `POST /uploads` | Client `uploadImage` đủ shape; backend chờ **0.10** |
| FCM thật + `google-services.json` | Đã có phần lấy/refresh/xóa token, bật bằng `USE_REAL_FCM=true`; mặc định token giả; **chưa gửi/hiển thị thông báo thật** |
| Đăng ký `device_token` | `HttpDeviceTokenRegistrar` (`POST /api/v1/assignee/device-token`) khi `USE_REAL_FCM=true`; mặc định `FakeDeviceTokenRegistrar` |
| Đăng nhập / đổi mật khẩu / đăng xuất | Đã có `AuthSession` (`POST /api/v1/auth/login`, `GET /api/v1/me`, `POST /api/v1/me/password`, `POST /api/v1/auth/logout`); local có thể dùng `dev-session` |
| Màn camera / nộp Minh chứng | Lớp `CaptureService` sẵn; UI/flow chờ **8.1** |

## Cấu trúc vỏ

```
lib/
  main.dart / app.dart
  api/generated/          # client sinh (không sửa tay)
  auth/                   # bootstrap, login, forced password change, logout
  shell/
    http/                 # headers, interceptor, 426, ShellApi
    session/              # secure storage, dev-session client
    push/                 # FCM hook, FirebasePushTokenSource, dedupe, registrar seam
    queue/                # Idempotency-Key retry queue
    upload/               # uploadImage multipart
    capture/              # camera bytes → GPS + compress ≤2MB
    config/               # About sourceUrl/commit
    ui/                   # force-update, about, shell home
```
