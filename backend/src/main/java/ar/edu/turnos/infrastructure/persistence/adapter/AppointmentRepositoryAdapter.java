package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.AppointmentJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.AppointmentMapper;
import ar.edu.turnos.infrastructure.persistence.repository.AppointmentJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AppointmentRepositoryAdapter implements AppointmentRepository {
    private static final List<AppointmentStatus> OCCUPYING_STATUSES = Arrays.stream(AppointmentStatus.values())
            .filter(AppointmentStatus::occupiesSlot)
            .toList();
    private final AppointmentJpaRepository jpa;
    public AppointmentRepositoryAdapter(AppointmentJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<Appointment> findById(UUID id) { return jpa.findById(id).map(AppointmentMapper::toDomain); }
    @Override
    public Appointment save(Appointment entity) { return AppointmentMapper.toDomain(jpa.save(AppointmentMapper.toJpa(entity))); }
    @Override
    public void delete(Appointment entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<Appointment> findAll() { return jpa.findAll().stream().map(AppointmentMapper::toDomain).toList(); }
    @Override
    public List<Appointment> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(AppointmentMapper::toDomain).toList(); }

    @Override
    public List<Appointment> findActiveOverlapping(UUID clinicId, UUID professionalId, UUID chairId,
                                                   Instant startAt, Instant endAt) {
        List<AppointmentJpaEntity> encontrados;
        if (professionalId != null && chairId != null) {
            encontrados = jpa.findActiveOverlappingProfessionalAndChair(
                    clinicId, professionalId, chairId, startAt, endAt, OCCUPYING_STATUSES);
        } else if (professionalId != null) {
            encontrados = jpa.findActiveOverlappingProfessional(
                    clinicId, professionalId, startAt, endAt, OCCUPYING_STATUSES);
        } else if (chairId != null) {
            encontrados = jpa.findActiveOverlappingChair(
                    clinicId, chairId, startAt, endAt, OCCUPYING_STATUSES);
        } else {
            encontrados = jpa.findActiveOverlappingClinic(clinicId, startAt, endAt, OCCUPYING_STATUSES);
        }
        return encontrados.stream().map(AppointmentMapper::toDomain).toList();
    }

    @Override
    public List<Appointment> findByRange(UUID clinicId, Instant from, Instant to,
                                         UUID professionalId, UUID chairId) {
        List<AppointmentJpaEntity> encontrados;
        if (professionalId != null && chairId != null) {
            encontrados = jpa.findByClinicProfessionalChairAndRange(clinicId, professionalId, chairId, from, to);
        } else if (professionalId != null) {
            encontrados = jpa.findByClinicProfessionalAndRange(clinicId, professionalId, from, to);
        } else if (chairId != null) {
            encontrados = jpa.findByClinicChairAndRange(clinicId, chairId, from, to);
        } else {
            encontrados = jpa.findByClinicAndRange(clinicId, from, to);
        }
        return encontrados.stream().map(AppointmentMapper::toDomain).toList();
    }

    @Override
    public void flush() {
        jpa.flush();
    }
}
