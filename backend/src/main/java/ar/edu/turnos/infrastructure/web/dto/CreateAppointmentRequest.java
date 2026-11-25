package ar.edu.turnos.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/** Contrato de entrada. La clínica y el actor nunca viajan en el cuerpo. */
public record CreateAppointmentRequest(
        @NotNull UUID patientId,
        @NotNull UUID serviceId,
        @NotNull UUID professionalId,
        @NotNull UUID chairId,
        @NotNull Instant startAt) {
}
