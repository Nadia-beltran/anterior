import { describe, expect, it } from 'vitest';
import { renderHome } from './home.view';

describe('renderHome', () => {
  it('muestra el encabezado y accesos a las tres secciones', () => {
    const container = document.createElement('div');

    renderHome(container);

    expect(container.querySelector('h1')?.textContent).toBe('Inicio');
    const links = Array.from(container.querySelectorAll('nav a'));
    expect(links.map((a) => a.getAttribute('href'))).toEqual(['/agenda', '/admin', '/audit']);
  });

  it('cada acceso tiene texto visible y destino interno', () => {
    const container = document.createElement('div');

    renderHome(container);

    const links = Array.from(container.querySelectorAll('nav a'));
    expect(links).toHaveLength(3);
    for (const link of links) {
      expect(link.textContent?.trim().length).toBeGreaterThan(0);
      expect(link.getAttribute('href')?.startsWith('/')).toBe(true);
    }
  });
});
