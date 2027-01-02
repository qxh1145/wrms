import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  fetchAdminAccountEvents,
  fetchOfficerAccountEvents,
  type AccountEventPageResult,
} from '../api/accountEvents';
import { ApiRequestError } from '../api/errors';
import { AccountEventsPage } from './AccountEventsPage';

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

const mockedFetchAdminEvents = vi.mocked(fetchAdminAccountEvents);
const mockedFetchOfficerEvents = vi.mocked(fetchOfficerAccountEvents);

const SAMPLE_PAGE: AccountEventPageResult = {
  page: 1,
  pageSize: 20,
  total: 3,
  items: [
    {
      id: '33333333-3333-3333-3333-333333333333',
      eventType: 'ACCOUNT_PROFILE_UPDATED',
      actorType: 'USER',
      actorUserId: 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
      actorUsername: 'cb.phuong',
      actorFullName: 'Nguyễn Văn Phường',
      targetUserId: 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
      targetUsername: 'cb.phuong',
      targetFullName: 'Nguyễn Văn Phường',
      occurredAt: '2026-12-20T06:20:00Z',
    },
    {
      id: '11111111-1111-1111-1111-111111111111',
      eventType: 'ACCOUNT_LOCKED',
      actorType: 'USER',
      actorUserId: 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
      actorUsername: 'admin.root',
      actorFullName: 'Quản trị viên',
      targetUserId: 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
      targetUsername: 'cb.phuong',
      targetFullName: 'Nguyễn Văn Phường',
      occurredAt: '2026-12-20T06:15:00Z',
    },
    {
      id: '22222222-2222-2222-2222-222222222222',
      eventType: 'INITIAL_ADMIN_CREATED',
      actorType: 'SYSTEM',
      actorUserId: null,
      actorUsername: null,
      actorFullName: null,
      targetUserId: 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
      targetUsername: 'admin.root',
      targetFullName: 'Quản trị viên',
      occurredAt: '2026-12-20T05:00:00Z',
    },
  ],
};

function renderPage(scope: 'admin' | 'officer', initialEntries = ['/']) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={initialEntries}>
        <AccountEventsPage scope={scope} />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('AccountEventsPage', () => {
  beforeEach(() => {
    mockedFetchAdminEvents.mockReset();
    mockedFetchOfficerEvents.mockReset();
  });

  it('renders admin account events with Vietnamese labels and SYSTEM actor', async () => {
    mockedFetchAdminEvents.mockResolvedValueOnce(SAMPLE_PAGE);
    renderPage('admin');

    expect(await screen.findByText('Khóa tài khoản')).toBeInTheDocument();
    expect(screen.getByText('Cập nhật hồ sơ cá nhân')).toBeInTheDocument();
    expect(screen.getByText('Khởi tạo Admin đầu tiên')).toBeInTheDocument();
    expect(screen.getByText('Hệ thống')).toBeInTheDocument();
    expect(screen.getAllByText('Nguyễn Văn Phường').length).toBeGreaterThanOrEqual(1);
    expect(screen.getAllByText('cb.phuong').length).toBeGreaterThanOrEqual(1);
    expect(mockedFetchAdminEvents).toHaveBeenCalledWith({ page: 1, pageSize: 20 });
    expect(mockedFetchOfficerEvents).not.toHaveBeenCalled();
  });

  it('fetches officer endpoint for officer scope and supports error retry', async () => {
    mockedFetchOfficerEvents
      .mockRejectedValueOnce(new ApiRequestError(500, { message: 'Lỗi tải nhật ký.' }))
      .mockResolvedValueOnce(SAMPLE_PAGE);

    renderPage('officer', ['/officer/account-events?page=2&pageSize=10']);

    expect(await screen.findByText('Lỗi tải nhật ký.')).toBeInTheDocument();
    expect(mockedFetchOfficerEvents).toHaveBeenCalledWith({ page: 2, pageSize: 10 });

    fireEvent.click(screen.getByRole('button', { name: 'Thử lại' }));
    await waitFor(() => {
      expect(mockedFetchOfficerEvents).toHaveBeenCalledTimes(2);
    });
    expect(await screen.findByText('Khóa tài khoản')).toBeInTheDocument();
  });
});
