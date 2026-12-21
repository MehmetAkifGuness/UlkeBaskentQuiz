interface Settings { sound: boolean; vibration: boolean }
export function settings(): Settings {
  try { return { sound: true, vibration: true, ...JSON.parse(localStorage.getItem('dunya.settings') || '{}') }; }
  catch { return { sound: true, vibration: true }; }
}
export function saveSettings(value: Settings) { localStorage.setItem('dunya.settings', JSON.stringify(value)); }
export function feedback(correct: boolean) {
  const value = settings();
  if (value.sound) void new Audio(import.meta.env.BASE_URL + 'assets/sounds/' + (correct ? 'correct' : 'wrong') + '.mp3').play().catch(() => {});
  if (value.vibration && navigator.vibrate) navigator.vibrate(correct ? 30 : [50, 30, 50]);
}
