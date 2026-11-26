package ar.edu.turnos.domain.policy;

/** Regla incumplida. El mensaje es genérico: nunca incluye datos de pacientes ni de terceros. */
public record AgendaViolation(AgendaErrorCode code, String message) {
}
