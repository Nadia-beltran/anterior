import { refresh } from '../../auth';
import { request } from '../api/http';
import { session } from '../auth/session';

export const DEFAULT_POST_LOGIN_PATH = '/agenda';

const RETURN_PATH_KEY = 'returnTo';

function isInternalPath(path: string): boolean {
  return path.startsWith('/') && !path.startsWith('//');
}

export async function requireSession(): Promise<boolean> {
  if (!session.hasSession()) {
    try {
      session.set(await refresh());
    } catch {
      session.clear();
      return false;
    }
  }

  try {
    await request('/api/auth/me');
    return true;
  } catch {
    session.clear();
    return false;
  }
}

export function rememberReturnPath(path: string): void {
  if (isInternalPath(path)) sessionStorage.setItem(RETURN_PATH_KEY, path);
}

export function consumeReturnPath(): string {
  const path = sessionStorage.getItem(RETURN_PATH_KEY);
  sessionStorage.removeItem(RETURN_PATH_KEY);
  return path !== null && isInternalPath(path) ? path : DEFAULT_POST_LOGIN_PATH;
}

export function redirectToLogin(): void {
  window.location.href = '/login';
}
