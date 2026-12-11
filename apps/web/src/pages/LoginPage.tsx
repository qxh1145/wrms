import type { MeResponse } from '@cfrms/api-client';
import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';

import { loginWeb } from '../api/auth';
import { ApiNetworkError, ApiRequestError } from '../api/errors';

function resolveLoginErrorMessage(error: unknown): string {
  if (error instanceof ApiRequestError) {
    const firstFieldMessage = error.apiError?.fields?.[0]?.message?.trim();
    const apiMessage = error.apiError?.message?.trim();
    return (
      firstFieldMessage ||
      apiMessage ||
      error.message.trim() ||
      'Đăng nhập không thành công. Vui lòng thử lại.'
    );
  }
  if (error instanceof ApiNetworkError) {
    return error.message;
  }
  return 'Đăng nhập không thành công. Vui lòng thử lại.';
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

export function LoginPage() {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const usernameInputRef = useRef<HTMLInputElement>(null);
  const passwordInputRef = useRef<HTMLInputElement>(null);

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [pendingFocus, setPendingFocus] = useState<'username' | 'password' | null>(
    null,
  );

  useEffect(() => {
    if (submitting || pendingFocus === null) {
      return;
    }
    if (pendingFocus === 'username') {
      usernameInputRef.current?.focus();
    } else {
      passwordInputRef.current?.focus();
    }
    setPendingFocus(null);
  }, [submitting, pendingFocus]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (submitting) {
      return;
    }

    const trimmedUsername = username.trim();
    if (!trimmedUsername) {
      setErrorMessage('Vui lòng nhập tên đăng nhập.');
      setPendingFocus('username');
      return;
    }
    if (!password.trim()) {
      setErrorMessage('Vui lòng nhập mật khẩu.');
      setPendingFocus('password');
      return;
    }

    setSubmitting(true);
    setErrorMessage(null);
    setPendingFocus(null);
    let me: MeResponse;
    try {
      me = await loginWeb({ username: trimmedUsername, password });
    } catch (error: unknown) {
      setPassword('');
      setErrorMessage(resolveLoginErrorMessage(error));
      setPendingFocus('password');
      setSubmitting(false);
      return;
    }

    try {
      queryClient.clear();
      queryClient.setQueryData(['me'], me);
    } catch {
      // Post-login cache updates must not report a failed sign-in; route will fetch /me using the new session cookie.
    } finally {
      setSubmitting(false);
    }
    void navigate('/', { replace: true });
  }

  return (
    <main className="auth-page login-page">
      <section className="auth-card login-card" aria-labelledby="login-heading">
        <div className="auth-brand">
          <h1 id="login-heading">WRMS · Phường Hòa Xuân</h1>
        </div>

        <form
          className="auth-form"
          onSubmit={(event) => {
            void handleSubmit(event);
          }}
          noValidate
        >
          <div className="auth-field">
            <label htmlFor="login-username">Tên đăng nhập</label>
            <input
              ref={usernameInputRef}
              id="login-username"
              name="username"
              type="text"
              autoComplete="username"
              autoFocus
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              disabled={submitting}
              aria-invalid={Boolean(errorMessage)}
              aria-describedby={errorMessage ? 'login-error' : undefined}
              required
            />
          </div>

          <div className="auth-field">
            <label htmlFor="login-password">Mật khẩu</label>
            <div className="password-input-wrap">
              <input
                ref={passwordInputRef}
                id="login-password"
                name="password"
                type={showPassword ? 'text' : 'password'}
                autoComplete="current-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                disabled={submitting}
                aria-invalid={Boolean(errorMessage)}
                aria-describedby={errorMessage ? 'login-error' : undefined}
                required
              />
              <button
                type="button"
                className="password-toggle-btn"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                aria-pressed={showPassword}
                disabled={submitting}
              >
                <EyeIcon />
              </button>
            </div>
          </div>

          {errorMessage ? (
            <div id="login-error" className="auth-alert" role="alert">
              {errorMessage}
            </div>
          ) : null}

          <button
            type="submit"
            className="auth-primary-btn"
            disabled={submitting}
          >
            {submitting ? 'Đang đăng nhập...' : 'Đăng nhập'}
          </button>
        </form>
      </section>
    </main>
  );
}
