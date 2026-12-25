# Prompt giao việc: viết Report 3 (SRS), mục 1 Product Overview + Context Diagram và mục 3.1.3 Screen Authorization

Copy toàn bộ phần dưới đường kẻ cho agent thực thi. Viết ngày 28/11/2026.

---

## Vai trò và mục tiêu

Bạn viết bản nháp hai mục của **Report 3 – Software Requirement Specification** cho đồ án tốt nghiệp FPT (SEP490):

- **Mục II.1 Product Overview**, gồm đoạn giới thiệu và **Context Diagram**
- **Mục II.3.1.3 Screen Authorization**

Phần để dán vào báo cáo viết bằng **tiếng Anh**. Phần ghi chú cho nhóm viết bằng **tiếng Việt**.

Kết quả gồm ba file mới (xem "Định dạng file kết quả"). Không sửa Google Doc, PRD, kiến trúc, UX hay epics. Không commit.

## Bối cảnh dự án

- Tên trong báo cáo là **WRMS** (Citizen Waste Report Intake and Task Assignment System), chốt 24/12/2026 (quyết định 61), thay WRMS đã chốt 27/11/2026. Repo, tài liệu planning và báo cáo dùng chung WRMS.
- WRMS giúp UBND phường Hòa Xuân (Đà Nẵng) tiếp nhận, gom nhóm, phân luồng, giao việc và nghiệm thu phản ánh rác thải của người dân. Báo cáo chỉ nêu rác thải, không liệt kê lĩnh vực khác (quyết định 62); chỉ được nói loại phản ánh nằm trong danh mục cấu hình nên có thể mở rộng.
- Ba giao diện: Zalo Mini App (Người dân); Web React + Ant Design (Admin, Cán bộ phường, Lãnh đạo chỉ xem); app Flutter Android (Cán bộ phòng ban). Backend Spring Boot modular monolith + PostgreSQL; AI Module (FastAPI, CLIP + YOLOv8n) chạy **nội bộ**, nằm trong ranh giới hệ thống.
- Thuật ngữ tiếng Anh dùng như Report 1, 2: Người dân = citizen, Admin = Admin, Cán bộ phường = ward officer, Cán bộ phòng ban = unit officer, Lãnh đạo = ward leader, Nhóm phản ánh = report group, Phản ánh = report, Nhiệm vụ = task, Hàng chờ = review queue, Minh chứng = evidence, Nghiệm thu = acceptance, Đơn vị xử lý = handling unit, Cờ nguy hại = hazard flag, Cảnh báo đỏ = red alert.

## Khung báo cáo (đã đọc từ Google Doc, không cần mở lại)

Doc: `Bản sao của Report3_Software Requirement Specification.docx` trên Drive (id `160aD71s5qKtPV6qEMTd4RU_H8fgjdKO-`).

- **Mục 1 Product Overview.** Hướng dẫn của mẫu: mô tả tổng quan sản phẩm, kèm context diagram thể hiện ranh giới giữa hệ thống và mọi thứ bên ngoài: các thực thể ngoài (người, phần mềm, phần cứng, hệ thống khác) và luồng dữ liệu, điều khiển giữa chúng với hệ thống. Ví dụ mẫu là Cafeteria Ordering System: một đoạn ngắn nêu hệ thống thay quy trình nào, sơ đồ cho bản release nào, và hướng phát triển sau.
- **Mục 3.1.3 Screen Authorization.** Bảng: cột đầu là `Screen`, các cột sau là vai trò. Dòng màn hình in thường; dòng thao tác trong màn thụt lề bên dưới (ví dụ Query All Data / Query Own Data / Query Managed Data / Add New Data / Update All Data / Update Own Data / Update Managed Data / Delete Data). Ô có quyền ghi `X`.
- Mục lục của doc ghi "1. Overall Description > 1.1 Product Overview, 1.2 Business Rules", nhưng thân doc chỉ có "1. Product Overview" và Business Rules nằm ở 5.1. Viết theo thân doc; ghi điểm lệch này vào "Cần nhóm chốt".

## Nguồn phải đọc

Mọi đường dẫn tính từ `_bmad-output/planning-artifacts/`.

