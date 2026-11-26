package ar.edu.turnos.domain.model;

public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    /** Estados de un turno pendiente o en atención. */
    public boolean isActive() {
        return this == SCHEDULED || this == CONFIRMED || this == IN_PROGRESS;
    }

    public boolean occupiesSlot() {
        return isActive() || this == NO_SHOW;
    }
}
