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

import { unwrapApiResponse } from './errors';

export async function loginWeb(payload: LoginRequest): Promise<MeResponse> {
  const result: LoginResponse = unwrapApiResponse(await login(payload));
  return {
    id: result.id,
    username: result.username,
    fullName: result.fullName,
    role: result.role,
    mustChangePassword: result.mustChangePassword,
  };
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
