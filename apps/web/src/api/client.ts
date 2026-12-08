import { registerHttpAdapter } from '@cfrms/api-client';

import {
  createApiHttpAdapter,
  createAuthenticatedWebFetch,
  type AuthenticatedWebFetch,
} from './http';

let authenticatedFetch: AuthenticatedWebFetch | undefined;

export function initializeWebApi(
  onUnauthorized: () => void,
  fetchImplementation?: typeof fetch,
): void {
  authenticatedFetch = fetchImplementation
    ? createAuthenticatedWebFetch(onUnauthorized, fetchImplementation)
    : createAuthenticatedWebFetch(onUnauthorized);
  registerHttpAdapter(createApiHttpAdapter(authenticatedFetch));
}

export function getAuthenticatedWebFetch(): AuthenticatedWebFetch {
  if (!authenticatedFetch) {
    throw new Error('Initialize the web API client before making requests.');
  }

  return authenticatedFetch;
}
