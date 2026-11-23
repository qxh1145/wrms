# Prompt bootstrap cho máy mới

Dán nguyên khối dưới vào Claude Code trên máy mới (mở ở bất kỳ thư mục nào, ví dụ `~`). Agent tự clone repo, nạp handoff và báo lại.

Điều kiện trước: máy mới đã cài `git` và `gh`, và đã `gh auth login` bằng tài khoản GitHub có quyền đọc `qxh1145/wrms` (repo private).

---

```text
Bạn tiếp quản dự án WRMS (đồ án SEP490, repo GitHub private qxh1145/wrms) từ một tài khoản Claude khác. Trả lời tôi bằng tiếng Việt, ngắn gọn. Làm tuần tự các bước dưới, dừng và hỏi tôi nếu bước nào thất bại.

RÀNG BUỘC
- Không commit, push, đổi remote, xóa file hay sửa ~/.claude/settings.json, ~/.claude/CLAUDE.md.
- Không in, không ghi vào file giá trị của secret (ZALO_APP_SECRET, ZMP_TOKEN, khóa Google Maps, token ngrok).
- Không cài phần mềm hệ thống khi chưa hỏi tôi; chỉ báo thiếu gì và lệnh cài.

1. KIỂM CÔNG CỤ: chạy `git --version`, `gh auth status`. gh chưa đăng nhập hoặc không thấy repo (`gh repo view qxh1145/wrms`) thì dừng, bảo tôi chạy `gh auth login`.

2. CLONE:
   - Thư mục đích: ~/HocTap/FPT/DATN. Nếu đã tồn tại và là clone của qxh1145/wrms thì dùng lại và `git fetch --all`; nếu tồn tại mà là thứ khác thì hỏi tôi.
   - Chưa có: `mkdir -p ~/HocTap/FPT && gh repo clone qxh1145/wrms ~/HocTap/FPT/DATN`.
   - Từ đây mọi lệnh chạy ở gốc repo.

3. CHỌN NHÁNH CÓ HANDOFF (main không có tài liệu AI):
   - Thử lần lượt: `docs/correct-course-2026-11-22`, rồi `develop`. Nhánh đầu tiên mà `git ls-tree -r --name-only origin/<nhánh> -- handoff/HANDOFF.md` có kết quả thì `git switch <nhánh>`.
   - Không nhánh nào có: chạy `git log --all --format='%h %D' -- handoff/HANDOFF.md | head` để tìm nhánh chứa, switch sang đó; vẫn không có thì dừng và báo tôi.

4. NẠP BỘ NHỚ: `bash handoff/install-memory.sh`. Sau đó liệt kê thư mục đích script in ra; phải có MEMORY.md và 7 file wrms-*.md.

5. CẤU HÌNH BMAD CÁ NHÂN: nếu chưa có `_bmad/custom/config.user.toml` thì tạo với nội dung:
   [core]
   user_name = "quan"
   communication_language = "Vietnamese"
   Nếu có `uv` thì chạy `uv run _bmad/scripts/resolve_config.py --project-root .` và xác nhận ra user_name, communication_language đúng.

6. ĐỌC BỐI CẢNH: đọc hết `handoff/HANDOFF.md` (nguồn chính), rồi `handoff/README.md`. Bộ nhớ vừa nạp chỉ có hiệu lực từ phiên sau, nên phiên này dựa vào HANDOFF.md. Tài liệu planning rất lớn: chỉ đọc theo mục khi cần.

7. ĐỐI CHIẾU TRẠNG THÁI với HANDOFF (mốc 23/11/2026): `git status --short --branch`, `git log --oneline -8`, `gh pr list --state all --limit 10`, và mục development_status của `_bmad-output/implementation-artifacts/sprint-status.yaml`. Ghi lại chỗ nào khác HANDOFF (commit mới, story đổi trạng thái, PR mới).

8. KIỂM MÁY DEV (chỉ báo, không cài): phiên bản `node`, `pnpm`, `java`, `uv`, `zmp`, `ngrok`, `flutter`, `python3`, `docker`. So với HANDOFF mục 9.

9. BÁO CÁO cho tôi, đúng 4 phần:
   a) Hiện trạng dự án trong 5 dòng.
   b) Những chỗ lệch so với HANDOFF (bước 7), hoặc "không lệch".
   c) Thứ còn thiếu để làm việc: công cụ (bước 8), quyền truy cập (Jira duynhatvo05.atlassian.net, Figma, Zalo Developer, connector Atlassian/Figma trên claude.ai), secret cần xin chủ dự án.
   d) 3 việc nên làm tiếp theo theo HANDOFF mục 0 và mục 6.
   Cuối báo cáo nhắc tôi: thoát và mở lại Claude Code ngay trong ~/HocTap/FPT/DATN để bộ nhớ dự án được nạp.
```
