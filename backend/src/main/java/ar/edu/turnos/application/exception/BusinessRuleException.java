package ar.edu.turnos.application.exception;

import ar.edu.turnos.domain.policy.AgendaErrorCode;

/** Violación de una regla de negocio: se traduce a 422 en la capa web. */
public class BusinessRuleException extends RuntimeException {

    private final AgendaErrorCode code;

    public BusinessRuleException(AgendaErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public AgendaErrorCode code() {
        return code;
    }
}
