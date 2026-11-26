package ar.edu.turnos.domain.policy;

/** Códigos estables de las reglas de negocio de agenda (se publican en el body del error). */
public enum AgendaErrorCode {
    PROFESSIONAL_OVERLAP,
    CHAIR_OVERLAP,
    INVALID_DURATION,
    OUTSIDE_WORKING_HOURS,
    SCHEDULE_BLOCKED,
    APPOINTMENT_IN_PAST,
    FOREIGN_PROFESSIONAL,
    FOREIGN_RESOURCE,
    SERVICE_NOT_FOUND,
    CLINIC_NOT_FOUND,
    INVALID_STATUS_TRANSITION,
    CANCELLATION_TOO_LATE
}
