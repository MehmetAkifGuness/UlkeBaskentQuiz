let token = null;
export function setToken(value) { token = value; }
export function clearToken() { token = null; }

export async function apiRequest(path, options = {}) {
  const headers = { Accept: 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (options.body !== undefined) headers['Content-Type'] = 'application/json';
  let response;
  try {
    response = await fetch(`/api${path}`, {
      method: options.method || 'GET', headers,
      body: options.body === undefined ? undefined : JSON.stringify(options.body),
      signal: AbortSignal.timeout(15000), credentials: 'omit', cache: 'no-store',
    });
  } catch {
    throw new Error('Sunucuya ulaşılamadı. Bağlantını kontrol edip tekrar dene.');
  }
  if (response.status === 401 && token) {
    clearToken();
    window.dispatchEvent(new Event('session-expired'));
  }
  const body = await response.text();
  let data = null;
  try { data = body ? JSON.parse(body) : null; } catch {
    throw new Error('Sunucudan beklenmeyen bir yanıt geldi.');
  }
  if (!response.ok) {
    const error = new Error(data?.message || `İşlem tamamlanamadı (${response.status}).`);
    error.status = response.status;
    throw error;
  }
  return data;
}
