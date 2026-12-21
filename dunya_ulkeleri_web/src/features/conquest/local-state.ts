import type { Country } from '../../core/types.ts';

export type Difficulty = 'EASY' | 'MEDIUM' | 'HARD';
export const botRules = {
  EASY: { chance: 0.30, first: [4200, 6200], retry: [5200, 8200] },
  MEDIUM: { chance: 0.55, first: [2400, 3900], retry: [2700, 4300] },
  HARD: { chance: 0.75, first: [1000, 2100], retry: [900, 1700] },
} as const;

export class LocalConquest {
  countries: Country[];
  bot: boolean;
  difficulty: Difficulty;
  target: Country | null = null;
  active = false;
  locked = false;
  round = 0;
  humanScore = 0;
  botScore = 0;
  humanLives = 3;
  botLives = 3;
  correct = 0;
  wrong = 0;
  streak = 0;
  message = '';
  conquered: Record<string, string> = {};
  private random: () => number;

  constructor(countries: Country[], bot: boolean, difficulty: Difficulty, random = Math.random) {
    this.countries = countries; this.bot = bot; this.difficulty = difficulty; this.random = random;
  }
  start() {
    this.humanScore = 0; this.botScore = 0; this.correct = 0; this.wrong = 0; this.streak = 0;
    this.conquered = {}; this.active = true; this.message = '';
    this.next();
  }
  stop() { this.active = false; this.locked = true; this.round++; }
  next() {
    if (!this.active) return;
    const remaining = this.countries.filter(country => !this.conquered[country.alpha2]);
    if (!remaining.length) { this.active = false; this.target = null; this.message = 'Tüm ülkeler fethedildi. Maç tamamlandı.'; return; }
    this.round++; this.locked = false; this.humanLives = 3; this.botLives = 3;
    this.target = remaining[Math.min(remaining.length - 1, Math.floor(this.random() * remaining.length))];
  }
  answer(country: Country): 'correct' | 'wrong' | 'blocked' {
    if (!this.active || this.locked || !this.target || this.humanLives <= 0) return 'blocked';
    if (!this.countries.some(item => item.alpha2 === country.alpha2)) { this.message = 'Bu ülke seçili kıtanın dışında.'; return 'blocked'; }
    if (this.conquered[country.alpha2]) { this.message = 'Bu ülke zaten fethedildi.'; return 'blocked'; }
    if (country.alpha2 === this.target.alpha2) {
      this.humanScore++; this.correct++; this.streak++; this.locked = true;
      this.conquered[country.alpha2] = '#38bdf8';
      this.message = 'Doğru! ' + country.countryName + ' fethedildi.';
      return 'correct';
    }
    this.humanLives--; this.wrong++; this.streak = 0;
    this.message = 'Yanlış ülke. ' + this.humanLives + ' canın kaldı.';
    if (this.humanLives === 0 && (!this.bot || this.botLives === 0)) { this.locked = true; this.message = 'Canlar bitti. Sonraki ülkeye geçiliyor.'; }
    return 'wrong';
  }
  botAnswer() {
    if (!this.active || !this.bot || this.locked || !this.target || this.botLives <= 0) return;
    if (this.random() <= botRules[this.difficulty].chance) {
      this.conquered[this.target.alpha2] = '#d99562';
      this.botScore++; this.locked = true; this.message = 'Bot daha hızlı bildi: ' + this.target.countryName;
    } else {
      this.botLives--;
      this.message = this.botLives ? 'Bot yanlış cevap verdi. Sıra sende.' : 'Botun bu turdaki canları bitti.';
      if (this.botLives === 0 && this.humanLives === 0) { this.locked = true; this.message = 'İki tarafın da canı bitti. Sonraki ülkeye geçiliyor.'; }
    }
  }
  botDelay(retry = false) {
    const range = botRules[this.difficulty][retry ? 'retry' : 'first'];
    return range[0] + Math.floor(this.random() * (range[1] - range[0] + 1));
  }
}
