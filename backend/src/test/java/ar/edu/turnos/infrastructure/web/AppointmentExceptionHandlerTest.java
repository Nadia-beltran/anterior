package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AppointmentExceptionHandlerTest {

    private final AppointmentExceptionHandler handler = new AppointmentExceptionHandler();

    @Test
    void elDetalleDeUnaReglaDeNegocioNuncaFiltraDatosDeTerceros() {
        BusinessRuleException ex = new BusinessRuleException(AgendaErrorCode.PROFESSIONAL_OVERLAP,
                "Paciente Ficticio DNI 12345678 con email paciente@ficticio.test y teléfono 555-1234");

        ResponseEntity<ProblemDetail> respuesta = handler.businessRule(ex);
        ProblemDetail cuerpo = respuesta.getBody();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, respuesta.getStatusCode());
        assertEquals("PROFESSIONAL_OVERLAP", cuerpo.getProperties().get("code"));
        String serializado = String.valueOf(cuerpo.getDetail()) + " " + String.valueOf(cuerpo.getTitle());
        assertFalse(serializado.contains("Paciente Ficticio"));
        assertFalse(serializado.contains("12345678"));
        assertFalse(serializado.contains("paciente@ficticio.test"));
        assertFalse(serializado.contains("555-1234"));
    }
}
