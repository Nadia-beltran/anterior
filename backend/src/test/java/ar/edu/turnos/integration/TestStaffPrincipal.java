package ar.edu.turnos.integration;

import ar.edu.turnos.infrastructure.web.StaffPrincipal;

import java.util.UUID;

/** Principal ficticio para colocar en SecurityContextHolder en tests de servicio y API. */
public record TestStaffPrincipal(UUID userId, String role, UUID clinicId, UUID professionalId)
        implements StaffPrincipal {
}
