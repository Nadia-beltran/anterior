package ar.edu.turnos.application.port;

import java.util.Optional;

/** Puerto de identidad de staff: entrega la identidad vigente o ninguna. */
public interface StaffIdentityProvider {
    Optional<AuthenticatedStaff> currentStaff();
}
