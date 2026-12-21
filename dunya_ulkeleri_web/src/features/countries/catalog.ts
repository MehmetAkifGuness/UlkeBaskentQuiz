import type { Country } from '../../core/types.ts';
let pending: Promise<Country[]> | null = null;
export function catalog(): Promise<Country[]> {
  pending ??= Promise.all([
    fetch(import.meta.env.BASE_URL + 'assets/countries/country_catalog.json').then(async response => {
      if (!response.ok) throw new Error('Ülke kataloğu yüklenemedi.');
      return await response.json() as Country[];
    }),
    fetch(import.meta.env.BASE_URL + 'assets/countries/iso-codes.json').then(async response => {
      if (!response.ok) throw new Error('ISO kodları yüklenemedi.');
      return await response.json() as string[][];
    }),
  ]).then(([countries, codes]) => countries.map(country => ({
    ...country, alpha3: codes.find(row => row[0] === country.alpha2)?.[1],
  })))
    .catch(error => { pending = null; throw error; });
  return pending;
}
export function findCountry(countries: Country[], name: string) {
  const normalized = name.toLocaleLowerCase('tr');
  return countries.find(country => country.countryName.toLocaleLowerCase('tr') === normalized || (country.alpha2.toLowerCase() === name.toLowerCase() || country.alpha3?.toLowerCase() === name.toLowerCase()));
}
export function flagUrl(country: Country) { return import.meta.env.BASE_URL + 'assets/flags/' + country.alpha2.toLowerCase() + '.svg'; }
export const continents: Record<string, string> = {
  ALL: 'Dünya', Europe: 'Avrupa', Asia: 'Asya', Africa: 'Afrika',
  'North America': 'Kuzey Amerika', 'South America': 'Güney Amerika', Oceania: 'Okyanusya',
};
export function inContinent(country: Country, filter: string) {
  if (filter === 'ALL' || filter === 'Dünya') return true;
  const names: Record<string, string> = { Europe: 'Avrupa', Asia: 'Asya', Africa: 'Afrika', 'North America': 'Kuzey Amerika', 'South America': 'Güney Amerika', Oceania: 'Okyanusya' };
  return country.continent === (names[filter] || filter);
}
