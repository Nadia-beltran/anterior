package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.ClinicJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ClinicJpaRepository extends JpaRepository<ClinicJpaEntity, UUID> {
    Optional<ClinicJpaEntity> findBySlug(String slug);
}
