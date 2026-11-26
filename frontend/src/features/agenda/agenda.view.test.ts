import { beforeEach, describe, expect, it, vi } from 'vitest';
import { request } from '../../shared/api/http';
import { renderAgenda } from './agenda.view';

vi.mock('../../shared/api/http', () => ({
  request: vi.fn(),
}));

const requestMock = vi.mocked(request);

function appointment(overrides: {
  id: string;
  patientId: string;
  startLocal: string;
  endLocal: string;
  status: string;
}) {
  return {
    id: overrides.id,
    patientId: overrides.patientId,
    chairId: 'sillon-1',
    serviceId: 'servicio-1',
    startAt: '2026-01-01T09:00:00Z',
    endAt: '2026-01-01T09:30:00Z',
    startLocal: overrides.startLocal,
    endLocal: overrides.endLocal,
    status: overrides.status,
  };
}

function makeView(): HTMLElement {
  const container = document.createElement('div');
  document.body.appendChild(container);
  return container;
}

beforeEach(() => {
  vi.clearAllMocks();
  document.body.replaceChildren();
});

describe('renderAgenda', () => {
  it('renderiza ambos profesionales usando los horarios locales', async () => {
    requestMock.mockResolvedValue({
      timezone: 'America/Argentina/Buenos_Aires',
      groups: [
        {
          professionalId: 'prof-1',
          appointments: [
            appointment({ id: 't1', patientId: 'pac-1', startLocal: '09:00', endLocal: '09:30', status: 'CONFIRMED' }),
          ],
        },
        {
          professionalId: 'prof-2',
          appointments: [
            appointment({ id: 't2', patientId: 'pac-2', startLocal: '11:00', endLocal: '11:30', status: 'CONFIRMED' }),
          ],
        },
      ],
    });
    const container = makeView();

    await renderAgenda(container);

    expect(requestMock).toHaveBeenCalledWith('/api/agenda?from=&to=');
    expect(container.querySelectorAll('h3')).toHaveLength(2);
    expect(container.textContent).toContain('Profesional prof-1');
    expect(container.textContent).toContain('Profesional prof-2');
    expect(container.textContent).toContain('09:00 – 09:30');
    expect(container.textContent).toContain('11:00 – 11:30');
    expect(container.textContent).toContain('sillon-1');
    expect(container.textContent).toContain('pac-1');
    expect(container.querySelector('[data-status="CONFIRMED"]')).not.toBeNull();
  });

  it('oculta los turnos CANCELLED por defecto', async () => {
    requestMock.mockResolvedValue({
      timezone: 'America/Argentina/Buenos_Aires',
      groups: [
        {
          professionalId: 'prof-1',
          appointments: [
            appointment({ id: 't-cancelado', patientId: 'pac-cancelado', startLocal: '08:00', endLocal: '08:30', status: 'CANCELLED' }),
            appointment({ id: 't-activo', patientId: 'pac-activo', startLocal: '09:00', endLocal: '09:30', status: 'CONFIRMED' }),
          ],
        },
      ],
    });
    const container = makeView();

    await renderAgenda(container);

    expect(container.querySelectorAll('.agenda-row')).toHaveLength(1);
    expect(container.textContent).toContain('pac-activo');
    expect(container.textContent).not.toContain('pac-cancelado');
    expect(container.querySelector('[data-status="CANCELLED"]')).toBeNull();
  });

  it('muestra emptyState cuando groups está vacío', async () => {
    requestMock.mockResolvedValue({
      timezone: 'America/Argentina/Buenos_Aires',
      groups: [],
    });
    const container = makeView();

    await renderAgenda(container);

    const empty = container.querySelector('[role="status"]');
    expect(empty?.textContent).toBe('Sin turnos para el período');
    expect(container.querySelector('.agenda')).toBeNull();
  });

  it('muestra errorState cuando falla la request', async () => {
    requestMock.mockRejectedValue(new Error('falló la red'));
    const container = makeView();

    await renderAgenda(container);

    const alert = container.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('No se pudo cargar la agenda');
    expect(container.querySelector('.agenda')).toBeNull();
  });

  it('un group sin appointments renderiza su encabezado sin filas', async () => {
    requestMock.mockResolvedValue({
      timezone: 'America/Argentina/Buenos_Aires',
      groups: [{ professionalId: 'prof-sin-turnos', appointments: [] }],
    });
    const container = makeView();

    await renderAgenda(container);

    expect(container.textContent).toContain('Profesional prof-sin-turnos');
    expect(container.querySelectorAll('.agenda-row')).toHaveLength(0);
    expect(container.querySelector('[role="status"]')).toBeNull();
  });
});
