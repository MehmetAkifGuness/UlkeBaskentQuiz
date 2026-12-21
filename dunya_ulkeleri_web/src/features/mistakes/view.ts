import { apiRequest } from '../../core/api.ts';
import type { Question } from '../../core/types.ts';
import { heading, el, escapeHtml, run } from '../../core/dom.ts';
import type { Scope } from '../../core/scope.ts';

export async function mistakesView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  root.innerHTML = `<section id="mistakes-page">${heading('Hata Defteri', 'Yanlış cevapladığın ülkeleri yeniden gözden geçir.')}<div id="mistakes" data-testid="mistakes"></div><p id="mistakes-empty" data-testid="mistakes-empty" hidden>Hata defterin boş.</p></section>`;
  const load = async () => {
    const questions = await apiRequest<Question[]>('/user/mistakes');
    if (!scope.active) return;
    el('mistakes').replaceChildren(); el('mistakes-empty').hidden = questions.length !== 0;
    for (const question of questions) {
      const article = document.createElement('article'); article.dataset.testid = 'mistake'; article.className = 'mistake-row';
      article.innerHTML = `<div><h2>${escapeHtml(question.countryName)}</h2><p>Başkent: ${escapeHtml(question.capitalName)}</p></div><button data-testid="delete-mistake">Hata defterinden kaldır</button>`;
      article.querySelector('button')!.onclick = () => { void run(async () => {
        await apiRequest('/user/mistakes/' + question.id, { method: 'DELETE', responseType: 'text' }); await load();
      }, { retryable: false }); };
      el('mistakes').append(article);
    }
  };
  await load();
}
