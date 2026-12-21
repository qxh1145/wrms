---
title: 'Story 1.13: Admin xem và sửa setting hệ thống trên web'
type: 'feature'
created: '2026-12-16'
status: 'done'
route: 'dispatch'
baseline_commit: 'b71477f0e995cb7dd3fdf21236de11b389b70584'
review_loop_iteration: 0
context: []
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Hệ thống đã có bảng `setting`, enum `SettingKey` và `/api/v1/config`, nhưng thiếu API và màn hình web để Admin xem toàn bộ setting và sửa mốc thời gian, hạn mức, nội dung đồng ý không cần sửa mã.

**Approach:** Thêm `GET /api/v1/admin/settings` và `PATCH /api/v1/admin/settings/{key}` trong `core/settings` (kiểm tra enum/miền, ghi sự kiện `CONFIG`, sinh lại OpenAPI + API client), cùng trang `/admin/settings` cho `ADMIN`.

## Boundaries & Constraints

**Always:**
- Chỉ `ADMIN` (đã đăng nhập web, không vướng `mustChangePassword`) được gọi `/api/v1/admin/settings/**`; các vai trò khác nhận `403`.
- `GET` trả đủ mọi khóa trong `SettingKey` (`key`, `valueType`, `value`, `updatedAt`), không lộ secret hay `DeploymentConfigProperties`.
- `PATCH` chạy trong 1 giao dịch `TransactionTemplate`: ghi giá trị + `updatedAt`, ghi 1 sự kiện `CONFIG` (tác nhân Admin, khóa, giá trị cũ, mới, thời điểm); ghi sau thắng (không `@Version`).
- Sửa khóa `consent_text` (nội dung đồng ý, nếu giá trị mới khác giá trị cũ) tự động tăng `consent_version` lên `+1` trong cùng giao dịch; sửa khóa khác không đổi `consent_version`.
- **Quyết định đã chốt (Open Questions):**
  - Bổ sung ngay hai khóa `consent_text` (`STRING`, nội dung mặc định theo Story 2.1 AC) và `consent_version` (`INTEGER`, mặc định `"1"`) vào `SettingKey` và hai file `settings-default.json`.
  - `consent_version` do hệ thống quản lý tự động: chỉ tăng `+1` khi `consent_text` thay đổi; `PATCH /api/v1/admin/settings/consent_version` trả `400 VALIDATION_FAILED` ở trường `value` và UI web hiển thị chỉ đọc.
- Giữ `config/seed/settings-default.json` và bản trong `apps/api/src/main/resources/config/seed/` giống từng byte; cập nhật `contracts/openapi.json` và `@cfrms/api-client` bằng script.
- Tuân thủ ArchUnit: không `@Transactional` trên controller; `SettingEntity`/`SettingRepository` chỉ dùng trong `core.settings`; DTO `/api/v1/admin/**` là top-level có `Admin` trong tên, dùng `Instant`/`LocalDate`.

**Never:**
- Không sửa tay `packages/api-client/src/generated/**` hoặc `contracts/openapi.json`.
- Không đưa cấu hình triển khai vào `SettingKey` hay UI.
- Không xóa giá trị đang nhập trên form web khi backend trả `ApiError`.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Xem danh sách | `ADMIN` gọi `GET /api/v1/admin/settings` | 200: đủ khóa `SettingKey`, có `key`, `valueType`, `value`, `updatedAt`, không secret | Non-`ADMIN`: 403; chưa login: 401 |
| Sửa hợp lệ | `ADMIN` gọi `PATCH .../settings/{key}` với `{"value": "..."}` đúng kiểu/miền | 200: lưu & trả item mới, lần `GET` sau thấy mới, ghi 1 event `CONFIG` | N/A |
| Giá trị sai | Sai kiểu, `<= 0`, sai `HH:mm`/semver/ISO date, hoặc `holidays` trùng `compensatory_workdays` | Không sửa DB, không ghi event | 400 `VALIDATION_FAILED` + `fields: [{ field: "value", message }]` |
| Khóa lạ | `PATCH .../settings/unknown_key` | Không sửa DB | 404 `NOT_FOUND` |
| Ghi nối tiếp | Hai `ADMIN` `PATCH` cùng khóa lần lượt | Lần sau thắng, không lỗi xung đột | N/A |
| Sửa nội dung đồng ý | `PATCH .../consent_text` với chuỗi không rỗng khác giá trị cũ | Lưu `consent_text` + tăng `consent_version` `+1` cùng giao dịch | Rỗng/null trả 400 trường `value`; lỗi rollback cả hai |
| Sửa `consent_version` trực tiếp | `PATCH .../consent_version` với bất kỳ giá trị nào | Không sửa DB, không ghi event | 400 `VALIDATION_FAILED` + `fields: [{ field: "value", message }]` |
| Sửa khóa khác | `PATCH` khóa khác `consent_text` | `consent_version` giữ nguyên | N/A |
| Form web lỗi | Nhập giá trị sai trên web rồi Lưu | Hiện lỗi trường `value` từ `ApiError.fields`, giữ nguyên giá trị nhập; `consent_version` hiển thị chỉ đọc | Lỗi mạng/chung hiện `Alert` |

