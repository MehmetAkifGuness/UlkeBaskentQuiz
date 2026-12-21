import { apiRequest } from '../../core/api.ts';
import type { LeaderboardEntry, LeagueEntry, LeagueBoard } from '../../core/types.ts';
import { categories, modes } from '../../core/types.ts';
import { heading, el, options, escapeHtml, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';
import { presetAvatarUrl } from '../profile/avatar.ts';

export async function leaderboardView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  root.innerHTML = `<section id="leaderboard-page">${heading('Sıralama', 'Kendi ilerlemeni gör ve diğer kaşiflerle yarış.')}
    <div class="tab-row"><button id="category-tab" aria-pressed="true">Kategori</button><button id="league-tab" aria-pressed="false">Kupa Ligi</button></div>
    <div id="ranking-filters" class="filter-row"><div><label for="ranking-category">Bölge</label><select id="ranking-category" data-testid="ranking-category">${options(categories)}</select></div>
      <div><label for="ranking-mode">Soru modu</label><select id="ranking-mode">${options(Object.fromEntries(Object.entries(modes).filter(([key]) => key !== 'ENDLESS')))}</select></div></div>
    <p id="ranking-summary"></p><ol id="ranking" class="ranking-list" data-testid="ranking"></ol>
    <p id="ranking-empty" data-testid="ranking-empty" hidden>Bu bölgede henüz skor yok.</p></section>`;
  let league = false;
  let generation = 0;
  const load = async () => {
    const own = ++generation;
    el('ranking-filters').hidden = league;
    const category = el<HTMLSelectElement>('ranking-category').value;
    const mode = el<HTMLSelectElement>('ranking-mode').value;
    const response = league ? await apiRequest<LeagueBoard>('/user/league-leaderboard') :
      await apiRequest<LeaderboardEntry[]>('/user/leaderboard/' + encodeURIComponent(category) + '?' + new URLSearchParams({ mode }));
    if (!scope.active || generation !== own) return;
    const players: (LeaderboardEntry | LeagueEntry)[] = Array.isArray(response) ? response : [...response.topPlayers];
    if (!Array.isArray(response) && response.currentUser && !players.some(player => player.currentUser)) players.push(response.currentUser);
    el('ranking-summary').textContent = Array.isArray(response) ? '' : 'Sezon ' + response.season + ' · ' + response.totalPlayers + ' oyuncu';
    el('ranking-empty').hidden = players.length !== 0;
    el('ranking').innerHTML = players.map((player, index) => `<li data-testid="ranked-player" class="${player.currentUser ? 'current-player' : ''}">
      <span class="rank-position">${'rank' in player ? player.rank : index + 1}</span><span class="ranking-identity"><img class="rank-avatar" data-avatar-index="${index}" src="${presetAvatarUrl(player.avatarId)}" alt=""><span>${escapeHtml(player.username)}${player.currentUser ? ' (Sen)' : ''}</span></span>
      <strong>${'trophies' in player ? player.trophies + ' kupa' : player.score + ' puan'}</strong></li>`).join('');
    for (const [index, player] of players.entries()) {
      if (!player.hasCustomAvatar) continue;
      void apiRequest<Blob>('/user/avatar/image/' + encodeURIComponent(player.username), { responseType: 'blob' }).then(blob => {
        if (!scope.active || generation !== own) return;
        const image = root.querySelector<HTMLImageElement>('[data-avatar-index="' + index + '"]');
        if (!image) return;
        const url = URL.createObjectURL(blob); image.src = url; scope.add(() => URL.revokeObjectURL(url));
      }).catch(() => {});
    }
  };
  const choose = (value: boolean) => {
    league = value;
    el('category-tab').setAttribute('aria-pressed', String(!value)); el('league-tab').setAttribute('aria-pressed', String(value));
    void run(load);
  };
  el('category-tab').onclick = () => choose(false); el('league-tab').onclick = () => choose(true);
  el('ranking-category').onchange = () => { void run(load); }; el('ranking-mode').onchange = () => { void run(load); };
  await load();
}
