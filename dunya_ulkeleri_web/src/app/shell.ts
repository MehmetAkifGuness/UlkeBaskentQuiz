import { getUsername } from '../core/session.ts';

const navigation = [
  ['dashboard', '/dashboard', 'Anasayfa', '⌂'],
  ['game', '/games', 'Oyunlar', '◇'],
  ['map', '/map', 'Harita', '◎'],
  ['leaderboard', '/leaderboard', 'Sıralama', '♜'],
  ['profile', '/profile', 'Profil', '◉'],
];
const status = '<div id="notice" data-testid="notice" role="status" aria-live="polite"></div>';
const retry = '<button id="retry" class="secondary" hidden>Tekrar Dene</button>';

export function mountShell(): HTMLElement {
  const app = document.getElementById('app')!;
  if (!document.getElementById('workspace')) {
    app.innerHTML = `
      <div id="workspace" class="workspace">
        <aside class="sidebar">
          <a class="brand" href="#/dashboard"><img src="${import.meta.env.BASE_URL}assets/icon/app_icon.png" alt="">Dünya Pusulası</a>
          <nav class="primary-nav" aria-label="Ana menü">${navigation.map(([id, href, label, icon]) =>
            `<a href="#${href}" data-page="${id}" data-testid="nav-${id}"><span aria-hidden="true">${icon}</span><span>${label}</span></a>`).join('')}
          </nav>
          <nav class="secondary-nav" aria-label="Öğrenme araçları">
            <a href="#/dictionary" data-testid="nav-dictionary">Ülke Sözlüğü</a>
            <a href="#/mistakes" data-testid="nav-mistakes">Hata Defteri</a>
            <a href="#/history" data-testid="nav-history">Maç Geçmişi</a>
            <a href="#/settings" data-testid="nav-settings">Ayarlar</a>
          </nav>
          <div class="sidebar-footer"><span class="user-dot"></span><span id="shell-username"></span><button id="logout" data-testid="logout" class="quiet">Çıkış Yap</button></div>
        </aside>
        <div class="workspace-body">
          <header class="mobile-header"><a href="#/dashboard" class="brand">Dünya Pusulası</a><details class="mobile-tools"><summary>Araçlar</summary><nav><a href="#/dictionary" data-testid="nav-dictionary">Ülke Sözlüğü</a><a href="#/mistakes" data-testid="nav-mistakes">Hata Defteri</a><a href="#/history" data-testid="nav-history">Maç Geçmişi</a><a href="#/settings" data-testid="nav-settings">Ayarlar</a></nav></details></header>
          <div class="status-area">${status}</div>
          <main id="page-content" tabindex="-1"></main>${retry}
        </div>
      </div>`;
    document.getElementById('logout')!.addEventListener('click', () => window.dispatchEvent(new Event('logout-request')));
  }
  document.getElementById('shell-username')!.textContent = getUsername() || 'Kaşif';
  return document.getElementById('page-content')!;
}

export function mountPublic(): HTMLElement {
  const app = document.getElementById('app')!;
  app.innerHTML = `<main class="auth-layout"><div class="auth-intro">
    <a href="#/login" class="brand">Dünya Pusulası</a>
    <h1>Bir dünya.<br>Keşfedilecek çok şey.</h1>
    <p>Ülkeleri tanı, haritada keşfet ve coğrafya bilgini sınayarak arkadaşlarınla yarış.</p>

    </div><section id="login-panel" class="auth-panel">${status}<div id="auth-content"></div>${retry}</section></main>`;
  return document.getElementById('auth-content')!;
}

export function markNavigation(path: string) {
  const selected = path.startsWith('/quiz') || path.startsWith('/duel') || path.startsWith('/conquest') ? 'game' :
    path === '/games' ? 'game' : path.slice(1);
  for (const item of document.querySelectorAll<HTMLElement>('[data-page]')) {
    if (item.dataset.page === selected) item.setAttribute('aria-current', 'page');
    else item.removeAttribute('aria-current');
  }
  document.title = 'Dünya Pusulası';
}
