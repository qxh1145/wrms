import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { describe, expect, it, vi } from 'vitest';

import type { ConfigProjectionResponse } from '@cfrms/api-client';

import {
  fetchAdminAccountEvents,
  fetchOfficerAccountEvents,
} from '../api/accountEvents';
import { fetchAdminCatalog } from '../api/adminCatalog';
import { fetchAdminSettings } from '../api/adminSettings';
import { fetchAdminUnitManagementList } from '../api/adminUnits';
import { fetchAdminUnits, fetchAdminUsers } from '../api/adminUsers';
import { fetchMe } from '../api/auth';
import { RoleRouteTree } from './RoleRouteTree';
import type { WebRole, WebScreen } from './roles';

vi.mock('../api/accountEvents', async () => {
  const actual = await vi.importActual<typeof import('../api/accountEvents')>(
    '../api/accountEvents',
  );
  return {
    ...actual,
    fetchAdminAccountEvents: vi.fn(),
    fetchOfficerAccountEvents: vi.fn(),
  };
});

vi.mock('../api/auth', async () => {
  const actual = await vi.importActual<typeof import('../api/auth')>('../api/auth');
  return {
    ...actual,
    fetchMe: vi.fn(),
  };
});

vi.mock('../api/adminSettings', async () => {
  const actual = await vi.importActual<typeof import('../api/adminSettings')>(
    '../api/adminSettings',
  );
  return {
    ...actual,
    fetchAdminSettings: vi.fn(),
  };
});

vi.mock('../api/adminUnits', async () => {
  const actual = await vi.importActual<typeof import('../api/adminUnits')>(
    '../api/adminUnits',
  );
  return {
    ...actual,
    fetchAdminUnitManagementList: vi.fn(),
  };
});

vi.mock('../api/adminCatalog', async () => {
  const actual = await vi.importActual<typeof import('../api/adminCatalog')>(
    '../api/adminCatalog',
  );
  return {
    ...actual,
    fetchAdminCatalog: vi.fn(),
  };
});

vi.mock('../api/adminUsers', async () => {
  const actual = await vi.importActual<typeof import('../api/adminUsers')>(
    '../api/adminUsers',
  );
  return {
    ...actual,
    fetchAdminUsers: vi.fn(),
    fetchAdminUnits: vi.fn(),
  };
});

const config = {
  sourceUrl: 'https://example.test/wrms',
  commit: 'abc1234',
} satisfies Pick<ConfigProjectionResponse, 'sourceUrl' | 'commit'>;
const roleCases: ReadonlyArray<readonly [WebRole, string]> = [
  ['ADMIN', 'Admin'],
  ['WARD_OFFICER', 'Cán bộ phường'],
  ['WARD_LEADER', 'Lãnh đạo · Chỉ xem'],
];

