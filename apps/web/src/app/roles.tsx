import type { ReactNode } from 'react';

import { WorkspacePage } from '../pages/WorkspacePage';

export const webRoles = ['ADMIN', 'WARD_OFFICER', 'WARD_LEADER'] as const;

export type WebRole = (typeof webRoles)[number];

export interface WebScreen {
  path: string;
  label: string;
  element: ReactNode;
  inMenu?: boolean;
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
