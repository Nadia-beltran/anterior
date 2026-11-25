package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Clinic implements Auditable {
    private UUID id;
    private String name;
    private String slug;
    private String timezone = "America/Argentina/Buenos_Aires";
    private int cancellationHours = 24;
    private Instant createdAt;
    private Instant updatedAt;

    public Clinic() {
    }

    public Clinic(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public int getCancellationHours() { return cancellationHours; }
    public void setCancellationHours(int cancellationHours) { this.cancellationHours = cancellationHours; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
