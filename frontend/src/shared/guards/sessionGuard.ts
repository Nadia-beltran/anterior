import { session } from '../auth/session';
import { request } from '../api/http';

export async function requireSession(): Promise<boolean> {
  if (!session.hasSession()) return false;
  try {
    await request('/api/auth/me');
    return true;
  } catch {
    session.clear();
    return false;
  }
}

export function redirectToLogin(): void {
  window.location.href = '/login';
}
