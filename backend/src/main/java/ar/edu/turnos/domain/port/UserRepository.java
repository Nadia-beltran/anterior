package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends BaseRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findAllByClinicId(UUID clinicId);
}