1. `gioi-thieu-he-thong.md`: cách kể ngắn gọn cho người ngoài, dùng làm giọng cho đoạn giới thiệu.
2. `report1-section6.md` và `report2-sec1.3-sec3.md`: thuật ngữ, giọng văn, cấu trúc file kết quả.
3. `prds/prd-DATN-2026-10-23/prd.md`:
   - §1 Tầm nhìn, §3.1 và §3.2 (người dùng và **không phải người dùng**), §3.3 UJ-1 đến UJ-10
   - §9 ngoài phạm vi; FR-56 (Ngoài thẩm quyền), FR-59 (phối hợp ngoài hệ thống), FR-61 đến FR-63 (Lãnh đạo)
   - **NFR-4 Phân quyền** (dòng ~1048): nguồn chính cho 3.1.3
4. `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`:
   - AD-4 (vai trò), AD-2 quy tắc 8–9 (phạm vi dữ liệu của Cán bộ phường), AD-15 (mở lại dữ liệu ẩn)
   - AD-10 (FCM), AD-21 (Google Maps, geocode qua backend), AD-6 (Zalo, nguồn số điện thoại, `SELF_ENTRY`)
   - Bảng dịch vụ ngoài và "Structural Seed" (sơ đồ thành phần, dòng ~540): nguồn chính cho context diagram
   - Deferred: Zalo OA/ZNS chưa dùng ở v1
5. `ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md` mục **Information Architecture** (dòng ~239–375):
   - Mini App: 13 màn (1, 2a, 2b, 3–12)
   - Web: 21 màn (Web-1 đến Web-21), bảng "Menu theo vai trò", cột "Vai trò" của bảng màn, danh sách hộp `web-modal`
   - Mobile: 14 màn (Mobile-1 đến Mobile-14)
   - Hành vi theo vai trò trong Chi tiết Nhóm: `web-action-panel` (mục Component Patterns) và State Patterns
6. `chot-2026-10-29.md` mục 9 (phân quyền, quyết định 31–33) và mục 12. Khi lệch PRD, file chốt thắng.

## Việc 1: Mục 1 Product Overview

Viết 2–3 đoạn tiếng Anh, tổng 180–280 từ:

1. Hệ thống là gì, cho ai, giải quyết việc gì (gom phản ánh cùng hiện trường, giao việc có hạn chót và nhắc, nghiệm thu bằng ảnh trước/sau, báo lại người dân). Chỉ nêu rác thải.
2. Ba giao diện ứng với năm vai trò; AI chỉ gợi ý, cán bộ luôn quyết định; tiếp nhận không phụ thuộc AI (FR-12).
3. Ranh giới: WRMS không thay 1022 hay Góp ý Đà Nẵng, không nhận phản ánh từ kênh khác; việc vượt thẩm quyền phường và phối hợp với Công an phường diễn ra **ngoài hệ thống**. Câu dẫn vào sơ đồ: "The context diagram below shows the external entities and interfaces for release 1.0 (the `demo` deployment)". Câu hướng phát triển: Zalo OA / ZNS để đẩy thông báo tới người dân, bản `pilot` khi phường duyệt (Deferred của spine). Không hứa gì khác.

## Việc 2: Context Diagram

**Bên trong:** một khối duy nhất "WRMS" (không vẽ backend, DB, AI Module riêng; AI Module là nội bộ). Có thể ghi dòng phụ "Mini App · Web · Android app · Server · AI Module".

**Thực thể ngoài và luồng** (mỗi mũi tên ghi nhãn ngắn, chiều theo luồng dữ liệu chính; luồng hai chiều vẽ hai mũi tên hoặc một mũi tên hai đầu có hai nhãn):

