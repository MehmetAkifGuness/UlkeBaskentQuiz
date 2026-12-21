let token: string | null = null;
let username: string | null = null;

function persist() {
  try {
    if (token) window.sessionStorage?.setItem('dunya.session', JSON.stringify({ token, username }));
    else window.sessionStorage?.removeItem('dunya.session');
  } catch { /* The in-memory session remains usable when storage is unavailable. */ }
}

export function getToken() { return token; }
export function getUsername() { return username; }
export function setToken(value: string, name?: string) {
  const previousToken = token;
  token = value;
  if (name !== undefined) username = name;
  persist();
  if (previousToken && previousToken !== value) window.dispatchEvent(new Event('session-updated'));
}
export function clearToken() {
  token = null;
  username = null;
  persist();
}
export function restoreToken() {
  try {
    const saved = JSON.parse(window.sessionStorage.getItem('dunya.session') || 'null');
    if (typeof saved?.token === 'string' && typeof saved?.username === 'string') {
      token = saved.token;
      username = saved.username;
    }
  } catch { clearToken(); }
}
