package ar.edu.turnos.domain.policy;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.domain.model.WorkingHours;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Política pura de agenda: sin Spring, sin repositorios y sin reloj implícito. */
public final class AgendaPolicy {

    private AgendaPolicy() {
    }

    public static Optional<AgendaViolation> validateProfessionalOverlap(UUID clinicId, UUID professionalId,
                                                                         Instant startAt, Instant endAt,
                                                                         List<Appointment> existing) {
        if (professionalId == null) {
            return Optional.empty();
        }
        boolean overlaps = hasOverlap(clinicId, existing, startAt, endAt,
                a -> professionalId.equals(a.getProfessionalId()));
        return overlaps
                ? Optional.of(new AgendaViolation(AgendaErrorCode.PROFESSIONAL_OVERLAP,
                        "El profesional ya tiene un turno activo en ese intervalo."))
                : Optional.empty();
    }

    public static Optional<AgendaViolation> validateChairOverlap(UUID clinicId, UUID chairId,
                                                                  Instant startAt, Instant endAt,
                                                                  List<Appointment> existing) {
        if (chairId == null) {
            return Optional.empty();
        }
        boolean overlaps = hasOverlap(clinicId, existing, startAt, endAt,
                a -> chairId.equals(a.getChairId()));
        return overlaps
                ? Optional.of(new AgendaViolation(AgendaErrorCode.CHAIR_OVERLAP,
                        "El sillón ya tiene un turno activo en ese intervalo."))
                : Optional.empty();
    }

    private static boolean hasOverlap(UUID clinicId, List<Appointment> existing,
                                      Instant startAt, Instant endAt,
                                      java.util.function.Predicate<Appointment> sameResource) {
        return existing.stream()
                .filter(Objects::nonNull)
                .filter(a -> a.getStatus() != null && a.getStatus().occupiesSlot())
                .filter(a -> clinicId.equals(a.getClinicId()))
                .filter(sameResource)
                .anyMatch(a -> overlaps(startAt, endAt, a.getStartAt(), a.getEndAt()));
    }

    public static Optional<AgendaViolation> validateScheduleBlocks(UUID clinicId, UUID professionalId, UUID chairId,
                                                                    Instant startAt, Instant endAt,
                                                                    List<ScheduleBlock> blocks) {
        if (blocks != null && blocks.stream()
                .filter(Objects::nonNull)
                .filter(b -> clinicId.equals(b.getClinicId()))
                .filter(b -> (professionalId != null && professionalId.equals(b.getProfessionalId()))
                        || (chairId != null && chairId.equals(b.getChairId())))
                .anyMatch(b -> overlaps(startAt, endAt, b.getStartAt(), b.getEndAt()))) {
            return Optional.of(new AgendaViolation(AgendaErrorCode.SCHEDULE_BLOCKED,
                    "El horario solicitado está bloqueado."));
        }
        return Optional.empty();
    }

    public static Optional<AgendaViolation> validateDuration(Instant startAt, Instant endAt, Service service) {
        if (service == null || startAt == null || endAt == null
                || !endAt.equals(startAt.plusSeconds(service.getDurationMinutes() * 60L))) {
            return Optional.of(new AgendaViolation(AgendaErrorCode.INVALID_DURATION,
                    "La duración del turno debe derivar de la prestación."));
        }
        return Optional.empty();
    }

    public static Optional<AgendaViolation> validateNotPast(Instant startAt, Instant now) {
        if (startAt == null || now == null || startAt.isBefore(now)) {
            return Optional.of(new AgendaViolation(AgendaErrorCode.APPOINTMENT_IN_PAST,
                    "No se puede reservar un turno en el pasado."));
        }
        return Optional.empty();
    }

    public static Optional<AgendaViolation> validateWorkingHours(Instant startAt, Instant endAt,
                                                                  List<WorkingHours> hours, ZoneId zone) {
        if (startAt == null || endAt == null || zone == null || hours == null || hours.isEmpty()) {
            return outsideWorkingHours();
        }
        ZonedDateTime inicio = startAt.atZone(zone);
        ZonedDateTime fin = endAt.atZone(zone);
        int weekday = inicio.getDayOfWeek().getValue();
        boolean dentro = hours.stream()
                .filter(Objects::nonNull)
                .filter(h -> h.getWeekday() == weekday)
                .filter(h -> h.getStartTime() != null && h.getEndTime() != null)
                .filter(h -> inicio.toLocalDate().equals(fin.toLocalDate()))
                .filter(h -> !fin.toLocalTime().isBefore(inicio.toLocalTime()))
                .anyMatch(h -> !inicio.toLocalTime().isBefore(h.getStartTime())
                        && !fin.toLocalTime().isAfter(h.getEndTime()));
        return dentro ? Optional.empty() : outsideWorkingHours();
    }

    private static Optional<AgendaViolation> outsideWorkingHours() {
        return Optional.of(new AgendaViolation(AgendaErrorCode.OUTSIDE_WORKING_HOURS,
                "El turno debe estar dentro del horario de trabajo del profesional."));
    }

    /** Evalúa todas las reglas en orden determinista y devuelve la primera violación. */
    public static Optional<AgendaViolation> validate(AgendaContext context) {
        if (context == null) {
            throw new IllegalArgumentException("context es obligatorio");
        }
        return validateNotPast(context.startAt(), context.now())
                .or(() -> validateDuration(context.startAt(), context.endAt(), context.service()))
                .or(() -> validateWorkingHours(context.startAt(), context.endAt(),
                        context.workingHours(), context.clinicZone()))
                .or(() -> validateScheduleBlocks(context.clinicId(), context.professionalId(), context.chairId(),
                        context.startAt(), context.endAt(), context.blocks()))
                .or(() -> validateProfessionalOverlap(context.clinicId(), context.professionalId(),
                        context.startAt(), context.endAt(), context.appointments()))
                .or(() -> validateChairOverlap(context.clinicId(), context.chairId(),
                        context.startAt(), context.endAt(), context.appointments()));
    }

    /** Borde abierto RN-AG-03: nuevoStart < existenteEnd && nuevoEnd > existenteStart. */
    static boolean overlaps(Instant newStart, Instant newEnd, Instant existingStart, Instant existingEnd) {
        return newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart);
    }
}
