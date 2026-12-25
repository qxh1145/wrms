---
title: 'Story 1.6: Đăng nhập và đăng xuất trên app mobile'
type: 'feature'
created: '2026-12-16'
status: 'done'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: '9a37743719be276b3409867cce83a15f90608d5c'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-1-context.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Vỏ mobile (0.14) chưa có đăng nhập/đăng xuất thật: không tạo phiên `MOBILE`, không lưu Bearer qua secure storage theo luồng chính, không đăng ký `device_token`, không chặn buộc đổi mật khẩu / sai nền tảng / 401 về màn đăng nhập.

**Approach:** Mở rộng `POST /api/v1/auth/login` theo `X-Client: mobile` để tạo phiên `MOBILE` và trả token trong body; thêm `POST /api/v1/assignee/device-token` (chỉ `TASK_ASSIGNEE`, gắn lại token duy nhất); nối Flutter: Mobile-1/Mobile-2, secure storage, bootstrap `GET /me`, đăng ký FCM sau khi qua cửa đổi mật khẩu, logout xóa phiên + token máy này, 401 về đăng nhập.

**Decisions:**
- Thời hạn phiên mobile mặc định: giữ `cfrms.auth.mobile-session-ttl: 30d` (đã xác nhận trên nhánh `feat/1-6-mobile-login-logout` trong `application.yaml` và `AuthProperties.DEFAULT_MOBILE_SESSION_TTL`).
- Logout best-effort (chốt lại theo review 2026-12-20): chỉ khi mất mạng (request không tới server) mới giữ phiên local và báo thử lại; mọi lỗi khác (5xx, 4xx, lỗi xử lý response) vẫn clear local và về Mobile-1.
- Nút Đăng xuất đặt trên shell/home hiện tại; màn Hồ sơ (Mobile-12) để Story 1.7.
- Logout luôn chạy được khi máy chưa có FCM token (chỉ revoke session). Khi client gửi device token: chỉ xóa nếu bản ghi vẫn thuộc tài khoản đang logout; nếu token đã gắn lại cho tài khoản khác thì giữ nguyên bản ghi.
- Bootstrap/cold start: vào Mobile-2 khi `mustChangePassword=true` trên `GET /me` **hoặc** khi `GET /me` trả 403 `PASSWORD_CHANGE_REQUIRED` (kể cả khi body không có cờ).

## Boundaries & Constraints

**Always:**
- Client mobile gửi `X-Client: mobile`; phiên mobile dùng `Authorization: Bearer`.
- Chỉ `TASK_ASSIGNEE` đăng nhập mobile thành công; vai trò web → `WRONG_PLATFORM` (403), không tạo phiên.
- Token phiên lưu bằng `flutter_secure_storage` (`SessionStore` / `SecureSessionStore` hiện có).
- `device_token.token` duy nhất; đăng ký lại gắn chủ mới; logout luôn revoke session hiện tại kể cả khi không có FCM; chỉ xóa `device_token` nếu token vẫn thuộc actor đang logout (token đã chuyển sang user khác → giữ bản ghi).
- Buộc đổi mật khẩu: chỉ Mobile-2 tới khi `POST /me/password` thành công; chưa qua bước này thì không vào màn chính và không đăng ký FCM. Cold start nhận cờ từ body `GET /me` hoặc từ 403 `PASSWORD_CHANGE_REQUIRED`.
- 401 phiên hết hạn / tài khoản bị khóa giữa phiên → xóa token máy và về Mobile-1; lỗi mạng không xóa token.
- Logout lỗi mạng: giữ phiên local, hiện thông báo thử lại (SnackBar/inline); không clear token.
- Nút Đăng xuất trên shell hiện tại (không dựng Hồ sơ đầy đủ).
- Kiểm thử tự động dùng FCM giả; nghiệm thu Firebase thật chờ quyền dự án.
- UI lỗi/auth: SnackBar hoặc thông báo trên màn; không thêm modal xác nhận mới khi chưa được đồng ý (chỉ dùng pattern modal đã chốt — “modal auto”). Không dùng `mobile.modal.logout-draft` trong story này (chưa có nháp).

