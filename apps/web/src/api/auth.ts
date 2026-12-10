import {
  changePassword as changePasswordRequest,
  getMe,
  login,
  logout,
  type ChangePasswordRequest,
  type LoginRequest,
  type MeResponse,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export async function loginWeb(payload: LoginRequest): Promise<MeResponse> {
  return unwrapApiResponse(await login(payload));
}

export async function logoutWeb(): Promise<void> {
  unwrapApiResponse(await logout());
}

export async function fetchMe(): Promise<MeResponse> {
  return unwrapApiResponse(await getMe());
}

export async function changePassword(
  payload: ChangePasswordRequest,
): Promise<void> {
  unwrapApiResponse(await changePasswordRequest(payload));
}
