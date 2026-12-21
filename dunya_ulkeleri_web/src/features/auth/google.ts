import { apiRequest, setToken } from '../../core/api.ts';
import type { AuthResponse } from '../../core/types.ts';
import { navigate } from '../../app/router.ts';
import { run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';

interface GoogleIdentity {
  accounts: { id: {
    initialize(options: { client_id: string; callback: (data: { credential: string }) => void }): void;
    renderButton(node: HTMLElement, options: Record<string, string>): void;
  }};
}
declare global { interface Window { google?: GoogleIdentity } }
let loading: Promise<void> | null = null;

export async function mountGoogle(root: HTMLElement, scope: Scope) {
  const id = import.meta.env.VITE_GOOGLE_CLIENT_ID?.trim();
  if (!id) return;
  loading ??= new Promise<void>((resolve, reject) => {
    const script = document.createElement('script');
    script.src = 'https://accounts.google.com/gsi/client?hl=tr';
    script.async = true;
    script.onload = () => resolve();
    script.onerror = () => reject(new Error('Google giriş hizmetine ulaşılamadı.'));
    document.head.append(script);
  }).catch(error => { loading = null; throw error; });
  try {
    await loading;
    if (!scope.active || !window.google) return;
    window.google.accounts.id.initialize({
      client_id: id,
      callback: data => { void run(async () => {
        const auth = await apiRequest<AuthResponse>('/auth/google', { method: 'POST', body: { idToken: data.credential } });
        if (!auth.token || !auth.username) throw new Error('Google girişi tamamlanamadı.');
        if (!scope.active) return;
        setToken(auth.token, auth.username);
        navigate('/dashboard');
      }, { retryable: false }); },
    });
    window.google.accounts.id.renderButton(root, { theme: 'outline', size: 'large', locale: 'tr', text: 'signin_with' });
  } catch (error) {
    if (scope.active) root.textContent = error instanceof Error ? error.message : 'Google girişi yüklenemedi.';
  }
}
