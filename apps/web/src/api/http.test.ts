import {
  clearHttpAdapter,
  download,
  getConfig,
  login,
  registerHttpAdapter,
} from '@cfrms/api-client';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { ApiNetworkError, ApiRequestError, isApiErrorInfo, unwrapApiResponse } from './errors';
import {
  createApiHttpAdapter,
  createAuthenticatedWebFetch,
  createIdempotencyKey,
} from './http';

afterEach(() => {
  clearHttpAdapter();
});

describe('web API adapter', () => {
  it('sends the web client header and redirects after a 401 response', async () => {
    const calls: Array<{
      input: RequestInfo | URL;
      init?: RequestInit;
    }> = [];
    const onUnauthorized = vi.fn();
    const fetchImplementation: typeof fetch = async (input, init) => {
      calls.push({ input, init });
      return new Response(
        JSON.stringify({
          code: 'UNAUTHENTICATED',
          message: 'Phiên đăng nhập không hợp lệ.',
          fields: null,
        }),
        {
          status: 401,
          headers: { 'Content-Type': 'application/json' },
        },
      );
    };

    registerHttpAdapter(
      createApiHttpAdapter(
        createAuthenticatedWebFetch(onUnauthorized, fetchImplementation),
      ),
    );

    const response = await getConfig();

    expect(response.status).toBe(401);
    expect(onUnauthorized).toHaveBeenCalledOnce();
    expect(calls).toHaveLength(1);
    expect(calls[0]?.input).toBe('/api/v1/config');
    expect(calls[0]?.init?.credentials).toBe('include');
    expect(new Headers(calls[0]?.init?.headers).get('X-Client')).toBe('web');
  });

  it('does not invoke onUnauthorized on 401 from /api/v1/auth/login', async () => {
    const onUnauthorized = vi.fn();
    const fetchImplementation: typeof fetch = async () =>
      new Response(
        JSON.stringify({
          code: 'UNAUTHENTICATED',
          message: 'Tên đăng nhập hoặc mật khẩu không đúng.',
          fields: null,
        }),
        {
          status: 401,
          headers: { 'Content-Type': 'application/json' },
        },
      );

    registerHttpAdapter(
      createApiHttpAdapter(
        createAuthenticatedWebFetch(onUnauthorized, fetchImplementation),
      ),
    );

    const response = await login({ username: 'admin', password: 'wrong' });

    expect(response.status).toBe(401);
    expect(onUnauthorized).not.toHaveBeenCalled();
  });

  it('returns Blob data for binary downloads and handles non-JSON errors safely', async () => {
    let callCount = 0;
    const fetchImplementation: typeof fetch = async () => {
      callCount += 1;
      if (callCount === 1) {
        return new Response(new Uint8Array([137, 80, 78, 71]), {
          status: 200,
          headers: { 'Content-Type': 'image/png' },
        });
      }
      return new Response('<html>502 Bad Gateway</html>', {
        status: 502,
        headers: { 'Content-Type': 'text/html' },
      });
    };

    registerHttpAdapter(
      createApiHttpAdapter(
        createAuthenticatedWebFetch(() => undefined, fetchImplementation),
      ),
    );

    const fileResponse = await download('img-1', { expires: 1, sig: 'abc' });
    const blob = unwrapApiResponse(fileResponse);
    expect(Object.prototype.toString.call(blob)).toBe('[object Blob]');
    expect(blob.size).toBe(4);
    expect(blob.type).toBe('image/png');

    const errorResponse = await getConfig();
    expect(() => unwrapApiResponse(errorResponse)).toThrowError(ApiRequestError);
    expect(createIdempotencyKey()).toMatch(
      /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i,
    );
  });

  it('preserves string ApiError code and validates optional code shapes', () => {
    expect(
      isApiErrorInfo({
        code: 'PASSWORD_CHANGE_REQUIRED',
        message: 'Cần đổi mật khẩu.',
        fields: null,
      }),
    ).toBe(true);
    expect(isApiErrorInfo({ message: 'Lỗi chung' })).toBe(true);
    expect(isApiErrorInfo({ code: 123, message: 'Không hợp lệ' })).toBe(false);
    expect(isApiErrorInfo({ code: null, message: 'Không hợp lệ' })).toBe(false);

    try {
      unwrapApiResponse({
        status: 403,
        data: {
          code: 'PASSWORD_CHANGE_REQUIRED',
          message: 'Tài khoản phải đổi mật khẩu.',
          fields: null,
        },
      });
      throw new Error('Expected unwrapApiResponse to throw');
    } catch (error) {
      expect(error).toBeInstanceOf(ApiRequestError);
      const apiErr = error as ApiRequestError;
      expect(apiErr.status).toBe(403);
      expect(apiErr.apiError?.code).toBe('PASSWORD_CHANGE_REQUIRED');
    }
  });

  it('wraps fetch network TypeError rejections in ApiNetworkError', async () => {
    const fetchImplementation: typeof fetch = async () => {
      throw new TypeError('Failed to fetch');
    };
    const webFetch = createAuthenticatedWebFetch(() => undefined, fetchImplementation);

    await expect(webFetch('/api/v1/auth/login', { method: 'POST' })).rejects.toThrowError(
      ApiNetworkError,
    );
    await expect(webFetch('/api/v1/auth/login', { method: 'POST' })).rejects.toThrowError(
      'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
    );
  });
});
