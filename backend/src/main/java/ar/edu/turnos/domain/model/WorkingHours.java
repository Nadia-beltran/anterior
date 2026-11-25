package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

public class WorkingHours implements Auditable {
    private UUID id;
    private UUID professionalId;
    private int weekday;
    private LocalTime startTime;
    private LocalTime endTime;
    private Instant createdAt;
    private Instant updatedAt;

    public WorkingHours() {
    }

    public WorkingHours(UUID professionalId, int weekday, LocalTime startTime, LocalTime endTime) {
        this.professionalId = professionalId;
        setWeekday(weekday);
        this.startTime = startTime;
        this.endTime = endTime;
        validateInterval();
    }

    private void validateInterval() {
        if (startTime != null && endTime != null && !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("startTime debe ser anterior a endTime");
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getProfessionalId() { return professionalId; }
    public void setProfessionalId(UUID professionalId) { this.professionalId = professionalId; }
    public int getWeekday() { return weekday; }
    public void setWeekday(int weekday) {
        if (weekday < 1 || weekday > 7) {
            throw new IllegalArgumentException("weekday debe estar entre 1 y 7");
        }
        this.weekday = weekday;
    }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; validateInterval(); }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; validateInterval(); }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
