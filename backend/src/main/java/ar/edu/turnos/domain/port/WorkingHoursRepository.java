package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.WorkingHours;
import java.util.List;
import java.util.UUID;

public interface WorkingHoursRepository extends BaseRepository<WorkingHours, UUID> {
    List<WorkingHours> findAllByProfessionalId(UUID professionalId);
}
