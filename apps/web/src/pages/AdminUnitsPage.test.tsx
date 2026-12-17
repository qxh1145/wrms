import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  createAdminUnit,
  fetchAdminUnitDetails,
  fetchAdminUnitManagementList,
  hideAdminUnit,
  unhideAdminUnit,
  updateAdminUnit,
  type AdminUnitManagementItem,
} from '../api/adminUnits';
import { ApiRequestError } from '../api/errors';
import { AdminUnitsPage } from './AdminUnitsPage';

vi.mock('../api/adminUnits', async () => {
  const actual = await vi.importActual<typeof import('../api/adminUnits')>(
    '../api/adminUnits',
  );
  return {
    ...actual,
    fetchAdminUnitManagementList: vi.fn(),
    fetchAdminUnitDetails: vi.fn(),
    createAdminUnit: vi.fn(),
    updateAdminUnit: vi.fn(),
    hideAdminUnit: vi.fn(),
    unhideAdminUnit: vi.fn(),
  };
});

const mockedFetchUnits = vi.mocked(fetchAdminUnitManagementList);
const mockedFetchUnitDetails = vi.mocked(fetchAdminUnitDetails);
const mockedCreateUnit = vi.mocked(createAdminUnit);
const mockedUpdateUnit = vi.mocked(updateAdminUnit);
const mockedHideUnit = vi.mocked(hideAdminUnit);
const mockedUnhideUnit = vi.mocked(unhideAdminUnit);

const SAMPLE_UNITS: AdminUnitManagementItem[] = [
  {
    id: '11111111-1111-1111-1111-111111111111',
    code: 'KTHTDT',
    name: 'Phòng Kinh tế, Hạ tầng và Đô thị',
    unitType: 'SPECIALIZED_DEPARTMENT',
    mode: 'IN_SYSTEM',
    hiddenAt: null,
    assigneeCount: 2,
    unlockedAssigneeCount: 1,
  },
  {
    id: '22222222-2222-2222-2222-222222222222',
    code: 'TTCU',
    name: 'Trung tâm Cung ứng dịch vụ công',
    unitType: 'PUBLIC_SERVICE_UNIT',
    mode: 'IN_SYSTEM',
    hiddenAt: null,
    assigneeCount: 1,
    unlockedAssigneeCount: 0,
  },
  {
    id: '33333333-3333-3333-3333-333333333333',
    code: 'CAPNUOC',
    name: 'Công ty Cấp nước',
    unitType: 'EXTERNAL_AGENCY',
    mode: 'EXTERNAL',
    hiddenAt: '2026-12-10T09:00:00Z',
    assigneeCount: 0,
    unlockedAssigneeCount: 0,
  },
];

function renderAdminUnitsPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={['/admin/units']}>
        <AdminUnitsPage />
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

