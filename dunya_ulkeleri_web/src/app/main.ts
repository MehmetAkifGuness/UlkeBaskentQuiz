import '../styles/tokens.css';
import '../styles/base.css';
import '../styles/layout.css';
import '../styles/components.css';
import { register, startRouter, navigate } from './router.ts';
import { apiRequest, clearToken } from '../core/api.ts';
import { restoreToken, getToken } from '../core/session.ts';
import { authView } from '../features/auth/view.ts';
import { dashboardView } from '../features/dashboard/view.ts';
import { gameCenter } from '../features/quiz/center.ts';
import { quizView } from '../features/quiz/view.ts';
import { resetQuiz, restoreQuizPending } from '../features/quiz/store.ts';
import { dictionaryView } from '../features/countries/dictionary.ts';
import { countryDetailView } from '../features/countries/detail.ts';
import { worldMapView } from '../features/countries/world.ts';
import { mistakesView } from '../features/mistakes/view.ts';
import { profileView } from '../features/profile/view.ts';
import { settingsView } from '../features/profile/settings.ts';
import { leaderboardView } from '../features/leaderboard/view.ts';
import { historyView } from '../features/profile/history.ts';
import { onlineEntry } from '../features/multiplayer/entry.ts';
import { conquestLobby } from '../features/multiplayer/lobby.ts';
import { conquestGameView } from '../features/multiplayer/conquest.ts';
import { duelView } from '../features/multiplayer/duel.ts';
import { disconnectRoom, renewRoomIdentity } from '../features/multiplayer/store.ts';
import { clearMatch } from '../features/multiplayer/active-match.ts';
import { localConquestView } from '../features/conquest/local-view.ts';

for (const page of ['login', 'register', 'verify', 'forgot', 'reset'] as const) register('/' + page, (root, params, scope) => authView(root, params, scope, page));
register('/dashboard', dashboardView);
register('/games', gameCenter);
register('/quiz', quizView);
register('/dictionary', dictionaryView);
register('/country', countryDetailView);
register('/map', worldMapView);
register('/mistakes', mistakesView);
register('/profile', profileView);
register('/settings', settingsView);
register('/leaderboard', leaderboardView);
register('/history', historyView);
register('/duel', (root, params) => onlineEntry(root, params, 'duel'));
register('/duel/game', duelView);
register('/conquest/online', (root, params) => onlineEntry(root, params, 'conquest'));
register('/conquest/lobby', conquestLobby);
register('/conquest/game', conquestGameView);
register('/conquest/practice', (root, params, scope) => localConquestView(root, params, scope, false));
register('/conquest/bot', (root, params, scope) => localConquestView(root, params, scope, true));

function loggedOut() {
  disconnectRoom();
  clearToken(); clearMatch(); resetQuiz();
  try { sessionStorage.removeItem('dunya.quiz'); } catch { /* Storage may be unavailable. */ }
  navigate('/login');
}
document.querySelector<HTMLAnchorElement>('.skip-link')!.onclick = event => {
  event.preventDefault();
  const target = document.getElementById('page-content') || document.querySelector('main');
  if (target) { target.tabIndex = -1; target.focus(); target.scrollIntoView({ block: 'start' }); }
};
window.addEventListener('session-expired', loggedOut);
window.addEventListener('session-updated', renewRoomIdentity);
window.addEventListener('logout-request', () => {
  void apiRequest('/auth/logout', { method: 'POST' }).catch(() => {}).finally(loggedOut);
});

restoreToken();
restoreQuizPending();
if (getToken()) {
  void apiRequest('/user/session').catch(() => {}).finally(startRouter);
} else startRouter();
