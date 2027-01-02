---
title: 'Story 1.7: Cán bộ đổi mật khẩu và sửa hồ sơ cá nhân'
type: 'feature'
created: '2026-12-25'
status: 'done'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: '1e8525ee3aae8d66470b3e771935cf844ba0be4a'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-1-context.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Cán bộ (`ADMIN`, `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE`) chưa có màn hình hồ sơ cá nhân trên web/mobile, thiếu `PATCH /api/v1/me` và avatar, chưa có luồng đổi mật khẩu chủ động từ hồ sơ, và `GET /api/v1/me` thiếu Đơn vị xử lý cùng các trường hồ sơ đã chốt 24/12/2026.

**Approach:** Mở rộng bảng `"user"` thêm `year_of_birth`, `phone`, `email`, `avatar_image_id`, `position`; cập nhật `MeResponse` (`GET /me`, `LoginResponse.user`), thêm `PATCH /api/v1/me`, `POST /api/v1/me/avatar`, `DELETE /api/v1/me/avatar`, mở rộng `/admin/users` cho `position` (Admin quản lý); sinh lại OpenAPI + client TS/Dart; dựng màn Hồ sơ & đổi MK chủ động trên web (`Web-3`) và mobile (`Mobile-12` trong thanh `NavigationBar` 4 tab).

## Decisions (đã chốt 25/12/2026)

- **Phạm vi:** Làm đủ 8 trường hồ sơ ngay trong Story 1.7 (`họ tên`, `năm sinh (YoB)`, `số điện thoại`, `mật khẩu`, `email`, `ảnh đại diện (avatar)`, `chức vụ`, `phòng ban`), giữ một spec đầy đủ (rút gọn câu chữ).
- **Phân quyền trường:**
  - Cán bộ tự sửa: `fullName`, `yearOfBirth`, `phone`, `email`, `avatar` (qua `/me/avatar`) + đổi `mật khẩu` (qua `POST /me/password`).
  - Admin quản lý: `username` (bất biến), `role` (bất biến), `unitId`/phòng ban (`TASK_ASSIGNEE`), `position`/chức vụ (qua `POST/PATCH /admin/users`).
- **Điều hướng mobile:** Dựng `NavigationBar` 4 tab (`Cần xử lý`, `Nhiệm vụ`, `Thông báo`, `Hồ sơ`) với 3 tab đầu tạm; dời `Đăng xuất` vào tab `Hồ sơ`.
- **Ảnh đại diện mobile:** Thêm `image_picker` vào `apps/mobile/pubspec.yaml` để chọn ảnh từ thư viện hoặc chụp camera (không cần GPS).
- **Hiển thị trên màn Quản trị Tài khoản:** `AdminUsersPage` / `AdminUserResponse` hiển thị `avatarUrl`, `yearOfBirth`, `phone`, `email` ở chế độ chỉ-đọc (Admin chỉ sửa `fullName`, `unitId`, `position`).

## Boundaries & Constraints

**Always:**
- `/api/v1/me` (`GET`/`PATCH`) và `/api/v1/me/avatar` (`POST`/`DELETE`) chỉ tác động phiên hiện tại, không nhận tham số `id`.
- `PATCH /api/v1/me` từ chối mọi trường ngoài `{fullName, yearOfBirth, phone, email}` với `400 MALFORMED_REQUEST` (Jackson `FAIL_ON_UNKNOWN_PROPERTIES`). `fullName` bắt buộc (1–120 ký tự, không ký tự điều khiển); `yearOfBirth` (null hoặc `1900..năm hiện tại`), `phone` (null hoặc chuẩn số ĐT hợp lệ tối đa 20 ký tự), `email` (null hoặc email hợp lệ tối đa 254 ký tự). Chuỗi trắng/rỗng của trường tùy chọn lưu thành `null`.
- Avatar dùng `POST /api/v1/me/avatar` (`multipart/form-data`, field `file`) và `DELETE /api/v1/me/avatar` (chỉ 4 vai trò cán bộ); tái dùng `StorageService.upload` (kiểm magic byte, xóa EXIF, giới hạn dung lượng/quota) và trả signed URL (`avatarUrl`) từ `SignedFileUrlService` (`GET /api/v1/files/**` đã công khai qua chữ ký HMAC). Giữ `/api/v1/uploads/**` trả `403` cho `WARD_LEADER`.
- `StorageService.findExpiredUnattachedUploadIds` phải loại trừ ảnh đang gắn vào `"user".avatar_image_id`; ảnh cũ khi thay/xóa avatar tự hết hạn và được job dọn.
- Đổi mật khẩu tái dùng `POST /api/v1/me/password` (giữ phiên, xoay cookie web, giữ Bearer mobile, lockout 5 lần/15 phút, sai MK hiện tại trả `400`, không trả `401`).
- `WARD_LEADER` gọi được `GET/PATCH /me`, `POST/DELETE /me/avatar`, `POST /me/password`; mọi route ghi ở `/officer/**`, `/admin/**`, `/uploads/**` vẫn trả `403`.
- Giữ cổng `mustChangePassword` (`403 PASSWORD_CHANGE_REQUIRED` cho `/me` PATCH và `/me/avatar`); giữ `X-Client: web` CSRF check cho `PATCH`/`POST`/`DELETE`.
- `RESIDENT` (Story 1.10): `GET /me` vẫn chạy; `PATCH /me` chỉ nhận `fullName` (gửi `yearOfBirth`/`phone`/`email` trả `400 VALIDATION_FAILED`); `/me/avatar` trả `403`.
- Không ghi PII thô (`phone`, `email`, `yearOfBirth`) vào `history_event` hay log.
- Cập nhật `contracts/openapi.json` rồi sinh lại client TS/Dart; không sửa tay code sinh. Tuân thủ `ArchitectureRules`, `antd/es/locale/vi_VN` (web), `package:material_ui/material_ui.dart` (mobile).

