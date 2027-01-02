# Report 2 – Mục 1.3 Project Risks và Mục 3 Project Deliverables (bản nháp)

Nguồn đã dùng:

- `prds/prd-DATN-2026-10-23/prd.md` §2, §2.1, §6, §10.3, §11, §13, §14
- `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`: "Điểm còn mở" (M1–M16), "Rủi ro và điểm cần kiểm" (S0–S10, R1–R11)
- `epics.md`: "Epic List", "Thứ tự làm và phụ thuộc"
- `../implementation-artifacts/sprint-status.yaml` (cập nhật 22/11/2026)
- `chot-2026-10-29.md` (ưu tiên khi lệch PRD), nhất là mục 7, mục 11 và mục 12 (quyết định 46–50, ngày 27/11/2026)
- `sprint-change-proposal-2026-11-27.md` (Story 0.5, 0.9, 0.12–0.14, 0.16, 3.2 sửa theo M3–M6)
- `report1-section6.md` (mẫu định dạng và cách dịch thuật ngữ)

Viết ngày 27/11/2026; cập nhật cùng ngày theo sprint change proposal 27/11/2026. Phần giữa hai đường kẻ là nội dung tiếng Anh để dán vào doc. Lịch phần mềm ở mục 3 là đề xuất, chờ nhóm chốt.

---

### 1.3 Project Risks

