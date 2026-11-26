package ar.edu.turnos.application.usecase;

import ar.edu.turnos.application.exception.BusinessRuleException;
import ar.edu.turnos.application.exception.ConcurrencyConflictException;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.application.port.StaffIdentityProvider;
import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentOrigin;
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
import org.springframework.dao.CannotAcquireLockException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

/** Orquesta la creación de turnos en una sola transacción de aplicación. */
@org.springframework.stereotype.Service
public class CreateAppointmentService {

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

    public CreateAppointmentService(AppointmentRepository appointments, AuditEventRepository audits,
                                    ServiceRepository services, WorkingHoursRepository workingHours,
                                    ScheduleBlockRepository blocks, ClinicRepository clinics,
                                    PatientRepository patients, ChairRepository chairs,
                                    ProfessionalRepository professionals,
                                    StaffIdentityProvider identity, Clock clock) {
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
    public Appointment create(CreateAppointmentCommand command) {
        AuthenticatedStaff staff = identity.currentStaff().orElseThrow(UnauthenticatedException::new);
        UUID clinicId = staff.clinicId();
        UUID professionalId = resolveProfessional(staff, command.professionalId());
        Service prestacion = services.findById(command.serviceId())
                .orElseThrow(() -> new BusinessRuleException(AgendaErrorCode.SERVICE_NOT_FOUND,
                        "La prestación solicitada no está disponible."));
        if (!clinicId.equals(prestacion.getClinicId())) {
            throw new BusinessRuleException(AgendaErrorCode.FOREIGN_RESOURCE,
                    "La prestación no pertenece a la clínica de la identidad.");
        }
        validarRecursosDeLaClinica(clinicId, command.patientId(), command.chairId(), professionalId);
        Instant endAt = command.startAt().plusSeconds(prestacion.getDurationMinutes() * 60L);
        Clinic clinic = clinics.findById(clinicId)
                .orElseThrow(() -> new BusinessRuleException(AgendaErrorCode.CLINIC_NOT_FOUND,
                        "La clínica de la identidad no está disponible."));

        Optional<AgendaViolation> violation = AgendaPolicy.validate(new AgendaContext(
                clinicId, professionalId, command.chairId(), command.startAt(), endAt, prestacion,
                workingHours.findAllByProfessionalId(professionalId), blocks.findAllByClinicId(clinicId),
                appointments.findActiveOverlapping(clinicId, professionalId, command.chairId(),
                        command.startAt(), endAt),
                ZoneId.of(clinic.getTimezone()), clock.instant()));
        if (violation.isPresent()) {
            throw new BusinessRuleException(violation.get().code(), violation.get().message());
        }

        Appointment appointment = new Appointment(clinicId, command.patientId(), professionalId,
                command.chairId(), command.serviceId(), command.startAt(), endAt,
                AppointmentOrigin.RECEPTION);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setCreatedBy(staff.userId());
        Appointment guardado;
        try {
            guardado = appointments.save(appointment);
            appointments.flush();
        } catch (DataIntegrityViolationException ex) {
            throw traducirSiSolapamiento(ex);
        } catch (CannotAcquireLockException ex) {
            throw new ConcurrencyConflictException(
                    "Conflicto de agenda: reintente con otro horario.");
        }

        AuditEvent evento = new AuditEvent();
        evento.setClinicId(clinicId);
        evento.setEntity("Appointment");
        evento.setEntityId(guardado.getId());
        evento.setAction(AuditAction.CREATE);
        evento.setActorId(staff.userId());
        evento.setOccurredAt(clock.instant());
        audits.save(evento);
        return guardado;
    }

    /** Solo las constraints EXCLUDE de solapamiento son conflictos de agenda. */
    static RuntimeException traducirSiSolapamiento(DataIntegrityViolationException ex) {
        if (esViolacionDeSolapamiento(ex)) {
            return new ConcurrencyConflictException("Conflicto de agenda: reintente con otro horario.");
        }
        return ex;
    }

    private static boolean esViolacionDeSolapamiento(DataIntegrityViolationException ex) {
        Throwable actual = ex;
        while (actual != null) {
            String mensaje = actual.getMessage();
            if (mensaje != null && (mensaje.contains("no_overlap_professional")
                    || mensaje.contains("no_overlap_chair"))) {
                return true;
            }
            actual = actual.getCause();
        }
        return false;
    }

    /** Las FKs son globales: la pertenencia a la clínica se verifica en el caso de uso. */
    private void validarRecursosDeLaClinica(UUID clinicId, UUID patientId, UUID chairId, UUID professionalId) {
        if (patientId == null || patients.findById(patientId)
                .filter(p -> clinicId.equals(p.getClinicId())).isEmpty()
                || chairId == null || chairs.findById(chairId)
                .filter(c -> clinicId.equals(c.getClinicId())).isEmpty()
                || professionalId == null || professionals.findById(professionalId)
                .filter(p -> clinicId.equals(p.getClinicId())).isEmpty()) {
            throw foreignResource();
        }
    }

    private static BusinessRuleException foreignResource() {
        return new BusinessRuleException(AgendaErrorCode.FOREIGN_RESOURCE,
                "Uno de los recursos solicitados no pertenece a la clínica de la identidad.");
    }

    private UUID resolveProfessional(AuthenticatedStaff staff, UUID requested) {
        if (staff.role() == Role.DENTIST) {
            if (requested != null && !requested.equals(staff.professionalId())) {
                throw new BusinessRuleException(AgendaErrorCode.FOREIGN_PROFESSIONAL,
                        "El odontólogo solo puede operar sobre su propio profesional.");
            }
            return staff.professionalId();
        }
        return requested;
    }
}
