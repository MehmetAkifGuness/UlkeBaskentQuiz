import { apiRequest } from '../../core/api.ts';
import type { Question } from '../../core/types.ts';
import { categories } from '../../core/types.ts';
import { heading, el, escapeHtml, options, field } from '../../core/dom.ts';
import { catalog, findCountry, flagUrl } from './catalog.ts';
import type { Scope } from '../../core/scope.ts';

export async function dictionaryView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const [data, countries] = await Promise.all([apiRequest<Question[]>('/game/dictionary'), catalog()]);
  if (!scope.active) return;
  root.innerHTML = `<section id="dictionary-page">${heading('Ülke Sözlüğü', '195 ülke, başkentleri ve kıtaları.')}
    <div class="filter-row">${field('search', 'Ülke, başkent veya kıta ara', 'search')}
      <div><label for="continent">Kıta</label><select id="continent">${options(categories)}</select></div></div>
    <p id="country-count" data-testid="country-count"></p><div id="countries" class="country-list" data-testid="countries"></div>
    <article id="country-detail" hidden data-testid="country-detail" tabindex="-1"></article></section>`;
  const render = () => {
    const query = el<HTMLInputElement>('search').value.trim().toLocaleLowerCase('tr');
    const continent = el<HTMLSelectElement>('continent').value;
    const filtered = data.filter(item => (continent === 'Dünya' || item.continent === continent) &&
      [item.countryName, item.capitalName, item.continent].some(value => value.toLocaleLowerCase('tr').includes(query)));
    el('country-count').textContent = filtered.length ? filtered.length + ' ülke' : 'Aramana uygun ülke bulunamadı.';
    el('countries').replaceChildren();
    for (const item of filtered) {
      const country = findCountry(countries, item.countryName);
      const button = document.createElement('button'); button.dataset.testid = 'country'; button.className = 'country-button';
      button.innerHTML = `${country ? `<img src="${flagUrl(country)}" alt="" loading="lazy">` : ''}<span><strong>${escapeHtml(item.countryName)}</strong><small>${escapeHtml(item.capitalName)} · ${escapeHtml(item.continent)}</small></span><span>→</span>`;
      button.onclick = () => {
        el('country-detail').hidden = false;
        el('country-detail').innerHTML = `<h2>${escapeHtml(item.countryName)}</h2><p>Başkent: ${escapeHtml(item.capitalName)}</p><p>Kıta: ${escapeHtml(item.continent)}</p>${country ? `<a class="button secondary" href="#/country?iso=${country.alpha2}">Ülkeyi Keşfet →</a>` : ''}`;
        el('country-detail').focus();
      };
      el('countries').append(button);
    }
  };
  el('search').oninput = render;
  el('continent').onchange = render;
  render();
}
