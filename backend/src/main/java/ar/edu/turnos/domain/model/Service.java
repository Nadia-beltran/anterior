package ar.edu.turnos.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Service implements Auditable {
    private UUID id;
    private UUID clinicId;
    private String name;
    private int durationMinutes;
    private BigDecimal price;
    private boolean requiresDeposit = false;
    private boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;

    public Service() {
    }

    public Service(UUID clinicId, String name, int durationMinutes) {
        this.clinicId = clinicId;
        this.name = name;
        setDurationMinutes(durationMinutes);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes < 5 || durationMinutes > 480) {
            throw new IllegalArgumentException("durationMinutes debe estar entre 5 y 480");
        }
        this.durationMinutes = durationMinutes;
    }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isRequiresDeposit() { return requiresDeposit; }
    public void setRequiresDeposit(boolean requiresDeposit) { this.requiresDeposit = requiresDeposit; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
