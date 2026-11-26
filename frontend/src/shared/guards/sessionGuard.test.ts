import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { refresh } from '../../auth';
import { request } from '../api/http';
import { session } from '../auth/session';
import {
  consumeReturnPath,
  DEFAULT_POST_LOGIN_PATH,
  redirectToLogin,
  rememberReturnPath,
  requireSession,
} from './sessionGuard';

vi.mock('../../auth', () => ({
  login: vi.fn(),
  refresh: vi.fn(),
  logout: vi.fn(),
}));
vi.mock('../api/http', () => ({ request: vi.fn() }));

const refreshMock = vi.mocked(refresh);
const requestMock = vi.mocked(request);

beforeEach(() => {
  vi.clearAllMocks();
  session.clear();
  sessionStorage.clear();
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('requireSession', () => {
  it('restaura la sesión desde la cookie cuando no hay token en memoria', async () => {
    refreshMock.mockResolvedValue({ accessToken: 'restored', expiresIn: 900 });
    requestMock.mockResolvedValue({ id: 'u1' });

    expect(await requireSession()).toBe(true);
    expect(refreshMock).toHaveBeenCalledTimes(1);
    expect(session.getAccessToken()).toBe('restored');
    expect(requestMock).toHaveBeenCalledWith('/api/auth/me');
  });

  it('no refresca si ya hay un token válido en memoria', async () => {
    session.set({ accessToken: 'in-memory', expiresIn: 900 });
    requestMock.mockResolvedValue({ id: 'u1' });

    expect(await requireSession()).toBe(true);
    expect(refreshMock).not.toHaveBeenCalled();
    expect(requestMock).toHaveBeenCalledWith('/api/auth/me');
  });

  it('sin cookie de refresh devuelve false y no consulta /me', async () => {
    refreshMock.mockRejectedValue(new Error('sin cookie de refresh'));

    expect(await requireSession()).toBe(false);
    expect(requestMock).not.toHaveBeenCalled();
    expect(session.hasSession()).toBe(false);
  });

  it('token rechazado por /me limpia la sesión', async () => {
    session.set({ accessToken: 'invalido', expiresIn: 900 });
    requestMock.mockRejectedValue(new Error('401'));

    expect(await requireSession()).toBe(false);
    expect(session.hasSession()).toBe(false);
    expect(refreshMock).not.toHaveBeenCalled();
  });

  it('token restaurado pero rechazado por /me también limpia la sesión', async () => {
    refreshMock.mockResolvedValue({ accessToken: 'stale', expiresIn: 900 });
    requestMock.mockRejectedValue(new Error('401'));

    expect(await requireSession()).toBe(false);
    expect(session.hasSession()).toBe(false);
    expect(refreshMock).toHaveBeenCalledTimes(1);
  });
});

describe('ruta de retorno post-login', () => {
  it('recuerda la ruta solicitada y la consume una sola vez', () => {
    rememberReturnPath('/audit');

    expect(sessionStorage.getItem('returnTo')).toBe('/audit');
    expect(consumeReturnPath()).toBe('/audit');
    expect(consumeReturnPath()).toBe(DEFAULT_POST_LOGIN_PATH);
  });

  it('ignora destinos externos', () => {
    rememberReturnPath('https://ejemplo-malicioso.test');

    expect(consumeReturnPath()).toBe(DEFAULT_POST_LOGIN_PATH);
  });
});

describe('redirectToLogin', () => {
  it('navega a la vista de login', () => {
    const location = { href: 'http://localhost/' };
    vi.stubGlobal('window', { location });

    redirectToLogin();

    expect(location.href).toBe('/login');
  });
});
