import { Button, Modal, Typography } from 'antd';

export type CatalogItemKind = 'domain' | 'category';

export interface CatalogHideTarget {
  kind: CatalogItemKind;
  id: string;
  name: string;
}

interface AdminCatalogHideModalProps {
  target: CatalogHideTarget | null;
  submitting: boolean;
  onCancel: () => void;
  onConfirm: (target: CatalogHideTarget) => void | Promise<void>;
}

const HIDE_EFFECT: Record<CatalogItemKind, string> = {
  domain:
    'Người dân không chọn được Lĩnh vực này và mọi Loại của nó khi gửi phản ánh mới.',
  category:
    'Người dân không chọn được Loại này khi gửi phản ánh mới; phản ánh cũ vẫn hiện đúng tên.',
};

export function AdminCatalogHideModal({
  target,
  submitting,
  onCancel,
  onConfirm,
}: AdminCatalogHideModalProps) {
  return (
    <Modal
      open={Boolean(target)}
      title={target ? `Ẩn ${target.name}?` : undefined}
      onCancel={submitting ? undefined : onCancel}
      destroyOnHidden
      maskClosable={false}
      closable={!submitting}
      footer={
        <div className="admin-unit-modal-footer">
          <Button onClick={onCancel} disabled={submitting}>
            Hủy
          </Button>
          <Button
            type="primary"
            danger
            loading={submitting}
            onClick={() => {
              if (target) {
                void onConfirm(target);
              }
            }}
          >
            Ẩn
          </Button>
        </div>
      }
    >
      {target ? (
        <>
          <Typography.Paragraph>{HIDE_EFFECT[target.kind]}</Typography.Paragraph>
          <Typography.Paragraph type="secondary" className="admin-catalog-hide-note">
            Hiện lại được bất cứ lúc nào.
          </Typography.Paragraph>
        </>
      ) : null}
    </Modal>
  );
}
