---
name: wrms-project-overview
description: WRMS (DATN) capstone at a glance — what it is, surfaces, stack, where the planning docs live, and current sprint state (as of 2026-11-23)
metadata:
  type: project
---

WRMS = FPT SEP490 capstone, 5 students, term 2027-01-01 to 2027-04-30: system for UBND phường Hòa Xuân (Đà Nẵng) to receive, group, route, assign and verify citizen reports about the living environment. Repo `github.com/qxh1145/wrms` (private), local `/Users/quan/HocTap/FPT/DATN`. BMad Method 6.12.4 installed in repo.

Surfaces: Zalo Mini App (Người dân), Flutter app Android (Cán bộ phòng ban), Web React 19 + Ant Design 6 (Admin, Cán bộ phường, Lãnh đạo read-only). Backend Java 25 / Spring Boot 4.1 modular monolith + PostgreSQL 18; AI Module Python FastAPI (CLIP + YOLOv8n), runs internally, never calls external AI APIs.

Planning (all final): PRD `_bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md`, decision log `chot-2026-10-29.md` (decisions up to #45), architecture `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`, `epics.md` (13 epics 0–12, 146 stories; Vietnamese is the source, `translations/epics.en.md` is only a translation), UX spines `ux-designs/ux-DATN-2026-11-22/`. Epic 0 constraints condensed in `_bmad-output/implementation-artifacts/epic-0-context.md`.

State 2026-11-23: Sprint 1 runs 2026-11-23 to 2026-12-06. Stories 0.1, 0.2 done; 0.3 in review; 0.4+ backlog. Only code is the Zalo spike in `spikes/zalo-login/`. Branch `docs/correct-course-2026-11-22` pushed, PR to `develop` not opened yet.

**Why:** gives a new session the map without rereading 1.8 MB of docs.
**How to apply:** start from `handoff/HANDOFF.md` if present; read epic-0-context before building any 0.x story. See [[wrms-git-workflow]], [[wrms-doc-conventions]], [[wrms-open-decisions]], [[wrms-zalo-accounts]], [[wrms-jira-project]], [[wrms-ux-spines-figma]].
