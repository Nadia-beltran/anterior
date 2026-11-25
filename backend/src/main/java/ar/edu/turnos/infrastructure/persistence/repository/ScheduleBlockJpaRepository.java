package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.infrastructure.persistence.jpa.ScheduleBlockJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ScheduleBlockJpaRepository extends JpaRepository<ScheduleBlockJpaEntity, UUID> {
    List<ScheduleBlockJpaEntity> findAllByClinicId(UUID clinicId);
}
