package ar.edu.turnos.application.usecase;

import java.time.Instant;
import java.util.List;

/** Vista de aplicación de huecos libres; no incluye ningún dato de pacientes. */
public record AvailabilityView(String timezone, List<SlotView> slots) {

    public record SlotView(Instant startAt, Instant endAt, String startLocal, String endLocal) {
    }
}
