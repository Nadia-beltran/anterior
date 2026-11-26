package ar.edu.turnos.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Agenda agrupada por profesional; `startLocal`/`endLocal` ya están en la zona de la clínica. */
public record AgendaResponse(String timezone, List<ProfessionalAgenda> groups) {

    public record ProfessionalAgenda(UUID professionalId, List<AgendaAppointment> appointments) {
    }

    public record AgendaAppointment(UUID id, UUID patientId, UUID chairId, UUID serviceId,
                                    Instant startAt, Instant endAt, String startLocal, String endLocal,
                                    String status) {
    }
}
