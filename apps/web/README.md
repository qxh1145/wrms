# `@cfrms/web`

Web shell for Admin, Ward Officers, and Ward Leaders.

## Local development

Start the API in its local profile, then run from the repository root:

```bash
pnpm install
pnpm --filter @cfrms/web dev
```

Vite proxies `/api` to `http://localhost:8080` by default. Override the target
with `WRMS_API_PROXY_URL` when the local API listens elsewhere. The shell
requires a valid local development session; real login is part of Epic 1.

The app gets role, source URL, and build commit through the generated
`@cfrms/api-client` configuration projection. Add feature screens to the role
registry in `src/app/roles.tsx` (set `inMenu: false` for nested detail routes);
use `unwrapApiResponse` from `src/api/errors.ts`, `ApiErrorPanel`, `uploadImage`,
and `createIdempotencyKey` from the shell instead of declaring API request or
response types in this app.

## Checks

```bash
pnpm lint:web
pnpm typecheck:web
pnpm test:web
```
