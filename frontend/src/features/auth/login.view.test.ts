import { beforeEach, describe, expect, it, vi } from 'vitest';
import { login } from '../../auth';
import { session } from '../../shared/auth/session';
import { renderLogin } from './login.view';

vi.mock('../../auth', () => ({
  login: vi.fn(),
  refresh: vi.fn(),
  logout: vi.fn(),
}));

const loginMock = vi.mocked(login);

function makeView(): HTMLElement {
  const container = document.createElement('div');
  document.body.appendChild(container);
  renderLogin(container);
  return container;
}

async function submit(container: HTMLElement, email: string, password: string): Promise<void> {
  const emailInput = container.querySelector('input[name="email"]') as HTMLInputElement | null;
  const passwordInput = container.querySelector('input[name="password"]') as HTMLInputElement | null;
  const form = container.querySelector('form');
  if (!emailInput || !passwordInput || !form) throw new Error('formulario de login incompleto');
  emailInput.value = email;
  passwordInput.value = password;
  form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
}

beforeEach(() => {
  vi.clearAllMocks();
  session.clear();
  sessionStorage.clear();
  document.body.replaceChildren();
  window.history.replaceState({}, '', '/login');
});

describe('renderLogin', () => {
  it('con credenciales válidas setea la sesión y vuelve a la ruta guardada', async () => {
    sessionStorage.setItem('returnTo', '/audit');
    loginMock.mockResolvedValue({ accessToken: 'token-valido', expiresIn: 900 });
    const onPopState = vi.fn();
    window.addEventListener('popstate', onPopState);
    const container = makeView();

    await submit(container, 'ana@example.com', 'secreto123');

    await vi.waitFor(() => expect(session.getAccessToken()).toBe('token-valido'));
    expect(loginMock).toHaveBeenCalledWith('ana@example.com', 'secreto123');
    expect(session.hasSession()).toBe(true);
    expect(window.location.pathname).toBe('/audit');
    expect(sessionStorage.getItem('returnTo')).toBeNull();
    expect(onPopState).toHaveBeenCalledTimes(1);
    expect(container.querySelector('[role="alert"]')).toBeNull();
    window.removeEventListener('popstate', onPopState);
  });

  it('sin ruta guardada navega a /agenda por defecto', async () => {
    loginMock.mockResolvedValue({ accessToken: 'token-nuevo', expiresIn: 900 });
    const container = makeView();

    await submit(container, 'ana@example.com', 'secreto123');

    await vi.waitFor(() => expect(window.location.pathname).toBe('/agenda'));
    expect(session.getAccessToken()).toBe('token-nuevo');
  });

  it('credenciales inválidas muestran error y no abren la sesión', async () => {
    loginMock.mockRejectedValue(new Error('La operación de sesión respondió 401'));
    const container = makeView();

    await submit(container, 'ana@example.com', 'incorrecta');

    const alert = await vi.waitFor(() => {
      const found = container.querySelector('[role="alert"]');
      if (!found) throw new Error('sin mensaje de error');
      return found;
    });
    expect(alert.textContent?.length).toBeGreaterThan(0);
    expect(session.hasSession()).toBe(false);
    expect(window.location.pathname).toBe('/login');
  });

  it('un destino guardado externo no se usa para navegar', async () => {
    sessionStorage.setItem('returnTo', 'https://ejemplo-malicioso.test');
    loginMock.mockResolvedValue({ accessToken: 'token-seguro', expiresIn: 900 });
    const container = makeView();

    await submit(container, 'ana@example.com', 'secreto123');

    await vi.waitFor(() => expect(window.location.pathname).toBe('/agenda'));
    expect(session.getAccessToken()).toBe('token-seguro');
  });
});
