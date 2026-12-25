import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Spin } from 'antd';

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
}

function toRows(domains: readonly AdminDomainItem[]): CatalogRow[] {
  const rows: CatalogRow[] = [];
  for (const domain of domains) {
    rows.push({
      key: `domain-${domain.id}`,
      kind: 'domain',
      id: domain.id,
      code: domain.code,
      name: domain.name,
      hiddenAt: domain.hiddenAt,
      pilot: domain.pilot,
      parent: null,
    });
    for (const category of domain.categories) {
      rows.push({
        key: `category-${category.id}`,
        kind: 'category',
        id: category.id,
        code: category.code,
        name: category.name,
        hiddenAt: category.hiddenAt,
        pilot: false,
        parent: domain,
      });
    }
  }
  return rows;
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
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const catalogQuery = useQuery({
    queryKey: ADMIN_CATALOG_QUERY_KEY,
    queryFn: fetchAdminCatalog,
  });
  const domains = catalogQuery.data ?? [];
  const rows = toRows(domains);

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

  const isLoading = catalogQuery.isLoading || catalogQuery.isFetching;

  return (
    <div className="admin-catalog-page">
      <div className="admin-catalog-toolbar" data-purpose="action-toolbar">
        <button
          type="button"
          className="admin-catalog-btn-secondary"
          onClick={() => openModal({ type: 'create-domain' })}
        >
          Thêm Lĩnh vực…
        </button>
        <button
          type="button"
          className="admin-catalog-btn-primary"
          disabled={domains.length === 0}
          onClick={() => openModal({ type: 'create-category' })}
        >
          Thêm Loại phản ánh…
        </button>
      </div>

      {feedbackMessage ? (
        <Alert
          className="admin-catalog-alert"
          type="success"
          showIcon
          closable={{ onClose: () => setFeedbackMessage(null) }}
          title={feedbackMessage}
        />
      ) : null}

      {actionError ? (
        <Alert
          className="admin-catalog-alert"
          type="error"
          showIcon
          closable={{ onClose: () => setActionError(null) }}
          title={actionError}
        />
      ) : null}

      {catalogQuery.isError ? (
        <div className="admin-catalog-error">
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
        </div>
      ) : (
        <section className="admin-catalog-table-section" data-purpose="category-table-section">
          <Spin spinning={isLoading}>
            <table className="admin-catalog-table" id="category-table" aria-label="Danh mục">
              <thead>
                <tr>
                  <th scope="col" className="admin-catalog-col-name">
                    Tên hiển thị
                  </th>
                  <th scope="col" className="admin-catalog-col-kind">
                    Cấp
                  </th>
                  <th scope="col" className="admin-catalog-col-status">
                    Trạng thái
                  </th>
                  <th scope="col" className="admin-catalog-col-actions">
                    Thao tác
                  </th>
                </tr>
              </thead>
              <tbody>
                {rows.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="admin-catalog-empty">
                      {isLoading ? 'Đang tải danh mục…' : 'Chưa có Lĩnh vực nào.'}
                    </td>
                  </tr>
                ) : (
                  rows.map((row) => {
                    const isDomain = row.kind === 'domain';
                    const isPending = pendingRowKey === row.key;
                    const showParentHiddenNote =
                      row.kind === 'category' && !row.hiddenAt && Boolean(row.parent?.hiddenAt);
                    const rowClassName = [
                      row.pilot ? 'admin-catalog-row-pilot' : 'admin-catalog-row',
                      row.hiddenAt ? 'admin-catalog-row-hidden' : '',
                    ]
                      .filter(Boolean)
                      .join(' ');

                    return (
                      <tr key={row.key} className={rowClassName}>
                        <td
                          className={
                            isDomain
                              ? 'admin-catalog-cell-name admin-catalog-cell-domain'
                              : 'admin-catalog-cell-name admin-catalog-cell-category'
                          }
                        >
                          <div>{row.name}</div>
                          <div className="admin-catalog-code-sub">{row.code}</div>
                        </td>
                        <td className="admin-catalog-cell-kind">
                          <div>{isDomain ? 'Lĩnh vực' : 'Loại phản ánh'}</div>
                          {row.pilot ? (
                            <div className="admin-catalog-pilot-sub">thí điểm</div>
                          ) : null}
                        </td>
                        <td className="admin-catalog-cell-status">
                          <div>{row.hiddenAt ? 'Đang ẩn' : 'Đang hiện'}</div>
                          {showParentHiddenNote ? (
                            <div className="admin-catalog-status-note">
                              Người dân không thấy vì Lĩnh vực đang ẩn
                            </div>
                          ) : null}
                        </td>
                        <td className="admin-catalog-cell-actions">
                          <div className="admin-catalog-action-group">
                            <button
                              type="button"
                              className="admin-catalog-row-btn"
                              aria-label={`Đổi tên hiển thị… ${row.name}`}
                              onClick={() =>
                                openModal(
                                  isDomain
                                    ? {
                                        type: 'rename-domain',
                                        id: row.id,
                                        code: row.code,
                                        name: row.name,
                                      }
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
                            </button>
                            {row.pilot ? null : row.hiddenAt ? (
                              <button
                                type="button"
                                className="admin-catalog-row-btn"
                                disabled={pendingRowKey !== null}
                                aria-busy={isPending}
                                aria-label={`Hiện lại ${row.name}`}
                                onClick={() => {
                                  void runVisibilityCommand(row, false);
                                }}
                              >
                                {isPending ? 'Đang hiện lại…' : 'Hiện lại'}
                              </button>
                            ) : (
                              <button
                                type="button"
                                className="admin-catalog-row-btn"
                                aria-label={`Ẩn… ${row.name}`}
                                onClick={() => {
                                  setActionError(null);
                                  setHideTarget({ kind: row.kind, id: row.id, name: row.name });
                                }}
                              >
                                Ẩn…
                              </button>
                            )}
                          </div>
                          {row.pilot ? (
                            <p className="admin-catalog-lock-note">
                              Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị.
                            </p>
                          ) : null}
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </Spin>
        </section>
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
    </div>
  );
}
