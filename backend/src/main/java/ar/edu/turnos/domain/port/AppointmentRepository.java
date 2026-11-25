package ar.edu.turnos.domain.port;

import ar.edu.turnos.domain.model.Appointment;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends BaseRepository<Appointment, UUID> {
    List<Appointment> findAllByClinicId(UUID clinicId);

    /** Turnos activos de la clínica que se solapan con el intervalo, por profesional y/o sillón. */
    List<Appointment> findActiveOverlapping(UUID clinicId, UUID professionalId, UUID chairId,
                                            Instant startAt, Instant endAt);

    /** Turnos de la clínica en un rango, con filtros opcionales por profesional y sillón. */
    List<Appointment> findByRange(UUID clinicId, Instant from, Instant to, UUID professionalId, UUID chairId);

    /** Fuerza el flush para traducir violaciones de EXCLUDE dentro del caso de uso. */
    void flush();
}
