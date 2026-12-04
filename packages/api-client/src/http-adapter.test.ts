import assert from 'node:assert/strict';
import { afterEach, test } from 'node:test';

import { health } from './generated/endpoints';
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
