package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.Patient;
import ar.edu.turnos.domain.port.PatientRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.PatientJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.PatientMapper;
import ar.edu.turnos.infrastructure.persistence.repository.PatientJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PatientRepositoryAdapter implements PatientRepository {
    private final PatientJpaRepository jpa;
    public PatientRepositoryAdapter(PatientJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<Patient> findById(UUID id) { return jpa.findById(id).map(PatientMapper::toDomain); }
    @Override
    public Patient save(Patient entity) { return PatientMapper.toDomain(jpa.save(PatientMapper.toJpa(entity))); }
    @Override
    public void delete(Patient entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<Patient> findAll() { return jpa.findAll().stream().map(PatientMapper::toDomain).toList(); }
    @Override
    public List<Patient> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(PatientMapper::toDomain).toList(); }
}
