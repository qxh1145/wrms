import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  changePassword,
  deleteMyAvatar,
  fetchMe,
  updateMe,
  uploadMyAvatar,
  type MeProfile,
} from '../api/auth';
import { ApiRequestError } from '../api/errors';
import { ProfilePage } from './ProfilePage';

vi.mock('../api/auth', () => ({
  fetchMe: vi.fn(),
  updateMe: vi.fn(),
  uploadMyAvatar: vi.fn(),
  deleteMyAvatar: vi.fn(),
  changePassword: vi.fn(),
}));

const mockedFetchMe = vi.mocked(fetchMe);
const mockedUpdateMe = vi.mocked(updateMe);
const mockedUploadMyAvatar = vi.mocked(uploadMyAvatar);
const mockedDeleteMyAvatar = vi.mocked(deleteMyAvatar);
const mockedChangePassword = vi.mocked(changePassword);

const INITIAL_ME: MeProfile = {
  id: '11111111-1111-1111-1111-111111111111',
  username: 'leader.one',
  fullName: 'Lê Thị Lãnh Đạo',
  role: 'WARD_LEADER',
  mustChangePassword: false,
  unitId: null,
  unitCode: null,
  unitName: null,
  position: 'Phó Chủ tịch phường',
  yearOfBirth: 1985,
  dateOfBirth: '1985-08-15',
  phone: '0901234567',
  email: 'lanhdao@hoaxuan.gov.vn',
  avatarUrl: '/api/v1/files/avatar-1?sig=ok',
};

function renderProfilePage(queryClient?: QueryClient) {
  const client =
    queryClient ??
    new QueryClient({
      defaultOptions: {
        queries: { retry: false },
      },
    });
  return {
    client,
    ...render(
      <QueryClientProvider client={client}>
        <ProfilePage />
      </QueryClientProvider>,
    ),
  };
}

async function selectBirthDate(isoDate: string, displayDate: string) {
  const dateInput = screen.getByLabelText('Ngày sinh');
  fireEvent.click(dateInput);
  const cell = await waitFor(() => {
    const match = document.querySelector<HTMLElement>(
      `td.ant-picker-cell[title="${isoDate}"]`,
    );
    expect(match).not.toBeNull();
    return match!;
  });
  fireEvent.click(cell);
  await waitFor(() => {
    expect(dateInput).toHaveValue(displayDate);
  });
}

