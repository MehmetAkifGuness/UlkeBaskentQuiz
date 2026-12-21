export const el = <T extends HTMLElement = HTMLElement>(id: string): T => {
  const node = document.getElementById(id);
  if (!node) throw new Error('Arayüz öğesi bulunamadı ' + id);
  return node as T;
};
export function escapeHtml(value: unknown): string {
  return String(value ?? '').replace(/[&<>"']/g, char => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  })[char]!);
}
export const testId = (id: string) => `data-testid="${id}"`;
export function field(id: string, label: string, type = 'text', attrs = '') {
  return `<label for="${id}">${label}</label><input id="${id}" ${testId(id)} type="${type}" ${attrs}>`;
}
export function options(values: Record<string, string> | string[], selected = '') {
  const entries = Array.isArray(values) ? values.map(x => [x, x]) : Object.entries(values);
  return entries.map(([value, label]) => `<option value="${escapeHtml(value)}" ${value === selected ? 'selected' : ''}>${escapeHtml(label)}</option>`).join('');
}
export function inputValue(id: string) { return el<HTMLInputElement>(id).value.trim(); }
export function notice(message = '', error = false) {
  const node = document.getElementById('notice');
  if (!node) return;
  node.textContent = message;
  node.dataset.error = String(error);
}
export async function run<T>(action: () => Promise<T>, config: { retryable?: boolean; successMessage?: string } = {}): Promise<T | undefined> {
  const { retryable = true, successMessage = '' } = config;
  const current = document.querySelector<HTMLElement>('#page-content, #auth-content');
  if (current?.dataset.busy === 'true') return;
  if (current) current.dataset.busy = 'true';
  const controls = Array.from(document.querySelectorAll<HTMLButtonElement | HTMLFieldSetElement | HTMLInputElement | HTMLSelectElement>('button, fieldset, input, select'));
  const disabled = controls.map(control => control.disabled);
  controls.forEach(control => { control.disabled = true; });
  const retry = document.getElementById('retry') as HTMLButtonElement | null;
  if (retry) retry.hidden = true;
  notice('Yükleniyor…');
  try {
    const result = await action();
    notice(successMessage);
    return result;
  } catch (error) {
    notice(error instanceof Error ? error.message : 'İşlem tamamlanamadı.', true);
    if (retry && retryable) {
      retry.hidden = false;
      retry.onclick = () => { void run(action, config); };
    }
    return undefined;
  } finally {
    controls.forEach((control, index) => { control.disabled = disabled[index]; });
    if (current) current.dataset.busy = 'false';
  }
}
export function heading(title: string, description = '') {
  return `<header class="page-heading"><div><h1>${escapeHtml(title)}</h1>${description ? `<p>${escapeHtml(description)}</p>` : ''}</div></header>`;
}
