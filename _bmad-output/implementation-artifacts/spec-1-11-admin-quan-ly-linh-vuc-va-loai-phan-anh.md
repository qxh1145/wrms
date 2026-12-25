---
title: 'Story 1.11: Admin quản lý Lĩnh vực và Loại phản ánh'
type: 'feature'
created: '2026-12-19'
status: 'in-review'
route: 'plan-review'
review_loop_iteration: 1
baseline_commit: 'af45424f07483dfca82a41324855bec2b17f1964'
branch: 'feat/1-11-admin-domain-category-management'
context:
  - '_bmad-output/planning-artifacts/epics.md'
  - '_bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md'
  - '_bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md'
  - '_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md'
  - '_bmad-output/implementation-artifacts/epic-1-context.md'
  - 'apps/api/src/main/java/com/cfrms/api/modules/catalog/'
  - 'apps/web/src/pages/AdminUnitsPage.tsx'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Story 1.1 đã nạp 5 Lĩnh vực, 16 Loại phản ánh và cột `hidden_at`, nhưng Admin chưa có route hay màn hình nào để thêm, đổi tên, ẩn hoặc bỏ ẩn danh mục. Danh mục Người dân chọn khi gửi (`GET /resident/categories`) vì vậy chỉ đổi được bằng SQL tay.

**Approach:** Thêm lớp quản trị danh mục vào `modules/catalog`, theo đúng khuôn của Story 1.12 (Đơn vị xử lý): một controller `/api/v1/admin/...`, một query use case chỉ-đọc, một command use case mỗi lệnh một giao dịch, khóa dòng bi quan khi sửa/ẩn, ghi sự kiện `CONFIG` qua `HistoryService`. Thêm mã lỗi `PILOT_DOMAIN_PROTECTED`. Sinh lại OpenAPI, TS client và Dart client. Thêm màn Web-16 "Quản trị · Danh mục" cho `ADMIN`. Không đổi schema, không đổi `GET /resident/categories`, không đụng Story 2.4 hay Epic 3/12.

</frozen-after-approval>

## Boundaries & Constraints

**Always:**
- FR-4; NFR-4; AD-4 (route quản trị dưới `/admin`, đóng với `WARD_LEADER`), AD-8 quy tắc 4 (không xóa cứng `domain`, `category`; ẩn bằng cột thời điểm), AD-9 (sự kiện chỉ-thêm, payload chỉ id/mã/giá trị trạng thái), AD-16 quy tắc 2, 4, 8 (danh mục do Admin sửa; mã Lĩnh vực thí điểm là cấu hình triển khai; mỗi lần sửa ghi `CONFIG`), AD-25 (một use case một giao dịch), AD-27 (một `@Entity` mỗi bảng, `@Transactional` chỉ ở use case, `Instant`, strict `JsonMapper`, lỗi nghiệp vụ qua `BusinessException`).
- Tái dùng bảng `domain`, `category` và cột `hidden_at` của migration `V202612080010__create_catalog.sql`; tái dùng `DomainEntity`, `CategoryEntity`, `DomainRepository`, `CategoryRepository`, `CatalogProperties.pilotDomainCode()`, `ApiErrorField`, `BusinessException`, `HistoryService`, `unwrapApiResponse`, `ApiErrorPanel`.
- Mã Lĩnh vực không đổi sau khi tạo (với mọi Lĩnh vực). Loại phản ánh không chuyển Lĩnh vực. Mã Loại phản ánh do backend sinh; request thêm/sửa Loại phản ánh không có trường `code`.
- Validation chỉ gồm những gì AC và Story 1.12 đã có: trường bắt buộc không được thiếu hoặc rỗng sau khi trim, mã Lĩnh vực không trùng, mã không đổi, Loại không chuyển Lĩnh vực. Không thêm giới hạn độ dài, định dạng mã hay quy tắc chống trùng tên.
- Ẩn Lĩnh vực không ghi gì vào `category`; bỏ ẩn Lĩnh vực không xóa `hidden_at` của Loại đã ẩn riêng.
- Web chỉ gọi backend qua `@cfrms/api-client` đã sinh; mọi quy tắc nghiệp vụ nằm ở backend.

**Never:**
- Không thêm migration, không sửa migration đã merge, không đổi `CatalogSeedUseCase` (nạp lúc khởi động) hay `ResidentCatalogController`.
- Không có route `DELETE` cho Lĩnh vực hay Loại phản ánh; không xóa cứng dòng nào.
- Không có thao tác bật/tắt AI hay chọn Lĩnh vực thí điểm trên giao diện.
- Không chặn gửi phản ánh với Loại đang ẩn (Story 2.4); không đụng Gợi ý phân luồng, quy tắc phân luồng, Nhãn ảnh (Epic 3, Epic 12).
- Không đổi hành vi hay giao diện của Story 1.12 (kể cả nút "Bỏ ẩn" chạy ngay không hỏi của màn Đơn vị).
- Không refactor để dùng chung code giữa Unit và Domain/Category.
- Không cập nhật `sprint-status.yaml`, không commit, không push trong giai đoạn này.

## Hiện trạng source code (đối chiếu tại `af45424`)

| Thành phần | Trạng thái thực tế | Dùng lại thế nào |
|---|---|---|
| Bảng `domain`, `category` (Story 1.1) | Có: `id uuid`, `code text UNIQUE`, `name`, `hidden_at`, `created_at`, `updated_at`; `category.domain_id` FK `RESTRICT`; index `idx_category_domain_id` | Dùng nguyên; ràng buộc `domain_code_key`, `category_code_key` là chốt chống trùng (AD-8 quy tắc 1) |
| `DomainEntity`, `CategoryEntity` | Có, chỉ có constructor và getter | Thêm hàm `rename`, `hide`, `unhide` (giống `UnitEntity.update/hide/unhide`) |
| `DomainRepository`, `CategoryRepository` | Chỉ có `findAllByHiddenAtIsNullOrderByCodeAsc()` | Thêm `existsByCode` (Domain), `findByIdForUpdate` (`PESSIMISTIC_WRITE`) như `UnitRepository`, và truy vấn danh sách đầy đủ có thứ tự |
| `CatalogProperties.pilotDomainCode()` | Có, mặc định `RAC_VE_SINH`, kiểm lúc khởi động | Nguồn duy nhất để đánh dấu và bảo vệ Lĩnh vực thí điểm |
| `GET /api/v1/resident/categories` | Có, trả Lĩnh vực chưa ẩn và Loại chưa ẩn; Loại của Lĩnh vực ẩn tự rơi vì chỉ lặp trên Lĩnh vực chưa ẩn | Không sửa; các AC về resident được kiểm bằng IT gọi route này |
| Guard `/api/v1/admin/**` | `hasRole(ADMIN)` trong `SecurityConfiguration`; mọi vai trò khác (gồm `RESIDENT`) nhận 403; không phiên nhận 401 | Không cần cấu hình thêm |
| `HistoryService.recordConfig` + `HistoryEventPayload` (sealed) | Có; Story 1.12 thêm `UnitConfigChangedPayload(unitId, action)` với action `CREATED`/`UPDATED`/`HIDDEN`/`UNHIDDEN`; cột `event_type` không có CHECK | Thêm payload/loại sự kiện mới, không cần migration |
| `ApiErrorCode` | Chưa có `PILOT_DOMAIN_PROTECTED` | Thêm một giá trị (409); xem mục tác động ở dưới |
| Strict JSON | `FAIL_ON_UNKNOWN_PROPERTIES` bật; trường lạ trả 400 `MALFORMED_REQUEST` | Dùng để từ chối `code` trong request Loại phản ánh |
| Story 1.12 (khuôn mẫu) | `AdminUnitsController`, `AdminUnitsQueryUseCase`, `AdminUnitsCommandUseCase`, `UnitNotFoundException`, `AdminUnitsManagementIT`; web `api/adminUnits.ts`, `AdminUnitsPage`, `AdminUnitModal`, đăng ký route ở `app/roles.tsx` | Chép khuôn, không chia sẻ code với Unit |
| Route `/admin/domains`, `/admin/categories`, client sinh tương ứng | **Chưa có** ở backend, `contracts/openapi.json`, `packages/api-client`, `apps/mobile/lib/api/generated` | Tạo mới |
| `AGENTS.md` | **Không có** trong repo | Quy chuẩn lấy từ `epic-1-context.md`, Architecture Spine, `ArchitectureRules` và code của Story 1.12 |
| `sprint-status.yaml` | Ghi Epic 1 và mọi story `backlog`, kể cả 1.1, 1.3, 1.12 đã có code merge | Không dựa vào file này; không sửa |

