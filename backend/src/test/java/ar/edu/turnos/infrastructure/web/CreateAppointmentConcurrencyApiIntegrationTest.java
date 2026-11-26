package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.BarrierAppointmentRepository;
import ar.edu.turnos.integration.BarrierRepositoryConfig;
import ar.edu.turnos.integration.FixedClockTestConfig;
import ar.edu.turnos.integration.TestData;
import ar.edu.turnos.integration.TestStaffPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@AutoConfigureMockMvc(addFilters = false)
@Import({FixedClockTestConfig.class, BarrierRepositoryConfig.class})
class CreateAppointmentConcurrencyApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID actorId;
    private String cuerpo;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() throws Exception {
        clinicId = TestData.clinic(jdbc);
        UUID professionalId = TestData.professional(jdbc, clinicId);
        UUID chairId = TestData.chair(jdbc, clinicId);
        UUID patientId = TestData.patient(jdbc, clinicId);
        UUID serviceId = TestData.service(jdbc, clinicId, 30);
        actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, professionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", START.toString()));
    }

    @AfterEach
    void limpiar() {
        BarrierAppointmentRepository.desactivar();
        SecurityContextHolder.clearContext();
    }

    @Test
    void unaSolicitudEs201YLaOtra409ProblemDetail() throws Exception {
        BarrierAppointmentRepository.sincronizarDosLecturas();
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<MvcResult> tarea = () -> {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    new TestStaffPrincipal(actorId, "RECEPTION", clinicId, null), null, List.of()));
            try {
                salida.await();
                return mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo)).andReturn();
            } finally {
                SecurityContextHolder.clearContext();
            }
        };

        MvcResult primera;
        MvcResult segunda;
        try {
            Future<MvcResult> futuroUno = executor.submit(tarea);
            Future<MvcResult> futuroDos = executor.submit(tarea);
            salida.countDown();
            primera = futuroUno.get(90, TimeUnit.SECONDS);
            segunda = futuroDos.get(90, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        List<MvcResult> resultados = List.of(primera, segunda);
        assertEquals(1, resultados.stream().filter(r -> r.getResponse().getStatus() == 201).count());
        MvcResult conflicto = resultados.stream()
                .filter(r -> r.getResponse().getStatus() == 409)
                .findFirst()
                .orElseThrow();
        assertEquals("application/problem+json", conflicto.getResponse().getContentType());
        assertTrue(conflicto.getResponse().getContentAsString().contains("CONCURRENCY_CONFLICT"));
        assertEquals(1, repository.findAllByClinicId(clinicId).size());
    }
}
