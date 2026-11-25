package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.infrastructure.persistence.jpa.ClinicJpaEntity;

public class ClinicMapper {
    public static Clinic toDomain(ClinicJpaEntity e) {
        if (e == null) return null;
        Clinic c = new Clinic();
        c.setId(e.getId());
        c.setName(e.getName());
        c.setSlug(e.getSlug());
        c.setTimezone(e.getTimezone());
        c.setCancellationHours(e.getCancellationHours());
        c.setCreatedAt(e.getCreatedAt());
        c.setUpdatedAt(e.getUpdatedAt());
        return c;
    }

    public static ClinicJpaEntity toJpa(Clinic c) {
        if (c == null) return null;
        ClinicJpaEntity e = new ClinicJpaEntity();
        e.setId(c.getId());
        e.setName(c.getName());
        e.setSlug(c.getSlug());
        e.setTimezone(c.getTimezone());
        e.setCancellationHours(c.getCancellationHours());
        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());
        return e;
    }
}
