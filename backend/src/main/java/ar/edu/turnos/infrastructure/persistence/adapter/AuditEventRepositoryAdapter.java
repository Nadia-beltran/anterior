package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.AuditEvent;
import ar.edu.turnos.domain.port.AuditEventRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.AuditEventJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.AuditEventMapper;
import ar.edu.turnos.infrastructure.persistence.repository.AuditEventJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AuditEventRepositoryAdapter implements AuditEventRepository {
    private final AuditEventJpaRepository jpa;
    public AuditEventRepositoryAdapter(AuditEventJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<AuditEvent> findById(UUID id) { return jpa.findById(id).map(AuditEventMapper::toDomain); }
    @Override
    public AuditEvent save(AuditEvent entity) { return AuditEventMapper.toDomain(jpa.save(AuditEventMapper.toJpa(entity))); }
    @Override
    public void delete(AuditEvent entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<AuditEvent> findAll() { return jpa.findAll().stream().map(AuditEventMapper::toDomain).toList(); }
    @Override
    public List<AuditEvent> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(AuditEventMapper::toDomain).toList(); }
}