**Never:**
- Không làm Story 1.3/1.4/1.5/1.7 (đã có `/me/password`, login web, tạo user; Hồ sơ đầy đủ thuộc 1.7).
- Không nối Firebase thật / `google-services.json` trong story này.
- Không sửa tay client OpenAPI đã sinh — chỉ regen từ hợp đồng.
- Không đổi ma trận vai trò↔client, lockout 5 lần/15 phút, hay luật CSRF cookie web.
- Không đụng `epic-0-context.md` hay các file ZIP đang untracked.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Login assignee OK | `TASK_ASSIGNEE` + mật khẩu đúng, `X-Client: mobile` | Phiên `MOBILE`; body có token; app lưu secure storage → màn chính (hoặc Mobile-2 nếu cờ); sau cửa mật khẩu gọi đăng ký device token | N/A |
| Sai nền tảng | `WARD_*`/`ADMIN` + mật khẩu đúng trên mobile | 403 `WRONG_PLATFORM`; không phiên; app hiện message “phải dùng web”, ở Mobile-1 | Hiện `ApiError.message` |
| Sai MK / khóa đăng nhập / Admin khóa | Thất bại login | Ở Mobile-1; hiện message | 401 / 429 `LOGIN_LOCKED` / 403 `ACCOUNT_LOCKED` |
| Đăng ký FCM trùng | Token đã thuộc user khác | Cập nhật `user_id` của dòng hiện có; không hai dòng cùng token | 403 nếu không phải `TASK_ASSIGNEE` |
| Buộc đổi MK | `mustChangePassword=true` sau login/bootstrap | Chỉ Mobile-2; Back không thoát được (copy UX) | Lỗi field từ `POST /me/password` |
| Logout online | Có phiên; có hoặc không FCM; API OK | Revoke session; xóa device_token chỉ khi token vẫn thuộc actor; clear local; về Mobile-1 | Không có FCM vẫn logout OK; token đã thuộc user khác → không xóa |
| Logout offline | Có phiên; logout API lỗi mạng | Giữ phiên + token local; ở shell; báo thử lại | Không clear local |
| Logout server lỗi | Có phiên; logout API 5xx/4xx hoặc response lỗi | Clear local; về Mobile-1 (best-effort, ghi log) | Không báo offline |
| 401 giữa phiên | Admin khóa hoặc hết TTL mobile (30d) | Clear local token → Mobile-1 | Không clear nếu chỉ lỗi mạng |
| Cold start | Token còn trong secure storage | `GET /me` → chính hoặc Mobile-2; không hỏi MK login nếu phiên hợp lệ | 401 → Mobile-1; 403 `PASSWORD_CHANGE_REQUIRED` → Mobile-2; lỗi mạng / 5xx / response lỗi giữ token + Thử lại |

</frozen-after-approval>

## Code Map

**Backend — tái sử dụng**
- `apps/api/.../modules/accounts/AuthController.java` — `POST /auth/login` (cookie web), `POST /auth/logout`; mở rộng nhánh mobile.
- `WebLoginUseCase` / `WebLoginCommitUseCase` — Argon2 ngoài TX, lockout, tạo phiên; tách/đối chiếu để tạo `ClientType.MOBILE` thay vì luôn `WEB`.
- `SessionService`, `SessionAuthenticationFilter`, `Role`/`ClientType`, `AuthProperties.mobileSessionTtl` (mặc định 30d) — không đổi ma trận nền tảng.
- `MeController` + `ChangePassword*UseCase` — `GET /me`, `POST /me/password`; gate `PASSWORD_CHANGE_REQUIRED` đã có trong filter.
- `NotificationService.registerDeviceToken` / `removeDeviceToken` — gắn lại + xóa theo token; `device_token.token UNIQUE` (migration `V202612071100`).
- `SecurityConfiguration` — `/assignee/**` → `TASK_ASSIGNEE`; đặt route device-token dưới prefix này.
- IT mẫu: `WebAuthLoginLogoutIT`, `PasswordChangeAndGateIT`, `NotificationServiceIT` (reassign token).

**Backend — thêm**
- Use case/controller login mobile (cùng `/auth/login` hoặc nhánh rõ theo `X-Client`); response có token Bearer khi mobile.
- `AssigneeDeviceTokenController` (hoặc tương đương) `POST /api/v1/assignee/device-token`.
- Logout mobile: thu hồi session hiện tại + `removeDeviceToken` khi client gửi token máy và còn thuộc actor.
- Cập nhật `contracts/openapi.json` rồi regen client Dart/TS.

**Mobile — tái sử dụng**
- `SessionStore` / `SecureSessionStore` (`cfrms_session_token`); `shellHeaders` / `ShellInterceptor` (`X-Client: mobile`, Bearer, 401 → `onUnauthenticated`).
- `PushService.syncTokenAfterSession`, `DeviceTokenRegistrar` / `Fake*`; thay Fake registrar bằng HTTP thật; giữ `FakePushTokenSource` tới khi có Firebase.
- `MeApi.getMe` / `changePassword`; mã lỗi generated (`WRONG_PLATFORM`, …).
- `WrmsApp` force-update builder — không phá cổng 426.

**Mobile — thêm**
- Màn Mobile-1 (login), Mobile-2 (bắt buộc đổi MK), cổng auth/bootstrap; điều hướng 401 → login; nút Đăng xuất trên shell/home; `DeviceTokenRegistrar` gọi API mới; không sửa tay `lib/api/generated`.

