package ar.edu.turnos.application.exception;

/** No hay identidad de staff vigente; la capa web debe responder 401. */
public class UnauthenticatedException extends RuntimeException {
    public UnauthenticatedException() {
        super("Se requiere identidad de staff.");
    }
}
