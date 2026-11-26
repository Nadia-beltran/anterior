import { session, type AccessResponse } from '../auth/session';
import { refresh as doRefresh } from '../../auth';
import { parseProblem } from './problem';

const BASE = import.meta.env.DEV ? (import.meta.env.VITE_API_ORIGIN ?? '') : '';
const MARGIN_MS = 60_000;

let refreshPromise: Promise<AccessResponse> | null = null;

async function refresh(): Promise<AccessResponse> {
  if (refreshPromise) return refreshPromise;
  refreshPromise = (async () => {
    try {
      const r = await doRefresh();
      session.set(r);
      return r;
    } catch (e) {
      session.clear();
      window.location.href = '/login';
      throw e;
    } finally {
      refreshPromise = null;
    }
  })();
  return refreshPromise;
}

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  if (session.isExpiringSoon(MARGIN_MS) && session.hasSession()) {
    await refresh();
  }
  const exec = async (): Promise<Response> => {
    const token = session.getAccessToken();
    const headers = new Headers(init.headers);
    if (token) headers.set('Authorization', `Bearer ${token}`);
    return fetch(`${BASE}${path}`, {
      ...init,
      headers,
      credentials: 'include',
    });
  };

  let res = await exec();
  if (res.status === 401) {
    try {
      await refresh();
    } catch {
      throw new Error('session expired');
    }
    res = await exec();
  }

  if (!res.ok) {
    const problem = await parseProblem(res.clone());
    if (problem) throw problem;
    throw new Error(`Request failed: ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return (await res.json()) as T;
}
