import { heading, el, escapeHtml, notice, run } from '../../core/dom.ts';
import { navigate } from '../../app/router.ts';
import type { Scope } from '../../core/scope.ts';
import { openRoom, roomSnapshot, subscribeRoom, submitDuelAnswer, leaveRoom } from './store.ts';
import type { DuelState } from './types.ts';
import { playersHtml } from './ui.ts';

export async function duelView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  await openRoom('duel');
  if (!scope.active) return;
  root.innerHTML = `<section id="duel-game-page">${heading('Düello')}
    <div class="room-code-banner"><span>Oda kodu</span><strong id="duel-code" data-testid="duel-code"></strong><span id="duel-connection" data-testid="room-connection"></span></div>
    <ul class="player-list" id="duel-players"></ul>
    <article class="quiz-card"><div id="duel-round-info"></div><div id="duel-question-content"></div>
      <p id="duel-feedback" role="status"></p></article>
    <div class="actions"><button id="duel-leave" class="quiet">Maçtan Ayrıl</button><a href="#/games" class="button secondary">Oyun Merkezine Dön</a></div></section>`;
  let shown = '';
  const render = () => {
    if (!scope.active) return;
    const snapshot = roomSnapshot(); const state = snapshot.state as DuelState | null; const active = snapshot.active;
    if (!state || !active) return;
    el('duel-code').textContent = state.roomCode;
    el('duel-connection').textContent = snapshot.connected ? 'Canlı' : 'Yeniden bağlanılıyor…';
    el('duel-players').innerHTML = playersHtml(state.players, active.playerId);
    el('duel-feedback').textContent = state.lastEventMessage || '';
    notice(snapshot.error, Boolean(snapshot.error));
    const round = state.currentRound;
    const identity = state.status + ':' + round?.roundNumber + ':' + round?.locked + ':' + active.answeredRound + ':' + snapshot.connected;
    if (identity === shown) return; shown = identity;
    if (state.finished || state.status === 'FINISHED') {
      const sorted = [...state.players].sort((a, b) => b.score - a.score);
      const draw = sorted.length > 1 && sorted[0].score === sorted[1].score;
      el('duel-question-content').innerHTML = `<h2 data-testid="duel-result">${draw ? 'Berabere!' : escapeHtml(state.winnerUsername || sorted[0]?.username || '') + ' kazandı'}</h2><p>Karşılaşma tamamlandı.</p><a href="#/duel" class="primary button">Yeni Düello</a>`;
      el('duel-round-info').textContent = ''; return;
    }
    if (!round || state.status === 'WAITING') {
      el('duel-question-content').innerHTML = '<h2 data-testid="duel-waiting">Rakip bekleniyor</h2><p>Oda kodunu arkadaşınla paylaş. Rakibin katıldığında karşılaşma başlar.</p>'; return;
    }
    el('duel-question-content').innerHTML = `<h2 data-testid="duel-question">${escapeHtml(round.questionText)}</h2><div id="duel-answers" class="answers"></div>
      ${round.locked && round.correctAnswer ? `<p>Doğru cevap: ${escapeHtml(round.correctAnswer)}</p>` : ''}`;
    for (const [index, option] of round.options.entries()) {
      const button = document.createElement('button'); button.dataset.testid = 'duel-answer';
      button.disabled = !snapshot.connected || round.locked || active.answeredRound === round.roundNumber;
      const letter = document.createElement('span'); letter.className = 'answer-letter'; letter.textContent = String.fromCharCode(65 + index);
      const text = document.createElement('span'); text.textContent = option;
      button.append(letter, text); button.onclick = () => { void run(async () => submitDuelAnswer(option), { retryable: false }); };
      el('duel-answers').append(button);
    }
  };
  scope.add(subscribeRoom(render));
  scope.interval(() => {
    const state = roomSnapshot().state as DuelState | null;
    if (!state?.currentRound || state.finished) return;
    const seconds = Math.max(0, Math.ceil((Date.parse(state.currentRound.deadlineAt) - Date.now()) / 1000));
    el('duel-round-info').textContent = 'Tur ' + state.currentRound.roundNumber + ' · ' + seconds + ' sn';
  }, 250);
  el('duel-leave').onclick = () => { void run(async () => { await leaveRoom(); navigate('/duel'); }, { retryable: false }); };
  render();
}
