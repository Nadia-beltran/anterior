import { describe, expect, it } from 'vitest';
import {
  appointmentDuration,
  slotDuration,
  localDateTimeToInstant,
  rangeForDay,
  rangeForWeek,
  buildQuery,
} from './agenda.adapter';

describe('duración informada por el intervalo', () => {
  it('calcula 45 minutos desde startAt/endAt sin usar serviceId', () => {
    expect(appointmentDuration({
      startAt: '2026-11-26T12:00:00Z',
      endAt: '2026-11-26T12:45:00Z',
      startLocal: '2026-11-26T09:00',
      endLocal: '2026-11-26T09:45',
      serviceId: 'srv-4',
    })).toBe(45);
  });

  it('calcula 30 minutos para otro turno', () => {
    expect(appointmentDuration({
      startAt: '2026-11-26T18:00:00Z',
      endAt: '2026-11-26T18:30:00Z',
      startLocal: '2026-11-26T15:00',
      endLocal: '2026-11-26T15:30',
      serviceId: 'srv-1',
    })).toBe(30);
  });

  it('calcula la duración del slot desde horarios locales', () => {
    expect(slotDuration({
      startLocal: '2026-11-26T10:00',
      endLocal: '2026-11-26T10:45',
    })).toBe(45);
    expect(slotDuration({ startLocal: '2026-11-26T23:40', endLocal: '2026-11-27T00:10' })).toBe(30);
  });
});

describe('zona horaria de la clínica', () => {
  it('convierte datetime-local a instant ISO-8601 sin new Date(textoLocal)', () => {
    expect(localDateTimeToInstant('2026-11-26T09:00')).toBe('2026-11-26T12:00:00.000Z');
    expect(localDateTimeToInstant('2026-11-26T00:00')).toBe('2026-11-26T03:00:00.000Z');
  });

  it('calcula el rango del día con medianoche y cambio de día', () => {
    expect(rangeForDay('2026-11-26')).toEqual({
      from: '2026-11-26T03:00:00.000Z',
      to: '2026-11-27T02:59:00.000Z',
      fromLocalDate: '2026-11-26',
    });
    expect(rangeForDay('2026-12-01').to).toBe('2026-12-02T02:59:00.000Z');
  });

  it('calcula lunes 00:00 a domingo 23:59 para la semana', () => {
    expect(rangeForWeek('2026-11-23')).toEqual({
      from: '2026-11-23T03:00:00.000Z',
      to: '2026-11-30T02:59:00.000Z',
      fromLocalDate: '2026-11-23',
    });
  });
});

describe('constructor de query', () => {
  const range = rangeForDay('2026-11-26');
  const url = (extra: Record<string, string> = {}) =>
    `/api/agenda?${new URLSearchParams({ from: range.from, to: range.to, ...extra }).toString()}`;

  it('omite filtros cuando no hay selección', () => {
    expect(buildQuery('/api/agenda', range, {})).toBe(url());
  });

  it('incluye profesional y sillón cuando están presentes', () => {
    expect(buildQuery('/api/agenda', range, { professionalId: 'prof-1', chairId: 'sillon-1' }))
      .toBe(url({ professionalId: 'prof-1', chairId: 'sillon-1' }));
    expect(buildQuery('/api/agenda', range, { professionalId: 'prof-1' }))
      .toBe(url({ professionalId: 'prof-1' }));
  });

  it('reutiliza el helper para availability con durationMinutes', () => {
    const path = buildQuery('/api/appointments/availability', range, {
      professionalId: 'prof-1',
      chairId: 'sillon-1',
      durationMinutes: 45,
    });
    expect(path).toBe(
      `/api/appointments/availability?${new URLSearchParams({
        from: range.from,
        to: range.to,
        professionalId: 'prof-1',
        chairId: 'sillon-1',
        durationMinutes: '45',
      }).toString()}`,
    );
  });
});
