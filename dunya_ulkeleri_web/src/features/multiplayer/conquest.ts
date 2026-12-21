import type { Country } from '../../core/types.ts';
import type { ConquestState } from './types.ts';
import { heading, el, escapeHtml, notice, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';
import { catalog } from '../countries/catalog.ts';
import { WorldMap } from '../countries/map.ts';
import { openRoom, roomSnapshot, subscribeRoom, submitConquestAnswer, controlConquest, leaveRoom } from './store.ts';
import { playersHtml } from './ui.ts';
import { navigate } from '../../app/router.ts';

export async function conquestGameView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const [countries] = await Promise.all([catalog(), openRoom('conquest')]);
  if (!scope.active) return;
  root.innerHTML = `<section id="conquest-game-page">${heading('Dünya Fethi')}
    <div class="room-code-banner"><span>Oda kodu</span><strong id="conquest-code"></strong><span id="conquest-connection" data-testid="room-connection"></span></div>
    <ul id="conquest-players" class="player-list"></ul>
    <div class="conquest-status"><h2 id="conquest-target" data-testid="conquest-target"></h2><span id="conquest-round"></span></div>
    <div class="map-toolbar"><button id="conquest-zoom-in" aria-label="Yakınlaştır">+</button><button id="conquest-zoom-out" aria-label="Uzaklaştır">−</button></div>
    <div id="conquest-map" class="map-surface"></div>
    <p id="conquest-feedback" role="status"></p><div class="actions">
      <button id="conquest-pause" class="secondary" data-testid="conquest-pause" hidden>Duraklat</button>
      <a href="#/conquest/lobby" class="button quiet">Lobiye Dön</a><button id="conquest-leave" class="quiet">Maçtan Ayrıl</button></div>
    <div id="conquest-result" data-testid="conquest-result" hidden></div>
    <details class="map-selection"><summary>Ülke listesinden seç</summary><div id="conquest-country-list" class="country-list"></div></details></section>`;
  const choose = (country: Country) => {
    const snapshot = roomSnapshot(); const state = snapshot.state as ConquestState | null;
    if (!state || state.status !== 'STARTED' || !snapshot.connected) return;
    const code = state.playableIsoCodes.includes(country.alpha2) ? country.alpha2 : country.alpha3 || country.alpha2;
    void run(async () => submitConquestAnswer(code, country.countryName), { retryable: false });
  };
  const map = new WorldMap(el('conquest-map'), countries, scope, choose);
  el('conquest-country-list').innerHTML = countries.map(country => `<button data-iso="${country.alpha2}" data-testid="conquest-country">${escapeHtml(country.countryName)}</button>`).join('');
  for (const button of root.querySelectorAll<HTMLButtonElement>('[data-iso]')) button.onclick = () => {
    const country = countries.find(item => item.alpha2 === button.dataset.iso); if (country) choose(country);
  };
  const render = () => {
    if (!scope.active) return;
    const snapshot = roomSnapshot(); const active = snapshot.active; const state = snapshot.state as ConquestState | null;
    if (!active || !state) return;
    el('conquest-code').textContent = state.roomCode;
    el('conquest-connection').textContent = snapshot.connected ? 'Canlı' : 'Yeniden bağlanılıyor…';
    el('conquest-players').innerHTML = playersHtml(state.players, active.playerId);
    el('conquest-target').textContent = state.currentRound ? 'Hedef: ' + state.currentRound.targetCountryName : 'Oyun hazırlanıyor…';
    el('conquest-round').textContent = state.currentRound ? 'Tur ' + state.currentRound.roundNumber : '';
    el('conquest-feedback').textContent = state.lastEventMessage || '';
    const colors: Record<string, string> = {};
    for (const [iso, color] of Object.entries(state.conqueredCountryColors)) {
      const country = countries.find(item => item.alpha2 === iso || item.alpha3 === iso);
      if (country) colors[country.alpha2] = color;
    }
    map.paint(colors);
    const me = state.players.find(player => player.playerId === active.playerId);
    for (const button of root.querySelectorAll<HTMLButtonElement>('[data-iso]')) {
      const country = countries.find(item => item.alpha2 === button.dataset.iso);
      button.disabled = !snapshot.connected || state.status !== 'STARTED' || state.roundLocked || !me || (me.remainingLives ?? 0) <= 0 ||
        !country || !state.playableIsoCodes.some(iso => iso === country.alpha2 || iso === country.alpha3);
    }
    el<HTMLButtonElement>('conquest-pause').hidden = snapshot.access?.role !== 'HOST' || state.status !== 'STARTED';
    notice(snapshot.error, Boolean(snapshot.error));
    if (state.status === 'PAUSED') navigate('/conquest/lobby');
    if (state.status === 'FINISHED') {
      const sorted = [...state.players].sort((a, b) => b.score - a.score);
      const draw = sorted.length > 1 && sorted[0].score === sorted[1].score;
      el('conquest-result').hidden = false;
      el('conquest-result').innerHTML = `<h2>${draw ? 'Berabere!' : escapeHtml(sorted[0]?.username || '') + ' kazandı'}</h2><p>Maç tamamlandı.</p><a href="#/conquest/online" class="primary button">Yeni Maç</a>`;
      el('conquest-result').scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }
  };
  scope.add(subscribeRoom(render));
  el('conquest-zoom-in').onclick = () => map.zoom(1.3); el('conquest-zoom-out').onclick = () => map.zoom(1 / 1.3);
  el('conquest-pause').onclick = () => { void run(() => controlConquest('pause'), { retryable: false }); };
  el('conquest-leave').onclick = () => { void run(async () => { await leaveRoom(); navigate('/conquest/online'); }, { retryable: false }); };
  render();
}
