export interface Appointment {
  id: string;
  professionalId: string;
  chairId: string;
  patientId?: string;
  startAt: string;
  endAt: string;
  status: 'scheduled' | 'cancelled' | string;
  reason?: string;
}

export function groupByProfessional(appointments: Appointment[]): Record<string, Appointment[]> {
  const groups: Record<string, Appointment[]> = {};
  for (const a of appointments) {
    (groups[a.professionalId] ??= []).push(a);
  }
  for (const k of Object.keys(groups)) {
    groups[k].sort((a, b) => a.startAt.localeCompare(b.startAt));
  }
  return groups;
}

export function filterCancelled(appointments: Appointment[], showCancelled = false): Appointment[] {
  if (showCancelled) return appointments;
  return appointments.filter((a) => a.status !== 'cancelled');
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

export interface ProblemAlternative { startAt: string; professionalId?: string; chairId?: string; }
export interface ConflictResult { message: string; alternatives: ProblemAlternative[]; }

export function parseConflict(body: unknown): ConflictResult {
  const b = (body ?? {}) as Record<string, unknown>;
  const message = typeof b.detail === 'string' ? b.detail : 'Conflicto de turno';
  const alts = Array.isArray(b.alternatives) ? (b.alternatives as ProblemAlternative[]) : [];
  return { message, alternatives: alts };
}
