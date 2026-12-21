import { getToken, setToken, clearToken } from './session.ts';
export { setToken, clearToken };

export class ApiError extends Error {
  status: number;
  constructor(message: string, status = 0) { super(message); this.status = status; }
}
interface RequestOptions {
  method?: string;
  body?: unknown;
  responseType?: 'text' | 'blob';
}

export async function apiRequest<T = unknown>(path: string, options: RequestOptions = {}): Promise<T> {
  const requestToken = getToken();
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (requestToken) headers.Authorization = 'Bearer ' + requestToken;
  const multipart = options.body instanceof FormData;
  if (options.body !== undefined && !multipart) headers['Content-Type'] = 'application/json';
  let response: Response;
  try {
    response = await fetch('/api' + path, {
      method: options.method || 'GET', headers,
      body: multipart ? options.body as FormData : options.body === undefined ? undefined : JSON.stringify(options.body),
      signal: AbortSignal.timeout(15000), credentials: 'omit', cache: 'no-store',
    });
  } catch { throw new ApiError('Sunucuya ulaşılamadı. Bağlantını kontrol edip tekrar dene.'); }
  if (response.status === 401 && requestToken && getToken() === requestToken) {
    clearToken();
    window.dispatchEvent(new Event('session-expired'));
  }
  if (response.ok && options.responseType === 'blob') return await response.blob() as T;
  const body = await response.text();
  let data: unknown = null;
  try {
    data = options.responseType === 'text' && response.ok ? body : body ? JSON.parse(body) : null;
  } catch { throw new ApiError('Sunucudan beklenmeyen bir yanıt geldi.', response.status); }
  if (!response.ok) {
    const message = typeof data === 'object' && data && 'message' in data ? String(data.message) : 'İşlem tamamlanamadı (' + response.status + ').';
    throw new ApiError(message, response.status);
  }
  return data as T;
}
