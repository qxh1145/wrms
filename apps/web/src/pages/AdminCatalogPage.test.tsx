import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  createAdminCategory,
  createAdminDomain,
  fetchAdminCatalog,
  hideAdminCategory,
  hideAdminDomain,
  unhideAdminCategory,
  unhideAdminDomain,
  updateAdminCategory,
  updateAdminDomain,
  type AdminDomainItem,
} from '../api/adminCatalog';
import { ApiRequestError } from '../api/errors';
import { AdminCatalogPage } from './AdminCatalogPage';

vi.mock('../api/adminCatalog', async () => {
  const actual = await vi.importActual<typeof import('../api/adminCatalog')>(
    '../api/adminCatalog',
  );
  return {
    ...actual,
    fetchAdminCatalog: vi.fn(),
    createAdminDomain: vi.fn(),
    updateAdminDomain: vi.fn(),
    hideAdminDomain: vi.fn(),
    unhideAdminDomain: vi.fn(),
    createAdminCategory: vi.fn(),
    updateAdminCategory: vi.fn(),
    hideAdminCategory: vi.fn(),
    unhideAdminCategory: vi.fn(),
  };
});

const mockedFetchCatalog = vi.mocked(fetchAdminCatalog);
const mockedCreateDomain = vi.mocked(createAdminDomain);
const mockedUpdateDomain = vi.mocked(updateAdminDomain);
const mockedHideDomain = vi.mocked(hideAdminDomain);
const mockedUnhideDomain = vi.mocked(unhideAdminDomain);
const mockedCreateCategory = vi.mocked(createAdminCategory);
const mockedUpdateCategory = vi.mocked(updateAdminCategory);
const mockedHideCategory = vi.mocked(hideAdminCategory);
const mockedUnhideCategory = vi.mocked(unhideAdminCategory);

const PILOT_ID = '11111111-1111-1111-1111-111111111111';
const NOISE_ID = '22222222-2222-2222-2222-222222222222';

const SAMPLE_CATALOG: AdminDomainItem[] = [
  {
    id: PILOT_ID,
    code: 'RAC_VE_SINH',
    name: 'Rác và vệ sinh môi trường',
    pilot: true,
    hiddenAt: null,
    categories: [
      { id: 'c1111111-1111-1111-1111-111111111111', code: 'RAC_TON_DONG', name: 'Rác tồn đọng', hiddenAt: null },
      {
        id: 'c2222222-2222-2222-2222-222222222222',
        code: 'XAC_DONG_VAT',
        name: 'Xác động vật',
        hiddenAt: '2026-12-10T09:00:00Z',
      },
    ],
  },
  {
    id: NOISE_ID,
    code: 'TIENG_ON',
    name: 'Tiếng ồn',
    pilot: false,
    hiddenAt: '2026-12-11T09:00:00Z',
    categories: [
      { id: 'c3333333-3333-3333-3333-333333333333', code: 'KARAOKE', name: 'Karaoke', hiddenAt: null },
    ],
  },
];