describe('role route registry', () => {
  it.each(roleCases)('builds the shared shell for %s', (role, label) => {
    render(
      <MemoryRouter initialEntries={['/']}>
        <RoleRouteTree role={role} config={config} />
      </MemoryRouter>,
    );

    expect(screen.getByText(label)).toBeInTheDocument();
    expect(screen.getByRole('menu')).toBeInTheDocument();
    expect(
      screen.getByRole('menuitem', { name: 'Giới thiệu' }),
    ).toBeInTheDocument();
    expect(screen.getByTestId('notification-slot')).toBeInTheDocument();
  });

  it('keeps the red-alert area available for roles that receive alerts', () => {
    render(
      <MemoryRouter initialEntries={['/']}>
        <RoleRouteTree role="ADMIN" config={config} />
      </MemoryRouter>,
    );

    expect(screen.getByTestId('alert-band-slot')).toBeInTheDocument();
  });

  it('omits alert-band-slot for WARD_LEADER and renders Thông báo slot button for WARD_OFFICER', () => {
    const { unmount } = render(
      <MemoryRouter initialEntries={['/']}>
        <RoleRouteTree role="WARD_LEADER" config={config} />
      </MemoryRouter>,
    );
    expect(screen.queryByTestId('alert-band-slot')).not.toBeInTheDocument();
    unmount();

    render(
      <MemoryRouter initialEntries={['/']}>
        <RoleRouteTree role="WARD_OFFICER" config={config} />
      </MemoryRouter>,
    );
    expect(
      screen.getByRole('button', { name: 'Thông báo, sẽ có trong Epic 9' }),
    ).toBeDisabled();
  });

  it('highlights the active feature screen and supports hidden detail routes', () => {
    const customScreens: readonly WebScreen[] = [
      { path: '', label: 'Trang chủ', element: <div>Home</div> },
      { path: 'queue', label: 'Hàng chờ', element: <div>Queue</div> },
      {
        path: 'queue/:id',
        label: 'Chi tiết nhóm',
        element: <div>Detail</div>,
        inMenu: false,
      },
    ];

    const { unmount } = render(
      <MemoryRouter initialEntries={['/queue']}>
        <RoleRouteTree role="ADMIN" config={config} screens={customScreens} />
      </MemoryRouter>,
    );

    expect(screen.getByRole('heading', { name: 'Hàng chờ' })).toBeInTheDocument();
    expect(screen.getByRole('menuitem', { name: 'Hàng chờ' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(screen.getByRole('menuitem', { name: 'Trang chủ' })).not.toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      screen.queryByRole('menuitem', { name: 'Chi tiết nhóm' }),
    ).not.toBeInTheDocument();
    unmount();

    render(
      <MemoryRouter initialEntries={['/queue/42']}>
        <RoleRouteTree role="ADMIN" config={config} screens={customScreens} />
      </MemoryRouter>,
    );

    expect(
      screen.getByRole('heading', { name: 'Chi tiết nhóm' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('menuitem', { name: 'Hàng chờ' })).toHaveClass(
      'ant-menu-item-selected',
    );
  });

  it('renders not found title when visiting an unknown path', () => {
    render(
      <MemoryRouter initialEntries={['/khong-ton-tai']}>
        <RoleRouteTree role="WARD_LEADER" config={config} />
      </MemoryRouter>,
    );

    expect(
      screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
    ).toBeInTheDocument();
    expect(
      screen.getByRole('menuitem', { name: 'Trang chủ' }),
    ).not.toHaveClass('ant-menu-item-selected');
  });

  it('exposes Quản trị / Tài khoản menu and /admin/users route only to ADMIN', async () => {
    vi.mocked(fetchAdminUnits).mockResolvedValue([]);
    vi.mocked(fetchAdminUsers).mockResolvedValue({
      page: 1,
      pageSize: 20,
      items: [],
      total: 0,
    });
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    const { unmount } = render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/admin/users']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );

    expect(screen.getByText('Quản trị')).toBeInTheDocument();
    expect(screen.getByRole('menuitem', { name: 'Tài khoản' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      await screen.findByRole('heading', { name: 'Danh sách tài khoản cán bộ' }),
    ).toBeInTheDocument();
    unmount();

    // Clicking menu item navigates from / to /admin/users for ADMIN.
    const navQueryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    const { unmount: unmountNav } = render(
      <QueryClientProvider client={navQueryClient}>
        <MemoryRouter initialEntries={['/']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );
    fireEvent.click(screen.getByRole('menuitem', { name: 'Tài khoản' }));
    expect(
      await screen.findByRole('heading', { name: 'Danh sách tài khoản cán bộ' }),
    ).toBeInTheDocument();
    unmountNav();

    for (const nonAdminRole of ['WARD_OFFICER', 'WARD_LEADER'] as const) {
      const { unmount: unmountNonAdmin } = render(
        <MemoryRouter initialEntries={['/admin/users']}>
          <RoleRouteTree role={nonAdminRole} config={config} />
        </MemoryRouter>,
      );

      expect(
        screen.queryByRole('menuitem', { name: 'Tài khoản' }),
      ).not.toBeInTheDocument();
      expect(
        screen.queryByRole('menuitem', { name: 'Đơn vị xử lý' }),
      ).not.toBeInTheDocument();
      expect(
        screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
      ).toBeInTheDocument();
      unmountNonAdmin();
    }
  });

  it('exposes Quản trị / Đơn vị xử lý menu and /admin/units route only to ADMIN', async () => {
    vi.mocked(fetchAdminUnitManagementList).mockResolvedValue([]);
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    const { unmount } = render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/admin/units']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );

    expect(screen.getByRole('menuitem', { name: 'Đơn vị xử lý' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      await screen.findByRole('heading', { name: 'Danh sách Đơn vị xử lý' }),
    ).toBeInTheDocument();
    unmount();

    for (const nonAdminRole of ['WARD_OFFICER', 'WARD_LEADER'] as const) {
      const { unmount: unmountNonAdmin } = render(
        <MemoryRouter initialEntries={['/admin/units']}>
          <RoleRouteTree role={nonAdminRole} config={config} />
        </MemoryRouter>,
      );

      expect(
        screen.queryByRole('menuitem', { name: 'Đơn vị xử lý' }),
      ).not.toBeInTheDocument();
      expect(
        screen.queryByRole('menuitem', { name: 'Cấu hình hệ thống' }),
      ).not.toBeInTheDocument();
      expect(
        screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
      ).toBeInTheDocument();
      unmountNonAdmin();
    }
  });

  it('exposes Quản trị / Cấu hình hệ thống menu and /admin/settings route only to ADMIN', async () => {
    vi.mocked(fetchAdminSettings).mockResolvedValue([]);
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    const { unmount } = render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/admin/settings']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );

    expect(screen.getByRole('menuitem', { name: 'Cấu hình hệ thống' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      await screen.findByRole('heading', { level: 2, name: 'Cấu hình hệ thống' }),
    ).toBeInTheDocument();
    unmount();

    for (const nonAdminRole of ['WARD_OFFICER', 'WARD_LEADER'] as const) {
      const { unmount: unmountNonAdmin } = render(
        <MemoryRouter initialEntries={['/admin/settings']}>
          <RoleRouteTree role={nonAdminRole} config={config} />
        </MemoryRouter>,
      );

      expect(
        screen.queryByRole('menuitem', { name: 'Cấu hình hệ thống' }),
      ).not.toBeInTheDocument();
      expect(
        screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
      ).toBeInTheDocument();
      unmountNonAdmin();
    }
  });

  it('exposes Quản trị / Danh mục menu and /admin/catalog route only to ADMIN', async () => {
    vi.mocked(fetchAdminCatalog).mockResolvedValue([]);
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    const { unmount } = render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/admin/catalog']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );

    expect(screen.getByRole('menuitem', { name: 'Danh mục' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      await screen.findByRole('heading', { name: 'Danh mục' }),
    ).toBeInTheDocument();
    unmount();

    for (const nonAdminRole of ['WARD_OFFICER', 'WARD_LEADER'] as const) {
      const { unmount: unmountNonAdmin } = render(
        <MemoryRouter initialEntries={['/admin/catalog']}>
          <RoleRouteTree role={nonAdminRole} config={config} />
        </MemoryRouter>,
      );

      expect(
        screen.queryByRole('menuitem', { name: 'Danh mục' }),
      ).not.toBeInTheDocument();
      expect(
        screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
      ).toBeInTheDocument();
      unmountNonAdmin();
    }
  });

  it('exposes Nhật ký tài khoản routes according to role scope', async () => {
    vi.mocked(fetchAdminAccountEvents).mockResolvedValue({
      page: 1,
      pageSize: 20,
      items: [],
      total: 0,
    });
    vi.mocked(fetchOfficerAccountEvents).mockResolvedValue({
      page: 1,
      pageSize: 20,
      items: [],
      total: 0,
    });

    const adminClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    const { unmount: unmountAdmin } = render(
      <QueryClientProvider client={adminClient}>
        <MemoryRouter initialEntries={['/admin/account-events']}>
          <RoleRouteTree role="ADMIN" config={config} />
        </MemoryRouter>
      </QueryClientProvider>,
    );
    expect(screen.getByRole('menuitem', { name: 'Nhật ký tài khoản' })).toHaveClass(
      'ant-menu-item-selected',
    );
    expect(
      await screen.findByRole('heading', { name: 'Nhật ký sự kiện tài khoản' }),
    ).toBeInTheDocument();
    unmountAdmin();

    // ADMIN cannot open officer route.
    const { unmount: unmountAdminOfficer } = render(
      <MemoryRouter initialEntries={['/officer/account-events']}>
        <RoleRouteTree role="ADMIN" config={config} />
      </MemoryRouter>,
    );
    expect(
      screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
    ).toBeInTheDocument();
    unmountAdminOfficer();

    for (const officerRole of ['WARD_OFFICER', 'WARD_LEADER'] as const) {
      const officerClient = new QueryClient({
        defaultOptions: { queries: { retry: false } },
      });
      const { unmount: unmountOfficer } = render(
        <QueryClientProvider client={officerClient}>
          <MemoryRouter initialEntries={['/officer/account-events']}>
            <RoleRouteTree role={officerRole} config={config} />
          </MemoryRouter>
        </QueryClientProvider>,
      );
      expect(screen.getByRole('menuitem', { name: 'Nhật ký tài khoản' })).toHaveClass(
        'ant-menu-item-selected',
      );
      expect(
        await screen.findByRole('heading', { name: 'Nhật ký sự kiện tài khoản' }),
      ).toBeInTheDocument();
      unmountOfficer();

      // Officer/Leader cannot open admin account events route.
      const { unmount: unmountDenied } = render(
        <MemoryRouter initialEntries={['/admin/account-events']}>
          <RoleRouteTree role={officerRole} config={config} />
        </MemoryRouter>,
      );
      expect(
        screen.getByRole('heading', { name: 'Không tìm thấy trang' }),
      ).toBeInTheDocument();
      unmountDenied();
    }
  });

  it('navigates to /profile from header account dropdown, renders avatarUrl, and clears active sidebar item', async () => {
    vi.mocked(fetchMe).mockResolvedValue({
      id: '99999999-9999-9999-9999-999999999999',
      username: 'officer.one',
      fullName: 'Trần Văn Phường',
      role: 'WARD_OFFICER',
      mustChangePassword: false,
      unitId: null,
      unitCode: null,
      unitName: null,
      position: null,
      yearOfBirth: null,
      phone: null,
      email: null,
      avatarUrl: '/api/v1/files/officer?sig=1',
      registeredAt: null,
    });
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/']}>
          <RoleRouteTree
            role="WARD_OFFICER"
            config={config}
            user={{
              fullName: 'Trần Văn Phường',
              username: 'officer.one',
              avatarUrl: '/api/v1/files/officer?sig=1',
            }}
          />
        </MemoryRouter>
      </QueryClientProvider>,
    );

    const headerAvatar = screen.getByRole('img', { name: 'Trần Văn Phường' });
    expect(headerAvatar).toHaveAttribute('src', '/api/v1/files/officer?sig=1');

    fireEvent.click(screen.getByRole('button', { name: 'Tài khoản Trần Văn Phường' }));
    fireEvent.click(await screen.findByRole('menuitem', { name: 'Hồ sơ' }));

    expect(await screen.findByRole('heading', { level: 1, name: 'Hồ sơ' })).toBeInTheDocument();
    expect(await screen.findByText('officer.one')).toBeInTheDocument();
    expect(screen.getByRole('menuitem', { name: 'Trang chủ' })).not.toHaveClass(
      'ant-menu-item-selected',
    );
  });
});
