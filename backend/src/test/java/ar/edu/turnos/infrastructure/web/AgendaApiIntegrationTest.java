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
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class AgendaApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID patientId;
    private UUID serviceId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        UUID actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(actorId, "RECEPTION", clinicId, null), null, List.of()));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void agrupaPorProfesionalYConvierteHorariosALaZonaDeLaClinica() throws Exception {
        UUID profesionalUno = TestData.professional(jdbc, clinicId);
        UUID profesionalDos = TestData.professional(jdbc, clinicId);
        UUID sillon = TestData.chair(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, profesionalUno, sillon, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, profesionalUno, sillon, patientId, serviceId,
                START.plusSeconds(3600), START.plusSeconds(5400), AppointmentStatus.CONFIRMED);
        TestData.appointment(jdbc, clinicId, profesionalDos, sillon, patientId, serviceId,
                START.plusSeconds(7200), START.plusSeconds(9000), AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/agenda")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timezone").value("America/Argentina/Buenos_Aires"))
                .andExpect(jsonPath("$.groups.length()").value(2))
                .andExpect(jsonPath("$.groups[0].professionalId").value(profesionalUno.toString()))
                .andExpect(jsonPath("$.groups[0].appointments.length()").value(2))
                .andExpect(jsonPath("$.groups[0].appointments[0].startLocal").value("2030-06-03T10:00"))
                .andExpect(jsonPath("$.groups[0].appointments[1].status").value("CONFIRMED"))
                .andExpect(jsonPath("$.groups[1].appointments[0].startLocal").value("2030-06-03T12:00"));
    }

    @Test
    void otraZonaHorariaDeLaClinicaCambiaLaConversion() throws Exception {
        jdbc.update("update clinic set timezone = ? where id = ?", "UTC", clinicId);
        UUID profesional = TestData.professional(jdbc, clinicId);
        UUID sillon = TestData.chair(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, profesional, sillon, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/agenda")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timezone").value("UTC"))
                .andExpect(jsonPath("$.groups[0].appointments[0].startLocal").value("2030-06-03T13:00"));
    }
}
