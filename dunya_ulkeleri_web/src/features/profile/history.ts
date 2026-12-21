import { apiRequest } from '../../core/api.ts';
import type { HistoryMatch } from '../multiplayer/types.ts';
import { heading, escapeHtml, run } from '../../core/dom.ts';
import { rememberMatch } from '../multiplayer/active-match.ts';
import { getUsername } from '../../core/session.ts';
import { navigate } from '../../app/router.ts';
import type { Scope } from '../../core/scope.ts';

const statusNames: Record<string, string> = { WAITING: 'Rakip bekleniyor', STARTED: 'Devam ediyor', PAUSED: 'Duraklatıldı', FINISHED: 'Tamamlandı', CANCELLED: 'İptal edildi' };

export async function historyView(root: HTMLElement, _params: URLSearchParams, scope: Scope) {
  const rows = await apiRequest<HistoryMatch[]>('/user/multiplayer-history');
  if (!scope.active) return;
  root.innerHTML = `<section id="history-page">${heading('Çevrim İçi Maçlarım', 'Düello ve fetih karşılaşmaların.')}
    ${rows.length ? '<ul class="history-list">' + rows.map((row, index) =>
      `<li><div><h2>${row.game === 'duel' ? 'Düello' : 'Dünya Fethi'}</h2><p>${escapeHtml(statusNames[row.status] || row.status)} · ${new Date(row.updatedAt).toLocaleString('tr-TR')}</p></div>
        <strong>${row.score} puan</strong>${row.canResume ? `<button data-history="${index}" class="secondary" data-testid="resume-match">Devam Et</button>` : ''}</li>`).join('') + '</ul>' :
      '<p class="empty-state" data-testid="history-empty">Henüz çevrim içi maçın yok.</p>'}</section>`;
  for (const item of root.querySelectorAll<HTMLButtonElement>('[data-history]')) item.onclick = () => {
    const match = rows[Number(item.dataset.history)];
    void run(async () => {
      await apiRequest('/' + match.game + '/sessions/' + encodeURIComponent(match.sessionId));
      rememberMatch({ ...match, username: getUsername() || '', roomCode: '' });
      navigate(match.game === 'duel' ? '/duel/game' : '/conquest/lobby');
    }, { retryable: true });
  };
}
