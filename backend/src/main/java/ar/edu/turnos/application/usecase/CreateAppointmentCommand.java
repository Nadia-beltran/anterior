package ar.edu.turnos.application.usecase;

import java.time.Instant;
import java.util.UUID;

/** Datos que el cliente aporta; nunca incluye clinicId ni profesional de otra identidad. */
public record CreateAppointmentCommand(UUID patientId, UUID serviceId, UUID professionalId,
                                       UUID chairId, Instant startAt) {
}
