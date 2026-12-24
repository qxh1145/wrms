# Sprint Change Proposal — 24/12/2026

- **Dự án:** WRMS (DATN); tên trong các báo cáo đồ án là CFRMS
- **Người yêu cầu:** quan
- **Chế độ làm việc:** Incremental; tám nhóm đề xuất ở mục 4 được duyệt từng nhóm ngày 24/12/2026
- **Phạm vi thay đổi:** Moderate (bỏ hai story, thêm ba story, sửa 21 story; sửa PRD, kiến trúc và UX; không thêm, bớt hay đổi thứ tự epic)
- **Trạng thái:** người dùng đã duyệt cả bản ngày 24/12/2026; đã áp dụng vào tài liệu ngày 24/12/2026 trên nhánh `docs/correct-course-2026-12-24` (tách từ `develop` sau khi `docs/4-1-hang-cho-chot` được merge). Jira: ngày 24/12/2026 đã thêm ý "đã báo Công ty môi trường lúc nào" vào mô tả Epic 9 (`SCRUM-42`); chưa tạo task cho Story 8.8, 9.15, 9.16 (tạo khi đưa vào sprint).
- **Nguồn:** buổi party mode ngày 23–24/12/2026 (`_bmad-output/party-mode/memories/installed/.memlog.md`, dòng 14–34). Người dùng chốt; nhóm và GVHD chưa duyệt; phường chưa xác nhận.

## 1. Tóm tắt vấn đề

Ngày 23/12/2026 người dùng hỏi nên cấp tài khoản cho cán bộ thế nào, khi đội dọn vệ sinh làm theo ca và không cố định người. Qua brainstorming rồi party mode, người dùng nêu năm điều mà PRD chưa biết:

1. Đội dọn rác thuộc Công ty môi trường của thành phố, ở ngoài phường. Họ không được cấp tài khoản. Cán bộ phường có tài khoản gọi họ đến dọn, rồi ra hiện trường chụp ảnh sau khi dọn xong và gửi lên hệ thống.
2. Cán bộ chụp ảnh cố định theo địa bàn. Vì vậy giữ cách giao Nhiệm vụ cho một người (FR-23).
3. Có lúc hai cán bộ cùng ra hiện trường. Chỉ một người chụp; người đó ghi thêm người đi cùng lúc nộp Minh chứng.
4. Cần một mốc "đã báo bên môi trường". Admin đọc mốc này chỉ để theo dõi tiến độ.
5. Bên môi trường có một số điện thoại chung.

Các điều này đụng tới PRD ở bốn chỗ:

- §5.6 giả định cán bộ Đơn vị xử lý là người xử lý ngoài hiện trường. Với việc dọn rác, giả định này sai.
- FR-24 (Nhóm xử lý) lập nhóm và chọn Trưởng nhóm lúc giao. Thực tế người đi cùng chỉ biết lúc nộp, và họ không cần xem Nhiệm vụ.
- PRD chưa có mốc "đã báo", chưa có số điện thoại trong cấu hình, chưa có nút gọi.
- §9 nói WRMS không theo dõi tiến độ của cơ quan ngoài phường và không có danh bạ cơ quan. Cần nói rõ: mốc mới chỉ ghi việc của cán bộ phường, và một số điện thoại không phải danh bạ.

Loại vấn đề (checklist 1.2): vừa hiểu sai yêu cầu ban đầu (PRD tưởng cán bộ tự dọn), vừa có yêu cầu mới (mốc đã báo, số điện thoại, nút gọi).

**Bằng chứng:** lời người dùng ghi trong memlog của buổi party (dòng 14, 17, 21, 24, 26, 28, 30, 32); `prd.md` câu giả định cuối ở §5.6, FR-24, §9; `epics.md` Story 6.6, 7.8 và 21 story có nhánh thành viên Nhóm xử lý; đơn đăng ký dòng 82 ("assigns tasks … to a team"). Câu 6 và 13 ở mục 3 của `chot-2026-10-29.md` (câu hỏi cho phường) vẫn mở.

## 2. Phân tích tác động

### Epic và story

| Epic | Story | Tác động |
| --- | --- | --- |
| Epic 6 | 6.6 | Bỏ: không còn giao cho Nhóm xử lý |
| Epic 7 | 7.8 | Bỏ: Người đi cùng không xem Nhiệm vụ |
| Epic 8 | 8.8 (mới) | Ghi Người đi cùng khi nộp Minh chứng (FR-24, Cắt-4) |
| Epic 9 | 9.15 (mới) | Gọi Công ty môi trường và ghi Mốc đã báo trên app mobile (FR-64, Cắt-4) |
| Epic 9 | 9.16 (mới) | Xem Mốc đã báo Công ty môi trường trên web (FR-64, Cắt-4) |
| Epic 9, 12 | 9.6, 12.9, 12.10, 12.12, 12.16, 12.20 | On Hold: thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại", nút gọi, thông báo cho Người đi cùng |
| Epic 1, 5 đến 12 | 1.14, 5.3, 5.5, 6.2, 7.1, 7.2, 8.1, 8.5, 9.13, 10.7, 11.1, 11.3, 12.4, 12.15, 12.17 | Bỏ nhánh thành viên Nhóm xử lý |
| (chung) | Requirements Inventory, bảng phủ FR, mô tả Epic 6, 8, 9, dòng về `core/lifecycle` | Đồng bộ theo PRD mới |

Không thêm, bỏ hay đổi thứ tự epic. Mọi story bị chạm đều đang `backlog` trong `sprint-status.yaml`. Epic 6, 7, 8 chưa lên Jira. Story 1.13 (cấu hình) đã xong nhưng không phải mở lại: Story 9.15 chỉ thêm một khóa vào enum.

### Tài liệu khác

- **PRD:** "Cách đọc", §2, §3.3 (UJ-2, UJ-3, UJ-9, UJ-10), §4 (vai trò, thuật ngữ), §4.1, §5.6, FR-3, FR-24, FR-29, FR-33, FR-39, FR-42, FR-43, FR-51, §5.9, FR-62, FR-64 (mới), thống kê Cờ, NFR-4, §9, §10.1, §10.3, §11, §14.1, §15. MVP vẫn đạt: FR-24 và FR-64 đều ở bước cắt 4.
- **Kiến trúc:** 12 chỗ trong `ARCHITECTURE-SPINE.md` (AD-2, AD-4, AD-7, AD-10, AD-16, AD-20, AD-25, bảng thuật ngữ, sơ đồ ER, Capability Map, Stack). Không thêm module hay dịch vụ.
- **UX:** `EXPERIENCE.md`, `DESIGN.md` và năm mockup. Làm bằng `bmad-ux` sau khi nhánh 4.1 được merge.
- **Khác:** `chot-2026-10-29.md`, `reconcile-summary-and-registration.md`, `translations/epics.en.md`, Report 3, Jira, `sprint-status.yaml`.

### Kỹ thuật

- **Backend:**
  - Không tạo bảng `task_member`. Story 6.6 chưa làm, nên không có code phải gỡ.
  - Hai bảng mới, tạo bằng Flyway: `evidence_companion` (`modules/acceptance` ghi) và `env_company_notice` (`modules/tracking` ghi).
  - Lệnh mới `assertTaskState` trong `core/lifecycle`.
  - Khóa setting `ENV_COMPANY_PHONE` trong `core/settings`; phép chiếu `/config` cho `TASK_ASSIGNEE` có khóa này.
  - Loại thông báo mới `TASK_ON_HOLD_COMPANION`.
  - Route mới `POST /api/v1/assignee/tasks/:id/env-company-notices`; route nộp Minh chứng nhận thêm `companionIds`.
- **App mobile (Flutter):** gói `url_launcher` mở màn hình quay số qua `tel:`, không cần quyền `CALL_PHONE`. Câu hỏi "Đã báo được chưa?" hiện khi app nhận `AppLifecycleState.resumed`.
- **Web:** mục "Đã báo Công ty môi trường" ở danh sách Nhiệm vụ và chi tiết Nhóm; Người đi cùng ở chi tiết Nhiệm vụ và màn Nghiệm thu; nhãn cho khóa setting mới ở Cài đặt.
- **Mini App:** không đổi.

### Kết quả checklist

| Mục | Kết quả |
| --- | --- |
| 1.1 Story kích hoạt | Không áp dụng; thay đổi đến từ câu hỏi cấp tài khoản cán bộ, không từ một story |
| 1.2 Loại vấn đề | Xong; hiểu sai yêu cầu ban đầu, cộng yêu cầu mới |
| 1.3 Bằng chứng | Xong; lời người dùng ngày 23/12/2026. Phường chưa xác nhận |
| 2.1 đến 2.5 Tác động lên epic | Xong; không đổi cấu trúc epic; bỏ 2 story, thêm 3, sửa 21 |
| 3.1 PRD | Cần sửa (nhóm 1 đến 4 và đề xuất 8.1); MVP vẫn đạt |
| 3.2 Kiến trúc | Cần sửa 12 chỗ (nhóm 6) |
| 3.3 UX | Cần sửa (nhóm 7), làm bằng `bmad-ux` |
| 3.4 Tài liệu khác | File chốt, bảng đối chiếu đơn đăng ký, bản dịch, Report 3, Jira, `sprint-status.yaml` |
| 4.1 Sửa trực tiếp | Khả thi; công thấp đến vừa, rủi ro thấp |
| 4.2 Rollback | Không cần; mọi story bị chạm đều backlog |
| 4.3 Xét lại MVP | Không cần |
| 4.4 Hướng chọn | Sửa trực tiếp |
| 6.3, 6.4 Duyệt và `sprint-status.yaml` | Người dùng duyệt cả bản ngày 24/12/2026; `sprint-status.yaml` sửa lúc áp dụng (đề xuất 5.8) |

