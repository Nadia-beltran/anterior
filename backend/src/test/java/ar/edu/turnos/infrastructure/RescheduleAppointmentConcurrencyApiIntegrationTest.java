
package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.Role;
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
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
class RescheduleAppointmentConcurrencyApiIntegrationTest
        extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID serviceId;
    private UUID actorId;

    private UUID firstPatientId;
    private UUID secondPatientId;

    private UUID firstAppointmentId;
    private UUID secondAppointmentId;

    private static final Instant FIRST_START =
            Instant.parse("2030-06-03T13:00:00Z");

    private static final Instant SECOND_START =
            Instant.parse("2030-06-03T14:00:00Z");

    private static final Instant DESTINATION =
            Instant.parse("2030-06-03T15:00:00Z");

    @BeforeEach
    void setUp() throws Exception {
        clinicId = TestData.clinic(jdbc);
        professionalId = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);

        firstPatientId = TestData.patient(jdbc, clinicId);
        secondPatientId = TestData.patient(jdbc, clinicId);

        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = FIRST_START.atZone(zona).toLocalDate();

        TestData.workingHours(
                jdbc,
                professionalId,
                fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0),
                LocalTime.of(18, 0)
        );

        autenticar();

        firstAppointmentId = crearTurno(firstPatientId, FIRST_START);
        secondAppointmentId = crearTurno(secondPatientId, SECOND_START);
    }

    @AfterEach
    void limpiar() {
        BarrierAppointmentRepository.desactivar();
        SecurityContextHolder.clearContext();
    }

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new TestStaffPrincipal(
                                actorId,
                                "RECEPTION",
                                clinicId,
                                null
                        ),
                        null,
                        List.of()
                )
        );
    }

    private UUID crearTurno(UUID patientId, Instant startAt)
            throws Exception {

        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", startAt.toString()
        ));

        MvcResult resultado = mockMvc.perform(
                post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo)
        ).andReturn();

        int statusReal = resultado.getResponse().getStatus();
        String respuesta = resultado.getResponse().getContentAsString();

        assertEquals(
                201,
                statusReal,
                "No se pudo crear el turno inicial. " +
                        "HTTP recibido: " + statusReal +
                        ". Respuesta del servidor: " + respuesta
        );

        return UUID.fromString(
                objectMapper.readTree(respuesta).get("id").asText()
        );
    }

    private MvcResult reprogramar(UUID appointmentId)
            throws Exception {

        autenticar();

        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "newStartAt", DESTINATION.toString(),
                "professionalId", professionalId,
                "chairId", chairId
        ));

        return mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpo)
                )
                .andReturn();
    }

    @Test
    void dosReprogramacionesSimultaneasAlMismoHorarioProducenUnExitoYUnConflicto()
            throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);

        try {
            BarrierAppointmentRepository.sincronizarDosLecturas();

            Future<MvcResult> primera = executor.submit(() -> {
                autenticar();
                inicio.await();
                return reprogramar(firstAppointmentId);
            });

            Future<MvcResult> segunda = executor.submit(() -> {
                autenticar();
                inicio.await();
                return reprogramar(secondAppointmentId);
            });

            inicio.countDown();

            MockHttpServletResponse response1 =
                    primera.get(90, TimeUnit.SECONDS).getResponse();

            MockHttpServletResponse response2 =
                    segunda.get(90, TimeUnit.SECONDS).getResponse();

            int status1 = response1.getStatus();
            int status2 = response2.getStatus();

            long exitos = List.of(status1, status2)
                    .stream()
                    .filter(status -> status == 200)
                    .count();

            long conflictos = List.of(status1, status2)
                    .stream()
                    .filter(status -> status == 409)
                    .count();

            assertEquals(
                    1,
                    exitos,
                    "Una sola reprogramación debe ser exitosa. " +
                            "Respuestas: HTTP " + status1 + " - " +
                            response1.getContentAsString() +
                            " | HTTP " + status2 + " - " +
                            response2.getContentAsString()
            );

            assertEquals(
                    1,
                    conflictos,
                    "La otra reprogramación debe responder 409. " +
                            "Respuestas: HTTP " + status1 + " - " +
                            response1.getContentAsString() +
                            " | HTTP " + status2 + " - " +
                            response2.getContentAsString()
            );

            Integer turnosEnDestino = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM appointment " +
                            "WHERE start_at = ? AND professional_id = ? AND chair_id = ?",
                    Integer.class,
                    Timestamp.from(DESTINATION),
                    professionalId,
                    chairId
            );

            assertEquals(
                    1,
                    turnosEnDestino,
                    "No pueden existir dos turnos en el mismo horario"
            );

            String cuerpoConflicto =
                    status1 == 409
                            ? response1.getContentAsString()
                            : response2.getContentAsString();

            assertTrue(
                    cuerpoConflicto.contains("CONCURRENCY_CONFLICT"),
                    "La respuesta debe identificar el conflicto de concurrencia"
            );

        } finally {
            BarrierAppointmentRepository.desactivar();
            executor.shutdownNow();
            executor.awaitTermination(10, TimeUnit.SECONDS);
        }
    }
}
