package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.ConcurrencyConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Clasificación de violaciones de integridad: solo EXCLUDE de agenda implica 409. */
class CreateAppointmentIntegrityTranslationTest {

    @Test
    void exclusionDeProfesionalSeTraduceAConflicto() {
        DataIntegrityViolationException ex = nuevaViolacion(
                "conflicting key value violates exclusion constraint \"no_overlap_professional\"");

        assertInstanceOf(ConcurrencyConflictException.class,
                CreateAppointmentService.traducirSiSolapamiento(ex));
    }

    @Test
    void exclusionDeSillonSeTraduceAConflicto() {
        DataIntegrityViolationException ex = nuevaViolacion(
                "conflicting key value violates exclusion constraint \"no_overlap_chair\"");

        assertInstanceOf(ConcurrencyConflictException.class,
                CreateAppointmentService.traducirSiSolapamiento(ex));
    }

    @Test
    void violacionForaneaNoSeTraduce() {
        DataIntegrityViolationException ex = nuevaViolacion(
                "insert or update violates foreign key constraint \"appointment_created_by_fkey\"");

        assertSame(ex, CreateAppointmentService.traducirSiSolapamiento(ex));
    }

    private static DataIntegrityViolationException nuevaViolacion(String mensaje) {
        return new DataIntegrityViolationException(mensaje);
    }
}
