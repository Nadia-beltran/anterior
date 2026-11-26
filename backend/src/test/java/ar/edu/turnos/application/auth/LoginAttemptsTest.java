package ar.edu.turnos.application.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginAttemptsTest {
    private final TestClock clock = new TestClock();
    private final LoginAttempts attempts = new LoginAttempts(clock, 2, 3, Duration.ofMinutes(15));

    @Test
    void limitaEmailEntreIpsYRecuperaAlVencer() {
        attempts.begin("cuenta", "ip-1");
        attempts.begin("cuenta", "ip-2");
        assertThrows(LoginAttempts.LimitExceeded.class, () -> attempts.begin("cuenta", "ip-3"));
        assertDoesNotThrow(() -> attempts.begin("otra", "ip-3"));
        clock.now = clock.now.plusSeconds(900);
        assertDoesNotThrow(() -> attempts.begin("cuenta", "ip-3"));
    }

    @Test
    void limitaIpEntreEmailsYLiberaElCupoSiElLoginEsValido() {
        attempts.begin("cuenta-1", "ip");
        attempts.begin("cuenta-2", "ip");
        var success = attempts.begin("cuenta-3", "ip");
        attempts.release(success);
        attempts.begin("cuenta-4", "ip");
        assertThrows(LoginAttempts.LimitExceeded.class, () -> attempts.begin("cuenta-5", "ip"));
        assertDoesNotThrow(() -> attempts.begin("cuenta-5", "otra-ip"));
    }

    private static final class TestClock extends Clock {
        private Instant now = Instant.EPOCH;

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        @Override public Instant instant() { return now; }
    }
}
