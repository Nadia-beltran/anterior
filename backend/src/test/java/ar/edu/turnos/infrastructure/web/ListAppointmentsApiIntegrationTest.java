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
class ListAppointmentsApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID actorId;
    private UUID patientId;
    private UUID serviceId;

    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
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
    void filtrosSeCombinanYElTenantSaleDeLaIdentidad() throws Exception {
        UUID profesionalUno = TestData.professional(jdbc, clinicId);
        UUID profesionalDos = TestData.professional(jdbc, clinicId);
        UUID sillonUno = TestData.chair(jdbc, clinicId);
        UUID sillonDos = TestData.chair(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, profesionalUno, sillonUno, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, profesionalUno, sillonDos, patientId, serviceId,
                START.plusSeconds(3600), START.plusSeconds(5400), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, profesionalDos, sillonUno, patientId, serviceId,
                START.plusSeconds(7200), START.plusSeconds(9000), AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/appointments")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z")
                        .param("professionalId", profesionalUno.toString())
                        .param("chairId", sillonUno.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].professionalId").value(profesionalUno.toString()))
                .andExpect(jsonPath("$[0].chairId").value(sillonUno.toString()))
                .andExpect(jsonPath("$[0].clinicId").value(clinicId.toString()));
    }

    @Test
    void elTenantNuncaDevuelveTurnosDeOtraClinica() throws Exception {
        UUID profesional = TestData.professional(jdbc, clinicId);
        UUID sillon = TestData.chair(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, profesional, sillon, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);

        UUID otraClinica = TestData.clinic(jdbc);
        UUID otroProfesional = TestData.professional(jdbc, otraClinica);
        UUID otroSillon = TestData.chair(jdbc, otraClinica);
        UUID otroPaciente = TestData.patient(jdbc, otraClinica);
        UUID otroServicio = TestData.service(jdbc, otraClinica, 30);
        TestData.appointment(jdbc, otraClinica, otroProfesional, otroSillon, otroPaciente, otroServicio,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/appointments")
                        .param("from", "2030-06-03T00:00:00Z")
                        .param("to", "2030-06-04T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clinicId").value(clinicId.toString()));
    }

    @Test
    void rangoPorDefectoEsHoyMasSieteDiasEnLaZonaDeLaClinica() throws Exception {
        UUID profesional = TestData.professional(jdbc, clinicId);
        UUID sillon = TestData.chair(jdbc, clinicId);
        TestData.appointment(jdbc, clinicId, profesional, sillon, patientId, serviceId,
                START, START.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, profesional, sillon, patientId, serviceId,
                Instant.parse("2030-06-11T13:00:00Z"), Instant.parse("2030-06-11T13:30:00Z"),
                AppointmentStatus.SCHEDULED);

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].startAt").value(START.toString()));
    }
}
