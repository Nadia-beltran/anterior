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

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Un turno nunca puede referenciar recursos de otra clínica (review pre-commit C-04). */
@AutoConfigureMockMvc(addFilters = false)
@Import(FixedClockTestConfig.class)
class CrossClinicResourceApiIntegrationTest extends AbstractIntegrationTest {

    private static final MediaType PROBLEM = MediaType.valueOf("application/problem+json");
    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID otherClinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        otherClinicId = TestData.clinic(jdbc);
        professionalId = TestData.professional(jdbc, clinicId);
        chairId = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
        UUID actorId = TestData.user(jdbc, clinicId, Role.RECEPTION, null);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, professionalId, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        autenticar(actorId, "RECEPTION", clinicId, null);
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void pacienteDeOtraClinicaEs422YSinPersistencia() throws Exception {
        UUID pacienteAjeno = TestData.patient(jdbc, otherClinicId);
        String dniAjeno = jdbc.queryForObject("select dni from patient where id = ?", String.class, pacienteAjeno);

        crear(pacienteAjeno, serviceId, professionalId, chairId)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.code").value("FOREIGN_RESOURCE"))
                .andExpect(jsonPath("$.detail").value(not(containsString(dniAjeno))))
                .andExpect(jsonPath("$.detail").value(not(containsString(pacienteAjeno.toString()))));

        sinPersistencia();
    }

    @Test
    void sillonDeOtraClinicaEs422YSinPersistencia() throws Exception {
        UUID sillonAjeno = TestData.chair(jdbc, otherClinicId);

        crear(patientId, serviceId, professionalId, sillonAjeno)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.code").value("FOREIGN_RESOURCE"))
                .andExpect(jsonPath("$.detail").value(not(containsString(sillonAjeno.toString()))));

        sinPersistencia();
    }

    @Test
    void profesionalDeOtraClinicaParaRecepcionEs422YSinPersistencia() throws Exception {
        UUID profesionalAjeno = TestData.professional(jdbc, otherClinicId);
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        TestData.workingHours(jdbc, profesionalAjeno, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));

        crear(patientId, serviceId, profesionalAjeno, chairId)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.code").value("FOREIGN_RESOURCE"))
                .andExpect(jsonPath("$.detail").value(not(containsString(profesionalAjeno.toString()))));

        sinPersistencia();
    }

    @Test
    void dentistaRechazaProfesionalAjenoEnElCuerpoYSinPersistencia() throws Exception {
        UUID dentistaId = TestData.user(jdbc, clinicId, Role.DENTIST, professionalId);
        UUID profesionalAjeno = TestData.professional(jdbc, otherClinicId);
        autenticar(dentistaId, "DENTIST", clinicId, professionalId);

        crear(patientId, serviceId, profesionalAjeno, chairId)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.code").value("FOREIGN_PROFESSIONAL"));

        sinPersistencia();
    }

    @Test
    void dentistaConSusPropiosRecursosCreaElTurno() throws Exception {
        UUID dentistaId = TestData.user(jdbc, clinicId, Role.DENTIST, professionalId);
        autenticar(dentistaId, "DENTIST", clinicId, professionalId);

        crear(patientId, serviceId, professionalId, chairId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.professionalId").value(professionalId.toString()));

        assertEquals(1, jdbc.queryForObject(
                "select count(*) from appointment where clinic_id = ?", Integer.class, clinicId));
    }

    private org.springframework.test.web.servlet.ResultActions crear(UUID paciente, UUID prestacion,
                                                                     UUID profesional, UUID sillon) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "patientId", paciente,
                "serviceId", prestacion,
                "professionalId", profesional,
                "chairId", sillon,
                "startAt", START.toString()));
        return mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo));
    }

    private void autenticar(UUID userId, String role, UUID clinic, UUID professional) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(userId, role, clinic, professional), null, List.of()));
    }

    private void sinPersistencia() {
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from appointment where clinic_id = ?", Integer.class, clinicId));
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from audit_event where clinic_id = ?", Integer.class, clinicId));
    }
}
