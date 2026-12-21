import type { Country } from '../../core/types.ts';
import { categories } from '../../core/types.ts';
import { heading, el, options, field } from '../../core/dom.ts';
import { catalog, inContinent } from './catalog.ts';
import { navigate } from '../../app/router.ts';
import { WorldMap } from './map.ts';
import type { Scope } from '../../core/scope.ts';

export async function worldMapView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const countries = await catalog();
  if (!scope.active) return;
  root.innerHTML = `<section id="map-page">${heading('Dünya Haritası', 'Ülkeleri seçerek keşfet. Yakınlaştırmak için kaydır, gezinmek için sürükle.')}
    <div class="map-toolbar"><button id="zoom-in" aria-label="Yakınlaştır">+</button><button id="zoom-out" aria-label="Uzaklaştır">−</button></div>
    <div id="map-canvas" class="map-surface"></div>
    <div class="filter-row">${field('map-search', 'Ülke ara', 'search')}<div><label for="map-continent">Kıta</label><select id="map-continent">${options(categories)}</select></div></div>
    <div id="map-countries" class="country-list"></div></section>`;
  const select = (country: Country) => navigate('/country?iso=' + country.alpha2);
  const map = new WorldMap(el('map-canvas'), countries, scope, select);
  el('zoom-in').onclick = () => map.zoom(1.3);
  el('zoom-out').onclick = () => map.zoom(1 / 1.3);
  const render = () => {
    const query = el<HTMLInputElement>('map-search').value.toLocaleLowerCase('tr');
    const region = el<HTMLSelectElement>('map-continent').value;
    el('map-countries').replaceChildren();
    for (const country of countries.filter(item => inContinent(item, region) && item.countryName.toLocaleLowerCase('tr').includes(query))) {
      const button = document.createElement('button'); button.textContent = country.countryName;
      button.dataset.testid = 'map-country'; button.onclick = () => select(country); el('map-countries').append(button);
    }
  };
  el('map-search').oninput = render; el('map-continent').onchange = render; render();
}
