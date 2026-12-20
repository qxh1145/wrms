import {
  createAdminUser as createAdminUserRequest,
  listAdminUnitAssignmentOptions as listAdminUnitAssignmentOptionsRequest,
  listAdminUsers as listAdminUsersRequest,
  lockAdminUser as lockAdminUserRequest,
  resetAdminUserPassword as resetAdminUserPasswordRequest,
  unlockAdminUser as unlockAdminUserRequest,
  updateAdminUser as updateAdminUserRequest,
  type AdminCreateUserRequest,
  type AdminResetPasswordRequest,
  type AdminUnitOptionResponse,
  type AdminUnitsResponse,
  type AdminUpdateUserRequest,
  type AdminUserResponse,
  type ListAdminUsersParams,
  type ListAdminUsersRole,
  type PageResultAdminUserResponse,
  type Role,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export type {
  AdminCreateUserRequest,
  AdminResetPasswordRequest,
  AdminUnitOptionResponse,
  AdminUnitsResponse,
  AdminUpdateUserRequest,
  AdminUserResponse,
  ListAdminUsersParams,
  ListAdminUsersRole,
  PageResultAdminUserResponse,
  Role,
};

export type StaffRole = Exclude<Role, 'RESIDENT'>;

export interface StaffRoleOption {
  value: StaffRole;
  label: string;
}

export const STAFF_ROLE_OPTIONS: readonly StaffRoleOption[] = [
  { value: 'WARD_OFFICER', label: 'Cán bộ phường' },
  { value: 'WARD_LEADER', label: 'Lãnh đạo' },
  { value: 'TASK_ASSIGNEE', label: 'Cán bộ phòng ban' },
  { value: 'ADMIN', label: 'Admin' },
];

export const STAFF_ROLE_LABELS: Record<Role, string> = {
  WARD_OFFICER: 'Cán bộ phường',
  WARD_LEADER: 'Lãnh đạo',
  TASK_ASSIGNEE: 'Cán bộ phòng ban',
  ADMIN: 'Admin',
  RESIDENT: 'Người dân',
};

export interface AdminUsersFilterQuery {
  role?: ListAdminUsersRole;
  unitId?: string;
  locked?: boolean;
  page: number;
  pageSize: number;
}

export async function fetchAdminUsers(
  filters: AdminUsersFilterQuery,
): Promise<PageResultAdminUserResponse> {
  const params: ListAdminUsersParams = {
    page: filters.page,
    pageSize: filters.pageSize,
  };
  if (filters.role) {
    params.role = filters.role;
  }
  if (filters.unitId) {
    params.unitId = filters.unitId;
  }
  if (filters.locked !== undefined) {
    params.locked = filters.locked;
  }
  return unwrapApiResponse(await listAdminUsersRequest(params));
}

export async function fetchAdminUnits(): Promise<AdminUnitOptionResponse[]> {
  const response = unwrapApiResponse(await listAdminUnitAssignmentOptionsRequest());
  return response.items;
}

export async function createAdminUser(
  payload: AdminCreateUserRequest,
): Promise<AdminUserResponse> {
  return unwrapApiResponse(await createAdminUserRequest(payload));
}

export async function updateAdminUser(
  id: string,
  payload: AdminUpdateUserRequest,
): Promise<AdminUserResponse> {
  return unwrapApiResponse(await updateAdminUserRequest(id, payload));
}

export async function lockAdminUser(id: string): Promise<AdminUserResponse> {
  return unwrapApiResponse(await lockAdminUserRequest(id));
}

export async function unlockAdminUser(id: string): Promise<AdminUserResponse> {
  return unwrapApiResponse(await unlockAdminUserRequest(id));
}

export async function resetAdminUserPassword(
  id: string,
  payload: AdminResetPasswordRequest,
): Promise<AdminUserResponse> {
  return unwrapApiResponse(await resetAdminUserPasswordRequest(id, payload));
}
