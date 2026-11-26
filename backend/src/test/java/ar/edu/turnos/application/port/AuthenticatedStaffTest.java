package ar.edu.turnos.application.port;

import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.infrastructure.web.SecurityContextStaffIdentityProvider;
import ar.edu.turnos.infrastructure.web.StaffPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ejercita el adapter de identidad real y la validación del record, no un doble de prueba. */
class AuthenticatedStaffTest {

    private final SecurityContextStaffIdentityProvider provider = new SecurityContextStaffIdentityProvider();

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void adapterRealTraduceLaIdentidadDelPrincipal() {
        UUID userId = UUID.randomUUID();
        UUID clinicId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();
        autenticar(new PrincipalFicticio(userId, "DENTIST", clinicId, professionalId));

        AuthenticatedStaff staff = provider.currentStaff().orElseThrow();

        assertEquals(userId, staff.userId());
        assertEquals(Role.DENTIST, staff.role());
        assertEquals(clinicId, staff.clinicId());
        assertEquals(professionalId, staff.professionalId());
    }

    @Test
    void adapterRealAceptaRecepcionSinProfesional() {
        UUID userId = UUID.randomUUID();
        UUID clinicId = UUID.randomUUID();
        autenticar(new PrincipalFicticio(userId, "RECEPTION", clinicId, null));

        AuthenticatedStaff staff = provider.currentStaff().orElseThrow();

        assertEquals(Role.RECEPTION, staff.role());
        assertEquals(clinicId, staff.clinicId());
        assertNull(staff.professionalId());
    }

    @Test
    void adapterRealRechazaDentistaSinProfesional() {
        autenticar(new PrincipalFicticio(UUID.randomUUID(), "DENTIST", UUID.randomUUID(), null));

        assertTrue(provider.currentStaff().isEmpty());
    }

    @Test
    void adapterRealSinAutenticacionNoEntregaStaff() {
        assertTrue(provider.currentStaff().isEmpty());
    }

    @Test
    void recordRechazaIdentidadIncompleta() {
        UUID userId = UUID.randomUUID();
        UUID clinicId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedStaff(null, Role.RECEPTION, clinicId, null));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedStaff(userId, null, clinicId, null));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedStaff(userId, Role.RECEPTION, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedStaff(userId, Role.DENTIST, clinicId, null));
    }

    private static void autenticar(StaffPrincipal principal) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, List.of()));
    }

    private record PrincipalFicticio(UUID userId, String role, UUID clinicId, UUID professionalId)
            implements StaffPrincipal {
    }
}
