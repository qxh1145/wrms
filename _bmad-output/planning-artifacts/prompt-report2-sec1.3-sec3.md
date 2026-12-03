# Prompt giao việc: viết Report 2, mục 1.3 (Project Risks) và mục 3 (Project Deliverables)

Copy toàn bộ phần dưới đường kẻ cho agent thực thi.

---

## Vai trò và mục tiêu

Bạn viết bản nháp hai mục của **Report 2 – Project Management Plan** cho đồ án tốt nghiệp FPT (SEP490). Hai mục cần viết:

- **Mục 1.3 Project Risks**
- **Mục 3 Project Deliverables**

Nội dung để dán vào báo cáo viết bằng **tiếng Anh**. Phần ghi chú cho nhóm viết bằng **tiếng Việt**.

Kết quả là một file Markdown. Không sửa file trên Google Drive, không sửa PRD, kiến trúc hay epics, và không commit.

## Bối cảnh dự án (bạn chưa biết gì, đọc kỹ)

- Hệ thống tên **WRMS**. Đây là hệ thống giúp UBND phường Hòa Xuân (Đà Nẵng) tiếp nhận, gom nhóm, phân luồng, giao việc và nghiệm thu các phản ánh của người dân về môi trường sống. Có 5 lĩnh vực: rác, nước, không khí, tiếng ồn, thoát nước.
- Nhóm có 5 sinh viên. Kỳ đồ án chạy từ 01/01/2027 đến 30/04/2027. Nhóm đã bắt đầu sớm, Sprint 1 chạy 23/11–06/12/2026. Sprint dài 2 tuần và được theo dõi trên Jira.
- Hệ thống có ba giao diện:
  - Zalo Mini App cho Người dân
  - Web React 19 + Ant Design 6 cho Admin, Cán bộ phường và Lãnh đạo (chỉ xem)
  - App Flutter Android cho Cán bộ phòng ban
- Backend là Java 25 / Spring Boot 4.1, viết theo kiểu modular monolith, dùng PostgreSQL 18. AI Module viết bằng Python FastAPI (CLIP + YOLOv8n), chạy nội bộ.
- Repo gốc: `D:\02_Study\FPT_University\DATN`. Mọi tài liệu planning nằm ở `_bmad-output/planning-artifacts/`.
- **Tên hệ thống trong báo cáo:** mục 2 đã có của Report 2 dùng tên "Citizen Field Report Management System (CFRMS)", còn repo và Report 1 dùng "WRMS". Người dùng chưa chốt dùng tên nào. Hãy viết **CFRMS** cho khớp các phần đã có trong Report 2, và ghi điểm này vào mục "Cần nhóm chốt".

## Khung báo cáo (đã đọc từ Google Doc, không cần mở lại)

Mục 2 đã viết sẵn. Nó mô tả quy trình iterative/incremental với sprint 2 tuần trên Jira, PR do team leader duyệt, unit test, integration test (Testcontainers) và system test trên luồng chính. Văn phong của bạn phải khớp với phần này: câu ngắn, chủ động, không phóng đại.

**Mục 1.3**: hướng dẫn của mẫu là "List out the details on project risks in the table below". Bảng có các cột:

| # | Risk Description | Impact | Possibility | Response Plans |

**Mục 3**: hướng dẫn của mẫu là "Given the main project deliverables. Those can be internal and/or external deliverables… master schedule like the table format as below or in the more detailed structure". Bảng có các cột:

| # | Deliverable | Due Date | Notes |

Ngày ghi theo định dạng `dd/MM/yyyy`.

## Nguồn phải đọc (theo thứ tự)

Đường dẫn dưới đây tính từ `_bmad-output/planning-artifacts/`.

1. `prds/prd-DATN-2026-10-23/prd.md` §13 "Rủi ro" (khoảng dòng 1212–1232). Đọc thêm §10.3 (thứ tự cắt giảm phạm vi) và §14 (câu hỏi mở) khi cần.
2. `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`, mục "Rủi ro và điểm cần kiểm" (khoảng dòng 777–810). Mục này gồm bảng S0–S10 (kết quả spike Zalo) và bảng R1–R11. Đọc thêm mục "Điểm còn mở" (M1–M16).
3. `epics.md`: mục "Epic List" và "Thứ tự làm và phụ thuộc" (khoảng dòng 413–560). Ở đây có 13 epic (0–12) xếp thành 6 đợt. **Không đọc cả file**: file nặng 570 KB.
4. `../implementation-artifacts/sprint-status.yaml`: trạng thái story hiện tại.
5. `report1-section6.md`: **mẫu định dạng** cho file kết quả, gồm header tiếng Việt ghi nguồn, rồi `---`, rồi nội dung tiếng Anh, rồi phần truy vết cho nhóm.
6. `chot-2026-10-29.md`: nhật ký quyết định. Khi file này lệch PRD thì ưu tiên file này.

