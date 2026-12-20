import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';

import {
  ADMIN_CATALOG_QUERY_KEY,
  fetchAdminCatalog,
  hideAdminCategory,
  hideAdminDomain,
  unhideAdminCategory,
  unhideAdminDomain,
  type AdminDomainItem,
} from '../api/adminCatalog';
import { ApiNetworkError, ApiRequestError } from '../api/errors';
import {
  AdminCatalogHideModal,
  type CatalogHideTarget,
  type CatalogItemKind,
} from '../components/AdminCatalogHideModal';
import {
  AdminCatalogModal,
  type AdminCatalogModalVariant,
} from '../components/AdminCatalogModal';
import { ApiErrorPanel } from '../components/ApiErrorPanel';

interface CatalogRow {
  key: string;
  kind: CatalogItemKind;
  id: string;
  code: string;
  name: string;
  hiddenAt: string | null;
  pilot: boolean;
  parent: AdminDomainItem | null;
  children?: CatalogRow[];
}

function toRows(domains: readonly AdminDomainItem[]): CatalogRow[] {
  return domains.map((domain) => ({
    key: `domain-${domain.id}`,
    kind: 'domain',
    id: domain.id,
    code: domain.code,
    name: domain.name,
    hiddenAt: domain.hiddenAt,
    pilot: domain.pilot,
    parent: null,
    children: domain.categories.map((category) => ({
      key: `category-${category.id}`,
      kind: 'category',
      id: category.id,
      code: category.code,
      name: category.name,
      hiddenAt: category.hiddenAt,
      pilot: false,
      parent: domain,
    })),
  }));
}

function resolveActionError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    return error.apiError?.message?.trim() || error.message.trim() || 'Không thể cập nhật trạng thái danh mục.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể cập nhật trạng thái danh mục.';
}

