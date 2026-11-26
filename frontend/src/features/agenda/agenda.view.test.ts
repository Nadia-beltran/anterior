import { beforeEach, describe, expect, it, vi } from 'vitest';
import { request } from '../../shared/api/http';
import { ProblemDetailError } from '../../shared/api/problem';
import { buildQuery, rangeForDay, rangeForWeek } from './agenda.adapter';
import type { AgendaAppointment, AgendaResponse, AvailabilityResponse, AvailabilitySlot } from './agenda.types';
import { renderAgenda } from './agenda.view';

vi.mock('../../shared/api/http', () => ({
  request: vi.fn(),
}));

const requestMock = vi.mocked(request);
const TIMEZONE = 'America/Argentina/Buenos_Aires';
const RANGE = rangeForDay('2026-11-26');
const NO_SLOTS: AvailabilityResponse = { timezone: TIMEZONE, slots: [] };

type RequiredAppointmentFields = Pick<AgendaAppointment, 'id' | 'patientId' | 'startLocal' | 'endLocal' | 'status'>;

function appointment(overrides: RequiredAppointmentFields & Partial<AgendaAppointment>): AgendaAppointment {
  return {
    chairId: 'sillon-1',
    serviceId: 'srv-2',
    startAt: '2026-11-26T12:00:00Z',
    endAt: '2026-11-26T12:45:00Z',
    ...overrides,
  };
}

function agendaResponse(groups: AgendaResponse['groups']): AgendaResponse {
  return { timezone: TIMEZONE, groups };
}

function mockApi(agenda: AgendaResponse, slots: AvailabilityResponse = NO_SLOTS): void {
  requestMock.mockImplementation(async (path: string) => {
    if (path.startsWith('/api/agenda?')) return agenda;
    if (path.startsWith('/api/appointments/availability?')) return slots;
    if (path.startsWith('/api/appointments/')) return {};
    throw new Error(`Ruta inesperada: ${path}`);
  });
}

async function renderView(agenda: AgendaResponse, slots?: AvailabilityResponse): Promise<HTMLElement> {
  mockApi(agenda, slots);
  const container = document.createElement('div');
  document.body.appendChild(container);
  await renderAgenda(container, { anchorDate: '2026-11-26' });
  return container;
}

beforeEach(() => {
  vi.clearAllMocks();
  document.body.replaceChildren();
});