## Dependencies & rủi ro tích hợp

- **Story 1.1** (có trong code): schema, seed, cấu hình mã thí điểm, `GET /resident/categories`.
- **Story 1.3** (có trong code): đăng nhập web, cookie phiên, header `X-Client` cho request ghi, cổng `PASSWORD_CHANGE_REQUIRED`.
- **Story 1.12** (merge ở `b71477f`): khuôn backend/web/test.
- **R1 — Dữ liệu test dùng chung DB.** `ResidentCategoriesEndpointIT` khẳng định đúng 5 Lĩnh vực và 16 Loại. IT mới có cùng cấu hình context (`@ActiveProfiles("test")`, `TestcontainersConfiguration`, `AuthProbeSupport`, `@AutoConfigureMockMvc`) nên Spring dùng lại cùng context và cùng container Postgres. Biện pháp: IT mới ghi lại id dòng mình tạo và xóa chúng ở `@AfterEach` bằng `JdbcTemplate` (category trước, domain sau); tên seed bị đổi và `hidden_at` của dòng seed được trả lại trong `finally`. `CatalogStartupAndSeedIT` dùng context khác (DB riêng) nên không bị ảnh hưởng.
- **R2 — Seed lúc khởi động.** `CatalogSeedUseCase` nhận dòng đã có theo mã. Mã Loại do backend sinh có tiền tố `CAT_` mà seed không dùng, nên không đụng mã seed. Mã Lĩnh vực do Admin nhập nếu trùng mã mà seed bản sau thêm vào thì seed coi là "đã có" và bỏ qua, đúng AD-16 quy tắc 6.
- **R3 — Lĩnh vực thí điểm.** Bảo vệ ẩn kiểm bằng `domain.code == pilotDomainCode`, không lưu cờ trong DB. Vì mã Lĩnh vực không đổi được nên cấu hình triển khai không bị lệch.
- **R4 — Mã lỗi mới ảnh hưởng ba client.** Chi tiết ở mục "Tác động của `PILOT_DOMAIN_PROTECTED`".
- **R5 — Story 2.4 / Epic 12.** Loại ẩn vẫn còn dòng và vẫn đọc được theo id; Story 2.4 sẽ tự kiểm `hidden_at` khi gửi. Story 12.1 trỏ quy tắc tới Loại bằng mã, nên mã Loại phải bất biến (đã đảm bảo).

## Quyết định đã chốt (thay cho Open Questions vòng trước)

| # | Câu hỏi | Chốt | Căn cứ |
|---|---|---|---|
| Q1 | Mã Loại do backend sinh | `CAT_` + 32 ký tự hex in hoa của chính UUID `id` dòng mới (không gạch nối). Không vòng thử lại. Chi tiết ở "Sinh mã Loại và an toàn giao dịch" | Story 1.1 "Cần chốt" (1); PK đã duy nhất nên mã suy ra cũng duy nhất |
| Q2 | Kiểm định dạng mã Lĩnh vực | **Không.** Chỉ trim và không rỗng, như mã Đơn vị ở Story 1.12 | Yêu cầu không thêm validation ngoài dự án |
| Q3 | `domainId` không tồn tại khi thêm Loại | 400 `VALIDATION_FAILED`, lỗi trường `domainId`; 404 chỉ dành cho id trên path | AC "Loại phản ánh không có Lĩnh vực bị trả 400 kèm lỗi theo trường"; AC 404 chỉ nói "sửa hoặc ẩn" |
| Q4 | Response của POST tạo mới | 201, không body, header `Location` trỏ tới `/api/v1/admin/domains/{id}` hoặc `/api/v1/admin/categories/{id}` (path đã có `PATCH`). Web làm mới danh sách để thấy mã | Nhất quán Story 1.12; không cần DTO mới |
| Q5 | Thêm Loại dưới Lĩnh vực đang ẩn | Cho phép; Loại mới không hiện với Người dân tới khi bỏ ẩn Lĩnh vực | Nhất quán với việc ẩn Lĩnh vực không đụng tới Loại |
| Q6 | Thứ tự ở `GET /admin/domains` | Lĩnh vực và Loại theo `code` tăng dần, giống `GET /resident/categories` | Nhất quán Story 1.1 |
| Q7 | Ẩn hết Loại của Lĩnh vực thí điểm | Cho phép; AC chỉ bảo vệ Lĩnh vực | FR-4, AC Story 1.11 |
| Q8 | API đọc tên theo id khi ẩn | Không thêm; dòng không bị xóa, entity không lọc ẩn, module sau đọc bằng SQL (AD-27 quy tắc 2) | Không mở rộng phạm vi |
| Q9 | Mã hành động khi sửa tên | `UPDATED`, cùng bộ `CREATED`/`UPDATED`/`HIDDEN`/`UNHIDDEN` của `UnitConfigChangedPayload` | Nhất quán Story 1.12 |
| Q10 | UX "nút Ẩn khóa" vs AC "không hiện nút ẩn" | Theo AC: không render nút Ẩn; hiện câu `web.lock.pilot-domain` | AC ưu tiên hơn mock chưa duyệt |
| Q11 | Nhãn nút bỏ ẩn | "Hiện lại", chạy ngay không mở hộp | Copy deck `web.admin.category` và UX §312 dành riêng cho Web-16; màn Đơn vị giữ nguyên |
| Q12 | Độ dài tên, trùng tên | Không giới hạn độ dài, cho phép trùng tên | Yêu cầu không thêm validation ngoài dự án |

## Thiết kế API

Tất cả dưới `/api/v1/admin`, tag OpenAPI `Admin Catalog` (Dart sinh `AdminCatalogApi`, TS sinh hàm trong `endpoints.ts`). Request ghi từ web mang cookie phiên và `X-Client: web`.

