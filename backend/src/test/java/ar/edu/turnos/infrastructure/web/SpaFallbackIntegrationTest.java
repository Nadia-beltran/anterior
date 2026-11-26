package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SpaFallbackIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void loginSirveElIndexDelFrontend() {
        assertSpaServed("/login");
    }

    @Test
    void agendaSirveElIndexDelFrontend() {
        assertSpaServed("/agenda");
    }

    @Test
    void adminSirveElIndexDelFrontend() {
        assertSpaServed("/admin");
    }

    @Test
    void auditSirveElIndexDelFrontend() {
        assertSpaServed("/audit");
    }

    @Test
    void healthSigueRespondiendo200() {
        ResponseEntity<String> response = rest.getForEntity("/api/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    void unaRutaApiInexistenteNoSirveElIndex() {
        ResponseEntity<String> response = rest.getForEntity("/api/public/ruta-inexistente", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).doesNotContain("<div id=\"app\">").doesNotContain("/assets/index-");
    }

    private void assertSpaServed(String path) {
        ResponseEntity<String> response = rest.getForEntity(path, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("<div id=\"app\">").contains("/assets/index-");
    }
}
