import { redirectToLogin, rememberReturnPath, requireSession } from '../guards/sessionGuard';

export type RouteHandler = (container: HTMLElement) => void | Promise<void>;

export interface Route {
  path: string;
  handler: RouteHandler;
  protected?: boolean;
}

export class Router {
  private routes: Route[] = [];
  private container: HTMLElement;

  constructor(container: HTMLElement) {
    this.container = container;
  }

  add(route: Route): void {
    this.routes.push(route);
  }

  navigate(path: string): void {
    window.history.pushState({}, '', path);
    void this.resolve();
  }

  async resolve(): Promise<void> {
    const path = window.location.pathname;
    const route = this.routes.find((r) => r.path === path) ?? this.routes.find((r) => r.path === '*');
    if (!route) return;
    if (route.protected && !(await requireSession())) {
      rememberReturnPath(path);
      redirectToLogin();
      return;
    }
    this.container.innerHTML = '';
    await route.handler(this.container);
  }

  start(): void {
    window.addEventListener('popstate', () => void this.resolve());
    void this.resolve();
  }
}
