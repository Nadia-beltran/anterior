import { describe, it, expect } from 'vitest';
import { formatDate } from './date';

describe('formatDate', () => {
  it('formats UTC instant to Argentina time', () => {
    expect(formatDate('2026-11-24T13:30:00Z')).toBe('mar 24 nov, 10:30');
  });
});
