import { useEffect, useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Avatar, Button, Card, Select, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useSearchParams } from 'react-router';

import {
  STAFF_ROLE_LABELS,
  STAFF_ROLE_OPTIONS,
  fetchAdminUnits,
  fetchAdminUsers,
  type AdminUserProfile,
  type ListAdminUsersRole,
  type StaffRole,
} from '../api/adminUsers';
import { fetchMe, type MeProfile } from '../api/auth';
import { AdminLockConfirmModal } from '../components/AdminLockConfirmModal';
import { AdminResetPasswordModal } from '../components/AdminResetPasswordModal';
import { AdminUserModal } from '../components/AdminUserModal';
import { ApiErrorPanel } from '../components/ApiErrorPanel';
import { initialsOf } from '../utils/initials';

type LockedFilterValue = 'active' | 'locked';

const STAFF_ROLES_SET = new Set<StaffRole>(
  STAFF_ROLE_OPTIONS.map((option) => option.value),
);

function parseRoleParam(raw: string | null): ListAdminUsersRole | undefined {
  if (raw && STAFF_ROLES_SET.has(raw as StaffRole)) {
    return raw as ListAdminUsersRole;
  }
  return undefined;
}

function parseLockedParam(raw: string | null): LockedFilterValue | undefined {
  if (raw === 'active' || raw === 'locked') {
    return raw;
  }
  return undefined;
}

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

