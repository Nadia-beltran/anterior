package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Service;
import java.util.List;
import java.util.UUID;

public interface ServiceRepository extends BaseRepository<Service, UUID> {
    List<Service> findAllByClinicId(UUID clinicId);
}
