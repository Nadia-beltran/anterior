package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.ClinicRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

/** Consulta de turnos con tenant forzado desde la identidad y rango por defecto en la zona de la clínica. */
@org.springframework.stereotype.Service
public class ListAppointmentsService {

    private final AppointmentRepository appointments;
    private final ClinicRepository clinics;
    private final StaffIdentityProvider identity;
    private final Clock clock;

    public ListAppointmentsService(AppointmentRepository appointments, ClinicRepository clinics,
                                   StaffIdentityProvider identity, Clock clock) {
        this.appointments = appointments;
        this.clinics = clinics;
        this.identity = identity;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Appointment> list(Instant from, Instant to, UUID professionalId, UUID chairId) {
        AuthenticatedStaff staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        UUID clinicId = staff.clinicId();
        Clinic clinic = clinics.findById(clinicId)
                .orElseThrow(() -> new BusinessRuleException(AgendaErrorCode.CLINIC_NOT_FOUND,
                        "La clínica de la identidad no está disponible."));
        ZoneId zona = ZoneId.of(clinic.getTimezone());
        Instant desde = from != null ? from : LocalDate.now(clock.withZone(zona)).atStartOfDay(zona).toInstant();
        Instant hasta = to != null ? to : desde.plusSeconds(7L * 24 * 60 * 60);
        UUID profesionalEfectivo = resolvedProfessional(staff, professionalId);
        return appointments.findByRange(clinicId, desde, hasta, profesionalEfectivo, chairId);
    }

    private UUID resolvedProfessional(AuthenticatedStaff staff, UUID solicitado) {
        if (staff.role() == Role.DENTIST) {
            return staff.professionalId();
        }
        return solicitado;
    }
}