| # | Risk Description | Impact | Possibility | Response Plans |
| --- | --- | --- | --- | --- |
| 1 | The scope is large for 5 students in 4 months: three front ends, three AI components plus image labels, and a routing and hazard-safety module. The team may miss the deadline or deliver shallow features. | High | High | Follow the cut order in the PRD (section 10.3). The core flow, routing, hazard safety and the research components are never cut. When the team falls behind, it cuts in this order: (1) heat map, (2) AI photo screening, (3) dashboard and statistics, (4) processing teams, (5) citizen rating, (6) site verification and owner transfer, (7) additional-information requests and deadline changes, (8) browser alerts and image labels. The team reviews progress at each sprint review and decides the next cut there. |
| 2 | The team has not yet held a formal meeting with Hoa Xuan Ward People's Committee, and the ward has not approved a pilot of WRMS. Report volume, field units and who uses the system daily are still assumptions. | High | High | Follow the default direction in the PRD (section 2.1). Units, routing rules, default deadlines, categories and reminder times live in the catalog or configuration, not in code, so they can change after the meeting. If the ward does not approve a pilot, the team still builds the MVP scope, evaluates the AI on its own photo set, and runs the defense demo with sample data and role-play accounts (Story 0.17). |
| 3 | Several business decisions rest on short notes from the ward or were made by one team member and have not been reviewed by the whole team or the supervisor (for example, five decisions on 22/11/2026). The team may build behavior the ward does not need. | Medium | Medium | Mark each such decision as an assumption in the PRD and the architecture, and list it as an open question (PRD section 14, questions 30–33; architecture item M16). Report the remaining differences from the registration form to the supervisor (PRD section 14, questions 14 and 15). Confirm pending decisions with the whole team at the next sprint review. |
| 4 | Zalo has not yet reviewed the getPhoneNumber and getLocation permissions for real citizens. The team cannot submit the review until the Mini App owner is verified. Without approval, real citizens cannot share their phone number or location through Zalo. | Medium | High | The phone source is a deployment setting: ZALO (default) or SELF_ENTRY (decision 44). With SELF_ENTRY, the citizen types an unverified phone number and pins the location on the map. The demo environment uses ZALO with Developer accounts, which already works (spike S2, 22/11/2026). |
| 5 | The Mini App Development build allows 300 deploys per month, and the Testing build allows 60. Three Mini App checks (maps in the webview, pnpm workspace, draft storage) have not run on a phone, and no check has run on Android yet. | Medium | Medium | Do not let CI deploy the Mini App on each commit. Run the remaining spike checks on real devices: the map check (S6) at the start of Story 2.3, the others (S5, S7, S8) in Epic 0. Each check has a fallback: move the Mini App out of the pnpm workspace (S7); keep only text, location and upload IDs in the draft (S8). |
| 6 | The stack uses new versions and four languages for five people. Spring Boot 4 and Jackson 3 differ from older guides, the Flutter packages require a recent Flutter version, and the team writes Java, TypeScript, Dart and Python. Setup problems or unfamiliar code can slow every epic. | High | Medium | The first sprint ends only when the backend skeleton passes seven checks, including OpenAPI generation, a database lock test and a test FCM message. The team stays on Spring Boot 4.1 for v1 and pins the Flutter version in the repository. Web, Mini App and mobile clients generate their types from one openapi.json file, and CI reports when the file and the code drift apart. |
| 7 | Each epic has one owner, and seven of twelve epics write commands into the shared core/lifecycle module. If one member is absent or busy, that member's epic stops, and a delay in core/lifecycle blocks most epics. | High | Medium | Build the core/lifecycle skeleton and its command list in the first sprint; each epic owner then writes its own commands. The team leader reviews every pull request, so at least two people know each change. Name a backup owner for each epic and move stories at sprint planning in Jira when a member is absent. Apply the cut order in risk 1 if the delay remains. |
| 8 | The AI models train on public datasets that differ from Vietnamese street photos, so accuracy on real photos may be low. The licenses of some candidate datasets (UrbanDumpSight, per-image licenses in TACO) are not yet confirmed. Analysis on CPU may also be too slow for the 2-minute target. | Medium | High | Evaluate on photos the team takes at Hoa Xuan and report the measured accuracy, even when it is low. The AI owner checks dataset licenses before training and records them in MODELS.md (Story 3.2). The AI owner measures CPU analysis time (Story 3.8). AI output is advisory only; reports still enter the queue as "not analyzed" when the AI module fails. |
| 9 | YOLOv8n is licensed under AGPL-3.0. Keeping the source code closed without an Ultralytics Enterprise license would breach the license and block handover to the ward. | Medium | Low | The team publishes all code on the main branch under AGPL-3.0 (architecture item M5). CI fails when the AGPL-3.0 LICENSE file is missing (Story 0.5) and checks dependency licenses (Story 3.2). The three clients link to the source code and the running commit (Story 0.9, 0.12 to 0.14). Every deployment is built from a public commit on main (Story 0.16). Isolate the ultralytics library in one AI pipeline module, so a model change touches only one place. |
| 10 | The map uses MapLibre with map data hosted by the team, and VietMap turns coordinates into addresses and typed locations into coordinates. MapLibre has not been tested in the Mini App webview. VietMap caps the number of calls per day (500 per API on a trial account) and charges after the free quota. The Zalo, Google Cloud and Firebase accounts are all registered under one team member. | Medium | Medium | Test the map on a real phone before building the pin screen (Story 2.3). If MapLibre does not run in the Mini App, use Leaflet 1.9.4 with the same map file in the Mini App only. A report with coordinates is still accepted without an address when VietMap fails; a typed location is rejected and the citizen is asked to place a pin. Keep the VietMap key on the backend only. Check whether VietMap's terms allow storing addresses (architecture item M4). Report the change from Google Maps to the supervisor. The whole team shares responsibility for the accounts; the other four members are admins on all three accounts. A future ward pilot uses separate accounts and secrets. |
| 11 | Report photos may show faces and licence plates, and the Admin can read personal data for the whole ward. Weak handling would breach Law 91/2025/QH15 on personal data protection. | High | Medium | Citizens give consent before submitting. Rejected reports and rejected photos are hidden, then deleted after 90 days. Photo URLs are signed and short-lived. Students do not hold the Admin role on real data. The server runs on a VPS in Vietnam, and only a limited set of people can access it. |
| 12 | Tet holiday 2027 falls in Sprint 6: the first day of Tet is 06/02/2027 (Saturday). The team and the ward lose about one week of work in the middle of wave 3. | Medium | High | Plan Sprint 6 with reduced capacity. Finish the queue and intake stories that wave 4 depends on (Story 4.1 to 4.3) before the break. Schedule the AI evaluation report after Tet, at the end of Sprint 7. |

