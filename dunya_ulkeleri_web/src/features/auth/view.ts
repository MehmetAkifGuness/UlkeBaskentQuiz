import { apiRequest, setToken } from '../../core/api.ts';
import type { AuthResponse } from '../../core/types.ts';
import { field, el, inputValue, run } from '../../core/dom.ts';
import { navigate } from '../../app/router.ts';
import type { Scope } from '../../core/scope.ts';
import { mountGoogle } from './google.ts';

type AuthPage = 'login' | 'register' | 'verify' | 'forgot' | 'reset';
const headings: Record<AuthPage, string> = {
  login: 'Hoş geldin', register: 'Hesap oluştur', verify: 'E-postanı doğrula',
  forgot: 'Şifreni mi unuttun?', reset: 'Yeni şifreni belirle',
};

export async function authView(root: HTMLElement, params: URLSearchParams, scope: Scope, page: AuthPage) {
  const submitLabel = { login: 'Giriş Yap', register: 'Hesap Oluştur', verify: 'Doğrula', forgot: 'Sıfırlama Kodu Gönder', reset: 'Şifreyi Güncelle' }[page];
  let fields = '';
  if (page === 'login') fields = field('username', 'Kullanıcı adı', 'text', 'autocomplete="username" required maxlength="255"') +
    field('password', 'Şifre', 'password', 'autocomplete="current-password" required');
  if (page === 'register') fields = field('register-username', 'Kullanıcı adı', 'text', 'autocomplete="username" required maxlength="255"') +
    field('register-email', 'E-posta', 'email', 'autocomplete="email" required') +
    field('register-password', 'Şifre', 'password', 'autocomplete="new-password" minlength="6" required');
  if (page === 'verify') fields = field('verify-email', 'E-posta', 'email', 'autocomplete="email" required') +
    field('verify-code', '6 haneli doğrulama kodu', 'text', 'autocomplete="one-time-code" inputmode="numeric" pattern="[0-9]{6}" required');
  if (page === 'forgot') fields = field('forgot-email', 'E-posta veya kullanıcı adı', 'text', 'autocomplete="username" required');
  if (page === 'reset') fields = field('reset-email', 'E-posta veya kullanıcı adı', 'text', 'autocomplete="username" required') +
    field('reset-code', 'Sıfırlama kodu', 'text', 'autocomplete="one-time-code" inputmode="numeric" pattern="[0-9]{6}" required') +
    field('reset-password', 'Yeni şifre', 'password', 'autocomplete="new-password" minlength="6" required');
  root.innerHTML = `<h2 id="login-title">${headings[page]}</h2>
    <form id="${page}-form"><fieldset id="login-controls">${fields}
      <button type="submit" class="primary" data-testid="${page}">${submitLabel}</button>
      ${page === 'verify' ? '<button type="button" id="resend-code" data-testid="resend-code" class="quiet">Kodu Yeniden Gönder</button>' : ''}
    </fieldset></form><div id="google-signin"></div>
    <nav class="auth-nav" aria-label="Hesap işlemleri">
      <a href="#/login" data-testid="show-login">Giriş Yap</a>
      <a href="#/register" data-testid="show-register">Kayıt Ol</a>
      <a href="#/verify" data-testid="show-verify">Kodum Var</a>
      <a href="#/forgot" data-testid="show-forgot">Şifremi Unuttum</a>
    </nav>`;
  const email = document.getElementById(page + '-email') as HTMLInputElement | null;
  if (email) email.value = params.get('email') || '';
  el<HTMLFormElement>(page + '-form').onsubmit = event => {
    event.preventDefault();
    const body = page === 'login' ? { username: inputValue('username'), password: el<HTMLInputElement>('password').value } :
      page === 'register' ? { username: inputValue('register-username'), email: inputValue('register-email'), password: el<HTMLInputElement>('register-password').value } :
      page === 'verify' ? { email: inputValue('verify-email'), code: inputValue('verify-code') } :
      page === 'forgot' ? { email: inputValue('forgot-email') } :
      { email: inputValue('reset-email'), resetCode: inputValue('reset-code'), newPassword: el<HTMLInputElement>('reset-password').value };
    root.querySelectorAll<HTMLInputElement>('input[type=password]').forEach(input => { input.value = ''; });
    void run(async () => {
      const result = await apiRequest<AuthResponse>('/auth/' + (page === 'verify' ? 'verify' : page === 'forgot' ? 'forgot-password' : page === 'reset' ? 'reset-password' : page), { method: 'POST', body });
      if (!scope.active) return;
      if (page === 'login') {
        if (!result.token) throw new Error(result.message || 'Giriş tamamlanamadı.');
        setToken(result.token, result.username || ('username' in body ? body.username : ''));
        navigate('/dashboard');
      } else if (page === 'register') navigate('/verify?' + new URLSearchParams({ email: String(body.email) }));
      else if (page === 'forgot') navigate('/reset?' + new URLSearchParams({ email: String(body.email) }));
      else navigate('/login');
    }, { retryable: false });
  };
  if (page === 'verify') el('resend-code').onclick = () => {
    if (!el<HTMLInputElement>('verify-email').reportValidity()) return;
    void run(() => apiRequest('/auth/resend-verification?' + new URLSearchParams({ email: inputValue('verify-email') }), { method: 'POST' }),
      { retryable: false, successMessage: 'Yeni doğrulama kodu gönderildi.' });
  };
  if (page === 'login') void mountGoogle(el('google-signin'), scope);
}
