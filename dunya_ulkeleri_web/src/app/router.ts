import { getToken } from '../core/session.ts';
import { Scope } from '../core/scope.ts';
import { escapeHtml, notice } from '../core/dom.ts';
import { mountShell, mountPublic, markNavigation } from './shell.ts';

type Handler = (root: HTMLElement, params: URLSearchParams, scope: Scope) => void | Promise<void>;
const routes = new Map<string, Handler>();
let scope = new Scope();
let generation = 0;

export function register(path: string, handler: Handler) { routes.set(path, handler); }
export function navigate(path: string) {
  if (location.hash === '#' + path) void renderRoute();
  else location.hash = path;
}
export function currentRoute() { return location.hash.slice(1).split('?')[0] || '/dashboard'; }

export async function renderRoute() {
  const ownGeneration = ++generation;
  scope.dispose();
  scope = new Scope();
  const ownScope = scope;
  let [path, query = ''] = (location.hash.slice(1) || '/dashboard').split('?');
  const publicPage = ['/login', '/register', '/verify', '/forgot', '/reset'].includes(path);
  if (!getToken() && !publicPage) { navigate('/login'); return; }
  if (getToken() && publicPage) { navigate('/dashboard'); return; }
  const root = publicPage ? mountPublic() : mountShell();
  markNavigation(path);
  document.querySelectorAll('.mobile-tools[open]').forEach(menu => menu.removeAttribute('open'));
  root.dataset.busy = 'false';
  root.innerHTML = '<p class="loading" role="status">Yükleniyor…</p>';
  notice('');
  const retryButton = document.getElementById('retry');
  if (retryButton) retryButton.hidden = true;
  const handler = routes.get(path);
  if (!handler) {
    root.innerHTML = '<h1>Sayfa bulunamadı</h1><a href="#/dashboard">Anasayfaya dön</a>';
    return;
  }
  try {
    await handler(root, new URLSearchParams(query), ownScope);
    if (generation === ownGeneration && ownScope.active) { window.scrollTo(0, 0); root.focus({ preventScroll: true }); }
  } catch (error) {
    if (generation !== ownGeneration || !ownScope.active) return;
    root.innerHTML = '<h1>İçerik yüklenemedi</h1><p>' + escapeHtml(error instanceof Error ? error.message : 'Tekrar dene.') + '</p>';
    const retry = document.getElementById('retry') as HTMLButtonElement | null;
    if (retry) { retry.hidden = false; retry.onclick = () => { void renderRoute(); }; }
  }
}

export function startRouter() {
  window.addEventListener('hashchange', () => { void renderRoute(); });
  void renderRoute();
}
