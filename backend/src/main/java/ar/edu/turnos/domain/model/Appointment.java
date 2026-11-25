package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Appointment implements Auditable {
    private UUID id;
    private UUID clinicId;
    private UUID patientId;
    private UUID professionalId;
    private UUID chairId;
    private UUID serviceId;
    private Instant startAt;
    private Instant endAt;
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;
    private AppointmentOrigin origin;
    private UUID createdBy;
    private String cancellationReason;
    private long version = 0;
    private Instant createdAt;
    private Instant updatedAt;

    public Appointment() {
    }

    public Appointment(UUID clinicId, UUID patientId, UUID professionalId, UUID chairId, UUID serviceId,
                       Instant startAt, Instant endAt, AppointmentOrigin origin) {
        this.clinicId = clinicId;
        this.patientId = patientId;
        this.professionalId = professionalId;
        this.chairId = chairId;
        this.serviceId = serviceId;
        this.startAt = startAt;
        this.endAt = endAt;
        this.origin = origin;
        validateInterval();
    }

    private void validateInterval() {
        if (startAt != null && endAt != null && !startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("startAt debe ser anterior a endAt");
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public UUID getPatientId() { return patientId; }
    public void setPatientId(UUID patientId) { this.patientId = patientId; }
    public UUID getProfessionalId() { return professionalId; }
    public void setProfessionalId(UUID professionalId) { this.professionalId = professionalId; }
    public UUID getChairId() { return chairId; }
    public void setChairId(UUID chairId) { this.chairId = chairId; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public Instant getStartAt() { return startAt; }
    public void setStartAt(Instant startAt) { this.startAt = startAt; }
    public Instant getEndAt() { return endAt; }
    public void setEndAt(Instant endAt) { this.endAt = endAt; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public AppointmentOrigin getOrigin() { return origin; }
    public void setOrigin(AppointmentOrigin origin) { this.origin = origin; }
    public UUID getCreatedBy() { return createdBy; }
    public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
