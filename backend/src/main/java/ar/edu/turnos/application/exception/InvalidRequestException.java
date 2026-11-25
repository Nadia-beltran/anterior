package ar.edu.turnos.application.exception;

/** Parámetros de solicitud inválidos: se traduce a 400 en la capa web. */
public class InvalidRequestException extends IllegalArgumentException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
