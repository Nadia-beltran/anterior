package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.User;
import ar.edu.turnos.infrastructure.persistence.jpa.UserJpaEntity;

public class UserMapper {
    public static User toDomain(UserJpaEntity e) {
        if (e == null) return null;
        User u = new User();
        u.setId(e.getId());
        u.setClinicId(e.getClinicId());
        u.setEmail(e.getEmail());
        u.setPasswordHash(e.getPasswordHash());
        u.setFullName(e.getFullName());
        u.setRole(e.getRole());
        u.setProfessionalId(e.getProfessionalId());
        u.setActive(e.isActive());
        u.setCreatedAt(e.getCreatedAt());
        u.setUpdatedAt(e.getUpdatedAt());
        return u;
    }
    public static UserJpaEntity toJpa(User u) {
        if (u == null) return null;
        UserJpaEntity e = new UserJpaEntity();
        e.setId(u.getId());
        e.setClinicId(u.getClinicId());
        e.setEmail(u.getEmail());
        e.setPasswordHash(u.getPasswordHash());
        e.setFullName(u.getFullName());
        e.setRole(u.getRole());
        e.setProfessionalId(u.getProfessionalId());
        e.setActive(u.isActive());
        e.setCreatedAt(u.getCreatedAt());
        e.setUpdatedAt(u.getUpdatedAt());
        return e;
    }
}
