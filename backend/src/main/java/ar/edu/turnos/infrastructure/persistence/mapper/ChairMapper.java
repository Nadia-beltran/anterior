package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Chair;
import ar.edu.turnos.infrastructure.persistence.jpa.ChairJpaEntity;

public class ChairMapper {
    public static Chair toDomain(ChairJpaEntity e) {
        if (e == null) return null;
        Chair c = new Chair();
        c.setId(e.getId());
        c.setClinicId(e.getClinicId());
        c.setName(e.getName());
        c.setActive(e.isActive());
        c.setCreatedAt(e.getCreatedAt());
        c.setUpdatedAt(e.getUpdatedAt());
        return c;
    }
    public static ChairJpaEntity toJpa(Chair c) {
        if (c == null) return null;
        ChairJpaEntity e = new ChairJpaEntity();
        e.setId(c.getId());
        e.setClinicId(c.getClinicId());
        e.setName(c.getName());
        e.setActive(c.isActive());
        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());
        return e;
    }
}
