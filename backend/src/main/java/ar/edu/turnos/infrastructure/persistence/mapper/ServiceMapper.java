package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.infrastructure.persistence.jpa.ServiceJpaEntity;

public class ServiceMapper {
    public static Service toDomain(ServiceJpaEntity e) {
        if (e == null) return null;
        Service s = new Service();
        s.setId(e.getId());
        s.setClinicId(e.getClinicId());
        s.setName(e.getName());
        s.setDurationMinutes(e.getDurationMinutes());
        s.setPrice(e.getPrice());
        s.setRequiresDeposit(e.isRequiresDeposit());
        s.setActive(e.isActive());
        s.setCreatedAt(e.getCreatedAt());
        s.setUpdatedAt(e.getUpdatedAt());
        return s;
    }
    public static ServiceJpaEntity toJpa(Service s) {
        if (s == null) return null;
        ServiceJpaEntity e = new ServiceJpaEntity();
        e.setId(s.getId());
        e.setClinicId(s.getClinicId());
        e.setName(s.getName());
        e.setDurationMinutes(s.getDurationMinutes());
        e.setPrice(s.getPrice());
        e.setRequiresDeposit(s.isRequiresDeposit());
        e.setActive(s.isActive());
        e.setCreatedAt(s.getCreatedAt());
        e.setUpdatedAt(s.getUpdatedAt());
        return e;
    }
}
