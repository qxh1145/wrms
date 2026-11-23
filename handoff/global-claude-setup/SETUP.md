# Môi trường Claude Code của chủ dự án (tùy chọn)

Không bắt buộc để làm WRMS. BMad skills nằm sẵn trong repo (`.claude/skills/`), mở Claude Code ở gốc repo là có. Phần dưới chỉ để tái tạo trải nghiệm giống máy cũ.

## Plugin (`~/.claude/settings.json` → `enabledPlugins`)

| Plugin | Marketplace |
| --- | --- |
| `caveman@caveman` (trả lời ngắn gọn) | github `JuliusBrussee/caveman` |
| `ponytail@ponytail` (giải pháp tối giản) | git `https://github.com/dietrichgebert/ponytail.git` |
| `brag@brag` | git `https://github.com/latent-spaces/brag.git` |
| `claude-security`, `postman`, `swift-lsp` | github `anthropics/claude-plugins-official` |

Cài trong Claude Code: `/plugin marketplace add <nguồn>` rồi `/plugin install <tên>@<marketplace>`.

## oh-my-claudecode (OMC) + RTK

- `CLAUDE.md` và `RTK.md` trong thư mục này là bản sao `~/.claude/CLAUDE.md`, `~/.claude/RTK.md`. Chép vào `~/.claude/` của máy mới **sau khi** cài OMC (`/oh-my-claudecode:omc-setup`) và RTK (`rtk --version`), nếu không các hook tham chiếu sẽ lỗi.
- Hook đang bật: `UserPromptSubmit` keyword-detector, `SessionStart`, `PreToolUse` (+ `rtk hook claude` cho Bash), `PostToolUse`, `PostToolUseFailure`, `Stop` (persistent-mode, code-simplifier) — tất cả do OMC cài vào `~/.claude/hooks/`.
- Status line: OMC HUD (`~/.claude/hud/omc-hud.mjs`).
- Agents OMC ở `~/.claude/agents/` (analyst, architect, executor, verifier, …).

## Thiết lập khác

- `model`: `opus[1m]`; effort: Opus `xhigh`, Sonnet `medium`.
- `includeCoAuthoredBy: false`, `attribution.commit/pr` rỗng → commit không có dòng Co-Authored-By.
- `tui: fullscreen`.

## Connector claude.ai cần cho dự án

- **Atlassian** (Jira `duynhatvo05.atlassian.net`, project `SCRUM`).
- **Figma** (file `f7jpZyWzYK4uQsQOl19yYC`).
- Claude Docs (để mở doc "WRMS – Tóm tắt nghiệp vụ"; link công khai nên không bắt buộc).
