package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Professional;
import ar.edu.turnos.infrastructure.persistence.jpa.ProfessionalJpaEntity;

public class ProfessionalMapper {
    public static Professional toDomain(ProfessionalJpaEntity e) {
        if (e == null) return null;
        Professional p = new Professional();
        p.setId(e.getId());
        p.setClinicId(e.getClinicId());
        p.setFullName(e.getFullName());
        p.setLicenseNumber(e.getLicenseNumber());
        p.setColor(e.getColor());
        p.setActive(e.isActive());
        p.setCreatedAt(e.getCreatedAt());
        p.setUpdatedAt(e.getUpdatedAt());
        return p;
    }
    public static ProfessionalJpaEntity toJpa(Professional p) {
        if (p == null) return null;
        ProfessionalJpaEntity e = new ProfessionalJpaEntity();
        e.setId(p.getId());
        e.setClinicId(p.getClinicId());
        e.setFullName(p.getFullName());
        e.setLicenseNumber(p.getLicenseNumber());
        e.setColor(p.getColor());
        e.setActive(p.isActive());
        e.setCreatedAt(p.getCreatedAt());
        e.setUpdatedAt(p.getUpdatedAt());
        return e;
    }
}
