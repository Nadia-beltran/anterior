package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Professional implements Auditable {
    private UUID id;
    private UUID clinicId;
    private String fullName;
    private String licenseNumber;
    private String color;
    private boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;

    public Professional() {
    }

    public Professional(UUID clinicId, String fullName) {
        this.clinicId = clinicId;
        this.fullName = fullName;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
