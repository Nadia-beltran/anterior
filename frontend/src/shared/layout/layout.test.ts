import { beforeEach, describe, expect, it } from 'vitest';
import { renderLayout } from './layout';

interface BrandWindow extends Window {
  TURNOS_BRAND?: { name: string };
}

describe('renderLayout', () => {
  beforeEach(() => {
    window.history.replaceState({}, '', '/');
  });

  it('muestra los cuatro destinos de navegación del shell', () => {
    const container = document.createElement('div');

    const content = renderLayout(container);

    const links = Array.from(container.querySelectorAll<HTMLAnchorElement>('aside.sidebar nav a'));
    expect(links.map((a) => [a.textContent, a.getAttribute('href')])).toEqual([
      ['Inicio', '/'],
      ['Agenda', '/agenda'],
      ['Gestión', '/admin'],
      ['Auditoría', '/audit'],
    ]);
    expect(content).toBe(container.querySelector('main.content'));
  });

  it('marca como activa únicamente la ruta actual', () => {
    window.history.replaceState({}, '', '/agenda');
    const container = document.createElement('div');

    renderLayout(container);

    const current = Array.from(container.querySelectorAll<HTMLAnchorElement>('[aria-current="page"]'));
    expect(current).toHaveLength(1);
    expect(current[0].getAttribute('href')).toBe('/agenda');
  });

  it('toma el nombre de marca del binding compartido', () => {
    const container = document.createElement('div');

    renderLayout(container);

    const brandName = (window as BrandWindow).TURNOS_BRAND?.name;
    expect(brandName).toBeTruthy();
    expect(container.querySelector('[data-brand-name]')?.textContent).toBe(brandName);
  });
});
