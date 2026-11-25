package ar.edu.turnos.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;

/** Contrato de salida de disponibilidad: solo horarios, sin datos de pacientes. */
public record AvailabilityResponse(String timezone, List<Slot> slots) {

    public record Slot(Instant startAt, Instant endAt, String startLocal, String endLocal) {
    }
}