## 3. Hướng xử lý đề xuất

**Sửa trực tiếp** tài liệu. Không hoàn tác, không xét lại MVP.

- **Công:** ước khoảng một đến hai ngày sửa tài liệu (PRD, epics, spine, UX, tài liệu khác). Phần code: bỏ hai story, thêm ba story nhỏ, đều ở bước cắt 4.
- **Rủi ro:** thấp. Ba rủi ro còn lại:
  - Phường không xác nhận rằng Công ty môi trường dọn, hoặc rằng chỉ việc dọn rác cần báo. Khi đó phải sửa lại §5.6 và FR-64.
  - GVHD không chấp nhận lệch dòng 82 của đơn đăng ký. Khi đó khôi phục FR-24, Story 6.6 và 7.8 từ lịch sử git.
  - Thông báo On Hold cho Người đi cùng hiện tên Người nhận và số điện thoại. Đây là một ngoại lệ có tên ở AD-10 quy tắc 7.
- **Lịch:** không đổi lịch sprint. Ba story mới ở bước cắt 4, nên cắt được mà không chạm Lõi.

**Các phương án đã cân nhắc và không chọn:**

- Cấp tài khoản cho đội dọn: họ ở ngoài phường, làm theo ca, không cố định người.
- Giao Nhiệm vụ cho Đơn vị, ai trực thì bấm Nhận: không cần, vì cán bộ chụp ảnh cố định theo địa bàn.
- Giữ Nhóm xử lý như FR-24 cũ: không khớp thực tế, vì người đi cùng chỉ biết lúc nộp.
- Gọi lại thì thêm vào ghi chú của mốc (ý của buổi party): FR-62 không cho sửa mốc qua giao diện. Người dùng chọn ghi thêm một lần mới.
- Gộp 9.15 và 9.16 thành một story: người dùng giữ hai story, để mỗi story chỉ có một client.

**Còn treo, không có trong đề xuất này:**

- Nút gửi vị trí cho Công ty môi trường: vướng §9 và NFR-5.
- Điền sẵn Người nhận theo Khu vực.

## 4. Đề xuất sửa chi tiết

Đề xuất đánh số theo tám nhóm đã duyệt. Vị trí ghi theo mục và ID trong tài liệu, không theo số dòng, trừ vài chỗ trong `epics.md` (số dòng ở commit `d2073c9`).

Bản duyệt ghi `[số mới]` ở bốn chỗ. File này ghi số tạm cho các chỗ đó:

- Quyết định 58 (FR-24) và 59 (FR-64), theo đề xuất 8.3.
- Câu 48 và 49 ở §14.1. Bảng §14 hiện dừng ở câu 47.

Lúc áp dụng, đặt lại các số này nếu đã có số mới.

### PRD (`prds/prd-DATN-2026-10-23/prd.md`)

#### Nhóm 1 — Nền tảng: ai dọn, ai có tài khoản

**Đề xuất 1.1 — §2, bảng CXM, dòng CXM-2, ô "Giả định mặc định"**

Thêm câu cuối:

```
MỚI:
Riêng việc dọn rác: Công ty môi trường của thành phố dọn; Cán bộ phòng ban gọi họ, rồi ra hiện trường chụp Minh chứng sau khi dọn xong (người dùng nêu ngày 23/12/2026, chờ phường xác nhận).
```

**Đề xuất 1.2 — §4, vai trò "Cán bộ phòng ban (Task Assignee)"**

Sửa câu đầu; phần còn lại giữ nguyên.

```
CŨ:
Cán bộ (công chức hoặc viên chức) của một Đơn vị xử lý trong phường, nhận nhiệm vụ và xử lý ngoài hiện trường.

MỚI:
Cán bộ (công chức hoặc viên chức) của một Đơn vị xử lý trong phường, nhận nhiệm vụ và lo cho việc được xử lý ngoài hiện trường. Với việc dọn rác, Cán bộ phòng ban không tự dọn: gọi Công ty môi trường, rồi ra hiện trường chụp Minh chứng sau khi dọn xong. Mỗi cán bộ phụ trách cố định một địa bàn.
```

**Đề xuất 1.3 — §4, thuật ngữ mới, đặt ngay sau "Đơn vị xử lý"**

```
MỚI:
- **Công ty môi trường** — Công ty môi trường đô thị của thành phố, thu gom và dọn rác trên địa bàn phường. Đây là đơn vị ngoài phường: không có tài khoản, không nhận Nhiệm vụ trong WRMS (§3, §9). Cán bộ phòng ban gọi điện báo họ dọn.
```

**Đề xuất 1.4 — §5.6, phần Mô tả**

Thay câu giả định cuối:

```
CŨ:
Toàn bộ nhóm nghiệp vụ này giả định cán bộ của các Đơn vị xử lý là người xử lý ngoài hiện trường.

MỚI:
Với Lĩnh vực Rác và vệ sinh môi trường, Cán bộ phòng ban không tự dọn: gọi Công ty môi trường, rồi ra hiện trường chụp Minh chứng sau khi dọn xong (§14.1, câu 2). Với các Lĩnh vực khác, nhóm nghiệp vụ này vẫn giả định cán bộ của Đơn vị xử lý là người xử lý ngoài hiện trường.
```

**Đề xuất 1.5 — §9, gạch đầu dòng mới ngay sau dòng "cơ quan ngoài phường"**

Nhóm 3 viết tiếp ý này. Áp dụng bản cuối ở đề xuất 3.4, không áp dụng riêng bản này.

**Đề xuất 1.6 — §14.1, thêm một dòng**

Đặt trước dòng 5, vì bảng xếp theo số câu.

```
MỚI:
| 2 | Một phần, cho Lĩnh vực Rác và vệ sinh môi trường: đội dọn thuộc Công ty môi trường ngoài phường, không có tài khoản; Cán bộ phòng ban gọi họ rồi ra hiện trường chụp Minh chứng sau khi dọn; cán bộ chụp ảnh cố định theo địa bàn, nên giữ giao một người (FR-23) (§4, §5.6, §9) | Người dùng | 24/12/2026 | Phường xác nhận; các Lĩnh vực khác vẫn mở (câu 2 ở bảng trên) |
```

Lý do:

- PRD đang tưởng cán bộ tự đi dọn. Thực tế là Công ty môi trường dọn.
- Đề xuất 1.4 chỉ áp dụng cho việc dọn rác, vì người dùng chưa nói gì về Thoát nước và các Lĩnh vực khác.
- Tên "Công ty môi trường" thay cho cách nói "bên môi trường" ở buổi party.

#### Nhóm 2 — Nhóm xử lý thành Người đi cùng

**Đề xuất 2.1 — §4 Thuật ngữ: sửa một mục, xóa hai mục, thêm một mục**

```
CŨ (mục "Người nhận"):
Người duy nhất thao tác trên Nhiệm vụ: chính Cán bộ phòng ban được giao, hoặc Trưởng nhóm nếu giao cho Nhóm xử lý.

MỚI (mục "Người nhận"):
Người duy nhất thao tác trên Nhiệm vụ: Cán bộ phòng ban được giao (FR-23).

XÓA: mục **Nhóm xử lý** và mục **Trưởng nhóm**.

THÊM:
- **Người đi cùng** — Cán bộ phòng ban cùng Đơn vị, đã ra hiện trường cùng Người nhận. Người nhận ghi tên họ lúc nộp Minh chứng (FR-24). Người đi cùng không thao tác trên Nhiệm vụ, chỉ nhận thông báo khi Nhiệm vụ chuyển On Hold. Thay cho Nhóm xử lý và Trưởng nhóm (24/12/2026).
```

**Đề xuất 2.2 — FR-24: viết lại toàn bộ**

```
CŨ (tóm tắt):
#### FR-24: Giao Nhiệm vụ cho Nhóm xử lý
Cán bộ phường chọn các thành viên và một Trưởng nhóm. Nhóm có ít nhất hai người, cùng Đơn vị. Chỉ Trưởng nhóm được thao tác. Mọi thành viên nhận thông báo.

MỚI:
#### FR-24: Ghi Người đi cùng `[CXM-2]`
Người nhận có thể ghi Người đi cùng khi nộp Minh chứng. Realizes UJ-3. Quyết định 58, 24/12/2026.

- Chỉ chọn được Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, đang không bị khóa, và không phải chính Người nhận. Có thể không chọn ai. `[ASSUMPTION: Người đi cùng chỉ chọn trong cùng Đơn vị]`
- Mỗi lần nộp, kể cả nộp lại sau khi bị trả lại, lưu danh sách Người đi cùng của lần đó. Lịch sử giữ các lần trước.
- Người đi cùng không thấy Nhiệm vụ trong app và không thao tác trên Nhiệm vụ. Họ chỉ nhận một loại thông báo: khi Nhiệm vụ chuyển On Hold (FR-33).
- Chi tiết Nhiệm vụ trên web và màn Nghiệm thu hiển thị Người đi cùng của lần nộp gần nhất.
```

