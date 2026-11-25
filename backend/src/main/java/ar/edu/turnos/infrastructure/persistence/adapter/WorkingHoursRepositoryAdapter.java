package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.WorkingHours;
import ar.edu.turnos.domain.port.WorkingHoursRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.WorkingHoursJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.WorkingHoursMapper;
import ar.edu.turnos.infrastructure.persistence.repository.WorkingHoursJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class WorkingHoursRepositoryAdapter implements WorkingHoursRepository {
    private final WorkingHoursJpaRepository jpa;
    public WorkingHoursRepositoryAdapter(WorkingHoursJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<WorkingHours> findById(UUID id) { return jpa.findById(id).map(WorkingHoursMapper::toDomain); }
    @Override
    public WorkingHours save(WorkingHours entity) { return WorkingHoursMapper.toDomain(jpa.save(WorkingHoursMapper.toJpa(entity))); }
    @Override
    public void delete(WorkingHours entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<WorkingHours> findAll() { return jpa.findAll().stream().map(WorkingHoursMapper::toDomain).toList(); }
    @Override
    public List<WorkingHours> findAllByProfessionalId(UUID professionalId) { return jpa.findAllByProfessionalId(professionalId).stream().map(WorkingHoursMapper::toDomain).toList(); }
}
