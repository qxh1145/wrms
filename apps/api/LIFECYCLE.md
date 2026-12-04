# Khung `core/lifecycle`, `core/history` và `core/idempotency`

Tài liệu này là hướng dẫn chuẩn cho chủ các epic khi viết lệnh vào `core/lifecycle`, ghi lịch sử qua `core/history`, và chống gửi trùng qua `core/idempotency` (R5, AD-7, AD-9, AD-19, AD-25).

---

## 1. Quy tắc bất biến

1. **Một nơi ghi duy nhất (AD-7 quy tắc 1, AD-27 quy tắc 1):**
   - `core/lifecycle` là nơi duy nhất ghi vào `report`, `report_group`, `task`, `task_member`, `merge_proposal`, `hazard_flag`, `hazard_source`.
   - `core/history` là nơi duy nhất chèn vào `history_event` (chỉ-thêm, trigger DB chặn mọi `UPDATE` và `DELETE`).
   - `core/idempotency` là nơi duy nhất ghi vào `idempotency_key`.
   - Entity và repository của ba gói này luôn để phạm vi package-private; module ngoài chỉ nhận value object bất biến (ví dụ `ReportGroupSnapshot`) hoặc đọc bằng SQL qua `JdbcClient`.
2. **Một use case, một giao dịch (AD-25):**
   - `@Transactional` đặt ở lớp `*UseCase` trong `modules/` hoặc `jobs/`.
   - Mọi hàm ghi của `core/*` dùng `@Transactional(propagation = Propagation.MANDATORY)` và sẽ ném `IllegalTransactionStateException` nếu gọi ngoài giao dịch.
   - Không gọi dịch vụ ngoài (Zalo, AI, FCM, Google Maps) khi đang giữ khóa dòng `report_group`.
3. **Lệnh lifecycle không gọi lệnh lifecycle khác (AD-7 quy tắc 9):**
   - Không một lệnh public nào trong `core/lifecycle` được gọi trực tiếp một lệnh public khác của `core/lifecycle`.
   - Nếu hai hoặc nhiều epic cần dùng chung một đoạn nghiệp vụ (ví dụ tiếp nhận Nhóm, gắn Cờ `PENDING`, thu hồi Nhiệm vụ), phần dùng chung phải được trích thành **bước nội bộ** package-private trong `core/lifecycle`.

---

## 2. Danh sách lệnh `core/lifecycle` và Epic sở hữu

Mỗi chủ epic chịu trách nhiệm viết phần thân của các lệnh thuộc epic mình (bảng theo Structural Seed và `epics.md`):

### 2.1 Nhóm lệnh Phản ánh và Nhóm phản ánh (16 lệnh)

