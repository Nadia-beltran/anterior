package ar.edu.turnos.application.port;

import ar.edu.turnos.domain.model.Role;

import java.util.UUID;

/**
 * Identidad del staff autenticado, desacoplada de la implementación de C-03.
 * La clínica y el rol siempre provienen de la identidad, nunca del cuerpo de la solicitud.
 */
public record AuthenticatedStaff(UUID userId, Role role, UUID clinicId, UUID professionalId) {

    public AuthenticatedStaff {
        if (userId == null) {
            throw new IllegalArgumentException("userId es obligatorio");
        }
        if (role == null) {
            throw new IllegalArgumentException("role es obligatorio");
        }
        if (clinicId == null) {
            throw new IllegalArgumentException("clinicId es obligatorio");
        }
        if (role == Role.DENTIST && professionalId == null) {
            throw new IllegalArgumentException("un DENTIST debe tener professionalId");
        }
    }
}
