# `@cfrms/api-client`

TypeScript types and API functions generated from `contracts/openapi.json` (Story 0.6 / AD-1).

- **Do not edit** `src/generated/**` by hand.
- Enums are string unions (`enumGenerationType: 'union'`).
- Generated callers go through a shell-registered HTTP adapter (`customInstance`).
- Mutator second argument is `RequestInit`, so `health({ signal })` type-checks (Orval still injects `method` when calling the mutator).

## Pinned tools

| Tool | Version |
| --- | --- |
| pnpm | 12.18.0 (`packageManager` on repo root) |
| orval | 8.47.0 |
| typescript | 5.9.3 |

## Commands

From repo root:

```bash
pnpm install
pnpm generate:api-client
pnpm check:api-client
pnpm typecheck:api-client
pnpm test:api-client
```

`check:api-client` reads `orval.config.ts` (patches only the OpenAPI input path), regenerates into a clean temp directory, and diffs against committed `src/generated` (added / removed / modified).

## Register the HTTP adapter

Each client shell (web / Mini App) registers an adapter once at startup before calling generated functions:

```ts
import { health, registerHttpAdapter } from '@cfrms/api-client';

function mergeHeaders(
  base: HeadersInit | undefined,
  extra: Record<string, string>,
): Headers {
  const headers = new Headers(base);
  for (const [key, value] of Object.entries(extra)) {
    headers.set(key, value);
  }
  return headers;
}

registerHttpAdapter(async (url, init) => {
  const response = await fetch(url, {
    ...init,
    headers: mergeHeaders(init?.headers, {
      'X-Client': 'web', // or mini_app — set by the shell
    }),
  });
  const data = await response.json();
  return {
    data,
    status: response.status,
    headers: response.headers,
  };
});

const result = await health({ signal: AbortSignal.timeout(10_000) });
if (result.status === 200) {
  console.log(result.data.status, result.data.db);
}
```

`pnpm test:api-client` proves generated `health()` invokes the registered adapter (including optional `signal`) and fails if none is registered.

## Workspace note

**S7 chưa kết luận; vị trí và cách Mini App lấy client áp dụng ở 0.13.** This package lives in the root pnpm workspace (`packages/*`). `apps/web` joins in Story 0.12; Mini App consumption is Story 0.13.
