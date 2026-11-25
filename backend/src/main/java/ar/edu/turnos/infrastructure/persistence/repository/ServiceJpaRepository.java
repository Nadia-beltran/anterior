package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.ServiceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ServiceJpaRepository extends JpaRepository<ServiceJpaEntity, UUID> {
    List<ServiceJpaEntity> findAllByClinicId(UUID clinicId);
}
