import { apiRequest, ApiError } from '../../core/api.ts';
import type { GameState } from '../../core/types.ts';
import { getUsername } from '../../core/session.ts';
import { feedback } from '../../core/feedback.ts';

const events = new EventTarget();
export interface QuizSnapshot {
  game: GameState | null; busy: boolean; pending: string | null;
  error: string; mode: string; category: string;
}
let state: QuizSnapshot = { game: null, busy: false, pending: null, error: '', mode: 'COUNTRY_TO_CAPITAL', category: 'Dünya' };
let startedAt = 0;
let generation = 0;
const key = (game: GameState | null) => JSON.stringify(game && [
  game.sessionId, game.countryName, game.questionText, game.currentScore, game.remainingLives, game.remainingQuestions,
]);

function emit() { events.dispatchEvent(new Event('update')); }
function persistPending() {
  try {
    sessionStorage.setItem('dunya.quiz', JSON.stringify({ username: getUsername(), pending: state.pending, mode: state.mode, category: state.category }));
  } catch { /* Recovery still works within this page. */ }
}
export function quizState() { return state; }
export function subscribeQuiz(callback: () => void) {
  events.addEventListener('update', callback);
  return () => events.removeEventListener('update', callback);
}
export function resetQuiz() {
  generation++;
  state = { game: null, busy: false, pending: null, error: '', mode: 'COUNTRY_TO_CAPITAL', category: 'Dünya' };
  emit();
}
export function restoreQuizPending() {
  try {
    const saved = JSON.parse(sessionStorage.getItem('dunya.quiz') || 'null');
    if (saved?.username === getUsername() && (saved?.pending === null || typeof saved?.pending === 'string') && typeof saved?.mode === 'string' && typeof saved?.category === 'string') {
      state = { ...state, pending: saved.pending, mode: saved.mode, category: saved.category };
    }
  } catch { /* An invalid local snapshot is ignored. */ }
}
function accept(game: GameState) {
  if (typeof game.sessionId !== 'number' || (!game.finished && !Array.isArray(game.options))) throw new Error('Oyun yanıtı geçersiz.');
  game = { ...game, options: Array.isArray(game.options) ? game.options : [] };
  const waiting = state.pending !== null && state.pending === key(game);
  state.game = game;
  if (!waiting) state.pending = null;
  state.error = waiting ? 'Güncel soru henüz doğrulanamadı. Devam Et ile yeniden kontrol et.' : '';
  startedAt = performance.now();
  persistPending();
}
export async function startQuiz(category: string, mode: string) {
  if (state.busy) return;
  const own = generation;
  state = { ...state, category, mode, busy: true, error: '', pending: key(state.game) };
  persistPending();
  emit();
  try {
    const game = await apiRequest<GameState>('/game/start?' + new URLSearchParams({ category, mode }), { method: 'POST' });
    if (own === generation) accept(game);
  } catch (error) {
    if (own !== generation) return;
    if (error instanceof ApiError && [400, 403, 404, 409, 422].includes(error.status)) state.pending = null;
    state.error = error instanceof Error ? error.message : 'Oyun başlatılamadı.';
    persistPending();
  } finally { if (own === generation) { state.busy = false; emit(); } }
}
export async function answerQuiz(option: string) {
  const game = state.game;
  if (!game || game.finished || state.busy || state.pending) return;
  const own = generation;
  state.busy = true;
  state.error = '';
  state.pending = key(game);
  persistPending();
  emit();
  try {
    const result = await apiRequest<GameState>('/game/submit', {
      method: 'POST', body: { sessionId: game.sessionId, capitalGuess: option, timeTaken: Math.max(0.1, (performance.now() - startedAt) / 1000) },
    });
    if (own !== generation) return;
    accept(result);
    if (typeof result.lastAnswerCorrect === 'boolean') feedback(result.lastAnswerCorrect);
  } catch (error) {
    if (own !== generation) return;
    if (error instanceof ApiError && [400, 403, 404, 422].includes(error.status)) state.pending = null;
    state.error = error instanceof Error ? error.message : 'Cevap gönderilemedi.';
    persistPending();
  } finally { if (own === generation) { state.busy = false; emit(); } }
}
export async function resumeQuiz() {
  if (state.busy) return;
  const own = generation;
  state.busy = true;
  state.error = '';
  emit();
  try {
    const game = await apiRequest<GameState | null>('/game/resume');
    if (own !== generation) return;
    if (game) accept(game);
    else {
      state.game = null; state.pending = null;
      state.error = 'Devam eden bir oyunun yok.';
      persistPending();
    }
  } catch (error) {
    if (own !== generation) return;
    state.error = error instanceof Error ? error.message : 'Oyuna devam edilemedi.';
    throw error;
  } finally { if (own === generation) { state.busy = false; emit(); } }
}
