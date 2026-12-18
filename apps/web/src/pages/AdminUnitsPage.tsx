import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';

import {
  UNIT_MODE_LABELS,
  UNIT_TYPE_LABELS,
  fetchAdminUnitManagementList,
  hideAdminUnit,
  unhideAdminUnit,
  type AdminUnitManagementItem,
} from '../api/adminUnits';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { AdminUnitDetailsModal } from '../components/AdminUnitDetailsModal';
import { AdminUnitModal } from '../components/AdminUnitModal';
import { ApiErrorPanel } from '../components/ApiErrorPanel';

function resolveActionError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    return error.apiError?.message?.trim() || error.message.trim() || 'Không thể cập nhật trạng thái đơn vị.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể cập nhật trạng thái đơn vị.';
}

export function AdminUnitsPage() {
  const queryClient = useQueryClient();

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [editingUnit, setEditingUnit] = useState<AdminUnitManagementItem | null>(null);
  const [detailUnitId, setDetailUnitId] = useState<string | null>(null);
  const [togglingUnitId, setTogglingUnitId] = useState<string | null>(null);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const unitsQuery = useQuery({
    queryKey: ['admin-units'],
    queryFn: fetchAdminUnitManagementList,
  });

  async function invalidateUnitQueries() {
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-units'] }),
      queryClient.invalidateQueries({ queryKey: ['admin-unit-assignment-options'] }),
      queryClient.invalidateQueries({ queryKey: ['admin-unit-detail'] }),
    ]);
  }

  function handleOpenCreate() {
    setActionError(null);
    setModalMode('create');
    setEditingUnit(null);
    setModalOpen(true);
  }

  function handleOpenEdit(record: AdminUnitManagementItem) {
    setActionError(null);
    setModalMode('edit');
    setEditingUnit(record);
    setModalOpen(true);
  }

  async function handleModalSuccess(unitName: string, savedMode: 'create' | 'edit') {
    setModalOpen(false);
    setEditingUnit(null);
    setActionError(null);
    setFeedbackMessage(
      savedMode === 'create'
        ? `Đã thêm đơn vị ${unitName}.`
        : `Đã cập nhật đơn vị ${unitName}.`,
    );
    await invalidateUnitQueries();
  }

  async function handleToggleVisibility(record: AdminUnitManagementItem) {
    if (togglingUnitId) {
      return;
    }
    setTogglingUnitId(record.id);
    setActionError(null);
    setFeedbackMessage(null);
    try {
      if (record.hiddenAt) {
        await unhideAdminUnit(record.id);
        setFeedbackMessage(`Đã bỏ ẩn đơn vị ${record.name}.`);
      } else {
        await hideAdminUnit(record.id);
        setFeedbackMessage(`Đã ẩn đơn vị ${record.name}.`);
      }
      await invalidateUnitQueries();
    } catch (error: unknown) {
      setActionError(resolveActionError(error));
    } finally {
      setTogglingUnitId(null);
    }
  }

  const columns: ColumnsType<AdminUnitManagementItem> = [
    {
      title: 'Mã',
      dataIndex: 'code',
      key: 'code',
      width: 120,
    },
    {
      title: 'Tên đơn vị',
      dataIndex: 'name',
      key: 'name',
      render: (name: string, record) => (
        <Space size={[6, 4]} wrap>
          <span>{name}</span>
          {record.hiddenAt ? <Tag>Đã ẩn</Tag> : null}
        </Space>
      ),
    },
    {
      title: 'Loại',
      dataIndex: 'unitType',
      key: 'unitType',
      render: (unitType: AdminUnitManagementItem['unitType']) =>
        UNIT_TYPE_LABELS[unitType] ?? unitType,
    },
    {
      title: 'Chế độ',
      dataIndex: 'mode',
      key: 'mode',
      render: (mode: AdminUnitManagementItem['mode']) => (
        <Tag color={mode === 'IN_SYSTEM' ? 'blue' : 'default'}>
          {UNIT_MODE_LABELS[mode] ?? mode}
        </Tag>
      ),
    },
    {
      title: 'Số Cán bộ phòng ban',
      key: 'assigneeCount',
      render: (_, record) => {
        const missingActiveAssignees =
          record.mode === 'IN_SYSTEM' && record.unlockedAssigneeCount === 0;
        return (
          <Space orientation="vertical" size={4}>
            <span>
              {record.assigneeCount === record.unlockedAssigneeCount
                ? `${record.unlockedAssigneeCount} cán bộ`
                : `${record.unlockedAssigneeCount} đang hoạt động / ${record.assigneeCount} tổng`}
            </span>
            {missingActiveAssignees ? (
              <Tag color="warning">Chưa có Cán bộ phòng ban hoạt động</Tag>
            ) : null}
          </Space>
        );
      },
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 240,
      render: (_, record) => {
        const isHidden = Boolean(record.hiddenAt);
        return (
          <Space size={8} wrap>
            <Button
              size="small"
              aria-label={`Chi tiết ${record.name}`}
              onClick={() => setDetailUnitId(record.id)}
            >
              Chi tiết
            </Button>
            <Button
              size="small"
              aria-label={`Sửa… ${record.name}`}
              onClick={() => handleOpenEdit(record)}
            >
              Sửa…
            </Button>
            <Button
              size="small"
              loading={togglingUnitId === record.id}
              aria-label={`${isHidden ? 'Bỏ ẩn' : 'Ẩn'} ${record.name}`}
              onClick={() => {
                void handleToggleVisibility(record);
              }}
            >
              {isHidden ? 'Bỏ ẩn' : 'Ẩn'}
            </Button>
          </Space>
        );
      },
    },
  ];

  return (
    <Space orientation="vertical" size={16} className="admin-units-page">
      <Card>
        <div className="admin-users-toolbar">
          <div>
            <Typography.Title level={2} className="admin-users-heading">
              Danh sách Đơn vị xử lý
            </Typography.Title>
            <Typography.Text type="secondary">
              Thêm, sửa, ẩn/bỏ ẩn Đơn vị xử lý, đặt chế độ nhận việc và xem danh sách Cán bộ phòng ban thuộc từng đơn vị.
            </Typography.Text>
          </div>
          <Button type="primary" onClick={handleOpenCreate}>
            Thêm đơn vị…
          </Button>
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

      {actionError ? (
        <Alert
          type="error"
          showIcon
          closable={{ onClose: () => setActionError(null) }}
          title={actionError}
        />
      ) : null}

      {unitsQuery.isError ? (
        <Space orientation="vertical" size={12} className="admin-units-page">
          <ApiErrorPanel error={unitsQuery.error} />
          <div>
            <Button
              onClick={() => {
                void unitsQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : (
        <Card>
          <Table<AdminUnitManagementItem>
            rowKey="id"
            aria-label="Đơn vị xử lý"
            columns={columns}
            dataSource={unitsQuery.data ?? []}
            loading={unitsQuery.isLoading || unitsQuery.isFetching}
            scroll={{ x: 860 }}
            pagination={false}
            rowClassName={(record, index) =>
              record.hiddenAt
                ? 'admin-unit-row-hidden'
                : index % 2 === 1
                  ? 'admin-users-row-alt'
                  : ''
            }
            locale={{ emptyText: 'Chưa có Đơn vị xử lý nào.' }}
          />
        </Card>
      )}

      <AdminUnitModal
        open={modalOpen}
        mode={modalMode}
        unit={editingUnit}
        onCancel={() => {
          setModalOpen(false);
          setEditingUnit(null);
        }}
        onSuccess={handleModalSuccess}
      />

      <AdminUnitDetailsModal
        open={Boolean(detailUnitId)}
        unitId={detailUnitId}
        onClose={() => setDetailUnitId(null)}
      />
    </Space>
  );
}