**Đề xuất 2.3 — Các chỗ thay chữ ngắn**

| Vị trí | CŨ | MỚI |
| --- | --- | --- |
| §4 "Cờ nguy hại" | Cán bộ phòng ban (Người nhận hoặc thành viên Nhóm xử lý) báo từ hiện trường | Người nhận báo từ hiện trường |
| §4.1, bảng trạng thái Cờ | Người nhận hay thành viên Nhóm xử lý báo từ hiện trường | Người nhận báo từ hiện trường |
| FR-3 | đang là Người nhận hoặc thành viên Nhóm xử lý của Nhiệm vụ đang mở | đang là Người nhận của Nhiệm vụ đang mở |
| §5.6, phần Mô tả | chọn Cán bộ phòng ban hoặc Nhóm xử lý | chọn một Cán bộ phòng ban |
| FR-29 | (chưa có) | Thêm ý: Khi nộp, Người nhận ghi được Người đi cùng (FR-24). |
| FR-33, câu mở đầu | cho Người nhận và thành viên Nhóm xử lý theo sự kiện | cho Người nhận theo sự kiện của Nhiệm vụ, và cho Người đi cùng khi Nhiệm vụ chuyển On Hold |
| FR-39 | nhắc Người nhận và thành viên Nhóm xử lý | nhắc Người nhận |
| FR-42, câu mở đầu | mình là Người nhận hoặc thành viên Nhóm xử lý | mình là Người nhận |
| FR-42, ý Mốc đã đọc | Câu "Thành viên Nhóm xử lý không phải Trưởng nhóm mở chi tiết thì không ghi mốc." | Bỏ câu này |
| FR-42, ý Chi tiết Nhiệm vụ | …, thành viên Nhóm xử lý. | …, Người đi cùng của lần nộp gần nhất (nếu có). |
| FR-42 | Ý "Thành viên không phải Trưởng nhóm thấy chi tiết…" | Xóa cả ý |
| FR-42, ý nút báo nguy hại | Người nhận và mọi thành viên Nhóm xử lý có nút | Người nhận có nút |
| FR-43 | Người nhận và thành viên Nhóm xử lý nhận thông báo | Người nhận nhận thông báo |
| FR-51, nguồn (2) | Người nhận hoặc thành viên Nhóm xử lý bấm | Người nhận bấm |
| FR-62, ý Mốc đã đọc | Câu "Với Nhóm xử lý, chỉ tính Trưởng nhóm" và vế tương ứng trong thẻ `[ASSUMPTION]` | Bỏ |
| Thống kê Cờ theo nguồn | Cán bộ phòng ban gồm Người nhận và thành viên Nhóm xử lý | Người nhận |
| NFR-4 | Nhiệm vụ mình là Người nhận hoặc thành viên Nhóm xử lý | Nhiệm vụ mình là Người nhận |
| §10.3, bước cắt 4 | Nhóm xử lý (FR-24): chỉ giao cho một Cán bộ phòng ban. | Áp dụng bản cuối ở đề xuất 3.3 |
| §15, mục FR-62 | …; với Nhóm xử lý chỉ tính Trưởng nhóm. | Bỏ vế này |
| §15, mục FR-24 | Nhóm xử lý tối thiểu hai người, cùng Đơn vị. | Người đi cùng chỉ chọn trong cùng Đơn vị với Nhiệm vụ. |

**Đề xuất 2.4 — §14.1, thêm một dòng**

```
MỚI:
| 48 | Bỏ Nhóm xử lý. Mỗi Nhiệm vụ có một Người nhận; Người nhận ghi Người đi cùng (cùng Đơn vị) lúc nộp Minh chứng; Người đi cùng chỉ nhận thông báo On Hold (FR-24) | Người dùng | 24/12/2026 | Báo GVHD: lệch dòng 82 của đơn đăng ký ("assigns tasks ... to a team") |
```

Lý do:

- Theo người dùng, chỉ một người chụp ảnh, rồi ghi thêm người đi cùng.
- "Realizes UJ-3" khớp với UJ-3 viết lại ở đề xuất 4.2.

#### Nhóm 3 — Mốc đã báo, số điện thoại, nút gọi, cảnh báo On Hold

**Đề xuất 3.1 — FR-64 mới, đặt ngay sau FR-62, cuối §5.9**

```
MỚI:
#### FR-64: Ghi Mốc đã báo Công ty môi trường `[CXM-2]`
Người nhận có thể gọi Công ty môi trường từ app và ghi Mốc đã báo Công ty môi trường. Admin, Cán bộ phường và Lãnh đạo xem mốc này để theo dõi tiến độ. Realizes UJ-3, UJ-10. Quyết định 59, 24/12/2026.

**Consequences (testable):**
- Chỉ áp dụng cho Nhiệm vụ có Người nhận, thuộc Nhóm của Lĩnh vực thí điểm. `[ASSUMPTION: chỉ việc dọn rác cần báo Công ty môi trường]`
- Khi Nhiệm vụ ở Accepted hoặc Returned, chi tiết Nhiệm vụ có nút "Gọi Công ty môi trường". Nút mở màn hình quay số của máy, điền sẵn số trong cấu hình. Cấu hình chưa có số thì không hiện nút. `[ASSUMPTION: chỉ ghi mốc ở Accepted hoặc Returned]`
- Bấm gọi chưa ghi mốc. Khi Người nhận quay lại app, app hỏi "Đã báo được chưa?":
  - Chọn "Đã báo": app mở form ghi mốc, kênh điền sẵn "gọi điện".
  - Chọn "Chưa": app không ghi gì.
- Người nhận cũng ghi được mốc mà không qua nút gọi, giống "đã báo" ở FR-59. Form có kênh (gọi điện, trực tiếp, văn bản) và ghi chú không bắt buộc. Thời điểm là giờ hệ thống lúc lưu.
- Báo lại thì ghi thêm một lần, ví dụ sau khi Nhiệm vụ bị trả lại. Mốc hiện lần gần nhất. Các lần trước có trong lịch sử (FR-35). Không sửa, không xóa mốc qua giao diện.
- Mốc không bắt buộc: chưa có mốc vẫn nộp Minh chứng được (FR-29). Hệ thống không nhắc. Mốc không vào dashboard, thống kê hay số liệu đo SM (FR-37, FR-38).
- Mốc hiện cạnh Mốc đã đọc và Mốc đã xử lý, cùng chỗ và cùng phạm vi xem như FR-62. Chưa có mốc thì hiện "—". Người nhận thấy lần báo gần nhất trên chi tiết Nhiệm vụ.
```

**Đề xuất 3.2 — §4 Thuật ngữ: thêm mục ngay sau "Mốc đã xử lý"**

```
MỚI:
- **Mốc đã báo Công ty môi trường** — Lần gần nhất Người nhận ghi là đã báo Công ty môi trường đến dọn, kèm kênh và ghi chú (FR-64). Không bắt buộc. Mốc này ghi việc của cán bộ, không phải tiến độ dọn.
```

**Đề xuất 3.3 — Các chỗ thay chữ**

| Vị trí | CŨ | MỚI |
| --- | --- | --- |
| "Cách đọc", đầu PRD (thêm lúc ghép file, cùng loại với §10.1) | FR đánh số toàn cục, từ FR-1 đến FR-63. | FR đánh số toàn cục, từ FR-1 đến FR-64. |
| §2, ý "Nếu đến 01/01/2027…" | …Lĩnh vực thí điểm, mốc nhắc hạn và hạn đọc nằm trong danh mục hoặc cấu hình | …Lĩnh vực thí điểm, mốc nhắc hạn, hạn đọc và số điện thoại Công ty môi trường nằm trong danh mục hoặc cấu hình |
| §5.9, phần Mô tả | …theo dõi Người nhận (FR-62). | Giữ nguyên, thêm câu: "Với việc dọn rác, Người nhận ghi thêm Mốc đã báo Công ty môi trường (FR-64)." |
| FR-62, ý hiển thị | Chi tiết Nhóm và danh sách Nhiệm vụ (FR-22) hiển thị các mốc kèm thời điểm. | …hiển thị các mốc kèm thời điểm, kể cả Mốc đã báo Công ty môi trường (FR-64). |
| FR-42, ý On Hold | …cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải"; không có nút chấp nhận… | …cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải". Nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, cảnh báo có thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" và nút "Gọi Công ty môi trường". Gọi từ đây thì app không hỏi, không ghi mốc. Không có nút chấp nhận… (phần sau giữ nguyên) |
| FR-33, ý On Hold | (nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường) | (nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường; nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, thêm "Gọi ngay cho đơn vị đang dọn để dừng lại" kèm số điện thoại trong cấu hình) |
| FR-33, ý cuối | Thông báo mở thẳng tới Nhiệm vụ liên quan trong app. | …trong app. Riêng thông báo On Hold gửi Người đi cùng chứa đủ nội dung ngay trong thông báo, và không mở chi tiết Nhiệm vụ (FR-24). |
| §10.1 | FR-1 đến FR-63 | FR-1 đến FR-64 |
| §10.3, bước cắt 4 (bản cuối, thay đề xuất 2.3) | Nhóm xử lý (FR-24): chỉ giao cho một Cán bộ phòng ban. | Người đi cùng (FR-24) và Mốc đã báo Công ty môi trường (FR-64): không ghi Người đi cùng, không có nút gọi và mốc. Cảnh báo On Hold vẫn giữ câu "Gọi ngay cho đơn vị đang dọn để dừng lại". |

