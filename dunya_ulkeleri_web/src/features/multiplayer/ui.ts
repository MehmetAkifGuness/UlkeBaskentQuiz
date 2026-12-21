import type { Player } from './types.ts';
import { escapeHtml } from '../../core/dom.ts';

export function playersHtml(players: Player[], ownId: string) {
  return players.map(player => `<li class="${player.playerId === ownId ? 'own-player' : ''}">
    <span class="player-color" style="background:${player.colorHex && /^#[0-9a-fA-F]{6}$/.test(player.colorHex) ? player.colorHex : '#38bdf8'}"></span>
    <div><strong>${escapeHtml(player.username)}${player.playerId === ownId ? ' (Sen)' : ''}</strong><small>${player.connected ? 'Bağlı' : 'Bağlantı bekleniyor'}${typeof player.ready === 'boolean' ? (player.ready ? ' · Hazır' : ' · Hazır değil') : ''}</small></div>
    <strong>${player.score} puan${typeof player.remainingLives === 'number' ? ' · ' + player.remainingLives + ' can' : ''}</strong></li>`).join('');
}