describe('AdminUnitsPage', () => {
  beforeEach(() => {
    mockedFetchUnits.mockReset();
    mockedFetchUnitDetails.mockReset();
    mockedCreateUnit.mockReset();
    mockedUpdateUnit.mockReset();
    mockedHideUnit.mockReset();
    mockedUnhideUnit.mockReset();

    mockedFetchUnits.mockResolvedValue(SAMPLE_UNITS);
  });

  it('renders all units including hidden ones and warns only when IN_SYSTEM has no unlocked assignees', async () => {
    renderAdminUnitsPage();

    expect(
      await screen.findByText('Phòng Kinh tế, Hạ tầng và Đô thị'),
    ).toBeInTheDocument();
    expect(screen.getByText('Trung tâm Cung ứng dịch vụ công')).toBeInTheDocument();
    expect(screen.getByText('Công ty Cấp nước')).toBeInTheDocument();

    expect(screen.getByText('Phòng chuyên môn')).toBeInTheDocument();
    expect(screen.getByText('Đơn vị sự nghiệp')).toBeInTheDocument();
    expect(screen.getByText('Ngoài UBND')).toBeInTheDocument();
    expect(screen.getByText('Đã ẩn')).toBeInTheDocument();

    const activeRow = screen
      .getByText('Phòng Kinh tế, Hạ tầng và Đô thị')
      .closest('tr')!;
    expect(
      within(activeRow).queryByText('Chưa có Cán bộ phòng ban hoạt động'),
    ).not.toBeInTheDocument();

    const emptyInSystemRow = screen
      .getByText('Trung tâm Cung ứng dịch vụ công')
      .closest('tr')!;
    expect(
      within(emptyInSystemRow).getByText('Chưa có Cán bộ phòng ban hoạt động'),
    ).toBeInTheDocument();

    const externalRow = screen.getByText('Công ty Cấp nước').closest('tr')!;
    expect(
      within(externalRow).queryByText('Chưa có Cán bộ phòng ban hoạt động'),
    ).not.toBeInTheDocument();
  });

  it('shows the ward-level unit note on create modal, submits creation, and maps 409 ALREADY_EXISTS to code field', async () => {
    mockedCreateUnit
      .mockRejectedValueOnce(
        new ApiRequestError(409, {
          code: 'ALREADY_EXISTS',
          message: 'Mã đơn vị đã tồn tại.',
          fields: [{ field: 'code', message: 'Mã đơn vị đã tồn tại.' }],
        }),
      )
      .mockResolvedValueOnce(undefined);

    renderAdminUnitsPage();
    await screen.findByText('Phòng Kinh tế, Hạ tầng và Đô thị');

    fireEvent.click(screen.getByRole('button', { name: 'Thêm đơn vị…' }));
    const dialog = await screen.findByRole('dialog');
    expect(
      within(dialog).getByText(
        'Lưu ý: Chỉ thêm đơn vị đặt tại phường, không thêm cơ quan cấp thành phố.',
      ),
    ).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Mã đơn vị'), {
      target: { value: 'KTHTDT' },
    });
    fireEvent.change(within(dialog).getByLabelText('Tên đơn vị'), {
      target: { value: 'Đơn vị mới' },
    });
    const selects = within(dialog).getAllByRole('combobox');
    await selectAntdOption(selects[0], 'Đơn vị sự nghiệp');
    await selectAntdOption(selects[1], 'Trong hệ thống (IN_SYSTEM)');

    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm đơn vị' }));

    expect(
      await within(dialog).findByText('Mã đơn vị đã tồn tại.'),
    ).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Mã đơn vị'), {
      target: { value: 'DV_MOI' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm đơn vị' }));

    await waitFor(() => {
      expect(mockedCreateUnit).toHaveBeenLastCalledWith({
        code: 'DV_MOI',
        name: 'Đơn vị mới',
        unitType: 'PUBLIC_SERVICE_UNIT',
        mode: 'IN_SYSTEM',
      });
    });
    expect(
      await screen.findByText('Đã thêm đơn vị Đơn vị mới.'),
    ).toBeInTheDocument();
  }, 10000);

  it('edits unit without sending code and displays 409 UNIT_HAS_ASSIGNEES error', async () => {
    mockedUpdateUnit
      .mockRejectedValueOnce(
        new ApiRequestError(409, {
          code: 'UNIT_HAS_ASSIGNEES',
          message:
            'Không thể chuyển đơn vị sang phối hợp ngoài hệ thống khi còn Cán bộ phòng ban chưa bị khóa.',
        }),
      )
      .mockResolvedValueOnce(undefined);

    renderAdminUnitsPage();
    await screen.findByText('Phòng Kinh tế, Hạ tầng và Đô thị');

    fireEvent.click(
      screen.getByRole('button', {
        name: 'Sửa… Phòng Kinh tế, Hạ tầng và Đô thị',
      }),
    );
    const dialog = await screen.findByRole('dialog');
    const codeInput = within(dialog).getByLabelText('Mã đơn vị');
    expect(codeInput).toHaveAttribute('readonly');

    const selects = within(dialog).getAllByRole('combobox');
    await selectAntdOption(selects[1], 'Phối hợp ngoài hệ thống (EXTERNAL)');
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    expect(
      await within(dialog).findByText(
        'Không thể chuyển đơn vị sang phối hợp ngoài hệ thống khi còn Cán bộ phòng ban chưa bị khóa.',
      ),
    ).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Tên đơn vị'), {
      target: { value: 'Phòng KTHTDT (Đã cập nhật)' },
    });
    await selectAntdOption(selects[1], 'Trong hệ thống (IN_SYSTEM)');
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    await waitFor(() => {
      expect(mockedUpdateUnit).toHaveBeenLastCalledWith(
        '11111111-1111-1111-1111-111111111111',
        {
          name: 'Phòng KTHTDT (Đã cập nhật)',
          unitType: 'SPECIALIZED_DEPARTMENT',
          mode: 'IN_SYSTEM',
        },
      );
    });
    expect(
      await screen.findByText('Đã cập nhật đơn vị Phòng KTHTDT (Đã cập nhật).'),
    ).toBeInTheDocument();
  }, 10000);

  it('opens unit details drawer with assignees fullName, username, and lock status', async () => {
    mockedFetchUnitDetails.mockResolvedValueOnce({
      id: SAMPLE_UNITS[0].id,
      code: SAMPLE_UNITS[0].code,
      name: SAMPLE_UNITS[0].name,
      unitType: SAMPLE_UNITS[0].unitType,
      mode: SAMPLE_UNITS[0].mode,
      hiddenAt: null,
      assignees: [
        { fullName: 'Nguyễn Văn An', username: 'cb.an', locked: false },
        { fullName: 'Trần Thị Bình', username: 'cb.binh', locked: true },
      ],
    });

    renderAdminUnitsPage();
    await screen.findByText('Phòng Kinh tế, Hạ tầng và Đô thị');

    fireEvent.click(
      screen.getByRole('button', {
        name: 'Chi tiết Phòng Kinh tế, Hạ tầng và Đô thị',
      }),
    );

    const drawer = await screen.findByRole('dialog');
    expect(await within(drawer).findByText('Nguyễn Văn An')).toBeInTheDocument();
    expect(within(drawer).getByText('cb.an')).toBeInTheDocument();
    expect(within(drawer).getByText('Đang hoạt động')).toBeInTheDocument();
    expect(within(drawer).getByText('Trần Thị Bình')).toBeInTheDocument();
    expect(within(drawer).getByText('cb.binh')).toBeInTheDocument();
    expect(within(drawer).getByText('Đã khóa')).toBeInTheDocument();
  });

  it('hides and unhides units and surfaces 409 INVALID_STATE error', async () => {
    mockedHideUnit.mockResolvedValueOnce(undefined);
    mockedUnhideUnit.mockRejectedValueOnce(
      new ApiRequestError(409, {
        code: 'INVALID_STATE',
        message: 'Đơn vị hiện không bị ẩn.',
      }),
    );

    renderAdminUnitsPage();
    await screen.findByText('Phòng Kinh tế, Hạ tầng và Đô thị');

    fireEvent.click(
      screen.getByRole('button', {
        name: 'Ẩn Phòng Kinh tế, Hạ tầng và Đô thị',
      }),
    );
    await waitFor(() => {
      expect(mockedHideUnit).toHaveBeenCalledWith(SAMPLE_UNITS[0].id);
    });
    expect(
      await screen.findByText('Đã ẩn đơn vị Phòng Kinh tế, Hạ tầng và Đô thị.'),
    ).toBeInTheDocument();

    fireEvent.click(
      screen.getByRole('button', { name: 'Bỏ ẩn Công ty Cấp nước' }),
    );
    expect(
      await screen.findByText('Đơn vị hiện không bị ẩn.'),
    ).toBeInTheDocument();
  });
});