</frozen-after-approval>

## Code Map

- `apps/api/src/main/java/com/cfrms/api/core/settings/SettingKey.java`, `SettingEntity.java`, `SettingsService.java` -- enum khóa, entity (cần thêm setter cập nhật), validator & `TransactionTemplate`
- `apps/api/src/main/java/com/cfrms/api/core/settings/ConfigController.java` -- mẫu controller/Swagger trong `core.settings` (giữ nguyên)
- `apps/api/src/main/java/com/cfrms/api/core/history/HistoryEventType.java`, `HistoryEventPayload.java` -- thêm event type & payload sealed record `CONFIG` cho sửa setting
- `apps/api/src/main/java/com/cfrms/api/core/auth/SecurityConfiguration.java`, `SessionAuthenticationFilter.java` -- guard `ADMIN` cho `/api/v1/admin/**`, đòi `X-Client: web`
- `config/seed/settings-default.json` & `apps/api/src/main/resources/config/seed/settings-default.json` -- seed mặc định (phải khớp từng byte)
- `apps/api/src/test/java/com/cfrms/api/core/settings/SettingKeyAndVersionTest.java`, `SettingsStartupAndSeedIT.java`, `modules/catalog/AdminUnitsManagementIT.java` -- mẫu test unit/IT
- `apps/web/src/app/roles.tsx`, `pages/AdminUnitsPage.tsx`, `components/AdminUnitModal.tsx`, `api/adminUnits.ts`, `api/errors.ts` -- mẫu route `'admin/settings'`, bảng/modal và ánh xạ `ApiError.fields`
- `contracts/openapi.json` & `packages/api-client/orval.config.ts` -- nguồn sinh `@cfrms/api-client`

## Tasks & Acceptance

**Execution:**
- [x] `apps/api/src/main/java/com/cfrms/api/core/history/HistoryEventType.java` & `HistoryEventPayload.java` -- thêm `SETTING_CONFIG_CHANGED` và payload (`key`, `oldValue`, `newValue`, `consentVersion`) -- ghi sự kiện `CONFIG`.
- [x] `apps/api/src/main/java/com/cfrms/api/core/settings/SettingEntity.java`, `SettingKey.java` & 2 file `settings-default.json` -- thêm hàm cập nhật entity; thêm `CONSENT_TEXT` (`consent_text`) và `CONSENT_VERSION` (`consent_version`) cùng giá trị mặc định khớp byte ở cả 2 file seed -- lưu DB và đồng bộ seed.
- [x] `apps/api/src/main/java/com/cfrms/api/core/settings/SettingsService.java` -- thêm hàm đọc danh sách (`updatedAt`) và cập nhật trong `TransactionTemplate`: kiểm khóa (404), chặn sửa trực tiếp `consent_version` (400 field `value`), validate kiểu/miền/cross-key (400 field `value`), tăng `consent_version` `+1` cùng giao dịch khi `consent_text` đổi nội dung, ghi `CONFIG` -- hiện thực nghiệp vụ AD-16.
- [x] `apps/api/src/main/java/com/cfrms/api/core/settings/AdminSettingsController.java` + DTOs (`AdminSettingsResponse`, `AdminSettingItemResponse`, `AdminUpdateSettingRequest`) -- tạo `GET` & `PATCH /api/v1/admin/settings` chuẩn Swagger & ArchUnit -- mở API quản trị.
- [x] `contracts/openapi.json` & `packages/api-client/src/generated/**` -- tái sinh OpenAPI và chạy `pnpm generate:api-client` -- cập nhật client TS.
- [x] `apps/api/src/test/java/com/cfrms/api/core/settings/AdminSettingsIT.java` -- kiểm thử toàn bộ I/O Matrix (401/403, GET, PATCH, 400 field `value`, 404, last-writer-wins, consent version) -- xác minh backend.
- [x] `apps/web/src/api/adminSettings.ts`, `components/AdminSettingModal.tsx`, `pages/AdminSettingsPage.tsx`, `app/roles.tsx` -- thêm màn `/admin/settings` hiển thị bảng + modal sửa giữ giá trị khi `ApiError` và làm mới `['admin-settings']`, `['client-config']` -- hoàn thiện web UI.
- [x] `apps/web/src/pages/AdminSettingsPage.test.tsx`, `app/RoleRouteTree.test.tsx` -- kiểm thử render bảng, lưu thành công, giữ input khi lỗi `ApiError` và chặn non-`ADMIN` -- xác minh frontend.

