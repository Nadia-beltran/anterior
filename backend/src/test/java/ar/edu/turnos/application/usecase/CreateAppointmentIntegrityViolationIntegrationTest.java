package ar.edu.turnos.application.usecase;

import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.FixedClockTestConfig;
import ar.edu.turnos.integration.TestData;
import ar.edu.turnos.integration.TestStaffPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Una violación de integridad ajena a no_overlap_* no es un conflicto de concurrencia. */
@Import(FixedClockTestConfig.class)
class CreateAppointmentIntegrityViolationIntegrationTest extends AbstractIntegrationTest {

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @Autowired
    private CreateAppointmentService service;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private CreateAppointmentCommand command;

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        UUID professionalId = TestData.professional(jdbc, clinicId);
        UUID chairId = TestData.chair(jdbc, clinicId);
        UUID patientId = TestData.patient(jdbc, clinicId);
        UUID serviceId = TestData.service(jdbc, clinicId, 30);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, professionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        command = new CreateAppointmentCommand(patientId, serviceId, professionalId, chairId, START);

        // created_by referencia un usuario inexistente: violación de FK, no de EXCLUDE.
        UUID usuarioInexistente = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(usuarioInexistente, Role.RECEPTION.name(), clinicId, null),
                null, List.of()));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void violacionDeIntegridadAjenaNoSeTraduceAConflicto() {
        DataIntegrityViolationException lanzada = assertThrows(DataIntegrityViolationException.class,
                () -> service.create(command));

        assertFalse(lanzada.getMessage().contains("no_overlap_"));
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from appointment where clinic_id = ?", Integer.class, clinicId));
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from audit_event where clinic_id = ?", Integer.class, clinicId));
    }
}
