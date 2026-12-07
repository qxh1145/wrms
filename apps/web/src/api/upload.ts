import type { UploadResponse } from '@cfrms/api-client';

import { getAuthenticatedWebFetch } from './client';
import { ApiRequestError, isApiErrorInfo, isRecordValue } from './errors';
import { parseResponseBody } from './http';

export type UploadImageSource = 'WEB_CAPTURE' | 'LIBRARY';

function isUploadResponse(value: unknown): value is UploadResponse {
  return isRecordValue(value) && typeof value.uploadId === 'string';
}

export async function uploadImage(
  file: File,
  source: UploadImageSource,
): Promise<string> {
  const body = new FormData();
  body.append('file', file);

  const query = new URLSearchParams({ source });
  const response = await getAuthenticatedWebFetch()(
    `/api/v1/uploads?${query.toString()}`,
    {
      method: 'POST',
      headers: { Accept: 'application/json' },
      body,
    },
  );
  const payload = await parseResponseBody(response);

  if (!response.ok) {
    throw new ApiRequestError(
      response.status,
      isApiErrorInfo(payload) ? payload : undefined,
    );
  }

  if (!isUploadResponse(payload)) {
    throw new TypeError('Upload response did not contain an uploadId.');
  }

  return payload.uploadId;
}
