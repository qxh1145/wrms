import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  fetchAdminSettings,
  formatSettingUpdatedAt,
  updateAdminSetting,
  type AdminSettingItemResponse,
} from '../api/adminSettings';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { AdminSettingsPage } from './AdminSettingsPage';

vi.mock('../api/adminSettings', async () => {
  const actual = await vi.importActual<typeof import('../api/adminSettings')>(
    '../api/adminSettings',
  );
  return {
    ...actual,
    fetchAdminSettings: vi.fn(),
    updateAdminSetting: vi.fn(),
  };
});

const mockedFetchSettings = vi.mocked(fetchAdminSettings);
const mockedUpdateSetting = vi.mocked(updateAdminSetting);

const SAMPLE_SETTINGS: AdminSettingItemResponse[] = [
  {
    key: 'max_photos_per_report',
    valueType: 'INTEGER',
    value: '5',
    updatedAt: '2026-12-16T08:00:00Z',
  },
  {
    key: 'night_window_start',
    valueType: 'STRING',
    value: '22:00',
    updatedAt: '2026-12-16T08:00:00Z',
  },
  {
    key: 'consent_text',
    valueType: 'STRING',
    value: 'Nội dung đồng ý mặc định',
    updatedAt: '2026-12-16T08:00:00Z',
  },
  {
    key: 'consent_version',
    valueType: 'INTEGER',
    value: '1',
    updatedAt: '2026-12-16T08:00:00Z',
  },
];

function renderAdminSettingsPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });
  queryClient.setQueryData(['client-config'], { maxPhotosPerReport: 5 });
  const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries');
  const view = render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={['/admin/settings']}>
        <AdminSettingsPage />
      </MemoryRouter>
    </QueryClientProvider>,
  );
  return { ...view, queryClient, invalidateSpy };
}

