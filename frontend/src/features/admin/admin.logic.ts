export function validateServiceDuration(minutes: number): string | null {
  if (!Number.isFinite(minutes) || minutes < 5 || minutes > 480) {
    return 'La duración debe estar entre 5 y 480 minutos';
  }
  return null;
}

export interface Chair {
  id: string;
  name: string;
  clinicId: string;
}

export function isDuplicateChairName(
  chairs: Chair[],
  name: string,
  clinicId: string,
): boolean {
  const norm = name.trim().toLowerCase();
  return chairs.some(
    (c) => c.clinicId === clinicId && c.name.trim().toLowerCase() === norm,
  );
}

export interface AuditEvent {
  id: string;
  entity: string;
  action: string;
  at: string;
}

export function filterAuditEvents(
  events: AuditEvent[],
  entity: string | null,
  from: string | null,
  to: string | null,
): AuditEvent[] {
  return events.filter((e) => {
    if (entity && e.entity !== entity) return false;
    if (from && e.at < from) return false;
    if (to && e.at > to) return false;
    return true;
  });
}

export function affectedAppointmentsForBlock(
  appointments: { id: string; startAt: string; endAt: string }[],
  blockStart: string,
  blockEnd: string,
): { id: string; startAt: string; endAt: string }[] {
  return appointments.filter((a) => a.startAt < blockEnd && a.endAt > blockStart);
}