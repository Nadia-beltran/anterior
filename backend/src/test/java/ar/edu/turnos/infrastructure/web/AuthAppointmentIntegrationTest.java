package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.integration.AbstractIntegrationTest;
import ar.edu.turnos.integration.FixedClockTestConfig;
import ar.edu.turnos.integration.TestData;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import({FixedClockTestConfig.class, AuthAppointmentIntegrationTest.DentistProbe.class,
        AuthAppointmentIntegrationTest.PublicProbe.class})
class AuthAppointmentIntegrationTest extends AbstractIntegrationTest {
    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");
    private static final String PASSWORD = "clave-ficticia";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;

    private UUID clinic;
    private UUID professional;
    private UUID dentist;
    private UUID chair;
    private UUID patient;
    private UUID service;

    @BeforeEach
    void preparar() {
        clinic = TestData.clinic(jdbc);
        professional = TestData.professional(jdbc, clinic);
        dentist = TestData.user(jdbc, clinic, Role.DENTIST, professional);
        chair = TestData.chair(jdbc, clinic);
        patient = TestData.patient(jdbc, clinic);
        service = TestData.service(jdbc, clinic, 30);
        jdbc.update("UPDATE app_user SET password_hash = ? WHERE id = ?",
                new BCryptPasswordEncoder().encode(PASSWORD), dentist);
        int weekday = START.atZone(ZoneId.of("America/Argentina/Buenos_Aires")).getDayOfWeek().getValue();
        TestData.workingHours(jdbc, professional, weekday, LocalTime.of(9, 0), LocalTime.of(18, 0));
    }

