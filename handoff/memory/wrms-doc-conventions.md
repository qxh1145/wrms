---
name: wrms-doc-conventions
description: How WRMS planning docs must be edited — via BMad skills, append-only memlog script, decision log first, stable IDs, PRD §4 terminology, Vietnamese output
metadata:
  type: feedback
---

- Communicate and write documents in Vietnamese; the user prefers short answers and plain words (no English jargon in anything meant for ward staff).
- Edit the PRD through `bmad-prd` in update mode with the explicit path, not by hand.
- `.memlog.md` is append-only, only through `uv run _bmad/scripts/memlog.py append --workspace <ws> --type decision --text "..."`.
- New team decisions go into `_bmad-output/planning-artifacts/chot-2026-10-29.md` (or a new dated decision file) first, then into PRD/architecture/epics.
- FR/UJ/NFR IDs never change or get reused; new FR takes the next number (currently up to FR-63).
- Inferred points carry `[ASSUMPTION: …]` and an entry in the assumption register.
- Use PRD §4 terms exactly, in code and stories too.
- When `epics.md` changes, apply the same change to `translations/epics.en.md` and update the matching Jira issue.

**Why:** team of 5 edits long docs in parallel; these rules come from `HUONG-DAN-BMAD.md` and repeated sessions.
**How to apply:** any time a planning doc is touched. Related: [[wrms-project-overview]], [[wrms-jira-project]].
