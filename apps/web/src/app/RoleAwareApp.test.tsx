import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { changePassword, fetchMe, logoutWeb } from '../api/auth';
import { fetchClientConfig } from '../api/config';
import { ApiRequestError } from '../api/errors';
import { RoleAwareApp } from './router';

vi.mock('../api/auth', () => ({
  fetchMe: vi.fn(),
  logoutWeb: vi.fn(),
  changePassword: vi.fn(),
  loginWeb: vi.fn(),
}));

vi.mock('../api/config', () => ({
  fetchClientConfig: vi.fn(),
}));

const mockedFetchMe = vi.mocked(fetchMe);
const mockedLogoutWeb = vi.mocked(logoutWeb);
const mockedChangePassword = vi.mocked(changePassword);
const mockedFetchClientConfig = vi.mocked(fetchClientConfig);

function createTestConfig(role: 'ADMIN' | 'WARD_OFFICER' | 'WARD_LEADER') {
  return {
    role,
    sourceUrl: 'https://example.test/wrms',
    commit: 'abc1234',
    timezone: 'Asia/Ho_Chi_Minh',
    maxPhotosPerReport: 5,
    maxUploadSizeMb: 10,
    minMobileAppVersion: role === 'ADMIN' ? '0.1.0' : null,
    defaultProcessingWorkingDays: 10,
    nightWindowStart: '22:00',
    nightWindowEnd: '06:00',
    duplicateRadiusMeters: 100,
    holidays: [],
    compensatoryWorkdays: [],
    retentionYears: role === 'ADMIN' ? 5 : null,
    boundary: { type: 'FeatureCollection', features: [] },
  };
}

