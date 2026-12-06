---
title: 'Khung AI Module và hợp đồng giữa backend với AI'
type: 'feature'
created: '2026-12-03'
status: 'in-review'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: '7ae94484e977a38af45807c6ee1c542ca279e153'
context:
  - '_bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md'
  - '_bmad-output/planning-artifacts/epics.md'
  - '_bmad-output/implementation-artifacts/epic-0-context.md'
  - 'apps/api/pom.xml'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Epic 3 cần thay model giả bằng model thật nhưng chưa có hợp đồng AI được kiểm ở cả backend lẫn module AI.

**Approach:** Xây schema request/response bằng fixture JSON chung, thêm FastAPI giả tương thích Pydantic 2, thêm lớp client chặt trong Java và nối kiểm tra AI vào health; giữ toàn bộ thay đổi trong một story nền và không thêm model thực.

## Boundaries & Constraints

**Always:** Theo AD-1, AD-11, AD-22, AD-23 và NFR-8. AI chạy nội bộ, backend là nơi giữ trạng thái, JSON ngoại vi dùng strict parsing, và CLIP/YOLO thật thuộc Epic 3.

**Never:** Không gọi AI API ngoài, không mở cổng AI ra host, không sửa migration đã merge, không thêm cơ chế soft delete/JWT/Spring Events/async và không thay model/giấy phép bằng quyết định mới.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| AI analyze hợp lệ | Fixture request có ảnh, scope, thresholds và trường tùy chọn | Response `200` đúng schema với image flags/labels/fingerprint và report priority/waste type/target groups | Không gọi model thật |
| Không có Nhóm đích | Request với tập Nhóm trống | `targetGroups` rỗng, không vượt một phần tử | Response hợp lệ |
| Trường lạ từ fixture | JSON có field không thuộc schema | Pydantic 2 và Java Jackson đều từ chối | Test phải xác nhận lỗi |
| Health AI | AI service chạy | `{"status":"UP"}` | Trạng thái DOWN khi backend không kết nối được |
| Network local | Compose local đang chạy | API/DB/AI nội bộ, AI không có `ports` host | Không tiếp cận AI từ ngoài Compose |

</frozen-after-approval>

## Code Map

- `services/ai/` -- tạo app FastAPI, pipeline giả, fixture test, Dockerfile và `pyproject.toml`; thêm `MODELS.md`.
- `contracts/ai-fixtures/` -- đặt fixture request/response và fixture trường lạ dùng chung hai phía.
- `apps/api/src/main/java/com/cfrms/api/integrations/ai/` -- khai DTO Java, AI health probe và strict `RestClient`.
- `apps/api/src/main/java/com/cfrms/api/core/health/` -- thêm `ai` vào health response và tổng trạng thái.
- `deploy/compose.local.yaml`, `deploy/compose.local.fresh-verify.yaml` -- thêm service AI nội bộ không publish port.
- `.github/workflows/backend-ci.yml` -- thêm job test Python/fixture cạnh verify backend.

## Tasks & Acceptance

**Execution:**
- [x] `contracts/ai-fixtures/` -- tạo fixture `analyze-request.json`, `analyze-response.json` và hai fixture có trường lạ; schema cố định mọi trường tùy chọn trong fixture hợp lệ.
- [x] `services/ai/` -- tạo `app/main.py`, `pipelines/mock_analysis.py`, `eval/`, `MODELS.md`, `pyproject.toml`, Dockerfile và test Pydantic/HTTP/fixture.
- [x] `apps/api/src/main/java/com/cfrms/api/integrations/ai/` -- tạo record request/response và AI health/analyze client dùng strict outbound JSON.
- [x] `apps/api/src/main/java/com/cfrms/api/core/health/` -- thêm trạng thái AI vào `HealthResponse` và probe khi gọi backend health.
- [x] `deploy/` -- thêm AI service Compose nội bộ và URL `CFRMS_AI_BASE_URL`; không khai `ports` cho AI.
- [x] `.github/workflows/backend-ci.yml` -- chạy fixture/backend và fixture/Python trong CI.

**Acceptance Criteria:**
- Given `services/ai` với FastAPI/Pydantic và cấu trúc app/pipelines/eval, when gọi `/v1/analyze` bằng fixture hợp lệ, then trả response giả đúng schema với filter flag, labels, fingerprint, report priority/waste type/target groups, model version và processing time; `GET /health` trả trạng thái.
- Given fixture JSON chung, when backend và Python đọc ghi fixture ở chế độ strict, then cả hai chấp nhận fixture hợp lệ và từ chối trường lạ.
- Given Compose local, when kiểm endpoint và network, then backend health có trường `ai`, AI không có host port và chỉ truy cập trong network Compose.
- Given mã AI, when tìm import ultralytics, then import chỉ xuất hiện dưới `services/ai/pipelines`; `MODELS.md` ghi license cho CLIP, YOLOv8n và dataset dự kiến.

## Implementation Notes

- FastAPI/Pydantic 2 skeleton uses a mock pipeline; no real CLIP or YOLO inference is enabled.
- The Java integration contract is split into top-level records to satisfy the repository DTO architecture rules.
- Backend health reports `db` and `ai`; overall status/HTTP status follow the database, while the AI substatus is refreshed by a background probe every 10 seconds and does not block `/health`.
- Local Compose exposes port 8080 for API and 5432 only for loopback PostgreSQL; AI has only `expose: 8000` and no host port mapping.
- This revision: 11 Python AI fixture/HTTP tests passed; locked production dependencies resolve successfully. Backend tests and Docker image build remain unverified in this environment because Maven exits during CLI startup with a logger `NullPointerException` and the Docker daemon is unavailable. Compose configuration validation passed.

## Spec Change Log

- 2026-12-06: Health behavior is clarified to keep AI availability diagnostic rather than gating backend availability, in line with PRD FR-12; the AI probe refreshes every 10 seconds outside the health request.

## Review Triage Log

## Design Notes

Tên field do fixture quyết định. Epic 3 sửa request/response bằng thay fixture và cập nhật hai lớp Pydantic/Java cùng pull request; client backend không giữ quy tắc phân nhóm hay model.

## Verification

**Commands:**
- `uv sync --locked --all-groups` followed by `uv run --locked pytest tests -q` in `services/ai` -- expected: tất cả test fixture/Pydantic/FastAPI pass.
- `./mvnw -B --no-transfer-progress clean verify` trong `apps/api` -- expected: backend build và fixture strict pass.
- `docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build` -- expected: backend, PostgreSQL và AI khởi động.
- `curl.exe -i http://localhost:8080/api/v1/health` -- expected: HTTP 200 khi DB UP, kể cả khi AI DOWN; JSON có `db` và `ai`.
- `docker compose --file deploy/compose.local.yaml config --quiet` -- expected: service `ai` không có phần `ports`.
