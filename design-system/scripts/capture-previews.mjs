/*
 * capture-previews.mjs — capturas reproducibles de la fundación visual.
 *
 * Requiere: `npm i -D playwright-core` y Microsoft Edge instalado.
 * Uso:      node design-system/scripts/capture-previews.mjs
 *
 * Genera previews/mobile-390.png (390x844) y previews/desktop-1440.png (1440x900)
 * y reporta scrollWidth real de cada viewport para detectar desborde horizontal.
 */
import { fileURLToPath } from 'node:url';
import { dirname, resolve } from 'node:path';
import { mkdirSync, existsSync } from 'node:fs';

let chromium;
try {
  ({ chromium } = await import(process.env.PLAYWRIGHT_CORE || 'playwright-core'));
} catch {
  console.error(
    'Falta playwright-core. Instalalo con:  npm i -D playwright-core\n' +
    'O apuntá PLAYWRIGHT_CORE a su módulo (solo para entornos sin npm local).'
  );
  process.exit(2);
}

const here = dirname(fileURLToPath(import.meta.url));
const root = resolve(here, '..');
const pageUrl = 'file:///' + resolve(root, 'components.html').replace(/\\/g, '/');
const outDir = resolve(root, 'previews');

const EDGE_CANDIDATES = [
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  'C:/Program Files/Microsoft/Edge/Application/msedge.exe',
];
const executablePath = process.env.EDGE_PATH || EDGE_CANDIDATES.find((p) => existsSync(p));

mkdirSync(outDir, { recursive: true });

const browser = await chromium.launch({ executablePath });

async function capture(width, height, file) {
  const context = await browser.newContext({
    viewport: { width, height },
    deviceScaleFactor: 1,
  });
  const page = await context.newPage();
  const errors = [];
  page.on('console', (m) => { if (m.type() === 'error') errors.push(m.text()); });
  page.on('pageerror', (e) => errors.push('pageerror: ' + e.message));

  await page.goto(pageUrl, { waitUntil: 'networkidle' });
  await page.waitForTimeout(400);

  const metrics = await page.evaluate(() => ({
    innerWidth: window.innerWidth,
    scrollWidth: document.documentElement.scrollWidth,
    title: document.title,
    brandValues: Array.from(document.querySelectorAll('[data-brand-name]')).map((n) => n.textContent),
  }));

  await page.screenshot({ path: resolve(outDir, file), fullPage: true });
  await context.close();

  return { viewport: `${width}x${height}`, file, metrics, errors };
}

const results = [
  await capture(390, 844, 'mobile-390.png'),
  await capture(1440, 900, 'desktop-1440.png'),
];

await browser.close();

let failed = false;
for (const r of results) {
  const overflow = r.metrics.scrollWidth > r.metrics.innerWidth;
  if (overflow || r.errors.length > 0) failed = true;
  console.log(
    `${r.file}  viewport=${r.viewport}  scrollWidth=${r.metrics.scrollWidth}` +
    `  overflow=${overflow ? 'SI' : 'no'}  errores=${r.errors.length}`
  );
  for (const e of r.errors) console.log('   - ' + e);
}

process.exit(failed ? 1 : 0);
