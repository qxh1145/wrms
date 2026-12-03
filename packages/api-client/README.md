# `@cfrms/api-client`

TypeScript types and API functions generated from `contracts/openapi.json` (Story 0.6 / AD-1).

- **Do not edit** `src/generated/**` by hand.
- Enums are string unions (`enumGenerationType: 'union'`).
- Generated callers go through a shell-registered HTTP adapter (`customInstance`).

## Pinned tools

| Tool | Version |
| --- | --- |
| pnpm | 12.18.0 (`packageManager` on repo root) |
| orval | 8.47.0 |
| typescript | 5.9.3 |

## Commands (Windows PowerShell)

From repo root:

```powershell
pnpm install
pnpm generate:api-client
pnpm check:api-client
pnpm typecheck:api-client
pnpm test:api-client
```

`check:api-client` regenerates into a clean temp directory and diffs against the committed `src/generated` tree (detects added, removed, and modified files).

## Register the HTTP adapter

Each client shell (web / Mini App) registers an adapter once at startup before calling generated functions:

```ts
import { health, registerHttpAdapter } from '@cfrms/api-client';

registerHttpAdapter(async (url, init) => {
  const response = await fetch(url, {
    ...init,
    headers: {
      ...(init.headers ?? {}),
      'X-Client': 'web', // or mini_app — set by the shell
    },
  });
  const data = await response.json();
  return {
    data,
    status: response.status,
    headers: response.headers,
  };
});

const result = await health();
if (result.status === 200) {
  console.log(result.data.status, result.data.db);
}
```

`pnpm test:api-client` proves the generated `health()` function invokes the registered adapter (and fails if none is registered).

## Workspace note

**S7 chưa kết luận; vị trí và cách Mini App lấy client áp dụng ở 0.13.** This package lives in the root pnpm workspace (`packages/*`). `apps/web` joins the same workspace in Story 0.12; Mini App consumption is Story 0.13.
