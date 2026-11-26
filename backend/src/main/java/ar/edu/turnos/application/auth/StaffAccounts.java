package ar.edu.turnos.application.auth;

import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.model.User;
import ar.edu.turnos.domain.port.ProfessionalRepository;
import ar.edu.turnos.domain.port.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class StaffAccounts {
    private final UserRepository users;
    private final ProfessionalRepository professionals;

    public StaffAccounts(UserRepository users, ProfessionalRepository professionals) {
        this.users = users;
        this.professionals = professionals;
    }

    public AuthenticatedStaff current(UUID id) {
        return identity(users.findById(id).orElseThrow(UnauthenticatedException::new));
    }

    public AuthenticatedStaff identity(User user) {
        if (!user.isActive()) {
            throw new UnauthenticatedException();
        }
        UUID professionalId = user.getProfessionalId();
        if (user.getRole() == Role.DENTIST && (professionalId == null
                || professionals.findById(professionalId)
                        .filter(p -> user.getClinicId().equals(p.getClinicId())).isEmpty())) {
            throw new UnauthenticatedException();
        }
        return new AuthenticatedStaff(user.getId(), user.getRole(), user.getClinicId(), professionalId);
    }
}