**Đề xuất 3.4 — §9, gạch đầu dòng mới (bản cuối, gộp đề xuất 1.5)**

```
MỚI (đặt ngay sau dòng "cơ quan ngoài phường"):
- Công ty môi trường (§4) cũng ở ngoài phường: WRMS không cấp tài khoản và không giao Nhiệm vụ cho họ. Cán bộ phòng ban gọi điện báo họ dọn. Cuộc gọi đi qua điện thoại, không qua WRMS. Mốc đã báo (FR-64) chỉ ghi việc cán bộ đã báo. WRMS không theo dõi tiến độ dọn của Công ty môi trường. Một số điện thoại chung trong cấu hình không phải là danh bạ cơ quan.
```

**Đề xuất 3.5 — §14.1 và §15**

```
MỚI (§14.1):
| 49 | Công ty môi trường có một số điện thoại chung, đặt trong cấu hình. Người nhận gọi từ app và ghi Mốc đã báo, không bắt buộc. Admin đọc mốc để theo dõi tiến độ; không nhắc, không số liệu (FR-64). Cảnh báo On Hold thêm câu gọi để dừng dọn (FR-33, FR-42) | Người dùng | 24/12/2026 | Phường cho số điện thoại; xác nhận chỉ việc dọn rác cần báo |

MỚI (§15, nhóm "Cần UBND phường xác nhận"):
- FR-64 — chỉ việc dọn rác cần báo Công ty môi trường.

MỚI (§15, nhóm "Nhóm tự chốt"):
- FR-64 — chỉ ghi mốc ở Accepted hoặc Returned.
```

Lý do:

- Giữ đúng điều buổi party đã chốt: mốc theo kiểu "đã báo" của FR-59, không bắt buộc, trống thì hiện "—"; không nhắc, không số liệu; một số điện thoại chung; hỏi "Đã báo được chưa?" sau khi gọi rồi mới ghi mốc.
- Một điểm lệch so với party: party nói gọi lại thì ghi vào ghi chú. FR-62 không cho sửa mốc qua giao diện, nên mỗi lần báo là một lần ghi mới. Người dùng chọn cách này ngày 24/12/2026.
- Ba điểm party chưa bàn: chỉ áp dụng cho việc dọn rác; chỉ ghi ở Accepted hoặc Returned; FR-64 nằm ở bước cắt 4.
- Người đi cùng không xem được Nhiệm vụ (nhóm 2). Vì vậy thông báo On Hold gửi họ phải chứa đủ nội dung.

#### Nhóm 4 — Hành trình người dùng (§3.3)

**Đề xuất 4.1 — UJ-2: sửa một câu và danh sách FR**

```
CŨ:
…rồi giao nhiệm vụ cho một nhóm xử lý hai người của một phòng ban, chọn anh Tuấn làm trưởng nhóm, hạn chót sau hai ngày.

MỚI:
…rồi giao nhiệm vụ cho anh Tuấn, cán bộ phòng ban phụ trách địa bàn đó, hạn chót sau hai ngày.
```

Dòng Realizes: thay FR-24 bằng FR-23.

**Đề xuất 4.2 — UJ-3: viết lại toàn bộ**

```
CŨ (tóm tắt):
**UJ-3. Anh Tuấn dọn xong và bị trả lại một lần.** …xem ảnh và vị trí, hạn chót, thành viên nhóm. Anh chấp nhận… Anh cho người dọn, chụp ba ảnh sau xử lý và nộp minh chứng. Anh Minh xem và trả lại vì còn sót nệm cũ ở góc bãi. Anh Tuấn nhận thông báo kèm lý do, quay lại dọn nốt, nộp lại. Thành viên còn lại của nhóm chỉ xem và nhận thông báo.

MỚI:
**UJ-3. Anh Tuấn báo Công ty môi trường dọn, chụp minh chứng và bị trả lại một lần.** `[CXM-2]`
Anh Tuấn là cán bộ một phòng ban của phường. Anh phụ trách cố định một địa bàn và làm việc ngoài hiện trường bằng điện thoại. Anh nhận thông báo có nhiệm vụ mới, mở app, xem ảnh, vị trí và hạn chót. Anh chấp nhận; phản ánh chuyển In Progress và chị Lan được báo. Anh bấm "Gọi Công ty môi trường" và báo họ đến dọn. Quay lại app, anh chọn "Đã báo"; mốc được ghi với kênh "gọi điện" và giờ hệ thống. Chiều hôm sau, 24 giờ trước hạn chót, app nhắc anh nhiệm vụ sắp quá hạn. Công ty môi trường dọn xong. Anh Tuấn cùng anh Nam, một đồng nghiệp cùng phòng, ra hiện trường. Anh Tuấn chụp ba ảnh sau xử lý, ghi anh Nam là Người đi cùng, rồi nộp minh chứng. Anh Minh xem và trả lại vì còn sót nệm cũ ở góc bãi. Anh Tuấn nhận thông báo kèm lý do. Anh gọi lại Công ty môi trường và ghi thêm một lần báo. Khi họ dọn nốt, anh ra chụp lại và nộp lại. Anh Nam không nhận thông báo nào, vì Nhiệm vụ không chuyển sang On Hold. **Edge case:** cấu hình chưa có số của Công ty môi trường, nên app không hiện nút gọi. Anh Tuấn gọi bằng danh bạ trong máy, rồi tự ghi mốc với kênh "gọi điện".
Realizes FR-24, FR-26, FR-29, FR-30, FR-33, FR-39, FR-42, FR-44, FR-64.
```

**Đề xuất 4.3 — UJ-9: sửa Edge case 1, thêm Edge case 3**

```
CŨ (Edge case 1, câu đầu):
Anh Tuấn được giao dọn một đống xà bần, tới nơi thì thấy một túi kim tiêm.

MỚI:
Anh Tuấn được giao một đống xà bần. Anh ra xem hiện trường trước khi gọi Công ty môi trường, và thấy một túi kim tiêm.

CŨ (Edge case 1, câu cuối):
…và anh giao anh Tuấn dọn phần xà bần còn lại.

MỚI:
…và anh giao cho anh Tuấn một Nhiệm vụ mới. Anh Tuấn báo Công ty môi trường đến dọn phần xà bần còn lại.

THÊM:
**Edge case 3:** anh Tuấn đã báo Công ty môi trường đến dọn một bãi rác. Lúc đó anh đang ở trụ sở phường. Chị Hà gộp vào Nhóm một phản ánh mới. Phản ánh này có ảnh can hóa chất và đang có Cờ nguy hại chờ xác nhận. Nhiệm vụ của anh Tuấn chuyển sang On Hold. Anh nhận thông báo ưu tiên cao "Gọi ngay cho đơn vị đang dọn để dừng lại". Anh bấm nút gọi trên dải đỏ và báo họ dừng.
```

Dòng Realizes: thêm FR-64.

**Đề xuất 4.4 — UJ-10: thêm mục đã báo và một câu**

```
CŨ:
Mỗi dòng cho thấy Đơn vị xử lý, Người nhận, đã đọc lúc nào, đã xử lý chưa, và Hạn chót.

MỚI:
Mỗi dòng cho thấy Đơn vị xử lý, Người nhận, đã đọc lúc nào, đã xử lý chưa, và Hạn chót. Với việc dọn rác, dòng còn cho thấy đã báo Công ty môi trường lúc nào.

THÊM (sau đoạn lọc "chưa đọc"):
Một Nhiệm vụ dọn rác khác đã được chấp nhận từ thứ Năm, nhưng mục đã báo vẫn hiện "—". Mốc này không bắt buộc, nên chị chỉ ghi lại để hỏi trong buổi giao ban.
```

Dòng Realizes: thêm FR-64.

Lý do:

- Trong UJ-3, anh Tuấn không còn tự dọn. Anh gọi Công ty môi trường, rồi ra hiện trường chụp ảnh, đúng như người dùng kể.
- Mỗi tính năng mới có một cảnh, viết được thành ca kiểm thử: Người đi cùng (UJ-3), gọi lại sau khi bị trả lại (UJ-3), nút gọi khi On Hold (UJ-9), mốc "—" vì không bắt buộc (UJ-10).
- Edge case 3 dùng nguồn "gộp nhóm" (FR-51, nguồn 4). Nguồn này đưa Nhiệm vụ vào On Hold và giữ ở đó. Nếu cán bộ gắn cờ tay thì Nhiệm vụ sang Cancelled ngay.
- Anh Nam là nhân vật mới; tên này chưa có trong tài liệu nào.

