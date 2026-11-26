
package ar.edu.turnos.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/** Datos de entrada para reprogramar un turno. */
public record RescheduleAppointmentRequest(
        @NotNull Instant newStartAt,
        @NotNull UUID professionalId,
        @NotNull UUID chairId
) {
}
