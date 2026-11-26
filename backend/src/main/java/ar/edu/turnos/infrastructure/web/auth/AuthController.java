package ar.edu.turnos.infrastructure.web.auth;

import ar.edu.turnos.application.auth.AccessTokens;
import ar.edu.turnos.application.auth.LoginAttempts;
import ar.edu.turnos.application.auth.StaffSessions;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.infrastructure.web.StaffPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String REFRESH_COOKIE = "refresh_token";
    private final StaffSessions sessions;
    private final Clock clock;
    private final boolean dev;

    public AuthController(StaffSessions sessions, Clock clock, Environment environment) {
        this.sessions = sessions;
        this.clock = clock;
        this.dev = environment.acceptsProfiles(Profiles.of("dev"));
    }

    @PostMapping("/login")
    ResponseEntity<AccessResponse> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        return tokenResponse(sessions.login(body.email(), body.password(), request.getRemoteAddr()), request);
    }

    @PostMapping("/refresh")
    ResponseEntity<AccessResponse> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refresh,
            HttpServletRequest request) {
        return tokenResponse(sessions.refresh(refresh), request);
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refresh,
            HttpServletRequest request) {
        sessions.logout(refresh);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO, request)).build();
    }

    @GetMapping("/me")
    ResponseEntity<StaffResponse> me(@AuthenticationPrincipal StaffPrincipal staff) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new StaffResponse(staff.userId(), staff.role(), staff.clinicId()));
    }

    @ExceptionHandler(UnauthenticatedException.class)
    ProblemDetail unauthorized() {
        return problem(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Credenciales inválidas");
    }

    @ExceptionHandler(LoginAttempts.LimitExceeded.class)
    ProblemDetail rateLimited() {
        return problem(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED",
                "Límite de intentos de inicio de sesión alcanzado");
    }

    private ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setProperty("code", code);
        return body;
    }

    private ResponseEntity<AccessResponse> tokenResponse(StaffSessions.Tokens tokens, HttpServletRequest request) {
        Duration remaining = Duration.between(clock.instant(), tokens.refreshExpiresAt());
        if (remaining.isNegative()) {
            remaining = Duration.ZERO;
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie(tokens.refreshToken(), remaining, request))
                .body(new AccessResponse(tokens.accessToken(), AccessTokens.LIFETIME_SECONDS));
    }

    private String cookie(String value, Duration maxAge, HttpServletRequest request) {
        boolean localHttp = dev && !request.isSecure()
                && ("localhost".equals(request.getServerName()) || "127.0.0.1".equals(request.getServerName()));
        return ResponseCookie.from(REFRESH_COOKIE, value).httpOnly(true).secure(!localHttp)
                .sameSite("Lax").path("/api/auth").maxAge(maxAge).build().toString();
    }

    record LoginRequest(@NotBlank @Email @Size(max = 160) String email, @NotBlank @Size(max = 72) String password) {}
    record AccessResponse(String accessToken, long expiresIn) {}
    record StaffResponse(UUID userId, String role, UUID clinicId) {}
}
