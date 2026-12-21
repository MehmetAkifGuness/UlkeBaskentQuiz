const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');
const vm = require('node:vm');

const script = fs.readFileSync(path.join(__dirname, '../../../../deploy/legal/delete.js'), 'utf8');

function page({ loginOk = true, deletionStatus = 204 } = {}) {
  let submit;
  const calls = [];
  const button = { disabled: false };
  const status = { textContent: '' };
  const form = {
    elements: {
      username: { value: 'Oyuncu' },
      password: { value: 'secret' },
      confirmation: { value: 'SİL' },
    },
    querySelector: () => button,
    addEventListener: (_, callback) => { submit = callback; },
    reset() {
      for (const field of Object.values(this.elements)) field.value = '';
    },
  };
  const fetch = async (url, options) => {
    calls.push({ url, options });
    if (url === '/api/auth/login') {
      return { ok: loginOk, json: async () => ({ token: 'test-token' }) };
    }
    return { status: deletionStatus };
  };
  vm.runInNewContext(script, {
    document: { getElementById: (id) => id === 'delete-form' ? form : status },
    fetch,
  });
  return { form, button, status, calls, submit: () => submit({ preventDefault() {} }) };
}

test('successful deletion uses the same origin API without persisting credentials', async () => {
  const ui = page();
  await ui.submit();
  assert.equal(ui.calls.length, 2);
  assert.equal(ui.calls[0].url, '/api/auth/login');
  assert.equal(ui.calls[0].options.credentials, 'omit');
  assert.equal(ui.calls[1].url, '/api/user/account');
  assert.equal(ui.calls[1].options.headers.Authorization, 'Bearer test-token');
  assert.equal(ui.form.elements.password.value, '');
  assert.equal(ui.status.textContent, 'Hesabınız silindi.');
  assert.equal(ui.button.disabled, false);
});

test('wrong credentials never send a deletion request', async () => {
  const ui = page({ loginOk: false });
  await ui.submit();
  assert.equal(ui.calls.length, 1);
  assert.equal(ui.form.elements.password.value, '');
  assert.match(ui.status.textContent, /doğrulanamadı/);
});

test('missing confirmation never sends credentials', async () => {
  const ui = page();
  ui.form.elements.confirmation.value = 'hayır';
  await ui.submit();
  assert.equal(ui.calls.length, 0);
});
