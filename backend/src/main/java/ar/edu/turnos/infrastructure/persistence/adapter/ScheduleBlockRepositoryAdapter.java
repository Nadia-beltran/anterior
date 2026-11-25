package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.domain.port.ScheduleBlockRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.ScheduleBlockJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.ScheduleBlockMapper;
import ar.edu.turnos.infrastructure.persistence.repository.ScheduleBlockJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ScheduleBlockRepositoryAdapter implements ScheduleBlockRepository {
    private final ScheduleBlockJpaRepository jpa;
    public ScheduleBlockRepositoryAdapter(ScheduleBlockJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<ScheduleBlock> findById(UUID id) { return jpa.findById(id).map(ScheduleBlockMapper::toDomain); }
    @Override
    public ScheduleBlock save(ScheduleBlock entity) { return ScheduleBlockMapper.toDomain(jpa.save(ScheduleBlockMapper.toJpa(entity))); }
    @Override
    public void delete(ScheduleBlock entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<ScheduleBlock> findAll() { return jpa.findAll().stream().map(ScheduleBlockMapper::toDomain).toList(); }
    @Override
    public List<ScheduleBlock> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(ScheduleBlockMapper::toDomain).toList(); }
}
