package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.domain.port.ServiceRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.ServiceJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.ServiceMapper;
import ar.edu.turnos.infrastructure.persistence.repository.ServiceJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ServiceRepositoryAdapter implements ServiceRepository {
    private final ServiceJpaRepository jpa;
    public ServiceRepositoryAdapter(ServiceJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<Service> findById(UUID id) { return jpa.findById(id).map(ServiceMapper::toDomain); }
    @Override
    public Service save(Service entity) { return ServiceMapper.toDomain(jpa.save(ServiceMapper.toJpa(entity))); }
    @Override
    public void delete(Service entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<Service> findAll() { return jpa.findAll().stream().map(ServiceMapper::toDomain).toList(); }
    @Override
    public List<Service> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(ServiceMapper::toDomain).toList(); }
}
