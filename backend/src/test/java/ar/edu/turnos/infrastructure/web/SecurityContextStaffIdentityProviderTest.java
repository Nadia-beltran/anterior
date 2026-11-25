package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityContextStaffIdentityProviderTest {

    private final StaffIdentityProvider provider = new SecurityContextStaffIdentityProvider();

    @BeforeEach
    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void principalDePruebaSeMapeaAlDtoSinEmitirTokens() {
        UUID userId = UUID.randomUUID();
        UUID clinicId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(userId, "DENTIST", clinicId, professionalId), null, List.of()));

        AuthenticatedStaff staff = provider.currentStaff().orElseThrow();

        assertEquals(userId, staff.userId());
        assertEquals(Role.DENTIST, staff.role());
        assertEquals(clinicId, staff.clinicId());
        assertEquals(professionalId, staff.professionalId());
    }

    @Test
    void recepcionSeMapeaSinProfesional() {
        UUID userId = UUID.randomUUID();
        UUID clinicId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(userId, "RECEPTION", clinicId, null), null, List.of()));

        AuthenticatedStaff staff = provider.currentStaff().orElseThrow();

        assertEquals(userId, staff.userId());
        assertEquals(Role.RECEPTION, staff.role());
        assertEquals(clinicId, staff.clinicId());
        assertNull(staff.professionalId());
    }

    @Test
    void sinPrincipalNoEntregaIdentidad() {
        assertTrue(provider.currentStaff().isEmpty());
    }

    @Test
    void principalDeOtroTipoNoEntregaIdentidad() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("usuario-ficticio", null, List.of()));

        assertTrue(provider.currentStaff().isEmpty());
    }

    @Test
    void rolDesconocidoNoEntregaIdentidad() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TestStaffPrincipal(UUID.randomUUID(), "ADMIN", UUID.randomUUID(), null), null, List.of()));

        assertTrue(provider.currentStaff().isEmpty());
    }

    private record TestStaffPrincipal(UUID userId, String role, UUID clinicId, UUID professionalId)
            implements StaffPrincipal {
    }
}
