package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.WorkingHoursJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WorkingHoursJpaRepository extends JpaRepository<WorkingHoursJpaEntity, UUID> {
    List<WorkingHoursJpaEntity> findAllByProfessionalId(UUID professionalId);
}
