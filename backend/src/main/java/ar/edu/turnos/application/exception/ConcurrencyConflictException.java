package ar.edu.turnos.application.exception;

/** Conflicto de concurrencia o restricción de base: se traduce a 409 en la capa web. */
public class ConcurrencyConflictException extends RuntimeException {
    public ConcurrencyConflictException(String message) {
        super(message);
    }
}
