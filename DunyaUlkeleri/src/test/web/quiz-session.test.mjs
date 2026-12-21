import { test } from 'node:test';
import assert from 'node:assert/strict';
import { setToken, clearToken } from '../../../../dunya_ulkeleri_web/src/core/api.ts';
import { startQuiz, resetQuiz, quizState } from '../../../../dunya_ulkeleri_web/src/features/quiz/store.ts';

test('a late quiz response cannot restore the previous account after logout', async () => {
  const originalFetch = globalThis.fetch;
  const originalWindow = globalThis.window;
  globalThis.window = new EventTarget();
  try {
    setToken('old-test-token', 'old-test-user');
    let respond;
    globalThis.fetch = () => new Promise(resolve => { respond = resolve; });
    const pending = startQuiz('Dünya', 'MIXED');
    resetQuiz(); clearToken();
    respond(Response.json({ sessionId: 1, questionText: 'Old question', options: ['Old answer'], finished: false }));
    await pending;
    assert.equal(quizState().game, null);
    assert.equal(quizState().pending, null);
    assert.equal(quizState().busy, false);
  } finally {
    resetQuiz(); clearToken();
    globalThis.fetch = originalFetch;
    globalThis.window = originalWindow;
  }
});
