package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Traduce el principal disponible en el SecurityContextHolder al DTO de C-04. No valida tokens. */
@Component
public class SecurityContextStaffIdentityProvider implements StaffIdentityProvider {

    @Override
    public Optional<AuthenticatedStaff> currentStaff() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof StaffPrincipal principal)
                || principal.role() == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AuthenticatedStaff(
                    principal.userId(), Role.valueOf(principal.role()), principal.clinicId(), principal.professionalId()));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
