package ar.edu.turnos.application.auth;

import ar.edu.turnos.application.port.AuthenticatedStaff;

public interface AccessTokens {
    long LIFETIME_SECONDS = 900;

    String issue(AuthenticatedStaff staff);
}
