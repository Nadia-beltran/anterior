package ar.edu.turnos.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class Patient implements Auditable {
    private UUID id;
    private UUID clinicId;
    private String dni;
    private String fullName;
    private String phone;
    private String email;
    private LocalDate birthDate;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;

    public Patient() {
    }

    public Patient(UUID clinicId, String dni, String fullName) {
        this.clinicId = clinicId;
        this.dni = dni;
        this.fullName = fullName;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