| Lệnh | Epic sở hữu | Mục đích chính |
| --- | --- | --- |
| `submitReport` | Epic 2 | Tạo Phản ánh, tạo Nhóm `SUBMITTED`, ghi lịch sử |
| `applyAnalysis` | Epic 3 | Áp kết quả AI (đề xuất gom, gắn Cờ `PENDING`), trả `"đã áp"` hoặc `"bỏ qua"` |
| `decideMergeProposal` | Epic 4 | Chấp nhận hoặc bác Đề xuất gom; đưa Nhóm nguồn sang `MERGED` |
| `mergeGroups` | Epic 4 | Gộp hai Nhóm theo thứ tự khóa tăng dần; Nhóm nguồn sang `MERGED` |
| `splitReports` | Epic 4 | Tách Phản ánh khỏi Nhóm thành Nhóm mới `SUBMITTED` |
| `changeCategory` | Epic 4 / 12 | Đổi Loại phản ánh (Admin khi `SUBMITTED`; `ownerOfficer` khi `RECEIVED`/`IN_PROGRESS`) |
| `decideFlaggedImage` | Epic 4 | Admin quyết định giữ hoặc loại ảnh bị AI gắn cờ |
| `setRepresentative` | Epic 4 | Admin chọn Phản ánh đại diện của Nhóm |
| `receiveGroup` | Epic 4 | Admin tiếp nhận Nhóm (`SUBMITTED` → `RECEIVED`) và gán `ownerOfficer` |
| `rejectReport` | Epic 4 | Admin từ chối Phản ánh kèm lý do (tách thành Nhóm 1 phần tử `REJECTED`) |
| `transferOwner` | Epic 4 | Admin chuyển quyền phụ trách sang `ownerOfficer` mới |
| `setFinalPriority` | Epic 5 | Cán bộ phụ trách đặt Mức cuối cho Nhóm |
| `assertGroupState` | Epic 0 (khung) / 4 / 5 | Khóa và kiểm trạng thái Nhóm cho use case chỉ ghi bảng của module (Story 4.3 thêm kiểm `ownerOfficer`, Story 5.7 thêm kiểm Người gửi) |
| `revealHidden` | Epic 11 | Admin mở lại dữ liệu đang ẩn để xem trong response (có ghi lịch sử) |
| `purgeReport` | Epic 11 | Xóa dữ liệu hết hạn 90 ngày (theo chủ dữ liệu) |
| `closeOutOfJurisdiction` | Epic 12 | Đóng Nhóm ngoài thẩm quyền (`CLOSED`) |

### 2.2 Nhóm lệnh Nhiệm vụ (14 lệnh)

| Lệnh | Epic sở hữu | Mục đích chính |
| --- | --- | --- |
| `assignTask` | Epic 6 | Giao Nhiệm vụ (`ASSIGNED`) cho Người nhận hoặc Nhóm xử lý |
| `setLeadTask` | Epic 6 | Đặt hoặc đổi Nhiệm vụ của Đơn vị chủ trì |
| `cancelTask` | Epic 6 | Thu hồi Nhiệm vụ (`CANCELLED`) kèm lý do |
| `markTaskRead` | Epic 7 | Ghi mốc `task.read_at` khi Người nhận mở chi tiết lần đầu |
| `acceptTask` | Epic 7 | Người nhận chấp nhận Nhiệm vụ (`ASSIGNED` → `ACCEPTED`) |
| `declineTask` | Epic 7 | Người nhận từ chối Nhiệm vụ (`ASSIGNED` → `DECLINED`) kèm lý do |
| `reviewDecline` | Epic 7 | Cán bộ phụ trách xét lý do từ chối (bác → `ACCEPTED`, hoặc chấp nhận để giao lại) |
| `submitEvidence` | Epic 8 | Người nhận nộp Minh chứng (`ACCEPTED`/`RETURNED` → `SUBMITTED`) |
| `approveTask` | Epic 8 | Cán bộ phụ trách duyệt Minh chứng (`SUBMITTED` → `APPROVED`) |
| `returnTask` | Epic 8 | Cán bộ phụ trách trả lại Minh chứng (`SUBMITTED` → `RETURNED`) kèm lý do |
| `changeDeadline` | Epic 5 | Cán bộ phụ trách đổi Hạn chót của Nhiệm vụ đang mở |
| `markReminderSent` | Epic 11 | Tác vụ nền đánh dấu đã nhắc sắp quá hạn / quá hạn / chưa đọc |
| `recordExternalNotified` | Epic 12 | Ghi nhận đã báo cho Đơn vị phối hợp ngoài hệ thống (`ASSIGNED` → `ACCEPTED`) |
| `recordExternalResult` | Epic 12 | Ghi kết quả từ Đơn vị phối hợp ngoài hệ thống (`ACCEPTED` → `APPROVED`) |

### 2.3 Nhóm lệnh Cờ nguy hại (4 lệnh)

