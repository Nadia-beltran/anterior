import { describe, it, expect } from 'vitest';
import {
  validateServiceDuration,
  isDuplicateChairName,
  filterAuditEvents,
  affectedAppointmentsForBlock,
} from './admin.logic';

describe('validateServiceDuration', () => {
  it('accepts 5..480', () => {
    expect(validateServiceDuration(5)).toBeNull();
    expect(validateServiceDuration(480)).toBeNull();
    expect(validateServiceDuration(30)).toBeNull();
  });
  it('rejects out of range', () => {
    expect(validateServiceDuration(4)).not.toBeNull();
    expect(validateServiceDuration(481)).not.toBeNull();
    expect(validateServiceDuration(0)).not.toBeNull();
  });
});

describe('isDuplicateChairName', () => {
  it('detects duplicate case-insensitive within clinic', () => {
    const chairs = [{ id: '1', name: 'Sillón 1', clinicId: 'c1' }];
    expect(isDuplicateChairName(chairs, 'sillón 1', 'c1')).toBe(true);
    expect(isDuplicateChairName(chairs, 'Sillón 2', 'c1')).toBe(false);
    expect(isDuplicateChairName(chairs, 'Sillón 1', 'c2')).toBe(false);
  });
});

describe('filterAuditEvents', () => {
  const events = [
    { id: '1', entity: 'Appointment', action: 'create', at: '2026-01-01' },
    { id: '2', entity: 'Patient', action: 'update', at: '2026-02-01' },
  ];
  it('filters by entity', () => {
    const r = filterAuditEvents(events, 'Appointment', null, null);
    expect(r).toHaveLength(1);
    expect(r[0].id).toBe('1');
  });
  it('filters by range', () => {
    const r = filterAuditEvents(events, null, '2026-01-15', null);
    expect(r).toHaveLength(1);
    expect(r[0].id).toBe('2');
  });
});

describe('affectedAppointmentsForBlock', () => {
  it('lists overlapping appointments', () => {
    const appts = [
      { id: 'a', startAt: '2026-01-01T10:00', endAt: '2026-01-01T10:30' },
      { id: 'b', startAt: '2026-01-01T12:00', endAt: '2026-01-01T12:30' },
    ];
    const r = affectedAppointmentsForBlock(appts, '2026-01-01T10:15', '2026-01-01T10:45');
    expect(r).toHaveLength(1);
    expect(r[0].id).toBe('a');
  });
});