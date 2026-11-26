import { filterAuditEvents } from './admin.logic';

export async function renderAudit(container: HTMLElement): Promise<void> {
  container.innerHTML = '';
  const root = document.createElement('div');
  root.className = 'audit';
  const h = document.createElement('h2');
  h.textContent = 'Auditoría';
  root.appendChild(h);
  // placeholder data
  const events = [
    { id: '1', entity: 'Appointment', action: 'create', at: '2026-01-01' },
  ];
  const filtered = filterAuditEvents(events, null, null, null);
  for (const e of filtered) {
    const row = document.createElement('div');
    row.textContent = `${e.entity} - ${e.action} - ${e.at}`;
    root.appendChild(row);
  }
  container.appendChild(root);
}