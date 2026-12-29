# Report 3 – Mục 1 Product Overview (kèm Context Diagram) và Mục 3.1.3 Screen Authorization (bản nháp)

Nguồn đã dùng:

- `prds/prd-DATN-2026-10-23/prd.md` §1, §3.1, §3.2, §3.3 (UJ-1 đến UJ-10), FR-12, FR-20, FR-21, FR-45, FR-51, FR-56, FR-59, FR-61 đến FR-63, **NFR-4**
- `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`: AD-2 (quy tắc 6–9), AD-3, AD-4 (kèm bảng "Lệnh theo vai trò"), AD-5 quy tắc 3, AD-6, AD-10, AD-21, bảng dịch vụ ngoài, Structural Seed, Deferred
- `ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md`: Information Architecture (Mini App 13 màn, Web 21 màn, Mobile 14 màn; Menu theo vai trò), `web-action-panel`, danh sách hộp `web-modal`, State Patterns (quy tắc chung theo vai trò)
- `chot-2026-10-29.md` mục 9 (quyết định 31–33) và mục 12 (tên CFRMS)
- `gioi-thieu-he-thong.md`, `report1-section6.md`, `report2-sec1.3-sec3.md` (giọng văn, thuật ngữ)
- Khung báo cáo: Google Doc "Bản sao của Report3_Software Requirement Specification.docx"

Hình: `report3-sec1-context-diagram.png` (2800×2000 px), sinh bằng `python draw_context_diagram.py`. Sơ đồ vẽ theo kiểu System Context Diagram của Visual Paradigm (online.visual-paradigm.com, "What is System Context Diagram?"), tức DFD mức 0: cả hệ thống là một hình tròn (một tiến trình) ở giữa, các thực thể ngoài là hình chữ nhật xung quanh, mỗi chiều dữ liệu là một mũi tên cong riêng, nhãn là tên dữ liệu; không vẽ cấu trúc bên trong.

File này là bản nháp để dán tay vào Google Doc.

Viết ngày 28/11/2026.

---

## 1. Product Overview

The Citizen Waste Report Intake and Task Assignment System (WRMS) is a new software system for the People's Committee of Hòa Xuân Ward, Đà Nẵng. It lets citizens report waste problems, such as illegal dumping, and lets the ward receive, route, assign and verify the work on each report in one place. The report types, units and routing rules are kept in a configurable catalog, so the intake workflow can be extended in later releases. The system groups reports about the same site, so officers do not check each report one by one. It assigns tasks with deadlines and sends reminders before a task is overdue. It verifies the result with before and after photos and then informs the citizen.

WRMS has three clients for five user roles. Citizens use a Zalo Mini App. The Admin, ward officers and ward leaders use a web application; ward leaders can only view. Unit officers use an Android app in the field. An internal AI module screens photos, suggests report groups and suggests a priority. Officers always make the final decision, and the ward still receives reports when the AI module is down.

WRMS does not replace the 1022 hotline or the Góp ý Đà Nẵng app, and it does not receive reports from other channels. Some cases need a coordinating unit, such as the ward police, that has no account in WRMS. Ward officers contact that unit outside the system and only record the result in WRMS. The context diagram below shows WRMS as a single process, the external entities around it, and the data that flows between them in release 1.0. Later releases may send notifications to citizens through a verified Zalo Official Account and run a pilot deployment with real data once the ward approves.

![Context diagram](report3-sec1-context-diagram.png)

*Figure 1. WRMS system context diagram (release 1.0)*

Mermaid source (for quick edits):

```mermaid
flowchart LR
  SYS((WRMS<br/>Citizen Waste Report Intake<br/>and Task Assignment System))
  CIT[Citizen]
  ADM[Admin]
  WO[Ward Officer]
  WL[Ward Leader]
  UO[Unit Officer]
  CU[Coordinating Unit]
  ZALO[Zalo Platform]
  MAPS[VietMap]
  FCM[Firebase Cloud Messaging]

  CIT -->|"report: photos, location, description; info reply; rating"| SYS
  SYS -->|"report status, notifications, after-photos"| CIT
  ADM -->|"queue decision, accounts, catalog, routing rules"| SYS
  SYS -->|"review queue, red alert, ward-wide statistics"| ADM
  WO -->|"task assignment, acceptance decision, off-system result"| SYS
  SYS -->|"assigned report group, evidence, overdue alert"| WO
  WL -->|"view request"| SYS
  SYS -->|"report groups, task progress"| WL
  UO -->|"task response, evidence photos, hazard report"| SYS
  SYS -->|"task, return reason"| UO
  SYS -->|"access token"| ZALO
  ZALO -->|"Zalo user ID, phone number, location"| SYS
  SYS -->|"coordinates, typed location"| MAPS
  MAPS -->|"street address, coordinates"| SYS
  SYS -->|"push notification"| FCM
  FCM -->|"delivery result"| SYS
  WO -->|"coordination request"| CU
  CU -->|"handling result"| WO
```