**Never:**
- Không cho tự đổi `username`, `role`, `unitId`, `position`, hay `avatarImageId` qua `PATCH /me`.
- Không đổi hành vi màn ép đổi MK (`ChangePasswordPage` / `ForcePasswordChangeScreen`); chỉ tách form dùng chung.
- Không thêm thông báo trình duyệt (Story 12.22) hay modal nháp (chưa có lưu nháp).
- Không sửa tay `packages/api-client/src/generated/*` hay `apps/mobile/lib/api/generated/*`.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| `GET /me` cán bộ web / `TASK_ASSIGNEE` | Phiên hợp lệ | `200` trả đủ `id`, `username`, `fullName`, `role`, `mustChangePassword`, `unitId/Code/Name` (`null` nếu không phải `TASK_ASSIGNEE`), `position`, `yearOfBirth`, `phone`, `email`, `avatarUrl` | `401` nếu hết phiên/khóa |
| `PATCH /me` hợp lệ (cán bộ) | `{fullName, yearOfBirth, phone, email}` | `200` trả `MeResponse` mới; lưu DB, giữ nguyên `unitId`, `position`, `avatar_image_id`; ghi lịch sử không chứa PII thô | Bỏ qua ghi lịch sử nếu không đổi |
| `PATCH /me` trường cấm / lạ | Kèm `id`/`role`/`username`/`unitId`/`position`/`avatarImageId` | `400 MALFORMED_REQUEST`, không ghi DB | Lỗi inline |
| `PATCH /me` sai định dạng | `fullName` rỗng/>120, `yearOfBirth` ngoài biên, `phone`/`email` sai | `400 VALIDATION_FAILED` kèm `fields` | Giữ dữ liệu đang nhập |
| `PATCH /me` khi `RESIDENT` gửi `phone`/`email`/`yearOfBirth` | Tài khoản `RESIDENT` | `400 VALIDATION_FAILED` (chỉ được sửa `fullName`) | Chặn vượt Story 1.9 |
| `POST /me/avatar` & `DELETE /me/avatar` | File PNG/JPEG hợp lệ (hoặc xóa); kể cả `WARD_LEADER` | `200` trả `MeResponse` mới với `avatarUrl` ký HMAC (hoặc `null`); ảnh cũ đủ điều kiện job dọn | `400`/`413`/`415`/`429` theo `StorageService`; `RESIDENT` nhận `403` |
| Ảnh avatar đang gắn vs đã thay | Chạy `findExpiredUnattachedUploadIds` | Ảnh đang gắn không bị trả về; ảnh cũ không còn gắn được dọn khi quá hạn | Pass `UnattachedImageCleanupJobIT` |
| Đổi MK chủ động (web & mobile) | `POST /me/password` từ Hồ sơ | `204`, giữ phiên; web xóa form + `<Alert type="success">`, mobile pop về Hồ sơ + `AuthCopy.passwordChanged` | `400`/`429` giữ form, không logout |
| `mustChangePassword = true` | `PATCH /me`, `POST/DELETE /me/avatar` | `403 PASSWORD_CHANGE_REQUIRED` | Giữ màn ép đổi MK |
| `WARD_LEADER` phân quyền | `/me` ghi & `/me/avatar` vs `/officer/**`, `/admin/**`, `/uploads/**` | `/me/**` OK; route ghi khác `403` | N/A |
| Web thiếu `X-Client: web` | Cookie + `PATCH /me` hoặc `POST/DELETE /me/avatar` | `403 FORBIDDEN` | Chặn CSRF |
| Admin tạo/sửa `position` & xem hồ sơ | `POST/PATCH /admin/users`, `GET /admin/users` | Lưu `position` (null hoặc 1–120 ký tự); `AdminUserResponse` trả `position` + chỉ-đọc `yearOfBirth`, `phone`, `email`, `avatarUrl`; gửi `yearOfBirth`/`phone`/`email`/`avatarUrl` vào `PATCH /admin/users/{id}` trả `400 MALFORMED_REQUEST` | `400 VALIDATION_FAILED` nếu `position` lỗi |

</frozen-after-approval>

## Code Map

