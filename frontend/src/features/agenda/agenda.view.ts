import { request } from '../../shared/api/http';
import { emptyState, errorState, loadingState } from '../../shared/ui/states';
import { filterCancelled } from './agenda.logic';
import type { AgendaResponse, ProfessionalAgenda } from './agenda.types';

const AGENDA_PATH = '/api/agenda?from=&to=';

function visibleAppointments(group: ProfessionalAgenda) {
  const candidates = group.appointments.map((appointment) => ({
    id: appointment.id,
    professionalId: group.professionalId,
    chairId: appointment.chairId,
    startAt: appointment.startAt,
    endAt: appointment.endAt,
    status: appointment.status.toLowerCase(),
  }));
  const visibleIds = new Set(filterCancelled(candidates).map((candidate) => candidate.id));
  return group.appointments.filter((appointment) => visibleIds.has(appointment.id));
}

export async function renderAgenda(container: HTMLElement): Promise<void> {
  container.replaceChildren(loadingState('Cargando agenda…'));
  try {
    const data = await request<AgendaResponse>(AGENDA_PATH);
    if (data.groups.length === 0) {
      container.replaceChildren(emptyState('Sin turnos para el período'));
      return;
    }

    const root = document.createElement('div');
    root.className = 'agenda';
    for (const group of data.groups) {
      const section = document.createElement('section');
      const heading = document.createElement('h3');
      heading.textContent = `Profesional ${group.professionalId}`;
      section.appendChild(heading);

      for (const appointment of visibleAppointments(group)) {
        const row = document.createElement('div');
        row.className = 'agenda-row';
        row.textContent = `${appointment.startLocal} – ${appointment.endLocal} · Sillón ${appointment.chairId} · Paciente ${appointment.patientId}`;
        const badge = document.createElement('span');
        badge.className = 'agenda-status';
        badge.dataset.status = appointment.status;
        badge.textContent = appointment.status;
        row.appendChild(badge);
        section.appendChild(row);
      }
      root.appendChild(section);
    }
    container.replaceChildren(root);
  } catch {
    container.replaceChildren(errorState('No se pudo cargar la agenda. Intente nuevamente.'));
  }
}
