package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Clinic;
import java.util.Optional;
import java.util.UUID;

public interface ClinicRepository extends BaseRepository<Clinic, UUID> {
    Optional<Clinic> findBySlug(String slug);
}