function renderRoleAwareApp(initialPath = '/', queryClient?: QueryClient) {
  const client =
    queryClient ??
    new QueryClient({
      defaultOptions: {
        queries: { retry: false },
        mutations: { retry: false },
      },
    });

  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter initialEntries={[initialPath]}>
        <Routes>
          <Route path="/login" element={<div>Màn hình đăng nhập</div>} />
          <Route path="*" element={<RoleAwareApp />} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('RoleAwareApp auth and forced password-change gate', () => {
  beforeEach(() => {
    mockedFetchMe.mockReset();
    mockedLogoutWeb.mockReset();
    mockedChangePassword.mockReset();
    mockedFetchClientConfig.mockReset();
  });

  it('shows only ChangePasswordPage without calling config when mustChangePassword is true, then enters workspace', async () => {
    const initialAdmin = {
      id: '11111111-1111-1111-1111-111111111111',
      username: 'admin',
      fullName: 'Quản trị viên',
      role: 'ADMIN' as const,
      mustChangePassword: true,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    };
    const updatedAdmin = { ...initialAdmin, mustChangePassword: false };

    mockedFetchMe
      .mockResolvedValueOnce(initialAdmin)
      .mockResolvedValueOnce(updatedAdmin);
    mockedChangePassword.mockResolvedValueOnce(undefined);
    mockedFetchClientConfig.mockResolvedValue(createTestConfig('ADMIN'));

    renderRoleAwareApp();

    expect(
      await screen.findByRole('heading', { name: 'Đổi mật khẩu' }),
    ).toBeInTheDocument();
    expect(screen.queryByRole('menu')).not.toBeInTheDocument();
    expect(mockedFetchClientConfig).not.toHaveBeenCalled();

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-temp-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-final-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'test-only-final-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByRole('menu')).toBeInTheDocument();
    expect(screen.getByText('Quản trị viên')).toBeInTheDocument();
    expect(mockedChangePassword).toHaveBeenCalledWith({
      currentPassword: 'test-only-temp-fixture',
      newPassword: 'test-only-final-fixture',
    });
    expect(mockedFetchClientConfig).toHaveBeenCalled();
  });

  it('allows logging out from ChangePasswordPage even if mustChangePassword is true', async () => {
    mockedFetchMe.mockResolvedValueOnce({
      id: '11111111-1111-1111-1111-111111111111',
      username: 'admin',
      fullName: 'Quản trị viên',
      role: 'ADMIN',
      mustChangePassword: true,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    });
    mockedLogoutWeb.mockResolvedValueOnce(undefined);

    renderRoleAwareApp();

    const logoutButton = await screen.findByRole('button', {
      name: 'Đăng xuất',
    });
    fireEvent.click(logoutButton);

    await waitFor(() => {
      expect(mockedLogoutWeb).toHaveBeenCalledTimes(1);
    });
    expect(
      await screen.findByText('Màn hình đăng nhập'),
    ).toBeInTheDocument();
  });

  it('logs out cleanly from AppShell and still clears cache/navigates even if logoutWeb rejects', async () => {
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    mockedFetchMe.mockResolvedValueOnce({
      id: '22222222-2222-2222-2222-222222222222',
      username: 'leader',
      fullName: 'Lãnh đạo Phường',
      role: 'WARD_LEADER',
      mustChangePassword: false,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    });
    mockedFetchClientConfig.mockResolvedValueOnce(
      createTestConfig('WARD_LEADER'),
    );
    mockedLogoutWeb.mockRejectedValueOnce(new Error('session already expired'));

    renderRoleAwareApp('/', queryClient);

    expect(await screen.findByText('Lãnh đạo · Chỉ xem')).toBeInTheDocument();
    expect(screen.getByText('Lãnh đạo Phường')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Tài khoản Lãnh đạo Phường' }));
    fireEvent.click(await screen.findByRole('menuitem', { name: 'Đăng xuất' }));

    await waitFor(() => {
      expect(mockedLogoutWeb).toHaveBeenCalledTimes(1);
    });
    expect(
      await screen.findByText('Màn hình đăng nhập'),
    ).toBeInTheDocument();
    expect(queryClient.getQueryData(['me'])).toBeUndefined();
  });

  it('redirects to /login when /me fails with 401', async () => {
    mockedFetchMe.mockRejectedValueOnce(
      new ApiRequestError(401, { message: 'Bạn chưa đăng nhập.' }),
    );

    renderRoleAwareApp();

    expect(
      await screen.findByText('Màn hình đăng nhập'),
    ).toBeInTheDocument();
  });

  it('refreshes /me and switches to ChangePasswordPage when /config returns 403 PASSWORD_CHANGE_REQUIRED', async () => {
    const activeAdmin = {
      id: '33333333-3333-3333-3333-333333333333',
      username: 'admin',
      fullName: 'Quản trị viên',
      role: 'ADMIN' as const,
      mustChangePassword: false,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    };

    let resolveRefetch!: (value: typeof activeAdmin) => void;
    const deferredRefetch = new Promise<typeof activeAdmin>((resolve) => {
      resolveRefetch = resolve;
    });

    mockedFetchMe
      .mockResolvedValueOnce(activeAdmin)
      .mockImplementationOnce(() => deferredRefetch);
    mockedFetchClientConfig.mockRejectedValueOnce(
      new ApiRequestError(403, {
        code: 'PASSWORD_CHANGE_REQUIRED',
        message: 'Tài khoản phải đổi mật khẩu trước khi tiếp tục.',
      }),
    );

    renderRoleAwareApp();

    expect(
      await screen.findByLabelText('Đang cập nhật phiên làm việc'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();

    resolveRefetch({ ...activeAdmin, mustChangePassword: true });

    expect(
      await screen.findByRole('heading', { name: 'Đổi mật khẩu' }),
    ).toBeInTheDocument();
    expect(mockedFetchMe).toHaveBeenCalledTimes(2);
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('shows ApiErrorPanel without refetching /me when /config fails with 403 FORBIDDEN', async () => {
    mockedFetchMe.mockResolvedValueOnce({
      id: '44444444-4444-4444-4444-444444444444',
      username: 'admin',
      fullName: 'Quản trị viên',
      role: 'ADMIN',
      mustChangePassword: false,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    });
    mockedFetchClientConfig.mockRejectedValueOnce(
      new ApiRequestError(403, {
        code: 'FORBIDDEN',
        message: 'Bạn không có quyền truy cập cấu hình.',
      }),
    );

    renderRoleAwareApp();

    expect(
      await screen.findByText('Bạn không có quyền truy cập cấu hình.'),
    ).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Đăng xuất' }),
    ).toBeInTheDocument();
    expect(mockedFetchMe).toHaveBeenCalledTimes(1);
  });

  it('falls back to ApiErrorPanel instead of spinning forever when /me still has mustChangePassword false', async () => {
    const activeAdmin = {
      id: '55555555-5555-5555-5555-555555555555',
      username: 'admin',
      fullName: 'Quản trị viên',
      role: 'ADMIN' as const,
      mustChangePassword: false,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      registeredAt: null,
    };

    mockedFetchMe
      .mockResolvedValueOnce(activeAdmin)
      .mockResolvedValueOnce(activeAdmin);
    mockedFetchClientConfig.mockRejectedValueOnce(
      new ApiRequestError(403, {
        code: 'PASSWORD_CHANGE_REQUIRED',
        message: 'Tài khoản phải đổi mật khẩu trước khi tiếp tục.',
      }),
    );

    renderRoleAwareApp();

    expect(
      await screen.findByText(
        'Tài khoản phải đổi mật khẩu trước khi tiếp tục.',
      ),
    ).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Đăng xuất' }),
    ).toBeInTheDocument();
    expect(mockedFetchMe).toHaveBeenCalledTimes(2);
  });
});
