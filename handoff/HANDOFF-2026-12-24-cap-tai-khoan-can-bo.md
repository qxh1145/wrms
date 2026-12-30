# HANDOFF cập nhật — WRMS (DATN) — 24/12/2026 — phiên "Cấp tài khoản cho cán bộ"

Bản này **bổ sung** cho `handoff/HANDOFF.md` (23/11) và `handoff/HANDOFF-2026-12-06.md`. Cái gì không nói ở đây thì vẫn đúng như hai bản đó.

Viết cho các phiên Claude khác chạy trong **cùng thư mục làm việc**, nhất là phiên "Rác thải" (đổi tên đề tài, quyết định 61 và 62), và cho phiên sau. Nguồn: việc phiên này đã làm, `git`, `gh`, Jira. Không có lịch sử chat của phiên khác. Chỗ nào suy ra từ nội dung file thì ghi là suy ra.

---

## 1. Đọc trước

- Phiên này đã **áp xong** `_bmad-output/planning-artifacts/sprint-change-proposal-2026-12-24.md` vào tài liệu: 7 commit trên nhánh `docs/correct-course-2026-12-24`, đã đẩy lên origin, **PR #45** vào `develop` đang mở (22 file, +1626/−558, https://github.com/qxh1145/wrms/pull/45).
- Gốc của nhánh là `806db77` (merge PR #44). Commit cuối của việc chính là `93d0c99`. Commit bàn giao này nằm sau đó và **chưa đẩy**.
- Cây làm việc **dùng chung** với phiên "Rác thải". Phần chưa commit trong cây (đổi tên đề tài, ba file không liên quan) **không phải của phiên này**. Tôi không sửa, không stage, không commit chúng. Xem mục 4.
- Trên Jira, mô tả Epic 9 (`SCRUM-42`) đã thêm ý "đã báo Công ty môi trường lúc nào". Chưa tạo task cho Story 8.8, 9.15, 9.16.

---

## 2. Việc đã làm

Nguồn quyết định: `chot-2026-10-29.md` mục 14, quyết định 56 đến 60. Người dùng chốt trong party mode 23–24/12/2026 và duyệt đề xuất cả bản ngày 24/12. **Nhóm, GVHD và phường chưa duyệt.**

Mô hình mới:

- Công ty môi trường của thành phố dọn rác. Họ ở ngoài phường, không có tài khoản, không nhận Nhiệm vụ. Cán bộ phòng ban gọi họ, rồi ra hiện trường chụp Minh chứng sau khi dọn.
- Mỗi cán bộ một tài khoản, không phân cấp, cố định địa bàn. Giữ giao Nhiệm vụ cho một người (FR-23).
- Bỏ Nhóm xử lý và Trưởng nhóm. FR-24 thành "Ghi Người đi cùng" (Story 8.8, bảng `evidence_companion`). Người đi cùng chỉ nhận thông báo `TASK_ON_HOLD_COMPANION`.
- FR-64 mới: Mốc đã báo Công ty môi trường. Story 9.15 làm trên mobile, Story 9.16 làm trên web. Bảng `env_company_notice`, setting `ENV_COMPANY_PHONE`. Không bắt buộc, không nhắc, không số liệu. Gọi lại thì ghi thêm một bản.
- Cảnh báo On Hold thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" kèm nút gọi (Story 12.9, 12.10).
- Bỏ Story 6.6 và 7.8. `sprint-status.yaml`: bỏ 6-6 và 7-8, thêm 8-8, 9-15, 9-16 (backlog).

Bảy commit (từ cũ đến mới):

| Hash | Nội dung | File chính |
| --- | --- | --- |
| `653f96a` | Thêm đề xuất thay đổi | `sprint-change-proposal-2026-12-24.md` |
| `7bb8f88` | Chốt mục 14 | `chot-2026-10-29.md`, `brief/.../addendum.md` |
| `a16cbd3` | PRD (FR-24, FR-64) | `prd.md`, `addendum.md`, `.memlog.md`, `reconcile-summary-and-registration.md` (mục 7 mới) |
| `6ed598d` | Epics và trạng thái sprint | `epics.md`, `translations/epics.en.md`, `sprint-status.yaml` |
| `bdbbe59` | Kiến trúc | `ARCHITECTURE-SPINE.md`, `.memlog.md` |
| `98acf57` | UX | `DESIGN.md`, `EXPERIENCE.md`, `.memlog.md`, 5 mockup |
| `93d0c99` | Report 3 | `report3-sec1-sec3.1.3.md`, `report3-sec1-sec3.1.3.paste.en.md` |

Đã kiểm: 147 story trong `epics.md` khớp 147 key trong `sprint-status.yaml`, 13 epic khớp; `sprint_plan.py validate` báo hợp lệ; trong các tài liệu đã sửa, "Nhóm xử lý", "Trưởng nhóm", `task_member`, Story 6.6, Story 7.8 chỉ còn ở ghi chú lịch sử. **Chưa** chạy Reviewer Gate hay kiểm độc lập cho PRD, kiến trúc, UX. Mới tự kiểm.

### Chỗ lệch khỏi đề xuất đã duyệt (agent tự quyết, đã báo người dùng)

- PRD: FR-24 chuyển từ §5.6 sang §5.8, giữ số. Bỏ FR-24 khỏi các câu về giao việc (FR-23, bảng §4.1, FR-52, FR-58). Nút gọi ở On Hold chỉ hiện khi cấu hình có số. §14 câu 2 ghi "đã chốt một phần", câu 14 cập nhật theo thay đổi 7. Chi tiết trong dòng `(override by agent)` của `.memlog.md` PRD.
- Kiến trúc: thêm một câu ở AD-10 quy tắc 5 (chỗ chèn `TASK_ON_HOLD_COMPANION`, suy ra từ Story 12.9). Ghim `url_launcher` 6.3.3.
- UX: thêm `mobile-notice-sheet` ("Sheet ghi đã báo") và sheet đọc nội dung thông báo cho Người đi cùng; cách phục hồi lỗi 400 của danh sách Người đi cùng; biến thể điện thoại của Web-19; dòng số điện thoại dưới nút gọi (giả định A52); câu hỏi mở MB29. Mọi mock đã sửa gắn nhãn "chưa duyệt". Số "0236 3xxx xxx" là số giả.
- Report 3: sửa cả bản tiếng Việt và bản dán tiếng Anh; thêm một hàng truy vết (chỉ bản `.md`); Mobile-10 giữ dấu `*`; hai hàng mới không có `*`.
- Cố ý giữ: các câu "cán bộ đi dọn chất thải nguy hại" trong PRD, vì đó là lý do an toàn của FR-53.

---

## 3. Việc chưa làm (chủ dự án hoặc phiên sau)

- Báo GVHD: PRD §11 thay đổi 7, đơn đăng ký dòng 82 ("Admin assigns tasks ... to a team") và dòng 84. Xem `reconcile-summary-and-registration.md` mục 7. Có thể báo cùng lúc với việc đổi tên đề tài.
- Hỏi phường: số điện thoại chung của Công ty môi trường; xác nhận chỉ việc dọn rác mới cần gọi (chot §3 câu 6 và 13).
- Jira: tạo task cho Story 8.8 (dưới Epic 8, khi Epic 8 lên Jira), 9.15 và 9.16 (dưới `SCRUM-42`) khi vào sprint. Jira ghi Story 9.1 (`SCRUM-51`) đang In Review, `sprint-status.yaml` ghi `backlog`: đồng bộ riêng.
- Code còn nhắc `task_member`: `apps/api/LIFECYCLE.md`, `apps/api/.../core/lifecycle/package-info.java`, `handoff/HANDOFF.md` dòng 115, `_bmad-output/implementation-artifacts/epic-0-context.md` dòng 48. Sửa khi bắt đầu Epic 6.
- Report 3: nếu bản hiện tại đã nộp, các sửa đổi (hàng Người đi cùng, hàng gọi Công ty môi trường, bỏ chữ "team") đưa vào bản sau.
- Còn treo, chưa quyết: nút gửi vị trí cho Công ty môi trường (vướng PRD §9 và NFR-5); điền sẵn Người nhận theo Khu vực; MB29 (route và DTO danh sách Người đi cùng).

---

## 4. Cây làm việc dùng chung: ai sửa gì

Ảnh chụp lúc 15:49 ngày 24/12/2026, nhánh `docs/correct-course-2026-12-24`. Phiên "Rác thải" vừa ghi file cách đó vài phút, nên danh sách có thể đã đổi.

**Của phiên "Rác thải"** (suy ra từ nội dung: quyết định 61 và 62, ghi chú bộ nhớ `wrms-title-waste-only.md`). Chưa commit:

- Sửa: `README.md`, `brief.md`, `chot-2026-10-29.md` (mục 15 mới), `prd.md` (dòng tiêu đề), `prds/.../.memlog.md` (các dòng ghi thêm), `gioi-thieu-he-thong.md`, `report1-section6.md`, `report2-sec1.3-sec3.md`, `report2-sec1.3-sec3.paste.en.md`, `report3-sec1-sec3.1.3.md`, `report3-sec1-sec3.1.3.paste.en.md`, `.working/source-digest.md`, `handoff/HANDOFF.md`, `draw_context_diagram.py`, `draw_feature_tree.py`, hai file PNG (`report1-section6-feature-tree.png`, `report3-sec1-context-diagram.png`).
- Mới (chưa theo dõi): `mo-ta-de-tai-rac-thai.md`.

**Không rõ của ai, có từ trước việc này, tôi không đụng:**

- `.claude/skills/bmad-retrospective/scripts/sprint_status.py`
- `.claude/skills/bmad-retrospective/scripts/tests/test_sprint_status.py`
- `spikes/zalo-login/pnpm-workspace.yaml`

**File hai phiên cùng sửa.** Phần của phiên này đã nằm trong HEAD. Phần còn lại trong cây là của phiên "Rác thải":

| File | Đã commit (phiên này) | Còn trong cây (phiên "Rác thải") |
| --- | --- | --- |
| `chot-2026-10-29.md` | mục 14 (quyết định 56–60), hai ghi chú ở mục 3 | mục 15 |
| `prd.md` | mọi thay đổi FR-24, FR-64, vai trò, hành trình | dòng tiêu đề 8 |
| `prds/.../.memlog.md` | bốn dòng ghi ngày 24/12 về FR-24, FR-64 | các dòng về đổi tên |
| hai file Report 3 | hàng Người đi cùng, hàng gọi, bỏ "team" | đổi tên hệ thống |

Vì vậy `git diff` trong cây bây giờ chỉ còn phần của phiên "Rác thải" (cộng ba file không liên quan). Phiên đó có thể `git add` và commit phần của mình mà không lẫn phần của phiên này.

**Cảnh báo về nhánh.** `docs/correct-course-2026-12-24` là nhánh của PR #45. Nếu commit rồi `git push` ở đây, phần đổi tên sẽ vào PR #45. Gợi ý: `git switch -c docs/<tên-nhánh-mới>` (thay đổi chưa commit đi theo sang nhánh mới), commit ở đó. PR của nhánh mới nên mở sau khi PR #45 merge, hoặc đặt base là `docs/correct-course-2026-12-24`. Quy tắc cũ vẫn đúng: chỉ commit và đẩy khi chủ dự án bảo.

**Tên cũ trong phần đã commit.** Phiên này không đổi tên ở file nào. Các file trong PR #45 có thể còn tên cũ ("phản ánh hiện trường…", "CFRMS"). Riêng `sprint-change-proposal-2026-12-24.md` ghi "tên trong các báo cáo đồ án là CFRMS" như một dữ kiện lịch sử tại thời điểm viết. Phiên "Rác thải" tự rà bằng `git grep`.

**Cách tôi tách commit mà không đụng cây làm việc**, để dùng lại nếu cần: dựng nội dung chỉ-của-mình bằng `git hash-object -w --path=<file> --stdin`, nạp vào một index tạm (`GIT_INDEX_FILE=<file-tạm>`, `git read-tree HEAD`, `git update-index --add --cacheinfo`), `git commit` từ index đó, rồi `git reset -q -- <các file>` để index thật khớp HEAD mới. Nhận ra hunk của phiên khác theo **dòng cũ ở HEAD** (ví dụ dòng có "CFRMS"), không theo chữ mới, vì phiên kia đổi ý giữa chừng (CWRMS rồi WRMS). Không dùng `git add -A`.

---

## 5. Bộ nhớ Claude Code và quy tắc cần giữ

Bộ nhớ nằm ở `~/.claude/projects/D--02-Study-FPT-University-DATN/memory/`, đã cập nhật: `wrms-staff-account-decisions.md` (trạng thái, PR #45, việc còn lại), `wrms-git-workflow.md` (cách commit khi có phiên khác trong cùng cây), `MEMORY.md` (chỉ mục). Phiên "Rác thải" thêm `wrms-title-waste-only.md`.

- Trả lời chủ dự án bằng tiếng Việt, câu ngắn.
- Commit viết tiếng Anh, dạng `docs: ...`. **Không** dòng `Co-Authored-By`, không dòng "Generated with". Chỉ commit và đẩy khi chủ dự án bảo. Không commit `*.user.toml`, `.omc/`, `.env`.
- `.memlog.md` chỉ ghi qua `uv run _bmad/scripts/memlog.py append`. Quyết định mới ghi vào `chot-2026-10-29.md` trước. ID FR, UJ, NFR, AD không đổi, không dùng lại. Sửa `epics.md` thì sửa cả `translations/epics.en.md` và Jira.
- Cần chủ dự án quyết thì dùng AskUserQuestion, một câu một lần.
