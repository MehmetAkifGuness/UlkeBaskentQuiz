const form = document.getElementById('delete-form');
const status = document.getElementById('status');
const button = form.querySelector('button');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const username = form.elements.username.value.trim();
  const password = form.elements.password.value;
  const confirmation = form.elements.confirmation.value.trim().toLocaleUpperCase('tr-TR');
  if (!username || !password || (confirmation !== 'SİL' && confirmation !== 'SIL')) {
    status.textContent = 'Kullanıcı adı, parola ve SİL onayı gerekli.';
    return;
  }

  button.disabled = true;
  status.textContent = 'Hesap silme isteği işleniyor...';
  try {
    const login = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
      cache: 'no-store',
      credentials: 'omit',
    });
    form.elements.password.value = '';
    if (!login.ok) throw new Error('Giriş doğrulanamadı. Bilgilerinizi kontrol edin.');
    const { token } = await login.json();
    if (!token) throw new Error('Giriş doğrulanamadı.');

    const deletion = await fetch('/api/user/account', {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token}` },
      cache: 'no-store',
      credentials: 'omit',
    });
    if (deletion.status !== 204) throw new Error('Hesap silinemedi. Daha sonra tekrar deneyin.');
    form.reset();
    status.textContent = 'Hesabınız silindi.';
  } catch (error) {
    form.elements.password.value = '';
    status.textContent = error.message || 'İstek tamamlanamadı. Daha sonra tekrar deneyin.';
  } finally {
    button.disabled = false;
  }
});