**Acceptance Criteria:**
- Given Admin đã đăng nhập web, when mở `/admin/settings` và gọi `GET /api/v1/admin/settings`, then bảng hiện đủ khóa `SettingKey` cùng kiểu, giá trị, thời điểm sửa; `WARD_OFFICER`/`WARD_LEADER` không truy cập được.
- Given giá trị hợp lệ, when Admin lưu trên web, then bảng cập nhật giá trị + thời điểm mới và `['client-config']` được làm mới.

## Implementation Notes

- Backend dùng `TransactionTemplate` trong [SettingsService.java](../../apps/api/src/main/java/com/cfrms/api/core/settings/SettingsService.java) để giữ controller không có `@Transactional` và bảo đảm mọi thay đổi (`setting`, tăng `consent_version`, ghi `history_event` phạm vi `CONFIG`) nằm trọn trong một giao dịch.
- Khóa `night_window_start` / `night_window_end` kiểm chặt 5 ký tự `HH:mm` (`ResolverStyle.STRICT`).
- Lưu ý môi trường Windows có ký tự `Đ` trong đường dẫn: `apps/api/mvnw.cmd` (Maven 3.10.1) gặp lỗi path, cần chạy Maven 3.9.9; `check:dart-client` không chạy được trên path có `Đ` (ngoài phạm vi Story 1.13).
- Đã bổ sung `Role.RESIDENT` vào `AdminSettingsIT` để phủ đủ 4 vai trò bị `403` theo AC.
- Sau review: bổ sung khóa dòng bi quan `@Lock(LockModeType.PESSIMISTIC_WRITE)` theo thứ tự khóa trong [SettingRepository.java](../../apps/api/src/main/java/com/cfrms/api/core/settings/SettingRepository.java) và [SettingsService.java](../../apps/api/src/main/java/com/cfrms/api/core/settings/SettingsService.java), dùng `Math.addExact`, xóa lỗi `value` cũ khi mở lại/gửi lại trong [AdminSettingModal.tsx](../../apps/web/src/components/AdminSettingModal.tsx), bổ sung test đồng thời + symmetric `holidays` + assert dòng bảng, và đồng bộ lại Dart client ở `apps/mobile/lib/api/generated/`.

## Spec Change Log

## Review Triage Log

