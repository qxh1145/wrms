import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  createAdminUser,
  fetchAdminUnits,
  fetchAdminUsers,
  lockAdminUser,
  resetAdminUserPassword,
  unlockAdminUser,
  updateAdminUser,
  type AdminUnitOptionResponse,
  type AdminUserProfile,
  type AdminUserResponse,
  type PageResultAdminUserResponse,
} from '../api/adminUsers';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { AdminUsersPage } from './AdminUsersPage';

vi.mock('../api/adminUsers', async () => {
  const actual = await vi.importActual<typeof import('../api/adminUsers')>(
    '../api/adminUsers',
  );
  return {
    ...actual,
    fetchAdminUsers: vi.fn(),
    fetchAdminUnits: vi.fn(),
    createAdminUser: vi.fn(),
    updateAdminUser: vi.fn(),
    lockAdminUser: vi.fn(),
    unlockAdminUser: vi.fn(),
    resetAdminUserPassword: vi.fn(),
  };
});

const mockedFetchAdminUsers = vi.mocked(fetchAdminUsers);
const mockedFetchAdminUnits = vi.mocked(fetchAdminUnits);
const mockedCreateAdminUser = vi.mocked(createAdminUser);
const mockedUpdateAdminUser = vi.mocked(updateAdminUser);
const mockedLockAdminUser = vi.mocked(lockAdminUser);
const mockedUnlockAdminUser = vi.mocked(unlockAdminUser);
const mockedResetAdminUserPassword = vi.mocked(resetAdminUserPassword);

const UNITS: AdminUnitOptionResponse[] = [
  {
    id: '11111111-1111-1111-1111-111111111111',
    code: 'KTHTDT',
    name: 'Phòng Kinh tế, Hạ tầng và Đô thị',
    unitType: 'SPECIALIZED_DEPARTMENT',
    mode: 'IN_SYSTEM',
  },
  {
    id: '22222222-2222-2222-2222-222222222222',
    code: 'VHXH',
    name: 'Phòng Văn hóa - Xã hội',
    unitType: 'SPECIALIZED_DEPARTMENT',
    mode: 'IN_SYSTEM',
  },
];

const INITIAL_USERS: AdminUserResponse[] = [
  {
    id: 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    username: 'cb.phuong',
    fullName: 'Nguyễn Văn Phường',
    role: 'WARD_OFFICER',
    unitId: null,
    unitCode: null,
    unitName: null,
    position: null,
    yearOfBirth: null,
    phone: null,
    email: null,
    avatarUrl: null,
    locked: false,
    lockedAt: null,
    mustChangePassword: false,
  },
  {
    id: 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    username: 'cb.hientruong',
    fullName: 'Trần Thị Kỹ Thuật',
    role: 'TASK_ASSIGNEE',
    unitId: UNITS[0].id,
    unitCode: UNITS[0].code,
    unitName: UNITS[0].name,
    position: null,
    yearOfBirth: null,
    phone: null,
    email: null,
    avatarUrl: null,
    locked: true,
    lockedAt: '2026-12-10T10:00:00Z',
    mustChangePassword: true,
  },
];

function createPageResult(
  items: AdminUserResponse[],
  page = 1,
  pageSize = 20,
  total = items.length,
): PageResultAdminUserResponse {
  return { page, pageSize, items, total };
}

function renderAdminUsersPage(
  initialEntries = ['/admin/users'],
  currentUserId?: string,
) {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });
  if (currentUserId) {
    queryClient.setQueryData(['me'], {
      id: currentUserId,
      username: 'admin.root',
      fullName: 'Quản trị viên',
      role: 'ADMIN',
      mustChangePassword: false,
    });
  }
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={initialEntries}>
        <AdminUsersPage />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

async function selectAntdOption(combobox: HTMLElement, optionText: string) {
  fireEvent.mouseDown(combobox);
  const candidates = await screen.findAllByTitle(optionText);
  const option =
    candidates.find((el) => el.classList.contains('ant-select-item-option')) ??
    candidates[candidates.length - 1];
  fireEvent.click(option);
}

