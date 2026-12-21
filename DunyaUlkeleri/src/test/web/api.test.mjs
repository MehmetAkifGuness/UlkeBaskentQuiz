import { test, beforeEach, afterEach } from 'node:test';
import assert from 'node:assert/strict';
import { apiRequest, clearToken, setToken } from '../../../../dunya_ulkeleri_web/src/core/api.ts';

const originalFetch = globalThis.fetch;
const originalWindow = globalThis.window;

beforeEach(() => {
  clearToken();
  globalThis.window = new EventTarget();
});

afterEach(() => {
  globalThis.fetch = originalFetch;
  globalThis.window = originalWindow;
});

test('JSON request uses the active bearer token and body', async () => {
  setToken('test-session');
  globalThis.fetch = async (path, options) => {
    assert.equal(path, '/api/user/username');
    assert.equal(options.headers.Authorization, 'Bearer test-session');
    assert.deepEqual(JSON.parse(options.body), { username: 'new-name' });
    assert.equal(options.credentials, 'omit');
    return Response.json({ token: 'replacement' });
  };
  const result = await apiRequest('/user/username', {
    method: 'PUT', body: { username: 'new-name' },
  });
  assert.equal(result.token, 'replacement');
});

test('known text endpoint accepts a committed non-JSON success response', async () => {
  globalThis.fetch = async () => new Response('Hata başarıyla silindi.', {
    status: 200, headers: { 'content-type': 'application/json' },
  });
  assert.equal(await apiRequest('/user/mistakes/1', {
    method: 'DELETE', responseType: 'text',
  }), 'Hata başarıyla silindi.');
});

test('204 response becomes null', async () => {
  globalThis.fetch = async () => new Response(null, { status: 204 });
  assert.equal(await apiRequest('/auth/logout', { method: 'POST' }), null);
});

test('current session HTML 401 clears authentication exactly once', async () => {
  let expired = 0;
  window.addEventListener('session-expired', () => expired++);
  setToken('expired');
  globalThis.fetch = async () => new Response('<html>expired</html>', { status: 401 });
  await assert.rejects(apiRequest('/user/profile'), error => error.status === 401);
  assert.equal(expired, 1);
  globalThis.fetch = async (_path, options) => {
    assert.equal(options.headers.Authorization, undefined);
    return Response.json({});
  };
  await apiRequest('/user/profile');
});

test('late 401 from an old request preserves a replacement session', async () => {
  let respond;
  let expired = 0;
  window.addEventListener('session-expired', () => expired++);
  setToken('old');
  globalThis.fetch = () => new Promise(resolve => { respond = resolve; });
  const request = apiRequest('/user/profile');
  setToken('new');
  respond(Response.json({ message: 'Expired' }, { status: 401 }));
  await assert.rejects(request, error => error.status === 401);
  assert.equal(expired, 0);
  globalThis.fetch = async (_path, options) => {
    assert.equal(options.headers.Authorization, 'Bearer new');
    return Response.json({});
  };
  await apiRequest('/user/profile');
});

test('network failure returns an error after a single attempt', async () => {
  let calls = 0;
  globalThis.fetch = async () => { calls++; throw new TypeError('offline'); };
  await assert.rejects(apiRequest('/game/start', { method: 'POST' }), /Sunucuya ulaşılamadı/);
  assert.equal(calls, 1);
});

test('unexpected successful HTML does not become a valid JSON profile', async () => {
  globalThis.fetch = async () => new Response('<html>proxy error</html>', { status: 200 });
  await assert.rejects(apiRequest('/user/profile'), /beklenmeyen bir yanıt/);
});

test('403 keeps the session and exposes the server error', async () => {
  setToken('valid');
  globalThis.fetch = async () => Response.json({ message: 'Yetkin yok.' }, { status: 403 });
  await assert.rejects(apiRequest('/user/profile'), error =>
    error.status === 403 && error.message === 'Yetkin yok.');
  globalThis.fetch = async (_path, options) => {
    assert.equal(options.headers.Authorization, 'Bearer valid');
    return Response.json({});
  };
  await apiRequest('/user/profile');
});
