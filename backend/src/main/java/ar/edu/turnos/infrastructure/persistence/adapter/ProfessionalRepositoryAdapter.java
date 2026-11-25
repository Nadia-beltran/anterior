package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Professional;
import ar.edu.turnos.domain.port.ProfessionalRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.ProfessionalJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.ProfessionalMapper;
import ar.edu.turnos.infrastructure.persistence.repository.ProfessionalJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProfessionalRepositoryAdapter implements ProfessionalRepository {
    private final ProfessionalJpaRepository jpa;
    public ProfessionalRepositoryAdapter(ProfessionalJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<Professional> findById(UUID id) { return jpa.findById(id).map(ProfessionalMapper::toDomain); }
    @Override
    public Professional save(Professional entity) { return ProfessionalMapper.toDomain(jpa.save(ProfessionalMapper.toJpa(entity))); }
    @Override
    public void delete(Professional entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<Professional> findAll() { return jpa.findAll().stream().map(ProfessionalMapper::toDomain).toList(); }
    @Override
    public List<Professional> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(ProfessionalMapper::toDomain).toList(); }
}
