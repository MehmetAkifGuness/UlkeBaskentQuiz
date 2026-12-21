import { apiRequest } from '../../core/api.ts';
import type { Profile } from '../../core/types.ts';
import { categories, modes } from '../../core/types.ts';
import { heading, options, el } from '../../core/dom.ts';
import { navigate } from '../../app/router.ts';
import { startQuiz, resumeQuiz } from './store.ts';
import type { Scope } from '../../core/scope.ts';

export async function gameCenter(root: HTMLElement, params: URLSearchParams, scope: Scope) {
  const profile = await apiRequest<Profile>('/user/profile');
  if (!scope.active) return;
  root.innerHTML = `<section id="game-page">${heading('Oyunlar', 'Kısa bir bilgi turu, harita pratiği veya canlı bir karşılaşma.')}
    <div class="game-center-grid">
      <section class="panel"><h2>Serbest oyun</h2><form id="game-form" class="game-setup">
        <label for="category">Bölge</label><select id="category" data-testid="category">${options(categories)}</select>
        <label for="mode">Soru modu</label><select id="mode" data-testid="mode">${options(Object.fromEntries(Object.entries(modes).filter(([key]) => key !== 'ENDLESS')))}</select>
        <button type="submit" class="primary" data-testid="start">Oyunu Başlat</button></form>
        <button id="resume" data-testid="resume" class="quiet">Kaldığım Yerden Devam Et</button></section>
      <section class="game-modes">
        <button id="daily-start" data-testid="daily-start" class="mode-action" ${profile.hasPlayedDaily ? 'disabled' : ''}>
          <strong>Günün Görevi</strong><span>${profile.hasPlayedDaily ? 'Bugünün görevini tamamladın.' : 'Herkes için aynı 10 soru. Günde bir kez.'}</span></button>
        <button id="endless-start" data-testid="endless-start" class="mode-action"><strong>Sonsuz</strong><span>Bir can. Ne kadar ilerleyebilirsin?</span></button>
        <a href="#/duel" class="mode-action" data-testid="open-duel"><strong>Düello</strong><span>Arkadaşınla veya botla aynı sorularda yarış.</span></a>
      </section>
    </div>
    <section class="mode-section"><h2>Dünya Fethi</h2><div class="mode-links">
      <a href="#/conquest/practice" data-testid="open-practice"><div><h3>Pratik</h3><p>Haritada hedef ülkeyi bul.</p></div><span>→</span></a>
      <a href="#/conquest/bot" data-testid="open-bot"><div><h3>Bot ile</h3><p>Üç zorlukta coğrafya yarışı.</p></div><span>→</span></a>
      <a href="#/conquest/online" data-testid="open-online"><div><h3>Çevrim içi</h3><p>Oda kur veya arkadaşına katıl.</p></div><span>→</span></a>
    </div></section></section>`;
  const begin = (category: string, mode: string) => { void startQuiz(category, mode); navigate('/quiz'); };
  el<HTMLFormElement>('game-form').onsubmit = event => { event.preventDefault(); begin(el<HTMLSelectElement>('category').value, el<HTMLSelectElement>('mode').value); };
  el('resume').onclick = () => { void resumeQuiz().catch(() => {}); navigate('/quiz'); };
  el('daily-start').onclick = () => begin('DailyChallenge', 'MIXED');
  el('endless-start').onclick = () => begin(el<HTMLSelectElement>('category').value, 'ENDLESS');
  if (params.has('daily')) el('daily-start').focus();
}
