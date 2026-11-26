import { describe, it, expect } from 'vitest';
import {
  groupByProfessional,
  filterCancelled,
  normalizeStatus,
  statusLabel,
  validateCreateForm,
  parseConflict,
  type Appointment,
} from './agenda.logic';

describe('groupByProfessional', () => {
  it('agrupa y ordena por startAt', () => {
    const appts = [
      { id: '1', professionalId: 'p1', chairId: 'c1', startAt: '2026-01-01T10:00:00Z', endAt: 'x', status: 'scheduled' },
      { id: '2', professionalId: 'p1', chairId: 'c1', startAt: '2026-01-01T09:00:00Z', endAt: 'x', status: 'scheduled' },
      { id: '3', professionalId: 'p2', chairId: 'c2', startAt: '2026-01-01T11:00:00Z', endAt: 'x', status: 'scheduled' },
    ];
    const g = groupByProfessional(appts);
    expect(g.p1?.map((a) => a.id)).toEqual(['2', '1']);
    expect(g.p2?.map((a) => a.id)).toEqual(['3']);
  });
});

describe('filterCancelled', () => {
  it('oculta cancelados por defecto', () => {
    const appts = [{ status: 'scheduled' }, { status: 'cancelled' }] as Appointment[];
    expect(filterCancelled(appts)).toHaveLength(1);
  });
  it('muestra cancelados si showCancelled', () => {
    const appts = [{ status: 'scheduled' }, { status: 'cancelled' }] as Appointment[];
    expect(filterCancelled(appts, true)).toHaveLength(2);
  });
});

describe('normalización de estados', () => {
  const appts: Appointment[] = [
    { id: 't1', professionalId: 'prof-1', chairId: 'sillon-1', startAt: '2026-01-01T09:00:00Z', endAt: '2026-01-01T09:30:00Z', status: 'confirmed' },
    { id: 't2', professionalId: 'prof-1', chairId: 'sillon-1', startAt: '2026-01-01T10:00:00Z', endAt: '2026-01-01T10:30:00Z', status: 'cancelled' },
    { id: 't3', professionalId: 'prof-1', chairId: 'sillon-1', startAt: '2026-01-01T11:00:00Z', endAt: '2026-01-01T11:30:00Z', status: 'SCHEDULED' },
  ];

  it('normaliza a mayúsculas y oculta CANCELLED salvo filtro', () => {
    expect(normalizeStatus('confirmed')).toBe('CONFIRMED');
    expect(filterCancelled(appts).map((a) => a.id)).toEqual(['t1', 't3']);
    expect(filterCancelled(appts, true).map((a) => a.id)).toEqual(['t1', 't2', 't3']);
  });

  it('muestra texto de badge para CONFIRMED, SCHEDULED y NO_SHOW', () => {
    const estados = ['CONFIRMED', 'SCHEDULED', 'NO_SHOW'].map((status) => statusLabel(status));
    expect(estados).toEqual(['Confirmado', 'Programado', 'Ausente']);
    expect(statusLabel('cancelled')).toBe('Cancelado');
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
  it('muestra detail y permite reintento sin alternativas', () => {
    const r = parseConflict({ detail: 'ocupado', alternatives: [{ startAt: '2026-01-01T11:00' }] }, 422);
    expect(r).toEqual({ message: 'ocupado', retry: true, status: 422 });
    expect('alternatives' in r).toBe(false);
  });

  it('usa title o mensaje genérico y marca reintento solo para 422/409', () => {
    expect(parseConflict({ title: 'Conflicto' }, 409).message).toBe('Conflicto');
    expect(parseConflict({}, 409).message).toBe('Conflicto de turno');
    expect(parseConflict({}, 500).retry).toBe(false);
    expect(parseConflict({ detail: '' }, 422).message).toBe('Conflicto de turno');
  });
});