#### 3.1.3 Screen Authorization

| Screen | Citizen | Admin | Ward Officer | Ward Leader | Unit Officer |
|---|:-:|:-:|:-:|:-:|:-:|
| **Zalo Mini App** | | | | | |
| Home (MA-1) | X | | | | |
|     Query Own Data | X | | | | |
| Registration – Phone Number (MA-2a) | X | | | | |
|     Share phone number through Zalo, or enter it manually | X | | | | |
| Registration – Consent (MA-2b) | X | | | | |
|     Give consent to personal data processing | X | | | | |
| Submit Report – Step 1 Report Type (MA-3) | X | | | | |
| Submit Report – Step 2 Photos and Description (MA-4) | X | | | | |
| Submit Report – Step 3 Location (MA-5) | X | | | | |
| Submit Report – Step 4 Review and Submit (MA-6) | X | | | | |
|     Submit report | X | | | | |
| Submission Receipt (MA-7) | X | | | | |
| Notifications (MA-8) | X | | | | |
|     Query Own Data | X | | | | |
| My Reports (MA-9) | X | | | | |
|     Query Own Data | X | | | | |
| Report Details (MA-10) | X | | | | |
|     Query Own Data | X | | | | |
|     Rate the result (1–5 stars) | X | | | | |
| Reply to Information Request (MA-11) | X | | | | |
|     Send reply with text and photos | X | | | | |
| Profile (MA-12) | X | | | | |
|     Update Own Data (name, phone number) | X | | | | |
| **Web** | | | | | |
| Login (Web-1) | | X | X | X | |
| First-time Password Change (Web-2) | | X | X | X | |
| Profile (Web-3) | | X | X | X | |
|     Update Own Data (name, password) | | X | X | X | |
|     Turn browser notifications and sound on or off\* | | X | X | | |
| Review Queue (Web-4) | | X | | X | |
|     Query All Data | | X | | X | |
|     Change representative report\* | | X | | | |
|     Decide flagged photo | | X | | | |
|     Accept and forward to a ward officer | | X | | | |
|     Reject report | | X | | | |
| All Report Groups (Web-5) | | X | | X | |
|     Query All Data | | X | | X | |
| Report Group Details (Web-6) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
|     Merge groups, split reports, decide merge proposal | | X | | | |
|     Transfer ownership to another ward officer | | X | | | |
|     Change report type | | X | X | | |
|     Raise or confirm hazard flag | | X | X | | |
|     Remove hazard flag | | X | X | | |
|     Close as out of jurisdiction | | X | X | | |
|     Set final priority | | | X | | |
|     Record field verification | | | X | | |
|     Send information request to the citizen | | | X | | |
|     Assign task (unit officer or off-system unit) | | | X | | |
|     Revoke or reassign task | | | X | | |
|     Change task deadline | | | X | | |
|     Review decline reason | | | X | | |
|     Record off-system notification and result | | | X | | |
|     Close hazard handling | | | X | | |
| Acceptance (Web-7) | | | X | | |
|     Approve evidence | | | X | | |
|     Return evidence with a reason | | | X | | |
| To-Do (Web-8) | | | X | | |
|     Query Managed Data | | | X | | |
| My Report Groups (Web-9) | | | X | | |
|     Query Managed Data | | | X | | |
| Tasks (Web-10) | | | X | X | |
|     Query All Data | | | | X | |
|     Query Managed Data | | | X | | |
| Hazard Groups (Web-11) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Notifications (Web-12) | | | X | | |
|     Query Own Data | | | X | | |
| Dashboard (Web-13) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Hotspot Map (Web-14) | | X | X | X | |
|     Query All Data | | X | | X | |
|     Query Managed Data | | | X | | |
| Administration – Accounts (Web-15) | | X | | | |
|     Query All Data | | X | | | |
|     Add staff account | | X | | | |
|     Update staff account | | X | | | |
|     Lock or unlock account | | X | | | |
|     Reset password | | X | | | |
| Administration – Catalog (Web-16) | | X | | | |
|     Add field or report type | | X | | | |
|     Rename or hide field or report type | | X | | | |
| Administration – Handling Units (Web-17) | | X | | | |
|     Add handling unit | | X | | | |
|     Update unit mode, or hide unit | | X | | | |
| Administration – Routing Rules (Web-18) | | X | | | |
|     Update default lead unit and night time window | | X | | | |
|     Add or update coordination rule | | X | | | |
|     Delete coordination rule | | X | | | |
| Administration – Settings (Web-19) | | X | | | |
|     Update setting | | X | | | |
| Administration – Hidden Data (Web-20) | | X | | | |
|     Query All Data | | X | | | |
|     Reveal hidden data (one view, logged) | | X | | | |
| Administration – Data Export (Web-21) | | X | | | |
|     Export statistics to CSV | | X | | | |
| **Android App** | | | | | |
| Login (Mobile-1) | | | | | X |
| Change Password (Mobile-2) | | | | | X |
| Enable Notifications (Mobile-3) | | | | | X |
| To-Do (Mobile-4) | | | | | X |
|     Query Managed Data | | | | | X |
| All Tasks (Mobile-5) | | | | | X |
|     Query Managed Data | | | | | X |
| Task Details (Mobile-6) | | | | | X |
|     Query Managed Data | | | | | X |
|     Accept task (task assignee only) | | | | | X |
|     Call the environmental company, then record when it was notified (task assignee only) | | | | | X |
| Decline Task (Mobile-7) | | | | | X |
|     Decline task with a reason (task assignee only) | | | | | X |
| Camera (Mobile-8) | | | | | X |
| Submit Evidence (Mobile-9) | | | | | X |
|     Submit evidence photos (task assignee only) | | | | | X |
|     Record companions (task assignee only) | | | | | X |
| Report Hazardous Waste (Mobile-10) | | | | | X |
|     Report hazardous waste with photos and a note\* | | | | | X |
| Notifications (Mobile-11) | | | | | X |
|     Query Own Data | | | | | X |
| Profile (Mobile-12) | | | | | X |
|     Update Own Data (name, password) | | | | | X |
| App Update Required (Mobile-13) | | | | | X |
| Camera and Location Permission (Mobile-14) | | | | | X |