describe('renderAgenda', () => {
  it('renderiza ambos profesionales con horario local, duración, prestación y badge', async () => {
    const container = await renderView(agendaResponse([
      {
        professionalId: 'prof-1',
        appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:45', status: 'confirmed' })],
      },
      {
        professionalId: 'prof-2',
        appointments: [appointment({ id: 't2', patientId: 'pac-2', startLocal: '2026-11-26T11:00', endLocal: '2026-11-26T11:30', status: 'CONFIRMED' })],
      },
    ]));

    expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', RANGE, {}));
    expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/appointments/availability', RANGE, { durationMinutes: 30 }));
    expect(container.querySelectorAll('.pro-group')).toHaveLength(2);
    expect(container.textContent).toContain('Profesional prof-1');
    expect(container.textContent).toContain('Profesional prof-2');
    expect(container.textContent).toContain('09:00 – 09:45');
    expect(container.textContent).toContain('45 min');
    expect(container.textContent).toContain('pac-1');
    expect(container.textContent).toContain('srv-2');
    expect(container.textContent).toContain('sillon-1');
    expect(container.querySelector('[data-status="CONFIRMED"]')?.textContent).toContain('Confirmado');
  });

  it('expone badges con texto y controles con nombre accesible', async () => {
    const container = await renderView(agendaResponse([
      { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:45', status: 'confirmed' })] },
    ]));

    const badge = container.querySelector<HTMLElement>('.agenda-status');
    expect(badge?.textContent?.trim()).toBe('Confirmado');
    const buttons = [...container.querySelectorAll('button')];
    expect(buttons.length).toBeGreaterThan(0);
    for (const item of buttons) expect(item.textContent?.trim().length).toBeGreaterThan(0);
    expect(container.querySelector('[role="group"][aria-label="Vista de agenda"]')).not.toBeNull();
  });

  it('oculta los turnos CANCELLED por defecto', async () => {
    const container = await renderView(agendaResponse([
      {
        professionalId: 'prof-1',
        appointments: [
          appointment({ id: 't-cancelado', patientId: 'pac-cancelado', startLocal: '2026-11-26T08:00', endLocal: '2026-11-26T08:30', status: 'CANCELLED' }),
          appointment({ id: 't-activo', patientId: 'pac-activo', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' }),
        ],
      },
    ]));

    expect(container.querySelectorAll('.agenda-row')).toHaveLength(1);
    expect(container.textContent).toContain('pac-activo');
    expect(container.textContent).not.toContain('pac-cancelado');
    expect(container.querySelector('[data-status="CANCELLED"]')).toBeNull();
  });

  it('muestra emptyState cuando groups está vacío', async () => {
    const container = await renderView(agendaResponse([]));

    expect(container.querySelector('[role="status"]')?.textContent).toBe('Sin turnos para el período');
    expect(container.querySelector('.agenda')).toBeNull();
  });

  it('reintenta la misma consulta tras un error conservando filtros', async () => {
    const agenda = agendaResponse([
      { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' })] },
    ]);
    requestMock.mockRejectedValueOnce(new Error('falló la red'));
    const container = document.createElement('div');
    document.body.appendChild(container);
    await renderAgenda(container, { anchorDate: '2026-11-26' });

    const retry = container.querySelector<HTMLButtonElement>('[data-action="retry"]');
    expect(retry).not.toBeNull();
    mockApi(agenda, NO_SLOTS);
    retry?.click();

    await vi.waitFor(() => {
      expect(container.querySelector('[role="alert"]')).toBeNull();
      expect(container.textContent).toContain('pac-1');
    });
    expect(requestMock).toHaveBeenCalledTimes(4);
  });

  it('muestra errorState cuando falla la request', async () => {
    requestMock.mockRejectedValue(new Error('falló la red'));
    const container = document.createElement('div');
    document.body.appendChild(container);

    await renderAgenda(container, { anchorDate: '2026-11-26' });

    expect(container.querySelector('[role="alert"]')?.textContent).toContain('No se pudo cargar la agenda');
    expect(container.querySelector('.agenda')).toBeNull();
  });

  it('muestra los slots libres con horario local y duración del intervalo', async () => {
    const slots: AvailabilitySlot[] = [
      { startAt: '2026-11-26T14:00:00Z', endAt: '2026-11-26T14:30:00Z', startLocal: '2026-11-26T11:00', endLocal: '2026-11-26T11:30' },
      { startAt: '2026-11-26T18:00:00Z', endAt: '2026-11-26T18:45:00Z', startLocal: '2026-11-26T15:00', endLocal: '2026-11-26T15:45' },
    ];
    const container = await renderView(agendaResponse([
      { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' })] },
    ]), { timezone: TIMEZONE, slots });

    expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/appointments/availability', RANGE, { durationMinutes: 30 }));
    const free = container.querySelectorAll('.slot-free');
    expect(free).toHaveLength(2);
    expect(free[0]?.textContent).toContain('Libre');
    expect(free[0]?.textContent).toContain('11:00 – 11:30');
    expect(free[0]?.textContent).toContain('30 min');
    expect(free[1]?.textContent).toContain('45 min');
  });

  it('no muestra bloque libre cuando availability responde vacío', async () => {
    const container = await renderView(agendaResponse([
      { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' })] },
    ]));

    expect(container.querySelector('.slot-free')).toBeNull();
  });

  it('un group sin appointments renderiza su encabezado sin filas', async () => {
    const container = await renderView(agendaResponse([{ professionalId: 'prof-sin-turnos', appointments: [] }]));

    expect(container.textContent).toContain('Profesional prof-sin-turnos');
    expect(container.querySelectorAll('.agenda-row')).toHaveLength(0);
    expect(container.querySelector('[role="status"]')).toBeNull();
  });
});

describe('formulario de alta', () => {
  function fillCreateForm(container: HTMLElement, values: Record<string, string>): void {
    for (const [id, value] of Object.entries(values)) {
      const input = container.querySelector<HTMLInputElement | HTMLSelectElement>(`#${id}`);
      expect(input).not.toBeNull();
      if (input) {
        input.value = value;
        input.dispatchEvent(new Event('input', { bubbles: true }));
        input.dispatchEvent(new Event('change', { bubbles: true }));
      }
    }
  }

  it('envía exactamente patientId, serviceId, professionalId, chairId y startAt convertido', async () => {
    const container = await renderView(agendaResponse([]));
    container.querySelector<HTMLButtonElement>('[data-action="new"]')?.click();
    fillCreateForm(container, {
      'create-patient': 'pac-1',
      'create-service': 'srv-2',
      'create-professional': 'prof-1',
      'create-chair': 'sillon-1',
      'create-start': '2026-11-26T09:00',
    });

    container.querySelector<HTMLButtonElement>('[data-action="create-submit"]')?.click();

    await vi.waitFor(() => {
      const post = requestMock.mock.calls.find((call) => call[0] === '/api/appointments');
      expect(post).toBeDefined();
      expect(post?.[1]).toMatchObject({ method: 'POST' });
      expect(JSON.parse(String(post?.[1]?.body))).toEqual({
        patientId: 'pac-1',
        serviceId: 'srv-2',
        professionalId: 'prof-1',
        chairId: 'sillon-1',
        startAt: '2026-11-26T12:00:00.000Z',
      });
    });
  });

  it('bloquea el envío y explica el campo faltante', async () => {
    const container = await renderView(agendaResponse([]));
    container.querySelector<HTMLButtonElement>('[data-action="new"]')?.click();
    fillCreateForm(container, {
      'create-service': 'srv-2',
      'create-professional': 'prof-1',
      'create-chair': 'sillon-1',
      'create-start': '2026-11-26T09:00',
    });

    container.querySelector<HTMLButtonElement>('[data-action="create-submit"]')?.click();

    expect(container.textContent).toContain('patientId requerido');
    expect(requestMock.mock.calls.some((call) => call[0] === '/api/appointments')).toBe(false);
  });
});

describe('reprogramación', () => {
  const agendaConTurno = agendaResponse([
    { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' })] },
  ]);

  it('envía newStartAt, professionalId y chairId y recarga la agenda', async () => {
    const container = await renderView(agendaConTurno);
    container.querySelector<HTMLButtonElement>('[data-action="reschedule"][data-id="t1"]')?.click();
    const start = container.querySelector<HTMLInputElement>('#reschedule-start');
    const professional = container.querySelector<HTMLInputElement>('#reschedule-professional');
    const chair = container.querySelector<HTMLInputElement>('#reschedule-chair');
    expect(start).not.toBeNull();
    expect(professional).not.toBeNull();
    expect(chair).not.toBeNull();
    if (start) start.value = '2026-11-26T10:00';
    if (professional) professional.value = 'prof-2';
    if (chair) chair.value = 'sillon-2';

    container.querySelector<HTMLButtonElement>('[data-action="reschedule-submit"]')?.click();

    await vi.waitFor(() => {
      const post = requestMock.mock.calls.find((call) => call[0] === '/api/appointments/t1/reschedule');
      expect(post).toBeDefined();
      expect(post?.[1]?.method).toBe('POST');
      expect(JSON.parse(String(post?.[1]?.body))).toEqual({
        newStartAt: '2026-11-26T13:00:00.000Z',
        professionalId: 'prof-2',
        chairId: 'sillon-2',
      });
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', RANGE, {}));
    });
  });

  it('cancela el diálogo sin emitir request de reprogramación', async () => {
    const container = await renderView(agendaConTurno);
    container.querySelector<HTMLButtonElement>('[data-action="reschedule"][data-id="t1"]')?.click();
    requestMock.mockClear();

    container.querySelector<HTMLButtonElement>('[data-action="cancel-dialog"]')?.click();

    expect(requestMock).not.toHaveBeenCalled();
    expect(container.querySelector('#reschedule-start')).toBeNull();
  });
});

describe('cancelación', () => {
  const agendaConTurno = agendaResponse([
    { professionalId: 'prof-1', appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:30', status: 'CONFIRMED' })] },
  ]);

  it('exige motivo y bloquea el envío sin reason', async () => {
    const container = await renderView(agendaConTurno);
    container.querySelector<HTMLButtonElement>('[data-action="cancel"][data-id="t1"]')?.click();

    container.querySelector<HTMLButtonElement>('[data-action="cancel-submit"]')?.click();

    expect(container.textContent).toContain('Motivo de cancelación requerido');
    expect(requestMock.mock.calls.some((call) => call[0] === '/api/appointments/t1/cancel')).toBe(false);
  });

  it('muestra el detail recibido y mantiene el turno visible cuando falla fuera de plazo', async () => {
    const container = await renderView(agendaConTurno);
    container.querySelector<HTMLButtonElement>('[data-action="cancel"][data-id="t1"]')?.click();
    const reason = container.querySelector<HTMLInputElement>('#cancel-reason');
    expect(reason).not.toBeNull();
    if (reason) reason.value = 'Conflicto de agenda';

    requestMock.mockRejectedValueOnce(new ProblemDetailError({
      status: 422,
      title: 'Regla de negocio',
      detail: 'No se puede cancelar fuera del plazo permitido',
    }));
    container.querySelector<HTMLButtonElement>('[data-action="cancel-submit"]')?.click();

    await vi.waitFor(() => {
      expect(container.textContent).toContain('No se puede cancelar fuera del plazo permitido');
      expect(container.textContent).toContain('pac-1');
    });
    const post = requestMock.mock.calls.find((call) => call[0] === '/api/appointments/t1/cancel');
    expect(JSON.parse(String(post?.[1]?.body))).toEqual({ reason: 'Conflicto de agenda' });
  });
});

describe('navegación y filtros', () => {
  const agendaConDosProfesionales = agendaResponse([
    {
      professionalId: 'prof-1',
      appointments: [appointment({ id: 't1', patientId: 'pac-1', startLocal: '2026-11-26T09:00', endLocal: '2026-11-26T09:45', status: 'CONFIRMED' })],
    },
    {
      professionalId: 'prof-2',
      appointments: [appointment({ id: 't2', patientId: 'pac-2', chairId: 'sillon-2', startLocal: '2026-11-26T11:00', endLocal: '2026-11-26T11:30', status: 'SCHEDULED' })],
    },
  ]);

  it('avanza y retrocede el día recalculando from/to', async () => {
    const container = await renderView(agendaConDosProfesionales);

    container.querySelector<HTMLButtonElement>('[data-action="next"]')?.click();
    await vi.waitFor(() => {
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', rangeForDay('2026-11-27'), {}));
    });

    container.querySelector<HTMLButtonElement>('[data-action="prev"]')?.click();
    await vi.waitFor(() => {
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', rangeForDay('2026-11-26'), {}));
    });
  });

  it('cambia a vista semanal con el rango lunes→domingo', async () => {
    const container = await renderView(agendaConDosProfesionales);

    container.querySelector<HTMLButtonElement>('[data-action="mode-week"]')?.click();

    await vi.waitFor(() => {
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', rangeForWeek('2026-11-23'), {}));
      expect(container.querySelector('h1')?.textContent).toBe('Agenda semanal');
    });
  });

  it('muestra siete días con turnos agrupados por profesional dentro de cada día', async () => {
    const weekAgenda = agendaResponse([
      {
        professionalId: 'prof-1',
        appointments: [
          appointment({ id: 't-lun', patientId: 'pac-lun', startLocal: '2026-11-23T09:00', endLocal: '2026-11-23T09:45', status: 'CONFIRMED' }),
          appointment({ id: 't-mie', patientId: 'pac-mie', startLocal: '2026-11-25T10:00', endLocal: '2026-11-25T10:30', status: 'SCHEDULED' }),
        ],
      },
      {
        professionalId: 'prof-2',
        appointments: [
          appointment({ id: 't-lun-2', patientId: 'pac-lun-2', startLocal: '2026-11-23T11:00', endLocal: '2026-11-23T11:30', status: 'SCHEDULED' }),
        ],
      },
    ]);
    const container = await renderView(weekAgenda);

    container.querySelector<HTMLButtonElement>('[data-action="mode-week"]')?.click();

    await vi.waitFor(() => {
      const days = container.querySelectorAll('.week-day');
      expect(days).toHaveLength(7);
      const monday = days[0];
      expect(monday?.textContent).toContain('Profesional prof-1');
      expect(monday?.textContent).toContain('Profesional prof-2');
      expect(days[1]?.querySelectorAll('.agenda-row')).toHaveLength(0);
      expect(container.textContent).toContain('pac-mie');
    });
  });

  it('envía profesional y sillón como filtros y oculta los otros turnos', async () => {
    const container = await renderView(agendaConDosProfesionales);
    const professional = container.querySelector<HTMLSelectElement>('#agenda-profesional');
    const chair = container.querySelector<HTMLSelectElement>('#agenda-sillon');
    expect(professional).not.toBeNull();
    expect(chair).not.toBeNull();

    if (professional) {
      professional.value = 'prof-2';
      professional.dispatchEvent(new Event('change', { bubbles: true }));
    }
    await vi.waitFor(() => {
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', RANGE, { professionalId: 'prof-2' }));
      expect(container.textContent).not.toContain('Profesional prof-1');
    });

    if (chair) {
      chair.value = 'sillon-2';
      chair.dispatchEvent(new Event('change', { bubbles: true }));
    }
    await vi.waitFor(() => {
      expect(requestMock).toHaveBeenCalledWith(buildQuery('/api/agenda', RANGE, { professionalId: 'prof-2', chairId: 'sillon-2' }));
    });
  });
});
