package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.infrastructure.persistence.jpa.AppointmentJpaEntity;

public class AppointmentMapper {
    public static Appointment toDomain(AppointmentJpaEntity e) {
        if (e == null) return null;
        Appointment a = new Appointment();
        a.setId(e.getId());
        a.setClinicId(e.getClinicId());
        a.setPatientId(e.getPatientId());
        a.setProfessionalId(e.getProfessionalId());
        a.setChairId(e.getChairId());
        a.setServiceId(e.getServiceId());
        a.setStartAt(e.getStartAt());
        a.setEndAt(e.getEndAt());
        a.setStatus(e.getStatus());
        a.setOrigin(e.getOrigin());
        a.setCreatedBy(e.getCreatedBy());
        a.setCancellationReason(e.getCancellationReason());
        a.setVersion(e.getVersion());
        a.setCreatedAt(e.getCreatedAt());
        a.setUpdatedAt(e.getUpdatedAt());
        return a;
    }
    public static AppointmentJpaEntity toJpa(Appointment a) {
        if (a == null) return null;
        AppointmentJpaEntity e = new AppointmentJpaEntity();
        e.setId(a.getId());
        e.setClinicId(a.getClinicId());
        e.setPatientId(a.getPatientId());
        e.setProfessionalId(a.getProfessionalId());
        e.setChairId(a.getChairId());
        e.setServiceId(a.getServiceId());
        e.setStartAt(a.getStartAt());
        e.setEndAt(a.getEndAt());
        e.setStatus(a.getStatus());
        e.setOrigin(a.getOrigin());
        e.setCreatedBy(a.getCreatedBy());
        e.setCancellationReason(a.getCancellationReason());
        e.setVersion(a.getVersion());
        e.setCreatedAt(a.getCreatedAt());
        e.setUpdatedAt(a.getUpdatedAt());
        return e;
    }
}
