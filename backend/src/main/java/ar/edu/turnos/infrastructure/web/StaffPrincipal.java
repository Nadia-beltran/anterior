package ar.edu.turnos.infrastructure.web;

import java.util.UUID;

/**
 * Forma mínima del principal de staff que necesita C-04.
 * C-03 proveerá el principal real; el adapter de identidad es el único punto a ajustar.
 */
public interface StaffPrincipal {
    UUID userId();

    String role();

    UUID clinicId();

    UUID professionalId();
}
