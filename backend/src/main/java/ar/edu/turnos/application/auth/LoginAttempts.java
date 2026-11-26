package ar.edu.turnos.application.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class LoginAttempts {
    private final Map<String, Window> emails = new HashMap<>();
    private final Map<String, Window> ips = new HashMap<>();
    private final Clock clock;
    private final Duration period;
    private final int emailLimit;
    private final int ipLimit;
    private Instant sweepAt = Instant.MIN;

    public LoginAttempts(Clock clock, @Value("${auth.login.email-limit:5}") int emailLimit,
            @Value("${auth.login.ip-limit:20}") int ipLimit,
            @Value("${auth.login.window:PT15M}") Duration period) {
        if (emailLimit < 1 || ipLimit < 1 || period.isZero() || period.isNegative()) {
            throw new IllegalArgumentException("Límites de login inválidos");
        }
        this.clock = clock;
        this.emailLimit = emailLimit;
        this.ipLimit = ipLimit;
        this.period = period;
    }

    synchronized Attempt begin(String email, String ip) {
        Instant now = clock.instant();
        if (!sweepAt.isAfter(now)) {
            emails.values().removeIf(window -> !window.endsAt.isAfter(now));
            ips.values().removeIf(window -> !window.endsAt.isAfter(now));
            sweepAt = now.plus(period);
        }
        Window address = window(ips, ip, now);
        if (address.count >= ipLimit) {
            throw new LimitExceeded();
        }
        Window account = window(emails, email, now);
        if (account.count >= emailLimit) {
            throw new LimitExceeded();
        }
        address.count++;
        account.count++;
        return new Attempt(account, address);
    }

    synchronized void release(Attempt attempt) {
        attempt.email.count--;
        attempt.ip.count--;
    }

    private Window window(Map<String, Window> windows, String key, Instant now) {
        return windows.compute(key, (ignored, current) -> current != null && current.endsAt.isAfter(now)
                ? current : new Window(now.plus(period)));
    }

    record Attempt(Window email, Window ip) {}

    private static final class Window {
        private final Instant endsAt;
        private int count;

        private Window(Instant endsAt) {
            this.endsAt = endsAt;
        }
    }

    public static class LimitExceeded extends RuntimeException {}
}
