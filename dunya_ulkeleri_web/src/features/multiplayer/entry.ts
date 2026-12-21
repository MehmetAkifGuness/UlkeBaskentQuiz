import { heading, options, el, inputValue, run } from '../../core/dom.ts';
import { categories } from '../../core/types.ts';
import { continents } from '../countries/catalog.ts';
import { createRoom, joinRoom } from './store.ts';
import { readMatch } from './active-match.ts';
import { navigate } from '../../app/router.ts';
import type { MatchKind } from './types.ts';

export function onlineEntry(root: HTMLElement, _params: URLSearchParams, kind: MatchKind) {
  const duel = kind === 'duel';
  const saved = readMatch();
  root.innerHTML = `<section id="${kind}-entry-page">${heading(duel ? 'Düello' : 'Çevrim İçi Dünya Fethi', duel ? 'Aynı sorular, iki kaşif. Doğru cevabı önce sen bul.' : 'Haritadaki ülkeler için arkadaşlarınla yarış.')}
    ${saved ? '<a class="resume-banner" href="#/' + (saved.game === 'duel' ? 'duel/game' : 'conquest/lobby') + '">Devam eden maçına dön →</a>' : ''}
    <div class="room-entry-grid"><section class="panel"><h2>Oda oluştur</h2><form id="create-room-form">
      <label for="room-region">Bölge</label><select id="room-region" data-testid="room-region">${options(duel ? categories : continents)}</select>
      ${duel ? `<label for="duel-mode">Soru modu</label><select id="duel-mode">${options({ MIXED: 'Karışık', COUNTRY_TO_CAPITAL: 'Ülke → Başkent', CAPITAL_TO_COUNTRY: 'Başkent → Ülke' })}</select>` : ''}
      <div class="actions"><button type="submit" class="primary" data-testid="create-room">Oda Oluştur</button>
        <button type="button" id="quick-match" class="secondary" data-testid="quick-match">Hızlı Eşleş</button></div>
    </form></section><section class="panel"><h2>Odaya katıl</h2><form id="join-room-form">
      <label for="room-code">Oda kodu</label><input id="room-code" data-testid="room-code" autocomplete="off" required maxlength="16">
      <button class="primary" type="submit" data-testid="join-room">Katıl</button>
    </form></section></div>
    ${duel ? '<section class="panel"><h2>Bot ile düello</h2><label for="duel-difficulty">Zorluk</label><select id="duel-difficulty"><option value="EASY">Kolay</option><option value="MEDIUM" selected>Orta</option><option value="HARD">Zor</option></select><button id="duel-bot" class="secondary" data-testid="duel-bot">Botla Başla</button></section>' : ''}
    <a href="#/history">Maç Geçmişim →</a></section>`;
  const target = () => navigate(duel ? '/duel/game' : '/conquest/lobby');
  const body = () => duel ? { category: el<HTMLSelectElement>('room-region').value, mode: el<HTMLSelectElement>('duel-mode').value, vsBot: false } :
    { continentFilter: el<HTMLSelectElement>('room-region').value, colorHex: '' };
  el<HTMLFormElement>('create-room-form').onsubmit = event => {
    event.preventDefault(); void run(async () => { await createRoom(kind, 'sessions', body()); target(); }, { retryable: false });
  };
  el('quick-match').onclick = () => { void run(async () => { await createRoom(kind, 'quick-match', body()); target(); }, { retryable: false }); };
  el<HTMLFormElement>('join-room-form').onsubmit = event => {
    event.preventDefault(); const code = inputValue('room-code');
    void run(async () => { await joinRoom(kind, code); target(); }, { retryable: false });
  };
  if (duel) el('duel-bot').onclick = () => { void run(async () => {
    await createRoom('duel', 'sessions', { ...body(), vsBot: true, botDifficulty: el<HTMLSelectElement>('duel-difficulty').value }); target();
  }, { retryable: false }); };
}