Notes:

- X means the role can open the screen, or can perform the activity on that screen.
- Query All Data covers the whole ward. For a ward officer, Query Managed Data covers only the report groups that the Admin forwarded to that officer. For a unit officer, it covers only the tasks where the officer is the assignee. Query Own Data covers the user's own reports, notifications and profile.
- Each account has exactly one role, and each role signs in on one client only. The server checks the role and the data scope on every API call. Hiding a button in the user interface is not the access control mechanism.
- A ward leader has read-only access. The server rejects every write request from a ward leader, except changes to the leader's own name and password. Ward leaders cannot see hidden data.
- The Admin cannot set the final priority, assign tasks or accept evidence. Version 1.0 has no hard delete of business data; rejected reports and removed photos are hidden and deleted automatically after 90 days. The only delete action is on coordination rules.
- Rows marked with \* are based on an assumption that the team still has to confirm.

---

## Truy vết (cho nhóm, không dán vào doc)

**Mục 1 và Context Diagram**

| Phần | Nguồn |
|---|---|
| Mục đích, ba việc chính (chỉ nêu rác thải; viết lại 24/12/2026, quyết định 61 và 62, PRD vẫn giữ 5 Lĩnh vực) | PRD §1, §3.1; `gioi-thieu-he-thong.md`; chot quyết định 34 |
| Ba client, năm vai trò, Lãnh đạo chỉ xem | PRD §3.1, FR-61; AD-5 quy tắc 3; chot quyết định 31, 33 |
| AI nội bộ, cán bộ quyết định, tiếp nhận không phụ thuộc AI | PRD FR-12; spine (AI Module chạy nội bộ, không gọi API AI ngoài) |
| Không thay 1022 / Góp ý Đà Nẵng; vượt thẩm quyền và Công an ngoài hệ thống | PRD §3.2, FR-56, FR-59; `gioi-thieu-he-thong.md` |
| Hướng phát triển (Zalo OA, `pilot`) | Spine, Deferred (dòng Zalo OA/ZNS) và Structural Seed (dòng `pilot`) |
| Citizen → WRMS | FR-1, FR-6–8, FR-21, FR-31, FR-32, FR-45 |
| Admin → WRMS | PRD §5.4, FR-3–5, FR-13, FR-36–38, FR-51, FR-57; AD-4 |
| Ward Officer → WRMS | PRD §5.5–5.8, FR-34 |
| Ward Leader → WRMS | FR-61–63; AD-3 |
| Unit Officer → WRMS | FR-26, FR-27, FR-29, FR-33, FR-42, FR-51 |
| Ward Officer ↔ Coordinating Unit (coordination request, handling result) | FR-59 (Nhiệm vụ phối hợp ngoài hệ thống, mặc định Công an phường); PRD §3.2 |
| WRMS → Zalo Platform | AD-6 (token, `/v2.0/me`, `/v2.0/me/info`); Mini App chạy trên nền Zalo |
| WRMS → VietMap | AD-21 (đổi tọa độ thành địa chỉ và vị trí nhập tay thành tọa độ, qua backend; bản đồ do máy chủ của dự án phục vụ nên không phải thực thể ngoài) |
| WRMS → FCM | AD-10 quy tắc 5–6; spine "Backend chỉ gọi ra ba nơi" |
| Không vẽ: kho sao lưu ngoài máy chủ | Structural Seed. Là hạ tầng bên trong cách triển khai, không phải thực thể ngoài của nghiệp vụ, nên không vẽ; sẽ xuất hiện ở sơ đồ triển khai (Report 4) |

