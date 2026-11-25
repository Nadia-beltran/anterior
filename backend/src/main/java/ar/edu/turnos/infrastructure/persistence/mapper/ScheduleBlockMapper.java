package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.infrastructure.persistence.jpa.ScheduleBlockJpaEntity;

public class ScheduleBlockMapper {
    public static ScheduleBlock toDomain(ScheduleBlockJpaEntity e) {
        if (e == null) return null;
        ScheduleBlock s = new ScheduleBlock();
        s.setId(e.getId());
        s.setClinicId(e.getClinicId());
        s.setProfessionalId(e.getProfessionalId());
        s.setChairId(e.getChairId());
        s.setStartAt(e.getStartAt());
        s.setEndAt(e.getEndAt());
        s.setReason(e.getReason());
        s.setCreatedAt(e.getCreatedAt());
        s.setUpdatedAt(e.getUpdatedAt());
        return s;
    }
    public static ScheduleBlockJpaEntity toJpa(ScheduleBlock s) {
        if (s == null) return null;
        ScheduleBlockJpaEntity e = new ScheduleBlockJpaEntity();
        e.setId(s.getId());
        e.setClinicId(s.getClinicId());
        e.setProfessionalId(s.getProfessionalId());
        e.setChairId(s.getChairId());
        e.setStartAt(s.getStartAt());
        e.setEndAt(s.getEndAt());
        e.setReason(s.getReason());
        e.setCreatedAt(s.getCreatedAt());
        e.setUpdatedAt(s.getUpdatedAt());
        return e;
    }
}
