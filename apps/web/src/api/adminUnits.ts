import {
  createAdminUnit as createAdminUnitRequest,
  getAdminUnit as getAdminUnitRequest,
  hideAdminUnit as hideAdminUnitRequest,
  listAdminUnits as listAdminUnitsRequest,
  unhideAdminUnit as unhideAdminUnitRequest,
  updateAdminUnit as updateAdminUnitRequest,
  type AdminCreateUnitRequest,
  type AdminUnitDetailsResponse,
  type AdminUnitManagementItem,
  type AdminUnitMemberResponse,
  type AdminUnitsManagementResponse,
  type AdminUpdateUnitRequest,
  type UnitMode,
  type UnitType,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export type {
  AdminCreateUnitRequest,
  AdminUnitDetailsResponse,
  AdminUnitManagementItem,
  AdminUnitMemberResponse,
  AdminUnitsManagementResponse,
  AdminUpdateUnitRequest,
  UnitMode,
  UnitType,
};

export interface UnitTypeOption {
  value: UnitType;
  label: string;
}

export interface UnitModeOption {
  value: UnitMode;
  label: string;
}

export const UNIT_TYPE_OPTIONS: readonly UnitTypeOption[] = [
  { value: 'SPECIALIZED_DEPARTMENT', label: 'Phòng chuyên môn' },
  { value: 'PUBLIC_SERVICE_UNIT', label: 'Đơn vị sự nghiệp' },
  { value: 'EXTERNAL_AGENCY', label: 'Ngoài UBND' },
];

export const UNIT_TYPE_LABELS: Record<UnitType, string> = {
  SPECIALIZED_DEPARTMENT: 'Phòng chuyên môn',
  PUBLIC_SERVICE_UNIT: 'Đơn vị sự nghiệp',
  EXTERNAL_AGENCY: 'Ngoài UBND',
};

export const UNIT_MODE_OPTIONS: readonly UnitModeOption[] = [
  { value: 'IN_SYSTEM', label: 'Trong hệ thống (IN_SYSTEM)' },
  { value: 'EXTERNAL', label: 'Phối hợp ngoài hệ thống (EXTERNAL)' },
];

export const UNIT_MODE_LABELS: Record<UnitMode, string> = {
  IN_SYSTEM: 'Trong hệ thống (IN_SYSTEM)',
  EXTERNAL: 'Ngoài hệ thống (EXTERNAL)',
};

export async function fetchAdminUnitManagementList(): Promise<AdminUnitManagementItem[]> {
  const response = unwrapApiResponse(await listAdminUnitsRequest());
  return response.items;
}

export async function fetchAdminUnitDetails(
  id: string,
): Promise<AdminUnitDetailsResponse> {
  return unwrapApiResponse(await getAdminUnitRequest(id));
}

export async function createAdminUnit(
  payload: AdminCreateUnitRequest,
): Promise<void> {
  unwrapApiResponse(await createAdminUnitRequest(payload));
}

export async function updateAdminUnit(
  id: string,
  payload: AdminUpdateUnitRequest,
): Promise<void> {
  unwrapApiResponse(await updateAdminUnitRequest(id, payload));
}

export async function hideAdminUnit(id: string): Promise<void> {
  unwrapApiResponse(await hideAdminUnitRequest(id));
}

export async function unhideAdminUnit(id: string): Promise<void> {
  unwrapApiResponse(await unhideAdminUnitRequest(id));
}
