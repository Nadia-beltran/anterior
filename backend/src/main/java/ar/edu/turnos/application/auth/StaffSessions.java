package ar.edu.turnos.application.auth;

import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.domain.port.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class StaffSessions {
    private static final Duration REFRESH_LIFETIME = Duration.ofDays(7);

    private final UserRepository users;
    private final StaffAccounts accounts;
    private final PasswordEncoder passwords;
    private final AccessTokens accessTokens;
    private final RefreshSessions sessions;
    private final LoginAttempts attempts;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final String dummyHash;

    public StaffSessions(UserRepository users, StaffAccounts accounts, PasswordEncoder passwords,
            AccessTokens accessTokens, RefreshSessions sessions, LoginAttempts attempts, Clock clock) {
        this.users = users;
        this.accounts = accounts;
        this.passwords = passwords;
        this.accessTokens = accessTokens;
        this.sessions = sessions;
        this.attempts = attempts;
        this.clock = clock;
        this.dummyHash = passwords.encode(newRefresh());
    }

    @Transactional
    public Tokens login(String email, String password, String ip) {
        String address = email.trim();
        var attempt = attempts.begin(address.toLowerCase(Locale.ROOT), ip);
        AuthenticatedStaff staff;
        try {
            var user = users.findByEmail(address);
            String storedHash = user.map(account -> account.getPasswordHash()).orElse(dummyHash);
            if (password.getBytes(StandardCharsets.UTF_8).length > 72
                    || !passwords.matches(password, storedHash) || user.isEmpty()) {
                throw new UnauthenticatedException();
            }
            staff = accounts.identity(user.get());
        } catch (UnauthenticatedException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            attempts.release(attempt);
            throw ex;
        }
        attempts.release(attempt);
        String refresh = newRefresh();
        Instant expiresAt = clock.instant().plus(REFRESH_LIFETIME);
        sessions.create(hash(refresh), staff.userId(), expiresAt);
        return new Tokens(accessTokens.issue(staff), refresh, expiresAt);
    }

    @Transactional
    public Tokens refresh(String refresh) {
        if (refresh == null || refresh.length() != 43) {
            throw new UnauthenticatedException();
        }
        String replacement = newRefresh();
        var session = sessions.rotate(hash(refresh), hash(replacement), clock.instant())
                .orElseThrow(UnauthenticatedException::new);
        return new Tokens(accessTokens.issue(accounts.current(session.userId())), replacement, session.expiresAt());
    }

    @Transactional
    public void logout(String refresh) {
        if (refresh != null && refresh.length() == 43) {
            sessions.revoke(hash(refresh));
        }
    }

    private String newRefresh() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }

    public record Tokens(String accessToken, String refreshToken, Instant refreshExpiresAt) {}
}
