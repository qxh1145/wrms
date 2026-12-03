import { defineConfig } from 'orval';

/**
 * Story 0.6 / AD-1: TypeScript types + API functions from contracts/openapi.json.
 * Enums are string unions. Generated callers go through the shell-registered HTTP adapter.
 */
export default defineConfig({
  cfrms: {
    input: {
      target: '../../contracts/openapi.json',
    },
    output: {
      mode: 'split',
      target: './src/generated/endpoints.ts',
      schemas: './src/generated/models',
      client: 'fetch',
      clean: true,
      prettier: false,
      override: {
        enumGenerationType: 'union',
        mutator: {
          path: './src/http-adapter.ts',
          name: 'customInstance',
        },
      },
    },
  },
});
