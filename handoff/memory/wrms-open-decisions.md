---
name: wrms-open-decisions
description: WRMS open points as of 2026-11-23 that block upcoming stories — architecture M1–M6, M16, decision 42, Zalo permission review, UX MB1–MB5/MB24
metadata:
  type: project
---

Open as of 2026-11-23 (source: ARCHITECTURE-SPINE "Điểm còn mở", chot mục 11, UX `.memlog.md`):
- M1 Maven + JPA assumed; root Java package name not chosen — blocks Story 0.4.
- M2 owner of `core/` (assumed team leader owns `core/lifecycle`), `jobs/`, client shells.
- M3 server/domain/backup key holders. M4 Google Maps billing account (user could not set up billing on 2026-11-22). M5 AGPL-3.0 publish vs Ultralytics license for YOLOv8n. M6 who owns Firebase, Google Cloud, Zalo App.
- M16 three 2026-11-22 assumptions awaiting team confirmation; decision 42 awaiting PRD owner. Decisions 41–45 were made by one member only, not yet by the team or supervisor (GVHD).
- Zalo review of `getPhoneNumber`/`getLocation` for real residents not done; needs Mini App owner verification (business/household via OA or KYB). Fallback: deployment config `SELF_ENTRY` (decision 44).
- UX mobile MB1–MB5 and MB24 block the Flutter build; web W1–W15 open. Web and mobile have no Figma yet.

**Why:** these gate Epic 0 and later epics; easy to forget across sessions.
**How to apply:** check this list before starting a story; verify against the spine, since items may have been closed after this date. Related: [[wrms-project-overview]].