| Method & path | operationId | Request | Thành công | Lỗi |
|---|---|---|---|---|
| `GET /domains` | `listAdminDomains` | — | 200 `AdminDomainsResponse` | 401, 403 |
| `POST /domains` | `createAdminDomain` | `AdminCreateDomainRequest { code, name }` | 201 + `Location` | 400, 401, 403, 409 `ALREADY_EXISTS` |
| `PATCH /domains/{id}` | `updateAdminDomain` | `AdminUpdateDomainRequest { code?, name? }` | 204 | 400, 401, 403, 404 |
| `POST /domains/{id}/hide` | `hideAdminDomain` | — | 204 | 401, 403, 404, 409 `PILOT_DOMAIN_PROTECTED` / `INVALID_STATE` |
| `POST /domains/{id}/unhide` | `unhideAdminDomain` | — | 204 | 401, 403, 404, 409 `INVALID_STATE` |
| `POST /categories` | `createAdminCategory` | `AdminCreateCategoryRequest { domainId, name }` | 201 + `Location` | 400, 401, 403 |
| `PATCH /categories/{id}` | `updateAdminCategory` | `AdminUpdateCategoryRequest { domainId?, name? }` | 204 | 400, 401, 403, 404 |
| `POST /categories/{id}/hide` | `hideAdminCategory` | — | 204 | 401, 403, 404, 409 `INVALID_STATE` |
| `POST /categories/{id}/unhide` | `unhideAdminCategory` | — | 204 | 401, 403, 404, 409 `INVALID_STATE` |

Không có `DELETE`; gọi `DELETE /domains/{id}` hoặc `/categories/{id}` trả 405 `METHOD_NOT_ALLOWED` vì path đã có `PATCH`.

**Response `GET /domains`** (record top-level, tiền tố `Admin`, theo `ArchitectureRules`):

```text
AdminDomainsResponse   { items: AdminDomainItem[] }
AdminDomainItem        { id: uuid, code: string, name: string, pilot: boolean,
                         hiddenAt: Instant | null, categories: AdminCategoryItem[] }
AdminCategoryItem      { id: uuid, code: string, name: string, hiddenAt: Instant | null }
```

Trả mọi dòng, kể cả đang ẩn. `pilot` = `code.equals(pilotDomainCode)`. `AdminCategoryItem.hiddenAt` là **trạng thái ẩn riêng** của Loại (xem mục trạng thái ở dưới); response không có trường suy ra.

**Validation và mã lỗi** (gom hết lỗi trường rồi ném một lần như `AdminUnitsCommandUseCase`; mọi chuỗi được trim):

| Tình huống | HTTP / `code` | `fields[].field` |
|---|---|---|
| Thêm Lĩnh vực thiếu/rỗng `code` | 400 `VALIDATION_FAILED` | `code` |
| Thêm Lĩnh vực thiếu/rỗng `name` | 400 `VALIDATION_FAILED` | `name` |
| Mã Lĩnh vực trùng (kiểm trước + bắt vi phạm `domain_code_key`) | 409 `ALREADY_EXISTS` | `code` |
| Sửa Lĩnh vực có `code` khác null | 400 `VALIDATION_FAILED` | `code` ("Không được thay đổi mã Lĩnh vực.") |
| Sửa Lĩnh vực có `name` rỗng, hoặc body không có trường nào | 400 `VALIDATION_FAILED` | `name` |
| Thêm Loại thiếu `domainId` | 400 `VALIDATION_FAILED` | `domainId` |
| Thêm Loại với `domainId` không tồn tại | 400 `VALIDATION_FAILED` | `domainId` |
| Thêm Loại thiếu/rỗng `name` | 400 `VALIDATION_FAILED` | `name` |
| Request thêm/sửa Loại có trường `code` | 400 `MALFORMED_REQUEST` (strict JSON; schema không có `code`) | — |
| Sửa Loại có `domainId` khác null | 400 `VALIDATION_FAILED` | `domainId` ("Không được chuyển Loại phản ánh sang Lĩnh vực khác.") |
| Sửa Loại có `name` rỗng, hoặc không có `name` | 400 `VALIDATION_FAILED` | `name` |
| id trên path không tồn tại (sửa, ẩn, bỏ ẩn) | 404 `NOT_FOUND` | — |
| `id` trên path không phải UUID | 400 `VALIDATION_FAILED` (handler sẵn có) | `id` |
| Ẩn Lĩnh vực thí điểm | 409 `PILOT_DOMAIN_PROTECTED` | — |
| Ẩn dòng đã ẩn riêng / bỏ ẩn dòng không ẩn riêng | 409 `INVALID_STATE` | — |
| Không phiên | 401 `UNAUTHENTICATED` | — |
| Không phải `ADMIN` (`RESIDENT`, `TASK_ASSIGNEE`, `WARD_OFFICER`, `WARD_LEADER`) | 403 `FORBIDDEN` | — |

`domainId` hay `code` gửi lên có giá trị trùng giá trị hiện tại vẫn bị từ chối, giống cách Story 1.12 xử lý `code` của Đơn vị. Thứ tự kiểm: lệnh sửa kiểm body (400) trước rồi khóa dòng (404); lệnh ẩn Lĩnh vực khóa dòng (404) → thí điểm (409 `PILOT_DOMAIN_PROTECTED`) → trạng thái (409 `INVALID_STATE`).

## Trạng thái ẩn của Loại và của Lĩnh vực cha

Hai khái niệm tách nhau:

- **Ẩn riêng** — `category.hidden_at` khác null. Chỉ `hideCategory` đặt và chỉ `unhideCategory` xóa. Lệnh trên Lĩnh vực không bao giờ ghi cột này.
- **Không hiển thị với Người dân** — Loại không có trong `GET /resident/categories`, xảy ra khi `category.hidden_at` khác null **hoặc** `domain.hidden_at` của Lĩnh vực cha khác null. Đây là trạng thái suy ra lúc đọc, không lưu ở đâu; truy vấn resident hiện có đã tính đúng.

Ma trận lệnh trên Loại (chỉ xét trạng thái ẩn riêng):

| Ẩn riêng của Loại | Lĩnh vực cha | `hide` Loại | `unhide` Loại | Người dân thấy Loại sau lệnh |
|---|---|---|---|---|
| Không | Hiện | 204, thành ẩn riêng | 409 `INVALID_STATE` | Không (sau hide) |
| Có | Hiện | 409 `INVALID_STATE` | 204, hết ẩn riêng | Có (sau unhide) |
| Không | Ẩn | 204, thành ẩn riêng | 409 `INVALID_STATE` | Không |
| Có | Ẩn | 409 `INVALID_STATE` | 204, hết ẩn riêng | Không, tới khi bỏ ẩn Lĩnh vực |

Ẩn/bỏ ẩn Lĩnh vực chỉ đổi `domain.hidden_at`. Bỏ ẩn Lĩnh vực làm hiện lại đúng những Loại không ẩn riêng.

Web suy hiển thị từ hai cột đã có trong response (`category.hiddenAt` và `domain.hiddenAt` của dòng cha), không tự đặt quy tắc mới:
- Cột "Trạng thái" của Loại phản ánh ánh **ẩn riêng**: "Đang ẩn" hoặc "Đang hiện" (copy deck `web.admin.category`).
- Loại "Đang hiện" dưới Lĩnh vực "Đang ẩn" có thêm dòng phụ "Người dân không thấy vì Lĩnh vực đang ẩn".
- Nút của Loại theo ẩn riêng: "Ẩn…" khi không ẩn riêng, "Hiện lại" khi ẩn riêng; không phụ thuộc Lĩnh vực cha.

## Thiết kế nghiệp vụ backend

Toàn bộ nằm trong `com.cfrms.api.modules.catalog` (nơi ghi duy nhất của `domain`, `category`).

