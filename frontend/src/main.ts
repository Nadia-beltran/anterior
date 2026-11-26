import { Router } from './shared/router/router';
import { renderLayout } from './shared/layout/layout';
import { renderHome } from './features/home/home.view';
import { renderLogin } from './features/auth/login.view';
import { renderAgenda } from './features/agenda/agenda.view';
import { renderAdmin } from './features/admin/admin.view';
import { renderAudit } from './features/admin/audit.view';

const app = document.getElementById('app');
if (app) {
  const content = renderLayout(app);
  const router = new Router(content);
  router.add({ path: '/', handler: (c) => renderHome(c), protected: true });
  router.add({ path: '/login', handler: (c) => renderLogin(c) });
  router.add({ path: '/agenda', handler: (c) => renderAgenda(c), protected: true });
  router.add({ path: '/admin', handler: (c) => renderAdmin(c), protected: true });
  router.add({ path: '/audit', handler: (c) => renderAudit(c), protected: true });
  router.start();
}
