# Multi-stage build serving @cfrms/web static assets through Caddy (AD-22, Story 0.16).
# Build context: repository root (.. from deploy/).

FROM node:22-alpine AS build

WORKDIR /repo

RUN corepack enable && corepack prepare pnpm@12.18.0 --activate

COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./
COPY packages/api-client/package.json packages/api-client/package.json
COPY apps/web/package.json apps/web/package.json
COPY apps/mini-app/package.json apps/mini-app/package.json

RUN pnpm --filter @cfrms/web... install --frozen-lockfile

COPY packages/api-client packages/api-client
COPY apps/web apps/web

RUN pnpm --filter @cfrms/web build

FROM caddy:2.11.9-alpine AS runtime

COPY --from=build /repo/apps/web/dist /srv/web
