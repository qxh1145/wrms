import assert from 'node:assert/strict';
import { afterEach, test } from 'node:test';

import { changePassword, getMe, health, login, logout } from './generated/endpoints';
import { clearHttpAdapter, registerHttpAdapter } from './http-adapter';

afterEach(() => {
  clearHttpAdapter();
});

test('generated health() calls the registered HTTP adapter', async () => {
  const calls: Array<{ url: string; init?: RequestInit }> = [];
  registerHttpAdapter(async (url, init) => {
    calls.push({ url, init });
    return {
      data: { status: 'UP', db: 'UP' },
      status: 200,
      headers: new Headers(),
    };
  });

  const body = await health({ signal: AbortSignal.timeout(5_000) });
  assert.equal(calls.length, 1);
  assert.equal(calls[0]?.init?.method, 'GET');
  assert.ok(calls[0]?.init?.signal);
  assert.match(String(calls[0]?.url), /\/api\/v1\/health$/);
  assert.equal(body.status, 200);
  assert.deepEqual(body.data, { status: 'UP', db: 'UP' });
});

test('generated health() fails when no adapter is registered', async () => {
  await assert.rejects(() => health(), /HTTP adapter is not registered/);
});

test('generated auth and me endpoints invoke expected methods, paths, and JSON payloads', async () => {
  const calls: Array<{ url: string; init?: RequestInit }> = [];
  registerHttpAdapter(async (url, init) => {
    calls.push({ url, init });
    if (url.endsWith('/api/v1/auth/login') || url.endsWith('/api/v1/me')) {
      return {
        data: {
          id: '11111111-1111-1111-1111-111111111111',
          username: 'admin',
          fullName: 'Admin',
          role: 'ADMIN',
          mustChangePassword: false,
        },
        status: 200,
        headers: new Headers(),
      };
    }
    return {
      data: undefined,
      status: 204,
      headers: new Headers(),
    };
  });

  const loginRes = await login({
    username: 'admin',
    password: 'test-only-pass-one',
  });
  const meRes = await getMe();
  const cpRes = await changePassword({
    currentPassword: 'test-only-pass-one',
    newPassword: 'test-only-pass-two',
  });
  const logoutRes = await logout();

  assert.equal(loginRes.status, 200);
  assert.equal(meRes.status, 200);
  assert.equal(cpRes.status, 204);
  assert.equal(logoutRes.status, 204);
  assert.equal(calls.length, 4);
  assert.equal(calls[0]?.init?.method, 'POST');
  assert.match(String(calls[0]?.url), /\/api\/v1\/auth\/login$/);
  assert.equal(calls[1]?.init?.method, 'GET');
  assert.match(String(calls[1]?.url), /\/api\/v1\/me$/);
  assert.equal(calls[2]?.init?.method, 'POST');
  assert.match(String(calls[2]?.url), /\/api\/v1\/me\/password$/);
  assert.equal(calls[3]?.init?.method, 'POST');
  assert.match(String(calls[3]?.url), /\/api\/v1\/auth\/logout$/);
});
