import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { loginWeb } from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { LoginPage } from './LoginPage';

vi.mock('../api/auth', () => ({
  loginWeb: vi.fn(),
}));

const mockedLoginWeb = vi.mocked(loginWeb);

function renderLoginPage(queryClient?: QueryClient) {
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
      <MemoryRouter initialEntries={['/login']}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/" element={<div>Trang chủ đã vào</div>} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('LoginPage', () => {
  beforeEach(() => {
    mockedLoginWeb.mockReset();
  });

  it('renders login card and toggles password visibility', () => {
    renderLoginPage();

    expect(
      screen.getByRole('heading', { name: 'WRMS · Phường Hòa Xuân' }),
    ).toBeInTheDocument();
    const passwordInput = screen.getByLabelText('Mật khẩu') as HTMLInputElement;
    expect(passwordInput.type).toBe('password');

    fireEvent.click(screen.getByRole('button', { name: 'Hiện mật khẩu' }));
    expect(passwordInput.type).toBe('text');

    fireEvent.click(screen.getByRole('button', { name: 'Ẩn mật khẩu' }));
    expect(passwordInput.type).toBe('password');
  });

  it('validates empty username and whitespace-only password locally and focuses the invalid input', async () => {
    renderLoginPage();

    const usernameInput = screen.getByLabelText(
      'Tên đăng nhập',
    ) as HTMLInputElement;
    const passwordInput = screen.getByLabelText('Mật khẩu') as HTMLInputElement;

    fireEvent.change(usernameInput, { target: { value: '   ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Vui lòng nhập tên đăng nhập.',
    );
    await waitFor(() => {
      expect(usernameInput).toHaveFocus();
    });

    fireEvent.change(usernameInput, { target: { value: 'ward.officer' } });
    fireEvent.change(passwordInput, { target: { value: '    ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Vui lòng nhập mật khẩu.',
    );
    await waitFor(() => {
      expect(passwordInput).toHaveFocus();
    });
    expect(mockedLoginWeb).not.toHaveBeenCalled();
  });

  it('keeps username, clears password, focuses password input, and sets aria attributes on server error', async () => {
    mockedLoginWeb.mockRejectedValueOnce(
      new ApiRequestError(403, {
        message: 'Tài khoản Cán bộ phòng ban dùng app mobile, không dùng trên nền tảng này.',
      }),
    );

    renderLoginPage();

    const usernameInput = screen.getByLabelText(
      'Tên đăng nhập',
    ) as HTMLInputElement;
    const passwordInput = screen.getByLabelText('Mật khẩu') as HTMLInputElement;

    fireEvent.change(usernameInput, { target: { value: 'assignee.demo' } });
    fireEvent.change(passwordInput, { target: { value: 'test-only-secret-fixture' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    const alert = await screen.findByRole('alert');
    expect(alert).toHaveTextContent('app mobile');
    expect(usernameInput.value).toBe('assignee.demo');
    expect(passwordInput.value).toBe('');
    expect(passwordInput).toHaveAttribute('aria-invalid', 'true');
    expect(passwordInput).toHaveAttribute('aria-describedby', 'login-error');

    await waitFor(() => {
      expect(passwordInput).toHaveFocus();
    });
  });

  it('clears stale queries from previous user before caching me and navigating to home', async () => {
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    queryClient.setQueryData(['client-config'], { role: 'WARD_LEADER' });

    const me = {
      id: '11111111-1111-1111-1111-111111111111',
      username: 'ward.officer',
      fullName: 'Nguyễn Văn A',
      role: 'WARD_OFFICER' as const,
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
    mockedLoginWeb.mockResolvedValueOnce(me);

    renderLoginPage(queryClient);

    fireEvent.change(screen.getByLabelText('Tên đăng nhập'), {
      target: { value: '  ward.officer  ' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu'), {
      target: { value: 'test-only-login-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    expect(await screen.findByText('Trang chủ đã vào')).toBeInTheDocument();
    expect(mockedLoginWeb).toHaveBeenCalledWith({
      username: 'ward.officer',
      password: 'test-only-login-fixture',
    });
    expect(queryClient.getQueryData(['client-config'])).toBeUndefined();
    expect(queryClient.getQueryData(['me'])).toEqual(me);
  });

  it('distinguishes ApiNetworkError from unexpected coding TypeError bugs', async () => {
    mockedLoginWeb.mockRejectedValueOnce(new ApiNetworkError(new TypeError('Failed to fetch')));
    mockedLoginWeb.mockRejectedValueOnce(new TypeError('Cannot read properties of undefined'));

    renderLoginPage();

    fireEvent.change(screen.getByLabelText('Tên đăng nhập'), {
      target: { value: 'ward.officer' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu'), {
      target: { value: 'test-only-login-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
    );

    fireEvent.change(screen.getByLabelText('Mật khẩu'), {
      target: { value: 'test-only-login-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    const secondAlert = await screen.findByRole('alert');
    expect(secondAlert).toHaveTextContent(
      'Đăng nhập không thành công. Vui lòng thử lại.',
    );
    expect(secondAlert).not.toHaveTextContent('Không thể kết nối đến máy chủ');
  });

  it('does not show login failure if post-login cache update throws after loginWeb resolves', async () => {
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    vi.spyOn(queryClient, 'setQueryData').mockImplementationOnce(() => {
      throw new Error('cache write failed');
    });

    mockedLoginWeb.mockResolvedValueOnce({
      id: '11111111-1111-1111-1111-111111111111',
      username: 'ward.officer',
      fullName: 'Nguyễn Văn A',
      role: 'WARD_OFFICER',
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

    renderLoginPage(queryClient);

    const passwordInput = screen.getByLabelText('Mật khẩu') as HTMLInputElement;
    fireEvent.change(screen.getByLabelText('Tên đăng nhập'), {
      target: { value: 'ward.officer' },
    });
    fireEvent.change(passwordInput, {
      target: { value: 'test-only-login-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đăng nhập' }));

    expect(await screen.findByText('Trang chủ đã vào')).toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    expect(passwordInput.value).toBe('test-only-login-fixture');
  });
});
