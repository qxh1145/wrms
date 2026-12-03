# contracts

Hợp đồng của hệ thống: `openapi.json` do backend sinh ra (được commit, không sửa tay) và `ai-fixtures/`, bộ fixture JSON của hợp đồng giữa backend và AI Module.

Các fixture AI hiện dùng chung cho test Pydantic của `services/ai` và test Jackson strict của `apps/api/integrations/ai`. Khi thay schema, sửa fixture và cả hai lớp phía backend/module trong cùng pull request.