function renderPage() {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={['/admin/catalog']}>
        <AdminCatalogPage />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

function rowOf(text: string): HTMLElement {
  return screen.getByText(text).closest('tr')!;
}

async function selectAntdOption(combobox: HTMLElement, optionText: string) {
  fireEvent.mouseDown(combobox);
  const candidates = await screen.findAllByTitle(optionText);
  const option =
    candidates.find((el) => el.classList.contains('ant-select-item-option')) ??
    candidates[candidates.length - 1];
  fireEvent.click(option);
}

describe('AdminCatalogPage', () => {
  beforeEach(() => {
    for (const mock of [
      mockedFetchCatalog,
      mockedCreateDomain,
      mockedUpdateDomain,
      mockedHideDomain,
      mockedUnhideDomain,
      mockedCreateCategory,
      mockedUpdateCategory,
      mockedHideCategory,
      mockedUnhideCategory,
    ]) {
      mock.mockReset();
    }
    mockedFetchCatalog.mockResolvedValue(SAMPLE_CATALOG);
  });

  it('renders the two-level tree with hidden, pilot and derived visibility states and no AI controls', async () => {
    renderPage();

    expect(await screen.findByText('Rác và vệ sinh môi trường')).toBeInTheDocument();
    expect(screen.getByText('Rác tồn đọng')).toBeInTheDocument();
    expect(screen.getByText('Karaoke')).toBeInTheDocument();
    expect(screen.getByText('thí điểm')).toBeInTheDocument();

    expect(within(rowOf('Xác động vật')).getByText('Đang ẩn')).toBeInTheDocument();
    expect(within(rowOf('Tiếng ồn')).getByText('Đang ẩn')).toBeInTheDocument();
    expect(within(rowOf('Rác tồn đọng')).getByText('Đang hiện')).toBeInTheDocument();

    const karaokeRow = rowOf('Karaoke');
    expect(within(karaokeRow).getByText('Đang hiện')).toBeInTheDocument();
    expect(
      within(karaokeRow).getByText('Người dân không thấy vì Lĩnh vực đang ẩn'),
    ).toBeInTheDocument();
    expect(within(karaokeRow).getByRole('button', { name: 'Ẩn… Karaoke' })).toBeInTheDocument();
    expect(
      within(rowOf('Xác động vật')).queryByText('Người dân không thấy vì Lĩnh vực đang ẩn'),
    ).not.toBeInTheDocument();

    expect(screen.queryByRole('switch')).not.toBeInTheDocument();
    expect(screen.queryByText(/\bAI\b/)).not.toBeInTheDocument();
  });

  it('shows no hide button for the pilot domain but keeps rename available', async () => {
    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    const pilotRow = rowOf('Rác và vệ sinh môi trường');
    expect(within(pilotRow).queryByRole('button', { name: /^Ẩn…/ })).not.toBeInTheDocument();
    expect(
      within(pilotRow).getByText('Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị.'),
    ).toBeInTheDocument();
    expect(
      within(pilotRow).getByRole('button', { name: 'Đổi tên hiển thị… Rác và vệ sinh môi trường' }),
    ).toBeInTheDocument();
  });

  it('creates a domain, maps 409 ALREADY_EXISTS to the code field and keeps the input', async () => {
    mockedCreateDomain
      .mockRejectedValueOnce(
        new ApiRequestError(409, {
          code: 'ALREADY_EXISTS',
          message: 'Mã Lĩnh vực đã tồn tại.',
          fields: [{ field: 'code', message: 'Mã Lĩnh vực đã tồn tại.' }],
        }),
      )
      .mockResolvedValueOnce(undefined);

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(screen.getByRole('button', { name: 'Thêm Lĩnh vực…' }));
    const dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Mã'), { target: { value: ' TIENG_ON ' } });
    fireEvent.change(within(dialog).getByLabelText('Tên hiển thị'), {
      target: { value: '  Cây xanh  ' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm' }));

    expect(await within(dialog).findByText('Mã Lĩnh vực đã tồn tại.')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Tên hiển thị')).toHaveValue('  Cây xanh  ');
    expect(mockedCreateDomain).toHaveBeenLastCalledWith({ code: 'TIENG_ON', name: 'Cây xanh' });

    fireEvent.change(within(dialog).getByLabelText('Mã'), { target: { value: 'CAY_XANH' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm' }));

    await waitFor(() => {
      expect(mockedCreateDomain).toHaveBeenLastCalledWith({ code: 'CAY_XANH', name: 'Cây xanh' });
    });
    expect(await screen.findByText('Đã lưu Lĩnh vực Cây xanh.')).toBeInTheDocument();
    expect(mockedFetchCatalog.mock.calls.length).toBeGreaterThanOrEqual(2);
  }, 10000);

  it('creates a category without a code field and maps backend field errors', async () => {
    mockedCreateCategory
      .mockRejectedValueOnce(
        new ApiRequestError(400, {
          code: 'VALIDATION_FAILED',
          message: 'Dữ liệu không hợp lệ.',
          fields: [{ field: 'domainId', message: 'Lĩnh vực không tồn tại.' }],
        }),
      )
      .mockResolvedValueOnce(undefined);

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(screen.getByRole('button', { name: 'Thêm Loại phản ánh…' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).queryByLabelText('Mã')).not.toBeInTheDocument();

    await selectAntdOption(within(dialog).getByRole('combobox'), 'Tiếng ồn (đang ẩn)');
    fireEvent.change(within(dialog).getByLabelText('Tên'), { target: { value: ' Loa kẹo kéo ' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm' }));

    expect(await within(dialog).findByText('Lĩnh vực không tồn tại.')).toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('button', { name: 'Thêm' }));
    await waitFor(() => {
      expect(mockedCreateCategory).toHaveBeenCalledTimes(2);
    });
    expect(mockedCreateCategory).toHaveBeenLastCalledWith({ domainId: NOISE_ID, name: 'Loa kẹo kéo' });
    expect(mockedCreateCategory.mock.calls[1][0]).not.toHaveProperty('code');
    expect(await screen.findByText('Đã lưu Loại phản ánh Loa kẹo kéo.')).toBeInTheDocument();
  }, 10000);

  it('renames domain and category sending only the name with read-only code and domain', async () => {
    mockedUpdateDomain.mockResolvedValueOnce(undefined);
    mockedUpdateCategory.mockResolvedValueOnce(undefined);

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(
      screen.getByRole('button', { name: 'Đổi tên hiển thị… Rác và vệ sinh môi trường' }),
    );
    let dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByLabelText('Mã')).toHaveAttribute('readonly');
    expect(within(dialog).getByLabelText('Mã')).toHaveValue('RAC_VE_SINH');
    fireEvent.change(within(dialog).getByLabelText('Tên hiển thị'), {
      target: { value: 'Rác thải đô thị' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateDomain).toHaveBeenCalledWith(PILOT_ID, { name: 'Rác thải đô thị' });
    });
    expect(await screen.findByText('Đã lưu tên hiển thị Rác thải đô thị.')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Đổi tên hiển thị… Karaoke' }));
    dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByLabelText('Lĩnh vực')).toHaveValue('Tiếng ồn');
    expect(within(dialog).getByLabelText('Lĩnh vực')).toHaveAttribute('readonly');
    fireEvent.change(within(dialog).getByLabelText('Tên hiển thị'), {
      target: { value: 'Karaoke tự phát' },
    });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    await waitFor(() => {
      expect(mockedUpdateCategory).toHaveBeenCalledWith('c3333333-3333-3333-3333-333333333333', {
        name: 'Karaoke tự phát',
      });
    });
  }, 10000);

  it('confirms before hiding with the kind-specific copy and cancel does not call the API', async () => {
    mockedHideCategory.mockResolvedValueOnce(undefined);

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(screen.getByRole('button', { name: 'Ẩn… Rác tồn đọng' }));
    let dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByText('Ẩn Rác tồn đọng?')).toBeInTheDocument();
    expect(
      within(dialog).getByText(
        'Người dân không chọn được Loại này khi gửi phản ánh mới; phản ánh cũ vẫn hiện đúng tên.',
      ),
    ).toBeInTheDocument();
    expect(within(dialog).getByText('Hiện lại được bất cứ lúc nào.')).toBeInTheDocument();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Hủy' }));
    expect(mockedHideCategory).not.toHaveBeenCalled();

    fireEvent.click(screen.getByRole('button', { name: 'Ẩn… Rác tồn đọng' }));
    dialog = await screen.findByRole('dialog');
    fireEvent.click(within(dialog).getByRole('button', { name: 'Ẩn' }));
    await waitFor(() => {
      expect(mockedHideCategory).toHaveBeenCalledWith('c1111111-1111-1111-1111-111111111111');
    });
    expect(await screen.findByText('Đã ẩn Rác tồn đọng.')).toBeInTheDocument();
  });

  it('uses the domain copy in the hide dialog', async () => {
    mockedFetchCatalog.mockResolvedValue([
      SAMPLE_CATALOG[0],
      { ...SAMPLE_CATALOG[1], hiddenAt: null },
    ]);
    mockedHideDomain.mockResolvedValueOnce(undefined);

    renderPage();
    await screen.findByText('Tiếng ồn');

    fireEvent.click(screen.getByRole('button', { name: 'Ẩn… Tiếng ồn' }));
    const dialog = await screen.findByRole('dialog');
    expect(
      within(dialog).getByText(
        'Người dân không chọn được Lĩnh vực này và mọi Loại của nó khi gửi phản ánh mới.',
      ),
    ).toBeInTheDocument();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Ẩn' }));
    await waitFor(() => {
      expect(mockedHideDomain).toHaveBeenCalledWith(NOISE_ID);
    });
  });

  it('unhides immediately without a dialog and surfaces 409 INVALID_STATE', async () => {
    mockedUnhideDomain.mockResolvedValueOnce(undefined);
    mockedUnhideCategory.mockRejectedValueOnce(
      new ApiRequestError(409, {
        code: 'INVALID_STATE',
        message: 'Loại phản ánh hiện không bị ẩn.',
      }),
    );

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(screen.getByRole('button', { name: 'Hiện lại Tiếng ồn' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    await waitFor(() => {
      expect(mockedUnhideDomain).toHaveBeenCalledWith(NOISE_ID);
    });
    expect(await screen.findByText('Đã hiện lại Tiếng ồn.')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Hiện lại Xác động vật' }));
    expect(await screen.findByText('Loại phản ánh hiện không bị ẩn.')).toBeInTheDocument();
  });

  it('shows the backend code under the name for both domains and categories', async () => {
    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    const expectations: Array<[string, string]> = [
      ['Rác và vệ sinh môi trường', 'RAC_VE_SINH'],
      ['Rác tồn đọng', 'RAC_TON_DONG'],
      ['Xác động vật', 'XAC_DONG_VAT'],
      ['Tiếng ồn', 'TIENG_ON'],
      ['Karaoke', 'KARAOKE'],
    ];
    for (const [name, code] of expectations) {
      const nameCell = screen.getByText(name).closest('td')!;
      const codeLine = within(nameCell).getByText(code);
      expect(codeLine).toHaveClass('admin-catalog-code-sub');
      expect(screen.getByText(name).compareDocumentPosition(codeLine)).toBe(
        Node.DOCUMENT_POSITION_FOLLOWING,
      );
    }
  });

  it.each([
    ['succeeds', true],
    ['fails', false],
  ])(
    'disables every unhide button while one unhide is pending and re-enables after it %s',
    async (_label, succeeds) => {
      let settle: () => void = () => {};
      mockedUnhideDomain.mockImplementationOnce(
        () =>
          new Promise<void>((resolve, reject) => {
            settle = succeeds
              ? () => resolve()
              : () =>
                  reject(
                    new ApiRequestError(409, {
                      code: 'INVALID_STATE',
                      message: 'Lĩnh vực hiện không bị ẩn.',
                    }),
                  );
          }),
      );

      renderPage();
      await screen.findByText('Rác và vệ sinh môi trường');

      const domainButton = screen.getByRole('button', { name: 'Hiện lại Tiếng ồn' });
      const categoryButton = screen.getByRole('button', { name: 'Hiện lại Xác động vật' });
      fireEvent.click(domainButton);

      await waitFor(() => {
        expect(domainButton).toBeDisabled();
      });
      expect(categoryButton).toBeDisabled();
      expect(domainButton).toHaveAttribute('aria-busy', 'true');
      expect(domainButton).toHaveTextContent('Đang hiện lại…');
      expect(categoryButton).toHaveAttribute('aria-busy', 'false');
      expect(categoryButton).toHaveTextContent('Hiện lại');

      fireEvent.click(categoryButton);
      expect(mockedUnhideCategory).not.toHaveBeenCalled();

      settle();
      expect(
        await screen.findByText(succeeds ? 'Đã hiện lại Tiếng ồn.' : 'Lĩnh vực hiện không bị ẩn.'),
      ).toBeInTheDocument();
      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Hiện lại Xác động vật' })).toBeEnabled();
      });
      expect(screen.getByRole('button', { name: 'Hiện lại Tiếng ồn' })).toBeEnabled();
      expect(screen.getByRole('button', { name: 'Hiện lại Tiếng ồn' })).toHaveTextContent(
        'Hiện lại',
      );
    },
  );

  it('blocks double submission while a create request is in flight', async () => {
    let resolveCreate: () => void = () => {};
    mockedCreateDomain.mockImplementationOnce(
      () =>
        new Promise<void>((resolve) => {
          resolveCreate = resolve;
        }),
    );

    renderPage();
    await screen.findByText('Rác và vệ sinh môi trường');

    fireEvent.click(screen.getByRole('button', { name: 'Thêm Lĩnh vực…' }));
    const dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Mã'), { target: { value: 'CAY_XANH' } });
    fireEvent.change(within(dialog).getByLabelText('Tên hiển thị'), { target: { value: 'Cây xanh' } });
    const submit = within(dialog).getByRole('button', { name: 'Thêm' });
    fireEvent.click(submit);
    await waitFor(() => {
      expect(mockedCreateDomain).toHaveBeenCalledTimes(1);
    });
    fireEvent.click(submit);
    fireEvent.click(submit);
    expect(mockedCreateDomain).toHaveBeenCalledTimes(1);
    resolveCreate();
    expect(await screen.findByText('Đã lưu Lĩnh vực Cây xanh.')).toBeInTheDocument();
  });

  it('shows the error panel with a retry button when loading fails', async () => {
    mockedFetchCatalog.mockRejectedValueOnce(
      new ApiRequestError(500, { code: 'INTERNAL_ERROR', message: 'Đã xảy ra lỗi hệ thống.' }),
    );

    renderPage();

    const retry = await screen.findByRole('button', { name: 'Thử lại' });
    fireEvent.click(retry);
    expect(await screen.findByText('Rác và vệ sinh môi trường')).toBeInTheDocument();
  });
});
