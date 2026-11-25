package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.InvalidRequestException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.domain.model.WorkingHours;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.ClinicRepository;
import ar.edu.turnos.domain.port.ScheduleBlockRepository;
import ar.edu.turnos.domain.port.WorkingHoursRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Huecos libres reutilizables: WorkingHours menos turnos activos y ScheduleBlock. */
@org.springframework.stereotype.Service
public class FindAvailableSlotsService {

    private static final DateTimeFormatter HORA_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final AppointmentRepository appointments;
    private final WorkingHoursRepository workingHours;
    private final ScheduleBlockRepository blocks;
    private final ClinicRepository clinics;
    private final StaffIdentityProvider identity;
    private final Clock clock;

    public FindAvailableSlotsService(AppointmentRepository appointments, WorkingHoursRepository workingHours,
                                     ScheduleBlockRepository blocks, ClinicRepository clinics,
                                     StaffIdentityProvider identity, Clock clock) {
        this.appointments = appointments;
        this.workingHours = workingHours;
        this.blocks = blocks;
        this.clinics = clinics;
        this.identity = identity;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AvailabilityView find(Instant from, Instant to, UUID professionalId, UUID chairId,
                                 int durationMinutes) {
        validarParametros(from, to, durationMinutes);
        var staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        UUID profesional = resolvedProfessional(staff, professionalId);
        Clinic clinic = clinics.findById(staff.clinicId())
                .orElseThrow(() -> new BusinessRuleException(AgendaErrorCode.CLINIC_NOT_FOUND,
                        "La clínica de la identidad no está disponible."));
        ZoneId zona = ZoneId.of(clinic.getTimezone());

        LocalDate inicio = from != null ? from.atZone(zona).toLocalDate()
                : LocalDate.now(clock.withZone(zona));
        LocalDate fin = to != null ? to.minusNanos(1).atZone(zona).toLocalDate() : inicio.plusDays(6);
        List<AvailabilityView.SlotView> slots = new ArrayList<>();
        for (LocalDate fecha = inicio; !fecha.isAfter(fin); fecha = fecha.plusDays(1)) {
            for (WorkingHours horario : workingHours.findAllByProfessionalId(profesional)) {
                if (horario.getWeekday() != fecha.getDayOfWeek().getValue()
                        || horario.getStartTime() == null || horario.getEndTime() == null) {
                    continue;
                }
                Instant ventanaInicio = ZonedDateTime.of(fecha, horario.getStartTime(), zona).toInstant();
                Instant ventanaFin = ZonedDateTime.of(fecha, horario.getEndTime(), zona).toInstant();
                for (Intervalo libre : restarOcupados(staff.clinicId(), profesional, chairId,
                        ventanaInicio, ventanaFin)) {
                    generarSlots(libre, durationMinutes, zona, slots);
                }
            }
        }
        slots.sort(Comparator.comparing(AvailabilityView.SlotView::startAt));
        return new AvailabilityView(clinic.getTimezone(), slots);
    }

    private static void validarParametros(Instant from, Instant to, int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new InvalidRequestException("durationMinutes debe ser positivo");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("El rango solicitado es inválido.");
        }
    }

    private UUID resolvedProfessional(AuthenticatedStaff staff, UUID solicitado) {
        if (staff.role() == Role.DENTIST) {
            return staff.professionalId();
        }
        return solicitado;
    }

    private List<Intervalo> restarOcupados(UUID clinicId, UUID profesional, UUID chairId,
                                           Instant inicio, Instant fin) {
        List<Intervalo> libres = new ArrayList<>();
        libres.add(new Intervalo(inicio, fin));

        Map<UUID, Appointment> ocupados = new LinkedHashMap<>();
        for (Appointment a : appointments.findActiveOverlapping(clinicId, profesional, null, inicio, fin)) {
            ocupados.put(a.getId(), a);
        }
        if (chairId != null) {
            for (Appointment a : appointments.findActiveOverlapping(clinicId, null, chairId, inicio, fin)) {
                ocupados.put(a.getId(), a);
            }
        }
        for (ScheduleBlock bloque : blocks.findAllByClinicId(clinicId)) {
            if (aplicaBloque(bloque, clinicId, profesional, chairId, inicio, fin)) {
                libres = restar(libres, bloque.getStartAt(), bloque.getEndAt());
            }
        }
        for (Appointment a : ocupados.values().stream()
                .sorted(Comparator.comparing(Appointment::getStartAt)).toList()) {
            libres = restar(libres, a.getStartAt(), a.getEndAt());
        }
        return libres;
    }

    private boolean aplicaBloque(ScheduleBlock bloque, UUID clinicId, UUID profesional, UUID chairId,
                                  Instant inicio, Instant fin) {
        if (bloque == null || !clinicId.equals(bloque.getClinicId())
                || !seSolapan(inicio, fin, bloque.getStartAt(), bloque.getEndAt())) {
            return false;
        }
        if (bloque.getProfessionalId() == null && bloque.getChairId() == null) {
            return true;
        }
        return profesional.equals(bloque.getProfessionalId())
                || (chairId != null && chairId.equals(bloque.getChairId()));
    }

    private List<Intervalo> restar(List<Intervalo> libres, Instant ocupadoInicio, Instant ocupadoFin) {
        if (!seSolapan(ocupadoInicio, ocupadoFin, libres)) {
            return libres;
        }
        List<Intervalo> resultado = new ArrayList<>();
        for (Intervalo libre : libres) {
            if (!seSolapan(libre.inicio(), libre.fin(), ocupadoInicio, ocupadoFin)) {
                resultado.add(libre);
                continue;
            }
            if (ocupadoInicio.isAfter(libre.inicio())) {
                resultado.add(new Intervalo(libre.inicio(), ocupadoInicio));
            }
            if (ocupadoFin.isBefore(libre.fin())) {
                resultado.add(new Intervalo(ocupadoFin, libre.fin()));
            }
        }
        return resultado;
    }

    private boolean seSolapan(Instant aInicio, Instant aFin, List<Intervalo> intervalos) {
        return intervalos.stream().anyMatch(i -> seSolapan(aInicio, aFin, i.inicio(), i.fin()));
    }

    private boolean seSolapan(Instant aInicio, Instant aFin, Instant bInicio, Instant bFin) {
        return aInicio.isBefore(bFin) && aFin.isAfter(bInicio);
    }

    private void generarSlots(Intervalo libre, int durationMinutes, ZoneId zona,
                              List<AvailabilityView.SlotView> slots) {
        long duracion = durationMinutes * 60L;
        for (Instant inicio = libre.inicio();
             !inicio.plusSeconds(duracion).isAfter(libre.fin());
             inicio = inicio.plusSeconds(duracion)) {
            slots.add(new AvailabilityView.SlotView(inicio, inicio.plusSeconds(duracion),
                    local(inicio, zona), local(inicio.plusSeconds(duracion), zona)));
        }
    }

    private String local(Instant instant, ZoneId zona) {
        return HORA_LOCAL.format(instant.atZone(zona).toLocalDateTime());
    }

    private record Intervalo(Instant inicio, Instant fin) {
    }
}
