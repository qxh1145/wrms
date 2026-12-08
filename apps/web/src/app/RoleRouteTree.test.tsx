import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { describe, expect, it } from 'vitest';

import type { ConfigProjectionResponse } from '@cfrms/api-client';

import { RoleRouteTree } from './RoleRouteTree';
import type { WebRole, WebScreen } from './roles';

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
    expect(screen.getByRole('menuitem', { name: 'Trang chủ' })).not.toHaveClass(
      'ant-menu-item-selected',
    );
  });
});
