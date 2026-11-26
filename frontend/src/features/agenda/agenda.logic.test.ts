import { describe, it, expect } from 'vitest';
import { groupByProfessional, filterCancelled, validateCreateForm, parseConflict } from './agenda.logic';

describe('groupByProfessional', () => {
  it('agrupa y ordena por startAt', () => {
    const appts = [
      { id: '1', professionalId: 'p1', chairId: 'c1', startAt: '2026-01-01T10:00:00Z', endAt: 'x', status: 'scheduled' },
      { id: '2', professionalId: 'p1', chairId: 'c1', startAt: '2026-01-01T09:00:00Z', endAt: 'x', status: 'scheduled' },
      { id: '3', professionalId: 'p2', chairId: 'c2', startAt: '2026-01-01T11:00:00Z', endAt: 'x', status: 'scheduled' },
    ] as any;
    const g = groupByProfessional(appts);
    expect(g.p1.map((a: any) => a.id)).toEqual(['2', '1']);
    expect(g.p2.map((a: any) => a.id)).toEqual(['3']);
  });
});

describe('filterCancelled', () => {
  it('oculta cancelados por defecto', () => {
    const appts = [{ status: 'scheduled' }, { status: 'cancelled' }] as any;
    expect(filterCancelled(appts)).toHaveLength(1);
  });
  it('muestra cancelados si showCancelled', () => {
    const appts = [{ status: 'scheduled' }, { status: 'cancelled' }] as any;
    expect(filterCancelled(appts, true)).toHaveLength(2);
  });
});

describe('validateCreateForm', () => {
  it('sin errores cuando válido', () => {
    expect(validateCreateForm({ patientId: 'p', professionalId: 'pr', chairId: 'c', serviceId: 's', startAt: '2026-01-01T10:00', durationMinutes: 30 })).toEqual([]);
  });
  it('errores cuando faltan campos', () => {
    const errs = validateCreateForm({ patientId: '', professionalId: '', chairId: '', serviceId: '', startAt: '', durationMinutes: 0 });
    expect(errs.length).toBeGreaterThan(0);
  });
});

describe('parseConflict', () => {
  it('parsea detail y alternatives', () => {
    const r = parseConflict({ detail: 'ocupado', alternatives: [{ startAt: '2026-01-01T11:00' }] });
    expect(r.message).toBe('ocupado');
    expect(r.alternatives).toHaveLength(1);
  });
  it('fallback sin alternatives', () => {
    const r = parseConflict({});
    expect(r.alternatives).toEqual([]);
  });
});
