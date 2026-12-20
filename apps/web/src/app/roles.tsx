import type { ReactNode } from 'react';

import { AccountEventsPage } from '../pages/AccountEventsPage';
import { AdminUnitsPage } from '../pages/AdminUnitsPage';
import { AdminUsersPage } from '../pages/AdminUsersPage';
import { WorkspacePage } from '../pages/WorkspacePage';

export const webRoles = ['ADMIN', 'WARD_OFFICER', 'WARD_LEADER'] as const;

export type WebRole = (typeof webRoles)[number];

export interface WebScreen {
  path: string;
  label: string;
  element: ReactNode;
  inMenu?: boolean;
  menuGroup?: string;
}

export const webRoleLabels: Record<WebRole, string> = {
  ADMIN: 'Admin',
  WARD_OFFICER: 'Cán bộ phường',
  WARD_LEADER: 'Lãnh đạo · Chỉ xem',
};

export const roleScreenRegistry: Record<WebRole, readonly WebScreen[]> = {
  ADMIN: [
    {
      path: '',
      label: 'Trang chủ',
      element: <WorkspacePage role="ADMIN" />,
    },
    {
      path: 'admin/users',
      label: 'Tài khoản',
      menuGroup: 'Quản trị',
      element: <AdminUsersPage />,
    },
    {
      path: 'admin/units',
      label: 'Đơn vị xử lý',
      menuGroup: 'Quản trị',
      element: <AdminUnitsPage />,
    },
    {
      path: 'admin/account-events',
      label: 'Nhật ký tài khoản',
      menuGroup: 'Quản trị',
      element: <AccountEventsPage scope="admin" />,
    },
  ],
  WARD_OFFICER: [
    {
      path: '',
      label: 'Trang chủ',
      element: <WorkspacePage role="WARD_OFFICER" />,
    },
    {
      path: 'officer/account-events',
      label: 'Nhật ký tài khoản',
      element: <AccountEventsPage scope="officer" />,
    },
  ],
  WARD_LEADER: [
    {
      path: '',
      label: 'Trang chủ',
      element: <WorkspacePage role="WARD_LEADER" />,
    },
    {
      path: 'officer/account-events',
      label: 'Nhật ký tài khoản',
      element: <AccountEventsPage scope="officer" />,
    },
  ],
};

export function isWebRole(role: string): role is WebRole {
  return webRoles.some((supportedRole) => supportedRole === role);
}
