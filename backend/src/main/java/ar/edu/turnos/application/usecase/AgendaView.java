package ar.edu.turnos.application.usecase;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Vista de aplicación: agenda agrupada con horarios ya convertidos a la zona de la clínica. */
public record AgendaView(String timezone, List<ProfessionalGroup> groups) {

    public record ProfessionalGroup(UUID professionalId, List<AppointmentView> appointments) {
    }

    public record AppointmentView(UUID id, UUID patientId, UUID chairId, UUID serviceId,
                                  Instant startAt, Instant endAt, String startLocal, String endLocal,
                                  String status) {
    }
}