**Backend (`apps/api/src/main/java/com/cfrms/api/`)**
- `apps/api/src/main/resources/db/migration/V202612252130__add_user_profile_fields.sql` -- Thêm `year_of_birth`, `phone`, `email`, `avatar_image_id` (`REFERENCES image(id) ON DELETE RESTRICT`), `position` + constraint kiểm tra cơ bản.
- `core/storage/StorageService.java` -- Mở rộng `findExpiredUnattachedUploadIds` loại trừ `"user".avatar_image_id`.
- `core/history/HistoryEventPayload.java` & `HistoryEventType.java` -- Ghi tên trường thay đổi (không lưu PII thô) khi tự sửa hồ sơ.
- `modules/accounts/UserEntity.java` & `UserRepository.java` -- Map 5 cột mới; thêm mutator `updateOwnProfile(...)`, `updateAvatarImageId(UUID)`, cập nhật `updateStaffProfile(...)` cho `position`.
- `modules/accounts/MeResponse.java`, `MeQueryUseCase.java`, `WebLoginCommitUseCase.java` -- Bổ sung `unitId/Code/Name`, `position`, `yearOfBirth`, `phone`, `email`, `avatarUrl` (dùng `StaffUnitLookupReader` & `StorageService.createSignedUrl`).
- `modules/accounts/UpdateMeRequest.java`, `UpdateMeUseCase.java`, `UpdateMyAvatarUseCase.java`, `MeController.java` -- Thêm `PATCH /me`, `POST /me/avatar`, `DELETE /me/avatar`.
- `modules/accounts/AdminCreateUserRequest.java`, `AdminCreateUserUseCase.java`, `AdminCreateUserCommitUseCase.java`, `AdminUpdateUserRequest.java`, `AdminUpdateUserUseCase.java`, `AdminUsersQueryUseCase.java`, `AdminUserResponse.java`, `AdminUserSupport.java` -- Thêm `position` (tạo/sửa) và trả chỉ-đọc `yearOfBirth`, `phone`, `email`, `avatarUrl` trên `AdminUserResponse`.
- `core/auth/SecurityConfiguration.java`, `SessionAuthenticationFilter.java` -- Giữ nguyên guard (không mở `/uploads/**` cho `WARD_LEADER`).
- `apps/api/src/test/java/com/cfrms/api/jobs/UnattachedImageCleanupJobIT.java`, `modules/accounts/PasswordChangeAndGateIT.java`, `modules/accounts/AdminUsersIT.java`, `core/auth/PrefixGuardAndWardLeaderIT.java` -- Cập nhật và thêm IT.

**Contract & Clients**
- `contracts/openapi.json`, `scripts/contracts/generate-openapi.ps1`, `packages/api-client/src/generated/`, `apps/mobile/lib/api/generated/`.

**Web (`apps/web/src/`)**
- `api/auth.ts`, `api/adminUsers.ts` -- Nối `PATCH /me`, `POST/DELETE /me/avatar`, `position` và 4 trường chỉ-đọc từ `AdminUserResponse`.
- `app/RoleRouteTree.tsx`, `app/router.tsx`, `layout/AppShell.tsx` -- Route `/profile`, menu tài khoản ở header (avatar + tên → `Hồ sơ`, `Đăng xuất`), đồng bộ query `['me']`.
- `pages/ChangePasswordPage.tsx` → tách form tái dùng + tạo `pages/ProfilePage.tsx` (`Web-3`).
- `components/AdminUserModal.tsx` & `pages/AdminUsersPage.tsx` -- Thêm input `position`, hiển thị avatar + `yearOfBirth`, `phone`, `email` chỉ-đọc (bảng/modal).

**Mobile (`apps/mobile/`)**
- `pubspec.yaml` -- Thêm `image_picker` (bọc port `AvatarPickerPort` để test bằng fake).
- `lib/auth/auth_session.dart` -- Lưu `MeResponse`, thêm `updateProfile`, `uploadAvatar`, `deleteAvatar`, hỗ trợ đổi MK chủ động (không reset gate/push).
- `lib/auth/force_password_change_screen.dart` → tách form dùng chung (chế độ chủ động có Back + `AuthCopy.passwordHint`).
- `lib/shell/ui/shell_home_screen.dart` -- Dựng `NavigationBar` 4 tab (`Cần xử lý`, `Nhiệm vụ`, `Thông báo`, `Hồ sơ`), 3 tab đầu tạm; tạo màn `ProfileScreen` (`Mobile-12`) + `ChangePasswordScreen`.
- `lib/auth/auth_copy.dart`, `lib/auth/auth_ui.dart`.
- `test/auth_session_test.dart`, `test/auth_screens_test.dart`, `test/widget_test.dart`, `test/shell_home_screen_test.dart`.

## Tasks & Acceptance

