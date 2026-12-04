# apps/mobile

App mobile (Flutter) cho Cán bộ phòng ban, Android trước. Nằm ngoài workspace pnpm; client Dart sinh từ `contracts/openapi.json`.

## Generated API client (Story 0.6)

- Output: `lib/api/generated` (OpenAPI Generator **7.28.0**, generator `dart-dio`, `serializationLibrary=json_serializable`).
- Regenerate / drift-check from repo root: `pnpm generate:dart-client` / `pnpm check:dart-client`.
- Story 0.6 only commits and checks generated sources. **`*.g.dart` is not generated here** — run `build_runner` and wire the package in Story **0.14** (Flutter compile).

Cấu trúc app và quy tắc: xem tài liệu kiến trúc trên branch `develop`, mục Structural Seed.
