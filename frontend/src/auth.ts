import { type AccessResponse } from './shared/auth/session';

export type { AccessResponse };

async function sessionRequest(
  operation: 'login' | 'refresh' | 'logout',
  body?: { email: string; password: string },
): Promise<Response> {
  const base = import.meta.env.DEV ? (import.meta.env.VITE_API_ORIGIN ?? '') : '';
  const response = await fetch(`${base}/api/auth/${operation}`, {
    method: 'POST',
    credentials: 'include',
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!response.ok) {
    throw new Error(`La operación de sesión respondió ${response.status}`);
  }
  return response;
}

export async function login(email: string, password: string): Promise<AccessResponse> {
  return (await sessionRequest('login', { email, password })).json();
}

export async function refresh(): Promise<AccessResponse> {
  return (await sessionRequest('refresh')).json();
}

export async function logout(): Promise<void> {
  await sessionRequest('logout');
}
