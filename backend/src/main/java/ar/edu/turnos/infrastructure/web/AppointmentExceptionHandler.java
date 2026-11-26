package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.exception.AppointmentNotFoundException;
import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.ConcurrencyConflictException;
import ar.edu.turnos.application.exception.InvalidRequestException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Traduce excepciones de aplicación a ProblemDetail con códigos estables y mensajes genéricos. */
@RestControllerAdvice
public class AppointmentExceptionHandler {

    @ExceptionHandler(BusinessRuleException.class)
    ResponseEntity<ProblemDetail> businessRule(BusinessRuleException ex) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, ex.code().name(),
                "Regla de negocio incumplida.", "La solicitud no cumple una regla de negocio de la agenda.");
    }

    @ExceptionHandler({ConcurrencyConflictException.class, ObjectOptimisticLockingFailureException.class})
    ResponseEntity<ProblemDetail> conflict(Exception ex) {
        return problem(HttpStatus.CONFLICT, "CONCURRENCY_CONFLICT", "Conflicto de concurrencia.",
                "El turno ya fue reservado por otra solicitud; reintente con otro horario.");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ProblemDetail> invalidContract(Exception ex) {
        String campos = "contrato";
        if (ex instanceof MethodArgumentNotValidException validacion) {
            campos = validacion.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getField)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "));
        }
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Contrato inválido.",
                "Campos obligatorios o con formato inválido: " + campos);
    }

    @ExceptionHandler(InvalidRequestException.class)
    ResponseEntity<ProblemDetail> invalidRequest(InvalidRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Solicitud inválida.",
                "Los parámetros de la solicitud son inválidos.");
    }

    @ExceptionHandler(UnauthenticatedException.class)
    ResponseEntity<ProblemDetail> unauthenticated(UnauthenticatedException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Identidad requerida.", ex.getMessage());
    }

    @ExceptionHandler(AppointmentNotFoundException.class)
    ResponseEntity<ProblemDetail> appointmentNotFound() {
        return problem(HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", "Turno no encontrado.",
                "El turno solicitado no está disponible.");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus estado, String codigo, String titulo, String detalle) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(estado, detalle);
        body.setTitle(titulo);
        body.setProperty("code", codigo);
        return ResponseEntity.status(estado)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }
}
