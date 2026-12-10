import { useEffect, useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Button, Result, Space, Spin } from 'antd';
import { Navigate, createBrowserRouter, useNavigate } from 'react-router';
import type { MeResponse } from '@cfrms/api-client';

import { fetchMe, logoutWeb } from '../api/auth';
import { fetchClientConfig } from '../api/config';
import { ApiRequestError } from '../api/errors';
import { ApiErrorPanel } from '../components/ApiErrorPanel';
import { ChangePasswordPage } from '../pages/ChangePasswordPage';
import { LoginPage } from '../pages/LoginPage';
import { RoleRouteTree } from './RoleRouteTree';
import { isWebRole } from './roles';

export function RoleAwareApp() {
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const meQuery = useQuery({
    queryKey: ['me'],
    queryFn: fetchMe,
  });

  const canLoadWorkspace =
    meQuery.data !== undefined &&
    !meQuery.data.mustChangePassword &&
    isWebRole(meQuery.data.role);

  const configQuery = useQuery({
    queryKey: ['client-config'],
    queryFn: fetchClientConfig,
    enabled: canLoadWorkspace,
  });

  const isConfigPasswordChangeRequired =
    configQuery.isError &&
    configQuery.error instanceof ApiRequestError &&
    configQuery.error.status === 403 &&
    configQuery.error.apiError?.code === 'PASSWORD_CHANGE_REQUIRED';

  const [reconciledConfigErrorAt, setReconciledConfigErrorAt] = useState<
    number | null
  >(null);

  useEffect(() => {
    if (
      !isConfigPasswordChangeRequired ||
      reconciledConfigErrorAt === configQuery.errorUpdatedAt
    ) {
      return;
    }
    const targetErrorAt = configQuery.errorUpdatedAt;
    let cancelled = false;
    void queryClient.invalidateQueries({ queryKey: ['me'] }).finally(() => {
      if (!cancelled) {
        setReconciledConfigErrorAt(targetErrorAt);
      }
    });
    return () => {
      cancelled = true;
    };
  }, [
    isConfigPasswordChangeRequired,
    reconciledConfigErrorAt,
    configQuery.errorUpdatedAt,
    queryClient,
  ]);

  const showPasswordGateReconcilingSpinner =
    isConfigPasswordChangeRequired &&
    (meQuery.isFetching ||
      configQuery.isFetching ||
      reconciledConfigErrorAt !== configQuery.errorUpdatedAt);

  async function handleLogout() {
    try {
      await logoutWeb();
    } catch {
      // Clear client session state even if server session already expired.
    } finally {
      await queryClient.cancelQueries();
      queryClient.clear();
      void navigate('/login', { replace: true });
    }
  }

  function handlePasswordChanged() {
    queryClient.setQueryData<MeResponse>(['me'], (current) =>
      current ? { ...current, mustChangePassword: false } : current,
    );
    void queryClient.invalidateQueries({ queryKey: ['me'] });
    void queryClient.invalidateQueries({ queryKey: ['client-config'] });
  }

  if (meQuery.isPending) {
    return (
      <main className="loading-page" aria-label="Đang tải thông tin tài khoản">
        <Spin size="large" />
      </main>
    );
  }

  if (meQuery.isError) {
    if (
      meQuery.error instanceof ApiRequestError &&
      meQuery.error.status === 401
    ) {
      return <Navigate to="/login" replace />;
    }
    return (
      <main className="error-page">
        <Space direction="vertical" size="middle">
          <ApiErrorPanel error={meQuery.error} />
          <Space>
            <Button onClick={() => void meQuery.refetch()}>Thử lại</Button>
            <Button
              type="primary"
              onClick={() => {
                queryClient.clear();
                void navigate('/login', { replace: true });
              }}
            >
              Về trang đăng nhập
            </Button>
          </Space>
        </Space>
      </main>
    );
  }

  if (!isWebRole(meQuery.data.role)) {
    return (
      <Result
        status="403"
        title="Không thể sử dụng phiên này trên web"
        subTitle="Vui lòng đăng nhập bằng nền tảng dành cho vai trò của bạn."
        extra={
          <Button type="primary" onClick={() => void handleLogout()}>
            Đăng xuất
          </Button>
        }
      />
    );
  }

  if (meQuery.data.mustChangePassword) {
    return (
      <ChangePasswordPage
        onPasswordChanged={handlePasswordChanged}
        onLogout={handleLogout}
      />
    );
  }

  if (configQuery.isPending) {
    return (
      <main className="loading-page" aria-label="Đang tải cấu hình">
        <Spin size="large" />
      </main>
    );
  }

  if (configQuery.isError) {
    if (
      configQuery.error instanceof ApiRequestError &&
      configQuery.error.status === 401
    ) {
      return <Navigate to="/login" replace />;
    }
    if (showPasswordGateReconcilingSpinner) {
      return (
        <main className="loading-page" aria-label="Đang cập nhật phiên làm việc">
          <Spin size="large" />
        </main>
      );
    }
    return (
      <main className="error-page">
        <Space direction="vertical" size="middle">
          <ApiErrorPanel error={configQuery.error} />
          <Space>
            <Button
              onClick={() => {
                void queryClient.invalidateQueries({ queryKey: ['me'] });
                void configQuery.refetch();
              }}
            >
              Thử lại
            </Button>
            <Button type="primary" onClick={() => void handleLogout()}>
              Đăng xuất
            </Button>
          </Space>
        </Space>
      </main>
    );
  }

  return (
    <RoleRouteTree
      role={meQuery.data.role}
      config={configQuery.data}
      user={meQuery.data}
      onLogout={handleLogout}
    />
  );
}

export const router = createBrowserRouter([
  { path: '/login', element: <LoginPage /> },
  { path: '*', element: <RoleAwareApp /> },
]);
