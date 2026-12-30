import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';

import {
  ADMIN_SETTING_META,
  fetchAdminSettings,
  formatSettingUpdatedAt,
  isReadOnlySettingKey,
  type AdminSettingItemResponse,
} from '../api/adminSettings';
import { AdminSettingModal } from '../components/AdminSettingModal';
import { ApiErrorPanel } from '../components/ApiErrorPanel';

export function AdminSettingsPage() {
  const queryClient = useQueryClient();

  const [editingSetting, setEditingSetting] = useState<AdminSettingItemResponse | null>(null);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);

  const settingsQuery = useQuery({
    queryKey: ['admin-settings'],
    queryFn: fetchAdminSettings,
  });

  async function handleModalSuccess(updated: AdminSettingItemResponse) {
    setEditingSetting(null);
    setFeedbackMessage(`Đã cập nhật cấu hình ${updated.key}.`);
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-settings'] }),
      queryClient.invalidateQueries({ queryKey: ['client-config'] }),
    ]);
  }

  const columns: ColumnsType<AdminSettingItemResponse> = [
    {
      title: 'Cấu hình',
      key: 'key',
      width: 300,
      render: (_, record) => {
        const meta = ADMIN_SETTING_META[record.key];
        const readOnly = isReadOnlySettingKey(record.key);
        return (
          <Space orientation="vertical" size={2}>
            <Space size={6} wrap>
              <strong>{meta?.label ?? record.key}</strong>
              {readOnly ? <Tag>Chỉ đọc</Tag> : null}
            </Space>
            <code className="admin-setting-key-code">{record.key}</code>
            {meta?.description ? (
              <Typography.Text type="secondary">{meta.description}</Typography.Text>
            ) : null}
          </Space>
        );
      },
    },
    {
      title: 'Kiểu',
      dataIndex: 'valueType',
      key: 'valueType',
      width: 110,
      render: (valueType: AdminSettingItemResponse['valueType']) => (
        <Tag color={valueType === 'INTEGER' ? 'blue' : valueType === 'JSON' ? 'purple' : 'default'}>
          {valueType}
        </Tag>
      ),
    },
    {
      title: 'Giá trị hiện tại',
      dataIndex: 'value',
      key: 'value',
      render: (value: string) => (
        <div className="admin-setting-value-cell">{value}</div>
      ),
    },
    {
      title: 'Cập nhật lúc',
      dataIndex: 'updatedAt',
      key: 'updatedAt',
      width: 180,
      render: (updatedAt: string) => formatSettingUpdatedAt(updatedAt),
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 120,
      render: (_, record) => {
        if (isReadOnlySettingKey(record.key)) {
          return (
            <Button size="small" disabled aria-label={`Chỉ đọc ${record.key}`}>
              Chỉ đọc
            </Button>
          );
        }
        return (
          <Button
            size="small"
            aria-label={`Sửa… ${record.key}`}
            onClick={() => {
              setFeedbackMessage(null);
              setEditingSetting(record);
            }}
          >
            Sửa…
          </Button>
        );
      },
    },
  ];

  return (
    <Space orientation="vertical" size={16} className="admin-settings-page">
      <Card>
        <div className="admin-users-toolbar">
          <div>
            <Typography.Title level={2} className="admin-users-heading">
              Cấu hình hệ thống
            </Typography.Title>
            <Typography.Text type="secondary">
              Xem và điều chỉnh các mốc thời gian, hạn mức vận hành, lịch làm việc và nội dung đồng ý xử lý dữ liệu cá nhân.
            </Typography.Text>
          </div>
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

      {settingsQuery.isError ? (
        <Space orientation="vertical" size={12} className="admin-settings-page">
          <ApiErrorPanel error={settingsQuery.error} />
          <div>
            <Button
              onClick={() => {
                void settingsQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : (
        <Card>
          <Table<AdminSettingItemResponse>
            rowKey="key"
            aria-label="Cấu hình hệ thống"
            columns={columns}
            dataSource={settingsQuery.data ?? []}
            loading={settingsQuery.isLoading || settingsQuery.isFetching}
            scroll={{ x: 920 }}
            pagination={false}
            rowClassName={(_, index) => (index % 2 === 1 ? 'admin-users-row-alt' : '')}
            locale={{ emptyText: 'Chưa có cấu hình hệ thống.' }}
          />
        </Card>
      )}

      <AdminSettingModal
        open={Boolean(editingSetting)}
        setting={editingSetting}
        onCancel={() => setEditingSetting(null)}
        onSuccess={handleModalSuccess}
      />
    </Space>
  );
}
