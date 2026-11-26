export interface Appointment {
  id: string;
  professionalId: string;
  chairId: string;
  patientId?: string;
  startAt: string;
  endAt: string;
  status: string;
  reason?: string;
}

/** Único punto de normalización de estados del adaptador de agenda. */
export function normalizeStatus(status: string): string {
  return status.trim().toUpperCase();
}

const STATUS_LABELS: Readonly<Record<string, string>> = {
  SCHEDULED: 'Programado',
  CONFIRMED: 'Confirmado',
  IN_PROGRESS: 'En atención',
  COMPLETED: 'Atendido',
  CANCELLED: 'Cancelado',
  NO_SHOW: 'Ausente',
};

export function statusLabel(status: string): string {
  const normalized = normalizeStatus(status);
  return STATUS_LABELS[normalized] ?? normalized;
}

export function groupByProfessional<T extends Appointment>(appointments: T[]): Record<string, T[]> {
  const groups: Record<string, T[]> = {};
  for (const a of appointments) {
    (groups[a.professionalId] ??= []).push(a);
  }
  for (const k of Object.keys(groups)) {
    groups[k].sort((a, b) => a.startAt.localeCompare(b.startAt));
  }
  return groups;
}

export function filterCancelled<T extends Appointment>(appointments: T[], showCancelled = false): T[] {
  if (showCancelled) return appointments;
  return appointments.filter((a) => normalizeStatus(a.status) !== 'CANCELLED');
}

export interface CreateFormValues {
  patientId: string;
  professionalId: string;
  chairId: string;
  serviceId: string;
  startAt: string;
  durationMinutes: number;
}

export function validateCreateForm(v: CreateFormValues): string[] {
  const errors: string[] = [];
  if (!v.patientId) errors.push('patientId requerido');
  if (!v.professionalId) errors.push('professionalId requerido');
  if (!v.chairId) errors.push('chairId requerido');
  if (!v.serviceId) errors.push('serviceId requerido');
  if (!v.startAt) errors.push('startAt requerido');
  if (!v.durationMinutes || v.durationMinutes <= 0) errors.push('durationMinutes inválido');
  return errors;
}

export interface ConflictResult {
  /** Motivo recibido en `detail`, con fallback a `title` y a texto genérico. */
  message: string;
  /** 422 y 409 permiten ajustar el horario o reintentar manualmente. */
  retry: boolean;
  status: number;
}

export function parseConflict(body: unknown, status = 409): ConflictResult {
  const b: Record<string, unknown> = typeof body === 'object' && body !== null
    ? body as Record<string, unknown>
    : {};
  const detail = typeof b.detail === 'string' ? b.detail.trim() : '';
  const title = typeof b.title === 'string' ? b.title.trim() : '';
  return {
    message: detail || title || 'Conflicto de turno',
    retry: status === 422 || status === 409,
    status,
  };
}
