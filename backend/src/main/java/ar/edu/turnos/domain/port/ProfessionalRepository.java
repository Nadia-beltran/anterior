package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Professional;
import java.util.List;
import java.util.UUID;

public interface ProfessionalRepository extends BaseRepository<Professional, UUID> {
    List<Professional> findAllByClinicId(UUID clinicId);
}
