package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.ProfessionalJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProfessionalJpaRepository extends JpaRepository<ProfessionalJpaEntity, UUID> {
    List<ProfessionalJpaEntity> findAllByClinicId(UUID clinicId);
}