describe('AdminUsersPage', () => {
  beforeEach(() => {
    mockedFetchAdminUsers.mockReset();
    mockedFetchAdminUnits.mockReset();
    mockedCreateAdminUser.mockReset();
    mockedUpdateAdminUser.mockReset();
    mockedLockAdminUser.mockReset();
    mockedUnlockAdminUser.mockReset();
    mockedResetAdminUserPassword.mockReset();

    mockedFetchAdminUnits.mockResolvedValue(UNITS);
    mockedFetchAdminUsers.mockResolvedValue(createPageResult(INITIAL_USERS));
  });

  it(
    'renders staff accounts table with status badges, filters by role/unit/status, paginates, and resets filters',
    async () => {
      mockedFetchAdminUsers.mockResolvedValue(createPageResult(INITIAL_USERS, 1, 20, 25));
      renderAdminUsersPage();

      expect(await screen.findByText('Nguyễn Văn Phường')).toBeInTheDocument();
      expect(screen.getByText('Trần Thị Kỹ Thuật')).toBeInTheDocument();
      expect(screen.getByText('Đang hoạt động')).toBeInTheDocument();
      expect(screen.getByText('Đã khóa')).toBeInTheDocument();
      expect(screen.getByText('Đổi MK lần đầu')).toBeInTheDocument();
      expect(screen.queryByRole('button', { name: /Xóa/i })).not.toBeInTheDocument();

      // Page change calls page 2.
      fireEvent.click(screen.getByTitle('2'));
      await waitFor(() => {
        expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
          role: undefined,
          unitId: undefined,
          locked: undefined,
          page: 2,
          pageSize: 20,
        });
      });

      // Role, unit, and active-status filters reset page back to 1.
      await selectAntdOption(
        screen.getByRole('combobox', { name: 'Lọc theo vai trò' }),
        'Cán bộ phòng ban',
      );
      await waitFor(() => {
        expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
          role: 'TASK_ASSIGNEE',
          unitId: undefined,
          locked: undefined,
          page: 1,
          pageSize: 20,
        });
      });

      await selectAntdOption(
        screen.getByRole('combobox', { name: 'Lọc theo đơn vị xử lý' }),
        UNITS[0].name,
      );
      await waitFor(() => {
        expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
          role: 'TASK_ASSIGNEE',
          unitId: UNITS[0].id,
          locked: undefined,
          page: 1,
          pageSize: 20,
        });
      });

      await selectAntdOption(
        screen.getByRole('combobox', { name: 'Lọc theo trạng thái' }),
        'Đang hoạt động',
      );
      await waitFor(() => {
        expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
          role: 'TASK_ASSIGNEE',
          unitId: UNITS[0].id,
          locked: false,
          page: 1,
          pageSize: 20,
        });
      });

      fireEvent.click(screen.getByRole('button', { name: 'Đặt lại' }));
      await waitFor(() => {
        expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
          role: undefined,
          unitId: undefined,
          locked: undefined,
          page: 1,
          pageSize: 20,
        });
      });
    },
    10000,
  );

  it('validates client rules, clears unitId on role switch, creates via Enter submit, and maps duplicate error', async () => {
    const createdAccount: AdminUserResponse = {
      id: 'cccccccc-cccc-cccc-cccc-cccccccccccc',
      username: 'cb.moi',
      fullName: 'Phạm Văn Mới',
      role: 'TASK_ASSIGNEE',
      unitId: UNITS[1].id,
      unitCode: UNITS[1].code,
      unitName: UNITS[1].name,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      locked: false,
      lockedAt: null,
      mustChangePassword: true,
    };

    mockedCreateAdminUser
      .mockRejectedValueOnce(
        new ApiRequestError(409, {
          code: 'ALREADY_EXISTS',
          message: 'Tên đăng nhập đã tồn tại.',
          fields: [{ field: 'username', message: 'Tên đăng nhập đã tồn tại.' }],
        }),
      )
      .mockResolvedValueOnce(createdAccount);

    renderAdminUsersPage();
    await screen.findByText('Nguyễn Văn Phường');

    fireEvent.click(screen.getByRole('button', { name: 'Tạo tài khoản…' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByText('Tạo tài khoản cán bộ')).toBeInTheDocument();

    // Verify submit button participates in native form submission (Enter key).
    const submitButton = within(dialog).getByRole('button', { name: 'Tạo tài khoản' });
    expect(submitButton).toHaveAttribute('type', 'submit');
    expect(submitButton).toHaveAttribute('form', 'admin-user-form');

    // Empty submit fails client validation without calling API.
    fireEvent.submit(document.getElementById('admin-user-form')!);
    expect(await within(dialog).findByText('Vui lòng nhập họ và tên.')).toBeInTheDocument();
    expect(await within(dialog).findByText('Vui lòng nhập tên đăng nhập.')).toBeInTheDocument();
    expect(await within(dialog).findByText('Vui lòng nhập mật khẩu ban đầu.')).toBeInTheDocument();
    expect(mockedCreateAdminUser).not.toHaveBeenCalled();

    // Select TASK_ASSIGNEE + unit, then switch back to WARD_OFFICER -> unit cleared, unitId: null.
    await selectAntdOption(within(dialog).getByLabelText('Vai trò'), 'Cán bộ phòng ban');
    const unitSelect = await within(dialog).findByLabelText('Đơn vị xử lý');
    await selectAntdOption(unitSelect, UNITS[0].name);
    await selectAntdOption(within(dialog).getByLabelText('Vai trò'), 'Cán bộ phường');
    expect(within(dialog).queryByLabelText('Đơn vị xử lý')).not.toBeInTheDocument();

    // Switch back to TASK_ASSIGNEE -> previous unit selection was cleared, require choosing again.
    await selectAntdOption(within(dialog).getByLabelText('Vai trò'), 'Cán bộ phòng ban');
    await selectAntdOption(
      await within(dialog).findByLabelText('Đơn vị xử lý'),
      UNITS[1].name,
    );

    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Phạm Văn Mới' },
    });
    fireEvent.change(within(dialog).getByLabelText('Tên đăng nhập'), {
      target: { value: 'cb.moi' },
    });
    fireEvent.change(within(dialog).getByLabelText('Mật khẩu ban đầu'), {
      target: { value: 'test-only-create-fixture' },
    });

    fireEvent.submit(document.getElementById('admin-user-form')!);
    expect(await within(dialog).findByText('Tên đăng nhập đã tồn tại.')).toBeInTheDocument();

    const callsBeforeSuccess = mockedFetchAdminUsers.mock.calls.length;
    fireEvent.submit(document.getElementById('admin-user-form')!);
    await waitFor(() => {
      expect(mockedCreateAdminUser).toHaveBeenLastCalledWith({
        username: 'cb.moi',
        fullName: 'Phạm Văn Mới',
        role: 'TASK_ASSIGNEE',
        unitId: UNITS[1].id,
        position: null,
        initialPassword: 'test-only-create-fixture',
      });
    });

    expect(await screen.findByText('Đã tạo tài khoản cb.moi.')).toBeInTheDocument();
    await waitFor(() => {
      expect(mockedFetchAdminUsers.mock.calls.length).toBeGreaterThan(callsBeforeSuccess);
    });
  }, 10000);

  it('edits TASK_ASSIGNEE and WARD_OFFICER, resets stale errors across sessions, and allows keeping hidden unit', async () => {
    const updatedAssignee: AdminUserResponse = {
      ...INITIAL_USERS[1],
      fullName: 'Trần Thị Đã Cập Nhật',
      unitId: UNITS[1].id,
      unitCode: UNITS[1].code,
      unitName: UNITS[1].name,
    };
    const updatedOfficer: AdminUserResponse = {
      ...INITIAL_USERS[0],
      fullName: 'Nguyễn Văn Đã Sửa',
    };
    const hiddenUnitAssignee: AdminUserResponse = {
      id: 'dddddddd-dddd-dddd-dddd-dddddddddddd',
      username: 'cb.hiddenunit',
      fullName: 'Cán bộ Đơn vị Ẩn',
      role: 'TASK_ASSIGNEE',
      unitId: '99999999-9999-9999-9999-999999999999',
      unitCode: 'OLD',
      unitName: 'Đơn vị cũ đã ẩn',
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      locked: false,
      lockedAt: null,
      mustChangePassword: false,
    };
    const updatedHiddenUnitAssignee: AdminUserResponse = {
      ...hiddenUnitAssignee,
      fullName: 'Cán bộ Đơn vị Ẩn Đã Sửa Tên',
    };
    mockedFetchAdminUsers.mockResolvedValue(
      createPageResult([INITIAL_USERS[0], INITIAL_USERS[1], hiddenUnitAssignee]),
    );
    mockedUpdateAdminUser
      .mockResolvedValueOnce(updatedAssignee)
      .mockResolvedValueOnce(updatedOfficer)
      .mockResolvedValueOnce(updatedHiddenUnitAssignee);

    renderAdminUsersPage();
    await screen.findByText('Trần Thị Kỹ Thuật');

    // Open Edit on WARD_OFFICER, trigger blank fullName validation error, then Cancel.
    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Nguyễn Văn Phường' }));
    let dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByLabelText('Tên đăng nhập')).toHaveAttribute('readonly');
    expect(within(dialog).getByText('Tên đăng nhập không đổi được.')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Vai trò')).toBeDisabled();
    expect(within(dialog).queryByLabelText('Đơn vị xử lý')).not.toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: '   ' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    expect(await within(dialog).findByText('Vui lòng nhập họ và tên.')).toBeInTheDocument();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Hủy' }));

    // Reopen Edit on TASK_ASSIGNEE: stale validation error must NOT persist.
    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Trần Thị Kỹ Thuật' }));
    dialog = await screen.findByRole('dialog');
    expect(within(dialog).queryByText('Vui lòng nhập họ và tên.')).not.toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Trần Thị Đã Cập Nhật' },
    });
    await selectAntdOption(
      within(dialog).getByLabelText('Đơn vị xử lý'),
      UNITS[1].name,
    );
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateAdminUser).toHaveBeenNthCalledWith(1, INITIAL_USERS[1].id, {
        fullName: 'Trần Thị Đã Cập Nhật',
        unitId: UNITS[1].id,
        position: null,
      });
    });

    // Edit non-unit WARD_OFFICER -> sends unitId: null.
    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Nguyễn Văn Phường' }));
    dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Nguyễn Văn Đã Sửa' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateAdminUser).toHaveBeenNthCalledWith(2, INITIAL_USERS[0].id, {
        fullName: 'Nguyễn Văn Đã Sửa',
        unitId: null,
        position: null,
      });
    });

    // Edit TASK_ASSIGNEE whose assigned unit is hidden -> shows disabled hidden option & allows saving updated fullName with unchanged hidden unitId.
    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Cán bộ Đơn vị Ẩn' }));
    dialog = await screen.findByRole('dialog');
    expect(
      await within(dialog).findByText('Đơn vị cũ đã ẩn (đã ẩn / không khả dụng)'),
    ).toBeInTheDocument();
    fireEvent.mouseDown(within(dialog).getByLabelText('Đơn vị xử lý'));
    const hiddenOption = (await screen.findAllByTitle('Đơn vị cũ đã ẩn (đã ẩn / không khả dụng)'))
      .find((el) => el.classList.contains('ant-select-item-option'));
    expect(hiddenOption).toHaveClass('ant-select-item-option-disabled');
    expect(
      within(dialog).getByText(
        'Đơn vị xử lý hiện tại đã bị ẩn hoặc không khả dụng. Bạn có thể giữ nguyên để sửa họ tên hoặc chọn đơn vị mới.',
      ),
    ).toBeInTheDocument();
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Cán bộ Đơn vị Ẩn Đã Sửa Tên' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateAdminUser).toHaveBeenNthCalledWith(3, hiddenUnitAssignee.id, {
        fullName: 'Cán bộ Đơn vị Ẩn Đã Sửa Tên',
        unitId: hiddenUnitAssignee.unitId,
        position: null,
      });
    });
    expect(
      await screen.findByText('Đã cập nhật tài khoản cb.hiddenunit.'),
    ).toBeInTheDocument();
  });

  it('surfaces load errors, unit retry, empty state, and unmounted/network modal errors cleanly', async () => {
    mockedFetchAdminUsers.mockRejectedValueOnce(
      new ApiNetworkError(new TypeError('Failed to fetch')),
    );
    mockedFetchAdminUnits.mockRejectedValueOnce(
      new ApiRequestError(500, { message: 'Lỗi tải đơn vị.' }),
    );

    renderAdminUsersPage();

    expect(
      await screen.findByText('Không thể kết nối đến máy chủ. Vui lòng thử lại.'),
    ).toBeInTheDocument();
    expect(await screen.findByText('Lỗi tải đơn vị.')).toBeInTheDocument();

    mockedFetchAdminUnits.mockResolvedValueOnce(UNITS);
    fireEvent.click(screen.getByRole('button', { name: 'Thử lại đơn vị' }));

    mockedFetchAdminUsers.mockResolvedValueOnce(createPageResult([]));
    fireEvent.click(screen.getByRole('button', { name: 'Thử lại' }));
    expect(
      await screen.findByText('Chưa có tài khoản cán bộ phù hợp.'),
    ).toBeInTheDocument();

    // Unmounted server error on hidden field (e.g. unitId when WARD_OFFICER selected) surfaces in Alert instead of vanishing.
    mockedCreateAdminUser.mockRejectedValueOnce(
      new ApiRequestError(400, {
        code: 'VALIDATION_FAILED',
        message: 'Dữ liệu gửi lên không hợp lệ.',
        fields: [{ field: 'unitId', message: 'Chỉ tài khoản Cán bộ phòng ban mới gắn Đơn vị xử lý.' }],
      }),
    );

    fireEvent.click(screen.getByRole('button', { name: 'Tạo tài khoản…' }));
    const dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Cán bộ Lỗi' },
    });
    fireEvent.change(within(dialog).getByLabelText('Tên đăng nhập'), {
      target: { value: 'cb.err' },
    });
    fireEvent.change(within(dialog).getByLabelText('Mật khẩu ban đầu'), {
      target: { value: 'test-only-error-fixture' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Tạo tài khoản' }));

    expect(
      await within(dialog).findByText('Chỉ tài khoản Cán bộ phòng ban mới gắn Đơn vị xử lý.'),
    ).toBeInTheDocument();
  });

  it('handles unitsError cleanly in edit/create modals and shows hidden-unit labels in filter', async () => {
    // 1. When fetchAdminUnits fails: Edit modal does not mislabel assigned unit as hidden and allows saving fullName;
    //    Create modal for TASK_ASSIGNEE blocks submit with units-load-error message.
    mockedFetchAdminUnits.mockRejectedValueOnce(
      new ApiRequestError(500, { message: 'Lỗi tải đơn vị.' }),
    );
    mockedUpdateAdminUser.mockResolvedValueOnce({
      ...INITIAL_USERS[1],
      fullName: 'Trần Thị Sửa Khi Lỗi Unit',
    });

    renderAdminUsersPage();
    expect(await screen.findByText('Lỗi tải đơn vị.')).toBeInTheDocument();
    await screen.findByText('Trần Thị Kỹ Thuật');

    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Trần Thị Kỹ Thuật' }));
    let dialog = await screen.findByRole('dialog');
    expect(within(dialog).queryByText(/đã ẩn \/ không khả dụng/)).not.toBeInTheDocument();
    expect(
      within(dialog).getByText(
        'Không tải được danh sách Đơn vị xử lý. Bạn vẫn có thể lưu họ và tên với đơn vị hiện tại, hoặc thử tải lại đơn vị để thay đổi.',
      ),
    ).toBeInTheDocument();
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Trần Thị Sửa Khi Lỗi Unit' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateAdminUser).toHaveBeenCalledWith(INITIAL_USERS[1].id, {
        fullName: 'Trần Thị Sửa Khi Lỗi Unit',
        unitId: INITIAL_USERS[1].unitId,
        position: null,
      });
    });
    expect(
      await screen.findByText('Đã cập nhật tài khoản cb.hientruong.'),
    ).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Tạo tài khoản…' }));
    dialog = await screen.findByRole('dialog');
    await selectAntdOption(within(dialog).getByLabelText('Vai trò'), 'Cán bộ phòng ban');
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Cán bộ Mới' },
    });
    fireEvent.change(within(dialog).getByLabelText('Tên đăng nhập'), {
      target: { value: 'cb.moi.err' },
    });
    fireEvent.change(within(dialog).getByLabelText('Mật khẩu ban đầu'), {
      target: { value: 'test-only-create-fixture' },
    });
    fireEvent.submit(document.getElementById('admin-user-form')!);
    await waitFor(() => {
      expect(
        within(dialog).getAllByText(
          'Không tải được danh sách Đơn vị xử lý. Vui lòng thử tải lại trước khi lưu.',
        ).length,
      ).toBeGreaterThanOrEqual(2);
    });
    expect(mockedCreateAdminUser).not.toHaveBeenCalled();

    // Non-unit role (WARD_OFFICER) still succeeds when unitsError is true.
    mockedCreateAdminUser.mockResolvedValueOnce({
      ...INITIAL_USERS[0],
      id: 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
      username: 'cb.phuong.err',
      fullName: 'Cán bộ Phường Lỗi Unit',
    });
    await selectAntdOption(within(dialog).getByLabelText('Vai trò'), 'Cán bộ phường');
    fireEvent.change(within(dialog).getByLabelText('Họ và tên'), {
      target: { value: 'Cán bộ Phường Lỗi Unit' },
    });
    fireEvent.change(within(dialog).getByLabelText('Tên đăng nhập'), {
      target: { value: 'cb.phuong.err' },
    });
    fireEvent.submit(document.getElementById('admin-user-form')!);
    await waitFor(() => {
      expect(mockedCreateAdminUser).toHaveBeenCalledWith({
        username: 'cb.phuong.err',
        fullName: 'Cán bộ Phường Lỗi Unit',
        role: 'WARD_OFFICER',
        unitId: null,
        position: null,
        initialPassword: 'test-only-create-fixture',
      });
    });
  });

  it('shows hidden unit option and URL fallback label in the unit filter instead of raw UUID', async () => {
    const hiddenUnitAssignee: AdminUserResponse = {
      id: 'dddddddd-dddd-dddd-dddd-dddddddddddd',
      username: 'cb.hiddenunit',
      fullName: 'Cán bộ Đơn vị Ẩn',
      role: 'TASK_ASSIGNEE',
      unitId: '99999999-9999-9999-9999-999999999999',
      unitCode: 'OLD',
      unitName: 'Đơn vị cũ đã ẩn',
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: null,
      locked: false,
      lockedAt: null,
      mustChangePassword: false,
    };
    const unknownUrlUnitId = '88888888-8888-8888-8888-888888888888';

    mockedFetchAdminUsers.mockResolvedValue(createPageResult([hiddenUnitAssignee]));
    renderAdminUsersPage([`/admin/users?unitId=${unknownUrlUnitId}`]);

    await screen.findByText('Cán bộ Đơn vị Ẩn');
    expect(
      await screen.findByText('Đơn vị đã chọn (đã ẩn / không khả dụng)'),
    ).toBeInTheDocument();
    expect(screen.queryByText(unknownUrlUnitId)).not.toBeInTheDocument();

    await selectAntdOption(
      screen.getByRole('combobox', { name: 'Lọc theo đơn vị xử lý' }),
      'Đơn vị cũ đã ẩn (đã ẩn)',
    );
    await waitFor(() => {
      expect(mockedFetchAdminUsers).toHaveBeenLastCalledWith({
        role: undefined,
        unitId: hiddenUnitAssignee.unitId,
        locked: undefined,
        page: 1,
        pageSize: 20,
      });
    });
  });

  it('shows friendly unit filter label instead of raw UUID when units fail to load with URL ?unitId=', async () => {
    const unknownUrlUnitId = '77777777-7777-7777-7777-777777777777';

    // 1. When a matching user row provides unitName during unitsError, display unitName without "(đã ẩn)".
    mockedFetchAdminUnits.mockRejectedValueOnce(
      new ApiRequestError(500, { message: 'Lỗi tải đơn vị.' }),
    );
    mockedFetchAdminUsers.mockResolvedValueOnce(createPageResult([INITIAL_USERS[1]]));
    const { unmount } = renderAdminUsersPage([`/admin/users?unitId=${INITIAL_USERS[1].unitId}`]);
    await screen.findByText('Trần Thị Kỹ Thuật');
    const unitCombobox = screen.getByRole('combobox', { name: 'Lọc theo đơn vị xử lý' });
    const unitSelectContainer = unitCombobox.closest('.ant-select') as HTMLElement;
    expect(within(unitSelectContainer).getByText(UNITS[0].name)).toBeInTheDocument();
    expect(within(unitSelectContainer).queryByText(/đã ẩn/)).not.toBeInTheDocument();
    unmount();

    // 2. When no user row matches ?unitId= during unitsError, still avoid rendering raw UUID.
    mockedFetchAdminUnits.mockRejectedValueOnce(
      new ApiRequestError(500, { message: 'Lỗi tải đơn vị.' }),
    );
    mockedFetchAdminUsers.mockResolvedValueOnce(createPageResult([]));
    renderAdminUsersPage([`/admin/users?unitId=${unknownUrlUnitId}`]);
    expect(
      await screen.findByText('Đơn vị đã chọn (đã ẩn / không khả dụng)'),
    ).toBeInTheDocument();
    expect(screen.queryByText(unknownUrlUnitId)).not.toBeInTheDocument();
  });

  it('locks and unlocks staff accounts via confirm modal, disables self-lock, and exposes no delete button', async () => {
    const activeUser = INITIAL_USERS[0];
    const lockedUser = INITIAL_USERS[1];
    mockedFetchAdminUsers.mockResolvedValue(createPageResult([activeUser, lockedUser]));
    mockedLockAdminUser.mockResolvedValueOnce({
      ...activeUser,
      locked: true,
      lockedAt: '2026-12-20T06:00:00Z',
    });
    mockedUnlockAdminUser.mockResolvedValueOnce({
      ...lockedUser,
      locked: false,
      lockedAt: null,
    });

    const { unmount } = renderAdminUsersPage(['/admin/users'], '99999999-aaaa-bbbb-cccc-000000000000');
    await screen.findByText('Nguyễn Văn Phường');

    // No delete button anywhere (AC8).
    expect(screen.queryByRole('button', { name: /Xóa/i })).not.toBeInTheDocument();

    // Lock active user.
    fireEvent.click(screen.getByRole('button', { name: `Khóa… ${activeUser.fullName}` }));
    const lockDialog = await screen.findByRole('dialog');
    expect(within(lockDialog).getByText('Khóa tài khoản cán bộ')).toBeInTheDocument();
    expect(within(lockDialog).getByText(activeUser.fullName as string)).toBeInTheDocument();
    // Before Story 4.11, open group count is omitted.
    expect(within(lockDialog).queryByText(/Nhóm đang mở/i)).not.toBeInTheDocument();
    fireEvent.click(within(lockDialog).getByRole('button', { name: 'Xác nhận khóa' }));

    await waitFor(() => {
      expect(mockedLockAdminUser).toHaveBeenCalledWith(activeUser.id);
    });
    expect(await screen.findByText(`Đã khóa tài khoản ${activeUser.username}.`)).toBeInTheDocument();

    // Unlock locked user (wait for modal title to swap from leave-animation lock modal).
    fireEvent.click(screen.getByRole('button', { name: `Mở khóa… ${lockedUser.fullName}` }));
    const unlockTitle = await screen.findByText('Mở khóa tài khoản cán bộ');
    const unlockDialog = unlockTitle.closest('[role="dialog"]') as HTMLElement;
    fireEvent.click(within(unlockDialog).getByRole('button', { name: /Xác nhận mở khóa/ }));

    await waitFor(() => {
      expect(mockedUnlockAdminUser).toHaveBeenCalledWith(lockedUser.id);
    });
    expect(await screen.findByText(`Đã mở khóa tài khoản ${lockedUser.username}.`)).toBeInTheDocument();
    unmount();

    // Self-lock and self-reset-password buttons are disabled when logged-in admin matches row id.
    mockedFetchAdminUsers.mockResolvedValueOnce(createPageResult([activeUser]));
    renderAdminUsersPage(['/admin/users'], activeUser.id);
    await screen.findByText('Nguyễn Văn Phường');
    expect(screen.getByRole('button', { name: `Khóa… ${activeUser.fullName}` })).toBeDisabled();
    expect(
      screen.getByRole('button', { name: `Đặt lại mật khẩu… ${activeUser.fullName}` }),
    ).toBeDisabled();
  });

  it('omits duplicate username suffix in lock confirm modal when fullName is empty', async () => {
    const namelessUser: AdminUserResponse = {
      ...INITIAL_USERS[0],
      id: 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
      username: 'cb.noname',
      fullName: '',
    };
    mockedFetchAdminUsers.mockResolvedValue(createPageResult([namelessUser]));
    renderAdminUsersPage(['/admin/users'], '99999999-aaaa-bbbb-cccc-000000000000');

    await screen.findByText('cb.noname');
    fireEvent.click(screen.getByRole('button', { name: 'Khóa… cb.noname' }));
    const lockDialog = await screen.findByRole('dialog');
    expect(within(lockDialog).getByText('cb.noname')).toBeInTheDocument();
    expect(within(lockDialog).queryByText(/\(cb\.noname\)/)).not.toBeInTheDocument();
  });

  it('validates and submits reset password modal without showing the password in feedback', async () => {
    const activeUser = INITIAL_USERS[0];
    const nextSecret = 'test-only-reset-9988';
    mockedFetchAdminUsers.mockResolvedValue(createPageResult([activeUser]));
    mockedResetAdminUserPassword.mockResolvedValueOnce({
      ...activeUser,
      mustChangePassword: true,
    });

    renderAdminUsersPage();
    await screen.findByText('Nguyễn Văn Phường');

    fireEvent.click(screen.getByRole('button', { name: `Đặt lại mật khẩu… ${activeUser.fullName}` }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByRole('button', { name: 'Đặt lại mật khẩu' })).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Mật khẩu mới'), {
      target: { value: 'short' },
    });
    fireEvent.change(within(dialog).getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: 'mismatch' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Đặt lại mật khẩu' }));

    expect(
      await within(dialog).findByText('Mật khẩu mới phải có tối thiểu 8 ký tự.'),
    ).toBeInTheDocument();
    expect(
      await within(dialog).findByText('Mật khẩu nhập lại không khớp.'),
    ).toBeInTheDocument();
    expect(mockedResetAdminUserPassword).not.toHaveBeenCalled();

    fireEvent.change(within(dialog).getByLabelText('Mật khẩu mới'), {
      target: { value: nextSecret },
    });
    fireEvent.change(within(dialog).getByLabelText('Nhập lại mật khẩu mới'), {
      target: { value: nextSecret },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Đặt lại mật khẩu' }));

    await waitFor(() => {
      expect(mockedResetAdminUserPassword).toHaveBeenCalledWith(activeUser.id, {
        newPassword: nextSecret,
      });
    });

    const feedback = await screen.findByText(
      `Đã đặt lại mật khẩu cho tài khoản ${activeUser.username}. Người dùng phải đổi mật khẩu ở lần đăng nhập kế tiếp.`,
    );
    expect(feedback).toBeInTheDocument();
    expect(screen.queryByText(nextSecret)).not.toBeInTheDocument();
  });

  it('displays read-only self-profile fields in table/modal and updates position only', async () => {
    const profileUser: AdminUserProfile = {
      id: 'ffffffff-ffff-ffff-ffff-ffffffffffff',
      username: 'cb.full',
      fullName: 'Hoàng Văn Đủ',
      role: 'WARD_OFFICER',
      unitId: null,
      unitCode: null,
      unitName: null,
      position: 'Chuyên viên văn phòng',
      yearOfBirth: 1991,
      phone: '0909888777',
      email: 'hoang@hoaxuan.gov.vn',
      avatarUrl: '/api/v1/files/hoang?sig=1',
      locked: false,
      lockedAt: null,
      mustChangePassword: false,
    };
    mockedFetchAdminUsers.mockResolvedValue(createPageResult([profileUser]));
    mockedUpdateAdminUser.mockResolvedValueOnce({
      ...profileUser,
      position: 'Phó Trưởng phòng',
    });

    renderAdminUsersPage();

    expect(await screen.findByText('Chuyên viên văn phòng')).toBeInTheDocument();
    expect(screen.getByText('1991')).toBeInTheDocument();
    expect(screen.getByText('0909888777')).toBeInTheDocument();
    expect(screen.getByText('hoang@hoaxuan.gov.vn')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Sửa… Hoàng Văn Đủ' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByText('1991')).toBeInTheDocument();
    expect(within(dialog).getByText('0909888777')).toBeInTheDocument();
    expect(within(dialog).getByText('hoang@hoaxuan.gov.vn')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Chức vụ')).toHaveValue('Chuyên viên văn phòng');

    fireEvent.change(within(dialog).getByLabelText('Chức vụ'), {
      target: { value: '  Phó Trưởng phòng  ' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    await waitFor(() => {
      expect(mockedUpdateAdminUser).toHaveBeenCalledWith(profileUser.id, {
        fullName: 'Hoàng Văn Đủ',
        unitId: null,
        position: 'Phó Trưởng phòng',
      });
    });
  });
});