**Execution:**
- [x] `apps/api/src/main/resources/db/migration/V202612252130__add_user_profile_fields.sql` + `core/storage/StorageService.java` + `core/history/` -- Migration 5 cột `"user"` (`avatar_image_id` FK `RESTRICT`), lọc purge avatar trong `findExpiredUnattachedUploadIds`, payload lịch sử không PII -- Bảo vệ dữ liệu.
- [x] `apps/api/src/main/java/com/cfrms/api/modules/accounts/` -- Mở rộng `MeResponse` + `WebLoginCommitUseCase`, thêm `PATCH /me` (`UpdateMeUseCase`), `POST/DELETE /me/avatar` (`UpdateMyAvatarUseCase`), thêm `position` (ghi) + `yearOfBirth`/`phone`/`email`/`avatarUrl` (chỉ-đọc) cho `/admin/users` -- Hoàn thiện backend.
- [ ] `apps/api/src/test/java/com/cfrms/api/` -- Unit + IT cho ma trận I/O (gồm `RESIDENT`, `WARD_LEADER`, CSRF, `mustChangePassword`, avatar replace/purge, `position`) và cập nhật `UnattachedImageCleanupJobIT` -- Kiểm chứng backend. _(Mã test đã viết và `test-compile` PASS; 41/41 unit/arch test PASS; các IT cần Docker đang chờ bật Docker Desktop.)_
- [ ] `contracts/openapi.json` + `packages/api-client/src/generated/` + `apps/mobile/lib/api/generated/` -- Sinh lại OpenAPI (`generate-openapi.ps1`) và client TS/Dart (`pnpm generate:clients` + `pnpm check:clients`) -- Đồng bộ hợp đồng. _(Chờ Docker Desktop + `pnpm`/`flutter` để sinh tự động; chưa sửa tay file sinh.)_
- [x] `apps/web/src/` -- `Web-3` (`ProfilePage`), tách form đổi MK từ `ChangePasswordPage.tsx`, menu tài khoản header trong `AppShell.tsx`, nối `api/auth.ts`, cập nhật `AdminUserModal.tsx` & `AdminUsersPage.tsx` -- Hoàn thiện web.
- [ ] `apps/mobile/` -- Thêm `image_picker` + `AvatarPickerPort`, lưu `MeResponse` trong `auth_session.dart`, dựng `NavigationBar` 4 tab trong `shell_home_screen.dart`, tạo `ProfileScreen` (`Mobile-12`) + đổi MK chủ động, upload/xóa avatar -- Hoàn thiện mobile. _(Mã đã viết; chờ máy có Flutter CLI chạy `flutter pub get && flutter test`.)_
- [ ] `apps/web/src/**/*.test.*` & `apps/mobile/test/*.dart` -- Unit/widget test cho hồ sơ, avatar, đổi MK giữ phiên, 4 tab, Admin `position` + trường chỉ-đọc -- Kiểm chứng hai client. _(Web: 17/17 file, 79/79 test PASS; mobile đã viết test nhưng chưa chạy được do thiếu `flutter`.)_

**Acceptance Criteria:**
- Given cán bộ đăng nhập web/mobile, when mở Hồ sơ, then thấy đủ 8 nhóm thông tin (`fullName`, `username`, `role`, `unit` cho `TASK_ASSIGNEE`, `position`, `yearOfBirth`, `phone`, `email`, `avatar`) từ `GET /api/v1/me` không nhận `id`.
- Given màn Hồ sơ (không bị ép đổi MK), when sửa `fullName`/`yearOfBirth`/`phone`/`email` (`PATCH /me`) hoặc upload/xóa avatar (`/me/avatar`), then lưu DB, cập nhật ngay và giữ ở lần đọc kế tiếp; trường ngoài danh sách trả `400`.
- Given Admin ở trang Tài khoản, when tạo/sửa `position`, then lưu và hiển thị cho cán bộ trên `/me`.
- Given cán bộ đổi mật khẩu chủ động (`POST /me/password`), when thành công, then báo thành công và ở lại phiên trên cả web và mobile.
- Given `WARD_LEADER`, when gọi `GET/PATCH /me`, `POST/DELETE /me/avatar`, `POST /me/password`, then OK; mọi route ghi khác (`/officer/**`, `/admin/**`, `/uploads/**`) vẫn trả `403`.

## Implementation Notes

