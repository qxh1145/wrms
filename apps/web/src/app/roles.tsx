import type { ReactNode } from 'react';

import { AdminCatalogPage } from '../pages/AdminCatalogPage';
import { AdminSettingsPage } from '../pages/AdminSettingsPage';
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
      path: 'admin/catalog',
      label: 'Danh mục',
      menuGroup: 'Quản trị',
      element: <AdminCatalogPage />,
    },
    {
      path: 'admin/units',
      label: 'Đơn vị xử lý',
      menuGroup: 'Quản trị',
      element: <AdminUnitsPage />,
    },
    {
      path: 'admin/settings',
      label: 'Cấu hình hệ thống',
      menuGroup: 'Quản trị',
      element: <AdminSettingsPage />,
    },
  ],
  WARD_OFFICER: [
    {
      path: '',
      label: 'Trang chủ',
      element: <WorkspacePage role="WARD_OFFICER" />,
    },
  ],
  WARD_LEADER: [
    {
      path: '',
      label: 'Trang chủ',
      element: <WorkspacePage role="WARD_LEADER" />,
    },
  ],
};

export function isWebRole(role: string): role is WebRole {
  return webRoles.some((supportedRole) => supportedRole === role);
}