| Lệnh | Epic sở hữu | Mục đích chính |
| --- | --- | --- |
| `raiseHazard` | Epic 12 | Gắn Cờ nguy hại (nguồn hiện trường hoặc gắn tay) |
| `confirmHazard` | Epic 12 | Xác nhận Cờ nguy hại (`PENDING` → `CONFIRMED`) |
| `removeHazard` | Epic 12 | Gỡ Cờ nguy hại (`PENDING`/`CONFIRMED` → `REMOVED`) |
| `closeHazard` | Epic 12 | Ghi Kết thúc xử lý nguy hại (`CONFIRMED` → `RESOLVED`) |

---

## 3. Danh sách bước nội bộ dùng chung (AD-7 quy tắc 9)

Các bước dưới đây nằm package-private trong `core/lifecycle` (do người sở hữu khung bảo trì). Lệnh ở các epic khác nhau **phải gọi các bước này thay vì gọi chéo lệnh public hoặc sao chép logic**:

| Bước nội bộ | Ai gọi | Nhiệm vụ |
| --- | --- | --- |
| `lockGroups(groupIds)` / `lockGroup(groupId)` | Mọi lệnh lifecycle | Khóa bi quan dòng `report_group` theo thứ tự UUID tăng dần, đọc lại trạng thái mới nhất sau khi có khóa |
| `settleGroup(group, initialStatus, actor)` | Mọi lệnh lifecycle ở cuối hàm | Nơi duy nhất xét `RECEIVED → IN_PROGRESS` (Story 7.5) và `IN_PROGRESS → COMPLETED` (Story 8.6), ghi `citizen_answered_at` và chèn thông báo đổi trạng thái |
| `receiveStep(group, ownerOfficer, actor)` | `receiveGroup`, `confirmHazard`, `raiseHazard` (gắn tay trên `SUBMITTED`) | Nơi duy nhất đưa Nhóm `SUBMITTED → RECEIVED`, kiểm tra `ownerOfficer` & ảnh hợp lệ, ghi phiên bản quy tắc phân luồng, lịch sử và thông báo |
| `flagPendingHazardStep(...)` | `applyAnalysis`, `mergeGroups`, `raiseHazard` | Tạo hoặc đưa Cờ về `PENDING`, ghi `hazard_source`, chuyển Nhiệm vụ đang mở sang `ON_HOLD` |
| `confirmHazardStep(...)` | `confirmHazard`, `raiseHazard` (gắn tay) | Đưa Cờ sang `CONFIRMED`, kích hoạt `cancelTaskStep` cho Nhiệm vụ `ON_HOLD` |
| `cancelTaskStep(...)` | `cancelTask`, `confirmHazard` | Đưa Nhiệm vụ sang `CANCELLED` kèm lý do và cập nhật trạng thái mở |
| `markTaskReadIfBlankStep(...)` | `markTaskRead`, `acceptTask`, `declineTask`, `raiseHazard` (khi Người nhận thao tác) | Ghi `task.read_at` một lần nếu còn trống (AD-20 quy tắc 1) |

---

## 4. Khuôn mẫu viết lệnh & Use Case

### 4.1 Trong `*UseCase` (gói `modules/<tên>`)

```java
@Service
public class ExampleSubmitUseCase {

    private final IdempotencyService idempotencyService;
    private final LifecycleCommands lifecycleCommands;

    @Transactional
    public UUID handle(UUID accountId, String idempotencyKey, ExampleRequest request) {
        // 1. Luôn claim Idempotency-Key đầu tiên trong giao dịch (trước mọi kiểm tra trạng thái)
        IdempotencyOutcome outcome = idempotencyService.claim(
            accountId,
            "EXAMPLE_COMMAND",
            idempotencyKey,
            request
        );
        if (outcome instanceof IdempotencyOutcome.Replayed(UUID existingId)) {
            return existingId;
        }
        UUID claimId = ((IdempotencyOutcome.Claimed) outcome).claimId();

        // 2. Gọi đúng một lệnh lifecycle (hoặc assertGroupState nếu chỉ ghi bảng module)
        // Ví dụ: ReportGroupSnapshot group = lifecycleCommands.submitReport(actor, input);

        // 3. Ghi vào bảng riêng của module (sau lệnh lifecycle)
        // ...

        // 4. BẮT BUỘC lưu resourceId trước khi commit giao dịch để lần gửi lại nhận đúng đối tượng
        // idempotencyService.recordResourceId(claimId, group.id());
        // return group.id();
    }
}
```

