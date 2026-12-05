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

Đặt `android/app/google-services.json` (gitignored) sau khi đăng ký. Cho tới lúc đó vỏ dùng `FakePushTokenSource`.

## Kiểm bằng phiên thử (Story 0.7 — đã có trong API)

Backend local: `POST /api/v1/auth/dev-session` với `{"role":"TASK_ASSIGNEE"}` trả Bearer (`DevSessionController`, `@Profile("local")`).

```dart
await scope.devSessionClient.issueTaskAssigneeSession();
await scope.pushService.syncTokenAfterSession(); // fake FCM cho tới M6
```

## Phụ thuộc còn fake / chờ nghiệm thu thật

| Hạng mục | Trạng thái |
| --- | --- |
| `GET /config` (`sourceUrl`, `commit`) | Fake `FakeAppConfigSource` — chờ Story **0.9** |
| Gate 426 từ backend | Client xử lý đủ; backend setting chờ **0.9** (có thể giả lập bằng mock adapter trong test) |
| `POST /uploads` | Client `uploadImage` đủ shape; backend chờ **0.10** |
| FCM thật + `google-services.json` | Fake token — chờ Firebase **M6** + file cấu hình |
| Đăng ký `device_token` | `FakeDeviceTokenRegistrar` — chờ Story **1.6** |
| Đăng nhập thật | Chờ **1.6**; local dùng `dev-session` |
| Màn camera / nộp Minh chứng | Lớp `CaptureService` sẵn; UI/flow chờ **8.1** |

## Cấu trúc vỏ

```
lib/
  main.dart / app.dart
  api/generated/          # client sinh (không sửa tay)
  shell/
    http/                 # headers, interceptor, 426, ShellApi
    session/              # secure storage, dev-session client
    push/                 # FCM hook, dedupe, registrar seam
    queue/                # Idempotency-Key retry queue
    upload/               # uploadImage multipart
    capture/              # camera bytes → GPS + compress ≤2MB
    config/               # About sourceUrl/commit
    ui/                   # force-update, about, shell home
```
