
package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.InvalidRequestException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.AuditAction;
import ar.edu.turnos.domain.model.AuditEvent;
import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.model.Role;
import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.domain.policy.AgendaContext;
import ar.edu.turnos.domain.policy.AgendaErrorCode;
import ar.edu.turnos.domain.policy.AgendaPolicy;
import ar.edu.turnos.domain.policy.AgendaViolation;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.domain.port.AuditEventRepository;
import ar.edu.turnos.domain.port.ChairRepository;
import ar.edu.turnos.domain.port.ClinicRepository;
import ar.edu.turnos.domain.port.PatientRepository;
import ar.edu.turnos.domain.port.ProfessionalRepository;
import ar.edu.turnos.domain.port.ScheduleBlockRepository;
import ar.edu.turnos.domain.port.ServiceRepository;
import ar.edu.turnos.domain.port.WorkingHoursRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@org.springframework.stereotype.Service
public class RescheduleAppointmentService {

    private final AppointmentRepository appointments;
    private final AuditEventRepository audits;
    private final ServiceRepository services;
    private final WorkingHoursRepository workingHours;
    private final ScheduleBlockRepository blocks;
    private final ClinicRepository clinics;
    private final PatientRepository patients;
    private final ChairRepository chairs;
    private final ProfessionalRepository professionals;
    private final StaffIdentityProvider identity;
    private final Clock clock;

    public RescheduleAppointmentService(
            AppointmentRepository appointments,
            AuditEventRepository audits,
            ServiceRepository services,
            WorkingHoursRepository workingHours,
            ScheduleBlockRepository blocks,
            ClinicRepository clinics,
            PatientRepository patients,
            ChairRepository chairs,
            ProfessionalRepository professionals,
            StaffIdentityProvider identity,
            Clock clock) {

        this.appointments = appointments;
        this.audits = audits;
        this.services = services;
        this.workingHours = workingHours;
        this.blocks = blocks;
        this.clinics = clinics;
        this.patients = patients;
        this.chairs = chairs;
        this.professionals = professionals;
        this.identity = identity;
        this.clock = clock;
    }

    @Transactional
    public Appointment reschedule(
            UUID appointmentId,
            RescheduleAppointmentCommand command) {

        AuthenticatedStaff staff = identity.currentStaff()
                .orElseThrow(UnauthenticatedException::new);

        UUID clinicId = staff.clinicId();

        if (appointmentId == null || command == null
                || command.newStartAt() == null) {
            throw new InvalidRequestException(
                    "Los datos de reprogramación son obligatorios.");
        }

        Appointment appointment = appointments.findById(appointmentId)
                .filter(a -> clinicId.equals(a.getClinicId()))
                .orElseThrow(() -> new InvalidRequestException(
                        "No se encontró el turno solicitado."));

        if (appointment.getStatus() != AppointmentStatus.SCHEDULED
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidRequestException(
                    "El estado actual del turno no permite reprogramarlo.");
        }

        UUID professionalId = resolveProfessional(
                staff, command.professionalId());

        Service service = services.findById(appointment.getServiceId())
                .orElseThrow(() -> new BusinessRuleException(
                        AgendaErrorCode.SERVICE_NOT_FOUND,
                        "La prestación del turno no está disponible."));

        if (!clinicId.equals(service.getClinicId())) {
            throw new BusinessRuleException(
                    AgendaErrorCode.FOREIGN_RESOURCE,
                    "La prestación no pertenece a la clínica de la identidad.");
        }

        validarRecursosDeLaClinica(
                clinicId,
                appointment.getPatientId(),
                command.chairId(),
                professionalId);

        Instant newEndAt = command.newStartAt()
                .plusSeconds(service.getDurationMinutes() * 60L);

        Clinic clinic = clinics.findById(clinicId)
                .orElseThrow(() -> new BusinessRuleException(
                        AgendaErrorCode.CLINIC_NOT_FOUND,
                        "La clínica de la identidad no está disponible."));

        String beforeJson = snapshot(appointment);

        var overlappingAppointments = appointments.findActiveOverlapping(
                        clinicId,
                        professionalId,
                        command.chairId(),
                        command.newStartAt(),
                        newEndAt)
                .stream()
                .filter(a -> !a.getId().equals(appointment.getId()))
                .toList();

        var violation = AgendaPolicy.validate(new AgendaContext(
                clinicId,
                professionalId,
                command.chairId(),
                command.newStartAt(),
                newEndAt,
                service,
                workingHours.findAllByProfessionalId(professionalId),
                blocks.findAllByClinicId(clinicId),
                overlappingAppointments,
                ZoneId.of(clinic.getTimezone()),
                clock.instant()));

        if (violation.isPresent()) {
            AgendaViolation error = violation.get();
            throw new BusinessRuleException(
                    error.code(), error.message());
        }

        appointment.setProfessionalId(professionalId);
        appointment.setChairId(command.chairId());
        appointment.setStartAt(command.newStartAt());
        appointment.setEndAt(newEndAt);

        Appointment saved;

        try {
            saved = appointments.save(appointment);
            appointments.flush();
        } catch (DataIntegrityViolationException ex) {
            throw CreateAppointmentService.traducirSiSolapamiento(ex);
        }

        AuditEvent event = new AuditEvent();
        event.setClinicId(clinicId);
        event.setEntity("Appointment");
        event.setEntityId(saved.getId());
        event.setAction(AuditAction.RESCHEDULE);
        event.setActorId(staff.userId());
        event.setBeforeJson(beforeJson);
        event.setAfterJson(snapshot(saved));
        event.setOccurredAt(clock.instant());

        audits.save(event);

        return saved;
    }

    private void validarRecursosDeLaClinica(
            UUID clinicId,
            UUID patientId,
            UUID chairId,
            UUID professionalId) {

        if (patientId == null
                || patients.findById(patientId)
                .filter(p -> clinicId.equals(p.getClinicId())).isEmpty()
                || chairId == null
                || chairs.findById(chairId)
                .filter(c -> clinicId.equals(c.getClinicId())).isEmpty()
                || professionalId == null
                || professionals.findById(professionalId)
                .filter(p -> clinicId.equals(p.getClinicId())).isEmpty()) {

            throw new BusinessRuleException(
                    AgendaErrorCode.FOREIGN_RESOURCE,
                    "Uno de los recursos solicitados no pertenece a la clínica de la identidad.");
        }
    }

    private UUID resolveProfessional(
            AuthenticatedStaff staff,
            UUID requested) {

        if (staff.role() == Role.DENTIST) {
            if (requested != null
                    && !requested.equals(staff.professionalId())) {
                throw new BusinessRuleException(
                        AgendaErrorCode.FOREIGN_PROFESSIONAL,
                        "El odontólogo solo puede operar sobre su propio profesional.");
            }

            return staff.professionalId();
        }

        return requested;
    }

    private String snapshot(Appointment appointment) {
        return "{"
                + "\"startAt\":\"" + appointment.getStartAt() + "\","
                + "\"endAt\":\"" + appointment.getEndAt() + "\","
                + "\"professionalId\":\"" + appointment.getProfessionalId() + "\","
                + "\"chairId\":\"" + appointment.getChairId() + "\""
                + "}";
    }
}
