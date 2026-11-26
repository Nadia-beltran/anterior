package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.AppointmentStatus;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@Import({FixedClockTestConfig.class, BarrierRepositoryConfig.class})
class AppointmentLifecycleIntegrationTest extends AbstractIntegrationTest {
    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;

    private UUID clinic;
    private UUID professional;
    private UUID chair;
    private UUID patient;
    private UUID service;
    private UUID reception;

    @BeforeEach
    void preparar() {
        clinic = TestData.clinic(jdbc);
        jdbc.update("UPDATE clinic SET cancellation_hours = 4 WHERE id = ?", clinic);
        professional = TestData.professional(jdbc, clinic);
        chair = TestData.chair(jdbc, clinic);
        patient = TestData.patient(jdbc, clinic);
        service = TestData.service(jdbc, clinic, 30);
        reception = TestData.user(jdbc, clinic, Role.RECEPTION, null);
        int day = START.atZone(ZoneId.of("America/Argentina/Buenos_Aires")).getDayOfWeek().getValue();
        TestData.workingHours(jdbc, professional, day, LocalTime.of(10, 0), LocalTime.of(12, 0));
        authenticate(reception, Role.RECEPTION, clinic, null);
    }

    @AfterEach
    void limpiarIdentidad() {
        SecurityContextHolder.clearContext();
        BarrierAppointmentRepository.desactivar();
    }