Impact: High means the risk can stop the core flow or the defense demo; Medium means it delays or weakens part of the scope; Low means it causes minor rework. Possibility: High means the risk is already happening or very likely; Medium means it is uncertain; Low means a control is already in place.

## 3. Project Deliverables

The WRMS software schedule below is proposed and pending team confirmation. Each sprint lasts 14 days, starting with Sprint 1 (23/11/2026 – 06/12/2026). The due date of a software deliverable is the last day of its final sprint. Submission dates for school documents are not yet announced, so they are marked TBD and listed after the dated rows.

| # | Deliverable | Due Date | Notes |
| --- | --- | --- | --- |
| 1 | Wave 1: system skeleton (Sprint 1–2) | 20/12/2026 | Epic 0, except Story 0.17. Zalo spike results, backend skeleton with the seven checks, API contract for three clients, CI with the AGPL-3.0 license check, source-code link in the three clients, local environment, demo environment on a VPS in Vietnam, backups. Done when all three clients call the backend on the demo environment, shown to the supervisor at the sprint review. |
| 2 | Wave 2: accounts, catalog and report submission (Sprint 3–4) | 17/01/2027 | Epic 1 (FR-1 to FR-5), Epic 2 (FR-6 to FR-8). Done when a citizen submits a report with photos and location from the Mini App, shown at the sprint review. |
| 3 | Wave 3: AI analysis, review and intake, citizen tracking (Sprint 5–6) | 14/02/2027 | Epic 3 (FR-9 to FR-12, FR-50, FR-60), Epic 4 (FR-13 to FR-18), Story 9.1 to 9.3. Sprint 6 includes Tet. Done when the Admin reviews grouped reports with AI labels and forwards a group to a ward officer. |
| 4 | AI evaluation report | 28/02/2027 | PRD section 6: research questions RQ-1 to RQ-4, metrics SM-R1 to SM-R3 and SM-R5, measured on the team's own photo set at Hoa Xuan. Placed one sprint after wave 3 because of Tet. Reviewed with the supervisor. |
| 5 | Wave 4: ward officer handling, task assignment, routing (Sprint 7) | 28/02/2027 | Epic 5 (FR-19 to FR-22), Epic 6 (FR-23 to FR-25, FR-43), Story 12.1 to 12.7 (FR-57 to FR-59). Done when a ward officer confirms the routing suggestion and assigns tasks with deadlines. |
| 6 | Wave 5: field execution, acceptance, scheduled jobs, hazard safety (Sprint 8–9) | 28/03/2027 | Epic 7 (FR-26 to FR-28, FR-42), Epic 8 (FR-29, FR-30), Epic 11 (FR-39 to FR-41, FR-63), Story 12.8 (FR-56), hazard part of Epic 12 (FR-51 to FR-53, FR-55), Story 9.4. Done when a unit officer submits before/after photos on the mobile app and the ward officer approves the task. |
| 7 | Wave 6: notifications, history, ward leader view, dashboard and heat map (Sprint 10) | 11/04/2027 | Rest of Epic 9 (FR-33 to FR-35, FR-45, FR-61, FR-62), Epic 10 (FR-36 to FR-38). Done when every notification type is checked and the Admin exports the success metrics to CSV. |
| 8 | Release candidate for the defense (Sprint 11) | 25/04/2027 | System test of the full flow, Story 0.17 (sample data and role-play accounts), APK and Mini App builds for the demo, defense rehearsal. Done when the full flow passes the system test on the demo environment. |
| 9 | Report 1: Project Introduction | TBD | External. Draft of section 6 exists. |
| 10 | Report 2: Project Management Plan | TBD | External. This document. |
| 11 | Report 3: Software Requirement Specification | TBD | External. Based on the PRD. |
| 12 | Report 4: Software Design Document | TBD | External. Based on the architecture document. |
| 13 | Report 5: Test Documentation | TBD | External. Unit, integration (Testcontainers) and system test results. |
| 14 | Report 6: User Guide and Installation Guide | TBD | External. Covers the Mini App, web app and mobile app. |
| 15 | Report 7: Final Report | TBD | External. Includes the AI evaluation results. |
| 16 | Defense slides | TBD | External. |
| 17 | Project defense | TBD | External. After 30/04/2027, per PRD section 11. |

