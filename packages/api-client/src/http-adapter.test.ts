import assert from 'node:assert/strict';
import { afterEach, test } from 'node:test';

import {
  changePassword,
  createAdminUser,
  getAdminUser,
  getMe,
  health,
  listAdminUnits,
  listAdminUsers,
  login,
  logout,
  updateAdminUser,
} from './generated/endpoints';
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
          registeredAt: null,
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

test('generated admin units and users endpoints serialize query params, paths, and JSON bodies', async () => {
  const calls: Array<{ url: string; init?: RequestInit }> = [];
  const sampleUnit = {
    id: '11111111-1111-1111-1111-111111111111',
    code: 'KTHTDT',
    name: 'Phòng KTHTDT',
    unitType: 'SPECIALIZED_DEPARTMENT',
    mode: 'IN_SYSTEM',
  };
  const sampleUser = {
    id: '22222222-2222-2222-2222-222222222222',
    username: 'cb.hientruong',
    fullName: 'Cán bộ A',
    role: 'TASK_ASSIGNEE',
    unitId: sampleUnit.id,
    unitCode: sampleUnit.code,
    unitName: sampleUnit.name,
    locked: false,
    lockedAt: null,
    mustChangePassword: true,
  };

  registerHttpAdapter(async (url, init) => {
    calls.push({ url, init });
    if (url.endsWith('/api/v1/admin/units')) {
      return {
        data: { items: [sampleUnit] },
        status: 200,
        headers: new Headers(),
      };
    }
    if (url.includes('/api/v1/admin/users?')) {
      return {
        data: { page: 2, pageSize: 10, items: [sampleUser], total: 11 },
        status: 200,
        headers: new Headers(),
      };
    }
    return {
      data: sampleUser,
      status: init?.method === 'POST' ? 201 : 200,
      headers: new Headers(),
    };
  });

  const unitsRes = await listAdminUnits();
  const listRes = await listAdminUsers({
    role: 'TASK_ASSIGNEE',
    unitId: sampleUnit.id,
    locked: false,
    page: 2,
    pageSize: 10,
  });
  const createRes = await createAdminUser({
    username: 'cb.hientruong',
    fullName: 'Cán bộ A',
    role: 'TASK_ASSIGNEE',
    unitId: sampleUnit.id,
    initialPassword: 'test-only-client-fixture',
  });
  const detailRes = await getAdminUser(sampleUser.id);
  const patchRes = await updateAdminUser(sampleUser.id, {
    fullName: 'Cán bộ B',
    unitId: sampleUnit.id,
  });

  assert.equal(unitsRes.status, 200);
  assert.equal(listRes.status, 200);
  assert.equal(createRes.status, 201);
  assert.equal(detailRes.status, 200);
  assert.equal(patchRes.status, 200);

  assert.equal(calls.length, 5);
  assert.equal(calls[0]?.init?.method, 'GET');
  assert.match(String(calls[0]?.url), /\/api\/v1\/admin\/units$/);

  assert.equal(calls[1]?.init?.method, 'GET');
  const listUrl = new URL(String(calls[1]?.url), 'http://localhost');
  assert.equal(listUrl.pathname, '/api/v1/admin/users');
  assert.equal(listUrl.searchParams.get('role'), 'TASK_ASSIGNEE');
  assert.equal(listUrl.searchParams.get('unitId'), sampleUnit.id);
  assert.equal(listUrl.searchParams.get('locked'), 'false');
  assert.equal(listUrl.searchParams.get('page'), '2');
  assert.equal(listUrl.searchParams.get('pageSize'), '10');

  assert.equal(calls[2]?.init?.method, 'POST');
  assert.match(String(calls[2]?.url), /\/api\/v1\/admin\/users$/);
  assert.deepEqual(JSON.parse(String(calls[2]?.init?.body)), {
    username: 'cb.hientruong',
    fullName: 'Cán bộ A',
    role: 'TASK_ASSIGNEE',
    unitId: sampleUnit.id,
    initialPassword: 'test-only-client-fixture',
  });

  assert.equal(calls[3]?.init?.method, 'GET');
  assert.match(String(calls[3]?.url), /\/api\/v1\/admin\/users\/22222222-2222-2222-2222-222222222222$/);

  assert.equal(calls[4]?.init?.method, 'PATCH');
  assert.match(String(calls[4]?.url), /\/api\/v1\/admin\/users\/22222222-2222-2222-2222-222222222222$/);
  assert.deepEqual(JSON.parse(String(calls[4]?.init?.body)), {
    fullName: 'Cán bộ B',
    unitId: sampleUnit.id,
  });
});
