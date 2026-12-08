import { useRoutes, type RouteObject } from 'react-router';
import type { ConfigProjectionResponse } from '@cfrms/api-client';

import { roleScreenRegistry, type WebRole, type WebScreen } from './roles';
import { AppShell } from '../layout/AppShell';
import { AboutPage } from '../pages/AboutPage';
import { NotFoundPage } from '../pages/NotFoundPage';

type DeploymentConfig = Pick<
  ConfigProjectionResponse,
  'sourceUrl' | 'commit'
>;

interface RoleRouteTreeProps {
  role: WebRole;
  config: DeploymentConfig;
  screens?: readonly WebScreen[];
}

export function RoleRouteTree({
  role,
  config,
  screens = roleScreenRegistry[role],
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
      element: <AppShell role={role} screens={screens} />,
      children: [
        ...screenRoutes,
        { path: 'about', element: <AboutPage config={config} /> },
        { path: '*', element: <NotFoundPage /> },
      ],
    },
  ];

  return useRoutes(routes);
}
