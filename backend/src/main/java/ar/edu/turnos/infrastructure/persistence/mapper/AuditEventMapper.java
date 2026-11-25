package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.AuditEvent;
import ar.edu.turnos.infrastructure.persistence.jpa.AuditEventJpaEntity;

public class AuditEventMapper {
    public static AuditEvent toDomain(AuditEventJpaEntity e) {
        if (e == null) return null;
        AuditEvent a = new AuditEvent();
        a.setId(e.getId());
        a.setClinicId(e.getClinicId());
        a.setEntity(e.getEntity());
        a.setEntityId(e.getEntityId());
        a.setAction(e.getAction());
        a.setActorId(e.getActorId());
        a.setBeforeJson(e.getBeforeJson());
        a.setAfterJson(e.getAfterJson());
        a.setOccurredAt(e.getOccurredAt());
        return a;
    }
    public static AuditEventJpaEntity toJpa(AuditEvent a) {
        if (a == null) return null;
        AuditEventJpaEntity e = new AuditEventJpaEntity();
        e.setId(a.getId());
        e.setClinicId(a.getClinicId());
        e.setEntity(a.getEntity());
        e.setEntityId(a.getEntityId());
        e.setAction(a.getAction());
        e.setActorId(a.getActorId());
        e.setBeforeJson(a.getBeforeJson());
        e.setAfterJson(a.getAfterJson());
        e.setOccurredAt(a.getOccurredAt());
        return e;
    }
}
