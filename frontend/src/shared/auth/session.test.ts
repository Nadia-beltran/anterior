import { describe, it, expect } from 'vitest';
import { Session } from './session';

describe('Session', () => {
  it('stores token and expiry', () => {
    const s = new Session();
    s.set({ accessToken: 'abc', expiresIn: 3600 });
    expect(s.getAccessToken()).toBe('abc');
    expect(s.hasSession()).toBe(true);
    s.clear();
    expect(s.hasSession()).toBe(false);
  });
});
