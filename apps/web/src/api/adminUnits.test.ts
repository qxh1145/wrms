import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  createAdminUnit as createAdminUnitRequest,
  getAdminUnit as getAdminUnitRequest,
  hideAdminUnit as hideAdminUnitRequest,
  listAdminUnits as listAdminUnitsRequest,
  unhideAdminUnit as unhideAdminUnitRequest,
  updateAdminUnit as updateAdminUnitRequest,
} from '@cfrms/api-client';

import {
  createAdminUnit,
  fetchAdminUnitDetails,
  fetchAdminUnitManagementList,
  hideAdminUnit,
  unhideAdminUnit,
  updateAdminUnit,
} from './adminUnits';
import { ApiRequestError } from './errors';

vi.mock('@cfrms/api-client', () => ({
  listAdminUnits: vi.fn(),
  getAdminUnit: vi.fn(),
  createAdminUnit: vi.fn(),
  updateAdminUnit: vi.fn(),
  hideAdminUnit: vi.fn(),
  unhideAdminUnit: vi.fn(),
}));

const mockedListAdminUnits = vi.mocked(listAdminUnitsRequest);
const mockedGetAdminUnit = vi.mocked(getAdminUnitRequest);
const mockedCreateAdminUnit = vi.mocked(createAdminUnitRequest);
const mockedUpdateAdminUnit = vi.mocked(updateAdminUnitRequest);
const mockedHideAdminUnit = vi.mocked(hideAdminUnitRequest);
const mockedUnhideAdminUnit = vi.mocked(unhideAdminUnitRequest);

describe('adminUnits api wrappers', () => {
  beforeEach(() => {
    mockedListAdminUnits.mockReset();
    mockedGetAdminUnit.mockReset();
    mockedCreateAdminUnit.mockReset();
    mockedUpdateAdminUnit.mockReset();
    mockedHideAdminUnit.mockReset();
    mockedUnhideAdminUnit.mockReset();
  });

  it('unwraps management list, unit details, commands, and ApiRequestError', async () => {
    const unit = {
      id: '11111111-1111-1111-1111-111111111111',
      code: 'KTHTDT',
      name: 'Phòng Kinh tế, Hạ tầng và Đô thị',
      unitType: 'SPECIALIZED_DEPARTMENT' as const,
      mode: 'IN_SYSTEM' as const,
      hiddenAt: null,
      assigneeCount: 2,
      unlockedAssigneeCount: 1,
    };
    mockedListAdminUnits.mockResolvedValueOnce({
      data: { items: [unit] },
      status: 200,
      headers: new Headers(),
    });
    expect(await fetchAdminUnitManagementList()).toEqual([unit]);

    const details = {
      id: unit.id,
      code: unit.code,
      name: unit.name,
      unitType: unit.unitType,
      mode: unit.mode,
      hiddenAt: null,
      assignees: [
        { fullName: 'Nguyễn Văn A', username: 'cb.a', locked: false },
        { fullName: 'Trần Văn B', username: 'cb.b', locked: true },
      ],
    };
    mockedGetAdminUnit.mockResolvedValueOnce({
      data: details,
      status: 200,
      headers: new Headers(),
    });
    expect(await fetchAdminUnitDetails(unit.id)).toEqual(details);

    mockedCreateAdminUnit.mockResolvedValueOnce({
      data: undefined,
      status: 201,
      headers: new Headers(),
    });
    await createAdminUnit({
      code: 'DV_MOI',
      name: 'Đơn vị mới',
      unitType: 'PUBLIC_SERVICE_UNIT',
      mode: 'IN_SYSTEM',
    });
    expect(mockedCreateAdminUnit).toHaveBeenCalledWith({
      code: 'DV_MOI',
      name: 'Đơn vị mới',
      unitType: 'PUBLIC_SERVICE_UNIT',
      mode: 'IN_SYSTEM',
    });

    mockedUpdateAdminUnit.mockResolvedValueOnce({
      data: undefined,
      status: 204,
      headers: new Headers(),
    });
    await updateAdminUnit(unit.id, {
      name: 'Tên mới',
      unitType: 'EXTERNAL_AGENCY',
      mode: 'EXTERNAL',
    });
    expect(mockedUpdateAdminUnit).toHaveBeenCalledWith(unit.id, {
      name: 'Tên mới',
      unitType: 'EXTERNAL_AGENCY',
      mode: 'EXTERNAL',
    });

    mockedHideAdminUnit.mockResolvedValueOnce({
      data: undefined,
      status: 204,
      headers: new Headers(),
    });
    await hideAdminUnit(unit.id);
    expect(mockedHideAdminUnit).toHaveBeenCalledWith(unit.id);

    mockedUnhideAdminUnit.mockResolvedValueOnce({
      data: undefined,
      status: 204,
      headers: new Headers(),
    });
    await unhideAdminUnit(unit.id);
    expect(mockedUnhideAdminUnit).toHaveBeenCalledWith(unit.id);

    mockedUpdateAdminUnit.mockResolvedValueOnce({
      data: {
        code: 'UNIT_HAS_ASSIGNEES',
        message: 'Đơn vị vẫn còn Cán bộ phòng ban chưa bị khóa.',
        fields: null,
      } as never,
      status: 409,
      headers: new Headers(),
    });
    await expect(
      updateAdminUnit(unit.id, { mode: 'EXTERNAL' }),
    ).rejects.toBeInstanceOf(ApiRequestError);
  });
});
