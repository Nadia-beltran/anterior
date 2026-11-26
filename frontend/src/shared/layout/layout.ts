import '../../../../design-system/tokens.css';

export function renderLayout(container: HTMLElement): HTMLElement {
  container.innerHTML = `
    <div class="shell">
      <header class="topbar"><span data-brand-name>Estudio Sonrisa</span></header>
      <aside class="sidebar">
        <nav>
          <a href="/">Inicio</a>
        </nav>
      </aside>
      <main class="content"></main>
    </div>
  `;
  return container.querySelector('main.content') as HTMLElement;
}
