import {
  changePassword as changePasswordRequest,
  getMe,
  login,
  logout,
  type ChangePasswordRequest,
  type LoginRequest,
  type LoginResponse,
  type MeResponse,
} from '@cfrms/api-client';

import { getAuthenticatedWebFetch } from './client';
import { ApiRequestError, isApiErrorInfo, isRecordValue, unwrapApiResponse } from './errors';
import { parseResponseBody } from './http';

/**
 * Profile type generated from `contracts/openapi.json` via `@cfrms/api-client`.
 */
export type MeProfile = MeResponse;

export interface UpdateMePayload {
  fullName?: string;
  yearOfBirth?: number | null;
  phone?: string | null;
  email?: string | null;
}

async function parseMeResponse(response: Response): Promise<MeProfile> {
  const payload = await parseResponseBody(response);
  if (!response.ok) {
    throw new ApiRequestError(
      response.status,
      isApiErrorInfo(payload) ? payload : undefined,
    );
  }
  if (!isRecordValue(payload) || typeof payload.id !== 'string') {
    throw new ApiRequestError(response.status);
  }
  return payload as unknown as MeProfile;
}

export async function loginWeb(payload: LoginRequest): Promise<MeProfile> {
  const result: LoginResponse = unwrapApiResponse(await login(payload));
  return result.user;
}

export async function logoutWeb(): Promise<void> {
  unwrapApiResponse(await logout());
}

export async function fetchMe(): Promise<MeProfile> {
  return unwrapApiResponse(await getMe());
}

export async function updateMe(payload: UpdateMePayload): Promise<MeProfile> {
  const response = await getAuthenticatedWebFetch()('/api/v1/me', {
    method: 'PATCH',
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(payload),
  });
  return parseMeResponse(response);
}

export async function uploadMyAvatar(file: File): Promise<MeProfile> {
  const body = new FormData();
  body.append('file', file);
  const response = await getAuthenticatedWebFetch()('/api/v1/me/avatar', {
    method: 'POST',
    headers: { Accept: 'application/json' },
    body,
  });
  return parseMeResponse(response);
}

export async function deleteMyAvatar(): Promise<MeProfile> {
  const response = await getAuthenticatedWebFetch()('/api/v1/me/avatar', {
    method: 'DELETE',
    headers: { Accept: 'application/json' },
  });
  return parseMeResponse(response);
}

export async function changePassword(
  payload: ChangePasswordRequest,
): Promise<void> {
  unwrapApiResponse(await changePasswordRequest(payload));
}
