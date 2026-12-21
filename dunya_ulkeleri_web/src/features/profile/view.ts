import { apiRequest, setToken } from '../../core/api.ts';
import type { Profile, AuthResponse } from '../../core/types.ts';
import { heading, el, escapeHtml, field, inputValue, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';
import { getUsername } from '../../core/session.ts';
import { presetAvatarUrl } from './avatar.ts';

export async function profileView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const [profile, scores] = await Promise.all([apiRequest<Profile>('/user/profile'), apiRequest<Record<string, number>>('/user/my-category-scores')]);
  if (!scope.active) return;
  root.innerHTML = `<section id="profile-page">${heading('Profil')}
    <div class="profile-grid"><section class="panel">
      <div class="profile-identity"><img id="profile-avatar" class="profile-avatar" alt="Profil fotoğrafın"><div><h2 id="profile-name"></h2><p>${escapeHtml(profile.league)} · ${profile.trophies} kupa</p></div></div>
      <dl id="profile" data-testid="profile"></dl>
      <a class="button secondary" href="#/history">Çevrim İçi Maçlarım →</a><a class="button quiet" href="#/settings">Ayarlar</a>
    </section><section class="panel"><h2>Kullanıcı adını düzenle</h2>
      <form id="rename-form">${field('new-username', 'Yeni kullanıcı adı', 'text', 'required minlength="3" maxlength="20" autocomplete="username"')}
        <button class="primary" type="submit" data-testid="rename">Değişiklikleri Kaydet</button></form>
      <div class="avatar-settings"><h2>Profil fotoğrafı</h2><label for="avatar-file">JPEG, PNG veya WebP · En çok 2 MB</label>
        <input type="file" id="avatar-file" data-testid="avatar-file" accept="image/jpeg,image/png,image/webp">
        <button id="remove-avatar" class="quiet" data-testid="remove-avatar">Fotoğrafı Kaldır</button>
        <div class="avatar-choices" aria-label="Hazır avatar seç">${Array.from({ length: 15 }, (_, i) =>
          `<button data-avatar="${i + 1}" aria-label="Avatar ${i + 1}"><img src="${presetAvatarUrl(i + 1)}" alt="" loading="lazy"></button>`).join('')}</div>
      </div></section></div>
    <section class="panel"><h2>Kategori rekorları</h2><dl>${Object.keys(scores).length ?
      Object.entries(scores).map(([name, value]) => `<dt>${escapeHtml(name)}</dt><dd>${value} puan</dd>`).join('') : '<dt>Henüz rekorun yok</dt><dd>İlk oyununu oyna.</dd>'}</dl></section>
    <details class="danger-zone"><summary>Hesabı sil</summary><p>Hesabın ve kişisel verilerin kalıcı olarak silinir. Onaylamak için SİL yaz.</p>
      <form id="delete-account-form">${field('delete-confirmation', 'Silme onayı', 'text', 'autocomplete="off"')}
        <button id="delete-account" data-testid="delete-account" type="submit" class="danger" disabled>Hesabımı Kalıcı Olarak Sil</button></form></details></section>`;
  let current = profile;
  let avatarGeneration = 0;
  let avatarUrl = '';
  scope.add(() => { avatarGeneration++; if (avatarUrl) URL.revokeObjectURL(avatarUrl); });
  const show = () => {
    el('profile-name').textContent = current.username;
    el<HTMLInputElement>('new-username').value = current.username;
    const rows = [['Kullanıcı adı', current.username], ['E-posta', current.email], ['Lig', current.league], ['Kupa', current.trophies],
      ['Oynanan oyun', current.totalGamesPlayed], ['Toplam ustalık', current.totalMasteryPoints], ['Günlük seri', (current.dailyStreak || 0) + ' gün']];
    el('profile').innerHTML = rows.map(([name, value]) => `<dt>${escapeHtml(name)}</dt><dd>${escapeHtml(value)}</dd>`).join('');
  };
  const showAvatar = async () => {
    const own = ++avatarGeneration;
    if (avatarUrl) { URL.revokeObjectURL(avatarUrl); avatarUrl = ''; }
    const image = el<HTMLImageElement>('profile-avatar');
    image.src = presetAvatarUrl(current.avatarId);
    if (!current.hasCustomAvatar) return;
    const blob = await apiRequest<Blob>('/user/avatar/image/' + encodeURIComponent(current.username), { responseType: 'blob' });
    if (!scope.active || own !== avatarGeneration) return;
    const url = URL.createObjectURL(blob);
    avatarUrl = url; image.src = url;
  };
  const refresh = async () => {
    const data = await apiRequest<Profile>('/user/profile');
    if (!scope.active) return;
    current = data; show(); await showAvatar();
  };
  el<HTMLFormElement>('rename-form').onsubmit = event => {
    event.preventDefault(); const username = inputValue('new-username');
    void run(async () => {
      const auth = await apiRequest<AuthResponse>('/user/username', { method: 'PUT', body: { username } });
      if (!auth.token) throw new Error('Yeni oturum bilgisi alınamadı.');
      setToken(auth.token, auth.username || username);
      const badge = document.getElementById('shell-username');
      if (badge) badge.textContent = getUsername();
      await refresh();
    }, { retryable: false, successMessage: 'Kullanıcı adın güncellendi.' });
  };
  el<HTMLInputElement>('avatar-file').onchange = () => {
    const file = el<HTMLInputElement>('avatar-file').files?.[0];
    if (!file) return;
    void run(async () => {
      if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 2 * 1024 * 1024) throw new Error('En çok 2 MB JPEG, PNG veya WebP seç.');
      const body = new FormData(); body.append('avatar', file);
      await apiRequest('/user/avatar/upload', { method: 'POST', body }); await refresh();
    }, { retryable: false });
  };
  el('remove-avatar').onclick = () => { void run(async () => { await apiRequest('/user/avatar/custom', { method: 'DELETE' }); await refresh(); }, { retryable: false }); };
  for (const item of root.querySelectorAll<HTMLButtonElement>('[data-avatar]')) item.onclick = () => { void run(async () => {
    await apiRequest('/user/avatar/' + item.dataset.avatar, { method: 'PUT', responseType: 'text' }); await refresh();
  }, { retryable: false }); };
  el<HTMLInputElement>('delete-confirmation').oninput = () => { el<HTMLButtonElement>('delete-account').disabled = el<HTMLInputElement>('delete-confirmation').value !== 'SİL'; };
  el<HTMLFormElement>('delete-account-form').onsubmit = event => {
    event.preventDefault();
    if (el<HTMLInputElement>('delete-confirmation').value !== 'SİL') return;
    void run(async () => {
      await apiRequest('/user/account', { method: 'DELETE' });
      window.dispatchEvent(new Event('session-expired'));
    }, { retryable: false });
  };
  show(); await showAvatar();
}