| Thực thể | Vào WRMS | Ra từ WRMS | Nguồn |
|---|---|---|---|
| Citizen (qua Zalo Mini App) | report: category, photos, location, description; consent; replies to info requests; rating | receipt, status updates, in-app notifications, after-photos | FR-1, FR-6–8, FR-21, FR-31, FR-32, FR-45 |
| Admin | queue decisions (accept/forward, reject, out of jurisdiction, merge/split), hazard flag confirm, accounts, catalog, units, routing rules, settings | review queue, red alerts, ward-wide dashboard/map, CSV export | §5.4, FR-3–5, FR-38, FR-57 |
| Ward officer | final priority, task assignment, deadlines, acceptance/return, hazard closure, off-system notes | assigned groups, to-do list, overdue alerts, evidence | §5.5–5.8 |
| Ward leader | (chỉ đọc) queries | ward-wide groups, tasks with read/handled/replied milestones | FR-61–63 |
| Unit officer (Android app) | accept/decline, evidence photos, hazard report | tasks, push notifications | §5.7, FR-29, FR-51 |
| Zalo Platform | user identity / access token, phone number, location (Mini App APIs) | token exchange request | AD-6, Zalo Graph |
| Google Maps Platform | map tiles (clients), address from coordinates | coordinates (Geocoding, từ backend) | AD-21 |
| Firebase Cloud Messaging | delivery result / invalid token | minimal push payload | AD-10 |
| Off-site encrypted backup | — | encrypted DB and photo backups (14 days) | Structural Seed |

Thực thể **không** vẽ, liệt kê ở chú thích dưới sơ đồ: Công an phường và cơ quan cấp trên (phối hợp ngoài hệ thống, cán bộ chỉ ghi kết quả vào WRMS), kênh 1022 / Góp ý Đà Nẵng. Nếu bạn thấy nên vẽ Công an bằng nét đứt không nối vào WRMS, ghi vào "Cần nhóm chốt" thay vì tự vẽ.

**Cách vẽ:**

- Viết `draw_context_diagram.py` theo kiểu `draw_feature_tree.py` (Pillow), xuất `report3-sec1-context-diagram.png`, nền trắng, chữ tiếng Anh, khối WRMS ở giữa, người dùng bên trái, hệ thống ngoài bên phải, backup ở dưới. Rộng ≥ 1800 px để dán vào doc không mờ. Người là hình người hoặc khối bo góc; hệ thống ngoài là khối chữ nhật; phân biệt bằng nét hoặc màu, có chú giải.
- Kèm bản Mermaid `flowchart LR` trong file Markdown, để nhóm sửa nhanh.
- Mở PNG ra xem lại: không chữ đè chữ, không nhãn mũi tên bị cắt.

## Việc 3: Mục 3.1.3 Screen Authorization

**Cột vai trò** (theo thứ tự): Citizen · Admin · Ward Officer · Ward Leader · Unit Officer.

**Dòng:** chia ba khối có dòng tiêu đề in đậm: "Zalo Mini App", "Web", "Android App". Trong mỗi khối, liệt kê đủ màn theo IA (13 + 21 + 14 = 48 màn), tên tiếng Anh, kèm mã màn trong ngoặc (ví dụ `Review Queue (Web-4)`). Dưới mỗi màn có dữ liệu nghiệp vụ, thêm dòng thao tác thụt lề:

- Thao tác đọc theo phạm vi, dùng đúng mẫu: **Query All Data** (toàn phường), **Query Managed Data** (Nhóm mình là Cán bộ phụ trách / Nhiệm vụ mình là Người nhận hoặc thành viên), **Query Own Data** (phản ánh của chính mình, hồ sơ của mình).
- Thao tác ghi: đặt tên theo nghiệp vụ thật, không dùng "Add/Update/Delete Data" chung chung khi màn có thao tác cụ thể. Ví dụ ở Chi tiết Nhóm (Web-6): Accept and forward, Reject report, Close as out of jurisdiction, Merge/Split group, Confirm/Remove hazard flag, Set final priority, Assign task, Revoke/Reassign task, Change deadline, Review decline reason, Record off-system result, Request more info, Close hazard handling. Lấy danh sách từ `web-action-panel` và danh sách hộp `web-modal`.
- Màn Quản trị (Web-15 đến Web-21): Add / Update / Lock / Hide theo đúng thao tác của từng màn; Web-20 có "Reveal hidden data" (AD-15).
- Không có thao tác xóa cứng nào trong v1 thì để dòng "Delete Data" trống hoặc bỏ, và ghi một câu giải thích dưới bảng.

