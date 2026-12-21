export type MatchKind = 'duel' | 'conquest';
export interface ActiveMatch { game: MatchKind; sessionId: string; playerId: string; roomCode: string; username: string; answeredRound?: number }
export interface HistoryMatch {
  game: MatchKind; sessionId: string; playerId: string; score: number;
  status: string; canResume: boolean; updatedAt: string;
}
export interface RoomResponse { sessionId: string; playerId: string; roomCode: string }
export interface RoomAccess { role: 'HOST' | 'PARTICIPANT'; permissions: string[] }
export interface Player { playerId: string; username: string; score: number; connected: boolean; colorHex?: string; remainingLives?: number; ready?: boolean; conqueredCount?: number }
export interface DuelRound {
  roundNumber: number; questionText: string; options: string[];
  locked: boolean; winnerPlayerId?: string; startedAt: string; deadlineAt: string; correctAnswer?: string;
}
export interface DuelState {
  sessionId: string; roomCode: string; status: string; category: string; mode: string;
  quickMatch: boolean; lastEventMessage?: string; lastAnsweredPlayerId?: string;
  lastAnswerCorrect?: boolean; lastAnsweredRoundNumber?: number; winnerUsername?: string;
  finished: boolean; players: Player[]; currentRound?: DuelRound;
}
export interface ConquestRound { roundNumber: number; targetIsoCode: string; targetCountryName: string; locked: boolean; winnerPlayerId?: string; startedAt: string }
export interface ConquestState {
  sessionId: string; roomCode: string; status: string; selectedContinentFilter: string;
  hostPlayerId: string; quickMatch: boolean; pauseUsed: boolean; players: Player[];
  conqueredCountryColors: Record<string, string>; currentRound?: ConquestRound;
  playableIsoCodes: string[]; lastEventMessage?: string; lastWinnerPlayerId?: string; roundLocked: boolean;
}
