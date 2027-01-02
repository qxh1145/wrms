import { useEffect, useRef, useState, type FormEvent, type ReactNode } from 'react';

import { changePassword } from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface ChangePasswordFormProps {
  idPrefix?: string;
  autoFocusCurrent?: boolean;
  clearOnSuccess?: boolean;
  disabled?: boolean;
  submitLabel?: string;
  secondaryAction?: ReactNode;
  onSuccess: () => void | Promise<void>;
  onSubmittingChange?: (submitting: boolean) => void;
  externalError?: string | null;
}

interface FieldErrors {
  currentPassword?: string;
  newPassword?: string;
  confirmPassword?: string;
}

type FocusableField = keyof FieldErrors;

const MIN_PASSWORD_LENGTH = 8;

export function resolvePasswordErrorMessage(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const apiMessage = error.apiError?.message?.trim();
    return apiMessage || error.message.trim() || 'Không thể đổi mật khẩu. Vui lòng thử lại.';
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Không thể đổi mật khẩu. Vui lòng thử lại.';
}

function EyeIcon() {
  return (
    <svg
      width="18"
      height="18"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z" />
      <circle cx="12" cy="12" r="3" />
    </svg>
  );
}

export function ChangePasswordForm({
  idPrefix = 'change',
  autoFocusCurrent = false,
  clearOnSuccess = false,
  disabled = false,
  submitLabel = 'Đổi mật khẩu',
  secondaryAction,
  onSuccess,
  onSubmittingChange,
  externalError = null,
}: ChangePasswordFormProps) {
  const currentPasswordRef = useRef<HTMLInputElement>(null);
  const newPasswordRef = useRef<HTMLInputElement>(null);
  const confirmPasswordRef = useRef<HTMLInputElement>(null);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [generalError, setGeneralError] = useState<string | null>(null);
  const [pendingFocus, setPendingFocus] = useState<FocusableField | null>(null);

  const busy = submitting || disabled;

  useEffect(() => {
    if (submitting || pendingFocus === null) {
      return;
    }
    if (pendingFocus === 'currentPassword') {
      currentPasswordRef.current?.focus();
    } else if (pendingFocus === 'newPassword') {
      newPasswordRef.current?.focus();
    } else {
      confirmPasswordRef.current?.focus();
    }
    setPendingFocus(null);
  }, [submitting, pendingFocus]);

  function clearFieldError(field: FocusableField) {
    setFieldErrors((prev) => {
      if (!prev[field]) {
        return prev;
      }
      const next = { ...prev };
      delete next[field];
      return next;
    });
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }

    const nextFieldErrors: FieldErrors = {};
    if (!currentPassword.trim()) {
      nextFieldErrors.currentPassword = 'Vui lòng nhập mật khẩu hiện tại.';
    }
    if (!newPassword.trim()) {
      nextFieldErrors.newPassword = 'Vui lòng nhập mật khẩu mới.';
    } else if (Array.from(newPassword).length < MIN_PASSWORD_LENGTH) {
      nextFieldErrors.newPassword = 'Mật khẩu mới phải có tối thiểu 8 ký tự.';
    } else if (newPassword === currentPassword) {
      nextFieldErrors.newPassword = 'Mật khẩu mới phải khác mật khẩu hiện tại.';
    }
    if (confirmPassword !== newPassword) {
      nextFieldErrors.confirmPassword = 'Hai lần nhập mật khẩu mới chưa khớp.';
    }

    if (Object.keys(nextFieldErrors).length > 0) {
      setFieldErrors(nextFieldErrors);
      setGeneralError(null);
      const firstInvalid: FocusableField = nextFieldErrors.currentPassword
        ? 'currentPassword'
        : nextFieldErrors.newPassword
          ? 'newPassword'
          : 'confirmPassword';
      setPendingFocus(firstInvalid);
      return;
    }

    setSubmitting(true);
    onSubmittingChange?.(true);
    setFieldErrors({});
    setGeneralError(null);
    setPendingFocus(null);
    try {
      await changePassword({ currentPassword, newPassword });
    } catch (error: unknown) {
      if (error instanceof ApiRequestError && error.apiError?.fields?.length) {
        const serverFieldErrors: FieldErrors = {};
        for (const item of error.apiError.fields) {
          if (item.field === 'currentPassword') {
            serverFieldErrors.currentPassword = item.message;
          } else if (item.field === 'newPassword') {
            serverFieldErrors.newPassword = item.message;
          }
        }
        setFieldErrors(serverFieldErrors);
        if (serverFieldErrors.currentPassword) {
          setPendingFocus('currentPassword');
        } else if (serverFieldErrors.newPassword) {
          setPendingFocus('newPassword');
        } else {
          setGeneralError(resolvePasswordErrorMessage(error));
        }
      } else {
        setGeneralError(resolvePasswordErrorMessage(error));
      }
      setSubmitting(false);
      onSubmittingChange?.(false);
      return;
    }

    if (clearOnSuccess) {
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      setShowCurrentPassword(false);
      setShowNewPassword(false);
      setShowConfirmPassword(false);
    }

    try {
      await onSuccess();
    } catch {
      // Post-change callbacks must not report a successful password change as a failure.
    } finally {
      setSubmitting(false);
      onSubmittingChange?.(false);
    }
  }

  const currentId = `${idPrefix}-current-password`;
  const newId = `${idPrefix}-new-password`;
  const confirmId = `${idPrefix}-confirm-password`;
  const currentErrorId = idPrefix === 'change' ? 'current-password-error' : `${idPrefix}-current-password-error`;
  const newHelperId = idPrefix === 'change' ? 'new-password-helper' : `${idPrefix}-new-password-helper`;
  const newErrorId = idPrefix === 'change' ? 'new-password-error' : `${idPrefix}-new-password-error`;
  const confirmErrorId = idPrefix === 'change' ? 'confirm-password-error' : `${idPrefix}-confirm-password-error`;

  const newPasswordDescribedBy = fieldErrors.newPassword
    ? `${newHelperId} ${newErrorId}`
    : newHelperId;
  const displayedError = externalError ?? generalError;

  return (
    <form
      className="auth-form"
      onSubmit={(event) => {
        void handleSubmit(event);
      }}
      noValidate
    >
      <div className="auth-field">
        <label htmlFor={currentId}>Mật khẩu hiện tại</label>
        <div className="password-input-wrap">
          <input
            ref={currentPasswordRef}
            id={currentId}
            name="currentPassword"
            type={showCurrentPassword ? 'text' : 'password'}
            autoComplete="current-password"
            autoFocus={autoFocusCurrent}
            value={currentPassword}
            onChange={(event) => {
              setCurrentPassword(event.target.value);
              clearFieldError('currentPassword');
            }}
            disabled={busy}
            aria-invalid={Boolean(fieldErrors.currentPassword)}
            aria-describedby={fieldErrors.currentPassword ? currentErrorId : undefined}
            required
          />
          <button
            type="button"
            className="password-toggle-btn"
            onClick={() => setShowCurrentPassword((prev) => !prev)}
            aria-label={
              showCurrentPassword ? 'Ẩn mật khẩu hiện tại' : 'Hiện mật khẩu hiện tại'
            }
            aria-pressed={showCurrentPassword}
            disabled={busy}
          >
            <EyeIcon />
          </button>
        </div>
        {fieldErrors.currentPassword ? (
          <p id={currentErrorId} className="auth-field-error" role="alert">
            {fieldErrors.currentPassword}
          </p>
        ) : null}
      </div>

      <div className="auth-field">
        <label htmlFor={newId}>Mật khẩu mới</label>
        <div className="password-input-wrap">
          <input
            ref={newPasswordRef}
            id={newId}
            name="newPassword"
            type={showNewPassword ? 'text' : 'password'}
            autoComplete="new-password"
            value={newPassword}
            onChange={(event) => {
              setNewPassword(event.target.value);
              clearFieldError('newPassword');
            }}
            disabled={busy}
            aria-describedby={newPasswordDescribedBy}
            aria-invalid={Boolean(fieldErrors.newPassword)}
            required
          />
          <button
            type="button"
            className="password-toggle-btn"
            onClick={() => setShowNewPassword((prev) => !prev)}
            aria-label={showNewPassword ? 'Ẩn mật khẩu mới' : 'Hiện mật khẩu mới'}
            aria-pressed={showNewPassword}
            disabled={busy}
          >
            <EyeIcon />
          </button>
        </div>
        <p id={newHelperId} className="auth-field-helper">
          Tối thiểu 8 ký tự, khác mật khẩu hiện tại.
        </p>
        {fieldErrors.newPassword ? (
          <p id={newErrorId} className="auth-field-error" role="alert">
            {fieldErrors.newPassword}
          </p>
        ) : null}
      </div>

      <div className="auth-field">
        <label htmlFor={confirmId}>Nhập lại mật khẩu mới</label>
        <div className="password-input-wrap">
          <input
            ref={confirmPasswordRef}
            id={confirmId}
            name="confirmPassword"
            type={showConfirmPassword ? 'text' : 'password'}
            autoComplete="new-password"
            value={confirmPassword}
            onChange={(event) => {
              setConfirmPassword(event.target.value);
              clearFieldError('confirmPassword');
            }}
            disabled={busy}
            aria-invalid={Boolean(fieldErrors.confirmPassword)}
            aria-describedby={fieldErrors.confirmPassword ? confirmErrorId : undefined}
            required
          />
          <button
            type="button"
            className="password-toggle-btn"
            onClick={() => setShowConfirmPassword((prev) => !prev)}
            aria-label={
              showConfirmPassword
                ? 'Ẩn nhập lại mật khẩu mới'
                : 'Hiện nhập lại mật khẩu mới'
            }
            aria-pressed={showConfirmPassword}
            disabled={busy}
          >
            <EyeIcon />
          </button>
        </div>
        {fieldErrors.confirmPassword ? (
          <p id={confirmErrorId} className="auth-field-error" role="alert">
            {fieldErrors.confirmPassword}
          </p>
        ) : null}
      </div>

      {displayedError ? (
        <div className="auth-alert" role="alert">
          {displayedError}
        </div>
      ) : null}

      <button type="submit" className="auth-primary-btn" disabled={busy}>
        {submitting ? 'Đang cập nhật...' : submitLabel}
      </button>

      {secondaryAction}
    </form>
  );
}
