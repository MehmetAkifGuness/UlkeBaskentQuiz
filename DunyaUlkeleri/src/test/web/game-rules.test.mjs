import { test } from 'node:test';
import assert from 'node:assert/strict';
import { LocalConquest, botRules } from '../../../../dunya_ulkeleri_web/src/features/conquest/local-state.ts';
import { quizResult } from '../../../../dunya_ulkeleri_web/src/features/quiz/result.ts';
import { inContinent } from '../../../../dunya_ulkeleri_web/src/features/countries/catalog.ts';
import { readFile } from 'node:fs/promises';

const countries = [
  { countryName: 'Türkiye', capitalName: 'Ankara', continent: 'Asya', alpha2: 'TR', latitude: 39, longitude: 35 },
  { countryName: 'Almanya', capitalName: 'Berlin', continent: 'Avrupa', alpha2: 'DE', latitude: 51, longitude: 10 },
];
const completed = { finished: true, remainingQuestions: 0, totalQuestions: 10, remainingLives: 0, message: 'Genel sunucu mesajı' };

test('daily completion is determined by state even when lives are zero', () => {
  assert.equal(quizResult(completed, 'MIXED', 'DailyChallenge').victory, true);
});
test('ordinary exhausted lives are not victory regardless of message', () => {
  assert.equal(quizResult({ ...completed, message: 'Tebrikler' }, 'MIXED', 'Dünya').victory, false);
});
test('endless result stays separate from finite victory', () => {
  assert.deepEqual(quizResult({ ...completed, remainingLives: 1 }, 'ENDLESS', 'Dünya'), { victory: false, title: 'Harika bir turdu!' });
});
test('practice correct answer claims once and rejects a duplicate tap', () => {
  const game = new LocalConquest(countries, false, 'EASY', () => 0);
  game.start();
  assert.equal(game.answer(countries[0]), 'correct');
  assert.equal(game.humanScore, 1);
  assert.equal(game.answer(countries[0]), 'blocked');
  assert.equal(game.humanScore, 1);
  game.next();
  assert.equal(game.target.alpha2, 'DE');
});
test('practice consumes lives and resets them for the next target', () => {
  const game = new LocalConquest(countries, false, 'EASY', () => 0);
  game.start();
  for (let i = 0; i < 3; i++) assert.equal(game.answer(countries[1]), 'wrong');
  assert.equal(game.humanLives, 0);
  assert.equal(game.locked, true);
  assert.equal(Object.keys(game.conquered).length, 0);
  game.next();
  assert.equal(game.humanLives, 3);
});
test('bot difficulty uses the original local conquest probabilities and delays', () => {
  assert.deepEqual([botRules.EASY.chance, botRules.MEDIUM.chance, botRules.HARD.chance], [.30, .55, .75]);
  assert.equal(new LocalConquest(countries, true, 'HARD', () => 0).botDelay(), 1000);
  assert.equal(new LocalConquest(countries, true, 'EASY', () => 0).botDelay(true), 5200);
});
test('a correct bot answer claims its country and finishes the round', () => {
  const game = new LocalConquest(countries, true, 'MEDIUM', () => 0);
  game.start(); game.botAnswer();
  assert.equal(game.botScore, 1);
  assert.equal(game.conquered.TR, '#d99562');
  assert.equal(game.answer(countries[0]), 'blocked');
});
test('two exhausted players skip without creating a conquest claim', () => {
  const game = new LocalConquest(countries, true, 'EASY', () => .99);
  game.start();
  const wrong = countries.find(country => country.alpha2 !== game.target.alpha2);
  for (let i = 0; i < 3; i++) { game.answer(wrong); game.botAnswer(); }
  assert.equal(game.humanLives, 0);
  assert.equal(game.botLives, 0);
  assert.equal(game.locked, true);
  assert.equal(Object.keys(game.conquered).length, 0);
});
test('stopped local game ignores late bot actions', () => {
  const game = new LocalConquest(countries, true, 'HARD', () => 0);
  game.start(); game.stop(); game.botAnswer();
  assert.equal(game.botScore, 0);
});
test('shared catalog contains 195 countries and 14 playable Oceania countries', async () => {
  const rows = JSON.parse(await readFile(new URL('../../../../dunya_ulkeleri_web/public/assets/countries/country_catalog.json', import.meta.url), 'utf8'));
  assert.equal(rows.length, 195);
  assert.equal(rows.filter(country => inContinent(country, 'Oceania')).length, 14);
});
