import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Descriptions, Drawer, Space, Spin, Table, Tag } from 'antd';
import type { ColumnsType } from 'antd/es/table';

import {
  UNIT_MODE_LABELS,
  UNIT_TYPE_LABELS,
  fetchAdminUnitDetails,
  type AdminUnitMemberResponse,
} from '../api/adminUnits';
import { ApiErrorPanel } from './ApiErrorPanel';

interface AdminUnitDetailsModalProps {
  open: boolean;
  unitId: string | null;
  onClose: () => void;
}

export function AdminUnitDetailsModal({
  open,
  unitId,
  onClose,
}: AdminUnitDetailsModalProps) {
  const detailsQuery = useQuery({
    queryKey: ['admin-unit-detail', unitId],
    queryFn: () => fetchAdminUnitDetails(unitId!),
    enabled: open && Boolean(unitId),
  });

  const detail = detailsQuery.data;
  const unlockedAssignees =
    detail?.assignees.filter((member) => !member.locked).length ?? 0;

  const memberColumns: ColumnsType<AdminUnitMemberResponse> = [
    {
      title: 'Họ và tên',
      dataIndex: 'fullName',
      key: 'fullName',
      render: (value: string | null) => value ?? '—',
    },
    {
      title: 'Tên đăng nhập',
      dataIndex: 'username',
      key: 'username',
      render: (value: string | null) => value ?? '—',
    },
    {
      title: 'Trạng thái khóa',
      dataIndex: 'locked',
      key: 'locked',
      render: (locked: boolean) => (
        <Tag color={locked ? 'error' : 'success'}>
          {locked ? 'Đã khóa' : 'Đang hoạt động'}
        </Tag>
      ),
    },
  ];

  return (
    <Drawer
      open={open}
      title={detail ? `Chi tiết đơn vị: ${detail.name}` : 'Chi tiết đơn vị xử lý'}
      size="large"
      onClose={onClose}
      destroyOnHidden
    >
      {detailsQuery.isLoading ? (
        <div className="admin-unit-detail-loading">
          <Spin size="large" />
        </div>
      ) : detailsQuery.isError ? (
        <Space orientation="vertical" size={12} className="admin-units-page">
          <ApiErrorPanel error={detailsQuery.error} />
          <div>
            <Button
              onClick={() => {
                void detailsQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : detail ? (
        <Space orientation="vertical" size={16} className="admin-units-page">
          {detail.mode === 'IN_SYSTEM' && unlockedAssignees === 0 ? (
            <Alert
              type="warning"
              showIcon
              title="Đơn vị trong hệ thống chưa có tài khoản Cán bộ phòng ban nào đang hoạt động."
            />
          ) : null}

          <Descriptions column={1} bordered size="small">
            <Descriptions.Item label="Mã đơn vị">{detail.code}</Descriptions.Item>
            <Descriptions.Item label="Tên đơn vị">{detail.name}</Descriptions.Item>
            <Descriptions.Item label="Loại đơn vị">
              {UNIT_TYPE_LABELS[detail.unitType] ?? detail.unitType}
            </Descriptions.Item>
            <Descriptions.Item label="Chế độ">
              {UNIT_MODE_LABELS[detail.mode] ?? detail.mode}
            </Descriptions.Item>
            <Descriptions.Item label="Trạng thái">
              <Tag color={detail.hiddenAt ? 'default' : 'success'}>
                {detail.hiddenAt ? 'Đã ẩn' : 'Đang hiển thị'}
              </Tag>
            </Descriptions.Item>
          </Descriptions>

          <div>
            <h3 className="admin-unit-members-heading">
              Danh sách Cán bộ phòng ban ({detail.assignees.length})
            </h3>
            <Table<AdminUnitMemberResponse>
              rowKey={(member) => member.username ?? member.fullName ?? 'member'}
              aria-label="Danh sách cán bộ thuộc đơn vị"
              columns={memberColumns}
              dataSource={detail.assignees}
              pagination={false}
              locale={{ emptyText: 'Chưa có Cán bộ phòng ban thuộc đơn vị này.' }}
            />
          </div>
        </Space>
      ) : null}
    </Drawer>
  );
}