Tất cả tài liệu nguồn viết bằng tiếng Việt. Thuật ngữ nghiệp vụ dịch nhất quán như Report 1 đã làm (xem `report1-section6.md`): Người dân = citizen, Cán bộ phường = ward officer, Cán bộ phòng ban = unit officer, Lãnh đạo = ward leader, Nhiệm vụ = task, Nhóm phản ánh = report group.

## Việc 1: Mục 1.3 Project Risks

1. Gộp rủi ro từ PRD §13, Architecture R1–R11 và S2/S6 (các điểm spike chưa đạt hoặc chưa chạy) cùng các điểm mở M1–M6.
2. Chọn **10–12 rủi ro ở tầm quản lý dự án**. Một rủi ro chỉ có tên thư viện hoặc chi tiết code thì gộp vào một rủi ro "technology" chung. Rủi ro phải trải đủ các nhóm sau:
   - Phạm vi/khối lượng
   - Stakeholder (phường chưa làm việc chính thức; nhiều quyết định mới có một thành viên chốt)
   - Nền tảng Zalo (quyền `getPhoneNumber`/`getLocation` chưa được xét duyệt; quota 300 lượt deploy mỗi tháng)
   - Công nghệ mới (Spring Boot 4 / Jackson 3; nút thắt `core/lifecycle`; 4 ngôn ngữ cho 5 người)
   - Chất lượng AI trên ảnh thật và giấy phép dataset
   - Giấy phép AGPL-3.0 của YOLOv8n
   - Chi phí và tài khoản Google Maps
   - Dữ liệu cá nhân (Luật 91/2025/QH15)
   - Lịch: Tết Nguyên Đán 2027 rơi vào đầu tháng 2. Tự kiểm ngày mùng 1 Tết (theo hiểu biết của người giao việc là 06/02/2027) và ghi nghỉ khoảng một tuần.
   - Nhân sự: một thành viên vắng hoặc bận thì phần việc của người đó bị dừng
3. Mỗi dòng ghi:
   - **Risk Description**: 1–2 câu nêu nguyên nhân và hệ quả.
   - **Impact** và **Possibility**: một trong High / Medium / Low. Căn cứ phải dựa vào nguồn. Ví dụ: S2 "chưa xét duyệt" thì Possibility cao; R1 đã có bảy điều kiện kiểm trong sprint đầu thì Possibility thấp hơn.
   - **Response Plans**: hành động cụ thể đã có trong tài liệu, nêu ai làm và khi nào nếu nguồn có ghi. Ví dụ: cấu hình `SELF_ENTRY` (tự nhập số điện thoại, ghim vị trí); không cho CI tự deploy Mini App; thứ tự cắt giảm 8 bước ở PRD §10.3; dùng Leaflet làm dự phòng cho bản đồ trong Mini App; cô lập `ultralytics`. **Không bịa biện pháp mà nguồn không có.** Nếu nguồn chưa có biện pháp, ghi một biện pháp hợp lý và đánh dấu `(proposed)`.
4. Sau bảng, thêm một câu giải thích thang High/Medium/Low.

## Việc 2: Mục 3 Project Deliverables

Bảng gồm hai loại dòng, xếp theo ngày tăng dần.

**a) Deliverable tài liệu (external):** Report 1 Project Introduction, Report 2 Project Management Plan, Report 3 SRS, Report 4 SDD, Report 5 Test Documentation, Report 6 User Guide/Installation, Report 7 Final Report, cùng slide và buổi bảo vệ. **Hạn nộp của trường chưa có.** Ghi `TBD` vào cột Due Date, KHÔNG tự đoán ngày. Liệt kê các ô này trong mục "Cần nhóm chốt".

**b) Deliverable phần mềm (internal).** Lấy theo 6 đợt trong `epics.md` và xếp vào lịch sprint 2 tuần, bắt đầu từ Sprint 1 (23/11–06/12/2026). Lịch đề xuất (Due Date là ngày cuối sprint):

