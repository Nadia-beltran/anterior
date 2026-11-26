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
