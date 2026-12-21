import { Client, ReconnectionTimeMode } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { ActiveMatch } from './types.ts';
import { getToken } from '../../core/session.ts';

export function connectRoom(match: ActiveMatch, state: (value: unknown) => void, error: (message: string) => void, connected: (value: boolean) => void) {
  const client = new Client({
    webSocketFactory: () => new SockJS(location.origin + '/ws/' + match.game),
    connectHeaders: { Authorization: 'Bearer ' + getToken() },
    reconnectDelay: 2000, maxReconnectDelay: 30000, reconnectTimeMode: ReconnectionTimeMode.EXPONENTIAL,
    heartbeatIncoming: 5000, heartbeatOutgoing: 5000,
    debug: () => {},
    beforeConnect: async () => {
      const token = getToken();
      if (!token) { await client.deactivate(); return; }
      client.connectHeaders = { Authorization: 'Bearer ' + token };
    },
    onConnect: () => {
      const headers = { Authorization: 'Bearer ' + getToken() };
      client.subscribe('/topic/' + match.game + '/' + match.sessionId, frame => {
        try { state(JSON.parse(frame.body)); } catch { error('Oda durumu okunamadı.'); }
      }, headers);
      client.subscribe('/topic/' + match.game + '/' + match.sessionId + '/errors', frame => {
        try { error(JSON.parse(frame.body).message || 'Oda işlemi tamamlanamadı.'); }
        catch { error('Oda işlemi tamamlanamadı.'); }
      }, headers);
      connected(true);
      client.publish({ destination: '/app/' + match.game + '.state', headers, body: JSON.stringify({ sessionId: match.sessionId, playerId: match.playerId }) });
    },
    onWebSocketClose: () => connected(false),
    onWebSocketError: () => { connected(false); error('Bağlantı kesildi. Yeniden bağlanılıyor…'); },
    onStompError: () => { connected(false); error('Oda bağlantısı doğrulanamadı. Oturumunu ve oda erişimini kontrol et.'); },
  });
  client.activate();
  return client;
}