#### Đề xuất 8.1 — §11, thay đổi so với đơn đăng ký (duyệt ở nhóm 8)

```
CŨ:
Sáu thay đổi so với đơn đăng ký cần báo GVHD: … 6. Kế hoạch dữ liệu, baseline và thử nghiệm mới (addendum của PRD).

MỚI:
Bảy thay đổi so với đơn đăng ký cần báo GVHD: … (mục 1 đến 6 giữ nguyên)
7. Giao nhiệm vụ. Đơn ghi "Admin assigns tasks to individuals or to a team with a team leader" (dòng 82). PRD chỉ giao cho một người, là Người nhận. Người nhận ghi Người đi cùng khi nộp Minh chứng (FR-24, sửa 24/12/2026). Lý do: đội dọn là Công ty môi trường ở ngoài phường, và cán bộ chụp ảnh cố định theo địa bàn. Dòng 84 ("One team member uploads…") vẫn khớp.
```

Sửa thêm hai chỗ ở §11: "cùng sáu thay đổi trên" thành "cùng bảy thay đổi trên"; dòng GVHD trong bảng của §11 ghi "cập nhật 24/12/2026".

Lý do: danh sách ở §11 chưa có mục về giao cho nhóm.

### Story (`epics.md`, `sprint-status.yaml`)

#### Nhóm 5 — Epics và `sprint-status.yaml`

**Đề xuất 5.1 — Bỏ Story 6.6 và Story 7.8**

- Bỏ cả hai: 6.6 "Giao Nhiệm vụ cho Nhóm xử lý" và 7.8 "Thành viên Nhóm xử lý xem Nhiệm vụ ở chế độ chỉ xem".
- Lý do: không còn lập nhóm lúc giao việc, và Người đi cùng không xem được Nhiệm vụ.
- Bảng `task_member` bỏ theo.

**Đề xuất 5.2 — Story mới 8.8, đặt sau Story 8.7 (Epic 8, Cắt-4)**

```
### Story 8.8: Ghi Người đi cùng khi nộp Minh chứng

Là Người nhận,
tôi muốn ghi đồng nghiệp đã ra hiện trường cùng tôi khi nộp Minh chứng,
để Cán bộ phường biết ai đã có mặt, và người đó được báo nếu Nhiệm vụ chuyển On Hold.

**Acceptance Criteria:**

**Given** form nộp Minh chứng của Story 8.1
**When** tôi mở mục "Người đi cùng"
**Then** danh sách chỉ gồm Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, không bị khóa, trừ chính tôi
**And** mục này không bắt buộc; chọn được nhiều người

**Given** tôi chọn n người (n ≥ 0) rồi nộp
**When** app gọi `POST /api/v1/assignee/tasks/:id/evidence` kèm `companionIds`
**Then** trong cùng giao dịch của Story 8.1, `modules/acceptance` ghi mỗi người một dòng `evidence_companion` gắn với dòng `evidence` mới
**And** bảng `evidence_companion` được tạo bằng Flyway trong story này; nơi ghi duy nhất là `modules/acceptance`; khóa duy nhất trên cặp (Minh chứng, người)
**And** sự kiện lịch sử của lần nộp ghi id các Người đi cùng; Người đi cùng không nhận thông báo nào

**Given** `companionIds` có người khác Đơn vị, không phải Cán bộ phòng ban, đang bị khóa, bị trùng, hoặc là chính tôi
**When** backend kiểm
**Then** trả 400 kèm `fields` và không ghi gì

**Given** Nhiệm vụ bị trả lại, rồi được nộp lại với danh sách khác
**Then** lần nộp mới có danh sách riêng; danh sách của lần trước vẫn giữ trong lịch sử

**Given** Nhiệm vụ đã có Minh chứng
**When** Cán bộ phường mở chi tiết Nhiệm vụ trên web (Story 5.3) hoặc màn Nghiệm thu (Story 8.3), hoặc Người nhận mở chi tiết trên app (Story 7.2)
**Then** thấy Người đi cùng của lần nộp gần nhất; không có ai thì không hiện mục này

**Given** tôi chỉ là Người đi cùng của một Nhiệm vụ
**When** gọi `GET /api/v1/assignee/tasks` hoặc `GET /api/v1/assignee/tasks/:id`
**Then** Nhiệm vụ không có trong danh sách; gọi chi tiết thì nhận 404

**Given** app gửi lại cùng `Idempotency-Key`
**Then** không có dòng `evidence_companion` thứ hai

**Yêu cầu:** FR-24; FR-29, FR-35, FR-42; NFR-4; AD-19, AD-25. Tầng: Cắt-4 (khi cắt thì form nộp không có mục Người đi cùng). Cần: Story 8.1, 8.3, 5.3, 7.2. Không gồm: thông báo On Hold cho Người đi cùng (Story 12.9).
```

**Đề xuất 5.3 — Story mới 9.15, đặt sau Story 9.14 (Epic 9, Cắt-4)**

```
### Story 9.15: Gọi Công ty môi trường và ghi Mốc đã báo trên app mobile

Là Người nhận của một Nhiệm vụ dọn rác,
tôi muốn gọi Công ty môi trường ngay từ app và ghi lại lúc đã báo,
để Admin theo dõi được tiến độ mà tôi không phải tự ghi giờ.

**Acceptance Criteria:**

**Given** enum của `core/settings`
**Then** có khóa `ENV_COMPANY_PHONE` kiểu số điện thoại, mặc định trống; Admin sửa ở màn hình của Story 1.13
**And** phép chiếu `/config` cho `TASK_ASSIGNEE` có số này, hoặc `null` khi trống

**Given** Nhiệm vụ của tôi ở Accepted hoặc Returned, thuộc Nhóm có Lĩnh vực thí điểm, và cấu hình đã có số
**When** tôi mở chi tiết trên app
**Then** có nút "Gọi Công ty môi trường"; bấm nút thì app mở màn hình quay số qua `tel:`
**And** app không xin quyền gọi điện và không gọi backend

**Given** tôi vừa bấm gọi
**When** app trở lại tiền cảnh
**Then** app hỏi "Đã báo được chưa?"
**And** chọn "Đã báo": app mở form ghi mốc, kênh "gọi điện" điền sẵn
**And** chọn "Chưa": app đóng hộp thoại, không ghi gì

**Given** Nhiệm vụ như trên, kể cả khi cấu hình chưa có số
**When** tôi bấm "Ghi đã báo", chọn kênh (gọi điện, trực tiếp, văn bản), có thể thêm ghi chú, rồi lưu
**Then** app gọi `POST /api/v1/assignee/tasks/:id/env-company-notices`
**And** `modules/tracking` ghi một dòng `env_company_notice`: thời điểm lấy theo giờ server, kênh, ghi chú, người ghi
**And** có một sự kiện lịch sử; không ai nhận thông báo

**Given** Nhiệm vụ đã có một lần ghi
**When** tôi ghi thêm
**Then** có thêm một dòng mới; chi tiết trên app hiện lần gần nhất; không có route nào sửa hay xóa

**Given** Nhiệm vụ không ở Accepted hoặc Returned
**When** gọi lệnh
**Then** backend trả 409 `INVALID_STATE`; app không hiện hai nút
**And** Nhiệm vụ thuộc Lĩnh vực khác thì backend trả 409 `NOT_APPLICABLE`
**And** người gọi không phải Người nhận (kể cả Người đi cùng) thì nhận 404
**And** kênh sai hoặc ghi chú quá dài thì nhận 400 kèm `fields`

**Given** cấu hình có số và Nhiệm vụ thuộc Lĩnh vực thí điểm
**When** hệ thống dựng nội dung `TASK_ON_HOLD` (Story 9.6)
**Then** câu "Gọi ngay cho đơn vị đang dọn để dừng lại" có kèm số đó

**Yêu cầu:** FR-64; FR-33, FR-35, FR-62; NFR-4; AD-2, AD-16. Tầng: Cắt-4. Cần: Story 1.13, 7.2, 7.5, 8.5. Không gồm: hiển thị trên web (Story 9.16); nút gọi trên dải đỏ On Hold (Story 12.10).
```

**Đề xuất 5.4 — Story mới 9.16, đặt sau Story 9.15 (Epic 9, Cắt-4)**

```
### Story 9.16: Xem Mốc đã báo Công ty môi trường trên web

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn thấy Người nhận đã báo Công ty môi trường lúc nào,
để theo dõi tiến độ dọn rác mà không phải gọi hỏi.

**Acceptance Criteria:**

**Given** một Nhiệm vụ có Người nhận, thuộc Nhóm có Lĩnh vực thí điểm
**When** xem danh sách Nhiệm vụ và chi tiết Nhóm trên web (Story 9.10)
**Then** cạnh Mốc đã đọc và Mốc đã xử lý có mục "Đã báo Công ty môi trường", ghi thời điểm, kênh và ghi chú của lần gần nhất
**And** chưa có lần nào thì mục hiện "—"

**Given** một Nhiệm vụ thuộc Lĩnh vực khác, hoặc là Nhiệm vụ phối hợp ngoài hệ thống
**Then** không có mục này

**Given** các route `/officer/tasks`, `/admin/tasks` và route của Lãnh đạo
**Then** mục này dùng cùng phạm vi xem như Story 9.10 và 9.11
**And** không có bộ lọc theo mục này, không có nút sửa; mọi lần ghi đều có trong lịch sử (Story 9.9)

**Yêu cầu:** FR-64, FR-62; NFR-4; AD-2, AD-20. Tầng: Cắt-4. Cần: Story 9.10, 9.11, 9.15.
```

