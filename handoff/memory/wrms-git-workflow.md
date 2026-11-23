---
name: wrms-git-workflow
description: WRMS branch model — main holds project code only, develop holds code plus BMad/AI docs; feature branches from develop, PRs into develop
metadata:
  type: project
---

`main` holds only project code (`apps services packages contracts config deploy README.md .gitignore`). `develop` holds code plus AI working docs (`_bmad`, skill folders, `_bmad-output`, `HUONG-DAN-BMAD.md`). Never merge develop into main; sync code with `git checkout develop -- apps services packages contracts config deploy README.md .gitignore` on main.

Work on branches cut from develop (`feat/0-1-zalo-login-spike`, `docs/correct-course-2026-11-22`), PR into develop (PRs #1–#3 merged that way). Commit messages: conventional, English (`docs:`, `chore:`, `fix:`, `feat:`), no Co-Authored-By/attribution lines. Never commit `*.user.toml`, `.omc/`, `.env`.

Closing a story = update spec + `sprint-status.yaml`, commit, push, open PR into develop.

**Why:** keeps the graded code branch free of AI tooling and planning noise.
**How to apply:** commit/push only when the user asks; check branch before editing. Related: [[wrms-project-overview]].
