package ar.edu.turnos.infrastructure.web.dto;

import ar.edu.turnos.domain.model.Appointment;

import java.time.Instant;
import java.util.UUID;

/** DTO de salida: nunca expone entidades JPA ni datos personales de terceros. */
public record AppointmentResponse(UUID id, UUID clinicId, UUID patientId, UUID professionalId,
                                  UUID chairId, UUID serviceId, Instant startAt, Instant endAt,
                                  String status, String origin, UUID createdBy, long version,
                                  Instant createdAt, Instant updatedAt) {

    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(a.getId(), a.getClinicId(), a.getPatientId(), a.getProfessionalId(),
                a.getChairId(), a.getServiceId(), a.getStartAt(), a.getEndAt(),
                a.getStatus() == null ? null : a.getStatus().name(),
                a.getOrigin() == null ? null : a.getOrigin().name(),
                a.getCreatedBy(), a.getVersion(), a.getCreatedAt(), a.getUpdatedAt());
    }
}
