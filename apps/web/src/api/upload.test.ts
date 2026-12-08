import { clearHttpAdapter } from '@cfrms/api-client';
import { afterEach, describe, expect, it } from 'vitest';

import { initializeWebApi } from './client';
import { ApiRequestError } from './errors';
import { uploadImage } from './upload';

describe('uploadImage', () => {
  afterEach(() => {
    clearHttpAdapter();
  });

  it('uploads one multipart file with the selected source and shell header', async () => {
    let request:
      | { input: RequestInfo | URL; init?: RequestInit }
      | undefined;
    const fetchImplementation: typeof fetch = async (input, init) => {
      request = { input, init };
      return new Response(JSON.stringify({ uploadId: 'upload-123' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    };
    initializeWebApi(() => undefined, fetchImplementation);

    const file = new File(['image-bytes'], 'photo.png', {
      type: 'image/png',
    });
    const uploadId = await uploadImage(file, 'WEB_CAPTURE');

    expect(uploadId).toBe('upload-123');
    expect(request?.input).toBe('/api/v1/uploads?source=WEB_CAPTURE');
    expect(request?.init?.method).toBe('POST');
    expect(request?.init?.credentials).toBe('include');
    expect(new Headers(request?.init?.headers).get('X-Client')).toBe('web');
    expect(new Headers(request?.init?.headers).has('Content-Type')).toBe(false);
    expect(request?.init?.body).toBeInstanceOf(FormData);

    const body = request?.init?.body;
    if (!(body instanceof FormData)) {
      throw new Error('Expected a multipart form body.');
    }
    expect(Array.from(body.keys())).toEqual(['file']);
    const uploadedFile = body.get('file');
    expect(uploadedFile).toBeInstanceOf(File);
    if (!(uploadedFile instanceof File)) {
      throw new Error('Expected one uploaded file.');
    }
    expect(uploadedFile.name).toBe('photo.png');
  });

  it('throws ApiRequestError on non-JSON upload error responses', async () => {
    const fetchImplementation: typeof fetch = async () =>
      new Response('Request Entity Too Large', {
        status: 413,
        headers: { 'Content-Type': 'text/plain' },
      });
    initializeWebApi(() => undefined, fetchImplementation);

    const file = new File(['image-bytes'], 'large.png', { type: 'image/png' });
    await expect(uploadImage(file, 'LIBRARY')).rejects.toMatchObject({
      name: 'ApiRequestError',
      status: 413,
    } satisfies Partial<ApiRequestError>);
  });
});
