import {
  listAdminAccountEvents as listAdminAccountEventsRequest,
  listOfficerAccountEvents as listOfficerAccountEventsRequest,
  type AdminAccountEventResponse,
  type HistoryActorType,
  type HistoryEventType,
  type OfficerAccountEventResponse,
  type PageResultAdminAccountEventResponse,
  type PageResultOfficerAccountEventResponse,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export type {
  AdminAccountEventResponse,
  HistoryActorType,
  HistoryEventType,
  OfficerAccountEventResponse,
  PageResultAdminAccountEventResponse,
  PageResultOfficerAccountEventResponse,
};

export type AccountEventItem =
  | AdminAccountEventResponse
  | OfficerAccountEventResponse;

export interface AccountEventPageResult {
  page: number;
  pageSize: number;
  items: AccountEventItem[];
  total: number;
}

export const ACCOUNT_EVENT_TYPE_LABELS: Partial<Record<HistoryEventType, string>> = {
  INITIAL_ADMIN_CREATED: 'Khởi tạo Admin đầu tiên',
  ACCOUNT_CREATED: 'Tạo tài khoản',
  ACCOUNT_UPDATED: 'Cập nhật tài khoản',
  ACCOUNT_LOCKED: 'Khóa tài khoản',
  ACCOUNT_UNLOCKED: 'Mở khóa tài khoản',
  ACCOUNT_PASSWORD_RESET: 'Đặt lại mật khẩu',
  ACCOUNT_PROFILE_UPDATED: 'Cập nhật hồ sơ cá nhân',
  ACCOUNT_ACTION: 'Thao tác tài khoản',
};

export const HISTORY_ACTOR_TYPE_LABELS: Record<HistoryActorType, string> = {
  USER: 'Tài khoản',
  SYSTEM: 'Hệ thống',
  AI: 'AI',
};

export async function fetchAdminAccountEvents(params: {
  page: number;
  pageSize: number;
}): Promise<AccountEventPageResult> {
  return unwrapApiResponse(await listAdminAccountEventsRequest(params));
}

export async function fetchOfficerAccountEvents(params: {
  page: number;
  pageSize: number;
}): Promise<AccountEventPageResult> {
  return unwrapApiResponse(await listOfficerAccountEventsRequest(params));
}