**Đề xuất 5.5 — Sửa các story về On Hold**

| Story | Sửa |
| --- | --- |
| 9.6 | Câu chữ `TASK_ON_HOLD`: nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" (thuộc Lõi, không cần số). Tiêu chí "Người nhận của một Nhiệm vụ và thành viên Nhóm xử lý của Nhiệm vụ khác" đổi thành "Người nhận của hai Nhiệm vụ". |
| 12.9 | Người nhận vẫn nhận `TASK_ON_HOLD`. Thêm: mỗi Người đi cùng của lần nộp gần nhất (Story 8.8) nhận `TASK_ON_HOLD_COMPANION`, cùng mức ưu tiên cao, tiêu đề và nội dung. Bấm vào thông báo này (thông báo đẩy hay mục trong danh sách) thì mở nội dung thông báo, không mở Nhiệm vụ. Chỉ Người nhận mới báo chất thải nguy hại được. Bỏ ba nhánh thành viên (dòng 6188, 6205, 6225–6229). |
| 12.10 | Thêm tiêu chí: Nhiệm vụ On Hold thuộc Lĩnh vực thí điểm có thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại". Khi đã có Story 9.15 và cấu hình có số, dải đỏ có thêm nút "Gọi Công ty môi trường"; gọi từ đây thì app không hỏi, không ghi mốc. Thông báo thu hồi chỉ gửi Người nhận. |
| 12.12, 12.16, 12.20 | "Người nhận, thành viên được báo như Story 12.9" đổi thành "Người nhận và Người đi cùng được báo như Story 12.9". Riêng thông báo thu hồi ở 12.16 chỉ gửi Người nhận. |

**Đề xuất 5.6 — Bỏ nhánh thành viên Nhóm xử lý ở các story còn lại**

| Story | Sửa |
| --- | --- |
| 1.14 | Chỉ đếm Nhiệm vụ mình là Người nhận. Bỏ `task_member` khỏi danh sách bảng phải đọc và khỏi mục "Cần". |
| 5.3 | Bỏ "gồm thêm thành viên Nhóm xử lý nếu có". |
| 5.5 | Thông báo "Hạn chót đổi" chỉ gửi Người nhận. |
| 6.2 | Xóa mục "Cần chốt" về việc có đếm thành viên nhóm hay không. |
| 7.1 | Bỏ "Nhiệm vụ mà tôi chỉ là thành viên Nhóm xử lý (Story 7.8)". |
| 7.2 | "thành viên Nhóm xử lý (Story 7.8)" đổi thành "Người đi cùng của lần nộp gần nhất (Story 8.8)". |
| 8.1 | Xóa nhánh 403 "khi có Story 6.6". Mục "Không gồm" thêm "chọn Người đi cùng (Story 8.8)". |
| 8.5 | Xóa nhánh "khi giao cho Nhóm xử lý, mỗi thành viên nhận thông báo". |
| 9.13 | Đổi ma trận kiểm tra: Người nhận nhận đủ tám loại thông báo. Mỗi Người đi cùng chỉ nhận `TASK_ON_HOLD_COMPANION`. |
| 10.7 | Nguồn Cờ "Cán bộ phòng ban (gồm Người nhận và thành viên Nhóm xử lý)" đổi thành "Cán bộ phòng ban (Người nhận)". |
| 11.1, 11.3 | Nhắc hạn và nhắc chưa đọc chỉ gửi Người nhận. |
| 12.4 | Bỏ "không có thành viên Nhóm xử lý" ở hai tiêu chí. |
| 12.15, 12.17 | Thông báo thu hồi và thông báo "đã trở lại" chỉ gửi Người nhận. |

**Đề xuất 5.7 — Phần chung của `epics.md`**

- **Requirements Inventory:**
  - Chép lại các mục FR-3, FR-24, FR-33, FR-39, FR-42, FR-43, FR-51, FR-62 và NFR-4 theo PRD đã sửa ở nhóm 2 và nhóm 3.
  - Thêm mục FR-64.
- **Bảng phủ FR:**
  - FR-24 chuyển từ Epic 6 sang Epic 8, tên mới "Ghi Người đi cùng khi nộp Minh chứng".
  - Thêm dòng "FR-64 | Epic 9 | Ghi Mốc đã báo Công ty môi trường | Nút gọi trên dải đỏ On Hold ở Epic 12".
- **Epic 6:**
  - Mô tả đổi thành "giao Nhiệm vụ có Hạn chót cho một Cán bộ phòng ban". Đoạn này có ở hai chỗ (danh sách epic và đầu Epic 6); sửa cả hai.
  - FRs covered còn FR-23, FR-25, FR-43.
- **Epic 8:** FRs covered thêm FR-24.
- **Epic 9:** FRs covered thêm FR-64. Mô tả thêm "và đã báo Công ty môi trường lúc nào".
- **Dòng về `core/lifecycle` (ghi chú kiến trúc, bảng mà `core/lifecycle` ghi):** bỏ `task_member`.

**Đề xuất 5.8 — `sprint-status.yaml`**

- Xóa `6-6-giao-nhiệm-vụ-cho-nhóm-xử-lý` và `7-8-thành-viên-nhóm-xử-lý-xem-nhiệm-vụ-ở-chế-độ-chỉ-xem`.
- Thêm, cả ba ở trạng thái `backlog`:
  - `8-8-ghi-người-đi-cùng-khi-nộp-minh-chứng`
  - `9-15-gọi-công-ty-môi-trường-và-ghi-mốc-đã-báo-trên-app-mobile`
  - `9-16-xem-mốc-đã-báo-công-ty-môi-trường-trên-web`

Lý do một vài lựa chọn:

- **Phần web tách thành Story 9.16.** Mỗi story chỉ có một client. Story làm sau mới viết tiêu chí tích hợp, nên tránh được tiêu chí "khi có Story X" mà không ai làm.
- **Người đi cùng nhận một loại thông báo riêng (`TASK_ON_HOLD_COMPANION`).** App biết ngay là không được mở Nhiệm vụ, nên không gặp 404 khi bấm.
- **Bảng `evidence_companion` gắn với từng lần nộp.** Đúng với PRD: mỗi lần nộp có một danh sách Người đi cùng riêng.

### Kiến trúc (`architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`)

#### Nhóm 6 — Kiến trúc

Chỉ sửa trong spine; không thêm module hay dịch vụ.

