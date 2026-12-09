import { apiRequest, setToken, clearToken } from './api.js';

const el = (id) => document.getElementById(id);
let countries = [];
let game = null;
let questionStarted = 0;
let busy = false;
let retry = null;
let uncertainGame = null;
const questionKey = (value) => JSON.stringify(value && [value.sessionId, value.countryName,
  value.questionText, value.currentScore, value.remainingLives, value.remainingQuestions]);

function notice(message, error = false) {
  el('notice').textContent = message;
  el('notice').dataset.error = String(error);
}

async function run(action, { retryable = true } = {}) {
  if (busy) return;
  busy = true;
  el('login-controls').disabled = true;
  el('session-controls').disabled = true;
  el('retry').hidden = true;
  notice('Yükleniyor…');
  try {
    await action();
    retry = null;
    notice('');
  } catch (error) {
    notice(error.message, true);
    retry = retryable ? action : null;
    el('retry').hidden = !retryable;
  } finally {
    busy = false;
    el('login-controls').disabled = false;
    el('session-controls').disabled = false;
  }
}

function loggedOut() {
  clearToken();
  countries = [];
  game = null;
  uncertainGame = null;
  el('session-controls').hidden = true;
  el('login-panel').hidden = false;
  el('countries').replaceChildren();
  el('profile').replaceChildren();
  el('answers').replaceChildren();
  el('quiz').hidden = true;
  el('country-detail').hidden = true;
  el('password').value = '';
}

window.addEventListener('session-expired', loggedOut);

function page(name) {
  for (const id of ['dictionary', 'game', 'profile']) el(`${id}-page`).hidden = id !== name;
  for (const button of document.querySelectorAll('[data-page]')) {
    if (button.dataset.page === name) button.setAttribute('aria-current', 'page');
    else button.removeAttribute('aria-current');
  }
}

function renderCountries() {
  const query = el('search').value.trim().toLocaleLowerCase('tr');
  const filtered = countries.filter((country) =>
    [country.countryName, country.capitalName, country.continent]
      .some((value) => String(value || '').toLocaleLowerCase('tr').includes(query)));
  el('country-count').textContent = filtered.length ? `${filtered.length} ülke` : 'Aramana uygun ülke bulunamadı.';
  el('countries').replaceChildren();
  for (const country of filtered) {
    const button = document.createElement('button');
    button.type = 'button';
    button.dataset.testid = 'country';
    const title = document.createElement('strong');
    title.textContent = country.countryName;
    const subtitle = document.createElement('small');
    subtitle.textContent = `${country.capitalName} · ${country.continent}`;
    button.append(title, subtitle);
    button.addEventListener('click', () => {
      el('country-title').textContent = country.countryName;
      el('country-capital').textContent = `Başkent: ${country.capitalName}`;
      el('country-continent').textContent = `Kıta: ${country.continent}`;
      el('country-detail').hidden = false;
      el('country-detail').focus();
    });
    el('countries').append(button);
  }
}

async function dictionary() {
  countries = await apiRequest('/game/dictionary');
  if (!Array.isArray(countries)) throw new Error('Ülke listesi alınamadı.');
  page('dictionary');
  el('country-detail').hidden = true;
  renderCountries();
}

function renderGame(result) {
  const waitingForCommit = uncertainGame !== null && uncertainGame === questionKey(result);
  if (!waitingForCommit) uncertainGame = null;
  game = result;
  questionStarted = performance.now();
  el('quiz').hidden = false;
  el('game-stats').textContent = `Skor: ${result.currentScore} · Can: ${result.remainingLives}`;
  el('question').textContent = result.finished ? 'Oyun tamamlandı' : result.questionText;
  el('answer-feedback').textContent = result.lastAnswerCorrect === true ? 'Doğru cevap!' :
    result.lastAnswerCorrect === false ? `Yanlış cevap. Doğru cevap: ${result.lastCorrectAnswer || '—'}` : '';
  el('answers').replaceChildren();
  if (waitingForCommit) {
    el('question').textContent = 'Güncel soru henüz doğrulanamadı. Kaldığım Yerden Devam Et ile yeniden kontrol et.';
    return;
  }
  if (!result.finished && (result.questionText || '').toLocaleLowerCase('tr').includes('bayrak')) {
    el('question').textContent = 'Bu bayrak oyununa mobil uygulamadan devam edebilirsin.';
    return;
  }
  if (!result.finished) {
    for (const option of result.options || []) {
      const button = document.createElement('button');
      button.type = 'button';
      button.textContent = option;
      button.dataset.testid = 'answer';
      button.addEventListener('click', () => {
        const sessionId = game.sessionId;
        const timeTaken = Math.max(0.1, (performance.now() - questionStarted) / 1000);
        run(async () => {
          uncertainGame = questionKey(game);
          el('answers').replaceChildren();
          try {
            renderGame(await apiRequest('/game/submit', {
              method: 'POST', body: { sessionId, capitalGuess: option, timeTaken },
            }));
          } catch (error) {
            if ([400, 403, 404, 422].includes(error.status)) {
              uncertainGame = null;
              renderGame(game);
            }
            throw error;
          }
        }, { retryable: false });
      });
      el('answers').append(button);
    }
  }
}

async function profile() {
  const data = await apiRequest('/user/profile');
  const values = [['Kullanıcı adı', data.username], ['Lig', data.league],
    ['Kupa', data.trophies], ['Oynanan oyun', data.totalGamesPlayed],
    ['Toplam ustalık', data.totalMasteryPoints]];
  el('profile').replaceChildren();
  for (const [label, value] of values) {
    const dt = document.createElement('dt');
    const dd = document.createElement('dd');
    dt.textContent = label;
    dd.textContent = value ?? '—';
    el('profile').append(dt, dd);
  }
  page('profile');
}

el('login-form').addEventListener('submit', (event) => {
  event.preventDefault();
  // Do not retain a password in a retry closure.
  const password = el('password').value;
  const username = el('username').value.trim();
  el('password').value = '';
  run(async () => {
    const auth = await apiRequest('/auth/login', { method: 'POST', body: { username, password } });
    if (!auth?.token) throw new Error(auth?.message || 'Giriş tamamlanamadı.');
    setToken(auth.token);
    el('login-panel').hidden = true;
    el('session-controls').hidden = false;
    await dictionary();
  }, { retryable: false });
});
for (const button of document.querySelectorAll('[data-page]')) {
  button.addEventListener('click', () => {
    const name = button.dataset.page;
    if (name === 'dictionary') run(dictionary);
    else if (name === 'profile') run(profile);
    else page('game');
  });
}
el('search').addEventListener('input', renderCountries);
el('game-form').addEventListener('submit', (event) => {
  event.preventDefault();
  run(async () => {
    const params = new URLSearchParams({ category: el('category').value, mode: el('mode').value });
    uncertainGame = questionKey(game);
    el('answers').replaceChildren();
    renderGame(await apiRequest(`/game/start?${params}`, { method: 'POST' }));
  }, { retryable: false });
});
el('resume').addEventListener('click', () => run(async () => {
  const result = await apiRequest('/game/resume');
  if (result) renderGame(result);
  else {
    uncertainGame = null;
    el('quiz').hidden = false;
    el('question').textContent = 'Devam eden bir oyunun yok.';
    el('game-stats').textContent = '';
    el('answer-feedback').textContent = '';
    el('answers').replaceChildren();
  }
}));
el('logout').addEventListener('click', () => run(async () => {
  try { await apiRequest('/auth/logout', { method: 'POST' }); }
  finally { loggedOut(); }
}));
el('retry').addEventListener('click', () => { if (retry) run(retry); });
