package ar.edu.turnos.application.auth;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshSessions {
    record Session(UUID userId, Instant expiresAt) {}

    void create(String hash, UUID userId, Instant expiresAt);

    Optional<Session> rotate(String hash, String replacementHash, Instant now);

    void revoke(String hash);
}
