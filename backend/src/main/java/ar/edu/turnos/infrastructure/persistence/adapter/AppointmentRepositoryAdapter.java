package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.AppointmentJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.AppointmentMapper;
import ar.edu.turnos.infrastructure.persistence.repository.AppointmentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AppointmentRepositoryAdapter implements AppointmentRepository {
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
}
