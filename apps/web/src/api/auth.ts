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
 * Extended profile type covering Story 1.7 fields while remaining compatible
 * both before and after regenerating `@cfrms/api-client` from OpenAPI.
 */
export type MeProfile = Omit<
  MeResponse,
  | 'unitId'
  | 'unitCode'
  | 'unitName'
  | 'position'
  | 'yearOfBirth'
  | 'dateOfBirth'
  | 'phone'
  | 'email'
  | 'avatarUrl'
> & {
  unitId?: string | null;
  unitCode?: string | null;
  unitName?: string | null;
  position?: string | null;
  yearOfBirth?: number | null;
  dateOfBirth?: string | null;
  phone?: string | null;
  email?: string | null;
  avatarUrl?: string | null;
};

export interface UpdateMePayload {
  fullName: string;
  dateOfBirth?: string | null;
  yearOfBirth?: number | null;
  phone: string | null;
  email: string | null;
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
  return payload as MeProfile;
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
