import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Form, Input, Modal, Typography } from 'antd';

import {
  resetAdminUserPassword,
  type AdminUserResponse,
} from '../api/adminUsers';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface AdminResetPasswordModalProps {
  open: boolean;
  user: AdminUserResponse | null;
  onCancel: () => void;
  onSuccess: (updated: AdminUserResponse) => void | Promise<void>;
}

interface ResetPasswordFormValues {
  newPassword: string;
  confirmPassword: string;
}

const MIN_PASSWORD_LENGTH = 8;
const MAX_PASSWORD_LENGTH = 256;

function resolveSubmitError(error: unknown): string {
  if (error instanceof ApiRequestError) {
    return (
      error.apiError?.message?.trim() ||
      error.message.trim() ||
      'Không thể đặt lại mật khẩu. Vui lòng thử lại.'
    );
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể đặt lại mật khẩu. Vui lòng thử lại.';
}

export function AdminResetPasswordModal({
  open,
  user,
  onCancel,
  onSuccess,
}: AdminResetPasswordModalProps) {
  const [form] = Form.useForm<ResetPasswordFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);

  useEffect(() => {
    submittingRef.current = false;
    setSubmitting(false);
    setSubmitError(null);
    if (open) {
      form.resetFields();
    }
  }, [open, user, form]);

  async function handleFinish(values: ResetPasswordFormValues) {
    if (!user || submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);

    try {
      const updated = await resetAdminUserPassword(user.id, {
        newPassword: values.newPassword,
      });
      form.resetFields();
      await onSuccess(updated);
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const mapped: Array<{ name: keyof ResetPasswordFormValues; errors: string[] }> = [];
        const unmatched: string[] = [];
        for (const item of error.apiError.fields) {
          if (item.field === 'newPassword') {
            mapped.push({ name: 'newPassword', errors: [item.message] });
          } else {
            unmatched.push(item.message);
          }
        }
        if (mapped.length > 0) {
          form.setFields(mapped);
        }
        if (unmatched.length > 0 || mapped.length === 0) {
          setSubmitError(unmatched[0] ?? resolveSubmitError(error));
        }
      } else {
        setSubmitError(resolveSubmitError(error));
      }
    } finally {
      submittingRef.current = false;
      setSubmitting(false);
    }
  }

  const trimmedFullName = user?.fullName?.trim() ?? '';
  const trimmedUsername = user?.username?.trim() ?? '';
  const displayName = trimmedFullName || trimmedUsername || user?.id || '';
  const showUsernameSuffix = Boolean(trimmedFullName && trimmedUsername);

  return (
    <Modal
      open={open}
      title="Đặt lại mật khẩu"
      onCancel={submitting ? undefined : onCancel}
      destroyOnHidden
      maskClosable={false}
      closable={!submitting}
      footer={
        <div className="admin-user-modal-footer">
          <Button onClick={onCancel} disabled={submitting}>
            Hủy
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            form="admin-reset-password-form"
            loading={submitting}
          >
            Đặt lại mật khẩu
          </Button>
        </div>
      }
    >
      {submitError ? (
        <Alert
          type="error"
          showIcon
          title={submitError}
          className="admin-user-modal-alert"
        />
      ) : null}

      {user ? (
        <Typography.Paragraph className="admin-lock-modal-description">
          Đặt mật khẩu mới cho tài khoản{' '}
          <Typography.Text strong>{displayName}</Typography.Text>
          {showUsernameSuffix ? ` (${trimmedUsername})` : ''}. Tài khoản sẽ bị đăng xuất khỏi mọi phiên hiện tại và phải đổi mật khẩu ở lần đăng nhập kế tiếp.
        </Typography.Paragraph>
      ) : null}

      <Form
        id="admin-reset-password-form"
        form={form}
        layout="vertical"
        onFinish={(values) => {
          void handleFinish(values);
        }}
      >
        <Form.Item
          name="newPassword"
          label="Mật khẩu mới"
          required
          extra="Tối thiểu 8 ký tự. Không hiển thị lại mật khẩu sau khi lưu."
          rules={[
            {
              validator: (_, value: string | undefined) => {
                if (!value || !value.trim()) {
                  return Promise.reject(new Error('Vui lòng nhập mật khẩu mới.'));
                }
                if (value.length < MIN_PASSWORD_LENGTH) {
                  return Promise.reject(
                    new Error(`Mật khẩu mới phải có tối thiểu ${MIN_PASSWORD_LENGTH} ký tự.`),
                  );
                }
                if (value.length > MAX_PASSWORD_LENGTH) {
                  return Promise.reject(
                    new Error(`Mật khẩu mới tối đa ${MAX_PASSWORD_LENGTH} ký tự.`),
                  );
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input.Password
            placeholder="Nhập mật khẩu mới (tối thiểu 8 ký tự)"
            maxLength={MAX_PASSWORD_LENGTH}
            autoComplete="new-password"
          />
        </Form.Item>

        <Form.Item
          name="confirmPassword"
          label="Nhập lại mật khẩu mới"
          required
          dependencies={['newPassword']}
          rules={[
            {
              validator: (_, value: string | undefined) => {
                if (!value) {
                  return Promise.reject(new Error('Vui lòng nhập lại mật khẩu mới.'));
                }
                if (value !== form.getFieldValue('newPassword')) {
                  return Promise.reject(new Error('Mật khẩu nhập lại không khớp.'));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input.Password
            placeholder="Nhập lại mật khẩu mới"
            maxLength={MAX_PASSWORD_LENGTH}
            autoComplete="new-password"
          />
        </Form.Item>
      </Form>
    </Modal>
  );
}
