package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.util.UUID;

public class ScheduleBlock implements Auditable {
    private UUID id;
    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private Instant startAt;
    private Instant endAt;
    private String reason;
    private Instant createdAt;
    private Instant updatedAt;

    public ScheduleBlock() {
    }

    public ScheduleBlock(UUID clinicId, Instant startAt, Instant endAt) {
        this.clinicId = clinicId;
        this.startAt = startAt;
        this.endAt = endAt;
        validate();
    }

    private void validate() {
        if (startAt != null && endAt != null && !startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("startAt debe ser anterior a endAt");
        }
        if (professionalId == null && chairId == null) {
            // allowed only if set later; validation enforced in setters? keep lenient
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public UUID getProfessionalId() { return professionalId; }
    public void setProfessionalId(UUID professionalId) { this.professionalId = professionalId; }
    public UUID getChairId() { return chairId; }
    public void setChairId(UUID chairId) { this.chairId = chairId; }
    public Instant getStartAt() { return startAt; }
    public void setStartAt(Instant startAt) { this.startAt = startAt; }
    public Instant getEndAt() { return endAt; }
    public void setEndAt(Instant endAt) { this.endAt = endAt; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
