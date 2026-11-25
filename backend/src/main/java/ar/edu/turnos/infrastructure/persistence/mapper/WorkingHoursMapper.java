package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.WorkingHours;
import ar.edu.turnos.infrastructure.persistence.jpa.WorkingHoursJpaEntity;

public class WorkingHoursMapper {
    public static WorkingHours toDomain(WorkingHoursJpaEntity e) {
        if (e == null) return null;
        WorkingHours w = new WorkingHours();
        w.setId(e.getId());
        w.setProfessionalId(e.getProfessionalId());
        w.setWeekday(e.getWeekday());
        w.setStartTime(e.getStartTime());
        w.setEndTime(e.getEndTime());
        w.setCreatedAt(e.getCreatedAt());
        w.setUpdatedAt(e.getUpdatedAt());
        return w;
    }
    public static WorkingHoursJpaEntity toJpa(WorkingHours w) {
        if (w == null) return null;
        WorkingHoursJpaEntity e = new WorkingHoursJpaEntity();
        e.setId(w.getId());
        e.setProfessionalId(w.getProfessionalId());
        e.setWeekday((short) w.getWeekday());
        e.setStartTime(w.getStartTime());
        e.setEndTime(w.getEndTime());
        e.setCreatedAt(w.getCreatedAt());
        e.setUpdatedAt(w.getUpdatedAt());
        return e;
    }
}