export function AdminCatalogPage() {
  const queryClient = useQueryClient();

  const [modalVariant, setModalVariant] = useState<AdminCatalogModalVariant | null>(null);
  const [hideTarget, setHideTarget] = useState<CatalogHideTarget | null>(null);
  const [pendingRowKey, setPendingRowKey] = useState<string | null>(null);
  const [collapsedRowKeys, setCollapsedRowKeys] = useState<string[]>([]);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const catalogQuery = useQuery({
    queryKey: ADMIN_CATALOG_QUERY_KEY,
    queryFn: fetchAdminCatalog,
  });
  const domains = catalogQuery.data ?? [];

  async function refreshCatalog() {
    await queryClient.invalidateQueries({ queryKey: ADMIN_CATALOG_QUERY_KEY });
  }

  function openModal(variant: AdminCatalogModalVariant) {
    setActionError(null);
    setModalVariant(variant);
  }

  async function handleModalSuccess(message: string) {
    setModalVariant(null);
    setActionError(null);
    setFeedbackMessage(message);
    await refreshCatalog();
  }

  async function runVisibilityCommand(
    row: Pick<CatalogRow, 'kind' | 'id' | 'name'>,
    hide: boolean,
  ) {
    const rowKey = `${row.kind}-${row.id}`;
    if (pendingRowKey) {
      return;
    }
    setPendingRowKey(rowKey);
    setActionError(null);
    setFeedbackMessage(null);
    try {
      if (row.kind === 'domain') {
        await (hide ? hideAdminDomain(row.id) : unhideAdminDomain(row.id));
      } else {
        await (hide ? hideAdminCategory(row.id) : unhideAdminCategory(row.id));
      }
      setFeedbackMessage(hide ? `Đã ẩn ${row.name}.` : `Đã hiện lại ${row.name}.`);
      await refreshCatalog();
    } catch (error: unknown) {
      setActionError(resolveActionError(error));
    } finally {
      setPendingRowKey(null);
      setHideTarget(null);
    }
  }

  const columns: ColumnsType<CatalogRow> = [
    {
      title: 'Tên hiển thị',
      key: 'name',
      render: (_, row) => (
        <Space orientation="vertical" size={0}>
          <Space size={[6, 4]} wrap>
            <span>{row.name}</span>
            {row.pilot ? <Tag color="blue">thí điểm</Tag> : null}
          </Space>
          <Typography.Text type="secondary" className="admin-catalog-code">
            {row.code}
          </Typography.Text>
        </Space>
      ),
    },
    {
      title: 'Cấp',
      key: 'kind',
      width: 140,
      render: (_, row) => (row.kind === 'domain' ? 'Lĩnh vực' : 'Loại phản ánh'),
    },
    {
      title: 'Trạng thái',
      key: 'status',
      width: 260,
      render: (_, row) => (
        <Space orientation="vertical" size={2}>
          {row.hiddenAt ? <Tag>Đang ẩn</Tag> : <Tag color="green">Đang hiện</Tag>}
          {row.kind === 'category' && !row.hiddenAt && row.parent?.hiddenAt ? (
            <Typography.Text type="secondary" className="admin-catalog-status-note">
              Người dân không thấy vì Lĩnh vực đang ẩn
            </Typography.Text>
          ) : null}
        </Space>
      ),
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 300,
      render: (_, row) => (
        <Space size={8} wrap>
          <Button
            size="small"
            aria-label={`Đổi tên hiển thị… ${row.name}`}
            onClick={() =>
              openModal(
                row.kind === 'domain'
                  ? { type: 'rename-domain', id: row.id, code: row.code, name: row.name }
                  : {
                      type: 'rename-category',
                      id: row.id,
                      domainName: row.parent?.name ?? '',
                      name: row.name,
                    },
              )
            }
          >
            Đổi tên hiển thị…
          </Button>
          {row.pilot ? (
            <Typography.Text type="secondary" className="admin-catalog-lock-note">
              Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị.
            </Typography.Text>
          ) : row.hiddenAt ? (
            <Button
              size="small"
              loading={pendingRowKey === row.key}
              aria-label={`Hiện lại ${row.name}`}
              onClick={() => {
                void runVisibilityCommand(row, false);
              }}
            >
              Hiện lại
            </Button>
          ) : (
            <Button
              size="small"
              aria-label={`Ẩn… ${row.name}`}
              onClick={() => {
                setActionError(null);
                setHideTarget({ kind: row.kind, id: row.id, name: row.name });
              }}
            >
              Ẩn…
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <Space orientation="vertical" size={16} className="admin-catalog-page">
      <Card>
        <div className="admin-users-toolbar">
          <div>
            <Typography.Title level={2} className="admin-users-heading">
              Danh mục Lĩnh vực và Loại phản ánh
            </Typography.Title>
            <Typography.Text type="secondary">
              Thêm, đổi tên hiển thị, ẩn hoặc hiện lại Lĩnh vực và Loại phản ánh mà Người dân chọn khi gửi phản ánh.
            </Typography.Text>
          </div>
          <Space size={8} wrap>
            <Button onClick={() => openModal({ type: 'create-domain' })}>
              Thêm Lĩnh vực…
            </Button>
            <Button
              type="primary"
              disabled={domains.length === 0}
              onClick={() => openModal({ type: 'create-category' })}
            >
              Thêm Loại phản ánh…
            </Button>
          </Space>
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

      {catalogQuery.isError ? (
        <Space orientation="vertical" size={12} className="admin-catalog-page">
          <ApiErrorPanel error={catalogQuery.error} />
          <div>
            <Button
              onClick={() => {
                void catalogQuery.refetch();
              }}
            >
              Thử lại
            </Button>
          </div>
        </Space>
      ) : (
        <Card>
          <Table<CatalogRow>
            rowKey="key"
            aria-label="Danh mục"
            columns={columns}
            dataSource={toRows(domains)}
            loading={catalogQuery.isLoading || catalogQuery.isFetching}
            expandable={{
              expandedRowKeys: domains
                .map((domain) => `domain-${domain.id}`)
                .filter((key) => !collapsedRowKeys.includes(key)),
              onExpand: (expanded, row) =>
                setCollapsedRowKeys((keys) =>
                  expanded ? keys.filter((key) => key !== row.key) : [...keys, row.key],
                ),
            }}
            scroll={{ x: 860 }}
            pagination={false}
            rowClassName={(row) => (row.hiddenAt ? 'admin-catalog-row-hidden' : '')}
            locale={{ emptyText: 'Chưa có Lĩnh vực nào.' }}
          />
        </Card>
      )}

      <AdminCatalogModal
        variant={modalVariant}
        domains={domains}
        onCancel={() => setModalVariant(null)}
        onSuccess={handleModalSuccess}
      />

      <AdminCatalogHideModal
        target={hideTarget}
        submitting={pendingRowKey !== null}
        onCancel={() => setHideTarget(null)}
        onConfirm={(target) => runVisibilityCommand(target, true)}
      />
    </Space>
  );
}
