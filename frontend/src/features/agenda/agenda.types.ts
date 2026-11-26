/** Espejo del contrato JSON de AgendaResponse (UUIDs e Instants llegan como string). */
export interface AgendaAppointment {
  id: string;
  patientId: string;
  chairId: string;
  serviceId: string;
  startAt: string;
  endAt: string;
  startLocal: string;
  endLocal: string;
  status: string;
}

export interface ProfessionalAgenda {
  professionalId: string;
  appointments: AgendaAppointment[];
}

export interface AgendaResponse {
  timezone: string;
  groups: ProfessionalAgenda[];
}

/** Espejo del DTO `AvailabilityResponse.Slot` (sin `durationMinutes` en la respuesta). */
export interface AvailabilitySlot {
  startAt: string;
  endAt: string;
  startLocal: string;
  endLocal: string;
}

export interface AvailabilityResponse {
  timezone: string;
  slots: AvailabilitySlot[];
}
