package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.port.ClinicRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.ClinicJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.ClinicMapper;
import ar.edu.turnos.infrastructure.persistence.repository.ClinicJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ClinicRepositoryAdapter implements ClinicRepository {
    private final ClinicJpaRepository jpa;

    public ClinicRepositoryAdapter(ClinicJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Clinic> findById(UUID id) {
        return jpa.findById(id).map(ClinicMapper::toDomain);
    }

    @Override
    public Clinic save(Clinic entity) {
        ClinicJpaEntity saved = jpa.save(ClinicMapper.toJpa(entity));
        return ClinicMapper.toDomain(saved);
    }

    @Override
    public void delete(Clinic entity) {
        jpa.deleteById(entity.getId());
    }

    @Override
    public List<Clinic> findAll() {
        return jpa.findAll().stream().map(ClinicMapper::toDomain).toList();
    }

    @Override
    public Optional<Clinic> findBySlug(String slug) {
        return jpa.findBySlug(slug).map(ClinicMapper::toDomain);
    }
}
