package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.application.auth.RefreshSessions;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshSessionsAdapter implements RefreshSessions {
    private final JdbcTemplate jdbc;

    public RefreshSessionsAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void create(String hash, UUID userId, Instant expiresAt) {
        jdbc.update("INSERT INTO auth_refresh_session (token_hash, user_id, expires_at) VALUES (?, ?, ?)",
                hash, userId, Timestamp.from(expiresAt));
    }

    @Override
    public Optional<Session> rotate(String hash, String replacementHash, Instant now) {
        return jdbc.query("""
                UPDATE auth_refresh_session SET token_hash = ?
                WHERE token_hash = ? AND expires_at > ?
                RETURNING user_id, expires_at
                """, (rs, row) -> new Session(rs.getObject("user_id", UUID.class),
                        rs.getTimestamp("expires_at").toInstant()), replacementHash, hash, Timestamp.from(now))
                .stream().findFirst();
    }

    @Override
    public void revoke(String hash) {
        jdbc.update("DELETE FROM auth_refresh_session WHERE token_hash = ?", hash);
    }
}
