import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { changePassword } from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { ChangePasswordPage } from './ChangePasswordPage';

vi.mock('../api/auth', () => ({
  changePassword: vi.fn(),
}));

const mockedChangePassword = vi.mocked(changePassword);

describe('ChangePasswordPage', () => {
  beforeEach(() => {
    mockedChangePassword.mockReset();
  });

  it('renders forced password change form without navigation menu, supports toggles, and validates rules', async () => {
    const onPasswordChanged = vi.fn();
    const onLogout = vi.fn();

    render(
      <ChangePasswordPage
        onPasswordChanged={onPasswordChanged}
        onLogout={onLogout}
      />,
    );

    expect(
      screen.getByRole('heading', { name: 'Đổi mật khẩu' }),
    ).toBeInTheDocument();
    expect(
      screen.getByText('Tối thiểu 8 ký tự, khác mật khẩu hiện tại.'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('menu')).not.toBeInTheDocument();

    const confirmInput = screen.getByLabelText(
      'Nhập lại mật khẩu mới',
    ) as HTMLInputElement;
    expect(confirmInput.type).toBe('password');
    fireEvent.click(
      screen.getByRole('button', { name: 'Hiện nhập lại mật khẩu mới' }),
    );
    expect(confirmInput.type).toBe('text');

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-old-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-new-fixture' },
    });
    fireEvent.change(confirmInput, {
      target: { value: 'test-only-other-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    const errorEl = await screen.findByText(
      'Hai lần nhập mật khẩu mới chưa khớp.',
    );
    expect(errorEl).toBeInTheDocument();
    expect(confirmInput).toHaveAttribute('aria-invalid', 'true');
    expect(confirmInput).toHaveAttribute(
      'aria-describedby',
      'confirm-password-error',
    );
    await waitFor(() => {
      expect(confirmInput).toHaveFocus();
    });
    expect(mockedChangePassword).not.toHaveBeenCalled();
  });

  it('displays server field-level validation errors and focuses the first errored field', async () => {
    mockedChangePassword.mockRejectedValueOnce(
      new ApiRequestError(400, {
        message: 'Dữ liệu gửi lên không hợp lệ.',
        fields: [
          { field: 'currentPassword', message: 'Mật khẩu hiện tại không đúng.' },
        ],
      }),
    );

    render(
      <ChangePasswordPage onPasswordChanged={vi.fn()} onLogout={vi.fn()} />,
    );

    const currentInput = screen.getByLabelText(
      'Mật khẩu hiện tại',
    ) as HTMLInputElement;
    fireEvent.change(currentInput, {
      target: { value: 'test-only-wrong-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-valid-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'test-only-valid-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(
      await screen.findByText('Mật khẩu hiện tại không đúng.'),
    ).toBeInTheDocument();
    await waitFor(() => {
      expect(currentInput).toHaveFocus();
    });
  });

  it('invokes onPasswordChanged on submit success and onLogout when clicking logout', async () => {
    mockedChangePassword.mockResolvedValueOnce(undefined);
    const onPasswordChanged = vi.fn();
    const onLogout = vi.fn();

    render(
      <ChangePasswordPage
        onPasswordChanged={onPasswordChanged}
        onLogout={onLogout}
      />,
    );

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-old-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    await waitFor(() => {
      expect(mockedChangePassword).toHaveBeenCalledWith({
        currentPassword: 'test-only-old-fixture',
        newPassword: 'test-only-updated-fixture',
      });
      expect(onPasswordChanged).toHaveBeenCalledTimes(1);
    });

    fireEvent.click(screen.getByRole('button', { name: 'Đăng xuất' }));
    await waitFor(() => {
      expect(onLogout).toHaveBeenCalledTimes(1);
    });
  });

  it('distinguishes ApiNetworkError from unexpected coding TypeError bugs on submit', async () => {
    mockedChangePassword.mockRejectedValueOnce(
      new ApiNetworkError(new TypeError('Failed to fetch')),
    );
    mockedChangePassword.mockRejectedValueOnce(
      new TypeError('Cannot read properties of undefined'),
    );

    render(<ChangePasswordPage onPasswordChanged={vi.fn()} onLogout={vi.fn()} />);

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-old-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
    );

    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    const secondAlert = await screen.findByRole('alert');
    expect(secondAlert).toHaveTextContent(
      'Không thể đổi mật khẩu. Vui lòng thử lại.',
    );
    expect(secondAlert).not.toHaveTextContent('Không thể kết nối đến máy chủ');
  });

  it('catches logout rejections and falls back to non-blank message on empty server error', async () => {
    const onLogout = vi
      .fn()
      .mockRejectedValueOnce(new ApiNetworkError(new TypeError('Failed to fetch')));
    mockedChangePassword.mockRejectedValueOnce(
      new ApiRequestError(500, { message: '   ' }),
    );

    render(<ChangePasswordPage onPasswordChanged={vi.fn()} onLogout={onLogout} />);

    fireEvent.click(screen.getByRole('button', { name: 'Đăng xuất' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
    );

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-old-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'test-only-updated-fixture' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Không thể đổi mật khẩu. Vui lòng thử lại.',
    );
  });

  it('clears field error messages and aria-invalid immediately when the user edits the field', async () => {
    mockedChangePassword.mockRejectedValueOnce(
      new ApiRequestError(400, {
        message: 'Dữ liệu gửi lên không hợp lệ.',
        fields: [
          { field: 'currentPassword', message: 'Mật khẩu hiện tại không đúng.' },
        ],
      }),
    );

    render(<ChangePasswordPage onPasswordChanged={vi.fn()} onLogout={vi.fn()} />);

    const currentInput = screen.getByLabelText('Mật khẩu hiện tại');
    const newInput = screen.getByLabelText('Mật khẩu mới');
    const confirmInput = screen.getByLabelText('Nhập lại mật khẩu mới');

    fireEvent.change(currentInput, { target: { value: 'wrong-old-pw' } });
    fireEvent.change(newInput, { target: { value: 'valid-new-pw' } });
    fireEvent.change(confirmInput, { target: { value: 'valid-new-pw' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(
      await screen.findByText('Mật khẩu hiện tại không đúng.'),
    ).toBeInTheDocument();
    expect(currentInput).toHaveAttribute('aria-invalid', 'true');

    fireEvent.change(currentInput, { target: { value: 'fixed-old-pw' } });
    expect(
      screen.queryByText('Mật khẩu hiện tại không đúng.'),
    ).not.toBeInTheDocument();
    expect(currentInput).toHaveAttribute('aria-invalid', 'false');

    // Also verify client validation errors clear on edit for new/confirm password fields.
    fireEvent.change(newInput, { target: { value: 'short' } });
    fireEvent.change(confirmInput, { target: { value: 'other' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));
    expect(await screen.findByText('Mật khẩu mới phải có tối thiểu 8 ký tự.')).toBeInTheDocument();
    expect(screen.getByText('Hai lần nhập mật khẩu mới chưa khớp.')).toBeInTheDocument();

    fireEvent.change(newInput, { target: { value: 'valid-new-pw2' } });
    expect(screen.queryByText('Mật khẩu mới phải có tối thiểu 8 ký tự.')).not.toBeInTheDocument();
    fireEvent.change(confirmInput, { target: { value: 'valid-new-pw2' } });
    expect(screen.queryByText('Hai lần nhập mật khẩu mới chưa khớp.')).not.toBeInTheDocument();
  });

  it('counts minimum password length in Unicode code points rather than UTF-16 code units', async () => {
    mockedChangePassword.mockResolvedValueOnce(undefined);
    const onPasswordChanged = vi.fn();

    render(<ChangePasswordPage onPasswordChanged={onPasswordChanged} onLogout={vi.fn()} />);

    const sevenEmoji = '😀'.repeat(7);
    const eightEmoji = '😀'.repeat(8);
    expect(sevenEmoji.length).toBe(14);

    fireEvent.change(screen.getByLabelText('Mật khẩu hiện tại'), {
      target: { value: 'test-only-old-fixture' },
    });
    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: sevenEmoji },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: sevenEmoji },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(
      await screen.findByText('Mật khẩu mới phải có tối thiểu 8 ký tự.'),
    ).toBeInTheDocument();
    expect(mockedChangePassword).not.toHaveBeenCalled();

    fireEvent.change(screen.getByLabelText('Mật khẩu mới'), {
      target: { value: eightEmoji },
    });
    fireEvent.change(screen.getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: eightEmoji },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    await waitFor(() => {
      expect(mockedChangePassword).toHaveBeenCalledWith({
        currentPassword: 'test-only-old-fixture',
        newPassword: eightEmoji,
      });
      expect(onPasswordChanged).toHaveBeenCalledTimes(1);
    });
  });
});