**Quy tắc điền:**

- Mọi ô `X` phải truy được về NFR-4, AD-4, AD-2, bảng "Menu theo vai trò" hoặc cột "Vai trò" của IA. Ưu tiên: file chốt > PRD NFR-4 > spine > EXPERIENCE.
- Ward Leader: chỉ có dòng Query; mọi dòng ghi để trống, trừ Profile/Change password của chính mình (FR-2, FR-61). Lãnh đạo xem được Hàng chờ chỉ đọc (W8) nhưng không thấy dữ liệu đang ẩn (FR-41).
- Ward officer: không thấy Hàng chờ; Query Managed thay cho Query All ở Bản đồ, Tổng quan, Nhóm nguy hại.
- Admin: không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu (NFR-4).
- Unit officer: chỉ app Android; không có dòng nào ở Web.
- Citizen: chỉ Mini App.
- Chỗ nguồn ghi `[ASSUMPTION]` hoặc mâu thuẫn: vẫn điền theo nguồn mạnh nhất, đánh dấu `*` ở tên dòng, và liệt kê vào "Cần nhóm chốt".
- Dưới bảng, 2–4 câu chú thích: `X` nghĩa là gì; phạm vi All/Managed/Own; mọi API kiểm vai trò ở backend, ẩn nút trên giao diện không phải là cơ chế phân quyền (NFR-4); mỗi tài khoản một vai trò.

## Định dạng file kết quả

1. `_bmad-output/planning-artifacts/report3-sec1-sec3.1.3.md`, cấu trúc như `report2-sec1.3-sec3.md`:
   1. Header tiếng Việt: tiêu đề, nguồn đã dùng, ngày viết.
   2. `---`
   3. `## 1. Product Overview`: đoạn văn, chỗ chèn hình `![Context diagram](report3-sec1-context-diagram.png)`, chú thích hình "Figure 1. WRMS context diagram (release 1.0)", chú thích thực thể không vẽ, rồi khối Mermaid.
   4. `#### 3.1.3 Screen Authorization`: bảng và chú thích.
   5. `---`
   6. `## Truy vết (cho nhóm, không dán vào doc)`: mỗi thực thể và luồng của sơ đồ ứng với AD/FR; mỗi khối màn ứng với mục IA; mỗi dòng có `*` ứng với nguồn.
   7. `## Cần nhóm chốt`.
   8. Một dòng gợi ý cho Record of Changes: `dd/MM/yyyy | A | <người phụ trách> | Added section 1 Product Overview with context diagram and section 3.1.3 Screen Authorization`.
2. `_bmad-output/planning-artifacts/draw_context_diagram.py`
3. `_bmad-output/planning-artifacts/report3-sec1-context-diagram.png`

## Ràng buộc

- Chỉ tạo ba file trên. Không sửa file khác, không commit, không push, không gọi dịch vụ ngoài.
- Không bịa màn, vai trò, thao tác hay hệ thống ngoài mà nguồn không có.
- Bảng Markdown đơn giản, dán được vào Google Docs. Không emoji.
- Tiếng Anh: câu ngắn, chủ động, thuật ngữ như mục "Bối cảnh".

## Tiêu chí xong (tự kiểm trước khi báo)

- [ ] Mục 1 có 180–280 từ, có câu dẫn vào sơ đồ và câu hướng phát triển lấy từ Deferred.
- [ ] Sơ đồ có đúng một khối hệ thống, 5 vai trò, Zalo Platform, Google Maps Platform, FCM, backup; mọi mũi tên có nhãn; PNG đã mở xem, không chữ đè.
- [ ] Bảng 3.1.3 có đủ 48 màn, 5 cột vai trò; Ward Leader không có ô ghi nào ngoài hồ sơ của mình; Unit Officer không có ô nào ở Web; Citizen không có ô nào ngoài Mini App.
- [ ] Mỗi dòng `*` có trong "Cần nhóm chốt".
- [ ] Báo lại cho người dùng bằng tiếng Việt, 3–5 dòng: đường dẫn ba file, số màn, số dòng thao tác, các điểm cần chốt.
