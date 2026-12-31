import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  createAdminUser as createAdminUserRequest,
  listAdminUnitAssignmentOptions as listAdminUnitAssignmentOptionsRequest,
  listAdminUsers as listAdminUsersRequest,
  updateAdminUser as updateAdminUserRequest,
} from '@cfrms/api-client';

import {
  createAdminUser,
  fetchAdminUnits,
  fetchAdminUsers,
  updateAdminUser,
} from './adminUsers';
import { ApiRequestError } from './errors';

vi.mock('@cfrms/api-client', () => ({
  listAdminUsers: vi.fn(),
  listAdminUnitAssignmentOptions: vi.fn(),
  createAdminUser: vi.fn(),
  updateAdminUser: vi.fn(),
}));

const mockedListAdminUsers = vi.mocked(listAdminUsersRequest);
const mockedListAdminUnitAssignmentOptions = vi.mocked(
  listAdminUnitAssignmentOptionsRequest,
);
const mockedCreateAdminUser = vi.mocked(createAdminUserRequest);
const mockedUpdateAdminUser = vi.mocked(updateAdminUserRequest);

describe('adminUsers api wrappers', () => {
  beforeEach(() => {
    mockedListAdminUsers.mockReset();
    mockedListAdminUnitAssignmentOptions.mockReset();
    mockedCreateAdminUser.mockReset();
    mockedUpdateAdminUser.mockReset();
  });

  it('passes numeric pagination and omits undefined filters in fetchAdminUsers', async () => {
    const pageResult = {
      page: 2,
      pageSize: 10,
      items: [],
      total: 0,
    };
    mockedListAdminUsers.mockResolvedValueOnce({
      data: pageResult,
      status: 200,
      headers: new Headers(),
    });

    const result = await fetchAdminUsers({
      page: 2,
      pageSize: 10,
      locked: false,
      role: 'WARD_OFFICER',
    });

    expect(result).toEqual(pageResult);
    expect(mockedListAdminUsers).toHaveBeenCalledWith({
      page: 2,
      pageSize: 10,
      locked: false,
      role: 'WARD_OFFICER',
    });

    mockedListAdminUsers.mockResolvedValueOnce({
      data: pageResult,
      status: 200,
      headers: new Headers(),
    });
    await fetchAdminUsers({ page: 1, pageSize: 20 });
    expect(mockedListAdminUsers).toHaveBeenLastCalledWith({
      page: 1,
      pageSize: 20,
    });
  });

  it('unwraps units, creates, updates, and propagates ApiRequestError', async () => {
    const unit = {
      id: '11111111-1111-1111-1111-111111111111',
      code: 'KTHTDT',
      name: 'Phòng KTHTDT',
      unitType: 'SPECIALIZED_DEPARTMENT' as const,
      mode: 'IN_SYSTEM' as const,
    };
    mockedListAdminUnitAssignmentOptions.mockResolvedValueOnce({
      data: { items: [unit] },
      status: 200,
      headers: new Headers(),
    });
    expect(await fetchAdminUnits()).toEqual([unit]);

    const user = {
      id: '22222222-2222-2222-2222-222222222222',
      username: 'cb.1',
      fullName: 'Cán bộ 1',
      role: 'WARD_OFFICER' as const,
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
      mustChangePassword: true,
    };
    mockedCreateAdminUser.mockResolvedValueOnce({
      data: user,
      status: 201,
      headers: new Headers(),
    });
    expect(
      await createAdminUser({
        username: 'cb.1',
        fullName: 'Cán bộ 1',
        role: 'WARD_OFFICER',
        unitId: null,
        initialPassword: 'test-only-api-fixture',
      }),
    ).toEqual(user);

    mockedUpdateAdminUser.mockResolvedValueOnce({
      data: { ...user, fullName: 'Cán bộ Mới' },
      status: 200,
      headers: new Headers(),
    });
    expect(
      await updateAdminUser(user.id, { fullName: 'Cán bộ Mới', unitId: null }),
    ).toMatchObject({ fullName: 'Cán bộ Mới' });

    mockedCreateAdminUser.mockResolvedValueOnce({
      data: {
        code: 'ALREADY_EXISTS',
        message: 'Tên đăng nhập đã tồn tại.',
        fields: [{ field: 'username', message: 'Tên đăng nhập đã tồn tại.' }],
      } as never,
      status: 409,
      headers: new Headers(),
    });
    await expect(
      createAdminUser({
        username: 'cb.1',
        fullName: 'Cán bộ 1',
        role: 'WARD_OFFICER',
        unitId: null,
        initialPassword: 'test-only-api-fixture',
      }),
    ).rejects.toBeInstanceOf(ApiRequestError);
  });
});
