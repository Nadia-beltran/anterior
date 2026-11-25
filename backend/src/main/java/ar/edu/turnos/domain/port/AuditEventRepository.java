package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.AuditEvent;
import java.util.List;
import java.util.UUID;

public interface AuditEventRepository extends BaseRepository<AuditEvent, UUID> {
    List<AuditEvent> findAllByClinicId(UUID clinicId);
}