**Không đổi**
- Ma trận role↔client; lockout; cookie CSRF web; bỏ qua `skipUnauthenticated` cho `/config`; Firebase plugin / `google-services.json`.

## Tasks & Acceptance

**Execution:**
- [x] `apps/api/.../AuthController.java` (+ use case login mobile) -- Nhánh `X-Client: mobile`: xác thực như web, `createSession(..., MOBILE)`, trả token body; không Set-Cookie phiên web; WRONG_PLATFORM / lockout giữ nguyên -- AC login + sai nền tảng.
- [x] `apps/api/.../assignee/*DeviceToken*` -- `POST /api/v1/assignee/device-token` gọi `NotificationService.registerDeviceToken` trong TX -- AD-10 + 403 non-assignee.
- [x] `apps/api/.../WebLogoutUseCase` / logout contract -- Khi mobile: revoke session hiện tại; xóa `device_token` máy này nếu thuộc actor; không xóa session/device khác -- AC logout.
- [x] `contracts/openapi.json` + regen `apps/mobile/lib/api/generated` -- Login mobile token + device-token op -- client khớp hợp đồng.
- [x] `apps/mobile/lib/...` auth UI + gate -- Mobile-1/2, bootstrap `GET /me`, lưu/xóa secure storage, 401 → login; nút Đăng xuất trên shell; logout lỗi mạng giữ phiên + báo thử lại; FCM sync chỉ sau cửa MK -- AC điều hướng.
- [x] `apps/mobile/lib/shell/push/device_token_registrar.dart` -- HTTP registrar → POST assignee device-token; test dùng Fake token source -- AC đăng ký (giả lập).
- [x] `apps/api/src/test/...` + `apps/mobile/test/...` -- IT/widget theo I/O matrix; ghi chú Firebase thật còn chờ -- phủ AC tự động được.

**Acceptance Criteria:**
- Given `TASK_ASSIGNEE` không khóa, when login đúng trên mobile, then phiên + token local + (sau cửa MK) device_token được ghi.
- Given token FCM đã thuộc user khác, when assignee đăng ký cùng token, then gắn lại một dòng; role khác → 403.
- Given cờ phải đổi MK, when login/bootstrap, then chỉ Mobile-2 tới khi `POST /me/password` OK.
- Given vai trò web, when login mobile đúng MK, then `WRONG_PLATFORM`, không phiên, thông báo dùng web.
- Given lỗi login (sai MK / LOGIN_LOCKED / ACCOUNT_LOCKED), when submit, then hiện `ApiError.message`, ở Mobile-1.
- Given phiên mobile hợp lệ, when bấm Đăng xuất trên shell và API thành công, then session + device_token máy này xóa phía server; local clear; về Mobile-1. Khi logout lỗi mạng: giữ phiên local và báo thử lại.
- Given phiên mở, when Admin khóa hoặc hết TTL mobile, then request sau 401 → clear local → Mobile-1.
- Given app tắt còn token hợp lệ, when mở lại, then vào chính (hoặc Mobile-2 nếu còn cờ), không hỏi MK login.

## Implementation Notes