describe('ProfilePage', () => {
  beforeEach(() => {
    mockedFetchMe.mockReset();
    mockedUpdateMe.mockReset();
    mockedUploadMyAvatar.mockReset();
    mockedDeleteMyAvatar.mockReset();
    mockedChangePassword.mockReset();
    mockedFetchMe.mockResolvedValue(INITIAL_ME);
  });

  it('displays profile fields in Figma order, updates full date of birth, and syncs me cache', async () => {
    const updatedMe: MeProfile = {
      ...INITIAL_ME,
      fullName: 'Lê Thị Mới',
      yearOfBirth: 1985,
      dateOfBirth: '1985-08-20',
      phone: null,
      email: 'moi@hoaxuan.gov.vn',
    };
    mockedUpdateMe.mockResolvedValueOnce(updatedMe);

    const { client } = renderProfilePage();

    expect(await screen.findByText('leader.one')).toBeInTheDocument();
    expect(screen.getByText('Phó Chủ tịch phường')).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 2, name: 'Tài khoản' })).toBeInTheDocument();
    expect(screen.getByLabelText('Họ tên')).toHaveValue('Lê Thị Lãnh Đạo');
    expect(screen.getByLabelText('Ngày sinh')).toHaveValue('15/08/1985');

    // Outlined save button matches single-primary-button rule.
    const saveButton = screen.getByRole('button', { name: 'Lưu hồ sơ' });
    expect(saveButton).not.toHaveClass('ant-btn-primary');

    // Editable fields appear before read-only metadata list (Figma layout).
    const fullNameInput = screen.getByLabelText('Họ tên');
    const usernameValue = screen.getByText('leader.one');
    expect(
      fullNameInput.compareDocumentPosition(usernameValue) &
        Node.DOCUMENT_POSITION_FOLLOWING,
    ).toBeTruthy();

    fireEvent.change(fullNameInput, {
      target: { value: '  Lê Thị Mới  ' },
    });
    await selectBirthDate('1985-08-20', '20/08/1985');
    fireEvent.change(screen.getByLabelText('Số điện thoại'), {
      target: { value: '   ' },
    });
    fireEvent.change(screen.getByLabelText('Email'), {
      target: { value: 'moi@hoaxuan.gov.vn' },
    });
    fireEvent.click(saveButton);

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenCalledWith({
      fullName: 'Lê Thị Mới',
      dateOfBirth: '1985-08-20',
      phone: null,
      email: 'moi@hoaxuan.gov.vn',
    });
    expect(client.getQueryData(['me'])).toEqual(updatedMe);
  });

  it('clears date of birth and sends null to the profile API', async () => {
    mockedUpdateMe.mockResolvedValueOnce({
      ...INITIAL_ME,
      yearOfBirth: null,
      dateOfBirth: null,
    });

    renderProfilePage();
    await screen.findByText('leader.one');

    const dateInput = screen.getByLabelText('Ngày sinh');
    expect(dateInput).toHaveValue('15/08/1985');

    const clearButton = dateInput.closest('.ant-picker')?.querySelector<HTMLElement>(
      '.ant-picker-clear',
    );
    expect(clearButton).not.toBeNull();
    fireEvent.mouseDown(clearButton!);
    fireEvent.click(clearButton!);
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenCalledWith({
      fullName: 'Lê Thị Lãnh Đạo',
      dateOfBirth: null,
      phone: '0901234567',
      email: 'lanhdao@hoaxuan.gov.vn',
    });
  });

  it('preserves legacy yearOfBirth without inventing a fake date when dateOfBirth is null', async () => {
    const legacyMe: MeProfile = {
      ...INITIAL_ME,
      yearOfBirth: 1985,
      dateOfBirth: null,
    };
    mockedFetchMe.mockResolvedValue(legacyMe);
    mockedUpdateMe.mockResolvedValueOnce({
      ...legacyMe,
      fullName: 'Tên Đã Sửa',
    });

    renderProfilePage();
    await screen.findByText('leader.one');

    expect(screen.getByLabelText('Ngày sinh')).toHaveValue('');
    expect(
      screen.getByText('Năm sinh hiện tại: 1985. Chọn ngày/tháng/năm để cập nhật.'),
    ).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText('Họ tên'), {
      target: { value: 'Tên Đã Sửa' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenCalledWith({
      fullName: 'Tên Đã Sửa',
      phone: '0901234567',
      email: 'lanhdao@hoaxuan.gov.vn',
    });
  });

  it('shows inline server validation errors without overwriting form values', async () => {
    mockedUpdateMe.mockRejectedValueOnce(
      new ApiRequestError(400, {
        code: 'VALIDATION_FAILED',
        message: 'Dữ liệu không hợp lệ.',
        fields: [{ field: 'phone', message: 'Số điện thoại không hợp lệ.' }],
      }),
    );

    renderProfilePage();
    await screen.findByText('leader.one');

    const phoneInput = screen.getByLabelText('Số điện thoại');
    fireEvent.change(phoneInput, { target: { value: '0901234' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(
      await screen.findByText('Số điện thoại không hợp lệ.'),
    ).toBeInTheDocument();
    expect(phoneInput).toHaveValue('0901234');
  });

  it('uploads and deletes avatar and keeps session on voluntary password change', async () => {
    mockedUploadMyAvatar.mockResolvedValueOnce({
      ...INITIAL_ME,
      avatarUrl: '/api/v1/files/avatar-2?sig=new',
    });
    mockedDeleteMyAvatar.mockResolvedValueOnce({
      ...INITIAL_ME,
      avatarUrl: null,
    });
    mockedChangePassword.mockResolvedValueOnce(undefined);

    renderProfilePage();
    await screen.findByText('leader.one');

    const fileInput = screen.getByLabelText('Chọn ảnh đại diện');
    const file = new File([new Uint8Array([1, 2, 3])], 'avatar.png', {
      type: 'image/png',
    });
    fireEvent.change(fileInput, { target: { files: [file] } });

    expect(
      await screen.findByText('Đã cập nhật ảnh đại diện.'),
    ).toBeInTheDocument();
    expect(mockedUploadMyAvatar).toHaveBeenCalledWith(file);

    fireEvent.click(screen.getByRole('button', { name: 'Xóa ảnh' }));
    expect(await screen.findByText('Đã xóa ảnh đại diện.')).toBeInTheDocument();
    expect(mockedDeleteMyAvatar).toHaveBeenCalledTimes(1);

    // Unsaved profile edits survive avatar upload/delete cache updates.
    mockedUploadMyAvatar.mockResolvedValueOnce({
      ...INITIAL_ME,
      avatarUrl: '/api/v1/files/avatar-3?sig=newer',
    });
    const fullNameInput = screen.getByLabelText('Họ tên');
    fireEvent.change(fullNameInput, { target: { value: 'Tên Chưa Lưu' } });
    fireEvent.change(fileInput, { target: { files: [file] } });
    expect(await screen.findByText('Đã cập nhật ảnh đại diện.')).toBeInTheDocument();
    expect(fullNameInput).toHaveValue('Tên Chưa Lưu');

    const currentInput = screen.getByLabelText('Mật khẩu hiện tại');
    const newInput = screen.getByLabelText('Mật khẩu mới');
    const confirmInput = screen.getByLabelText('Nhập lại mật khẩu mới');
    fireEvent.change(currentInput, { target: { value: 'test-only-old-fixture' } });
    fireEvent.change(newInput, { target: { value: 'test-only-new-fixture' } });
    fireEvent.change(confirmInput, { target: { value: 'test-only-new-fixture' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText('Đã đổi mật khẩu.')).toBeInTheDocument();
    await waitFor(() => {
      expect(currentInput).toHaveValue('');
      expect(newInput).toHaveValue('');
      expect(confirmInput).toHaveValue('');
    });

    // Subsequent password failure clears previous success alert.
    mockedChangePassword.mockRejectedValueOnce(
      new ApiRequestError(400, {
        code: 'VALIDATION_FAILED',
        message: 'Dữ liệu không hợp lệ.',
        fields: [{ field: 'currentPassword', message: 'Mật khẩu hiện tại không đúng.' }],
      }),
    );
    fireEvent.change(currentInput, { target: { value: 'wrong-old' } });
    fireEvent.change(newInput, { target: { value: 'valid-new-pw' } });
    fireEvent.change(confirmInput, { target: { value: 'valid-new-pw' } });
    fireEvent.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));
    expect(await screen.findByText('Mật khẩu hiện tại không đúng.')).toBeInTheDocument();
    expect(screen.queryByText('Đã đổi mật khẩu.')).not.toBeInTheDocument();
  });

  it('shows TASK_ASSIGNEE unitName, avatar img/error alert, client validation, and resets dirty state on save', async () => {
    const assigneeMe: MeProfile = {
      ...INITIAL_ME,
      role: 'TASK_ASSIGNEE',
      unitId: 'u-1',
      unitCode: 'KTHTDT',
      unitName: 'Phòng KTHTDT',
      avatarUrl: '/api/v1/files/assignee-1?sig=1',
    };
    mockedFetchMe.mockResolvedValue(assigneeMe);
    mockedUploadMyAvatar.mockRejectedValueOnce(
      new ApiRequestError(400, {
        code: 'VALIDATION_FAILED',
        message: 'Dữ liệu không hợp lệ.',
        fields: [{ field: 'file', message: 'File ảnh không hợp lệ.' }],
      }),
    );
    mockedUpdateMe.mockResolvedValueOnce({ ...assigneeMe, fullName: 'Tên Đã Lưu' });

    const { client } = renderProfilePage();
    expect(await screen.findByText('Phòng KTHTDT')).toBeInTheDocument();
    expect(screen.getByRole('img', { name: 'Lê Thị Lãnh Đạo' })).toHaveAttribute(
      'src',
      '/api/v1/files/assignee-1?sig=1',
    );

    const fileInput = screen.getByLabelText('Chọn ảnh đại diện');
    fireEvent.change(fileInput, {
      target: { files: [new File([new Uint8Array([1])], 'bad.txt', { type: 'text/plain' })] },
    });
    expect(await screen.findByText('File ảnh không hợp lệ.')).toBeInTheDocument();

    // Client validation blocks invalid email before API call.
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'invalid-email' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));
    expect(await screen.findByText('Email không hợp lệ (tối đa 254 ký tự).')).toBeInTheDocument();
    expect(mockedUpdateMe).not.toHaveBeenCalled();

    // Save valid name resets dirty flag so subsequent cache update refreshes form.
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: assigneeMe.email! } });
    fireEvent.change(screen.getByLabelText('Họ tên'), { target: { value: 'Tên Đã Lưu' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));
    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();

    client.setQueryData<MeProfile>(['me'], { ...assigneeMe, fullName: 'Tên Từ Server' });
    await waitFor(() => {
      expect(screen.getByLabelText('Họ tên')).toHaveValue('Tên Từ Server');
    });
  });
});
