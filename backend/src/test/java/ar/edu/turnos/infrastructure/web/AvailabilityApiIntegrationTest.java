package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.FixedClockTestConfig;
import ar.edu.turnos.integration.TestData;
import ar.edu.turnos.integration.TestStaffPrincipal;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class AvailabilityApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        UUID actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
        professionalId = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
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
    void restaTurnosActivosYBloquesYNoFiltraDatosDePacientes() throws Exception {
        TestData.appointment(jdbc, clinicId, professionalId, chairId, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.scheduleBlock(jdbc, clinicId, professionalId, chairId,
                Instant.parse("2030-06-03T15:00:00Z"), Instant.parse("2030-06-03T16:00:00Z"));
        String dni = jdbc.queryForObject("select dni from patient where id = ?", String.class, patientId);

        MvcResult resultado = mockMvc.perform(get("/api/appointments/availability")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", professionalId.toString())
                        .param("chairId", chairId.toString())
                        .param("durationMinutes", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timezone").value("America/Argentina/Buenos_Aires"))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.hasItem("2030-06-03T09:00")))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.hasItem("2030-06-03T13:00")))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("2030-06-03T10:00"))))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("2030-06-03T12:00"))))
                .andReturn();

        String cuerpo = resultado.getResponse().getContentAsString();
        assertFalse(cuerpo.contains("Paciente Ficticio"));
        assertFalse(cuerpo.contains(dni));
    }

    @Test
    void duracionCeroDevuelve400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/appointments/availability")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", professionalId.toString())
                        .param("durationMinutes", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void rangoInvertidoDevuelve400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/appointments/availability")
                        .param("from", "2030-06-04T00:00:00Z")
                        .param("to", "2030-06-03T00:00:00Z")
                        .param("professionalId", professionalId.toString())
                        .param("durationMinutes", "30"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void turnoDeOtroProfesionalEnElMismoSillonTambienBloqueaElHueco() throws Exception {
        UUID otroProfesional = TestData.professional(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, otroProfesional, chairId, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/appointments/availability")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", professionalId.toString())
                        .param("chairId", chairId.toString())
                        .param("durationMinutes", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.hasItem("2030-06-03T09:00")))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("2030-06-03T10:00"))))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.hasItem("2030-06-03T10:30")));
    }
}