**Mục 3.1.3**

| Khối | Nguồn |
|---|---|
| Mini App (13 màn, chỉ Citizen) | EXPERIENCE IA, bảng Mini App; AD-2 quy tắc 6; AD-5 quy tắc 3 |
| Web (21 màn) và cột vai trò | EXPERIENCE IA, "Menu theo vai trò" và cột Vai trò; NFR-4 |
| Thao tác ở Web-4, Web-6 | AD-4 bảng "Lệnh theo vai trò"; `web-action-panel`; danh sách hộp `web-modal`; FR-20, FR-21, FR-59 |
| Lãnh đạo xem Hàng chờ, Nhóm nguy hại | AD-2 quy tắc 8 (`GET /officer/queue`, `GET /officer/hazard-groups`) |
| Lãnh đạo chỉ đọc, không thấy dữ liệu ẩn, không xuất CSV | AD-3 quy tắc 1, 4; NFR-4 |
| Admin không có danh sách thông báo | AD-2 quy tắc 2; AD-10 quy tắc 7 |
| Quản trị (Web-15 đến Web-21) | EXPERIENCE IA; FR-3, FR-4, FR-5, FR-38, FR-41, FR-57; AD-15; hộp "Xóa quy tắc phối hợp" |
| Android (14 màn, chỉ Unit Officer) | EXPERIENCE IA, bảng Mobile; AD-2 quy tắc 7; UJ-3 |
| Ghi Người đi cùng; gọi và ghi Mốc đã báo Công ty môi trường (Mobile-6, Mobile-9) | FR-24, FR-64; chot mục 14, quyết định 58 và 59 (24/12/2026; nhóm và GVHD chưa duyệt) |

**Dòng có dấu \***

| Dòng | Nguồn | Vì sao chưa chắc |
|---|---|---|
| Web-3: bật thông báo trình duyệt và âm báo | EXPERIENCE Web-3 | Ghi `[ASSUMPTION]` |
| Web-4: đổi Phản ánh đại diện | AD-4 bảng, `setRepresentative` | Ghi `[ASSUMPTION ... M16]` |
| Mobile-10: báo chất thải nguy hại | AD-4 (lệnh `raiseHazard` của `TASK_ASSIGNEE`); FR-51 | Đã có câu trả lời ngày 24/12/2026 (chot mục 14, quyết định 58): đã bỏ Nhóm xử lý, chỉ Người nhận báo được. Còn chờ nhóm xác nhận |

## Cần nhóm chốt

1. **Mục lục và thân doc lệch nhau.** Mục lục ghi "1. Overall Description > 1.1 Product Overview, 1.2 Business Rules", còn thân doc chỉ có "1. Product Overview", và Business Rules nằm ở 5.1. Bản nháp viết theo thân doc. Nhóm chọn một cách rồi cập nhật lại mục lục.
2. **Có tách "Zalo Platform" thành hai khối không** (nền chạy Mini App và Zalo Graph API). Bản nháp gộp làm một cho gọn.
3. **Mũi tên giữa Ward Officer và Coordinating Unit.** DFD mức 0 thường chỉ vẽ luồng giữa hệ thống và thực thể ngoài; luồng giữa hai thực thể ngoài là ngoại lệ, vẽ ra chỉ để thể hiện Công an phường như yêu cầu. Nếu GVHD chấm chặt ký hiệu DFD, có thể bỏ khối này và chỉ giữ luồng "off-system result" từ Ward Officer vào WRMS.
4. **Ba dòng có dấu \*** ở bảng truy vết phía trên.
5. **Tên màn tiếng Anh và mã màn** (MA-x, Web-x, Mobile-x). Mục 3.1.1 Screens Flow và 3.1.2 Screen Descriptions phải dùng đúng các tên này.

Đã chốt ngày 28/11/2026 (theo người dùng): sơ đồ theo kiểu System Context Diagram (DFD mức 0) của Visual Paradigm, thay cho bản C4; có vẽ Công an phường dưới dạng vai trò chung "Coordinating Unit"; bảng 3.1.3 giữ thao tác ở cả Mini App và Android; giữ dấu tiếng Việt trong tên riêng; bỏ bảng phần tử dưới hình 1.

Gợi ý dòng Record of Changes:

`dd/MM/yyyy | A | <người phụ trách> | Added section 1 Product Overview with context diagram and section 3.1.3 Screen Authorization`
