package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.AppointmentNotFoundException;
import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.InvalidRequestException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.AuditAction;
import ar.edu.turnos.domain.model.AuditEvent;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.policy.AppointmentLifecyclePolicy;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.AuditEventRepository;
import ar.edu.turnos.domain.port.ClinicRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class AppointmentLifecycleService {
    private final AppointmentRepository appointments;
    private final ClinicRepository clinics;
    private final AuditEventRepository audits;
    private final StaffIdentityProvider identity;
    private final Clock clock;
    private final ObjectMapper json;
    private final AppointmentLifecyclePolicy policy = new AppointmentLifecyclePolicy();

    public AppointmentLifecycleService(AppointmentRepository appointments, ClinicRepository clinics,
            AuditEventRepository audits, StaffIdentityProvider identity, Clock clock, ObjectMapper json) {
        this.appointments = appointments;
        this.clinics = clinics;
        this.audits = audits;
        this.identity = identity;
        this.clock = clock;
        this.json = json;
    }

    @Transactional
    public Appointment cancel(UUID id, String reason) {
        var staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        var appointment = scopedAppointment(id, staff);
        String normalizedReason = reason == null ? "" : reason.strip();
        if (normalizedReason.isBlank() || reason.length() > 200) {
            throw new InvalidRequestException("El motivo de cancelación es inválido.");
        }
        if (!policy.canCancel(appointment.getStatus())) {
            throw invalidTransition();
        }
        var clinic = clinics.findById(staff.clinicId()).orElseThrow(AppointmentNotFoundException::new);
        Instant now = clock.instant();
        if (!policy.hasCancellationNotice(appointment.getStartAt(), now, clinic.getCancellationHours())) {
            throw new BusinessRuleException(AgendaErrorCode.CANCELLATION_TOO_LATE,
                    "La cancelación requiere la antelación configurada por clínica.");
        }
        appointment.setCancellationReason(normalizedReason);
        return transition(appointment, AppointmentStatus.CANCELLED, staff, AuditAction.CANCEL, now);
    }

    @Transactional
    public Appointment changeStatus(UUID id, AppointmentStatus target) {
        var staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        var appointment = scopedAppointment(id, staff);
        if (!policy.canChangeStatus(appointment.getStatus(), target)) {
            throw invalidTransition();
        }
        return transition(appointment, target, staff, AuditAction.STATUS_CHANGE, clock.instant());
    }

    private Appointment scopedAppointment(UUID id, AuthenticatedStaff staff) {
        return appointments.findById(id)
                .filter(appointment -> staff.clinicId().equals(appointment.getClinicId()))
                .filter(appointment -> staff.role() != Role.DENTIST
                        || staff.professionalId().equals(appointment.getProfessionalId()))
                .orElseThrow(AppointmentNotFoundException::new);
    }

    private Appointment transition(Appointment appointment, AppointmentStatus target, AuthenticatedStaff staff,
            AuditAction action, Instant now) {
        var before = json.createObjectNode().put("status", appointment.getStatus().name());
        var after = json.createObjectNode().put("status", target.name());
        if (action == AuditAction.CANCEL) {
            after.put("reason", appointment.getCancellationReason());
        }

        appointment.setStatus(target);
        appointments.save(appointment);
        appointments.flush();

        var event = new AuditEvent();
        event.setClinicId(staff.clinicId());
        event.setEntity("Appointment");
        event.setEntityId(appointment.getId());
        event.setActorId(staff.userId());
        event.setAction(action);
        event.setOccurredAt(now);
        event.setBeforeJson(before.toString());
        event.setAfterJson(after.toString());
        audits.save(event);

        return appointments.findById(appointment.getId()).orElseThrow(AppointmentNotFoundException::new);
    }

    private static BusinessRuleException invalidTransition() {
        return new BusinessRuleException(AgendaErrorCode.INVALID_STATUS_TRANSITION,
                "La transición de estado no está permitida.");
    }
}