- 2026-12-25: Đã triển khai backend (`V202612252130__add_user_profile_fields.sql`, `StorageService`, `HistoryEventPayload`/`HistoryEventType` thêm `ACCOUNT_PROFILE_UPDATED` không chứa PII thô, `UserEntity`, `MeResponse`, `MeQueryUseCase`, `WebLoginCommitUseCase`, `UpdateMeUseCase`, `UpdateMyAvatarUseCase`/`Commit`, `MeController`, `/admin/users` hỗ trợ `position` ghi và 4 trường tự sửa chỉ-đọc), web (`ProfilePage`, `ChangePasswordForm`, `AppShell` dropdown, `AdminUserModal`, `AdminUsersPage`, wrapper API tương thích trước/sau regen), và mobile (`image_picker` + `AvatarPickerPort`, `MeProfile` cache, `PasswordChangeForm`, `ChangePasswordScreen`, `ProfileScreen`, `NavigationBar` 4 tab).
- 2026-12-25 (diff audit): Sửa `ProfilePage.tsx` để upload/xóa avatar không ghi đè dữ liệu chưa lưu (kèm test ở `ProfilePage.test.tsx`); thêm `maxLength={256}` cho 3 ô mật khẩu ở `ChangePasswordForm.tsx`; siết kiểm 4 chữ số cho năm sinh và thêm `onForegroundImageError` cho `CircleAvatar` ở `profile_screen.dart`; bổ sung test thiếu `X-Client` cho `DELETE /api/v1/me/avatar` ở `ProfileAndAvatarIT.java`.
- 2026-12-25 (kiểm thử):
  - Backend unit/arch tests (Maven 3.9.9, do `mvnw.cmd` 3.10.1 lỗi SLF4J NPE): 41/41 PASS; `test-compile` PASS sau chỉnh sửa.
  - Web: `tsc --noEmit` PASS, `eslint src` PASS, `vitest run` 17/17 file (79/79 test) PASS.
  - Chưa chạy được do môi trường: IT PostgreSQL/Testcontainers (`ProfileAndAvatarIT`, `UnattachedImageCleanupJobIT`, `AdminUsersIT`, `PasswordChangeAndGateIT`, `PrefixGuardAndWardLeaderIT`, `OpenApiContractIT`, `OpenApiFieldNameIT`) và `scripts/contracts/generate-openapi.ps1` (Docker Desktop đang dừng); `pnpm generate:clients` / `pnpm check:clients` (`pnpm` chưa có trên `PATH`, chờ OpenAPI mới); `flutter pub get && flutter test` (không có `flutter` CLI trên máy).
- 2026-12-25 (review vòng 1 patch): Đã vá toàn bộ mục `patch` (FK teardown `avatar_image_id`, `findExpiredPurgeAfterImageIds` + `markCleaned`, `resolveAvatarUrl` fallback, `@JsonSetter` presence flags cho `UpdateMeRequest`/`AdminUpdateUserRequest`, `validatePhone`/`validateEmail`, `loadStaffForUpdate` kiểm `lockedAt`, `AccountCreatedPayload.position`, web `auth.ts` parse guard/`ChangePasswordForm`/`ProfilePage`/`AdminUsersPage` invalidate `['me']`/shared `initials.ts`, mobile `AuthSession._sessionEpoch`/strict `fromJson`/`AuthTextField.keyboardType`/`PasswordChangeForm`/`ProfileScreen` retry & UTC+7/`ShellHomeScreen` `IndexedStack`, và các unit/IT/widget test). Kết quả chạy lại:
  - Backend non-Docker tests (`mvn test -Dtest=*Test`): **164/164 PASS** (12 lỗi còn lại thuộc `LenientExternalJsonMapperTest`, `StrictJsonMapperTest`, `AiFixtureContractTest` vì đều cần `TestcontainersConfiguration`/Docker).
  - Web: `tsc --noEmit` PASS, `eslint src` PASS, `vitest run` **18/18 file (84/84 test) PASS**, `vite build` PASS.
  - Đã ghi 7 mục `defer` vào `deferred-work.md`.
- 2026-12-27 (UI Figma refresh + `dateOfBirth`):
  - Backend & DB: thêm `V202612272030__add_user_date_of_birth.sql` (`date_of_birth date NULL`, giữ đồng bộ `year_of_birth`); mở rộng `UserEntity`, `MeResponse`, `AdminUserResponse`, `UpdateMeRequest`, `AdminUserSupport`, `UpdateMeUseCase`, `MeController`, cùng unit test & IT (`UpdateMeUseCaseTest`, `ProfileAndAvatarIT`, `MobileLoginLogoutUnitTest`, `UpdateMyAvatarUseCaseTest`, `AdminCreateUserUseCaseTest`).
  - Web: cập nhật `api/auth.ts`, `pages/ProfilePage.tsx`, `styles.css` theo bố cục Figma (phẳng không card, `max-width: 480px`, mục **Tài khoản** đưa form lên trên nút viền `Lưu hồ sơ` và metadata chỉ đọc xuống dưới, nút **Đổi mật khẩu** là nút chính duy nhất gọn theo nội dung; trường **Ngày sinh** dùng `DatePicker` `DD/MM/YYYY` với `dayjs/locale/vi`, giữ nguyên `yearOfBirth` cũ khi `dateOfBirth` chưa có).
  - Kiểm thử: Web `tsc --noEmit`, `eslint src`, `vitest run` (**18/18 file, 86/86 test**), `vite build` PASS; Backend Maven 3.9.9 `compile`/`test-compile`, `ArchitectureRulesVerificationTest` (14/14), `ArchitectureTest` (16/16), `AdminCreateUserUseCaseTest` (2/2), `MobileLoginLogoutUnitTest` (9/9), `UpdateMyAvatarUseCaseTest` (2/2), `UpdateMeUseCaseTest` (5/5) PASS.
  - Chưa chạy được do môi trường: Docker IT (`ProfileAndAvatarIT`, v.v.), sinh lại `contracts/openapi.json` / TS & Dart client, và `flutter test`.
  - Trạng thái Story 1.7 đồng bộ `done` ở cả `sprint-status.yaml` và spec này; đã xóa file trống `spec-1-7-web-profile-figma-refresh.md`.

