import { apiRequest } from '../../core/api.ts';
import type { Profile } from '../../core/types.ts';
import { settings, saveSettings } from '../../core/feedback.ts';
import { heading, el, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';

export async function settingsView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  let profile = await apiRequest<Profile>('/user/profile');
  if (!scope.active) return;
  const local = settings();
  root.innerHTML = `<section id="settings-page">${heading('Ayarlar')}
    <section class="panel settings-panel"><h2>Oyun deneyimi</h2>
      <label class="switch-row"><span>Ses efektleri<small>Doğru ve yanlış cevaplarda ses çal.</small></span><input id="sound-setting" type="checkbox" ${local.sound ? 'checked' : ''}></label>
      <label class="switch-row"><span>Titreşim<small>Destekleyen cihazlarda dokunsal geri bildirim.</small></span><input id="vibration-setting" type="checkbox" ${local.vibration ? 'checked' : ''}></label>
    </section>
    <section class="panel settings-panel"><h2>Görünürlük</h2>
      <label class="switch-row"><span>Kullanıcı adımı sıralamada göster<small>Diğer oyuncular kullanıcı adını görebilir.</small></span><input id="name-visibility" data-testid="name-visibility" type="checkbox" ${profile.showUsernameOnLeaderboard ? 'checked' : ''}></label>
      <label class="switch-row"><span>Fotoğrafımı sıralamada göster<small>Önce kullanıcı adı görünürlüğünü etkinleştir.</small></span><input id="avatar-visibility" type="checkbox" ${profile.showAvatarOnLeaderboard ? 'checked' : ''}></label>
    </section>
    <section class="panel"><h2>Hesap ve uygulama</h2><div class="link-list">
      <a href="#/profile">Profil ve hesap yönetimi →</a><a href="#/dictionary">Ülke Sözlüğü →</a>
      <a href="/privacy" target="_blank" rel="noopener">Gizlilik Politikası ↗</a>
    </div></section></section>`;
  const saveLocal = () => saveSettings({ sound: el<HTMLInputElement>('sound-setting').checked, vibration: el<HTMLInputElement>('vibration-setting').checked });
  el('sound-setting').onchange = saveLocal; el('vibration-setting').onchange = saveLocal;
  el('name-visibility').onchange = () => {
    const input = el<HTMLInputElement>('name-visibility'); const value = input.checked;
    input.checked = profile.showUsernameOnLeaderboard;
    if (value && !window.confirm('Kullanıcı adın diğer oyunculara açık olacak. Onaylıyor musun?')) return;
    void run(async () => {
      profile = await apiRequest<Profile>('/user/leaderboard-name-visibility', { method: 'PUT', body: value });
      if (!scope.active) return;
      input.checked = profile.showUsernameOnLeaderboard;
      el<HTMLInputElement>('avatar-visibility').checked = profile.showAvatarOnLeaderboard;
    }, { retryable: false });
  };
  el('avatar-visibility').onchange = () => {
    const input = el<HTMLInputElement>('avatar-visibility'); const value = input.checked;
    input.checked = profile.showAvatarOnLeaderboard;
    void run(async () => {
      profile = await apiRequest<Profile>('/user/leaderboard-avatar-visibility', { method: 'PUT', body: value });
      if (scope.active) input.checked = profile.showAvatarOnLeaderboard;
    }, { retryable: false });
  };
}
