package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Chair;
import java.util.List;
import java.util.UUID;

public interface ChairRepository extends BaseRepository<Chair, UUID> {
    List<Chair> findAllByClinicId(UUID clinicId);
}
