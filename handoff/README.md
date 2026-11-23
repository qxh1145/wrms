# Bộ bàn giao WRMS cho tài khoản Claude khác (23/11/2026)

| File | Là gì |
| --- | --- |
| `HANDOFF.md` | Bàn giao đầy đủ: sản phẩm, tài liệu, kiến trúc, UX, trạng thái, điểm mở, git, công cụ ngoài, cách dựng máy |
| `memory/` | **Toàn bộ bộ nhớ Claude Code của dự án**: 2 file gốc (`wrms-jira-project`, `wrms-ux-spines-figma`) + 5 file mới rút từ các phiên trước, cùng `MEMORY.md` (chỉ mục) |
| `install-memory.sh` | Chép `memory/` vào `~/.claude/projects/<slug-của-repo>/memory/` (tự sao lưu file trùng tên khác nội dung) |
| `FIRST-PROMPT.md` | Prompt bootstrap: dán vào Claude Code máy mới, agent tự clone repo, nạp bộ nhớ, đối chiếu trạng thái, báo cáo |
| `side-session-notes/` | 4 ghi chú bàn giao giữa các phiên cũ (PRD 23/10, kiến trúc 11/11, readiness 20/11, UX Web 23/11) — tham khảo lịch sử |
| `global-claude-setup/` | Plugin, hook, OMC/RTK, `CLAUDE.md` toàn cục của máy cũ — tùy chọn |

## Các bước

Thư mục `handoff/` đã commit trên nhánh `docs/correct-course-2026-11-22` (sẽ vào `develop` khi PR merge; không có trên `main`).

**Cách nhanh:** trên máy mới, `gh auth login`, mở Claude Code, dán khối prompt trong `FIRST-PROMPT.md`. Agent tự làm hết các bước dưới.

**Cách tay:**
1. `gh repo clone qxh1145/wrms ~/HocTap/FPT/DATN && cd ~/HocTap/FPT/DATN && git switch docs/correct-course-2026-11-22` (hoặc `develop` sau khi merge).
2. `bash handoff/install-memory.sh`. Repo ở đường dẫn khác vẫn chạy được: script tính slug theo đường dẫn thật. Mở Claude Code đúng thư mục đó.
3. Bật connector Atlassian + Figma trên claude.ai của tài khoản mới; xin chủ dự án quyền Jira, Figma, GitHub, vai trò Developer Zalo, và secret (HANDOFF mục 8).
4. Mở lại Claude Code ở gốc repo để bộ nhớ được nạp, rồi đọc `HANDOFF.md`.

Cùng máy, chỉ đổi tài khoản: bộ nhớ Claude Code nằm trên máy (`~/.claude/projects/...`), không theo tài khoản, nên đã có sẵn; vẫn chạy bước 2 để thêm 5 file mới.

## Không có trong bộ này

- Secret: `ZALO_APP_SECRET`, `ZMP_TOKEN`, khóa Google Maps, authtoken ngrok. Xin qua kênh riêng.
- Lịch sử chat thô (`~/.claude/projects/.../*.jsonl`, ~45 MB, 28 phiên): không chuyển được sang tài khoản khác và có thể chứa dữ liệu nhạy cảm; nội dung quan trọng đã rút vào `HANDOFF.md` và `memory/`.
- Artifact/Doc trên claude.ai thuộc tài khoản cũ: chỉ mở được qua link đã chia sẻ.
