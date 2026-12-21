export interface AuthResponse { token?: string; username?: string; message?: string }
export interface Country {
  countryName: string; capitalName: string; continent: string;
  alpha2: string; alpha3?: string; latitude: number; longitude: number;
}
export interface Profile {
  username: string; email: string; totalGamesPlayed: number; totalMasteryPoints: number;
  trophies: number; league: string; dailyStreak: number; hasPlayedDaily: boolean;
  avatarId: number; hasCustomAvatar: boolean; maxWinStreak: number;
  showUsernameOnLeaderboard: boolean; showAvatarOnLeaderboard: boolean;
  leagueMinTrophies: number; nextLeague: string | null; nextLeagueMinTrophies: number;
  trophiesToNextLeague: number; seasonDaysRemaining: number;
}
export interface Question { id: number; countryName: string; capitalName: string; continent: string }
export interface GameState {
  sessionId: number; questionText: string; countryName: string; options: string[];
  currentScore: number; remainingLives: number; finished: boolean; message?: string;
  lastAnswerCorrect?: boolean; lastCorrectAnswer?: string;
  totalQuestions?: number; remainingQuestions?: number; ghostName?: string; ghostScore?: number;
}
export interface RecentSession {
  id: number; category: string; gameMode: string; currentScore: number;
  finished: boolean; remainingLives: number; createdAt: string;
}
export interface LeaderboardEntry {
  username: string; score: number; currentUser: boolean; avatarId: number; hasCustomAvatar: boolean;
}
export interface LeagueEntry {
  rank: number; username: string; trophies: number; league: string; currentUser: boolean;
  avatarId: number | null; hasCustomAvatar: boolean;
}
export interface LeagueBoard { season: number; totalPlayers: number; topPlayers: LeagueEntry[]; currentUser?: LeagueEntry }
export const categories = ['Dünya', 'Avrupa', 'Asya', 'Afrika', 'Kuzey Amerika', 'Güney Amerika', 'Okyanusya'];
export const modes: Record<string, string> = {
  COUNTRY_TO_CAPITAL: 'Ülke → Başkent', CAPITAL_TO_COUNTRY: 'Başkent → Ülke',
  MIXED: 'Karışık', FLAG_TO_COUNTRY: 'Bayrak → Ülke', ENDLESS: 'Sonsuz',
};
