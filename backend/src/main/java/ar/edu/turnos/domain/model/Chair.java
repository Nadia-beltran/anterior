package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Chair implements Auditable {
    private UUID id;
    private UUID clinicId;
    private String name;
    private boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;

    public Chair() {
    }

    public Chair(UUID clinicId, String name) {
        this.clinicId = clinicId;
        this.name = name;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