- **`AdminCatalogQueryUseCase.listDomains()`** — `@Transactional(readOnly = true)`. Đọc mọi Lĩnh vực và mọi Loại (hai truy vấn có `ORDER BY code`, không N+1), nhóm Loại theo `domainId`, dựng `AdminDomainsResponse`. Không ghi gì.
- **`AdminCatalogCommandUseCase`** — mỗi hàm public `@Transactional`, nhận `AuthenticatedActor`:
  - `createDomain`: kiểm `code`, `name` → `existsByCode` → `saveAndFlush` → `CONFIG` `CREATED`.
  - `updateDomain`: từ chối `code` khác null → kiểm `name` → `findByIdForUpdate` → `rename(name, now)` → `CONFIG` `UPDATED`. Lĩnh vực thí điểm đổi tên được.
  - `hideDomain`: khóa → thí điểm thì `PILOT_DOMAIN_PROTECTED` → đã ẩn thì `INVALID_STATE` → `hide(now)` → `CONFIG` `HIDDEN`.
  - `unhideDomain`: khóa → không ẩn thì `INVALID_STATE` → `unhide(now)` → `CONFIG` `UNHIDDEN`.
  - `createCategory`: kiểm `domainId`, `name` → `domainRepository.existsById` (không thì lỗi trường `domainId`) → sinh id và mã → `saveAndFlush` → `CONFIG` `CREATED`.
  - `updateCategory`: từ chối `domainId` khác null → kiểm `name` → khóa → `rename` → `CONFIG` `UPDATED`.
  - `hideCategory` / `unhideCategory`: khóa → kiểm ẩn riêng → `hide`/`unhide` → `CONFIG` `HIDDEN`/`UNHIDDEN`.
- **Lỗi 404:** `DomainNotFoundException`, `CategoryNotFoundException` (package-private, kế thừa `BusinessException(NOT_FOUND)`), giống `UnitNotFoundException`.
- **Đồng thời:** sửa/ẩn/bỏ ẩn dùng `PESSIMISTIC_WRITE`, nên hai lệnh ẩn cùng lúc chỉ một lệnh thành công, lệnh kia nhận `INVALID_STATE`. Đổi tên đồng thời: lần ghi sau thắng (AD-16 quy tắc 8).

### Sinh mã Loại và an toàn giao dịch

- `createCategory` sinh `UUID id = UUID.randomUUID()` rồi đặt `code = "CAT_" + id.toString().replace("-", "").toUpperCase(Locale.ROOT)`. Mã là hàm của khóa chính nên hai dòng không thể có cùng mã sinh; seed không dùng tiền tố `CAT_` và Admin không đặt được mã Loại, nên không có nguồn trùng nào khác.
- Không có vòng thử lại trong giao dịch. Trên PostgreSQL, một lệnh vi phạm ràng buộc làm giao dịch rơi vào trạng thái hủy và session Hibernate không còn dùng được; thử `INSERT` lần hai trong cùng giao dịch sẽ lỗi. Nếu `category_code_key` vẫn bị vi phạm (chỉ khi dữ liệu bị chèn tay), exception lan ra, cả use case rollback, không có sự kiện `CONFIG`, API trả 500 `INTERNAL_ERROR` qua handler sẵn có.
- Tạo Lĩnh vực giữ đúng khuôn Story 1.12: `existsByCode` chặn trường hợp thường; `saveAndFlush` đặt **trước** `recordConfig` để vi phạm `domain_code_key` (hai request đua) xuất hiện ngay; `catch DataIntegrityViolationException` chỉ đổi thành `BusinessException(ALREADY_EXISTS)` rồi ném tiếp, không gọi thêm câu SQL nào, và `@Transactional` rollback vì đây là exception không kiểm. Không có dòng hay sự kiện nào được ghi.
- Không cần khóa dòng Lĩnh vực khi thêm Loại: Lĩnh vực không bao giờ bị xóa, và FK `RESTRICT` vẫn là chốt cuối.

## Cơ chế ghi sự kiện CONFIG

- Thêm vào `core/history`:
  - `HistoryEventType.DOMAIN_CONFIG_CHANGED`, `HistoryEventType.CATEGORY_CONFIG_CHANGED`.
  - `HistoryEventPayload.DomainConfigChangedPayload(UUID domainId, String action)`.
  - `HistoryEventPayload.CategoryConfigChangedPayload(UUID categoryId, UUID domainId, String action)`.
  - Thêm hai record vào `permits`; constructor `requireNonNull` như `UnitConfigChangedPayload`.
- `action` ∈ `CREATED`, `UPDATED`, `HIDDEN`, `UNHIDDEN`. Payload không chứa tên hiển thị (AD-9 quy tắc 4).
- Gọi `historyService.recordConfig(HistoryActor.user(actor.userId()), payload)` ở cuối mỗi lệnh, sau khi ghi dòng, trong cùng giao dịch. `occurred_at` do `HistoryService` đặt từ `Clock`. Lệnh lỗi thì không có sự kiện.

## Tác động của `PILOT_DOMAIN_PROTECTED`

| Nơi | Tác động | Việc cần làm |
|---|---|---|
| `core/error/ApiErrorCode.java` | Thêm `PILOT_DOMAIN_PROTECTED(HttpStatus.CONFLICT)` | Sửa (bắt buộc) |
| `core/error/ApiErrorMessages.java` | `forCode` là `switch` đủ mọi giá trị; thiếu nhánh là lỗi biên dịch | Thêm hằng câu mặc định và nhánh `case` (bắt buộc) |
| `core/openapi/OpenApiConfiguration` | Enum `ApiErrorCode` trong OpenAPI dựng từ `ApiErrorCode.values()` | Không sửa; giá trị mới tự vào contract |
| `contracts/openapi.json` | Enum đổi; `OpenApiContractIT` so với file đã commit | Sinh lại bằng script (bắt buộc) |
| `packages/api-client/src/generated/models/apiErrorCode.ts` | Union thêm giá trị; `check:api-client` bắt drift | Sinh lại (bắt buộc) |
| `apps/mobile/lib/api/generated/**/api_error_code.dart` | Enum Dart thêm giá trị; `check:dart-client` bắt drift (CI backend và mobile) | Sinh lại (bắt buộc) |
| `apps/mobile/lib/shell/enum_unknown.dart` | Tập viết tay `kKnownApiErrorCodes`; `test/enum_unknown_test.dart` khẳng định tập này bằng enum sinh. Thiếu mã mới thì `flutter test` trong `mobile-ci.yml` đỏ | Thêm `'PILOT_DOMAIN_PROTECTED'` (bắt buộc, một dòng) |
| `apps/web`, `apps/mini-app` | Không có chỗ nào viết tay danh sách mã lỗi hay `switch` đủ mọi mã | Không sửa ngoài màn mới |

**Phát hiện có từ trước:** `kKnownApiErrorCodes` hiện đã thiếu `UNIT_HAS_ASSIGNEES` (Story 1.12 thêm mã vào enum sinh nhưng không thêm vào tập này), nên theo code thì `enum_unknown_test.dart` đang đỏ ở baseline. Chưa chạy xác nhận được trên máy này vì Flutter cục bộ có Dart 3.12.2, dự án cần `^3.14.0`. Chỉ thêm `PILOT_DOMAIN_PROTECTED` thì test vẫn đỏ. Đã chốt thêm cả hai mã, xem mục "Quyết định đã xác nhận trước khi implement".

## Thiết kế giao diện web (Web-16 "Quản trị · Danh mục")

