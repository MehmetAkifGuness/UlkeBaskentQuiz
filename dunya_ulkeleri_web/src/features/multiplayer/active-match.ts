import type { ActiveMatch } from './types.ts';
import { getUsername } from '../../core/session.ts';
const key = 'dunya.activeMatch';

export function readMatch(): ActiveMatch | null {
  try {
    const value = JSON.parse(localStorage.getItem(key) || 'null');
    if (value?.username === getUsername() && ['duel', 'conquest'].includes(value.game) &&
        typeof value.sessionId === 'string' && typeof value.playerId === 'string') return value;
  } catch { /* Invalid browser state cannot authorize a match. */ }
  return null;
}
export function rememberMatch(match: ActiveMatch) { localStorage.setItem(key, JSON.stringify(match)); }
export function clearMatch() { localStorage.removeItem(key); }
