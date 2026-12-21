import { apiRequest } from '../../core/api.ts';
import type { Profile, RecentSession } from '../../core/types.ts';
import { heading, escapeHtml } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';

export async function dashboardView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const [profile, sessions] = await Promise.all([
    apiRequest<Profile>('/user/profile'), apiRequest<RecentSession[]>('/user/recent-sessions?limit=3'),
  ]);
  if (!scope.active) return;
  root.innerHTML = `<section id="dashboard-page" data-testid="dashboard-page">
    ${heading('Hoş geldin, ' + profile.username, 'Bugün dünyayı nereden keşfedelim?')}
    <div class="dashboard-grid">
      <section class="dashboard-lead"><h2>Coğrafya &amp;<br>Strateji Merkezi</h2>
        <p>Kısa bir bilgi turuna katıl veya dünya haritasında yeni ülkeler keşfet.</p>
        <div class="actions"><a class="primary button" href="#/games">Oyuna Başla <span aria-hidden="true">→</span></a>
          <a class="secondary button" href="#/map">Dünya Haritası</a></div>
        <div class="daily-inline"><span>Günlük seri</span><strong>${profile.dailyStreak || 0} gün</strong>
          <a href="#/games?daily=1">${profile.hasPlayedDaily ? 'Bugünün görevi tamamlandı' : 'Günün görevini çöz'}</a></div>
      </section>
      <section class="journey-summary" aria-label="İlerlemen"><h2>Yolculuğun</h2>
        <dl><dt>Lig</dt><dd>${escapeHtml(profile.league)}</dd><dt>Kupa</dt><dd>${profile.trophies}</dd>
          <dt>Toplam ustalık</dt><dd>${profile.totalMasteryPoints}</dd><dt>Oynanan oyun</dt><dd>${profile.totalGamesPlayed}</dd></dl>
        <a href="#/profile">Profilini görüntüle →</a>
      </section>
    </div>
    <section class="mode-section"><h2>Dünya Fethi</h2><div class="mode-links">
      <a href="#/conquest/practice"><span class="mode-symbol">◎</span><div><h3>Pratik</h3><p>Ülkeleri haritada bul.</p></div><span>→</span></a>
      <a href="#/conquest/bot"><span class="mode-symbol">◇</span><div><h3>Bot ile</h3><p>Kendi hızında yarış.</p></div><span>→</span></a>
      <a href="#/conquest/online"><span class="mode-symbol">↔</span><div><h3>Çevrim içi</h3><p>Bir odaya katıl veya oda kur.</p></div><span>→</span></a>
    </div></section>
    <section class="recent-section"><div class="section-title"><h2>Son oturumlar</h2><a href="#/history">Çevrim içi geçmiş →</a></div>
      ${sessions.length ? '<ul class="session-list">' + sessions.map(item => `<li><div><strong>${escapeHtml(item.category)}</strong><span>${escapeHtml(item.gameMode)} · ${item.finished ? 'Tamamlandı' : 'Devam ediyor'}</span></div><strong>${item.currentScore} puan</strong></li>`).join('') + '</ul>' :
        '<p class="empty-state">İlk oyunundan sonra oturumlarını burada görebilirsin.</p>'}
    </section></section>`;
}
