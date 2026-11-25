package ar.edu.turnos.infrastructure.persistence.repository;

import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.infrastructure.persistence.jpa.AppointmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AppointmentJpaRepository extends JpaRepository<AppointmentJpaEntity, UUID> {
    List<AppointmentJpaEntity> findAllByClinicId(UUID clinicId);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.status in :statuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<AppointmentJpaEntity> findActiveOverlappingClinic(@Param("clinicId") UUID clinicId,
                                                           @Param("startAt") Instant startAt,
                                                           @Param("endAt") Instant endAt,
                                                           @Param("statuses") Collection<AppointmentStatus> statuses);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.professionalId = :professionalId
              and a.status in :statuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<AppointmentJpaEntity> findActiveOverlappingProfessional(@Param("clinicId") UUID clinicId,
                                                                 @Param("professionalId") UUID professionalId,
                                                                 @Param("startAt") Instant startAt,
                                                                 @Param("endAt") Instant endAt,
                                                                 @Param("statuses") Collection<AppointmentStatus> statuses);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.chairId = :chairId
              and a.status in :statuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<AppointmentJpaEntity> findActiveOverlappingChair(@Param("clinicId") UUID clinicId,
                                                          @Param("chairId") UUID chairId,
                                                          @Param("startAt") Instant startAt,
                                                          @Param("endAt") Instant endAt,
                                                          @Param("statuses") Collection<AppointmentStatus> statuses);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.professionalId = :professionalId
              and a.chairId = :chairId
              and a.status in :statuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<AppointmentJpaEntity> findActiveOverlappingProfessionalAndChair(
            @Param("clinicId") UUID clinicId, @Param("professionalId") UUID professionalId,
            @Param("chairId") UUID chairId, @Param("startAt") Instant startAt,
            @Param("endAt") Instant endAt, @Param("statuses") Collection<AppointmentStatus> statuses);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.startAt >= :from
              and a.startAt < :to
            order by a.startAt
            """)
    List<AppointmentJpaEntity> findByClinicAndRange(@Param("clinicId") UUID clinicId,
                                                    @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.professionalId = :professionalId
              and a.startAt >= :from
              and a.startAt < :to
            order by a.startAt
            """)
    List<AppointmentJpaEntity> findByClinicProfessionalAndRange(@Param("clinicId") UUID clinicId,
                                                                @Param("professionalId") UUID professionalId,
                                                                @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.chairId = :chairId
              and a.startAt >= :from
              and a.startAt < :to
            order by a.startAt
            """)
    List<AppointmentJpaEntity> findByClinicChairAndRange(@Param("clinicId") UUID clinicId,
                                                         @Param("chairId") UUID chairId,
                                                         @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select a from AppointmentJpaEntity a
            where a.clinicId = :clinicId
              and a.professionalId = :professionalId
              and a.chairId = :chairId
              and a.startAt >= :from
              and a.startAt < :to
            order by a.startAt
            """)
    List<AppointmentJpaEntity> findByClinicProfessionalChairAndRange(
            @Param("clinicId") UUID clinicId, @Param("professionalId") UUID professionalId,
            @Param("chairId") UUID chairId, @Param("from") Instant from, @Param("to") Instant to);
}
