import { useEffect, useRef, useState, type FormEvent } from 'react';

import { changePassword } from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

interface ChangePasswordPageProps {
  onPasswordChanged: () => void | Promise<void>;
  onLogout: () => void | Promise<void>;
}

interface FieldErrors {
  currentPassword?: string;
  newPassword?: string;
  confirmPassword?: string;
}

type FocusableField = keyof FieldErrors;

const MIN_PASSWORD_LENGTH = 8;

function resolveGeneralErrorMessage(error: unknown): string {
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

export function ChangePasswordPage({
  onPasswordChanged,
  onLogout,
}: ChangePasswordPageProps) {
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
  const [loggingOut, setLoggingOut] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [generalError, setGeneralError] = useState<string | null>(null);
  const [pendingFocus, setPendingFocus] = useState<FocusableField | null>(null);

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

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (submitting || loggingOut) {
      return;
    }

    const nextFieldErrors: FieldErrors = {};
    if (!currentPassword.trim()) {
      nextFieldErrors.currentPassword = 'Vui lòng nhập mật khẩu hiện tại.';
    }
    if (!newPassword.trim()) {
      nextFieldErrors.newPassword = 'Vui lòng nhập mật khẩu mới.';
    } else if (newPassword.length < MIN_PASSWORD_LENGTH) {
      nextFieldErrors.newPassword =
        'Mật khẩu mới phải có tối thiểu 8 ký tự.';
    } else if (newPassword === currentPassword) {
      nextFieldErrors.newPassword =
        'Mật khẩu mới phải khác mật khẩu hiện tại.';
    }
    if (confirmPassword !== newPassword) {
      nextFieldErrors.confirmPassword =
        'Hai lần nhập mật khẩu mới chưa khớp.';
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
          setGeneralError(resolveGeneralErrorMessage(error));
        }
      } else {
        setGeneralError(resolveGeneralErrorMessage(error));
      }
      setSubmitting(false);
      return;
    }

    try {
      await onPasswordChanged();
    } catch {
      // Post-change cache invalidation errors must not be reported as a password-change failure.
    } finally {
      setSubmitting(false);
    }
  }

  async function handleLogoutClick() {
    if (submitting || loggingOut) {
      return;
    }
    setLoggingOut(true);
    try {
      await onLogout();
    } catch (error: unknown) {
      setGeneralError(resolveGeneralErrorMessage(error));
    } finally {
      setLoggingOut(false);
    }
  }

  const newPasswordDescribedBy = fieldErrors.newPassword
    ? 'new-password-helper new-password-error'
    : 'new-password-helper';

  return (
    <main className="auth-page change-password-page">
      <section
        className="auth-card change-password-card"
        aria-labelledby="change-password-heading"
      >
        <div className="auth-brand">
          <h1 id="change-password-heading">Đổi mật khẩu</h1>
          <p className="auth-subtitle">
            Tài khoản cần đổi mật khẩu trước khi dùng WRMS.
          </p>
        </div>

        <form
          className="auth-form"
          onSubmit={(event) => {
            void handleSubmit(event);
          }}
          noValidate
        >
          <div className="auth-field">
            <label htmlFor="change-current-password">Mật khẩu hiện tại</label>
            <div className="password-input-wrap">
              <input
                ref={currentPasswordRef}
                id="change-current-password"
                name="currentPassword"
                type={showCurrentPassword ? 'text' : 'password'}
                autoComplete="current-password"
                autoFocus
                value={currentPassword}
                onChange={(event) => setCurrentPassword(event.target.value)}
                disabled={submitting || loggingOut}
                aria-invalid={Boolean(fieldErrors.currentPassword)}
                aria-describedby={
                  fieldErrors.currentPassword
                    ? 'current-password-error'
                    : undefined
                }
                required
              />
              <button
                type="button"
                className="password-toggle-btn"
                onClick={() => setShowCurrentPassword((prev) => !prev)}
                aria-label={
                  showCurrentPassword
                    ? 'Ẩn mật khẩu hiện tại'
                    : 'Hiện mật khẩu hiện tại'
                }
                aria-pressed={showCurrentPassword}
                disabled={submitting || loggingOut}
              >
                <EyeIcon />
              </button>
            </div>
            {fieldErrors.currentPassword ? (
              <p
                id="current-password-error"
                className="auth-field-error"
                role="alert"
              >
                {fieldErrors.currentPassword}
              </p>
            ) : null}
          </div>

          <div className="auth-field">
            <label htmlFor="change-new-password">Mật khẩu mới</label>
            <div className="password-input-wrap">
              <input
                ref={newPasswordRef}
                id="change-new-password"
                name="newPassword"
                type={showNewPassword ? 'text' : 'password'}
                autoComplete="new-password"
                value={newPassword}
                onChange={(event) => setNewPassword(event.target.value)}
                disabled={submitting || loggingOut}
                aria-describedby={newPasswordDescribedBy}
                aria-invalid={Boolean(fieldErrors.newPassword)}
                required
              />
              <button
                type="button"
                className="password-toggle-btn"
                onClick={() => setShowNewPassword((prev) => !prev)}
                aria-label={
                  showNewPassword ? 'Ẩn mật khẩu mới' : 'Hiện mật khẩu mới'
                }
                aria-pressed={showNewPassword}
                disabled={submitting || loggingOut}
              >
                <EyeIcon />
              </button>
            </div>
            <p id="new-password-helper" className="auth-field-helper">
              Tối thiểu 8 ký tự, khác mật khẩu hiện tại.
            </p>
            {fieldErrors.newPassword ? (
              <p
                id="new-password-error"
                className="auth-field-error"
                role="alert"
              >
                {fieldErrors.newPassword}
              </p>
            ) : null}
          </div>

          <div className="auth-field">
            <label htmlFor="change-confirm-password">
              Nhập lại mật khẩu mới
            </label>
            <div className="password-input-wrap">
              <input
                ref={confirmPasswordRef}
                id="change-confirm-password"
                name="confirmPassword"
                type={showConfirmPassword ? 'text' : 'password'}
                autoComplete="new-password"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                disabled={submitting || loggingOut}
                aria-invalid={Boolean(fieldErrors.confirmPassword)}
                aria-describedby={
                  fieldErrors.confirmPassword
                    ? 'confirm-password-error'
                    : undefined
                }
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
                disabled={submitting || loggingOut}
              >
                <EyeIcon />
              </button>
            </div>
            {fieldErrors.confirmPassword ? (
              <p
                id="confirm-password-error"
                className="auth-field-error"
                role="alert"
              >
                {fieldErrors.confirmPassword}
              </p>
            ) : null}
          </div>

          {generalError ? (
            <div className="auth-alert" role="alert">
              {generalError}
            </div>
          ) : null}

          <button
            type="submit"
            className="auth-primary-btn"
            disabled={submitting || loggingOut}
          >
            {submitting ? 'Đang cập nhật...' : 'Đổi mật khẩu'}
          </button>

          <button
            type="button"
            className="auth-secondary-btn"
            onClick={() => {
              void handleLogoutClick();
            }}
            disabled={submitting || loggingOut}
          >
            {loggingOut ? 'Đang đăng xuất...' : 'Đăng xuất'}
          </button>
        </form>
      </section>
    </main>
  );
}