Each sprint ends with a demo to the supervisor at the sprint review, as described in section 2.1. The team records feedback from the demo in Jira and plans the next sprint from it.

---

## Truy vết (cho nhóm, không dán vào doc)

**Rủi ro**

| # | Nguồn |
| --- | --- |
| 1 | PRD §13 dòng "Khối lượng lớn" (dòng 1224); §10.3 (8 bước cắt); §14 câu 18 (thứ tự từ bước 3 chưa chốt) |
| 2 | PRD §13 dòng "Chưa làm việc với UBND phường" (dòng 1218) và "Ít phản ánh đi qua WRMS" (dòng 1220); §2 (CXM-1 đến CXM-4); §2.1; §14 câu 1–4; chot quyết định 24; Story 0.17 |
| 3 | PRD §13 dòng "Quyết định 4, 6, 7 ngày 29/10 ghi rất ngắn" (dòng 1225); chot mục 11 ("do một thành viên quyết định; chưa qua cả nhóm hay GVHD"); M16; quyết định 42 chờ chủ PRD; §14 câu 14, 15, 30–33 |
| 4 | S2; M14; chot quyết định 44; FR-1, FR-7 |
| 5 | R2 (phần quota); S5, S6, S7, S8 (chưa chạy trên điện thoại, chưa có Android). S6 để ở rủi ro 10 |
| 6 | R1 (bảy việc của sprint đầu, ở lại Boot 4.1); R2 (phần Flutter); R9 (bốn ngôn ngữ, sinh kiểu từ `openapi.json`); M1. R8 (JPA tự ghi) là chi tiết code, gộp vào đây và không nêu trong doc |
| 7 | R5 (`core/lifecycle` là điểm nghẽn); M2 (chủ `core/` chưa phân); "Người sở hữu" của từng epic trong epics.md; PRD §13 dòng "Chưa có kế hoạch vận hành" (hỗ trợ dựa vào một thành viên); mục 2 Report 2 (Leader duyệt PR). Người dự phòng mỗi epic: nhóm chấp nhận 27/11/2026 |
| 8 | PRD §13 dòng "Dữ liệu công khai khác ảnh đường phố Việt Nam" (dòng 1221); §6; R6; M10; R7 (nhãn "chưa phân tích"); §14 câu 9; Story 3.2, 3.8 |
| 9 | PRD §13 dòng "YOLOv8n theo AGPL-3.0" (dòng 1229); R10; M5; chot quyết định 48 (công bố mã trên `main` theo AGPL-3.0), nên Possibility hạ xuống Low. Người dùng bỏ yêu cầu văn bản xác nhận AGPL (27/11/2026); nguồn đã sửa theo; AD-23 quy tắc 2; PRD §6, §14.1 câu 34; Story 0.5, 0.9, 0.12–0.14, 0.16, 3.2, 3.5 (theo sprint change proposal 27/11/2026) |
| 10 | Sửa 29/12/2026 theo chot quyết định 63. PRD §13 dòng "VietMap giới hạn số lượt gọi mỗi ngày" (500 lượt cho mỗi API theo trang giới hạn sử dụng; trang chủ ghi 1.500); chot quyết định 64; R11; M4 (ba điểm còn mở); S6 (MapLibre, dự phòng Leaflet đọc cùng file bản đồ); AD-21; M6, chot quyết định 49 và AD-26 quy tắc 6 (Quân đứng tên cả Zalo App, Google Cloud và Firebase; 4 thành viên còn lại làm admin; `pilot` dùng tài khoản riêng). Bản tiếng Anh ghi "one team member", không ghi tên; §14 câu 35 |
| 11 | PRD §13 dòng "Ảnh có mặt người, biển số xe" (dòng 1222) và "Admin vừa duyệt vừa quản trị" (dòng 1232); FR-8, FR-41, §8.1, NFR-4, NFR-5; R3; M3, chot quyết định 46 (VPS tại Việt Nam; nhà cung cấp, cấu hình, tên miền, người giữ khóa sao lưu còn mở); M11 |
| 12 | Không có trong tài liệu nguồn; thêm theo yêu cầu. Mùng 1 Tết Đinh Mùi là thứ Bảy 06/02/2027, rơi vào Sprint 6 (01/02–14/02/2027). Biện pháp do người viết đề xuất, nhóm chấp nhận 27/11/2026 |

