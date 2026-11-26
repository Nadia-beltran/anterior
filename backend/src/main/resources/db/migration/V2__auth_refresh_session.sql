CREATE TABLE auth_refresh_session (
    token_hash CHAR(64) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_auth_refresh_session_user ON auth_refresh_session(user_id);
CREATE INDEX ix_auth_refresh_session_expiry ON auth_refresh_session(expires_at);
