package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.AppointmentStatus;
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

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class AppointmentErrorHandlingIntegrationTest extends AbstractIntegrationTest {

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
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void contratoInvalidoDevuelve400ProblemDetail() throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "startAt", START.toString()));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void reglaDeNegocioDevuelve422ConCodigoEstable() throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", Instant.parse("2030-06-03T08:00:00Z").toString()));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("APPOINTMENT_IN_PAST"));
    }

    @Test
    void sinIdentidadDeStaffDevuelve401ProblemDetail() throws Exception {
        SecurityContextHolder.clearContext();
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", START.toString()));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Ficticio"))));
    }

    @Test
    void dentistaConProfesionalAjenoDevuelve422ConCodigoEstable() throws Exception {
        UUID dentistaId = TestData.user(jdbc, clinicId, Role.DENTIST, professionalId);
        UUID profesionalAjeno = TestData.professional(jdbc, clinicId);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(dentistaId, "DENTIST", clinicId, professionalId), null, List.of()));
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", profesionalAjeno,
                "chairId", chairId,
                "startAt", START.toString()));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("FOREIGN_PROFESSIONAL"));
    }

    @Test
    void solapamientoSecuencialDevuelve422SinDatosDeTerceros() throws Exception {
        TestData.appointment(jdbc, clinicId, professionalId, chairId, patientId, serviceId,
                START, START.plusSeconds(30 * 60L), AppointmentStatus.SCHEDULED);
        String dni = jdbc.queryForObject("select dni from patient where id = ?", String.class, patientId);
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", patientId,
                "serviceId", serviceId,
                "professionalId", professionalId,
                "chairId", chairId,
                "startAt", START.toString()));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("PROFESSIONAL_OVERLAP"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Ficticio"))))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(dni))));
    }
}
