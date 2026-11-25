package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Chair;
import ar.edu.turnos.domain.port.ChairRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.ChairJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.ChairMapper;
import ar.edu.turnos.infrastructure.persistence.repository.ChairJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ChairRepositoryAdapter implements ChairRepository {
    private final ChairJpaRepository jpa;
    public ChairRepositoryAdapter(ChairJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<Chair> findById(UUID id) { return jpa.findById(id).map(ChairMapper::toDomain); }
    @Override
    public Chair save(Chair entity) { return ChairMapper.toDomain(jpa.save(ChairMapper.toJpa(entity))); }
    @Override
    public void delete(Chair entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<Chair> findAll() { return jpa.findAll().stream().map(ChairMapper::toDomain).toList(); }
    @Override
    public List<Chair> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(ChairMapper::toDomain).toList(); }
}
