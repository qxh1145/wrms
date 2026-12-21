import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Modal, Typography } from 'antd';

import {
  STAFF_ROLE_LABELS,
  lockAdminUser,
  unlockAdminUser,
  type AdminUserResponse,
} from '../api/adminUsers';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface AdminLockConfirmModalProps {
  open: boolean;
  action: 'lock' | 'unlock';
  user: AdminUserResponse | null;
  onCancel: () => void;
  onSuccess: (updated: AdminUserResponse, action: 'lock' | 'unlock') => void | Promise<void>;
}

function resolveActionError(error: unknown, action: 'lock' | 'unlock'): string {
  const fallback =
    action === 'lock'
      ? 'Không thể khóa tài khoản. Vui lòng thử lại.'
      : 'Không thể mở khóa tài khoản. Vui lòng thử lại.';
  if (error instanceof ApiRequestError) {
    return error.apiError?.message?.trim() || error.message.trim() || fallback;
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return fallback;
}

export function AdminLockConfirmModal({
  open,
  action,
  user,
  onCancel,
  onSuccess,
}: AdminLockConfirmModalProps) {
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submittingRef = useRef(false);

  const isLock = action === 'lock';

  useEffect(() => {
    if (!open) {
      submittingRef.current = false;
      setSubmitting(false);
      setSubmitError(null);
      return;
    }
    submittingRef.current = false;
    setSubmitting(false);
    setSubmitError(null);
  }, [open, action, user]);

  async function handleConfirm() {
    if (!user || submittingRef.current) {
      return;
    }
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);

    try {
      const updated = isLock
        ? await lockAdminUser(user.id)
        : await unlockAdminUser(user.id);
      await onSuccess(updated, action);
    } catch (error: unknown) {
      setSubmitError(resolveActionError(error, action));
    } finally {
      submittingRef.current = false;
      setSubmitting(false);
    }
  }

  const trimmedFullName = user?.fullName?.trim() ?? '';
  const trimmedUsername = user?.username?.trim() ?? '';
  const displayName = trimmedFullName || trimmedUsername || user?.id || '';
  const showUsernameSuffix = Boolean(trimmedFullName && trimmedUsername);
  const roleLabel = user ? (STAFF_ROLE_LABELS[user.role] ?? user.role) : '';

  return (
    <Modal
      open={open}
      title={isLock ? 'Khóa tài khoản cán bộ' : 'Mở khóa tài khoản cán bộ'}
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
            danger={isLock}
            loading={submitting}
            onClick={() => {
              void handleConfirm();
            }}
          >
            {isLock ? 'Xác nhận khóa' : 'Xác nhận mở khóa'}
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
        <div>
          <Typography.Paragraph className="admin-lock-modal-description">
            {isLock ? 'Bạn có chắc chắn muốn khóa tài khoản ' : 'Bạn có chắc chắn muốn mở khóa tài khoản '}
            <Typography.Text strong>{displayName}</Typography.Text>
            {showUsernameSuffix ? ` (${trimmedUsername})` : ''}
            {roleLabel ? ` — ${roleLabel}` : ''}?
          </Typography.Paragraph>
          {/* Story 4.11 will display open group count from GET /admin/owner-officers?userId= for WARD_OFFICER. */}
          <Typography.Text type="secondary">
            {isLock
              ? 'Toàn bộ phiên đăng nhập và mã thông báo thiết bị đẩy (device token) của tài khoản sẽ bị xóa ngay lập tức. Tài khoản không thể đăng nhập lại cho tới khi được mở khóa.'
              : 'Sau khi mở khóa, tài khoản có thể đăng nhập lại bằng mật khẩu cũ.'}
          </Typography.Text>
        </div>
      ) : null}
    </Modal>
  );
}