> **Lưu ý dọn khóa hết hạn (TTL):** Bảng `idempotency_key` có chỉ mục trên `created_at` và đã có tác vụ nền `IdempotencyCleanupJob` + `IdempotencyCleanupUseCase` (lấy `JobAdvisoryLock.IDEMPOTENCY_CLEANUP`, gọi `IdempotencyService.purgeExpiredKeys()` theo cấu hình `cfrms.idempotency.ttl` / `cleanup-interval`).

> **Chuyển đổi tác nhân từ phiên đăng nhập:** Dùng `LifecycleActor.from(authenticatedActor)` (nhận `AuthenticatedActor` từ `core/auth` với `Role` enum).

### 4.2 Trong `core/lifecycle` (khi viết lệnh mới)

1. Khai báo hàm trên `LifecycleCommands` (hoặc service thuộc `core/lifecycle`) với `@Transactional(propagation = Propagation.MANDATORY)`.
2. Bước đầu tiên: gọi `lifecycleSupport.lockGroups(...)` (truyền đủ mọi `groupId` liên quan; hàm tự sắp xếp tăng dần để tránh deadlock).
3. Kiểm tra vai trò/quyền thao tác theo PRD §4.1 và từ chối nếu Nhóm ở `MERGED` (`ApiErrorCode.GROUP_MERGED`).
4. Kiểm tra chuyển trạng thái qua `StateTransitionTables.requireTransition(from, to)` (sai → 409 `INVALID_STATE`).
5. Cập nhật entity thuộc `core/lifecycle` và ghi sự kiện qua `HistoryService` bằng kiểu `HistoryEventPayload` (tuyệt đối không tự ghép JSON và không ghi dữ liệu cá nhân).
6. Kết thúc bằng `lifecycleSupport.settleGroup(group, initialStatus, actor)`.

---

## 5. Quy trình gửi Pull Request vào `core/lifecycle` (R5, M2)

Do 8 epic cùng viết lệnh vào `core/lifecycle`, mọi thay đổi chạm gói `core/lifecycle`, `core/history`, `core/idempotency` hoặc `StateTransitionTables` phải tuân thủ quy trình sau:

1. Tách nhánh từ `develop` (ví dụ `feat/4-3-receive-group`), **không sửa** chữ ký hay hành vi của bước nội bộ đang có nếu chưa thống nhất với người sở hữu khung `core/lifecycle`.
2. Nếu phát hiện cần **bước nội bộ mới** dùng chung giữa 2 epic hoặc cần thêm chuyển trạng thái vào `StateTransitionTables`, mở thảo luận / chốt trước với người sở hữu khung `core/lifecycle`.
3. Mỗi lệnh mới bắt buộc có:
   - Test đơn vị cho nhánh từ chối trạng thái (`StateTransitionTables`) và điều kiện tiên quyết.
   - Test tích hợp trên PostgreSQL thật (Testcontainers) chứng minh `lockGroups`, rollback khi lỗi, ghi `history_event` đúng phạm vi, và pass toàn bộ bộ `ArchitectureTest`.
4. Chạy `apps/api/mvnw -B clean verify` và `bash scripts/ci/check-migrations.sh` đạt 100% trước khi mở PR vào `develop`.
5. Gán **người sở hữu `core/lifecycle` làm reviewer bắt buộc** trên PR; chỉ merge sau khi người sở hữu khung duyệt và toàn bộ CI checks xanh.