| Nguồn | Phát hiện | Verdict | Bằng chứng & Hướng xử lý |
|-------|-----------|---------|--------------------------|
| blind-hunter | Dart client (`apps/mobile/lib/api/generated`) chưa đồng bộ với `contracts/openapi.json` | `high` | Xác nhận `.github/workflows/backend-ci.yml` và `mobile-ci.yml` chạy `pnpm check:dart-client`; chạy `pnpm generate:dart-client` từ short path ASCII (`C:\FPT\ATN~1\Code\wrms`) -> **patch**. |
| blind-hunter | Thiếu khóa dòng bi quan khi sửa đồng thời `consent_text` / `holidays` / `compensatory_workdays` | `high` | `SettingRepository` chưa có `@Lock(PESSIMISTIC_WRITE)` nên 2 giao dịch `READ COMMITTED` có thể mất tăng `consent_version` hoặc lưu trùng ngày nghỉ/làm bù -> **patch**. |
| blind-hunter | `PATCH` giá trị trùng giá trị cũ vẫn đổi `updatedAt` và ghi `history_event` | `false` | AC 2 yêu cầu mọi lệnh `PATCH` hợp lệ ghi sự kiện `CONFIG` (tương tự `AdminUnitsCommandUseCase.updateUnit`); `consent_version` đã được chặn tăng trùng bởi `!normalizedValue.equals(oldValue)`. |
| blind-hunter | Thiếu cận trên/ràng buộc chéo mới cho số nguyên và khung giờ đêm | `false` | `SettingKey` và `SettingsService.validateSettingValue` (Story 0.9) chỉ quy định `> 0`, `HH:mm`, semver, ISO dates và tách biệt ngày lễ/làm bù; thêm luật riêng ở `PATCH` sẽ lệch kiểm tra lúc khởi động. |
| blind-hunter | Mảng JSON ngày lễ/làm bù không loại trùng hoặc chuẩn hóa thứ tự khi lưu | `low` | `parseDateArray` đã kiểm định dạng ISO và các điểm đọc dùng `Set.copyOf` nên không gây lỗi chức năng; từ chối vì ít gặp và cần thêm logic serialize lại. |
| blind-hunter | Thiếu `@Valid` / `@NotNull` trên `AdminSettingsController.updateSetting` và `AdminUpdateSettingRequest` | `false` | `SettingsService.validateAndNormalizeForUpdate` kiểm `rawValue == null` và trả `400 VALIDATION_FAILED` ở trường `value` (đã kiểm trong `AdminSettingsIT`). |
| blind-hunter | Lỗi validation cũ còn dính lại khi đóng/mở lại `AdminSettingModal` | `medium` | `useEffect` trong `AdminSettingModal.tsx` chỉ gọi `form.setFieldsValue` mà không xóa `errors` của trường `value` -> **patch**. |
| blind-hunter | Thiếu `encodeURIComponent`, thông báo riêng cho `consent_version`, chặn no-op ở web | `low` | Mọi `SettingKey` chỉ gồm `[a-z_]`, `endpoints.ts` do Orval sinh không sửa tay, và bảng tự làm mới hiện `consent_version` mới sau khi lưu; từ chối (thẩm mỹ). |
| blind-hunter | Thiếu ca test overlap `holidays`, rollback qua `MockMvc`, JSON lỗi, retry web | `low` | Phần `holidays` overlap & ca non-integer do `verification-gap` xử lý; rollback nằm trong `SettingsService` và lỗi malformed JSON đã kiểm ở `ApiErrorIT`. |
| blind-hunter | `ADMIN_SETTING_META` dùng `Record<string, ...>` và chưa format/rút gọn JSON dài trên UI | `low` | Đã khai báo đủ 20 khóa kèm fallback `record.key` và CSS wrap dòng `.admin-setting-value-cell`; từ chối (thẩm mỹ). |
| edge-case-hunter | Ghi đè `consent_version` khi hai `PATCH consent_text` chạy song song | `high` | Chung nguyên nhân với thiếu `PESSIMISTIC_WRITE` trên `SettingRepository` -> **patch**. |
| edge-case-hunter | `holidays` và `compensatory_workdays` có thể lưu đè trùng ngày khi chạy song song | `high` | Chung nguyên nhân với thiếu `PESSIMISTIC_WRITE` theo thứ tự khóa cố định -> **patch**. |
| edge-case-hunter | `currentVersion + 1` có thể tràn số nếu `consent_version == Integer.MAX_VALUE` | `low` | Đổi sang `Math.addExact(currentVersion, 1)` là sửa trực tiếp 1 biểu thức không thêm nhánh -> **patch**. |
| edge-case-hunter | Lỗi `value` cũ còn hiển thị cạnh `Alert` khi gửi lại bị lỗi mạng/chung ở `AdminSettingModal` | `medium` | `handleFinish` chưa xóa lỗi trường `value` trước khi gửi lại -> **patch** (chung nhóm sửa `AdminSettingModal`). |
| verification-gap | `AdminSettingsIT` chưa test overlap chiều `PATCH holidays` và chưa test `PATCH` 200 cho `min_mobile_app_version`, `night_window_*`, `holidays`, `compensatory_workdays` | `medium` | Pre-verified từ `verification-gap` -> **patch** bổ sung các ca kiểm trong `AdminSettingsIT.java`. |
| verification-gap | `AdminSettingsPage.test.tsx` chưa assert hiển thị `valueType`, `value` và `formatSettingUpdatedAt(updatedAt)` trong dòng bảng | `medium` | Pre-verified từ `verification-gap` -> **patch** bổ sung assertion theo dòng trong `AdminSettingsPage.test.tsx`. |

## Verification

**Commands:**
- `cd apps/api && .\mvnw.cmd test` -- expected: pass (`ArchitectureTest`, `SettingKeyAndVersionTest`)
- `cd apps/api && .\mvnw.cmd verify` -- expected: pass (`AdminSettingsIT`, `OpenApiContractIT`, `RoutePrefixAuditIT`, `SettingsStartupAndSeedIT`)
- `bash scripts/ci/check-boundary.sh` -- expected: pass (byte-identical seed files)
- `pnpm check:api-client && pnpm typecheck:api-client && pnpm test:api-client` -- expected: pass
- `pnpm lint:web && pnpm typecheck:web && pnpm test:web` -- expected: pass