| # | Vị trí | CŨ | MỚI |
| --- | --- | --- | --- |
| 6.1 | Đầu file, các đoạn "Sửa ngày…" | — | Thêm đoạn: "**Sửa ngày 24/12/2026** theo sprint-change-proposal-2026-12-24: bỏ Nhóm xử lý, thêm Người đi cùng (AD-2, AD-7, AD-10); thêm Mốc đã báo Công ty môi trường (AD-16, AD-20, AD-25)." |
| 6.2 | AD-2 quy tắc 7 (phạm vi assignee) | Nhiệm vụ mình là Người nhận hoặc thành viên Nhóm xử lý… | Nhiệm vụ mình là Người nhận… Người đi cùng (FR-24) không có Nhiệm vụ nào trong phạm vi. Họ chỉ nhận thông báo `TASK_ON_HOLD_COMPANION` (AD-10). |
| 6.3 | AD-7 quy tắc 1 và bảng "Ai ghi bảng nào" | `core/lifecycle` ghi `report`, `report_group`, `task`, `task_member`, … | Bỏ `task_member`. Hai bảng mới: `evidence_companion` do `modules/acceptance` ghi; `env_company_notice` do `modules/tracking` ghi. |
| 6.4 | AD-10 quy tắc 5 (đẩy) | Loại "Nhiệm vụ chuyển On Hold" dùng tiêu đề an toàn cố định và mức ưu tiên cao… | Thêm: loại `TASK_ON_HOLD_COMPANION` dùng cùng tiêu đề và cùng mức ưu tiên. Bấm vào thì client mở nội dung thông báo, không mở Nhiệm vụ. |
| 6.5 | AD-10 quy tắc 7 (dòng ngoài phạm vi chỉ hiện câu chung) | — | Thêm một ngoại lệ có tên: `TASK_ON_HOLD_COMPANION` hiện thêm tên Người nhận, và số điện thoại Công ty môi trường nếu có. Không ảnh, không vị trí, không liên kết. |
| 6.6 | AD-16 quy tắc 3 (danh sách setting) | …thời hạn phiên, phiên bản app tối thiểu, chu kỳ của từng tác vụ quét. | …thêm "số điện thoại Công ty môi trường". Khóa `ENV_COMPANY_PHONE`, để trống được; phép chiếu `/config` của `TASK_ASSIGNEE` có khóa này. |
| 6.7 | AD-20 (mốc theo dõi) | Binds: FR-62, FR-63, … | Binds thêm FR-64. Thêm quy tắc 6: "Mốc đã báo Công ty môi trường không có cột trên `task`. Mốc là dòng mới nhất của `env_company_notice` của Nhiệm vụ. Không sửa, không xóa. Không vào dashboard và số liệu (FR-37, FR-38)." |
| 6.8 | AD-25 quy tắc 3 và bảng lệnh của `core/lifecycle` | Có `assertGroupState(actor, id Nhóm hoặc id Phản ánh, trạng thái)` | Thêm `assertTaskState(actor, id Nhiệm vụ, các trạng thái cho phép)`, cùng dạng. `TASK_ASSIGNEE` phải là Người nhận; vai trò khác bị từ chối. Ghi Mốc đã báo (FR-64) gọi lệnh này trước khi ghi. AD-4 thêm `assertTaskState` vào câu dưới bảng. |
| 6.9 | Bảng thuật ngữ → tên trong code | Nhiệm vụ; Người nhận; Nhóm xử lý; Minh chứng → `Task`; `recipient`; `TaskMember`; `Evidence` | Nhiệm vụ; Người nhận; **Người đi cùng**; Minh chứng → `Task`; `recipient`; **`EvidenceCompanion`**; `Evidence`. Thêm dòng: Công ty môi trường; Mốc đã báo Công ty môi trường → `envCompany`; `EnvCompanyNotice`. |
| 6.10 | Sơ đồ ER | `USER \|\|--o{ TASK_MEMBER`, `TASK \|\|--o{ TASK_MEMBER` | Bỏ hai dòng đó. Thêm `EVIDENCE \|\|--o{ EVIDENCE_COMPANION : "người đi cùng"`, `USER \|\|--o{ EVIDENCE_COMPANION : "đi cùng"`, `TASK \|\|--o{ ENV_COMPANY_NOTICE : "đã báo Công ty môi trường"`. |
| 6.11 | Capability Map | Dòng 6: FR-23 đến FR-25, FR-43. Dòng 8: FR-29, FR-30. Dòng 9: …FR-61, FR-62 | Dòng 6: FR-23, FR-25, FR-43. Dòng 8: FR-24, FR-29, FR-30. Dòng 9: thêm FR-64; cột "Nằm ở" thêm `apps/mobile`; ràng buộc thêm AD-16, AD-25. |
| 6.12 | Bảng Stack (gói Flutter) | firebase_messaging; flutter_secure_storage; camera; … | Thêm `url_launcher` để mở màn hình quay số qua `tel:`. Ghim phiên bản mới nhất trên pub.dev lúc áp sửa. Không cần quyền `CALL_PHONE`. Hỏi "Đã báo được chưa?" dùng `AppLifecycleState.resumed` có sẵn trong Flutter, không cần gói thêm. |

Lý do:

- **Hai bảng mới đặt ở module của nhóm nghiệp vụ.** Danh sách Người đi cùng thuộc từng lần nộp Minh chứng, nên đặt ở `modules/acceptance` cạnh `evidence`. Mốc đã báo thuộc nhóm 9 (Theo dõi), nên đặt ở `modules/tracking`, giống `rating`. Không bảng nào cần `core/lifecycle` ghi, vì không làm đổi trạng thái.
- **Cần thêm `assertTaskState`.** `assertGroupState` hiện chỉ kiểm Cán bộ phường và Người dân. Việc ghi mốc cần kiểm hai điều: Nhiệm vụ đang ở Accepted hoặc Returned, và người ghi là Người nhận.
- **Có ngoại lệ ở AD-10 quy tắc 7.** Không có nó, Người đi cùng chỉ thấy câu chung. Họ sẽ không biết Nhiệm vụ của ai bị dừng, và không có số để gọi.
- **Phiên bản `url_launcher` chưa ghi.** Chưa kiểm phiên bản này; ghim lúc áp sửa, theo cách bảng Stack đang làm.

### UX (`ux-designs/ux-DATN-2026-11-22/`)

#### Nhóm 7 — UX

Mọi chỗ dưới đây suy ra từ PRD nhóm 2 đến nhóm 4; nhóm này không thêm hành vi mới. Tên component và khóa câu chữ chỉ là đề xuất. Khi chạy `bmad-ux`, giữ quy ước "chờ duyệt `[ASSUMPTION]`" như các khóa hiện có.

**Đề xuất 7.1 — `EXPERIENCE.md`: bỏ Nhóm xử lý**

| Chỗ | Sửa |
| --- | --- |
| Tổng quan Mobile, mục Vai trò (Người nhận, Thành viên) | Bỏ vai Thành viên. Người nhận là người duy nhất được Nhận, Từ chối, Nộp Minh chứng, báo nguy hại và gọi Công ty môi trường. Người đi cùng không dùng Nhiệm vụ trên app; họ chỉ nhận thông báo Tạm dừng. |
| Web giao việc (ô "Người nhận hoặc Nhóm xử lý"), `web.err.need-assignee` | Chỉ còn ô Người nhận. Bỏ câu "Đổi sang Nhóm xử lý…". |
| Mobile-6: khối `mobile.detail.sections`; `mobile.detail.member`; bảng Vòng đời (A42); dòng "Thành viên Nhóm xử lý" ở State Patterns; dòng `mobile.row.member` | Khối "Nhóm xử lý" đổi thành "Người đi cùng". Khối này chỉ hiện khi đã có lần nộp, và liệt kê người của lần nộp gần nhất. Bỏ chữ "Trưởng nhóm", bỏ `mobile.detail.member`, bỏ `mobile.row.member`, và bỏ phần ngoại lệ cho thành viên. |
| Báo chất thải nguy hại ("Ai: Người nhận và mọi thành viên…"); nhánh "thành viên khác vừa báo" | "Ai: Người nhận". Nhánh tạm dừng giữa chừng đổi lý do thành "nguồn khác (AI, gộp nhóm, Cán bộ phường) vừa gắn Cờ". |
| Anti-pattern "nút khóa xám cho thành viên Nhóm xử lý" | Xóa dòng này. |

**Đề xuất 7.2 — `EXPERIENCE.md`: thêm phần mới**

| Chỗ | Thêm |
| --- | --- |
| Mobile-9 Nộp Minh chứng | Component mới `mobile-companion-picker`: ô "Người đi cùng" không bắt buộc, chọn nhiều người cùng Đơn vị, nằm dưới Ghi chú. |
| Mobile-6, Nhiệm vụ dọn rác ở Đang xử lý hoặc Bị trả lại | Khối mới "Công ty môi trường" gồm dòng "Đã báo lúc …, kênh …" (hoặc "—"), nút "Gọi Công ty môi trường" và liên kết "Ghi đã báo". Sau khi gọi xong, app hiện hộp thoại "Đã báo được chưa?" (Đã báo / Chưa), rồi mở sheet ghi mốc (kênh và ghi chú). Chưa có số trong cấu hình thì ẩn nút gọi. |
| `mobile-hazard-band` khi Tạm dừng; `mobile.sr.onhold` | Với Nhiệm vụ dọn rác, thêm dòng "Gọi ngay cho đơn vị đang dọn để dừng lại" và nút gọi. Gọi từ đây thì app không hỏi, không ghi mốc. Câu cho trình đọc màn hình cũng thêm dòng này. |
| Mobile-11 Thông báo | Trạng thái mới cho `TASK_ON_HOLD_COMPANION`: bấm vào thì mở nội dung (câu an toàn, tên Người nhận, số điện thoại), không mở Nhiệm vụ. |
| Web-10 Nhiệm vụ, Chi tiết Nhóm, `web.label.milestones` | Cột hoặc mục mới "Đã báo Công ty môi trường", chỉ cho Nhiệm vụ dọn rác; trống thì hiện "—". Không có chip, không lọc theo cột này. |
| Màn Nghiệm thu (web) | Hiện "Người đi cùng" của lần nộp gần nhất. |
| Web-19 Cài đặt | Thêm nhãn cho khóa mới: "Số điện thoại Công ty môi trường". |
| Copy Deck | Khóa mới, trạng thái "chờ duyệt": `mobile.btn.call-env`, `mobile.btn.record-notice`, `mobile.modal.env-notified`, `mobile.hazard.call-stop`, `mobile.label.companions`, `web.label.env-notice`. |
| Key Flows UJ-3, UJ-5, UJ-9 | Viết lại cho khớp PRD nhóm 4. Anh Tuấn gọi Công ty môi trường rồi ra chụp, ghi anh Nam là Người đi cùng; bị trả lại thì gọi lại. Bỏ "(Trưởng nhóm)" ở UJ-5. UJ-9 thêm cảnh gọi để dừng dọn khi Tạm dừng. |

**Đề xuất 7.3 — `DESIGN.md`**

- Dòng `list-row`: "dòng thành viên Nhóm xử lý" đổi thành "dòng Người đi cùng".
- Bỏ `mobile.row.member`.
- Sáu khối của Mobile-6: "Nhóm xử lý" đổi thành "Người đi cùng"; bỏ nhãn "Trưởng nhóm".
- Thêm hình cho `mobile-companion-picker`, khối "Công ty môi trường", và nút gọi trên `mobile-hazard-band`.

