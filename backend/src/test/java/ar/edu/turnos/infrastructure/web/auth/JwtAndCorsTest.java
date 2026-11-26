package ar.edu.turnos.infrastructure.web.auth;

import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.cors.DefaultCorsProcessor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtAndCorsTest {
    private static final Instant NOW = Instant.parse("2030-02-01T12:00:00Z");
    private final AuthSecurityConfig config = new AuthSecurityConfig();

    @Test
    void firmaJwtYRechazaAlVencerExactamente() {
        var key = config.jwtSigningKey(Base64.getEncoder().encodeToString(new byte[32]));
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        var jwt = new JwtStaffAuthentication(config.jwtEncoder(key), null, clock);
        UUID id = UUID.randomUUID();
        UUID clinic = UUID.randomUUID();
        String token = jwt.issue(new AuthenticatedStaff(id, Role.RECEPTION, clinic, null));
        var decoded = config.jwtDecoder(key, clock).decode(token);
        assertThat(decoded.getSubject()).isEqualTo(id.toString());
        assertThat(decoded.getExpiresAt()).isEqualTo(NOW.plusSeconds(900));
        assertThat(decoded.getClaimAsString("clinic_id")).isEqualTo(clinic.toString());
        var expired = config.jwtDecoder(key, Clock.fixed(NOW.plusSeconds(900), ZoneOffset.UTC));
        assertThatThrownBy(() -> expired.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void corsValidaOrigenExactoEnPreflightYPost() throws Exception {
        for (String method : new String[]{"OPTIONS", "POST"}) {
            var allowed = cors(method, "http://localhost:5173", "dev", "http://localhost:5173");
            assertThat(allowed.getHeader("Access-Control-Allow-Origin")).isEqualTo("http://localhost:5173");
            assertThat(allowed.getHeader("Access-Control-Allow-Credentials")).isEqualTo("true");
            var denied = cors(method, "http://localhost:5174", "dev", "http://localhost:5173");
            assertThat(denied.getStatus()).isEqualTo(403);
            assertThat(denied.getHeader("Access-Control-Allow-Origin")).isNull();
        }
    }

    @Test
    void corsNoRegistraFuenteSinOrigenConfiguradoNiFueraDeDev() throws Exception {
        var dev = new MockEnvironment();
        dev.setActiveProfiles("dev");
        assertThat(config.staffCors(dev, "")).isNull();
        var prod = new MockEnvironment();
        prod.setActiveProfiles("prod");
        assertThat(config.staffCors(prod, "http://localhost:5173")).isNull();
        var sinFuente = cors("POST", "http://localhost:5174", "prod", "http://localhost:5173");
        assertThat(sinFuente.getStatus()).isEqualTo(200);
        assertThat(sinFuente.getHeader("Access-Control-Allow-Origin")).isNull();
    }

    private MockHttpServletResponse cors(String method, String origin, String profile, String configured)
            throws Exception {
        var env = new MockEnvironment();
        env.setActiveProfiles(profile);
        var request = new MockHttpServletRequest(method, "/api/auth/login");
        request.setServerPort(8080);
        request.addHeader("Origin", origin);
        if ("OPTIONS".equals(method)) {
            request.addHeader("Access-Control-Request-Method", "POST");
            request.addHeader("Access-Control-Request-Headers", "content-type");
        }
        var response = new MockHttpServletResponse();
        var source = config.staffCors(env, configured);
        if (source != null) {
            new DefaultCorsProcessor().processRequest(source.getCorsConfiguration(request), request, response);
        }
        return response;
    }
}
