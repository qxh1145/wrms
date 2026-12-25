import { useState } from 'react';

import {
  ChangePasswordForm,
  resolvePasswordErrorMessage,
} from '../components/ChangePasswordForm';

interface ChangePasswordPageProps {
  onPasswordChanged: () => void | Promise<void>;
  onLogout: () => void | Promise<void>;
}

export function ChangePasswordPage({
  onPasswordChanged,
  onLogout,
}: ChangePasswordPageProps) {
  const [submitting, setSubmitting] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const [logoutError, setLogoutError] = useState<string | null>(null);

  async function handleLogoutClick() {
    if (submitting || loggingOut) {
      return;
    }
    setLoggingOut(true);
    setLogoutError(null);
    try {
      await onLogout();
    } catch (error: unknown) {
      setLogoutError(resolvePasswordErrorMessage(error));
    } finally {
      setLoggingOut(false);
    }
  }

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

        <ChangePasswordForm
          idPrefix="change"
          autoFocusCurrent
          disabled={loggingOut}
          onSuccess={onPasswordChanged}
          onSubmittingChange={(nextSubmitting) => {
            setSubmitting(nextSubmitting);
            if (nextSubmitting) {
              setLogoutError(null);
            }
          }}
          externalError={logoutError}
          secondaryAction={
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
          }
        />
      </section>
    </main>
  );
}
