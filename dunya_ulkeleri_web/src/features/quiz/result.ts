import type { GameState } from '../../core/types.ts';

export function quizResult(game: GameState, mode: string, category: string) {
  const endless = mode === 'ENDLESS';
  const daily = category === 'DailyChallenge';
  const victory = !endless && game.finished && game.remainingQuestions === 0 &&
    (game.totalQuestions ?? 0) > 0 && (daily || game.remainingLives > 0);
  const title = victory ? (daily ? 'Görev tamamlandı!' : 'Muhteşem zafer!') :
    daily ? 'Güzel deneme!' : endless ? 'Harika bir turdu!' : 'Yeniden dene!';
  return { victory, title };
}