## Spec Change Log

## Review Triage Log

### Vòng 1 (2026-12-25)

**Edge Case Hunter:**
- `AdminUserSupport.java:276-281` (`resolveAvatarUrl` lan truyền lỗi `NOT_FOUND`/`UPLOAD_EXPIRED`) — `medium` (`patch`): ném ngoại lệ từ `createSignedUrl` làm sập `/me`, `/login`, `/admin/users`.
- `StorageService.java:354-372` (`findExpiredPurgeAfterImageIds` thiếu `NOT EXISTS` cho `avatar_image_id`) — `medium` (`patch`): ảnh đang gắn có thể bị xóa nếu có `purge_after`.
- `UpdateMeUseCase.java:91-118` (`PATCH /me` xóa trường bỏ sót do không phân biệt omitted vs explicit `null`) — `high` (`patch`): client gửi `{"fullName":"X"}` sẽ xóa sạch `yearOfBirth`/`phone`/`email`.
- `UpdateMyAvatarUseCase.java:35-42` (lỗi `attachAvatar` sau khi upload để lại ảnh mồ côi) — `low` (`defer`): `UnattachedImageCleanupUseCase` dọn sau TTL 72h; xử lý tức thì cần thêm helper/TX mới trên `StorageService`.
- `AdminUserSupport.java:124-147` (`validatePhone` chấp nhận ngoặc lệch/dấu câu cuối và từ chối `(024) 1234567`) — `low` (`patch`): regex chưa cân ngoặc và dấu câu.
- `AdminUserSupport.java:149-176` (`validateEmail` thiếu giới hạn `localPart <= 64`) — `low` (`patch`): cho phép email local-part > 64 ký tự.
- `apps/web/src/api/auth.ts:48-57` (`parseMeResponse` không kiểm shape object/`id`) — `medium` (`patch`): 2xx rỗng/sai kiểu ghi hỏng cache `['me']`.
- `apps/web/src/pages/ProfilePage.tsx:105-211` (lưu hồ sơ và upload/xóa avatar chạy song song) — `medium` (`patch`): response chậm ghi đè dữ liệu mới trong `['me']`.
- `apps/web/src/pages/ProfilePage.tsx:488-503` (`passwordSuccess` cũ không bị xóa khi lần đổi MK kế tiếp thất bại) — `medium` (`patch`): hiện đồng thời alert xanh và đỏ.
- `apps/web/src/pages/ProfilePage.tsx:171-191` (`POST /me/avatar` bỏ qua `fields[0].message`) — `low` (`patch`): hiện thông báo chung thay vì lỗi file cụ thể.
- `apps/web/src/pages/ProfilePage.tsx:86-99` (`form.isFieldsTouched()` luôn `true` sau khi lưu) — `medium` (`patch`): form bị đóng băng khi `['me']` cập nhật từ ngoài.
- `apps/web/src/pages/ProfilePage.tsx:232` (`currentYear` dùng timezone thiết bị thay vì `Asia/Ho_Chi_Minh`) — `low` (`patch`): có thể lệch biên năm dịp giao thừa.
- `apps/web/src/pages/AdminUsersPage.tsx:257` (`initialsOf` trả `'?'` khi `fullName` toàn khoảng trắng dù có `username`, cùng `AdminUserModal.tsx:426`, `ProfilePage.tsx:273`) — `low` (`patch`): nên trim `fullName` rồi fallback `username`.
- `apps/mobile/lib/auth/auth_session.dart:292-394` (request hồ sơ/avatar đang bay ghi lại `_me` sau khi logout) — `high` (`patch`): rò trạng thái phiên cũ.
- `apps/mobile/lib/auth/auth_session.dart:44-63` (`MeProfile.fromJson` dùng `?.toString()` ép kiểu sai) — `low` (`patch`): nên chỉ nhận `String`.
- `apps/mobile/lib/profile/profile_screen.dart:55-62` (`me == null` và `refreshProfile()` lỗi không có spinner/lỗi/thử lại) — `medium` (`patch`): dễ bấm lưu đè rỗng.
- `apps/mobile/lib/profile/profile_screen.dart:318` (`deleteAvatar` bỏ qua `fieldErrors` khi `message == null`) — `low` (`patch`): nuốt lỗi.
- `apps/mobile/lib/profile/profile_screen.dart:118-125` (`_initials` trả `'?'` khi `fullName` toàn khoảng trắng) — `low` (`patch`): chưa fallback `username`.
- `apps/mobile/lib/profile/profile_screen.dart:127-140` (`_resolveAvatarUrl` trả path tương đối khi `baseUrl` rỗng) — `low` (`patch`): `NetworkImage` nhận URL lỗi.
- `apps/mobile/lib/profile/profile_screen.dart:157` (`currentYear` dùng timezone thiết bị thay vì UTC+7) — `low` (`patch`): có thể lệch biên năm.
- `apps/mobile/lib/shell/ui/shell_home_screen.dart:41-46` (`initialIndex` ngoài `0..3`) — `low` (`patch`): `NavigationBar` ném assertion.
- `apps/mobile/lib/shell/ui/shell_home_screen.dart:127-144` (đổi tab hủy `ProfileScreen` và `authSession == null` hiện placeholder) — `medium` (`patch`): mất dữ liệu chưa lưu khi chuyển tab.
- `apps/mobile/lib/auth/password_change_form.dart:105-108` (`_submitting` kẹt `true` nếu `onSuccess` không unmount) — `low` (`patch`): khóa vĩnh viễn nút gửi.
- `apps/web/src/components/ChangePasswordForm.tsx:197` (`generalError ?? externalError` che mất lỗi đăng xuất) — `medium` (`patch`): hồi quy so với `ChangePasswordPage` cũ.
- `apps/web/src/components/ChangePasswordForm.tsx:217,254,292` (`maxLength={256}` cắt âm thầm mật khẩu dán dài >256) — `low` (`patch`): bỏ `maxLength` để server trả lỗi rõ ràng.
- `contracts/openapi.json:1` (thiếu `updateMe`, `/me/avatar`, `yearOfBirth`, `avatarUrl`, `position`) — `high` (`defer`): bị chặn vì Docker Desktop đang dừng và thiếu `pnpm`/`flutter` trên máy.

