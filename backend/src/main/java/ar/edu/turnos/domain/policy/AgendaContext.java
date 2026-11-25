package ar.edu.turnos.domain.policy;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.domain.model.WorkingHours;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

/** Datos inmutables con los que la política evalúa un turno propuesto. */
public record AgendaContext(UUID clinicId, UUID professionalId, UUID chairId,
                            Instant startAt, Instant endAt, Service service,
                            List<WorkingHours> workingHours, List<ScheduleBlock> blocks,
                            List<Appointment> appointments, ZoneId clinicZone, Instant now) {
}
