import type { HttpAdapter } from '@cfrms/api-client';

import { ApiNetworkError } from './errors';

export type AuthenticatedWebFetch = (
  input: RequestInfo | URL,
  init?: RequestInit,
) => Promise<Response>;

const BINARY_CONTENT_TYPE_PREFIXES = [
  'image/',
  'application/octet-stream',
  'application/pdf',
];

function isJsonContentType(contentType: string): boolean {
  return contentType.includes('application/json') || contentType.includes('+json');
}

function isBinaryContentType(contentType: string): boolean {
  return BINARY_CONTENT_TYPE_PREFIXES.some((prefix) =>
    contentType.startsWith(prefix),
  );
}

function tryParseJson(rawText: string): unknown {
  try {
    return JSON.parse(rawText) as unknown;
  } catch {
    return undefined;
  }
}

export async function parseResponseBody(response: Response): Promise<unknown> {
  if (
    response.status === 204 ||
    response.status === 205 ||
    response.status === 304
  ) {
    return undefined;
  }

  const contentType =
    response.headers.get('content-type')?.toLowerCase().trim() ?? '';

  if (response.ok && isBinaryContentType(contentType)) {
    return response.blob();
  }

  const text = await response.text();
  if (!text) {
    return undefined;
  }

  if (isJsonContentType(contentType)) {
    return tryParseJson(text);
  }

  return tryParseJson(text) ?? text;
}

export function createIdempotencyKey(): string {
  return crypto.randomUUID();
}

function isLoginRequest(input: RequestInfo | URL): boolean {
  const rawUrl =
    typeof input === 'string'
      ? input
      : input instanceof URL
        ? input.pathname
        : input.url;
  const pathname = rawUrl.split('?')[0].replace(/\/+$/, '');
  return pathname.endsWith('/api/v1/auth/login');
}

export function createAuthenticatedWebFetch(
  onUnauthorized: () => void,
  fetchImplementation: typeof fetch = fetch,
): AuthenticatedWebFetch {
  return async (input, init) => {
    const headers = new Headers(init?.headers);
    headers.set('X-Client', 'web');

    let response: Response;
    try {
      response = await fetchImplementation(input, {
        ...init,
        credentials: 'include',
        headers,
      });
    } catch (error: unknown) {
      if (error instanceof TypeError) {
        throw new ApiNetworkError(error);
      }
      throw error;
    }

    if (response.status === 401 && !isLoginRequest(input)) {
      onUnauthorized();
    }

    return response;
  };
}

export function createApiHttpAdapter(
  webFetch: AuthenticatedWebFetch,
): HttpAdapter {
  return async <T>(url: string, init?: RequestInit): Promise<T> => {
    const response = await webFetch(url, init);
    const data = await parseResponseBody(response);

    return {
      data,
      status: response.status,
      headers: response.headers,
    } as T;
  };
}
