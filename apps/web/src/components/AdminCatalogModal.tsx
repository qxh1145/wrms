import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Form, Input, Modal, Select } from 'antd';

import {
  createAdminCategory,
  createAdminDomain,
  updateAdminCategory,
  updateAdminDomain,
  type AdminDomainItem,
} from '../api/adminCatalog';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

export type AdminCatalogModalVariant =
  | { type: 'create-domain' }
  | { type: 'create-category' }
  | { type: 'rename-domain'; id: string; code: string; name: string }
  | { type: 'rename-category'; id: string; domainName: string; name: string };

interface AdminCatalogModalProps {
  variant: AdminCatalogModalVariant | null;
  domains: readonly AdminDomainItem[];
  onCancel: () => void;
  onSuccess: (message: string) => void | Promise<void>;
}

interface AdminCatalogFormValues {
  code?: string;
  domainId?: string;
  name: string;
}

type AdminCatalogFormField = 'code' | 'domainId' | 'name';

const TITLES: Record<AdminCatalogModalVariant['type'], string> = {
  'create-domain': 'Thêm Lĩnh vực',
  'create-category': 'Thêm Loại phản ánh',
  'rename-domain': 'Đổi tên hiển thị',
  'rename-category': 'Đổi tên hiển thị',
};

function requiredTextRule(message: string) {
  return {
    validator: (_: unknown, value: string | undefined) =>
      (value ?? '').trim() ? Promise.resolve() : Promise.reject(new Error(message)),
  };
}

function resolveGeneralSubmitError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const apiMessage = error.apiError?.message?.trim();
    return apiMessage || error.message.trim() || 'Không thể lưu danh mục. Vui lòng thử lại.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể lưu danh mục. Vui lòng thử lại.';
}

export function AdminCatalogModal({
  variant,
  domains,
  onCancel,
  onSuccess,
}: AdminCatalogModalProps) {
  const [form] = Form.useForm<AdminCatalogFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);

  const open = variant !== null;
  const type = variant?.type;
  const isRename = type === 'rename-domain' || type === 'rename-category';

  useEffect(() => {
    submittingRef.current = false;
    setSubmitError(null);
    setSubmitting(false);
    if (!variant) {
      return;
    }
    if (variant.type === 'rename-domain' || variant.type === 'rename-category') {
      form.setFieldsValue({ name: variant.name });
    } else {
      form.resetFields();
    }
  }, [variant, form]);

  async function submit(values: AdminCatalogFormValues): Promise<string> {
    const name = values.name.trim();
    switch (variant?.type) {
      case 'create-domain':
        await createAdminDomain({ code: (values.code ?? '').trim(), name });
        return `Đã lưu Lĩnh vực ${name}.`;
      case 'create-category':
        await createAdminCategory({ domainId: values.domainId ?? '', name });
        return `Đã lưu Loại phản ánh ${name}.`;
      case 'rename-domain':
        await updateAdminDomain(variant.id, { name });
        return `Đã lưu tên hiển thị ${name}.`;
      case 'rename-category':
        await updateAdminCategory(variant.id, { name });
        return `Đã lưu tên hiển thị ${name}.`;
      default:
        throw new Error('Không có biểu mẫu danh mục nào đang mở.');
    }
  }

  async function handleFinish(values: AdminCatalogFormValues) {
    if (submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);

    try {
      const message = await submit(values);
      await onSuccess(message);
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const visibleFields = new Set<AdminCatalogFormField>(
          type === 'create-domain'
            ? ['code', 'name']
            : type === 'create-category'
              ? ['domainId', 'name']
              : ['name'],
        );
        const mappedErrors: Array<{ name: AdminCatalogFormField; errors: string[] }> = [];
        const unmountedMessages: string[] = [];
        for (const item of error.apiError.fields) {
          if (visibleFields.has(item.field as AdminCatalogFormField)) {
            mappedErrors.push({
              name: item.field as AdminCatalogFormField,
              errors: [item.message],
            });
          } else {
            unmountedMessages.push(item.message);
          }
        }
        if (mappedErrors.length > 0) {
          form.setFields(mappedErrors);
        }
        if (unmountedMessages.length > 0 || mappedErrors.length === 0) {
          setSubmitError(unmountedMessages[0] ?? resolveGeneralSubmitError(error));
        }
      } else {
        setSubmitError(resolveGeneralSubmitError(error));
      }
    } finally {
      submittingRef.current = false;
      setSubmitting(false);
    }
  }

  return (
    <Modal
      open={open}
      title={type ? TITLES[type] : undefined}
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
            htmlType="submit"
            form="admin-catalog-form"
            loading={submitting}
          >
            {isRename ? 'Lưu' : 'Thêm'}
          </Button>
        </div>
      }
    >
      {submitError ? (
        <Alert
          type="error"
          showIcon
          title={submitError}
          className="admin-unit-modal-alert"
        />
      ) : null}

      <Form
        id="admin-catalog-form"
        form={form}
        layout="vertical"
        onFinish={(values) => {
          void handleFinish(values);
        }}
      >
        {type === 'create-domain' ? (
          <Form.Item
            name="code"
            label="Mã"
            required
            extra="Mã không đổi được sau khi tạo."
            rules={[requiredTextRule('Vui lòng nhập mã Lĩnh vực.')]}
          >
            <Input placeholder="Ví dụ: CAY_XANH" autoComplete="off" />
          </Form.Item>
        ) : null}

        {variant?.type === 'rename-domain' ? (
          <Form.Item label="Mã" extra="Mã không đổi được sau khi tạo.">
            <Input value={variant.code} readOnly aria-readonly aria-label="Mã" />
          </Form.Item>
        ) : null}

        {type === 'create-category' ? (
          <Form.Item
            name="domainId"
            label="Lĩnh vực"
            required
            rules={[{ required: true, message: 'Vui lòng chọn Lĩnh vực.' }]}
          >
            <Select
              placeholder="Chọn Lĩnh vực"
              options={domains.map((domain) => ({
                value: domain.id,
                label: domain.hiddenAt ? `${domain.name} (đang ẩn)` : domain.name,
              }))}
            />
          </Form.Item>
        ) : null}

        {variant?.type === 'rename-category' ? (
          <Form.Item label="Lĩnh vực">
            <Input value={variant.domainName} readOnly aria-readonly aria-label="Lĩnh vực" />
          </Form.Item>
        ) : null}

        <Form.Item
          name="name"
          label={type === 'create-category' ? 'Tên' : 'Tên hiển thị'}
          required
          rules={[requiredTextRule('Vui lòng nhập tên hiển thị.')]}
        >
          <Input placeholder="Nhập tên hiển thị" autoComplete="off" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
