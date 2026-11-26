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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class DentistIsolationApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID profesionalPropio;
    private UUID profesionalAjeno;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        profesionalPropio = TestData.professional(jdbc, clinicId);
        profesionalAjeno = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        UUID dentistaId = TestData.user(jdbc, clinicId, Role.DENTIST, profesionalPropio);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        int weekday = START.atZone(zona).toLocalDate().getDayOfWeek().getValue();
        TestData.workingHours(jdbc, profesionalPropio, weekday, LocalTime.of(9, 0), LocalTime.of(18, 0));
        TestData.workingHours(jdbc, profesionalAjeno, weekday, LocalTime.of(20, 0), LocalTime.of(21, 0));
        TestData.appointment(jdbc, clinicId, profesionalPropio, chairId, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, profesionalAjeno, chairId, patientId, serviceId,
                START.plusSeconds(3600), START.plusSeconds(5400), AppointmentStatus.SCHEDULED);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(dentistaId, "DENTIST", clinicId, profesionalPropio), null, List.of()));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void dentistaSoloVeSusTurnosAunquePidaOtroProfesional() throws Exception {
        mockMvc.perform(get("/api/appointments")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", profesionalAjeno.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].professionalId").value(profesionalPropio.toString()));
    }

    @Test
    void laAgendaDelDentistaNoIncluyeAlProfesionalAjeno() throws Exception {
        mockMvc.perform(get("/api/agenda")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", profesionalAjeno.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].professionalId").value(profesionalPropio.toString()));
    }

    @Test
    void ladisponibilidadDelDentistaUsaSoloSusHorarios() throws Exception {
        mockMvc.perform(get("/api/appointments/availability")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", profesionalAjeno.toString())
                        .param("durationMinutes", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.hasItem("2030-06-03T09:00")))
                .andExpect(jsonPath("$.slots[*].startLocal",
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("2030-06-03T20:00"))));
    }
}
