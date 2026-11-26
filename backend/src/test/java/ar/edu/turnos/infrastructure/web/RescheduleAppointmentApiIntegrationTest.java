
package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.integration.AbstractIntegrationTest;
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

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class RescheduleAppointmentApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;
    private UUID actorId;

    private static final Instant START =
            Instant.parse("2030-06-03T13:00:00Z");

    private static final Instant NEW_START =
            Instant.parse("2030-06-03T15:00:00Z");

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

        TestData.workingHours(
                jdbc,
                professionalId,
                fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0),
                LocalTime.of(18, 0)
        );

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

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private UUID crearTurno() throws Exception {
        return crearTurnoEn(START, patientId);
    }

    private UUID crearTurnoEn(Instant horario, UUID paciente) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", paciente,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", horario.toString()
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

    private String cuerpoReprogramacion(Instant horario) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "newStartAt", horario.toString(),
                "professionalId", professionalId,
                "chairId", chairId
        ));
    }

    @Test
    void reprogramaTurnoYActualizaElHorario() throws Exception {
        UUID appointmentId = crearTurno();

        mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpoReprogramacion(NEW_START))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(appointmentId.toString()))
                .andExpect(jsonPath("$.startAt").value(NEW_START.toString()))
                .andExpect(jsonPath("$.endAt").value(
                        NEW_START.plusSeconds(30 * 60L).toString()
                ));
    }

    @Test
    void reprogramacionRegistraAuditoria() throws Exception {
        UUID appointmentId = crearTurno();

        mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpoReprogramacion(NEW_START))
                )
                .andExpect(status().isOk());

        Integer cantidad = jdbc.queryForObject(
                "SELECT COUNT(*) FROM audit_event " +
                        "WHERE entity_id = ? AND action = 'RESCHEDULE'",
                Integer.class,
                appointmentId
        );

        assertEquals(1, cantidad);
    }

    @Test
    void noPermiteReprogramarEnUnHorarioOcupadoYConservaElOriginal()
            throws Exception {

        UUID appointmentId = crearTurno();

        UUID otroPaciente = TestData.patient(jdbc, clinicId);
        crearTurnoEn(NEW_START, otroPaciente);

        mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpoReprogramacion(NEW_START))
                )
                .andExpect(status().isUnprocessableEntity());

        Integer sigueEnHorarioOriginal = jdbc.queryForObject(
                "SELECT COUNT(*) FROM appointment " +
                        "WHERE id = ? AND start_at = ?",
                Integer.class,
                appointmentId,
                Timestamp.from(START)
        );

        assertEquals(1, sigueEnHorarioOriginal);
    }

    @Test
    void permiteReprogramarAlMismoHorario() throws Exception {
        UUID appointmentId = crearTurno();

        mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpoReprogramacion(START))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startAt").value(START.toString()));
    }

    @Test
    void liberaElHorarioAnteriorAlReprogramar() throws Exception {
        UUID appointmentId = crearTurno();

        mockMvc.perform(
                        post("/api/appointments/" + appointmentId + "/reschedule")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpoReprogramacion(NEW_START))
                )
                .andExpect(status().isOk());

        UUID otroPaciente = TestData.patient(jdbc, clinicId);

        // El horario original debe quedar disponible para otro turno.
        crearTurnoEn(START, otroPaciente);
    }
}
