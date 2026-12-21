import { heading, escapeHtml, notice, el, run } from '../../core/dom.ts';
import { quizState, subscribeQuiz, answerQuiz, resumeQuiz } from './store.ts';
import { catalog, findCountry, flagUrl } from '../countries/catalog.ts';
import { quizResult } from './result.ts';
import type { Scope } from '../../core/scope.ts';

export async function quizView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const countries = await catalog();
  if (!scope.active) return;
  root.innerHTML = `<section id="game-page">${heading('Bilgini sına')}
    <div class="quiz-toolbar"><a href="#/games" class="quiet">← Oyunlar</a>
      <button id="resume" data-testid="resume" class="secondary">Kaldığım Yerden Devam Et</button></div>
    <article id="quiz" class="quiz-card" data-testid="quiz"><div id="question-content"></div></article></section>`;
  const render = () => {
    if (!scope.active) return;
    const state = quizState();
    const game = state.game;
    const country = game ? findCountry(countries, game.countryName || '') : null;
    const flag = game && (game.questionText || '').toLocaleLowerCase('tr').includes('bayrak');
    const finished = game?.finished;
    const title = !game ? (state.busy ? 'Oyun hazırlanıyor…' : 'Bir oyun seçerek başla.') :
      finished ? quizResult(game, state.mode, state.category).title : game.questionText;
    el('question-content').innerHTML = `
      <div class="quiz-progress"><p id="game-stats" data-testid="game-stats">${game ? `Skor: ${game.currentScore} · Can: ${game.remainingLives}` : ''}</p>
        ${game?.totalQuestions ? `<span>${game.totalQuestions - (game.remainingQuestions ?? 0)} / ${game.totalQuestions}</span>` : ''}</div>
      <h2 id="question" data-testid="question">${escapeHtml(title)}</h2>
      ${flag && country && !finished ? `<img class="question-flag" data-testid="question-flag" src="${flagUrl(country)}" alt="Soru bayrağı">` : ''}
      <div id="answers" class="answers" data-testid="answers"></div>
      <p id="answer-feedback" data-correct="${game?.lastAnswerCorrect}" class="answer-feedback" data-testid="answer-feedback" role="status">${game?.lastAnswerCorrect === true ? 'Doğru cevap!' :
        game?.lastAnswerCorrect === false ? 'Yanlış cevap. Doğru cevap: ' + escapeHtml(game.lastCorrectAnswer || '—') : ''}</p>
      ${state.pending ? '<p class="recovery-message">İşlemin sonucu doğrulanıyor. Devam Et ile sunucudaki güncel soruyu kontrol et.</p>' : ''}
      ${finished ? `<div class="result-actions"><a class="primary button" href="#/games">Yeni Oyun</a><a href="#/dashboard">Anasayfaya Dön</a></div>` : ''}`;
    if (game && !game.finished && !state.pending) {
      for (const [index, option] of game.options.entries()) {
        const button = document.createElement('button');
        button.type = 'button'; button.dataset.testid = 'answer'; button.disabled = state.busy;
        const letter = document.createElement('span'); letter.className = 'answer-letter'; letter.textContent = String.fromCharCode(65 + index);
        const text = document.createElement('span'); text.textContent = option;
        button.append(letter, text);
        button.onclick = () => { void answerQuiz(option); };
        el('answers').append(button);
      }
    }
    el<HTMLButtonElement>('resume').disabled = state.busy;
    notice(state.error, Boolean(state.error && state.error !== 'Devam eden bir oyunun yok.'));
    const retry = document.getElementById('retry');
    if (retry) retry.hidden = true;
  };
  scope.add(subscribeQuiz(render));
  el('resume').onclick = () => { void run(resumeQuiz); };
  render();
}
