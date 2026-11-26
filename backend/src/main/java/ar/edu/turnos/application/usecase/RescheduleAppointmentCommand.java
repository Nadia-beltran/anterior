
package ar.edu.turnos.application.usecase;

import java.time.Instant;
import java.util.UUID;

/** Datos necesarios para reprogramar un turno. */
public record RescheduleAppointmentCommand(
        Instant newStartAt,
        UUID professionalId,
        UUID chairId
) {
}