**Đề xuất 7.4 — Mockup**

| File | Sửa |
| --- | --- |
| `mobile-chi-tiet.html` | Khối Nhóm xử lý đổi thành Người đi cùng. Thêm khối "Công ty môi trường". Khung B (Tạm dừng) thêm dòng và nút gọi. |
| `mobile-minh-chung-cho-gui.html` (Mobile-9) | Thêm ô Người đi cùng. |
| `web-chi-tiet-nhom.html`, `web-nhiem-vu.html` | Bỏ Nhóm xử lý; thêm cột "Đã báo Công ty môi trường". |
| `web-nghiem-thu.html` | Bỏ Trưởng nhóm và thành viên; hiện Người đi cùng. |

Các file trong `.working/` và các bản review cũ là lịch sử, nên giữ nguyên.

### Tài liệu khác

#### Nhóm 8 — Tài liệu khác và Jira

Đề xuất 8.1 (PRD §11) nằm ở phần PRD bên trên.

**Đề xuất 8.2 — `prds/prd-DATN-2026-10-23/reconcile-summary-and-registration.md`**

- **G-11 (dòng FR-24):** thêm "Hết hiệu lực 24/12/2026: đã bỏ Nhóm xử lý, xem §7."
- **Bảng §3:**
  - Dòng "Assign Task" đổi thành FR-23, FR-25: giao một người, lệch dòng 82, xem §7.
  - Dòng "Complete Assigned Task" đổi thành: Người nhận ghi Người đi cùng (FR-24).
- **§4:** "giao cá nhân hoặc nhóm" đổi thành "giao cá nhân (FR-23); ghi Người đi cùng khi nộp (FR-24)".
- **Thêm §7 "Lệch mới so với đơn đăng ký (24/12/2026)":** nêu dòng 82 và dòng 84 của đơn, cách PRD làm bây giờ, lý do, và ghi rõ là cần báo GVHD.

**Đề xuất 8.3 — `chot-2026-10-29.md`**

Thêm mục 14 "Chốt ngày 24/12/2026: tài khoản cán bộ, Người đi cùng, Mốc đã báo Công ty môi trường". Mở đầu bằng câu: "Người dùng chốt trong party mode 23–24/12; do một thành viên quyết định; chưa qua cả nhóm hay GVHD."

| # | Quyết định | Thay cho | Còn mở |
| --- | --- | --- | --- |
| 56 | Đội dọn rác thuộc Công ty môi trường của thành phố, không có tài khoản, không nhận Nhiệm vụ. Cán bộ phòng ban gọi họ, rồi ra hiện trường chụp Minh chứng sau khi dọn (PRD §2, §4, §5.6, §9) | Giả định ở §5.6: cán bộ Đơn vị xử lý tự xử lý ngoài hiện trường (với việc dọn rác) | Phường xác nhận (câu 6 và 13 ở mục 3) |
| 57 | Mỗi cán bộ có tài khoản riêng, không phân cấp: vai trò cộng Đơn vị (FR-3). Cán bộ chụp ảnh cố định theo địa bàn. Giữ cách giao cho một người (FR-23) | Ý "giao cho Đơn vị, ai trực ca thì nhận" | Có điền sẵn Người nhận theo Khu vực không |
| 58 | Bỏ Nhóm xử lý. Người nhận ghi Người đi cùng (cùng Đơn vị) khi nộp Minh chứng. Người đi cùng chỉ nhận thông báo On Hold (FR-24; Story 8.8 thay Story 6.6 và 7.8) | Quyết định 16 trong addendum của brief; FR-24 cũ; đơn đăng ký dòng 82 | Báo GVHD |
| 59 | Mốc đã báo Công ty môi trường (FR-64): không bắt buộc, Admin đọc để theo dõi, không nhắc, không số liệu, gọi lại thì ghi thêm một lần. Một số điện thoại chung đặt trong cấu hình. Có nút gọi, và app hỏi "Đã báo được chưa?" | — (mới) | Phường cho số điện thoại; xác nhận chỉ việc dọn rác mới cần báo |
| 60 | Cảnh báo On Hold thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại", kèm nút gọi (FR-33, FR-42) | — | Không |

Số 56–60 đặt lại lúc áp dụng nếu đã có quyết định mới trước đó. Khi đổi, sửa theo số "Quyết định" ở FR-24 và FR-64.

Thêm:

- **Mục 3, câu 6 và câu 13:** ghi chú "24/12/2026: người dùng đã trả lời một phần cho việc dọn rác (mục 14); vẫn hỏi phường".
- **Tùy chọn:** ở quyết định 16 của addendum brief (`briefs/brief-DATN-2026-10-23/addendum.md`), thêm một dòng "đã thay ngày 24/12/2026, xem chốt mục 14".

**Đề xuất 8.4 — `translations/epics.en.md`**

- Dịch lại theo nhóm 5 (hiện có 23 chỗ nhắc Nhóm xử lý).
- Thêm bản dịch của ba story mới: 8.8, 9.15, 9.16.

**Đề xuất 8.5 — Report 3**

- **`report3-sec1-sec3.1.3.paste.en.md`:**
  - Dòng 67: đổi thành "Assign task (unit officer or off-system unit)".
  - Dòng 145: đổi thành "tasks where the officer is the assignee".
  - Thêm hai chức năng của Unit Officer: ghi người đi cùng; gọi rồi ghi mốc đã báo Công ty môi trường.
- **`report3-sec1-sec3.1.3.md`:**
  - Dòng 240: bỏ "(thành viên nhóm chỉ xem)".
  - Dòng 248: câu hỏi mở đã có câu trả lời: chỉ Người nhận báo được.
- Nếu Report 3 đã nộp, phần sửa này đưa vào bản sau.

**Đề xuất 8.6 — Jira (project SCRUM, kiểm ngày 24/12/2026, chỉ đọc)**

- Không có task nào phải đóng: Epic 6, 7, 8 chưa lên Jira.
- Khi đưa vào sprint: Story 8.8 tạo dưới Epic 8 (lúc Epic 8 lên Jira). Story 9.15 và 9.16 tạo dưới Epic 9 (`SCRUM-42`).
- Nếu mô tả của `SCRUM-42` có liệt kê FR thì thêm FR-64.
- Ngoài phạm vi đề xuất: Jira ghi Story 9.1 (`SCRUM-51`) đang In Review, nhưng `sprint-status.yaml` vẫn ghi `backlog`. Nên đồng bộ riêng.

## 5. Bàn giao

**Phân loại:** Moderate. Bỏ 2 story, thêm 3 story, sửa PRD và kiến trúc. Không đổi epic và không đổi mục tiêu MVP.

**Thứ tự áp dụng (đề xuất 8.7):**

1. Chờ nhánh `docs/4-1-hang-cho-chot` (commit `d2073c9`, đã push) được merge vào `develop`.
2. Tạo nhánh mới từ `develop`, ví dụ `docs/correct-course-2026-12-24`. Kiểm lại số quyết định 56–60 và số câu 48, 49.
3. Sửa PRD (nhóm 1 đến 4 và đề xuất 8.1) bằng `bmad-prd`.
4. Sửa `epics.md` và `sprint-status.yaml` (nhóm 5). Sửa spine (nhóm 6) bằng `bmad-architecture`. Sửa UX (nhóm 7) bằng `bmad-ux`.
5. Sửa các tài liệu ở đề xuất 8.2 đến 8.5, rồi mở PR vào `develop`.
6. Báo GVHD về thay đổi số 7 ở §11. Hỏi phường số điện thoại và xác nhận việc dọn rác.

**Người nhận:**

- PO/Dev (người viết tài liệu): bước 2 đến 5, trừ phần UX. Sau khi sửa, kiểm `sprint-status.yaml` bằng `bmad-sprint-planning`.
- UX (`bmad-ux`): nhóm 7.
- Nhóm (người dùng): bước 6; tạo task Jira cho Story 8.8, 9.15, 9.16 khi đưa vào sprint (đề xuất 8.6).

**Tiêu chí xong:**

- Trong `prd.md`, `epics.md` và spine, "Nhóm xử lý", "Trưởng nhóm" và `task_member` chỉ còn ở các dòng ghi lịch sử hoặc ghi rõ là đã bỏ.
- PRD có FR-64; "Cách đọc" và §10.1 ghi FR-1 đến FR-64; §11 có bảy thay đổi.
- `epics.md` không còn Story 6.6 và 7.8; có Story 8.8, 9.15, 9.16; bảng phủ FR có FR-24 ở Epic 8 và FR-64 ở Epic 9.
- `sprint-status.yaml` khớp `epics.md`: bỏ 2 khóa, thêm 3 khóa `backlog`.
- Spine có hai bảng mới, mỗi bảng một nơi ghi; `ENV_COMPANY_PHONE` có trong AD-16.
- UX không còn vai Thành viên; các khóa câu chữ mới ở trạng thái chờ duyệt.
- `epics.en.md` khớp `epics.md` ở các chỗ sửa.
- `chot-2026-10-29.md` có mục 14; `reconcile-summary-and-registration.md` có §7.
