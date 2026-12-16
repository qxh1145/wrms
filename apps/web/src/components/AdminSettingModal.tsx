import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Form, Input, Modal, Typography } from 'antd';

import {
  ADMIN_SETTING_META,
  updateAdminSetting,
  type AdminSettingItemResponse,
} from '../api/adminSettings';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface AdminSettingModalProps {
  open: boolean;
  setting: AdminSettingItemResponse | null;
  onCancel: () => void;
  onSuccess: (updated: AdminSettingItemResponse) => void | Promise<void>;
}

interface AdminSettingFormValues {
  value: string;
}

function resolveGeneralSubmitError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const apiMessage = error.apiError?.message?.trim();
    return apiMessage || error.message.trim() || 'Không thể lưu cấu hình. Vui lòng thử lại.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể lưu cấu hình. Vui lòng thử lại.';
}

export function AdminSettingModal({
  open,
  setting,
  onCancel,
  onSuccess,
}: AdminSettingModalProps) {
  const [form] = Form.useForm<AdminSettingFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);

  const meta = setting ? ADMIN_SETTING_META[setting.key] : undefined;
  const isMultiline = Boolean(meta?.multiline);
  const isConsentText = setting?.key === 'consent_text';

  useEffect(() => {
    if (!open || !setting) {
      submittingRef.current = false;
      setSubmitError(null);
      setSubmitting(false);
      return;
    }
    submittingRef.current = false;
    setSubmitError(null);
    form.setFieldsValue({ value: setting.value });
    form.setFields([{ name: 'value', errors: [] }]);
  }, [open, setting, form]);

  async function handleFinish(values: AdminSettingFormValues) {
    if (!setting || submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);
    form.setFields([{ name: 'value', errors: [] }]);

    try {
      const updated = await updateAdminSetting(setting.key, {
        value: values.value ?? '',
      });
      await onSuccess(updated);
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const valueErrors = error.apiError.fields
          .filter((item) => item.field === 'value')
          .map((item) => item.message);
        const otherMessages = error.apiError.fields
          .filter((item) => item.field !== 'value')
          .map((item) => item.message);

        if (valueErrors.length > 0) {
          form.setFields([{ name: 'value', errors: valueErrors }]);
        }
        if (otherMessages.length > 0 || valueErrors.length === 0) {
          setSubmitError(otherMessages[0] ?? resolveGeneralSubmitError(error));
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
      title={meta ? `Sửa cấu hình: ${meta.label}` : `Sửa cấu hình: ${setting?.key ?? ''}`}
      onCancel={submitting ? undefined : onCancel}
      destroyOnHidden
      maskClosable={false}
      closable={!submitting}
      footer={
        <div className="admin-setting-modal-footer">
          <Button onClick={onCancel} disabled={submitting}>
            Hủy
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            form="admin-setting-form"
            loading={submitting}
          >
            Lưu
          </Button>
        </div>
      }
    >
      {setting ? (
        <Typography.Paragraph type="secondary">
          Khóa: <code>{setting.key}</code> · Kiểu: <strong>{setting.valueType}</strong>
        </Typography.Paragraph>
      ) : null}

      {isConsentText ? (
        <Alert
          type="info"
          showIcon
          title="Khi thay đổi nội dung đồng ý, hệ thống sẽ tự động tăng consent_version lên +1 trong cùng giao dịch."
          className="admin-setting-modal-alert"
        />
      ) : null}

      {submitError ? (
        <Alert
          type="error"
          showIcon
          title={submitError}
          className="admin-setting-modal-alert"
        />
      ) : null}

      <Form
        id="admin-setting-form"
        form={form}
        layout="vertical"
        onFinish={(values) => {
          void handleFinish(values);
        }}
      >
        <Form.Item
          name="value"
          label="Giá trị"
          required
          extra={meta?.hint}
        >
          {isMultiline ? (
            <Input.TextArea
              rows={isConsentText ? 6 : 4}
              placeholder="Nhập giá trị cấu hình"
              autoComplete="off"
            />
          ) : (
            <Input placeholder="Nhập giá trị cấu hình" autoComplete="off" />
          )}
        </Form.Item>
      </Form>
    </Modal>
  );
}
