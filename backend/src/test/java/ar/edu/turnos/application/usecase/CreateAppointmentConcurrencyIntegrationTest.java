package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.ConcurrencyConflictException;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.AuditEventRepository;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.BarrierAppointmentRepository;
import ar.edu.turnos.integration.BarrierRepositoryConfig;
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
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Import({FixedClockTestConfig.class, BarrierRepositoryConfig.class})
class CreateAppointmentConcurrencyIntegrationTest extends AbstractIntegrationTest {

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
    private UUID otroProfessionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;
    private UUID actorId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        professionalId = TestData.professional(jdbc, clinicId);
        otroProfessionalId = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, professionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        TestData.workingHours(jdbc, otroProfessionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
    }

    @AfterEach
    void limpiar() {
        BarrierAppointmentRepository.desactivar();
        SecurityContextHolder.clearContext();
    }

    @Test
    void dosReservasSimultaneasProducenUnaConfirmacionYUn409() throws Exception {
        ejecutarDosReservas(new CreateAppointmentCommand(
                patientId, serviceId, professionalId, chairId, START));
    }

    @Test
    void carreraPorElMismoSillonConProfesionalesDistintosTambienDaUn409() throws Exception {
        CreateAppointmentCommand primero = new CreateAppointmentCommand(
                patientId, serviceId, professionalId, chairId, START);
        CreateAppointmentCommand segundo = new CreateAppointmentCommand(
                patientId, serviceId, otroProfessionalId, chairId, START);
        ejecutarDosReservasDistintas(primero, segundo);
    }

    private void ejecutarDosReservas(CreateAppointmentCommand comando) throws Exception {
        ejecutarDosReservasDistintas(comando, comando);
    }

    private void ejecutarDosReservasDistintas(CreateAppointmentCommand primero,
                                              CreateAppointmentCommand segundo) throws Exception {
        BarrierAppointmentRepository.sincronizarDosLecturas();
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Object> tareaUno = tarea(primero, salida);
        Callable<Object> tareaDos = tarea(segundo, salida);

        try {
            Future<Object> primera = executor.submit(tareaUno);
            Future<Object> segunda = executor.submit(tareaDos);
            salida.countDown();

            Object resultadoUno = primera.get(90, TimeUnit.SECONDS);
            Object resultadoDos = segunda.get(90, TimeUnit.SECONDS);
            List<Object> resultados = List.of(resultadoUno, resultadoDos);

            assertEquals(1, resultados.stream().filter(Appointment.class::isInstance).count());
            assertEquals(1, resultados.stream()
                    .filter(ConcurrencyConflictException.class::isInstance).count());
            Object perdedor = resultados.stream()
                    .filter(ConcurrencyConflictException.class::isInstance).findFirst().orElseThrow();
            assertTrue(perdedor.toString().contains("reintente"));
        } finally {
            executor.shutdownNow();
        }

        assertEquals(1, repository.findAllByClinicId(clinicId).size());
        assertEquals(1, audits.findAllByClinicId(clinicId).size());
    }

    private Callable<Object> tarea(CreateAppointmentCommand comando, CountDownLatch salida) {
        return () -> {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    new TestStaffPrincipal(actorId, "RECEPTION", clinicId, null), null, List.of()));
            try {
                salida.await();
                return service.create(comando);
            } catch (RuntimeException ex) {
                return ex;
            } finally {
                SecurityContextHolder.clearContext();
            }
        };
    }
}
