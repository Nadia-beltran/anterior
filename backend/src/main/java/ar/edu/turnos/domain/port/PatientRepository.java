package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Patient;
import java.util.List;
import java.util.UUID;

public interface PatientRepository extends BaseRepository<Patient, UUID> {
    List<Patient> findAllByClinicId(UUID clinicId);
}
