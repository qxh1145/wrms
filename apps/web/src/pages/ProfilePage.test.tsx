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
  phone: '0901234567',
  email: 'lanhdao@hoaxuan.gov.vn',
  avatarUrl: '/api/v1/files/avatar-1?sig=ok',
  registeredAt: null,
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

describe('ProfilePage', () => {
  beforeEach(() => {
    mockedFetchMe.mockReset();
    mockedUpdateMe.mockReset();
    mockedUploadMyAvatar.mockReset();
    mockedDeleteMyAvatar.mockReset();
    mockedChangePassword.mockReset();
    mockedFetchMe.mockResolvedValue(INITIAL_ME);
  });

  it('displays profile fields in Figma order, updates year of birth, and syncs me cache', async () => {
    const updatedMe: MeProfile = {
      ...INITIAL_ME,
      fullName: 'Lê Thị Mới',
      yearOfBirth: 1986,
      phone: null,
      email: 'moi@hoaxuan.gov.vn',
    };
    mockedUpdateMe.mockResolvedValueOnce(updatedMe);

    const { client } = renderProfilePage();

    expect(await screen.findByText('leader.one')).toBeInTheDocument();
    expect(screen.getByText('Phó Chủ tịch phường')).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 2, name: 'Tài khoản' })).toBeInTheDocument();
    expect(screen.getByLabelText('Họ tên')).toHaveValue('Lê Thị Lãnh Đạo');
    expect(screen.getByLabelText('Năm sinh')).toHaveValue('1985');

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
    fireEvent.change(screen.getByLabelText('Năm sinh'), {
      target: { value: '1986' },
    });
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
      yearOfBirth: 1986,
      phone: null,
      email: 'moi@hoaxuan.gov.vn',
    });
    expect(client.getQueryData(['me'])).toEqual(updatedMe);
  });

  it('clears year of birth and sends null to the profile API', async () => {
    mockedUpdateMe.mockResolvedValueOnce({
      ...INITIAL_ME,
      yearOfBirth: null,
    });

    renderProfilePage();
    await screen.findByText('leader.one');

    const yearInput = screen.getByLabelText('Năm sinh');
    expect(yearInput).toHaveValue('1985');

    fireEvent.change(yearInput, { target: { value: '' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenCalledWith({
      yearOfBirth: null,
    });
  });

  it('sends only touched fields on save so stale cache cannot overwrite newer server values', async () => {
    mockedUpdateMe
      .mockResolvedValueOnce({
        ...INITIAL_ME,
        fullName: 'Tên Mới Trên Web',
        phone: '0909999999',
      })
      .mockResolvedValueOnce({
        ...INITIAL_ME,
        fullName: 'Tên Mới Trên Web',
        phone: '0908888888',
      });

    renderProfilePage();
    await screen.findByText('leader.one');

    fireEvent.change(screen.getByLabelText('Họ tên'), {
      target: { value: 'Tên Mới Trên Web' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenNthCalledWith(1, {
      fullName: 'Tên Mới Trên Web',
    });
    await waitFor(() => {
      expect(screen.getByLabelText('Số điện thoại')).toHaveValue('0909999999');
    });

    // Touched state is cleared on save so a follow-up edit only sends the new field.
    fireEvent.change(screen.getByLabelText('Số điện thoại'), {
      target: { value: '0908888888' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    await waitFor(() => {
      expect(mockedUpdateMe).toHaveBeenNthCalledWith(2, {
        phone: '0908888888',
      });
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

  it('keeps the form and unsaved edits mounted with a warning alert when background refresh fails', async () => {
    const { client } = renderProfilePage();
    expect(await screen.findByText('leader.one')).toBeInTheDocument();

    const fullNameInput = screen.getByLabelText('Họ tên');
    fireEvent.change(fullNameInput, { target: { value: 'Bản Nháp Chưa Lưu' } });

    mockedFetchMe.mockRejectedValueOnce(new ApiRequestError(500, { message: 'Lỗi máy chủ.' }));
    await client.refetchQueries({ queryKey: ['me'] });

    expect(
      await screen.findByText('Không tải được dữ liệu hồ sơ mới nhất. Đang hiển thị bản lưu gần đây.'),
    ).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
    expect(screen.getByLabelText('Họ tên')).toHaveValue('Bản Nháp Chưa Lưu');
  });

  it('allows saving phone when stored fullName is null and fullName was not edited', async () => {
    const namelessMe: MeProfile = {
      ...INITIAL_ME,
      fullName: null,
    };
    mockedFetchMe.mockResolvedValue(namelessMe);
    mockedUpdateMe.mockResolvedValueOnce({
      ...namelessMe,
      phone: '0907777666',
    });

    renderProfilePage();
    await screen.findByText('leader.one');
    expect(screen.getByLabelText('Họ tên')).toHaveValue('');

    fireEvent.change(screen.getByLabelText('Số điện thoại'), {
      target: { value: '0907777666' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));

    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    expect(mockedUpdateMe).toHaveBeenCalledWith({
      phone: '0907777666',
    });
  });

  it('cancels in-flight GET /me before syncing saved profile and avatar updates', async () => {
    const createDeferred = <T,>() => {
      let resolve!: (value: T) => void;
      const promise = new Promise<T>((res) => {
        resolve = res;
      });
      return { promise, resolve };
    };

    const { client } = renderProfilePage();
    expect(await screen.findByText('leader.one')).toBeInTheDocument();

    // Profile PATCH beats a slow background GET /me.
    const stalePatchGet = createDeferred<MeProfile>();
    mockedFetchMe.mockReturnValueOnce(stalePatchGet.promise);
    const patchRefetch = client.refetchQueries({ queryKey: ['me'] });
    mockedUpdateMe.mockResolvedValueOnce({ ...INITIAL_ME, phone: '0909999888' });
    fireEvent.change(screen.getByLabelText('Số điện thoại'), {
      target: { value: '0909999888' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu hồ sơ' }));
    expect(await screen.findByText('Đã cập nhật hồ sơ.')).toBeInTheDocument();
    stalePatchGet.resolve(INITIAL_ME);
    await patchRefetch;
    expect(client.getQueryData<MeProfile>(['me'])?.phone).toBe('0909999888');
    expect(screen.getByLabelText('Số điện thoại')).toHaveValue('0909999888');

    // Avatar upload beats a slow background GET /me.
    const staleUploadGet = createDeferred<MeProfile>();
    mockedFetchMe.mockReturnValueOnce(staleUploadGet.promise);
    const uploadRefetch = client.refetchQueries({ queryKey: ['me'] });
    mockedUploadMyAvatar.mockResolvedValueOnce({
      ...INITIAL_ME,
      phone: '0909999888',
      avatarUrl: '/api/v1/files/avatar-new?sig=2',
    });
    const file = new File([new Uint8Array([1, 2, 3])], 'avatar.png', {
      type: 'image/png',
    });
    fireEvent.change(screen.getByLabelText('Chọn ảnh đại diện'), {
      target: { files: [file] },
    });
    expect(await screen.findByText('Đã cập nhật ảnh đại diện.')).toBeInTheDocument();
    staleUploadGet.resolve(INITIAL_ME);
    await uploadRefetch;
    expect(client.getQueryData<MeProfile>(['me'])?.avatarUrl).toBe(
      '/api/v1/files/avatar-new?sig=2',
    );

    // Avatar delete beats a slow background GET /me.
    const staleDeleteGet = createDeferred<MeProfile>();
    mockedFetchMe.mockReturnValueOnce(staleDeleteGet.promise);
    const deleteRefetch = client.refetchQueries({ queryKey: ['me'] });
    mockedDeleteMyAvatar.mockResolvedValueOnce({
      ...INITIAL_ME,
      phone: '0909999888',
      avatarUrl: null,
    });
    fireEvent.click(screen.getByRole('button', { name: 'Xóa ảnh' }));
    expect(await screen.findByText('Đã xóa ảnh đại diện.')).toBeInTheDocument();
    staleDeleteGet.resolve({
      ...INITIAL_ME,
      phone: '0909999888',
      avatarUrl: '/api/v1/files/avatar-new?sig=2',
    });
    await deleteRefetch;
    expect(client.getQueryData<MeProfile>(['me'])?.avatarUrl).toBeNull();
  });
});
