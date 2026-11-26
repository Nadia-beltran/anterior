import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { describe, expect, it } from 'vitest';

const css = readFileSync(resolve(process.cwd(), 'src/features/agenda/agenda.css'), 'utf8');
const layoutCss = readFileSync(resolve(process.cwd(), 'src/shared/layout/layout.css'), 'utf8');

describe('agenda.css', () => {
  it('usa solo tokens para colores y evita desborde horizontal', () => {
    expect(css).toContain('min-width: 0');
    expect(css).toContain('grid-template-columns: minmax(0, 1fr)');
    expect(css).not.toMatch(/#[0-9a-fA-F]{3,8}\b/);
    expect(css).not.toMatch(/\brgba?\(/);
    expect(css).not.toMatch(/\b(?:red|blue|green|white|black|gray|grey)\b/i);
  });

  it('define foco, tamaño mínimo táctil y movimiento reducido', () => {
    expect(css).toContain('min-height: var(--control-height)');
    expect(css).toContain('min-width: var(--control-height)');
    expect(css).toContain(':focus-visible');
    expect(css).toContain('var(--focus-color)');
    expect(css).toContain('prefers-reduced-motion');
    expect(css).toContain('opacity');
  });

  it('cubre mobile y desktop con la misma grilla', () => {
    expect(css).toContain('@media (min-width: 720px)');
    expect(css).toContain('repeat(7, minmax(0, 1fr))');
  });

  it('colapsa el layout compartido a una columna en mobile', () => {
    expect(layoutCss).toContain('@media (max-width: 719px)');
    expect(layoutCss).toContain('grid-template-columns: minmax(0, 1fr)');
    expect(layoutCss).toContain('.sidebar { display: none; }');
  });
});
