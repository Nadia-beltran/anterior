import '../../../../design-system/tokens.css';
import '../../../../design-system/brand.js';
import './layout.css';

interface BrandWindow extends Window {
  TURNOS_BRAND?: { name: string };
}

const NAV_ITEMS = [
  { href: '/', label: 'Inicio' },
  { href: '/agenda', label: 'Agenda' },
  { href: '/admin', label: 'Gestión' },
  { href: '/audit', label: 'Auditoría' },
] as const;

export function renderLayout(container: HTMLElement): HTMLElement {
  const links = NAV_ITEMS.map(
    ({ href, label }) => `<a href="${href}">${label}</a>`,
  ).join('');

  container.innerHTML = `
    <div class="shell">
      <header class="topbar"><span data-brand-name></span></header>
      <aside class="sidebar">
        <nav aria-label="Navegación principal">
          ${links}
        </nav>
      </aside>
      <main class="content"></main>
    </div>
  `;

  const brandName = (window as BrandWindow).TURNOS_BRAND?.name;
  const brandNode = container.querySelector('[data-brand-name]');
  if (brandName && brandNode) brandNode.textContent = brandName;

  const currentPath = window.location.pathname;
  for (const link of container.querySelectorAll<HTMLAnchorElement>('aside.sidebar nav a')) {
    if (link.getAttribute('href') === currentPath) link.setAttribute('aria-current', 'page');
  }

  return container.querySelector('main.content') as HTMLElement;
}