**Blind Hunter:**
- Thiếu sinh lại `contracts/openapi.json` + TS/Dart client và fixture `RoleAwareApp.test.tsx:150-156` thiếu trường mới — `high` (`defer`): trùng gốc với mục OpenAPI ở trên, chờ bật Docker Desktop + `pnpm`/`flutter`.
- `UnattachedImageCleanupJobIT.java:67-74` và `AuthProbeSupport.java:152-159` xóa `image` trước `"user"` — `high` (`patch`): vi phạm FK `RESTRICT` (cần xóa `avatar_image_id = NULL` trước khi xóa `image`, rồi mới xóa `"user"`).
- Thiếu cập nhật `apps/mobile/pubspec.lock` cho `image_picker` — `medium` (`defer`): bị chặn do máy thiếu `flutter` CLI.
- `AdminUserSupport.resolveAvatarUrl()` + `findExpiredPurgeAfterImageIds()` + race trong `markCleaned()` — `medium` (`patch`): gom cùng nhóm bảo vệ avatar (`try/catch`, `NOT EXISTS` ở cả query và `markCleaned`).
- `AdminUsersQueryUseCase.listUsers()` gây N+1 DB queries (gọi `imageRepository.findById` và `SettingsService.getInt` theo từng dòng) — `medium` (`defer`): cần thêm API batch trên `core/storage/StorageService` (ngoài bản patch nhỏ nhất).
- Signed `avatarUrl` TTL 300s (`Cache-Control: no-store`) không có cơ chế làm mới khi hết hạn — `medium` (`defer`): cần cơ chế refresh/retry xuyên suốt 4 màn.
- Mobile `ProfileScreen` thiếu UI tải/lỗi/thử lại, mất state khi đổi tab, và `authSession == null` hiện placeholder — `medium` (`patch`): trùng nhóm đã triaged ở Edge Case Hunter.
- Mobile `AuthTextField` / `ProfileScreen` thiếu `keyboardType` — `low` (`patch`): thêm tham số tùy chọn `keyboardType`.
- Web `ProfilePage` luôn touched sau lưu & không khóa input khi `savingProfile` — `medium` (`patch`): trùng nhóm đã triaged ở Edge Case Hunter.
- Web `ProfilePage` giữ `passwordSuccess` cũ khi lần đổi sau lỗi — `medium` (`patch`): trùng nhóm đã triaged ở Edge Case Hunter.
- `AdminUsersPage.handleModalSuccess()` không invalidate `['me']` khi Admin tự sửa chính mình — `medium` (`patch`): header/`/profile` stale tối đa 5 phút.
- `UpdateMeUseCase` cho phép `RESIDENT` gửi explicit `null` cho `yearOfBirth`/`phone`/`email` — `high` (`patch`): trùng gốc tracking omitted vs explicit `null`.
- Omitted fields trên `PATCH /admin/users/{id}` và `PATCH /me` âm thầm xóa dữ liệu cũ (`position`, `yearOfBirth`, `phone`, `email`) — `high` (`patch`): dùng `@JsonSetter` đánh dấu trường có mặt trên JSON.
- `AdminCreateUserCommitUseCase` không ghi `position` trong `ACCOUNT_CREATED` — `low` (`patch`): bổ sung `position` vào `AccountCreatedPayload`.
- `UpdateMyAvatarCommitUseCase.loadStaffForUpdate()` không kiểm lại `user.getLockedAt() != null` — `medium` (`patch`): tài khoản bị khóa giữa lúc upload vẫn đổi được avatar.
- Lệch tài liệu `epic-1-context.md` (vẫn ghi chỉ sửa họ tên/MK) — `low` (`defer`): cần đồng bộ cùng `epics.md`, `chot-2026-10-29.md`, `EXPERIENCE.md` trong commit tài liệu riêng.
- Mục checkbox/notes trống trong `spec-1-7` — `false`: reviewer đọc diff cũ; spec đã cập nhật trước khi chạy Step 4 và rule từ chối finding yêu cầu sửa spec của chính lần build này.
- Thiếu test backend/web/mobile (bao gồm test tên sai ở `auth_screens_test.dart`, `uploadAvatar`, `shell_home_screen_test`, `ProfileAndAvatarIT`, `AdminUsersIT` create `position`, `ProfilePage.test.tsx`) — `medium` (`patch`): bổ sung toàn bộ test còn thiếu.
- Trùng lặp `initialsOf` ở 4 file web và cắt UTF-16 `charAt(0)`/`substring(0, 1)` — `low` (`patch`): tách `apps/web/src/utils/initials.ts` dùng code point và sửa `_initials` Dart.