- **Routing và phân quyền:** thêm vào `roleScreenRegistry.ADMIN` mục `{ path: 'admin/catalog', label: 'Danh mục', menuGroup: 'Quản trị', element: <AdminCatalogPage /> }`, đặt giữa "Tài khoản" và "Đơn vị xử lý" theo `web.menu.admin`. Vai trò khác không có mục menu và vào `/admin/catalog` thấy "Không tìm thấy trang" (cơ chế sẵn có của `RoleRouteTree`).
- **Lớp API web** `apps/web/src/api/adminCatalog.ts`: bọc các hàm sinh bằng `unwrapApiResponse`, xuất lại type. Query key `['admin-catalog']`.
- **`AdminCatalogPage`** (khuôn `AdminUnitsPage`):
  - Tiêu đề "Danh mục"; thanh công cụ "Thêm Lĩnh vực…" (nút phụ) và "Thêm Loại phản ánh…" (nút chính, cuối hàng).
  - Một `Table` hai cấp (tree data của antd: Lĩnh vực là dòng cha, Loại là `children`). Cột theo `web.admin.category`: "Tên hiển thị" (kèm mã), "Cấp", "Trạng thái", "Thao tác".
  - Lĩnh vực thí điểm có nhãn "thí điểm"; không render nút Ẩn, thay bằng câu `web.lock.pilot-domain` "Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị."; vẫn có "Đổi tên hiển thị…".
  - Dòng không ẩn riêng: "Đổi tên hiển thị…", "Ẩn…" (mở hộp xác nhận). Dòng ẩn riêng: "Đổi tên hiển thị…", "Hiện lại" (chạy ngay).
  - Trạng thái Loại dưới Lĩnh vực ẩn theo mục "Trạng thái ẩn của Loại và của Lĩnh vực cha".
  - Không có cột, nút hay công tắc nào về AI.
  - Thành công: `Alert` xanh ("Đã lưu …", "Đã ẩn {tên}.", "Đã hiện lại {tên}."), làm mới `['admin-catalog']`. Lỗi lệnh ẩn/hiện: `Alert` đỏ với `message` của backend. Lỗi tải: `ApiErrorPanel` + "Thử lại".
- **`AdminCatalogModal`** (`web.modal.catalog`), ba biến thể:
  - "Thêm Lĩnh vực": ô "Mã" (dòng phụ "Mã không đổi được sau khi tạo.") và "Tên hiển thị"; nút "Thêm".
  - "Thêm Loại phản ánh": `Select` "Lĩnh vực" (mọi Lĩnh vực, Lĩnh vực ẩn có hậu tố "(đang ẩn)"), ô "Tên"; nút "Thêm". Không có ô mã.
  - "Đổi tên hiển thị": mã (Lĩnh vực) hoặc Lĩnh vực (Loại) chỉ đọc, ô tên; nút "Lưu". Request chỉ gửi `name`.
  - Kiểm phía client chỉ là bắt buộc nhập (như `AdminUnitModal`). Lỗi theo trường của backend gắn dưới ô (`code`, `name`, `domainId`); 409 `ALREADY_EXISTS` dưới ô Mã (`web.err.code-taken`); lỗi khác ở `Alert` trong hộp; hộp giữ dữ liệu; chặn gửi hai lần bằng `submittingRef`.
- **`AdminCatalogHideModal`** (`web.modal.hide`): tiêu đề "Ẩn {tên}?"; thân cho Loại: "Người dân không chọn được Loại này khi gửi phản ánh mới; phản ánh cũ vẫn hiện đúng tên."; cho Lĩnh vực: "Người dân không chọn được Lĩnh vực này và mọi Loại của nó khi gửi phản ánh mới."; dòng "Hiện lại được bất cứ lúc nào."; nút "Hủy" và "Ẩn".
- **CSS:** vài lớp `admin-catalog-*` trong `styles.css`; dùng lại `admin-users-toolbar`, `admin-unit-modal-footer`.

## Cập nhật OpenAPI và client sinh

1. Controller + DTO với `@Operation(operationId=…)`, `@ApiResponses` đủ mã như `AdminUnitsController`; `@Schema(requiredMode=…)`, `nullable` cho `hiddenAt`, `code?`, `domainId?`, `name?`.
2. `scripts/contracts/generate-openapi.ps1` (JDK 25 + Docker) → `contracts/openapi.json`.
3. `pnpm generate:api-client` → `packages/api-client/src/generated/**`.
4. `pnpm generate:dart-client` → `apps/mobile/lib/api/generated/**`.
5. Thêm mã mới vào `kKnownApiErrorCodes` (mục tác động ở trên).
6. `pnpm check:clients` phải pass. Không sửa tay file sinh.

## Code Map (file dự kiến)

**Backend — tạo mới** (`apps/api/src/main/java/com/cfrms/api/modules/catalog/`):
- `AdminCatalogController.java`, `AdminCatalogQueryUseCase.java`, `AdminCatalogCommandUseCase.java`
- `AdminDomainsResponse.java`, `AdminDomainItem.java`, `AdminCategoryItem.java`
- `AdminCreateDomainRequest.java`, `AdminUpdateDomainRequest.java`, `AdminCreateCategoryRequest.java`, `AdminUpdateCategoryRequest.java`
- `DomainNotFoundException.java`, `CategoryNotFoundException.java`

**Backend — sửa:**
- `modules/catalog/DomainEntity.java`, `CategoryEntity.java` — `rename`, `hide`, `unhide`.
- `modules/catalog/DomainRepository.java`, `CategoryRepository.java` — `existsByCode`, `findByIdForUpdate`, danh sách có thứ tự.
- `core/error/ApiErrorCode.java`, `core/error/ApiErrorMessages.java` — `PILOT_DOMAIN_PROTECTED`.
- `core/history/HistoryEventType.java`, `core/history/HistoryEventPayload.java` — hai loại sự kiện, hai payload.

**Backend — test tạo mới:** `apps/api/src/test/java/com/cfrms/api/modules/catalog/AdminCatalogManagementIT.java`.

**Hợp đồng và client sinh (tạo lại bằng script):** `contracts/openapi.json`; `packages/api-client/src/generated/**`; `apps/mobile/lib/api/generated/**`.

**Mobile — sửa:** `apps/mobile/lib/shell/enum_unknown.dart` (hai mã lỗi `UNIT_HAS_ASSIGNEES`, `PILOT_DOMAIN_PROTECTED`; xem mục quyết định đã xác nhận).

**Web — tạo mới:** `apps/web/src/api/adminCatalog.ts`, `apps/web/src/api/adminCatalog.test.ts`, `apps/web/src/pages/AdminCatalogPage.tsx`, `apps/web/src/pages/AdminCatalogPage.test.tsx`, `apps/web/src/components/AdminCatalogModal.tsx`, `apps/web/src/components/AdminCatalogHideModal.tsx`.

**Web — sửa:** `apps/web/src/app/roles.tsx`, `apps/web/src/app/RoleRouteTree.test.tsx`, `apps/web/src/styles.css`.

## Tasks & Acceptance