Không đưa vào bảng: PRD §13 dòng "Lệch so với đơn đăng ký" (gần với rủi ro 3), "Bỏ sót chất thải nguy hại", "Cảnh báo đỏ chỉ trên web", "Căn cứ pháp lý chưa đối chiếu", "Ảnh Zalo không còn EXIF" (S10), "Chưa có kế hoạch vận hành sau 04/2027"; R4. Nhóm có thể thay một dòng nếu thấy cần.

**Deliverable phần mềm**

| # | Đợt | Epic và story | Ghi chú |
| --- | --- | --- | --- |
| 1 | 1 | Epic 0: Story 0.1 đến 0.16 | 0.1, 0.2 done; 0.3 review; còn lại backlog (sprint-status 22/11/2026). Điều kiện của đợt 1 trong epics.md (dòng 517, sửa 27/11/2026) là "Chốt M1, M2 và phần còn mở của M3 trước" (nhà cung cấp, cấu hình, tên miền, người giữ khóa sao lưu); Story 0.16 (môi trường demo) cần phần này. Story 0.5, 0.9, 0.12–0.14, 0.16 có thêm tiêu chí AGPL theo sprint change proposal 27/11/2026, sprint-change-proposal ghi "không đổi lịch sprint đề xuất" |
| 2 | 2 | Epic 1 (14 story), Epic 2 (8 story) | Story 1.5 kiểm đủ ở đợt 3; Story 1.14 làm ở đợt 4 |
| 3 | 3 | Epic 3 (14 story), Epic 4 (11 story), Story 9.1–9.3 | Đợt nặng nhất và có Tết |
| 4 | sau đợt 3 | Story 3.9, 3.10, 3.13 (đánh giá); PRD §6 | Dời sang cuối S7 vì Tết và vì ba story đánh giá nằm cuối Epic 3 |
| 5 | 4 | Epic 5 (7 story), Epic 6 (6 story), Story 12.1–12.7; Story 1.14 | Story 5.3, 5.5 làm sau 6.1; Story 12.4 có tiêu chí kiểm sau Story 7.5. Đề xuất đặt Story 12.23 ở đợt này (xem dưới) |
| 6 | 5 | Epic 7 (8), Epic 8 (7), Epic 11 (8), Story 12.8–12.22, Story 9.4 | Story 12.8 và 9.4 làm sau Story 8.6; Story 11.3 có tiêu chí kiểm sau Story 9.7 |
| 7 | 6 | Story 9.5–9.14, Epic 10 (9 story) | Story 9.13 làm cuối |
| 8 | (cuối) | Story 0.17; system test | |

