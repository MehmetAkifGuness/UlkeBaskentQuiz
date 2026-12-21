import type { Country } from '../../core/types.ts';
import { heading, el, options, escapeHtml } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';
import { catalog, continents, inContinent } from '../countries/catalog.ts';
import { WorldMap } from '../countries/map.ts';
import { LocalConquest } from './local-state.ts';
import type { Difficulty } from './local-state.ts';
import { feedback } from '../../core/feedback.ts';

export async function localConquestView(root: HTMLElement, _params: URLSearchParams, scope: Scope, bot: boolean) {
  const countries = await catalog();
  if (!scope.active) return;
  root.innerHTML = `<section id="local-conquest-page">${heading(bot ? 'Bot ile Dünya Fethi' : 'Dünya Fethi Pratik', 'Hedef ülkeyi dünya haritasında bul.')}
    <form id="local-setup" class="inline-form"><div><label for="local-continent">Kıta</label><select id="local-continent" data-testid="local-continent">${options(continents)}</select></div>
      ${bot ? '<div><label for="local-difficulty">Zorluk</label><select id="local-difficulty"><option value="EASY">Kolay</option><option value="MEDIUM" selected>Orta</option><option value="HARD">Zor</option></select></div>' : ''}
      <button class="primary" type="submit" data-testid="local-start">Başla</button><button id="local-stop" class="quiet" type="button">Bitir</button></form>
    <div class="conquest-status"><h2 id="local-target" data-testid="local-target">Bir kıta seçip başla.</h2><p id="local-score" data-testid="local-score"></p></div>
    <div class="map-toolbar"><button id="local-zoom-in" aria-label="Yakınlaştır">+</button><button id="local-zoom-out" aria-label="Uzaklaştır">−</button></div>
    <div class="map-surface" id="local-map"></div><p id="local-feedback" role="status" data-testid="local-feedback"></p>
    <details class="map-selection"><summary>Ülke listesinden seç</summary><div id="local-country-list" class="country-list"></div></details></section>`;
  let engine = new LocalConquest(countries, bot, 'MEDIUM');
  let generation = 0;
  let transitionRound = -1;
  const choose = (country: Country) => {
    const outcome = engine.answer(country);
    if (outcome !== 'blocked') feedback(outcome === 'correct');
    update(); scheduleTransition();
  };
  const map = new WorldMap(el('local-map'), countries, scope, choose);
  const update = () => {
    el('local-target').textContent = engine.active && engine.target ? 'Hedef: ' + engine.target.countryName : engine.message || 'Bir kıta seçip başla.';
    el('local-score').textContent = 'Sen: ' + engine.humanScore + (bot ? ' · Bot: ' + engine.botScore : '') + ' · Can: ' + engine.humanLives +
      ' · Fetih: ' + Object.keys(engine.conquered).length + ' / ' + engine.countries.length;
    el('local-feedback').textContent = engine.message;
    map.paint(engine.conquered);
    for (const button of root.querySelectorAll<HTMLButtonElement>('[data-country-select]')) button.disabled = !engine.active || engine.locked || engine.humanLives <= 0;
  };
  const scheduleBot = (own: number, round: number, retry = false) => {
    if (!bot || !engine.active || engine.locked || engine.botLives <= 0) return;
    scope.timeout(() => {
      if (own !== generation || round !== engine.round || !engine.active || engine.locked) return;
      engine.botAnswer(); update();
      if (engine.locked) scheduleTransition(); else scheduleBot(own, round, true);
    }, engine.botDelay(retry));
  };
  const scheduleTransition = () => {
    if (!engine.active || !engine.locked || transitionRound === engine.round) return;
    transitionRound = engine.round;
    const own = generation; const round = engine.round;
    scope.timeout(() => {
      if (own !== generation || engine.round !== round || !engine.active) return;
      engine.next(); update(); scheduleBot(own, engine.round);
    }, 900);
  };
  el<HTMLFormElement>('local-setup').onsubmit = event => {
    event.preventDefault(); generation++; transitionRound = -1;
    const filter = el<HTMLSelectElement>('local-continent').value;
    const difficulty = bot ? el<HTMLSelectElement>('local-difficulty').value as Difficulty : 'MEDIUM';
    engine.stop(); engine = new LocalConquest(countries.filter(country => inContinent(country, filter)), bot, difficulty);
    engine.start();
    el('local-country-list').innerHTML = engine.countries.map(country => `<button type="button" data-country-select="${country.alpha2}" data-testid="local-country">${escapeHtml(country.countryName)}</button>`).join('');
    for (const button of root.querySelectorAll<HTMLButtonElement>('[data-country-select]')) button.onclick = () => {
      const country = countries.find(item => item.alpha2 === button.dataset.countrySelect);
      if (country) choose(country);
    };
    update(); scheduleBot(generation, engine.round);
  };
  el('local-stop').onclick = () => { engine.stop(); generation++; engine.message = 'Oturum tamamlandı.'; update(); };
  el('local-zoom-in').onclick = () => map.zoom(1.3);
  el('local-zoom-out').onclick = () => map.zoom(1 / 1.3);
  scope.add(() => { engine.stop(); generation++; });
  update();
}
