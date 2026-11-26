package ar.edu.turnos.infrastructure.web.auth;

import ar.edu.turnos.application.auth.StaffAccounts;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Configuration
@EnableMethodSecurity
public class AuthSecurityConfig {
    @Bean
    SecurityFilterChain staffSecurity(HttpSecurity http, JwtStaffAuthentication jwt,
            UrlBasedCorsConfigurationSource staffCors) throws Exception {
        AuthenticationEntryPoint unauthorized = (req, res, ex) -> {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setHeader("WWW-Authenticate", "Bearer");
            res.setContentType("application/problem+json");
            res.getWriter().write("""
                    {"status":401,"title":"No autenticado","detail":"Se requiere una identidad de staff válida","code":"UNAUTHENTICATED"}
                    """);
        };
        return http
                .cors(cors -> cors.configurationSource(staffCors))
                // Las operaciones con cookie se limitan a POST y el filtro CORS valida su origen.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout")
                                .permitAll()
                        .requestMatchers("/api/**").hasAnyRole("RECEPTION", "DENTIST")
                        .anyRequest().permitAll())
                .exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized))
                .oauth2ResourceServer(resource -> resource.authenticationEntryPoint(unauthorized)
                        .jwt(config -> config.jwtAuthenticationConverter(jwt)))
                .build();
    }

    @Bean
    UrlBasedCorsConfigurationSource staffCors(Environment environment, @Value("${CORS_ORIGIN:}") String origin) {
        var cors = new CorsConfiguration();
        if (environment.acceptsProfiles(Profiles.of("dev")) && !origin.isBlank()) {
            if (!origin.matches("https?://(?:[a-zA-Z0-9.-]+|\\[[0-9a-fA-F:]+\\])(?::[0-9]{1,5})?")) {
                throw new IllegalArgumentException("CORS_ORIGIN debe ser un origen HTTP exacto");
            }
            cors.setAllowedOrigins(List.of(origin));
            cors.setAllowedMethods(List.of("GET", "POST"));
            cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
            cors.setAllowCredentials(true);
        }
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecretKey jwtSigningKey(@Value("${JWT_SECRET:}") String encoded) {
        byte[] key = Base64.getDecoder().decode(encoded);
        if (key.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET requiere al menos 32 bytes codificados en Base64");
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtStaffAuthentication jwtStaffAuthentication(JwtEncoder encoder, StaffAccounts accounts, Clock clock) {
        return new JwtStaffAuthentication(encoder, accounts, clock);
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSigningKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSigningKey, Clock clock) {
        var decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey).macAlgorithm(MacAlgorithm.HS256).build();
        var timestamp = new JwtTimestampValidator(Duration.ZERO);
        timestamp.setClock(clock);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(timestamp,
                new JwtIssuerValidator(JwtStaffAuthentication.ISSUER),
                new JwtClaimValidator<String>("token_use", JwtStaffAuthentication.ACCESS_TYPE::equals),
                new JwtClaimValidator<Instant>("exp", expiry -> expiry != null && expiry.isAfter(clock.instant())),
                new JwtClaimValidator<String>("sub", Objects::nonNull)));
        return decoder;
    }
}
