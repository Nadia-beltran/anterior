import { request } from '../../shared/api/http';
import { groupByProfessional, filterCancelled } from './agenda.logic';

export async function renderAgenda(container: HTMLElement): Promise<void> {
  container.innerHTML = '<p>Cargando agenda…</p>';
  try {
    const data = await request<any[]>('/api/agenda?from=&to=');
    const items = filterCancelled(data ?? []);
    const groups = groupByProfessional(items as any);
    container.innerHTML = '';
    const root = document.createElement('div');
    root.className = 'agenda';
    for (const [prof, appts] of Object.entries(groups)) {
      const section = document.createElement('section');
      const h = document.createElement('h3');
      h.textContent = `Profesional ${prof}`;
      section.appendChild(h);
      for (const a of appts) {
        const row = document.createElement('div');
        row.className = 'agenda-row';
        row.textContent = `${a.startAt} – ${a.endAt} (sillón ${a.chairId})`;
        section.appendChild(row);
      }
      root.appendChild(section);
    }
    container.appendChild(root);
  } catch (e) {
    container.innerHTML = '<p>Error al cargar agenda</p>';
  }
}
