package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.ScheduleBlock;
import java.util.List;
import java.util.UUID;

public interface ScheduleBlockRepository extends BaseRepository<ScheduleBlock, UUID> {
    List<ScheduleBlock> findAllByClinicId(UUID clinicId);
}