| Đợt | Nội dung (theo epics.md) | Sprint | Hạn |
|---|---|---|---|
| 1 | Epic 0: khung hệ thống, spike Zalo, CI, môi trường `local`/`demo` | S1–S2 | 20/12/2026 |
| 2 | Epic 1 (tài khoản, danh mục), Epic 2 (gửi phản ánh) | S3–S4 | 17/01/2027 |
| 3 | Epic 3 (AI), Epic 4 (duyệt, tiếp nhận), Story 9.1–9.3 | S5–S6 | 14/02/2027 (có Tết) |
| 4 | Epic 5, Epic 6, Story 12.1–12.7 | S7 | 28/02/2027 |
| 5 | Epic 7, Epic 8, Epic 11, phần nguy hại của Epic 12, Story 12.8, Story 9.4 | S8–S9 | 28/03/2027 |
| 6 | Phần còn lại của Epic 9, Epic 10 | S10 | 11/04/2027 |
| — | System test toàn luồng, Story 0.17 (dữ liệu demo), bản APK + Mini App cho demo, chuẩn bị bảo vệ | S11 | 25/04/2027 |

Tự kiểm lại ngày bắt đầu và kết thúc từng sprint (14 ngày, liền nhau). Nếu thấy lịch không khớp với thứ tự phụ thuộc trong `epics.md` thì sửa và ghi lý do. Thêm một dòng riêng cho **báo cáo đánh giá AI** (PRD §6), đặt cuối đợt 3 hoặc ngay sau đó. Cột Notes ghi tên epic hoặc FR chính và tiêu chí xong ngắn gọn (ví dụ "demo to supervisor at sprint review"). Ghi rõ lịch là **proposed, pending team confirmation**.

Cuối mục thêm một đoạn ngắn: mỗi sprint kết thúc bằng một lần demo cho GVHD (khớp mục 2.1).

## Định dạng file kết quả

Ghi vào `_bmad-output/planning-artifacts/report2-sec1.3-sec3.md`, theo cấu trúc của `report1-section6.md`:

1. Header tiếng Việt: tiêu đề, danh sách nguồn đã dùng, ngày viết.
2. `---`
3. `### 1.3 Project Risks` và bảng (tiếng Anh, để dán vào doc).
4. `## 3. Project Deliverables` và bảng (tiếng Anh).
5. `---`
6. `## Truy vết (cho nhóm, không dán vào doc)`: mỗi rủi ro ứng với mã nguồn (PRD §13 dòng nào, R#, S#, M#); mỗi deliverable phần mềm ứng với epic và story.
7. `## Cần nhóm chốt`: tên CFRMS hay WRMS; hạn nộp các Report; ngày bảo vệ; lịch sprint đề xuất; những mức Impact/Possibility bạn không chắc.
8. Một dòng gợi ý cho Record of Changes, ví dụ: `dd/MM/yyyy | A | <người phụ trách> | Added sections 1.3 and 3`.

## Ràng buộc

- Chỉ tạo đúng một file mới nêu ở trên. Không sửa file khác. Không push, không commit. Không gọi dịch vụ ngoài.
- Không bịa số liệu, ngày, tên người hay biện pháp. Chỗ chưa có ghi `TBD` hoặc `(proposed)`.
- Dùng bảng Markdown đơn giản (dán được vào Google Docs). Không dùng emoji, không viết hoa cả câu.
- Tiếng Anh dùng câu ngắn, rõ, ở thể chủ động. Dịch thuật ngữ nghiệp vụ nhất quán như ở phần "Nguồn phải đọc".

## Tiêu chí xong (tự kiểm trước khi báo)

- [ ] Mục 1.3 có 10–12 dòng, đủ các nhóm rủi ro ở Việc 1, mọi ô đều có giá trị, mỗi dòng truy vết được về nguồn.
- [ ] Mục 3 có đủ Report 1–7, bảo vệ, 7 mốc phần mềm và báo cáo AI; ngày theo `dd/MM/yyyy` hoặc `TBD`; các sprint liền nhau, mỗi sprint 14 ngày.
- [ ] Không có chữ "WRMS" trong phần tiếng Anh (trừ khi nhóm đã chốt khác).
- [ ] Có mục "Cần nhóm chốt".
- [ ] Báo lại cho người dùng bằng tiếng Việt, 3–5 dòng: đường dẫn file, số rủi ro, số deliverable, những điểm cần chốt.