describe('AdminSettingsPage', () => {
  beforeEach(() => {
    mockedFetchSettings.mockReset();
    mockedUpdateSetting.mockReset();
    mockedFetchSettings.mockResolvedValue(SAMPLE_SETTINGS);
  });

  it('renders settings table with types, values, updated timestamps, and read-only consent_version', async () => {
    renderAdminSettingsPage();

    expect(await screen.findByText('max_photos_per_report')).toBeInTheDocument();

    for (const setting of SAMPLE_SETTINGS) {
      const row = screen.getByText(setting.key).closest('tr')!;
      expect(within(row).getByText(setting.valueType)).toBeInTheDocument();
      expect(within(row).getByText(setting.value)).toBeInTheDocument();
      expect(
        within(row).getAllByText(formatSettingUpdatedAt(setting.updatedAt)).length,
      ).toBeGreaterThanOrEqual(1);
    }

    const versionRow = screen.getByText('consent_version').closest('tr')!;
    expect(within(versionRow).getAllByText('Chỉ đọc').length).toBeGreaterThanOrEqual(1);
    expect(
      within(versionRow).getByRole('button', { name: 'Chỉ đọc consent_version' }),
    ).toBeDisabled();
    expect(
      within(versionRow).queryByRole('button', { name: 'Sửa… consent_version' }),
    ).not.toBeInTheDocument();
  });

  it('keeps entered value on ApiError field validation and invalidates admin-settings and client-config on save', async () => {
    const updatedItem: AdminSettingItemResponse = {
      key: 'max_photos_per_report',
      valueType: 'INTEGER',
      value: '8',
      updatedAt: '2026-12-16T09:15:00Z',
    };
    mockedUpdateSetting
      .mockRejectedValueOnce(
        new ApiRequestError(400, {
          code: 'VALIDATION_FAILED',
          message: 'Dữ liệu gửi lên không hợp lệ.',
          fields: [
            {
              field: 'value',
              message: 'Giá trị phải là số nguyên dương lớn hơn 0.',
            },
          ],
        }),
      )
      .mockResolvedValueOnce(updatedItem);

    mockedFetchSettings
      .mockResolvedValueOnce(SAMPLE_SETTINGS)
      .mockResolvedValueOnce([
        updatedItem,
        ...SAMPLE_SETTINGS.slice(1),
      ]);

    const { invalidateSpy } = renderAdminSettingsPage();
    await screen.findByText('max_photos_per_report');

    fireEvent.click(
      screen.getByRole('button', { name: 'Sửa… max_photos_per_report' }),
    );
    const dialog = await screen.findByRole('dialog');
    const input = within(dialog).getByLabelText('Giá trị') as HTMLInputElement;
    expect(input.value).toBe('5');

    fireEvent.change(input, { target: { value: '-1' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    expect(
      await within(dialog).findByText('Giá trị phải là số nguyên dương lớn hơn 0.'),
    ).toBeInTheDocument();
    expect((within(dialog).getByLabelText('Giá trị') as HTMLInputElement).value).toBe('-1');

    fireEvent.change(input, { target: { value: '8' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    await waitFor(() => {
      expect(mockedUpdateSetting).toHaveBeenLastCalledWith('max_photos_per_report', {
        value: '8',
      });
    });
    expect(
      await screen.findByText('Đã cập nhật cấu hình max_photos_per_report.'),
    ).toBeInTheDocument();
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['admin-settings'] });
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['client-config'] });
  });

  it('shows Alert on network error and preserves entered value', async () => {
    mockedUpdateSetting.mockRejectedValueOnce(new ApiNetworkError());

    renderAdminSettingsPage();
    await screen.findByText('consent_text');

    fireEvent.click(screen.getByRole('button', { name: 'Sửa… consent_text' }));
    const dialog = await screen.findByRole('dialog');
    expect(
      within(dialog).getByText(
        'Khi thay đổi nội dung đồng ý, hệ thống sẽ tự động tăng consent_version lên +1 trong cùng giao dịch.',
      ),
    ).toBeInTheDocument();

    const textarea = within(dialog).getByLabelText('Giá trị') as HTMLTextAreaElement;
    fireEvent.change(textarea, { target: { value: 'Nội dung mới chưa lưu' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    expect(
      await within(dialog).findByText(
        'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
      ),
    ).toBeInTheDocument();
    expect(
      (within(dialog).getByLabelText('Giá trị') as HTMLTextAreaElement).value,
    ).toBe('Nội dung mới chưa lưu');
  });

  it('clears stale value field errors on modal reopen and on network-error resubmission', async () => {
    mockedUpdateSetting
      .mockRejectedValueOnce(
        new ApiRequestError(400, {
          code: 'VALIDATION_FAILED',
          message: 'Dữ liệu gửi lên không hợp lệ.',
          fields: [{ field: 'value', message: 'Lỗi trường giá trị ban đầu.' }],
        }),
      )
      .mockRejectedValueOnce(
        new ApiRequestError(400, {
          code: 'VALIDATION_FAILED',
          message: 'Dữ liệu gửi lên không hợp lệ.',
          fields: [{ field: 'value', message: 'Lỗi trường giá trị lần hai.' }],
        }),
      )
      .mockRejectedValueOnce(new ApiNetworkError());

    renderAdminSettingsPage();
    await screen.findByText('max_photos_per_report');

    // 1. Trigger field error, close modal, and verify stale error is cleared on reopen
    fireEvent.click(
      screen.getByRole('button', { name: 'Sửa… max_photos_per_report' }),
    );
    let dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Giá trị'), {
      target: { value: '-1' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    expect(
      await within(dialog).findByText('Lỗi trường giá trị ban đầu.'),
    ).toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('button', { name: 'Hủy' }));

    fireEvent.click(
      screen.getByRole('button', { name: 'Sửa… max_photos_per_report' }),
    );
    dialog = await screen.findByRole('dialog');
    await waitFor(() => {
      expect(
        within(dialog).queryByText('Lỗi trường giá trị ban đầu.'),
      ).not.toBeInTheDocument();
    });
    expect((within(dialog).getByLabelText('Giá trị') as HTMLInputElement).value).toBe('5');

    // 2. Trigger field error, then resubmit with network error and verify stale field error clears
    fireEvent.change(within(dialog).getByLabelText('Giá trị'), {
      target: { value: '0' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    expect(
      await within(dialog).findByText('Lỗi trường giá trị lần hai.'),
    ).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Giá trị'), {
      target: { value: '7' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    expect(
      await within(dialog).findByText(
        'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
      ),
    ).toBeInTheDocument();
    await waitFor(() => {
      expect(
        within(dialog).queryByText('Lỗi trường giá trị lần hai.'),
      ).not.toBeInTheDocument();
    });
    expect((within(dialog).getByLabelText('Giá trị') as HTMLInputElement).value).toBe('7');
  });
});
