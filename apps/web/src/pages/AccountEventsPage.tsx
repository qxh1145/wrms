import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Button, Card, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useSearchParams } from 'react-router';

import {
  ACCOUNT_EVENT_TYPE_LABELS,
  HISTORY_ACTOR_TYPE_LABELS,
  fetchAdminAccountEvents,
  fetchOfficerAccountEvents,
  type AccountEventItem,
  type HistoryEventType,
} from '../api/accountEvents';
import { ApiErrorPanel } from '../components/ApiErrorPanel';

interface AccountEventsPageProps {
  scope: 'admin' | 'officer';
}

const EVENT_TAG_COLORS: Partial<Record<HistoryEventType, string>> = {
  INITIAL_ADMIN_CREATED: 'purple',
  ACCOUNT_CREATED: 'green',
  ACCOUNT_UPDATED: 'blue',
  ACCOUNT_LOCKED: 'red',
  ACCOUNT_UNLOCKED: 'cyan',
  ACCOUNT_PASSWORD_RESET: 'orange',
  ACCOUNT_PROFILE_UPDATED: 'geekblue',
  ACCOUNT_ACTION: 'default',
};

const DATE_TIME_FORMATTER = new Intl.DateTimeFormat('vi-VN', {
  dateStyle: 'short',
  timeStyle: 'medium',
  timeZone: 'Asia/Ho_Chi_Minh',
});

function parsePositiveIntParam(
  raw: string | null,
  fallback: number,
  max: number,
): number {
  if (!raw) {
    return fallback;
  }
  const parsed = Number.parseInt(raw, 10);
  if (!Number.isFinite(parsed) || parsed < 1 || parsed > max) {
    return fallback;
  }
  return parsed;
}

function formatOccurredAt(raw: string): string {
  const date = new Date(raw);
  if (Number.isNaN(date.getTime())) {
    return raw;
  }
  return DATE_TIME_FORMATTER.format(date);
}

function renderAccountCell(
  fullName: string | null | undefined,
  username: string | null | undefined,
  userId: string | null | undefined,
) {
  if (fullName && username) {
    return (
      <div>
        <div>{fullName}</div>
        <div className="account-events-secondary">{username}</div>
      </div>
    );
  }
  if (fullName) {
    return fullName;
  }
  if (username) {
    return username;
  }
  if (userId) {
    return <span className="account-events-secondary">{userId}</span>;
  }
  return '—';
}

export function AccountEventsPage({ scope }: AccountEventsPageProps) {
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parsePositiveIntParam(searchParams.get('page'), 1, 10000);
  const pageSize = parsePositiveIntParam(searchParams.get('pageSize'), 20, 100);

  const eventsQuery = useQuery({
    queryKey: ['account-events', scope, { page, pageSize }],
    queryFn: () =>
      scope === 'admin'
        ? fetchAdminAccountEvents({ page, pageSize })
        : fetchOfficerAccountEvents({ page, pageSize }),
  });

  function updateQueryParams(
    updates: { page?: number; pageSize?: number },
    replace = false,
  ) {
    const next = new URLSearchParams(searchParams);
    const mergedPage = updates.page ?? page;
    const mergedPageSize = updates.pageSize ?? pageSize;

    if (mergedPage > 1) {
      next.set('page', String(mergedPage));
    } else {
      next.delete('page');
    }

    if (mergedPageSize !== 20) {
      next.set('pageSize', String(mergedPageSize));
    } else {
      next.delete('pageSize');
    }

    setSearchParams(next, { replace });
  }

  useEffect(() => {
    const data = eventsQuery.data;
    if (!data || data.items.length > 0 || data.total === 0 || page <= 1) {
      return;
    }
    const maxPage = Math.max(1, Math.ceil(data.total / pageSize));
    if (page > maxPage) {
      const next = new URLSearchParams(searchParams);
      if (maxPage > 1) {
        next.set('page', String(maxPage));
      } else {
        next.delete('page');
      }
      setSearchParams(next, { replace: true });
    }
  }, [eventsQuery.data, page, pageSize, searchParams, setSearchParams]);

  const columns: ColumnsType<AccountEventItem> = [
    {
      title: 'Thời điểm',
      dataIndex: 'occurredAt',
      key: 'occurredAt',
      width: 190,
      render: (value: string) => formatOccurredAt(value),
    },
    {
      title: 'Loại sự kiện',
      dataIndex: 'eventType',
      key: 'eventType',
      width: 220,
      render: (eventType: HistoryEventType) => (
        <Tag color={EVENT_TAG_COLORS[eventType] ?? 'default'}>
          {ACCOUNT_EVENT_TYPE_LABELS[eventType] ?? eventType}
        </Tag>
      ),
    },
    {
      title: 'Người thao tác',
      key: 'actor',
      render: (_, record) => {
        if (record.actorType !== 'USER') {
          return HISTORY_ACTOR_TYPE_LABELS[record.actorType] ?? record.actorType;
        }
        return renderAccountCell(
          record.actorFullName,
          record.actorUsername,
          record.actorUserId,
        );
      },
    },
    {
      title: 'Tài khoản bị tác động',
      key: 'target',
      render: (_, record) =>
        renderAccountCell(
          record.targetFullName,
          record.targetUsername,
          record.targetUserId,
        ),
    },
  ];

  return (
    <Space orientation="vertical" size={16} className="account-events-page">
      <Card>
        <Typography.Title level={2} className="admin-users-heading">
          Nhật ký sự kiện tài khoản
        </Typography.Title>
        <Typography.Text type="secondary">
          Danh sách các sự kiện tạo, cập nhật, khóa, mở khóa và đặt lại mật khẩu tài khoản (mới nhất trước).
        </Typography.Text>
      </Card>

      {eventsQuery.isError ? (
        <Space orientation="vertical" size={12} className="account-events-page">
          <ApiErrorPanel error={eventsQuery.error} />
          <div>
            <Button
              onClick={() => {
                void eventsQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : (
        <Card>
          <Table<AccountEventItem>
            rowKey="id"
            aria-label="Nhật ký sự kiện tài khoản"
            columns={columns}
            dataSource={eventsQuery.data?.items ?? []}
            loading={eventsQuery.isLoading || eventsQuery.isFetching}
            scroll={{ x: 760 }}
            rowClassName={(_, index) => (index % 2 === 1 ? 'admin-users-row-alt' : '')}
            locale={{ emptyText: 'Chưa có sự kiện tài khoản nào.' }}
            pagination={{
              current: page,
              pageSize,
              total: eventsQuery.data?.total ?? 0,
              showSizeChanger: true,
              pageSizeOptions: [10, 20, 50, 100],
              showTotal: (total) => `Tổng ${total} sự kiện`,
              onChange: (nextPage, nextSize) => {
                if (nextSize !== pageSize) {
                  updateQueryParams({ pageSize: nextSize, page: 1 });
                } else {
                  updateQueryParams({ page: nextPage });
                }
              },
            }}
          />
        </Card>
      )}
    </Space>
  );
}
