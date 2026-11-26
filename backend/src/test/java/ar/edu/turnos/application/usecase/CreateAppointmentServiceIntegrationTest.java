package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentOrigin;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.AuditAction;
import ar.edu.turnos.domain.model.AuditEvent;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.AuditEventRepository;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.FixedClockTestConfig;
import ar.edu.turnos.integration.TestData;
import ar.edu.turnos.integration.TestStaffPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Import(FixedClockTestConfig.class)
class CreateAppointmentServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CreateAppointmentService service;

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private AuditEventRepository audits;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;
    private UUID actorId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        professionalId = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);

        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, professionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));

        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(actorId, "RECEPTION", clinicId, null), null, List.of()));
    }

    @AfterEach
    void limpiarIdentidad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void creaTurnoConDuracionDerivadaEstadoOrigenYActor() {
        Appointment creado = service.create(new CreateAppointmentCommand(
                patientId, serviceId, professionalId, chairId, START));

        assertEquals(START.plusSeconds(30 * 60L), creado.getEndAt());
        assertEquals(AppointmentStatus.SCHEDULED, creado.getStatus());
        assertEquals(AppointmentOrigin.RECEPTION, creado.getOrigin());
        assertEquals(actorId, creado.getCreatedBy());
        assertEquals(clinicId, creado.getClinicId());

        Appointment persistido = repository.findById(creado.getId()).orElseThrow();
        assertEquals(creado.getEndAt(), persistido.getEndAt());
        assertEquals(AppointmentStatus.SCHEDULED, persistido.getStatus());
        assertEquals(AppointmentOrigin.RECEPTION, persistido.getOrigin());
        assertEquals(actorId, persistido.getCreatedBy());
    }

    @Test
    void dentistaNoPuedeUsarProfesionalAjenoNiElCuerpoDefineLaClinica() {
        UUID dentistaId = TestData.user(jdbc, clinicId, Role.DENTIST, professionalId);
        UUID profesionalAjeno = TestData.professional(jdbc, clinicId);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(dentistaId, "DENTIST", clinicId, professionalId), null, List.of()));

        BusinessRuleException excepcion = assertThrows(BusinessRuleException.class,
                () -> service.create(new CreateAppointmentCommand(
                        patientId, serviceId, profesionalAjeno, chairId, START)));

        assertEquals(AgendaErrorCode.FOREIGN_PROFESSIONAL, excepcion.code());
        assertTrue(repository.findAllByClinicId(clinicId).stream()
                .noneMatch(a -> profesionalAjeno.equals(a.getProfessionalId())));
        assertTrue(audits.findAllByClinicId(clinicId).isEmpty());
        assertTrue(java.util.Arrays.stream(CreateAppointmentCommand.class.getRecordComponents())
                .noneMatch(componente -> "clinicId".equals(componente.getName())));
    }

    @Test
    void reglaDeNegocioRechazadaNoDejaTurnoNiAuditoria() {
        TestData.appointment(jdbc, clinicId, professionalId, chairId, patientId, serviceId,
                START, START.plusSeconds(30 * 60L), AppointmentStatus.SCHEDULED);

        assertThrows(BusinessRuleException.class, () -> service.create(new CreateAppointmentCommand(
                patientId, serviceId, professionalId, chairId, START)));

        assertEquals(1, repository.findAllByClinicId(clinicId).size());
        assertTrue(audits.findAllByClinicId(clinicId).isEmpty());
    }

    @Test
    void persisteAuditoriaCreateConLaMismaClinicaYActor() {
        Appointment creado = service.create(new CreateAppointmentCommand(
                patientId, serviceId, professionalId, chairId, START));

        java.util.List<AuditEvent> eventos = audits.findAllByClinicId(clinicId);

        assertEquals(1, eventos.size());
        AuditEvent evento = eventos.get(0);
        assertEquals("Appointment", evento.getEntity());
        assertEquals(creado.getId(), evento.getEntityId());
        assertEquals(AuditAction.CREATE, evento.getAction());
        assertEquals(actorId, evento.getActorId());
        assertEquals(clinicId, evento.getClinicId());
    }

    @Test
    void prestacionDeOtraDuracionDerivaOtroEndAt() {
        UUID prestacionLarga = TestData.service(jdbc, clinicId, 45);
        Instant otroStart = Instant.parse("2030-06-03T15:00:00Z");

        Appointment creado = service.create(new CreateAppointmentCommand(
                patientId, prestacionLarga, professionalId, chairId, otroStart));

        assertEquals(otroStart.plusSeconds(45 * 60L), creado.getEndAt());
        assertEquals(AppointmentStatus.SCHEDULED, creado.getStatus());
    }
}
