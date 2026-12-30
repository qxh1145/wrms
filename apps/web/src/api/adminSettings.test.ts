import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  listAdminSettings as listAdminSettingsRequest,
  updateAdminSetting as updateAdminSettingRequest,
} from '@cfrms/api-client';

import { fetchAdminSettings, updateAdminSetting } from './adminSettings';
import { ApiRequestError } from './errors';

vi.mock('@cfrms/api-client', () => ({
  listAdminSettings: vi.fn(),
  updateAdminSetting: vi.fn(),
}));

const mockedListAdminSettings = vi.mocked(listAdminSettingsRequest);
const mockedUpdateAdminSetting = vi.mocked(updateAdminSettingRequest);

describe('adminSettings api wrappers', () => {
  beforeEach(() => {
    mockedListAdminSettings.mockReset();
    mockedUpdateAdminSetting.mockReset();
  });

  it('unwraps settings list, update response, and ApiRequestError', async () => {
    const setting = {
      key: 'max_photos_per_report',
      valueType: 'INTEGER' as const,
      value: '5',
      updatedAt: '2026-12-16T10:00:00Z',
    };
    mockedListAdminSettings.mockResolvedValueOnce({
      data: { items: [setting] },
      status: 200,
      headers: new Headers(),
    });
    expect(await fetchAdminSettings()).toEqual([setting]);

    const updated = {
      ...setting,
      value: '8',
      updatedAt: '2026-12-16T10:05:00Z',
    };
    mockedUpdateAdminSetting.mockResolvedValueOnce({
      data: updated,
      status: 200,
      headers: new Headers(),
    });
    expect(
      await updateAdminSetting('max_photos_per_report', { value: '8' }),
    ).toEqual(updated);
    expect(mockedUpdateAdminSetting).toHaveBeenCalledWith(
      'max_photos_per_report',
      { value: '8' },
    );

    mockedUpdateAdminSetting.mockResolvedValueOnce({
      data: {
        code: 'VALIDATION_FAILED',
        message: 'Dữ liệu gửi lên không hợp lệ.',
        fields: [
          {
            field: 'value',
            message: 'Giá trị phải là số nguyên dương lớn hơn 0.',
          },
        ],
      } as never,
      status: 400,
      headers: new Headers(),
    });
    await expect(
      updateAdminSetting('max_photos_per_report', { value: '0' }),
    ).rejects.toBeInstanceOf(ApiRequestError);
  });
});