Đối chiếu lịch đề xuất với thứ tự phụ thuộc trong epics.md: không thấy chỗ nào trái thứ tự, nên giữ lịch. Một chỗ epics.md bỏ ngỏ: Story 12.23 (gợi ý sửa Loại phản ánh theo Nhãn ảnh, một phần FR-58) không thuộc "Story 12.1 đến 12.7" cũng không thuộc "phần nguy hại". Story này cần Story 3.14 (đợt 3), nên đề xuất làm ở đợt 4 cùng phần phân luồng. Nó nằm ở bước cắt 8 của §10.3. 11 sprint liền nhau, mỗi sprint 14 ngày, từ thứ Hai đến Chủ nhật: S1 23/11–06/12/2026, S2 07/12–20/12, S3 21/12/2026–03/01/2027, S4 04/01–17/01, S5 18/01–31/01, S6 01/02–14/02, S7 15/02–28/02, S8 01/03–14/03, S9 15/03–28/03, S10 29/03–11/04, S11 12/04–25/04/2027. S11 kết thúc trước 30/04/2027, còn 5 ngày dự phòng.

## Cần nhóm chốt

**Chưa có dữ kiện, người dùng cập nhật sau** (đang để TBD hoặc ghi chú trong bản tiếng Anh):

- Hạn nộp Report 1 đến Report 7 và slide (mục 3, dòng 9–16).
- Ngày bảo vệ (mục 3, dòng 17).
- Lịch nghỉ Tết chính thức 2027 (rủi ro 12 ghi "about one week").
- Phần còn mở của M3: nhà cung cấp VPS, cấu hình, tên miền, người giữ khóa sao lưu (không nêu trong bản tiếng Anh; cần trước Story 0.16, hạn 20/12/2026).
- Điều khoản VietMap cho lưu địa chỉ đổi từ tọa độ (rủi ro 10, M4).
- Kết quả spike S5–S8 trên điện thoại và Android (rủi ro 5; khi có thì xét hạ Possibility).
- Người phụ trách hai mục này (Record of Changes).

**Cần nhóm xác nhận:**

1. ~~Tên hệ thống~~: đã chốt 27/11/2026 là CFRMS (chot quyết định 50; repo giữ WRMS). Đã đổi WRMS thành CFRMS trong `report1-section6.md` và hình cây chức năng (27/11/2026); còn cập nhật bản trên Google Doc. Ngày 24/12/2026 đổi tiếp CFRMS thành WRMS, theo quyết định 61.
2. Hạn nộp Report 1 đến Report 7 và slide: đang ghi TBD (dòng 9–16 mục 3).
3. Ngày bảo vệ: đang ghi TBD (dòng 17).
4. Lịch sprint đề xuất ở mục 3 (ngày 27/11/2026 người dùng chọn giữ là đề xuất, chờ họp nhóm), gồm việc dời báo cáo đánh giá AI sang 28/02/2027 và đặt Story 12.23 ở đợt 4.
5. Mốc nghỉ Tết chính thức năm 2027 (Nhà nước chưa công bố trong nguồn); bản nháp ghi "khoảng một tuần".
6. ~~Các mức Impact/Possibility chưa chắc (rủi ro 5, 6, 9, 11)~~: nhóm giữ nguyên ngày 27/11/2026. Xét lại rủi ro 5 sau spike S5–S8; rủi ro 9 nếu phường nhận bàn giao.
7. ~~Các biện pháp (proposed) ở rủi ro 1, 3, 7, 12~~: nhóm chấp nhận ngày 27/11/2026, đã bỏ chữ (proposed).
8. Văn bản xác nhận AGPL: người dùng bỏ yêu cầu (27/11/2026), đã gỡ khỏi rủi ro 9. Đã sửa theo ở epics (Story 3.2, dòng 300, 315, 446), bản dịch, PRD §6 và §14.1 câu 34, spine (AD-23 quy tắc 2, M5, R10) và chot quyết định 48.
9. Người phụ trách hai mục này, để điền Record of Changes.

Gợi ý dòng Record of Changes:

`27/11/2026 | A | <người phụ trách> | Added sections 1.3 and 3`