**Execution (thứ tự triển khai):**
- [x] 1. `core/error` — `PILOT_DOMAIN_PROTECTED` trong `ApiErrorCode` và `ApiErrorMessages`.
- [x] 2. `core/history` — `DOMAIN_CONFIG_CHANGED`, `CATEGORY_CONFIG_CHANGED` và hai payload.
- [x] 3. `modules/catalog` entity/repository.
- [x] 4. `modules/catalog` DTO + hai exception 404.
- [x] 5. `AdminCatalogQueryUseCase` + `AdminCatalogCommandUseCase` (validation, sinh mã theo id, khóa dòng, history).
- [x] 6. `AdminCatalogController` với annotation OpenAPI đầy đủ.
- [x] 7. `AdminCatalogManagementIT`; chạy kèm `ResidentCategoriesEndpointIT`, `AdminUnitsManagementIT`, `ArchitectureTest`, `RoutePrefixAuditIT`.
- [x] 8. Sinh lại `contracts/openapi.json`, TS client, Dart client; cập nhật `kKnownApiErrorCodes`; `pnpm check:clients`.
- [x] 9. Web: `api/adminCatalog.ts` + test.
- [x] 10. Web: hai modal, `AdminCatalogPage` + test; route ở `roles.tsx`, `RoleRouteTree.test.tsx`, CSS.
- [x] 11. `pnpm lint:web`, `pnpm typecheck:web`, `pnpm test:web`, build web. Kiểm tay trên trình duyệt chưa làm (xem Implementation Notes).
- [x] 12. Ghi Implementation Notes vào spec; dừng trước commit để review.

**Hạ tầng test của `AdminCatalogManagementIT`:**
- Cùng cấu hình context với `AdminUnitsManagementIT` (khuôn `@BeforeEach` tạo Admin + cookie phiên).
- Helper `requestFor(role, session)` theo `ResidentCategoriesEndpointIT.authenticatedGet`: dựng client theo `role.expectedClientType()` (web dùng cookie + `X-Client: web`; `RESIDENT` dùng bearer + `X-Client: mini_app`; `TASK_ASSIGNEE` dùng bearer + `X-Client: mobile` + header phiên bản app), để mỗi vai trò đi đúng đường xác thực và bị chặn bởi guard vai trò chứ không bởi lỗi client.
- Helper đọc resident: tạo phiên `RESIDENT`, gọi `GET /resident/categories`, trả tập mã Lĩnh vực và mã Loại.
- `@AfterEach`: xóa Loại rồi Lĩnh vực do test tạo (theo id đã ghi), trả `hidden_at = NULL` và tên gốc cho dòng seed đã đụng tới. Không xóa `history_event` (có trigger chặn); truy vấn sự kiện luôn lọc theo id.

**Acceptance Criteria → test case:**

| AC (Story 1.11) | Test backend (`AdminCatalogManagementIT`) | Test web |
|---|---|---|
| **AC1** `GET /admin/domains` trả mọi Lĩnh vực kèm Loại, gồm dòng ẩn, có dấu ẩn và dấu thí điểm | `listsAllDomainsWithCategoriesIncludingHiddenRowsAndPilotFlag`: ẩn một Lĩnh vực và một Loại seed bằng SQL; response có đủ 5 mã Lĩnh vực seed và 16 mã Loại seed; dòng ẩn có `hiddenAt` khác null; `pilot=true` chỉ ở `RAC_VE_SINH`; Loại nằm đúng dưới Lĩnh vực của nó | `AdminCatalogPage.test`: hiện cây hai cấp, "Đang ẩn" ở dòng ẩn, nhãn "thí điểm" |
| **AC1** màn hình không có thao tác bật tắt AI | — (không có route nào liên quan AI) | Không có `role="switch"` và không có chữ "AI" trên trang |
| **AC2** thêm Lĩnh vực (mã + tên) và Loại (tên dưới Lĩnh vực) được lưu; mỗi Loại thuộc đúng một Lĩnh vực | `createsDomainAndCategoryUnderIt`: 201 + `Location`; DB có dòng với tên đã trim; `category.domain_id` là Lĩnh vực đã chọn | Modal thêm Lĩnh vực / thêm Loại gọi đúng hàm với payload đã trim; làm mới danh sách |
| **AC2** mã Lĩnh vực trùng → 409 `ALREADY_EXISTS` | `rejectsDuplicateDomainCodeWithAlreadyExists`: trùng mã vừa tạo và trùng mã seed `TIENG_ON` → 409, `fields[0].field=code`; không thêm dòng, không thêm sự kiện | Lỗi 409 hiện dưới ô Mã, hộp giữ dữ liệu |
| **AC2** Loại nhận mã duy nhất do backend sinh; request thêm/sửa Loại không có trường mã | `generatesCategoryCodeFromIdAndRejectsCodeField`: hai Loại cùng tên có hai mã khác nhau, mỗi mã bằng `CAT_` + hex in hoa của `id`; POST và PATCH có `code` → 400 `MALFORMED_REQUEST`, DB không đổi; `contractHasNoCodeOnCategoryRequests`: đọc `/v3/api-docs` (như `OpenApiFieldNameIT`) khẳng định `AdminCreateCategoryRequest`, `AdminUpdateCategoryRequest` không có property `code` | Modal Loại không có ô mã; payload gửi đi không có `code` |
| **AC2** thiếu mã Lĩnh vực, thiếu tên, Loại không có Lĩnh vực → 400 kèm lỗi theo trường | `validatesRequiredFieldsWithFieldErrors`: Lĩnh vực `{code:" ",name:""}` → trường `code`,`name`; Loại `{name:""}` → `domainId`,`name`; Loại với `domainId` ngẫu nhiên → `domainId` | Lỗi trường từ backend gắn đúng ô |
| **AC3** sửa tên hiển thị Lĩnh vực / Loại được lưu | `renamesDomainAndCategory`: 204, DB đổi tên, mã và `domain_id` không đổi | Modal "Đổi tên hiển thị" chỉ gửi `name`; thông báo thành công |
| **AC3** đổi mã Lĩnh vực hoặc chuyển Loại sang Lĩnh vực khác → 400 | `rejectsDomainCodeChangeAndCategoryMove`: PATCH Lĩnh vực `{code}` (mã khác và mã giống hiện tại) → 400 `code`; PATCH Loại `{domainId}` → 400 `domainId`; DB không đổi | Ô mã / Lĩnh vực chỉ đọc khi đổi tên |
| **AC4** ẩn Loại (`POST /admin/categories/:id/hide`) → resident không còn Loại; dòng còn và đọc được tên theo id | `hiddenCategoryLeavesResidentCatalogButRowRemains`: trước có, sau hide không có trong resident; `SELECT name, hidden_at FROM category WHERE id=?` còn tên, `hidden_at` khác null; `GET /admin/domains` vẫn trả tên | "Ẩn…" mở hộp xác nhận với câu cho Loại; bấm "Ẩn" gọi `hideAdminCategory`; "Hủy" không gọi |
| **AC5** ẩn Lĩnh vực không thí điểm → resident không còn Lĩnh vực và các Loại của nó | `hiddenDomainRemovesItAndItsCategoriesFromResidentCatalog`: ẩn `TIENG_ON`; resident không còn mã Lĩnh vực và cả 3 mã Loại; `category.hidden_at` của 3 Loại vẫn null | Hộp xác nhận với câu cho Lĩnh vực |
| **AC6** bỏ ẩn Lĩnh vực, Loại ẩn riêng vẫn ẩn; mọi dòng đọc được theo id khi đang ẩn | `unhidingDomainKeepsIndividuallyHiddenCategoryHidden`: ẩn Loại A, ẩn Lĩnh vực; SQL theo id đọc được tên Lĩnh vực, A và Loại B còn lại; bỏ ẩn Lĩnh vực → resident có Lĩnh vực và B, không có A; A vẫn `hidden_at` khác null | Loại "Đang hiện" dưới Lĩnh vực ẩn có dòng phụ "Người dân không thấy vì Lĩnh vực đang ẩn"; Loại ẩn riêng hiện "Đang ẩn" |
| Trạng thái ẩn riêng dưới Lĩnh vực ẩn (làm rõ AC6, AC8) | `categoryCommandsUseOwnHiddenStateUnderHiddenDomain`: với Lĩnh vực đang ẩn, hide Loại không ẩn riêng → 204; unhide Loại không ẩn riêng → 409 `INVALID_STATE`; unhide Loại ẩn riêng → 204 nhưng resident vẫn không có tới khi bỏ ẩn Lĩnh vực | Nút của Loại theo ẩn riêng, không theo Lĩnh vực cha |
| **AC7** ẩn Lĩnh vực thí điểm → 409 `PILOT_DOMAIN_PROTECTED`; vẫn đổi được tên | `pilotDomainCannotBeHiddenButCanBeRenamed`: hide → 409 đúng mã, `hidden_at` vẫn null, không có sự kiện `HIDDEN`; PATCH `name` → 204 và tên đổi (trả tên gốc ở `@AfterEach`) | — |
| **AC7** web không hiện nút ẩn cho Lĩnh vực thí điểm | — | Dòng thí điểm không có nút "Ẩn…", có câu `web.lock.pilot-domain`, vẫn có "Đổi tên hiển thị…" |
| **AC8** bỏ ẩn → hiện lại ở resident | `unhideRestoresResidentVisibility` cho cả Lĩnh vực và Loại | "Hiện lại" gọi `unhide…` ngay, không mở hộp; thông báo thành công |
| **AC8** ẩn dòng đã ẩn / bỏ ẩn dòng không ẩn → 409 `INVALID_STATE` | `rejectsInvalidHideUnhideTransitions` cho cả Lĩnh vực và Loại; không thêm sự kiện | Lỗi 409 hiện ở `Alert` của trang |
| **AC9** mỗi thao tác thêm/sửa/ẩn/bỏ ẩn thành công có một sự kiện `CONFIG` ghi Admin, dòng bị tác động, thời điểm | `recordsOneConfigEventPerSuccessfulCommand`: sau chuỗi tạo → sửa → ẩn → bỏ ẩn cho một Lĩnh vực và một Loại, mỗi dòng có đúng 4 sự kiện `scope='CONFIG'` (`DOMAIN_CONFIG_CHANGED` theo `payload->>'domainId'`, `CATEGORY_CONFIG_CHANGED` theo `payload->>'categoryId'`, kèm `domainId`), action `CREATED`,`UPDATED`,`HIDDEN`,`UNHIDDEN`; `actor_type='USER'`, `actor_user_id=adminId`, `occurred_at` khác null. Các lệnh lỗi ở test khác không làm tăng số sự kiện | — |
| **AC9** không có route xóa; ẩn là đặt cột thời điểm | `noDeleteRoutesAndHideSetsTimestamp`: `DELETE /admin/domains/{id}`, `DELETE /admin/categories/{id}` → 405; sau hide số dòng không đổi, `hidden_at` là thời điểm | — |
| **AC10** id không tồn tại khi sửa hoặc ẩn → 404 | `unknownIdsReturn404`: PATCH, hide, unhide với UUID ngẫu nhiên cho cả Lĩnh vực và Loại | — |
| **AC10** tài khoản không phải `ADMIN`, kể cả `WARD_LEADER`, gọi route danh mục dưới `/admin` → 403 | `nonAdminRolesAreForbiddenOnEveryCatalogRoute`: vòng qua `RESIDENT`, `TASK_ASSIGNEE`, `WARD_OFFICER`, `WARD_LEADER` (mỗi vai trò dùng đúng client của mình qua `requestFor`), gọi cả 9 route → 403 `FORBIDDEN`; DB và số sự kiện không đổi. `unauthenticatedCallsReturn401`: không phiên → 401 `UNAUTHENTICATED` | `RoleRouteTree.test`: menu "Danh mục" và `/admin/catalog` chỉ có ở `ADMIN`; `WARD_OFFICER`, `WARD_LEADER` thấy "Không tìm thấy trang" |

