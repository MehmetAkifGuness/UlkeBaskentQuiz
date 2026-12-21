import { heading, el, notice, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';
import { openRoom, roomSnapshot, subscribeRoom, sendRoom, controlConquest, leaveRoom } from './store.ts';
import type { ConquestState } from './types.ts';
import { playersHtml } from './ui.ts';
import { navigate } from '../../app/router.ts';

export async function conquestLobby(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  await openRoom('conquest');
  if (!scope.active) return;
  root.innerHTML = `<section id="conquest-lobby-page">${heading('Fetih Lobisi')}
    <div class="room-code-banner"><span>Oda kodu</span><strong id="lobby-code" data-testid="lobby-code"></strong><span id="lobby-role" data-testid="lobby-role"></span></div>
    <p id="lobby-connection" data-testid="room-connection"></p><ul id="lobby-players" class="player-list"></ul>
    <div class="actions"><button id="ready" data-testid="ready" class="secondary">Hazırım</button>
      <button id="start-room" data-testid="start-room" class="primary" hidden>Oyunu Başlat</button>
      <button id="resume-room" data-testid="resume-room" class="primary" hidden>Oyuna Devam Et</button>
      <button id="enter-room" class="primary" hidden>Oyuna Dön</button>
      <button id="leave-room" data-testid="leave-room" class="quiet">Odadan Ayrıl</button></div>
    <p id="lobby-help"></p></section>`;
  const render = () => {
    if (!scope.active) return;
    const { state: raw, active, access, connected, error } = roomSnapshot();
    const state = raw as ConquestState | null;
    if (!state || !active) return;
    el('lobby-code').textContent = state.roomCode;
    el('lobby-role').textContent = access?.role === 'HOST' ? 'Oda sahibi' : 'Katılımcı';
    el('lobby-connection').textContent = connected ? 'Canlı bağlantı açık' : 'Yeniden bağlanılıyor…';
    el('lobby-players').innerHTML = playersHtml(state.players, active.playerId);
    const me = state.players.find(player => player.playerId === active.playerId);
    const host = access?.role === 'HOST';
    const waiting = state.status === 'WAITING';
    el<HTMLButtonElement>('ready').hidden = !waiting;
    el<HTMLButtonElement>('ready').disabled = !connected;
    el('ready').textContent = me?.ready ? 'Hazır Değilim' : 'Hazırım';
    el<HTMLButtonElement>('start-room').hidden = !host || !waiting;
    el<HTMLButtonElement>('start-room').disabled = !connected || state.players.length < 2 || !state.players.every(player => player.ready && player.connected);
    el<HTMLButtonElement>('resume-room').hidden = !host || state.status !== 'PAUSED';
    el<HTMLButtonElement>('resume-room').disabled = !connected;
    el('enter-room').hidden = state.status !== 'STARTED';
    el('lobby-help').textContent = waiting ? 'En az iki oyuncu bağlanıp hazır olduğunda oda sahibi oyunu başlatabilir.' :
      state.status === 'PAUSED' ? 'Oyun duraklatıldı. Oda sahibinin devam etmesi bekleniyor.' : '';
    notice(error, Boolean(error));
    if (state.status === 'STARTED' || state.status === 'FINISHED') navigate('/conquest/game');
  };
  scope.add(subscribeRoom(render));
  el('ready').onclick = () => { const snapshot = roomSnapshot(); const state = snapshot.state as ConquestState; const me = state.players.find(player => player.playerId === snapshot.active?.playerId);
    void run(async () => sendRoom('ready', { ready: !me?.ready }), { retryable: false }); };
  el('start-room').onclick = () => { void run(async () => sendRoom('start'), { retryable: false }); };
  el('resume-room').onclick = () => { void run(() => controlConquest('resume'), { retryable: false }); };
  el('enter-room').onclick = () => navigate('/conquest/game');
  el('leave-room').onclick = () => { void run(async () => { await leaveRoom(); navigate('/conquest/online'); }, { retryable: false }); };
  render();
}