- 2026-12-16: Backend — `AuthController.login` đọc `X-Client` (thiếu → WEB); `WebLoginCommitUseCase` nhận `ClientType`; mobile trả `LoginResponse.token`, không Set-Cookie. `POST /assignee/device-token` + `RegisterDeviceTokenUseCase`. Logout nhận optional `LogoutRequest.deviceToken`; `NotificationService.removeDeviceTokenIfOwned` chỉ xóa khi còn thuộc actor.
- 2026-12-16: OpenAPI — thêm `LoginResponse`, `LogoutRequest`, `DeviceTokenRequest`, path device-token; regen TS + Dart (`pnpm generate:clients` + `build_runner` trong generated). Contract chỉnh tay vì Docker không chạy được `OpenApiContractIT` trên máy này — cần regen từ Spring khi có Docker.
- 2026-12-16: Mobile — `AuthSession` + `AuthGate` (Mobile-1/2, bootstrap `GET /me`, 403 `PASSWORD_CHANGE_REQUIRED` → Mobile-2); `HttpDeviceTokenRegistrar`; FCM vẫn `FakePushTokenSource`; nút Đăng xuất trên `ShellHomeScreen`; logout lỗi mạng giữ phiên + SnackBar `mobile.err.offline-action`. Auth HTTP dùng Dio + map (generated `jsonEncode(model)` lỗi encode).
- 2026-12-16: Kiểm thử — unit Java `MobileLoginLogoutUnitTest` (+ `WebLoginUseCaseTest`, `AuthControllerTest`) PASS với JDK 25. IT `MobileAuthLoginLogoutIT` viết sẵn nhưng chưa chạy (Docker Desktop daemon tắt). Flutter `auth_session_test` + `device_token_registrar_test` PASS (gồm WRONG_PLATFORM, ACCOUNT_LOCKED, logout không FCM, 403 `PASSWORD_CHANGE_REQUIRED`, logout offline). Firebase thật vẫn chờ M6.
- 2026-12-16 (review patch): `deleteByTokenAndUserId` atomic; OpenAPI `DeviceTokenRequest.minLength=1`; login chỉ WEB/MOBILE; AuthSession giữ token trên 426, trim token, bắt lỗi non-Dio, bootstrap in-flight; thêm unit/widget tests (web omit token, invalid X-Client, login mustChangePassword, changePassword, LOGIN_LOCKED, tap logout).
- 2026-12-20 (review PR): `ShellScope` mặc định `FakeDeviceTokenRegistrar` (không gửi `fake-fcm-token` lên backend); logout chỉ gửi `deviceToken` khi registrar ghi lên backend (`PushService.backendRegisteredToken`). Logout best-effort: mất mạng giữ phiên, lỗi khác clear local. Phân loại lỗi: chỉ connection/timeout hoặc `SocketException` là mất mạng; lỗi khác ghi log (`dart:developer`, `wrms.auth`); bootstrap 5xx/response lỗi giữ token và hiện `AuthStatus.bootstrapFailed`. `LoginResponse` đổi thành `{ token?, user: MeResponse }` giống `ZaloLoginResponse` (PR #33); web `loginWeb` trả `result.user`; regen TS + Dart. Tách theme `TextButton`/`OutlinedButton` khỏi nút chính. Revert `pubspec.lock` về baseline (nâng package không chủ đích). Literal mật khẩu test Flutter đổi sang tiền tố `test-only-`.

## Spec Change Log

## Review Triage Log

- high — `NotificationService.removeDeviceTokenIfOwned` race xóa token đã gắn lại — patched: `deleteByTokenAndUserId` atomic.
- medium — OpenAPI `DeviceTokenRequest.minLength: 0` lệch `@NotBlank` — patched: `minLength: 1`.
- medium — `resolveLoginClient` chấp nhận `mini_app` cho password login — patched: chỉ WEB/MOBILE.
- medium — bootstrap xóa token trên 426 — patched: giữ token như lỗi mạng.
- medium — thiếu test login `mustChangePassword` / `changePassword` / web omit token / invalid X-Client / shell tap logout / LOGIN_LOCKED — patched.
- medium — logout map lỗi rỗng thành offline — patched: message “Đăng xuất không thành công…”.
- low — trim whitespace token; catch non-DioException; bootstrap in-flight — patched.
- low — mô tả `LoginRequest` còn “Web only” — patched trong OpenAPI + Java `@Schema`.
- false — spec `status: done` vs sprint `in-progress` lúc review — đã đưa về `in-review`; không còn lệch quy trình.
- false — AuthSession bypass generated AuthApi — intentional (encode bug); không phải defect UX.
- defer — IT Docker chưa chạy — ghi `deferred-work.md`.
- defer — generated AuthApi/TS logout `jsonEncode(null)` — dormant; ghi `deferred-work.md`.
- low rejected — About smoke thiếu trong widget test sau rewrite — About tooltip vẫn assert; tap logout đã thêm; không cần phức tạp thêm.

## Design Notes

- Login: cùng `POST /api/v1/auth/login`; đọc `X-Client` để chọn `ClientType` và hình thức trả phiên (cookie web vs token body mobile). Không fork lockout/rate-limit.
- Device token: chỉ `POST` đăng ký; uniqueness đã có UNIQUE; reassign đã có trong `NotificationService`.
- FCM: CI/`FakePushTokenSource`; HTTP registrar là chủ story; Firebase thật = nghiệm thu thủ công sau M6.
- Điều hướng: cổng auth trên `MaterialApp`/shell hiện có; tránh phụ thuộc router mới trừ khi bắt buộc.
- Sau `POST /me/password` trên Bearer: không giả định Set-Cookie; giữ/cập nhật token theo hành vi use case hiện có (không revoke phiên đang đổi MK).

## Verification

**Commands:**
- Backend IT phủ login mobile / device-token / logout / WRONG_PLATFORM / 401 lock — expected: PASS
- `cd apps/mobile && flutter test` (auth gate, 401, registrar, bootstrap) — expected: PASS
- OpenAPI/codegen diff có `assignee/device-token` và login trả token mobile — expected: có trong contract + generated

**Manual checks (if no CLI):**
- Ghi rõ trong PR: đăng ký FCM thật chờ quyền Firebase; kiểm thử bằng token giả.
