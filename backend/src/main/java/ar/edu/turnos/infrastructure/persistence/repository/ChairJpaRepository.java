package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.ChairJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ChairJpaRepository extends JpaRepository<ChairJpaEntity, UUID> {
    List<ChairJpaEntity> findAllByClinicId(UUID clinicId);
}