    @Test
    void dentistaCreaTurnoConSuProfesional() throws Exception {
        mvc.perform(post("/api/appointments").header("Authorization", "Bearer " + login())
                        .contentType(APPLICATION_JSON).content(turno(professional)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.professionalId").value(professional.toString()))
                .andExpect(jsonPath("$.clinicId").value(clinic.toString()))
                .andExpect(jsonPath("$.createdBy").value(dentist.toString()));
    }

    @Test
    void dentistaNoPuedeUsarOtroProfesional() throws Exception {
        UUID other = TestData.professional(jdbc, clinic);
        mvc.perform(post("/api/appointments").header("Authorization", "Bearer " + login())
                        .contentType(APPLICATION_JSON).content(turno(other)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("FOREIGN_PROFESSIONAL"));
    }

    @Test
    void dentistaSinBearerRecibe401() throws Exception {
        login();
        mvc.perform(post("/api/appointments").contentType(APPLICATION_JSON).content(turno(professional)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void rutasPublicasNoExigenAuthYOtrasSi() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/public/ping")).andExpect(status().isOk()).andExpect(content().string("publico"));
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/appointments")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/public/reserva")).andExpect(status().isOk()).andExpect(content().string("publico-post"));
        mvc.perform(get("/api/test/dentist")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginValidaCredencialesYAsociacionProfesional() throws Exception {
        loginPara(UUID.randomUUID(), PASSWORD).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        loginPara(dentist, "clave-equivocada").andExpect(status().isUnauthorized());
        jdbc.update("UPDATE app_user SET active = false WHERE id = ?", dentist);
        loginPara(dentist, PASSWORD).andExpect(status().isUnauthorized());
        UUID foreignProfessional = TestData.professional(jdbc, TestData.clinic(jdbc));
        jdbc.update("UPDATE app_user SET active = true, professional_id = ? WHERE id = ?", foreignProfessional, dentist);
        loginPara(dentist, PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void sextoIntentoPorEmailDevuelve429() throws Exception {
        UUID unknown = UUID.randomUUID();
        for (int attempt = 0; attempt < 5; attempt++) {
            loginPara(unknown, PASSWORD).andExpect(status().isUnauthorized());
        }
        loginPara(unknown, PASSWORD).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
    }

    @Test
    void meValidaJwtYClinicaActual() throws Exception {
        String token = login();
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(dentist.toString()))
                .andExpect(jsonPath("$.role").value("DENTIST"))
                .andExpect(jsonPath("$.clinicId").value(clinic.toString()))
                .andExpect(jsonPath("$.professionalId").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        int signature = token.lastIndexOf('.') + 1;
        char altered = token.charAt(signature) == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, signature) + altered + token.substring(signature + 1);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
        UUID updatedClinic = TestData.clinic(jdbc);
        UUID updatedProfessional = TestData.professional(jdbc, updatedClinic);
        jdbc.update("UPDATE app_user SET clinic_id = ?, professional_id = ? WHERE id = ?",
                updatedClinic, updatedProfessional, dentist);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aplicaAutorizacionDeMetodoYAdmiteRecepcionSinProfesional() throws Exception {
        UUID reception = TestData.user(jdbc, clinic, Role.RECEPTION, null);
        jdbc.update("UPDATE app_user SET password_hash = ? WHERE id = ?",
                new BCryptPasswordEncoder(12).encode(PASSWORD), reception);
        String receptionToken = token(loginPara(reception, PASSWORD).andExpect(status().isOk()).andReturn().getResponse());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + receptionToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("RECEPTION"));
        mvc.perform(get("/api/test/dentist").header("Authorization", "Bearer " + receptionToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/test/dentist").header("Authorization", "Bearer " + login()))
                .andExpect(status().isOk());
    }

    @Test
    void rotaCookieYLaBorraAlCerrarSesion() throws Exception {
        var initial = loginPara(dentist, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("Secure")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
                .andExpect(header().string("Set-Cookie", containsString("Path=/api/auth")))
                .andReturn().getResponse();
        var original = initial.getCookie("refresh_token");
        assertThat(original).isNotNull();
        assertThat(original.getMaxAge()).isEqualTo(604800);
        jdbc.update("UPDATE auth_refresh_session SET expires_at = expires_at - INTERVAL '1 day' WHERE user_id = ?",
                dentist);
        var rotated = mvc.perform(post("/api/auth/refresh").secure(true).cookie(original))
                .andExpect(status().isOk()).andReturn().getResponse();
        var successor = rotated.getCookie("refresh_token");
        assertThat(successor.getValue()).isNotEqualTo(original.getValue());
        assertThat(successor.getMaxAge()).isEqualTo(518400);
        mvc.perform(post("/api/auth/refresh").cookie(original)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/logout").secure(true).cookie(successor))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
        mvc.perform(post("/api/auth/refresh").cookie(successor)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token(rotated)))
                .andExpect(status().isOk());
    }

    @Test
    void rechazaRefreshAusenteYVencido() throws Exception {
        mvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        var cookie = loginPara(dentist, PASSWORD).andExpect(status().isOk())
                .andReturn().getResponse().getCookie("refresh_token");
        jdbc.update("UPDATE auth_refresh_session SET expires_at = expires_at - INTERVAL '7 days' WHERE user_id = ?",
                dentist);
        mvc.perform(post("/api/auth/refresh").cookie(cookie)).andExpect(status().isUnauthorized());
    }

    @Test
    void soloUnaRenovacionConcurrenteConsumeElRefresh() throws Exception {
        Cookie original = loginPara(dentist, PASSWORD).andExpect(status().isOk())
                .andReturn().getResponse().getCookie("refresh_token");
        var executor = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        try {
            var first = executor.submit(() -> refreshStatus(original, start));
            var second = executor.submit(() -> refreshStatus(original, start));
            assertThat(java.util.List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 401);
        } finally {
            executor.shutdownNow();
        }
    }

    private int refreshStatus(Cookie cookie, CyclicBarrier start) throws Exception {
        start.await(5, TimeUnit.SECONDS);
        return mvc.perform(post("/api/auth/refresh").cookie(cookie)).andReturn().getResponse().getStatus();
    }

    private String login() throws Exception {
        return token(loginPara(dentist, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andReturn().getResponse());
    }

    private ResultActions loginPara(UUID user, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").secure(true).contentType(APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of(
                        "email", "usuario-" + user + "@ficticio.test", "password", password))));
    }

    private String token(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString()).required("accessToken").asText();
    }

    private String turno(UUID requestedProfessional) throws Exception {
        return json.writeValueAsString(Map.of("patientId", patient, "serviceId", service,
                "professionalId", requestedProfessional, "chairId", chair, "startAt", START.toString()));
    }

    @RestController
    @TestComponent
    static class DentistProbe {
        @GetMapping("/api/test/dentist")
        @PreAuthorize("hasRole('DENTIST')")
        public String dentistOnly() {
            return "ok";
        }
    }

    @RestController
    @TestComponent
    static class PublicProbe {
        @GetMapping("/api/public/ping")
        public String ping() {
            return "publico";
        }

        @PostMapping("/api/public/reserva")
        public String reserva() {
            return "publico-post";
        }
    }
}