Test khác:
- `adminCatalog.test.ts`: wrapper gọi đúng hàm sinh, ném `ApiRequestError` mang `PILOT_DOMAIN_PROTECTED`, `INVALID_STATE`, `ALREADY_EXISTS` (khuôn `adminUnits.test.ts`).
- `AdminCatalogPage.test.tsx`: chặn gửi hai lần khi bấm nhanh; lỗi tải hiện `ApiErrorPanel` và "Thử lại".
- `ArchitectureTest`, `OpenApiContractIT`, `RoutePrefixAuditIT` phải pass mà không sửa luật.
- Mobile `enum_unknown_test.dart` phải pass sau khi cập nhật `kKnownApiErrorCodes` (chạy trên CI hoặc máy có Dart ≥ 3.14).

## Quyết định đã xác nhận trước khi implement

1. **Danh sách mã lỗi viết tay của mobile** (người dùng duyệt 2026-12-19): thêm cả `'PILOT_DOMAIN_PROTECTED'` và `'UNIT_HAS_ASSIGNEES'` vào `kKnownApiErrorCodes` để khớp API contract. `UNIT_HAS_ASSIGNEES` là sửa sai lệch tồn đọng từ Story 1.12, không mở rộng nghiệp vụ.

## Implementation Notes

- **Backend.** Code nằm trong `modules/catalog` theo khuôn Story 1.12, đúng Code Map: controller `AdminCatalogController` (tag `Admin Catalog`, 9 route), `AdminCatalogQueryUseCase` (2 truy vấn có thứ tự, nhóm Loại theo `domainId`), `AdminCatalogCommandUseCase` (mỗi lệnh một `@Transactional`, `findByIdForUpdate` cho sửa/ẩn/bỏ ẩn, sự kiện `CONFIG` ở cuối mỗi lệnh). Không thêm migration; không sửa `CatalogSeedUseCase` hay `ResidentCatalogController`.
- **Sinh mã Loại** theo Q1: `CAT_` + 32 ký tự hex in hoa của UUID `id`, không có vòng thử lại. Tạo Lĩnh vực: `existsByCode`, rồi `saveAndFlush` trước `recordConfig`; vi phạm `domain_code_key` đổi thành 409 `ALREADY_EXISTS` và ném ngay.
- **Thông điệp mặc định** của `PILOT_DOMAIN_PROTECTED` dùng đúng câu `web.lock.pilot-domain`: "Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị."
- **Sửa Lĩnh vực/Loại** bắt buộc có `name` (body rỗng trả lỗi trường `name`), vì đổi tên là trường duy nhất sửa được.
- **Mobile.** `kKnownApiErrorCodes` thêm `UNIT_HAS_ASSIGNEES` (tồn đọng Story 1.12) và `PILOT_DOMAIN_PROTECTED`. Đã đối chiếu bằng script: tập viết tay khớp 25 mã của enum Dart sinh ra (bỏ giá trị sentinel `unknown_default_open_api`).
- **Web.**
  - Route `admin/catalog`, menu "Danh mục" nhóm "Quản trị", đặt giữa "Tài khoản" và "Đơn vị xử lý".
  - Trang là `Table` hai cấp, mọi Lĩnh vực mở sẵn (giữ trạng thái thu gọn theo dòng).
  - Tiêu đề trong trang là "Danh mục Lĩnh vực và Loại phản ánh", vì khung `AppShell` đã hiện "Danh mục" làm tiêu đề màn hình; test route dựa vào hai tiêu đề khác nhau.
  - Thông báo thành công: "Đã lưu Lĩnh vực {tên}.", "Đã lưu Loại phản ánh {tên}.", "Đã lưu tên hiển thị {tên}.", "Đã ẩn {tên}.", "Đã hiện lại {tên}.".
  - Nút "Thêm Loại phản ánh…" bị tắt khi chưa có Lĩnh vực nào.
