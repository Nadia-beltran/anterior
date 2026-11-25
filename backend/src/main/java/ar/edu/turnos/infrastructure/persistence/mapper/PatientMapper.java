package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Patient;
import ar.edu.turnos.infrastructure.persistence.jpa.PatientJpaEntity;

public class PatientMapper {
    public static Patient toDomain(PatientJpaEntity e) {
        if (e == null) return null;
        Patient p = new Patient();
        p.setId(e.getId());
        p.setClinicId(e.getClinicId());
        p.setDni(e.getDni());
        p.setFullName(e.getFullName());
        p.setPhone(e.getPhone());
        p.setEmail(e.getEmail());
        p.setBirthDate(e.getBirthDate());
        p.setNotes(e.getNotes());
        p.setCreatedAt(e.getCreatedAt());
        p.setUpdatedAt(e.getUpdatedAt());
        return p;
    }
    public static PatientJpaEntity toJpa(Patient p) {
        if (p == null) return null;
        PatientJpaEntity e = new PatientJpaEntity();
        e.setId(p.getId());
        e.setClinicId(p.getClinicId());
        e.setDni(p.getDni());
        e.setFullName(p.getFullName());
        e.setPhone(p.getPhone());
        e.setEmail(p.getEmail());
        e.setBirthDate(p.getBirthDate());
        e.setNotes(p.getNotes());
        e.setCreatedAt(p.getCreatedAt());
        e.setUpdatedAt(p.getUpdatedAt());
        return e;
    }
}
