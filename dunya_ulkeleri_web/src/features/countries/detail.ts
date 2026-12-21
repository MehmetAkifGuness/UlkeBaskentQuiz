import { heading, el, escapeHtml, run } from '../../core/dom.ts';
import { catalog, findCountry, flagUrl } from './catalog.ts';
import { navigate } from '../../app/router.ts';
import { WorldMap } from './map.ts';
import type { Scope } from '../../core/scope.ts';

export async function countryDetailView(root: HTMLElement, params: URLSearchParams, scope: Scope) {
  const countries = await catalog();
  if (!scope.active) return;
  const country = findCountry(countries, params.get('iso') || '');
  if (!country) throw new Error('Ülke bulunamadı.');
  root.innerHTML = `<section id="country-page"><a href="#/dictionary">← Ülke Sözlüğü</a>
    ${heading(country.countryName)}<div class="country-detail-grid">
      <section class="panel"><img class="detail-flag" src="${flagUrl(country)}" alt="${escapeHtml(country.countryName)} bayrağı">
        <dl><dt>Başkent</dt><dd>${escapeHtml(country.capitalName)}</dd><dt>Kıta</dt><dd>${escapeHtml(country.continent)}</dd>
        <dt>Konum</dt><dd>${country.latitude.toFixed(2)}°, ${country.longitude.toFixed(2)}°</dd></dl><button id="copy-country" class="secondary">Ülke Bilgisini Kopyala</button></section>
      <section class="panel"><div id="country-map"></div><a href="#/map">Dünya Haritasını Aç →</a></section></div></section>`;
  const map = new WorldMap(el('country-map'), countries, scope, selected => navigate('/country?iso=' + selected.alpha2));
  map.highlight(country.alpha2);
  el('copy-country').onclick = () => { void run(async () => {
    if (!navigator.clipboard) throw new Error('Kopyalama için HTTPS bağlantısı gerekir.');
    await navigator.clipboard.writeText(country.countryName + ' - Başkent: ' + country.capitalName + ', Kıta: ' + country.continent);
  }, { successMessage: 'Kopyalandı.', retryable: false }); };
}