- **Client sinh.** `pnpm generate:clients` cũng ghi lại một số file Unit/Auth đã có chỉ khác kết thúc dòng (LF so với CRLF trên máy Windows). `git diff` không thấy khác nội dung ở các file này, nên chúng không vào commit. Nội dung thật chỉ đổi ở `contracts/openapi.json`, `endpoints.ts`, `models/index.ts`, `apiErrorCode.ts`, các model/API Dart mới và file chỉ mục Dart.
- **Kết quả kiểm thử** (2026-12-19, JDK 25.0.5, Docker 29.9.3):
  - `scripts/contracts/generate-openapi.ps1`: pass.
  - Failsafe `-Dit.test=AdminCatalogManagementIT,ResidentCategoriesEndpointIT,AdminUnitsManagementIT,RoutePrefixAuditIT,OpenApiContractIT,OpenApiFieldNameIT verify` cùng Surefire `ArchitectureTest`: 33 IT và 16 test kiến trúc pass. `AdminCatalogManagementIT` có 20 test.
  - `.\mvnw.cmd -B --no-transfer-progress clean verify` toàn backend: Surefire 116 test, Failsafe 206 IT, tất cả pass (gồm `OpenApiContractIT`, `CatalogStartupAndSeedIT`, `ResidentCategoriesEndpointIT`).
  - `pnpm generate:clients`, `pnpm check:clients`: pass.
  - `pnpm lint:web`, `pnpm typecheck:web`, `pnpm typecheck:api-client`, `pnpm --filter @cfrms/web build`: pass (build chỉ có cảnh báo kích thước chunk sẵn có).
  - `pnpm test:web`: 66/66 pass. Lần chạy đầu có 2 test cũ bị quá thời gian 5 giây (`RoleRouteTree` "Tài khoản" và `AdminUsersPage` "edits TASK_ASSIGNEE…"); chạy lại thì pass hết.
- **Chưa chạy được:**
  - `flutter test test/enum_unknown_test.dart`: Flutter trên máy có Dart 3.12.2, dự án cần `^3.14.0`; dựa vào `mobile-ci.yml`.
  - Kiểm tay trên trình duyệt với backend local: chưa làm trong lượt này; phần hành vi đã được IT và test web bao phủ.

## Spec Change Log

- 2026-12-19 (vòng 1, sau review của người dùng):
  - Chốt 12 Open Questions thành bảng "Quyết định đã chốt". Đổi so với đề xuất vòng trước: Q2 không kiểm định dạng mã Lĩnh vực; Q4 trả 201 + `Location` không body như Story 1.12 (bỏ DTO `AdminCatalogCreatedResponse`); Q9 dùng `UPDATED` như Story 1.12; Q12 không giới hạn độ dài, cho phép trùng tên.
  - Đổi cách sinh mã Loại thành hàm của UUID khóa chính và bỏ vòng thử lại trong giao dịch; ghi rõ cách xử lý vi phạm ràng buộc cho Lĩnh vực và Loại.
  - Thêm mục "Trạng thái ẩn của Loại và của Lĩnh vực cha" với ma trận lệnh, và test tương ứng.
  - Thêm `RESIDENT` (và đi đúng client cho từng vai trò) vào test phân quyền; thêm test 401.
  - Thêm mục "Tác động của `PILOT_DOMAIN_PROTECTED`", phát hiện `kKnownApiErrorCodes` của mobile phải sửa, và mục cần xác nhận về `UNIT_HAS_ASSIGNEES`.
  - Hoàn thiện bảng AC → test: tách các dòng AC1, AC7, AC8, AC10 thành từng mệnh đề; thêm kiểm schema OpenAPI không có `code` cho request Loại; thêm hạ tầng test và dọn dữ liệu.

- 2026-12-19 (implementation): người dùng duyệt plan và chốt thêm `UNIT_HAS_ASSIGNEES` cùng `PILOT_DOMAIN_PROTECTED` vào `kKnownApiErrorCodes`; mục "Cần xác nhận" đổi thành "Quyết định đã xác nhận"; trạng thái chuyển `in-review`.

## Review Triage Log

## Design Notes

- Giữ hai nhóm route và hai loại sự kiện tách nhau thay vì một endpoint "catalog item" chung: AC nêu path `POST /admin/categories/:id/hide`, và quy tắc hai cấp khác nhau (mã nhập tay vs mã tự sinh; thí điểm chỉ ở Lĩnh vực).
- Request sửa Lĩnh vực giữ trường `code` nullable (giống `AdminUpdateUnitRequest`) để trả lỗi theo trường; request Loại không có `code` theo đúng AC, nên gửi `code` bị strict JSON chặn với `MALFORMED_REQUEST`. Request sửa Loại có `domainId` nullable chỉ để trả lỗi trường khi Admin cố chuyển Lĩnh vực.
- Không cascade ẩn từ Lĩnh vực xuống Loại: "Người dân thấy" được tính lúc đọc, nên bỏ ẩn Lĩnh vực tự giữ đúng trạng thái riêng của từng Loại.

## Verification

**Commands:**
- `.\mvnw.cmd -B --no-transfer-progress "-Dtest=AdminCatalogManagementIT,ResidentCategoriesEndpointIT,AdminUnitsManagementIT,ArchitectureTest,RoutePrefixAuditIT" test` trong `apps/api` — expected: pass.
- `.\mvnw.cmd -B --no-transfer-progress clean verify` trong `apps/api` — expected: toàn bộ backend pass, `OpenApiContractIT` khớp file đã commit.
- `powershell scripts/contracts/generate-openapi.ps1`, rồi `pnpm generate:clients`, rồi `pnpm check:clients` — expected: không drift.
- `pnpm lint:web`, `pnpm typecheck:web`, `pnpm test:web` — expected: pass.
- `flutter test test/enum_unknown_test.dart` trong `apps/mobile` (cần Dart ≥ 3.14; máy hiện tại có 3.12.2 nên dựa vào `mobile-ci.yml`) — expected: pass.

**Manual checks:**
- Backend local + web dev: đăng nhập Admin, mở Quản trị · Danh mục; thêm Lĩnh vực mã trùng thấy lỗi dưới ô Mã; thêm Loại thấy mã `CAT_…` sau khi danh sách làm mới; ẩn/hiện lại Loại và Lĩnh vực; dòng "Rác và vệ sinh môi trường" không có nút Ẩn.
- Ẩn một Lĩnh vực có Loại đang hiện: Loại đó có dòng phụ "Người dân không thấy vì Lĩnh vực đang ẩn".
- Gọi `GET /api/v1/resident/categories` bằng phiên Người dân trước và sau khi ẩn để đối chiếu.
- Đăng nhập `WARD_LEADER`: không có mục Danh mục; gọi thẳng API nhận 403.
