package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.port.ClinicRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Arma la agenda agrupada por profesional, reutilizando la consulta con tenant forzado. */
@org.springframework.stereotype.Service
public class GetAgendaService {

    private static final DateTimeFormatter HORA_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final ListAppointmentsService listAppointmentsService;
    private final ClinicRepository clinics;
    private final StaffIdentityProvider identity;

    public GetAgendaService(ListAppointmentsService listAppointmentsService, ClinicRepository clinics,
                            StaffIdentityProvider identity) {
        this.listAppointmentsService = listAppointmentsService;
        this.clinics = clinics;
        this.identity = identity;
    }

    @Transactional(readOnly = true)
    public AgendaView get(Instant from, Instant to, UUID professionalId, UUID chairId) {
        var staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        Clinic clinic = clinics.findById(staff.clinicId())
                .orElseThrow(() -> new BusinessRuleException(AgendaErrorCode.CLINIC_NOT_FOUND,
                        "La clínica de la identidad no está disponible."));
        ZoneId zona = ZoneId.of(clinic.getTimezone());

        Map<UUID, List<Appointment>> porProfesional = new LinkedHashMap<>();
        for (Appointment appointment : listAppointmentsService.list(from, to, professionalId, chairId)) {
            porProfesional.computeIfAbsent(appointment.getProfessionalId(), clave -> new ArrayList<>())
                    .add(appointment);
        }
        List<AgendaView.ProfessionalGroup> grupos = porProfesional.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<UUID, List<Appointment>> e) ->
                        e.getValue().stream().map(Appointment::getStartAt).min(Instant::compareTo)
                                .orElse(Instant.MAX)).thenComparing(Map.Entry::getKey))
                .map(e -> new AgendaView.ProfessionalGroup(e.getKey(),
                        e.getValue().stream()
                                .sorted(Comparator.comparing(Appointment::getStartAt))
                                .map(a -> new AgendaView.AppointmentView(
                                        a.getId(), a.getPatientId(), a.getChairId(), a.getServiceId(),
                                        a.getStartAt(), a.getEndAt(),
                                        local(a.getStartAt(), zona), local(a.getEndAt(), zona),
                                        a.getStatus() == null ? null : a.getStatus().name()))
                                .toList()))
                .toList();
        return new AgendaView(clinic.getTimezone(), grupos);
    }

    private String local(Instant instant, ZoneId zona) {
        return HORA_LOCAL.format(instant.atZone(zona).toLocalDateTime().truncatedTo(ChronoUnit.MINUTES));
    }
}
