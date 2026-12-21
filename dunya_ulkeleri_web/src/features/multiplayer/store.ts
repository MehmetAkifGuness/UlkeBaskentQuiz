import type { Client } from '@stomp/stompjs';
import { apiRequest, ApiError } from '../../core/api.ts';
import { getToken, getUsername } from '../../core/session.ts';
import type { ActiveMatch, MatchKind, RoomResponse, RoomAccess, DuelState, ConquestState } from './types.ts';
import { clearMatch, readMatch, rememberMatch } from './active-match.ts';
import { connectRoom } from './socket.ts';

type RoomState = DuelState | ConquestState;
const events = new EventTarget();
let active: ActiveMatch | null = null;
let state: RoomState | null = null;
let access: RoomAccess | null = null;
let client: Client | null = null;
let connected = false;
let error = '';
let generation = 0;
let sentConquestKey = '';

export function roomSnapshot() { return { active, state, access, connected, error }; }
export function subscribeRoom(listener: () => void) {
  events.addEventListener('update', listener);
  return () => events.removeEventListener('update', listener);
}
function emit() { events.dispatchEvent(new Event('update')); }
export function disconnectRoom() {
  generation++;
  if (client) void client.deactivate();
  client = null; connected = false; active = null; state = null; access = null; error = ''; sentConquestKey = '';
  emit();
}
function accept(value: unknown, ownGeneration: number) {
  if (generation !== ownGeneration || !value || typeof value !== 'object' || !active) return;
  const result = value as RoomState;
  if (result.sessionId !== active.sessionId || !Array.isArray(result.players)) return;
  state = result; error = '';
  if (['FINISHED', 'CANCELLED'].includes(result.status)) clearMatch();
  emit();
}
export async function refreshRoom() {
  if (!active) throw new Error('Aktif oda bulunamadı.');
  const own = generation;
  const [result, rights] = await Promise.all([
    apiRequest<RoomState>('/' + active.game + '/sessions/' + active.sessionId),
    apiRequest<RoomAccess>('/' + active.game + '/sessions/' + active.sessionId + '/access'),
  ]);
  if (own !== generation) return;
  access = rights;
  accept(result, own);
}
export async function openRoom(kind: MatchKind) {
  const saved = readMatch();
  if (!saved || saved.game !== kind) throw new Error('Aktif maç bulunamadı. Maç Geçmişi üzerinden devam edebilirsin.');
  if (active?.sessionId === saved.sessionId && client) { await refreshRoom(); return; }
  disconnectRoom();
  active = saved;
  const own = generation;
  try { await refreshRoom(); }
  catch (error) {
    if (own === generation && error instanceof ApiError && [403, 404].includes(error.status)) { clearMatch(); disconnectRoom(); }
    throw error;
  }
  if (own !== generation || !active) return;
  client = connectRoom(active, value => accept(value, own), message => {
    if (own !== generation) return; error = message; emit();
  }, value => {
    if (own !== generation) return; connected = value; emit();
  });
}
export async function createRoom(kind: MatchKind, operation: 'sessions' | 'quick-match', body: Record<string, unknown>) {
  const result = await apiRequest<RoomResponse>('/' + kind + '/' + operation, { method: 'POST', body: { ...body, username: getUsername() } });
  disconnectRoom();
  rememberMatch({ game: kind, ...result, username: getUsername() || '' });
}
export async function joinRoom(kind: MatchKind, code: string) {
  const result = await apiRequest<RoomResponse>('/' + kind + '/sessions/' + encodeURIComponent(code.trim()) + '/join', {
    method: 'POST', body: { username: getUsername(), colorHex: '' },
  });
  disconnectRoom();
  rememberMatch({ game: kind, ...result, username: getUsername() || '' });
}
export function sendRoom(action: string, body: Record<string, unknown> = {}) {
  if (!active || !connected || !client?.connected) throw new Error('Oda bağlantısı hazır değil.');
  client.publish({
    destination: '/app/' + active.game + '.' + action,
    headers: { Authorization: 'Bearer ' + getToken() },
    body: JSON.stringify({ sessionId: active.sessionId, playerId: active.playerId, ...body }),
  });
}
export function submitDuelAnswer(option: string) {
  const duel = state as DuelState | null;
  const round = duel?.currentRound;
  if (!active || active.game !== 'duel' || !round || round.locked || active.answeredRound === round.roundNumber) return;
  sendRoom('answer', { selectedOption: option });
  active.answeredRound = round.roundNumber;
  rememberMatch(active); emit();
}
export function submitConquestAnswer(iso: string, name: string) {
  const conquest = state as ConquestState | null;
  const round = conquest?.currentRound;
  const player = conquest?.players.find(item => item.playerId === active?.playerId);
  if (!active || active.game !== 'conquest' || !round || conquest?.roundLocked || !player || (player.remainingLives ?? 0) <= 0) return;
  const key = [round.roundNumber, player.remainingLives].join(':');
  if (sentConquestKey === key) return;
  sendRoom('answer', { selectedIsoCode: iso, selectedCountryName: name });
  sentConquestKey = key;
}
export async function controlConquest(action: 'pause' | 'resume') {
  if (!active || active.game !== 'conquest') return;
  const own = generation;
  const value = await apiRequest<ConquestState>('/conquest/sessions/' + active.sessionId + '/' + action, {
    method: 'POST', body: { sessionId: active.sessionId, playerId: active.playerId },
  });
  accept(value, own);
}
export async function leaveRoom() {
  if (!active) return;
  await apiRequest('/' + active.game + '/sessions/' + active.sessionId + '/leave', {
    method: 'POST', body: { sessionId: active.sessionId, playerId: active.playerId },
  });
  clearMatch(); disconnectRoom();
}
export function renewRoomIdentity() {
  if (!active) return;
  const game = active.game;
  rememberMatch({ ...active, username: getUsername() || '' });
  disconnectRoom();
  void openRoom(game).catch(() => {});
}
