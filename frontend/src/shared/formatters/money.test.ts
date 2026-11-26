import { describe, it, expect } from 'vitest';
import { formatMoney } from './money';

describe('formatMoney', () => {
  it('formats with thousands separator', () => {
    expect(formatMoney(12500)).toBe('ARS 12.500');
  });
});
