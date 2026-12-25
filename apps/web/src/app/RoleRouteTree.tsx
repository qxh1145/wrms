import { useRoutes, type RouteObject } from 'react-router';
import type { ConfigProjectionResponse } from '@cfrms/api-client';

import type { MeProfile } from '../api/auth';
import { roleScreenRegistry, type WebRole, type WebScreen } from './roles';
import { AppShell } from '../layout/AppShell';
import { AboutPage } from '../pages/AboutPage';
import { NotFoundPage } from '../pages/NotFoundPage';
import { ProfilePage } from '../pages/ProfilePage';

type DeploymentConfig = Pick<
  ConfigProjectionResponse,
  'sourceUrl' | 'commit'
>;

type ShellUser = Pick<MeProfile, 'fullName' | 'username' | 'avatarUrl'>;

interface RoleRouteTreeProps {
  role: WebRole;
  config: DeploymentConfig;
  screens?: readonly WebScreen[];
  user?: ShellUser;
  onLogout?: () => void | Promise<void>;
}

export function RoleRouteTree({
  role,
  config,
  screens = roleScreenRegistry[role],
  user,
  onLogout,
}: RoleRouteTreeProps) {
  const screenRoutes: RouteObject[] = screens.map((screen) => {
    const childPath = screen.path.replace(/^\/+/, '');
    return childPath
      ? { path: childPath, element: screen.element }
      : { index: true, element: screen.element };
  });
  const routes: RouteObject[] = [
    {
      path: '/',
      element: (
        <AppShell role={role} screens={screens} user={user} onLogout={onLogout} />
      ),
      children: [
        ...screenRoutes,
        { path: 'profile', element: <ProfilePage /> },
        { path: 'about', element: <AboutPage config={config} /> },
        { path: '*', element: <NotFoundPage /> },
      ],
    },
  ];

  return useRoutes(routes);
}
