package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Appointment;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends BaseRepository<Appointment, UUID> {
    List<Appointment> findAllByClinicId(UUID clinicId);
}