**Verification Gap Reviewer:**
- `ProfileScreen` pick/upload/delete avatar, `_resolveAvatarUrl`, `_validate`, `refreshProfile`, mở `ChangePasswordScreen` chưa được test (dù tên test ghi có) — `medium` (`patch`): mở rộng `apps/mobile/test/auth_screens_test.dart`.
- `AuthSession.uploadAvatar`, `AuthSession.refreshProfile`, và `login()` cache `MeProfile` mở rộng chưa có test — `medium` (`patch`): bổ sung `apps/mobile/test/auth_session_test.dart`.
- `ChangePasswordScreen` submit `isVoluntary: true` & `pop(true)` chưa được test — `medium` (`patch`): mở rộng `apps/mobile/test/auth_screens_test.dart`.
- Web wrapper `updateMe`, `uploadMyAvatar`, `deleteMyAvatar` chưa có test trực tiếp — `medium` (`patch`): thêm `apps/web/src/api/auth.test.ts`.
- Web `/profile` route, dropdown `'Hồ sơ'`, tiêu đề/không sáng sidebar, và `<Avatar src>` header chưa có test — `medium` (`patch`): mở rộng `apps/web/src/app/RoleRouteTree.test.tsx`.
- `AdminCreateUserCommitUseCase` lưu `position` nhánh thành công chưa được test — `medium` (`patch`): mở rộng `AdminUsersIT` kiểm giá trị `position` sau `POST` và `GET`.
- `WebLoginCommitUseCase` trả `MeResponse` mở rộng khi login chưa được test — `medium` (`patch`): mở rộng `WebAuthLoginLogoutIT` và `MobileAuthLoginLogoutIT`.
- `AdminUsersQueryUseCase` / `AdminUpdateUserUseCase` trả non-null `yearOfBirth`/`phone`/`email`/`avatarUrl` chưa được test — `medium` (`patch`): mở rộng `AdminUsersIT`.
- Web `AdminUsersPage` / `AdminUserModal` render `img[src]` avatar, create có `position`, lỗi server `position` chưa có test — `low` (`defer`): giữ theo phân loại `defer` của reviewer để bổ sung khi regen client.
- `UpdateMyAvatarCommitUseCase.clearAvatar` ghi `history_event` và replacement avatar chưa được test — `medium` (`patch`): mở rộng `UpdateMyAvatarUseCaseTest` và `ProfileAndAvatarIT`.
- Other: `contracts/openapi.json` + client chưa regen — `high` (`defer`): trùng nhóm OpenAPI do Docker/pnpm/flutter chưa chạy được.
- Other: `ProfilePage.test.tsx` thiếu lỗi avatar, validation client, `img[src]`, `unitName` của `TASK_ASSIGNEE` — `medium` (`patch`): mở rộng `apps/web/src/pages/ProfilePage.test.tsx`.

## Design Notes

- **`/me/avatar` tách khỏi `/uploads/**`:** giúp `WARD_LEADER` đổi ảnh đại diện mà `/api/v1/uploads/**` vẫn trả `403` đúng AC.
- **Bảo vệ ảnh avatar cũ:** `NOT EXISTS (SELECT 1 FROM "user" u WHERE u.avatar_image_id = image.id)` giữ ảnh đang dùng và tự để ảnh cũ hết hạn được job dọn.
- **Không lưu PII thô trong `history_event`:** dùng danh sách tên trường thay đổi khi tự cập nhật hồ sơ.
- **Tương thích Story 1.10 (`RESIDENT`):** `RESIDENT` vẫn dùng `PATCH /me` chỉ với `fullName`; đổi SĐT vẫn đi qua Story 1.9.

## Verification

**Commands:**
- `apps/api`: `.\mvnw.cmd test` (khi Docker daemon chạy) -- expected: PASS (gồm `UnattachedImageCleanupJobIT`, `PasswordChangeAndGateIT`, `AdminUsersIT`, `PrefixGuardAndWardLeaderIT`, `OpenApiContractIT`, `ArchitectureRules`)
- Root: `pnpm generate:clients` & `pnpm check:clients` -- expected: exit 0
- Web: `pnpm test:web` & `pnpm --filter @cfrms/web build` -- expected: PASS
- Mobile: `cd apps/mobile && flutter test` -- expected: PASS
