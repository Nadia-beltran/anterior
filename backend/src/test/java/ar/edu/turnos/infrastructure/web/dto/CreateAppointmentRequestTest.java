package ar.edu.turnos.infrastructure.web.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateAppointmentRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void camposObligatoriosAusentesSonRechazados() {
        var violaciones = validator.validate(new CreateAppointmentRequest(
                null, null, null, null, null));

        Set<String> campos = violaciones.stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
        assertEquals(5, campos.size());
        assertTrue(campos.containsAll(java.util.List.of(
                "patientId", "serviceId", "professionalId", "chairId", "startAt")));
    }

    @Test
    void solicitudValidaNoTieneViolaciones() {
        var request = new CreateAppointmentRequest(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), Instant.parse("2030-06-03T13:00:00Z"));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void elContratoNoAceptaClinicIdDelCuerpo() {
        assertTrue(java.util.Arrays.stream(CreateAppointmentRequest.class.getRecordComponents())
                .noneMatch(componente -> "clinicId".equals(componente.getName())));
    }
}
