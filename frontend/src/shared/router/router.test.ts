import { beforeEach, describe, expect, it, vi } from 'vitest';
import { redirectToLogin, rememberReturnPath, requireSession } from '../guards/sessionGuard';
import { Router } from './router';

vi.mock('../guards/sessionGuard', () => ({
  requireSession: vi.fn(),
  redirectToLogin: vi.fn(),
  rememberReturnPath: vi.fn(),
}));

const requireSessionMock = vi.mocked(requireSession);
const redirectMock = vi.mocked(redirectToLogin);
const rememberMock = vi.mocked(rememberReturnPath);

function makeRouter(): { router: Router; content: HTMLElement } {
  const content = document.createElement('main');
  return { router: new Router(content), content };
}

function setPath(path: string): void {
  window.history.replaceState({}, '', path);
}

beforeEach(() => {
  vi.clearAllMocks();
  setPath('/');
});

describe('Router.resolve', () => {
  it('sin sesión no renderiza la ruta protegida y redirige a login', async () => {
    setPath('/agenda');
    const handler = vi.fn();
    const { router, content } = makeRouter();
    router.add({ path: '/agenda', handler, protected: true });
    content.textContent = 'contenido previo';
    requireSessionMock.mockResolvedValue(false);

    await router.resolve();

    expect(handler).not.toHaveBeenCalled();
    expect(content.textContent).toBe('contenido previo');
    expect(rememberMock).toHaveBeenCalledWith('/agenda');
    expect(redirectMock).toHaveBeenCalledTimes(1);
  });

  it('con sesión renderiza la ruta protegida y no redirige', async () => {
    setPath('/admin');
    const handler = vi.fn((container: HTMLElement) => {
      container.textContent = 'Gestión';
    });
    const { router, content } = makeRouter();
    router.add({ path: '/admin', handler, protected: true });
    requireSessionMock.mockResolvedValue(true);

    await router.resolve();

    expect(handler).toHaveBeenCalledWith(content);
    expect(content.textContent).toBe('Gestión');
    expect(rememberMock).not.toHaveBeenCalled();
    expect(redirectMock).not.toHaveBeenCalled();
  });

  it('la ruta pública /login renderiza sin requerir sesión', async () => {
    setPath('/login');
    const handler = vi.fn((container: HTMLElement) => {
      container.textContent = 'Formulario de acceso';
    });
    const { router, content } = makeRouter();
    router.add({ path: '/login', handler });

    await router.resolve();

    expect(handler).toHaveBeenCalledWith(content);
    expect(content.textContent).toBe('Formulario de acceso');
    expect(requireSessionMock).not.toHaveBeenCalled();
    expect(redirectMock).not.toHaveBeenCalled();
  });

  it('una sesión rechazada en Auditoría tampoco se renderiza', async () => {
    setPath('/audit');
    const handler = vi.fn();
    const { router } = makeRouter();
    router.add({ path: '/audit', handler, protected: true });
    requireSessionMock.mockResolvedValue(false);

    await router.resolve();

    expect(handler).not.toHaveBeenCalled();
    expect(rememberMock).toHaveBeenCalledWith('/audit');
    expect(redirectMock).toHaveBeenCalledTimes(1);
  });

  it('navigate() recuerda el destino protegido antes de redirigir', async () => {
    const { router } = makeRouter();
    const homeHandler = vi.fn();
    const protectedHandler = vi.fn();
    router.add({ path: '/', handler: homeHandler });
    router.add({ path: '/audit', handler: protectedHandler, protected: true });
    requireSessionMock.mockResolvedValue(false);

    router.navigate('/audit');

    await vi.waitFor(() => expect(rememberMock).toHaveBeenCalledWith('/audit'));
    expect(window.location.pathname).toBe('/audit');
    expect(protectedHandler).not.toHaveBeenCalled();
    expect(redirectMock).toHaveBeenCalledTimes(1);
  });
});