export function AdminUsersPage() {
  const queryClient = useQueryClient();
  const [searchParams, setSearchParams] = useSearchParams();

  const roleFilter = parseRoleParam(searchParams.get('role'));
  const unitIdFilter = searchParams.get('unitId') || undefined;
  const lockedFilter = parseLockedParam(searchParams.get('locked'));
  const page = parsePositiveIntParam(searchParams.get('page'), 1, 10000);
  const pageSize = parsePositiveIntParam(searchParams.get('pageSize'), 20, 100);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [editingUser, setEditingUser] = useState<AdminUserProfile | null>(null);
  const [lockModalOpen, setLockModalOpen] = useState(false);
  const [lockModalAction, setLockModalAction] = useState<'lock' | 'unlock'>('lock');
  const [lockTargetUser, setLockTargetUser] = useState<AdminUserProfile | null>(null);
  const [resetModalOpen, setResetModalOpen] = useState(false);
  const [resetTargetUser, setResetTargetUser] = useState<AdminUserProfile | null>(null);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);

  const meQuery = useQuery({
    queryKey: ['me'],
    queryFn: fetchMe,
    enabled: false,
  });
  const currentUserId = meQuery.data?.id;

  const lockedBoolean =
    lockedFilter === 'locked' ? true : lockedFilter === 'active' ? false : undefined;

  const usersQuery = useQuery({
    queryKey: [
      'admin-users',
      { role: roleFilter, unitId: unitIdFilter, locked: lockedBoolean, page, pageSize },
    ],
    queryFn: () =>
      fetchAdminUsers({
        role: roleFilter,
        unitId: unitIdFilter,
        locked: lockedBoolean,
        page,
        pageSize,
      }),
  });

  const unitsQuery = useQuery({
    queryKey: ['admin-unit-assignment-options'],
    queryFn: fetchAdminUnits,
  });

  function updateQueryParams(
    updates: Partial<{
      role: ListAdminUsersRole | undefined;
      unitId: string | undefined;
      locked: LockedFilterValue | undefined;
      page: number;
      pageSize: number;
    }>,
    replace = false,
  ) {
    const next = new URLSearchParams(searchParams);
    const mergedRole = 'role' in updates ? updates.role : roleFilter;
    const mergedUnitId = 'unitId' in updates ? updates.unitId : unitIdFilter;
    const mergedLocked = 'locked' in updates ? updates.locked : lockedFilter;
    const mergedPage = updates.page ?? page;
    const mergedPageSize = updates.pageSize ?? pageSize;

    if (mergedRole) {
      next.set('role', mergedRole);
    } else {
      next.delete('role');
    }

    if (mergedUnitId) {
      next.set('unitId', mergedUnitId);
    } else {
      next.delete('unitId');
    }

    if (mergedLocked) {
      next.set('locked', mergedLocked);
    } else {
      next.delete('locked');
    }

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
    const data = usersQuery.data;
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
  }, [usersQuery.data, page, pageSize, searchParams, setSearchParams]);

  const hasActiveFilters =
    roleFilter !== undefined || unitIdFilter !== undefined || lockedFilter !== undefined;

  function handleResetFilters() {
    updateQueryParams({
      role: undefined,
      unitId: undefined,
      locked: undefined,
      page: 1,
    });
  }

  function handleOpenCreate() {
    setModalMode('create');
    setEditingUser(null);
    setModalOpen(true);
  }

  function handleOpenEdit(record: AdminUserProfile) {
    setModalMode('edit');
    setEditingUser(record);
    setModalOpen(true);
  }

  async function handleModalSuccess(
    saved: AdminUserProfile,
    savedMode: 'create' | 'edit',
  ) {
    setModalOpen(false);
    setEditingUser(null);
    setFeedbackMessage(
      savedMode === 'create'
        ? `Đã tạo tài khoản ${saved.username ?? saved.fullName ?? ''}.`
        : `Đã cập nhật tài khoản ${saved.username ?? saved.fullName ?? ''}.`,
    );
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-users'] }),
      queryClient.invalidateQueries({ queryKey: ['account-events'] }),
    ]);
    const cachedMe = queryClient.getQueryData<MeProfile>(['me']);
    if (cachedMe && cachedMe.id === saved.id) {
      await queryClient.invalidateQueries({ queryKey: ['me'] });
    }
  }

  function handleOpenLockModal(record: AdminUserProfile, action: 'lock' | 'unlock') {
    setLockTargetUser(record);
    setLockModalAction(action);
    setLockModalOpen(true);
  }

  async function handleLockModalSuccess(
    updated: AdminUserProfile,
    action: 'lock' | 'unlock',
  ) {
    setLockModalOpen(false);
    setLockTargetUser(null);
    const label = updated.username ?? updated.fullName ?? '';
    setFeedbackMessage(
      action === 'lock'
        ? `Đã khóa tài khoản ${label}.`
        : `Đã mở khóa tài khoản ${label}.`,
    );
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-users'] }),
      queryClient.invalidateQueries({ queryKey: ['account-events'] }),
    ]);
  }

  function handleOpenResetModal(record: AdminUserProfile) {
    setResetTargetUser(record);
    setResetModalOpen(true);
  }

  async function handleResetModalSuccess(updated: AdminUserProfile) {
    setResetModalOpen(false);
    setResetTargetUser(null);
    setFeedbackMessage(
      `Đã đặt lại mật khẩu cho tài khoản ${updated.username ?? updated.fullName ?? ''}. Người dùng phải đổi mật khẩu ở lần đăng nhập kế tiếp.`,
    );
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-users'] }),
      queryClient.invalidateQueries({ queryKey: ['account-events'] }),
    ]);
  }

  const activeUnits = unitsQuery.data ?? [];
  const unitFilterOptions: Array<{ value: string; label: string }> = activeUnits.map((unit) => ({
    value: unit.id,
    label: unit.name,
  }));
  const addedUnitOptionIds = new Set(activeUnits.map((unit) => unit.id));

  if (!unitsQuery.isLoading && !unitsQuery.isError) {
    for (const item of usersQuery.data?.items ?? []) {
      if (item.unitId && !addedUnitOptionIds.has(item.unitId)) {
        addedUnitOptionIds.add(item.unitId);
        unitFilterOptions.push({
          value: item.unitId,
          label: `${item.unitName ?? item.unitId} (đã ẩn)`,
        });
      }
    }
    if (unitIdFilter && !addedUnitOptionIds.has(unitIdFilter)) {
      addedUnitOptionIds.add(unitIdFilter);
      unitFilterOptions.push({
        value: unitIdFilter,
        label: 'Đơn vị đã chọn (đã ẩn / không khả dụng)',
      });
    }
  } else if (unitIdFilter && !addedUnitOptionIds.has(unitIdFilter)) {
    const matchedUser = (usersQuery.data?.items ?? []).find(
      (item) => item.unitId === unitIdFilter && item.unitName,
    );
    addedUnitOptionIds.add(unitIdFilter);
    unitFilterOptions.push({
      value: unitIdFilter,
      label:
        matchedUser?.unitName ??
        (unitsQuery.isLoading
          ? 'Đang tải đơn vị…'
          : 'Đơn vị đã chọn (đã ẩn / không khả dụng)'),
    });
  }

  const columns: ColumnsType<AdminUserProfile> = [
    {
      title: 'Họ và tên',
      dataIndex: 'fullName',
      key: 'fullName',
      render: (value: string | null, record) => (
        <Space size={8}>
          <Avatar
            size={28}
            src={record.avatarUrl ?? undefined}
            alt={record.fullName ?? record.username ?? 'Ảnh đại diện'}
          >
            {initialsOf(record.fullName, record.username)}
          </Avatar>
          <span>{value ?? '—'}</span>
        </Space>
      ),
    },
    {
      title: 'Tên đăng nhập',
      dataIndex: 'username',
      key: 'username',
      render: (value: string | null) => value ?? '—',
    },
    {
      title: 'Vai trò',
      dataIndex: 'role',
      key: 'role',
      render: (role: AdminUserProfile['role']) => STAFF_ROLE_LABELS[role] ?? role,
    },
    {
      title: 'Chức vụ',
      dataIndex: 'position',
      key: 'position',
      render: (value: string | null | undefined) => value ?? '—',
    },
    {
      title: 'Đơn vị xử lý',
      dataIndex: 'unitName',
      key: 'unitName',
      render: (unitName: string | null) => unitName ?? '—',
    },
    {
      title: 'Năm sinh',
      dataIndex: 'yearOfBirth',
      key: 'yearOfBirth',
      render: (value: number | null | undefined) => (value != null ? value : '—'),
    },
    {
      title: 'Số điện thoại',
      dataIndex: 'phone',
      key: 'phone',
      render: (value: string | null | undefined) => value ?? '—',
    },
    {
      title: 'Email',
      dataIndex: 'email',
      key: 'email',
      render: (value: string | null | undefined) => value ?? '—',
    },
    {
      title: 'Trạng thái',
      key: 'status',
      render: (_, record) => (
        <Space size={[4, 4]} wrap>
          <Tag color={record.locked ? 'error' : 'success'}>
            {record.locked ? 'Đã khóa' : 'Đang hoạt động'}
          </Tag>
          {record.mustChangePassword ? <Tag color="warning">Đổi MK lần đầu</Tag> : null}
        </Space>
      ),
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 280,
      render: (_, record) => {
        const displayName = record.fullName?.trim() || record.username?.trim() || '';
        const isSelf = currentUserId !== undefined && record.id === currentUserId;
        return (
          <Space size={[6, 6]} wrap>
            <Button
              size="small"
              aria-label={`Sửa… ${displayName}`.trim()}
              onClick={() => handleOpenEdit(record)}
            >
              Sửa…
            </Button>
            <Button
              size="small"
              disabled={isSelf}
              title={isSelf ? 'Không thể tự đặt lại mật khẩu của chính mình' : undefined}
              aria-label={`Đặt lại mật khẩu… ${displayName}`.trim()}
              onClick={() => handleOpenResetModal(record)}
            >
              Đặt lại mật khẩu…
            </Button>
            {record.locked ? (
              <Button
                size="small"
                aria-label={`Mở khóa… ${displayName}`.trim()}
                onClick={() => handleOpenLockModal(record, 'unlock')}
              >
                Mở khóa…
              </Button>
            ) : (
              <Button
                size="small"
                danger
                disabled={isSelf}
                title={isSelf ? 'Không thể tự khóa tài khoản của chính mình' : undefined}
                aria-label={`Khóa… ${displayName}`.trim()}
                onClick={() => handleOpenLockModal(record, 'lock')}
              >
                Khóa…
              </Button>
            )}
          </Space>
        );
      },
    },
  ];

  return (
    <Space orientation="vertical" size={16} className="admin-users-page">
      <Card>
        <div className="admin-users-toolbar">
          <div>
            <Typography.Title level={2} className="admin-users-heading">
              Danh sách tài khoản cán bộ
            </Typography.Title>
            <Typography.Text type="secondary">
              Quản lý tài khoản Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin.
            </Typography.Text>
          </div>
          <Button type="primary" onClick={handleOpenCreate}>
            Tạo tài khoản…
          </Button>
        </div>

        <div className="admin-users-filters">
          <div className="admin-users-filter-item">
            <label htmlFor="filter-role" className="admin-users-filter-label">
              Vai trò
            </label>
            <Select
              id="filter-role"
              allowClear
              aria-label="Lọc theo vai trò"
              placeholder="Tất cả"
              className="admin-users-filter-select"
              value={roleFilter}
              options={STAFF_ROLE_OPTIONS.map((option) => ({
                value: option.value,
                label: option.label,
              }))}
              onChange={(value) => {
                updateQueryParams({ role: value, page: 1 });
              }}
            />
          </div>

          <div className="admin-users-filter-item">
            <label htmlFor="filter-unit" className="admin-users-filter-label">
              Đơn vị xử lý
            </label>
            <Select
              id="filter-unit"
              allowClear
              aria-label="Lọc theo đơn vị xử lý"
              placeholder="Tất cả"
              className="admin-users-filter-unit"
              value={unitIdFilter}
              loading={unitsQuery.isLoading}
              options={unitFilterOptions}
              onChange={(value) => {
                updateQueryParams({ unitId: value, page: 1 });
              }}
            />
          </div>

          <div className="admin-users-filter-item">
            <label htmlFor="filter-locked" className="admin-users-filter-label">
              Trạng thái
            </label>
            <Select
              id="filter-locked"
              allowClear
              aria-label="Lọc theo trạng thái"
              placeholder="Tất cả"
              className="admin-users-filter-select"
              value={lockedFilter}
              options={[
                { value: 'active', label: 'Đang hoạt động' },
                { value: 'locked', label: 'Đã khóa' },
              ]}
              onChange={(value) => {
                updateQueryParams({ locked: value, page: 1 });
              }}
            />
          </div>

          {hasActiveFilters ? (
            <Button onClick={handleResetFilters} className="admin-users-reset-btn">
              Đặt lại
            </Button>
          ) : null}
        </div>
      </Card>

      {feedbackMessage ? (
        <Alert
          type="success"
          showIcon
          closable={{ onClose: () => setFeedbackMessage(null) }}
          title={feedbackMessage}
        />
      ) : null}

      {unitsQuery.isError ? (
        <Space orientation="vertical" size={8} className="admin-users-page">
          <ApiErrorPanel error={unitsQuery.error} />
          <div>
            <Button
              onClick={() => {
                void unitsQuery.refetch();
              }}
            >
              Thử lại đơn vị
            </Button>
          </div>
        </Space>
      ) : null}

      {usersQuery.isError ? (
        <Space orientation="vertical" size={12} className="admin-users-page">
          <ApiErrorPanel error={usersQuery.error} />
          <div>
            <Button
              onClick={() => {
                void usersQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : (
        <Card>
          <Table<AdminUserProfile>
            rowKey="id"
            aria-label="Tài khoản"
            columns={columns}
            dataSource={usersQuery.data?.items ?? []}
            loading={usersQuery.isLoading || usersQuery.isFetching}
            scroll={{ x: 1120 }}
            rowClassName={(_, index) => (index % 2 === 1 ? 'admin-users-row-alt' : '')}
            locale={{ emptyText: 'Chưa có tài khoản cán bộ phù hợp.' }}
            pagination={{
              current: page,
              pageSize,
              total: usersQuery.data?.total ?? 0,
              showSizeChanger: true,
              pageSizeOptions: [10, 20, 50],
              showTotal: (total) => `Tổng ${total} tài khoản`,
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

      <AdminUserModal
        open={modalOpen}
        mode={modalMode}
        user={editingUser}
        units={unitsQuery.data ?? []}
        unitsLoading={unitsQuery.isLoading}
        unitsError={unitsQuery.isError}
        onCancel={() => {
          setModalOpen(false);
          setEditingUser(null);
        }}
        onSuccess={handleModalSuccess}
      />

      <AdminLockConfirmModal
        open={lockModalOpen}
        action={lockModalAction}
        user={lockTargetUser}
        onCancel={() => {
          setLockModalOpen(false);
          setLockTargetUser(null);
        }}
        onSuccess={handleLockModalSuccess}
      />

      <AdminResetPasswordModal
        open={resetModalOpen}
        user={resetTargetUser}
        onCancel={() => {
          setResetModalOpen(false);
          setResetTargetUser(null);
        }}
        onSuccess={handleResetModalSuccess}
      />
    </Space>
  );
}