    @Test
    void cancelarEnElLimiteLiberaYPermiteReservar() throws Exception {
        UUID id = appointment(START, AppointmentStatus.SCHEDULED);
        availability().andExpect(jsonPath("$.slots[*].startAt", not(hasItem(START.toString()))));
        mvc.perform(post("/api/appointments/{id}/cancel", id).contentType(APPLICATION_JSON)
                        .content("{\"reason\":\"  Cambio de planes  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.version").value(1));
        assertThat(auditCount(id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("""
                SELECT after_json->>'reason' FROM audit_event
                WHERE entity_id = ? AND actor_id = ? AND action = 'CANCEL'
                    AND before_json->>'status' = 'SCHEDULED' AND after_json->>'status' = 'CANCELLED'
                """, String.class, id, reception)).isEqualTo("Cambio de planes");
        availability().andExpect(jsonPath("$.slots[*].startAt", hasItem(START.toString())));
        create(START).andExpect(status().isCreated());
    }

    @Test
    void cancelarConUnSegundoMenosDevuelve422() throws Exception {
        UUID id = appointment(START.minusSeconds(1), AppointmentStatus.CONFIRMED);
        mvc.perform(post("/api/appointments/{id}/cancel", id).contentType(APPLICATION_JSON)
                        .content("{\"reason\":\"Motivo ficticio\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("CANCELLATION_TOO_LATE"));
        assertThat(auditCount(id)).isZero();
        assertThat(jdbc.queryForObject("SELECT status FROM appointment WHERE id = ?", String.class, id))
                .isEqualTo("CONFIRMED");
    }

    @Test
    void ausenciaSigueOcupandoYPermiteUnTurnoContiguo() throws Exception {
        UUID id = appointment(START, AppointmentStatus.CONFIRMED);
        change(id, "NO_SHOW").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("NO_SHOW"));
        availability().andExpect(jsonPath("$.slots[*].startAt", not(hasItem(START.toString()))));
        create(START).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("PROFESSIONAL_OVERLAP"));
        create(START.plusSeconds(1800)).andExpect(status().isCreated());
        change(id, "COMPLETED").andExpect(status().isUnprocessableEntity());
        assertThat(auditCount(id)).isEqualTo(1);
    }

    @Test
    void respetaIdentidadYProfesionalDeC04() throws Exception {
        UUID id = appointment(START, AppointmentStatus.SCHEDULED);
        UUID otherProfessional = TestData.professional(jdbc, clinic);
        UUID otherDentist = TestData.user(jdbc, clinic, Role.DENTIST, otherProfessional);
        authenticate(otherDentist, Role.DENTIST, clinic, otherProfessional);
        change(id, "CONFIRMED").andExpect(status().isNotFound());
        UUID otherClinic = TestData.clinic(jdbc);
        authenticate(TestData.user(jdbc, otherClinic, Role.RECEPTION, null), Role.RECEPTION, otherClinic, null);
        change(id, "CONFIRMED").andExpect(status().isNotFound());
        SecurityContextHolder.clearContext();
        change(id, "CONFIRMED").andExpect(status().isUnauthorized());
        assertThat(auditCount(id)).isZero();
        UUID dentist = TestData.user(jdbc, clinic, Role.DENTIST, professional);
        authenticate(dentist, Role.DENTIST, clinic, professional);
        change(id, "CONFIRMED").andExpect(status().isOk());
        assertThat(auditCount(id)).isEqualTo(1);
    }

    @Test
    void rechazaContratoInvalidoYTurnoIniciado() throws Exception {
        UUID id = appointment(START, AppointmentStatus.IN_PROGRESS);
        mvc.perform(post("/api/appointments/{id}/cancel", id).contentType(APPLICATION_JSON)
                        .content("{\"reason\":\" \"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/appointments/{id}/cancel", id).contentType(APPLICATION_JSON)
                        .content("{\"reason\":\"Motivo ficticio\"}")).andExpect(status().isUnprocessableEntity());
        change(id, "CANCELLED").andExpect(status().isUnprocessableEntity());
        assertThat(auditCount(id)).isZero();
    }

    @Test
    void revierteCambioSiFallaLaAuditoria() {
        UUID id = appointment(START, AppointmentStatus.SCHEDULED);
        authenticate(UUID.randomUUID(), Role.RECEPTION, clinic, null);
        assertThatThrownBy(() -> change(id, "CONFIRMED"))
                .hasRootCauseInstanceOf(java.sql.SQLException.class);
        assertThat(jdbc.queryForObject("SELECT status FROM appointment WHERE id = ?", String.class, id))
                .isEqualTo("SCHEDULED");
        assertThat(auditCount(id)).isZero();
    }

    @Test
    void dosCambiosSobreLaMismaVersionPersistenUnSoloEvento() throws Exception {
        UUID id = appointment(START, AppointmentStatus.SCHEDULED);
        BarrierAppointmentRepository.sincronizarDosLecturasDe(id);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var confirm = executor.submit(() -> concurrentChange(id, "CONFIRMED"));
            var absent = executor.submit(() -> concurrentChange(id, "NO_SHOW"));
            assertThat(List.of(confirm.get(40, TimeUnit.SECONDS), absent.get(40, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(auditCount(id)).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    private int concurrentChange(UUID id, String state) throws Exception {
        authenticate(reception, Role.RECEPTION, clinic, null);
        try {
            return change(id, state).andReturn().getResponse().getStatus();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private UUID appointment(Instant start, AppointmentStatus status) {
        return TestData.appointment(jdbc, clinic, professional, chair, patient, service,
                start, start.plusSeconds(1800), status);
    }

    private void authenticate(UUID user, Role role, UUID scope, UUID professionalId) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new TestStaffPrincipal(user, role.name(), scope, professionalId), null, List.of()));
    }

    private int auditCount(UUID id) {
        return jdbc.queryForObject("SELECT count(*) FROM audit_event WHERE entity_id = ?", Integer.class, id);
    }

    private ResultActions change(UUID id, String state) throws Exception {
        return mvc.perform(patch("/api/appointments/{id}/status", id).contentType(APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("status", state))));
    }

    private ResultActions availability() throws Exception {
        return mvc.perform(get("/api/appointments/availability").param("from", START.toString())
                .param("to", START.plusSeconds(7200).toString())
                .param("professionalId", professional.toString()).param("chairId", chair.toString()));
    }

    private ResultActions create(Instant start) throws Exception {
        return mvc.perform(post("/api/appointments").contentType(APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("patientId", patient, "serviceId", service,
                        "professionalId", professional, "chairId", chair, "startAt", start))));
    }
}
