import { useQuery } from '@tanstack/react-query';
import { Result, Spin } from 'antd';
import { createBrowserRouter } from 'react-router';

import { fetchClientConfig } from '../api/config';
import { ApiErrorPanel } from '../components/ApiErrorPanel';
import { LoginPage } from '../pages/LoginPage';
import { RoleRouteTree } from './RoleRouteTree';
import { isWebRole } from './roles';

function RoleAwareApp() {
  const configQuery = useQuery({
    queryKey: ['client-config'],
    queryFn: fetchClientConfig,
  });

  if (configQuery.isPending) {
    return (
      <main className="loading-page" aria-label="Đang tải cấu hình">
        <Spin size="large" />
      </main>
    );
  }

  if (configQuery.isError) {
    return (
      <main className="error-page">
        <ApiErrorPanel error={configQuery.error} />
      </main>
    );
  }

  if (!isWebRole(configQuery.data.role)) {
    return (
      <Result
        status="403"
        title="Không thể sử dụng phiên này trên web"
        subTitle="Vui lòng đăng nhập bằng nền tảng dành cho vai trò của bạn."
      />
    );
  }

  return (
    <RoleRouteTree role={configQuery.data.role} config={configQuery.data} />
  );
}

export const router = createBrowserRouter([
  { path: '/login', element: <LoginPage /> },
  { path: '*', element: <RoleAwareApp /> },
]);
