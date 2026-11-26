package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.Role;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

/** Datos ficticios (RN-GL-01) para tests de integración con PostgreSQL real. */
public final class TestData {

    private TestData() {
    }

    public static UUID clinic(JdbcTemplate jdbc) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO clinic (id,name,slug,timezone,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                id, "Clínica Ficticia", "clinica-" + id, "America/Argentina/Buenos_Aires",
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID professional(JdbcTemplate jdbc, UUID clinicId) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO professional (id,clinic_id,full_name,created_at,updated_at) VALUES (?,?,?,?,?)",
                id, clinicId, "Profesional Ficticio " + id.toString().substring(0, 8),
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID chair(JdbcTemplate jdbc, UUID clinicId) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO chair (id,clinic_id,name,created_at,updated_at) VALUES (?,?,?,?,?)",
                id, clinicId, "Sillón Ficticio " + id.toString().substring(0, 8),
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID patient(JdbcTemplate jdbc, UUID clinicId) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                id, clinicId, UUID.randomUUID().toString().replace("-", "").substring(0, 12),
                "Paciente Ficticio " + id.toString().substring(0, 8), Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID service(JdbcTemplate jdbc, UUID clinicId, int durationMinutes) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO service (id,clinic_id,name,duration_minutes,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                id, clinicId, "Prestación Ficticia " + id.toString().substring(0, 8), durationMinutes,
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID user(JdbcTemplate jdbc, UUID clinicId, Role role, UUID professionalId) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO app_user (id,clinic_id,email,password_hash,full_name,role,professional_id,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?)",
                id, clinicId, "usuario-" + id + "@ficticio.test", "hash-ficticio",
                "Usuario Ficticio " + id.toString().substring(0, 8), role.name(), professionalId,
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static UUID appointment(JdbcTemplate jdbc, UUID clinicId, UUID professionalId, UUID chairId,
                                   UUID patientId, UUID serviceId, Instant startAt, Instant endAt,
                                   AppointmentStatus status) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO appointment (id,clinic_id,patient_id,professional_id,chair_id,service_id,start_at,end_at,status,origin,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                id, clinicId, patientId, professionalId, chairId, serviceId,
                Timestamp.from(startAt), Timestamp.from(endAt), status.name(), "RECEPTION",
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }

    public static void workingHours(JdbcTemplate jdbc, UUID professionalId, int weekday,
                                    LocalTime start, LocalTime end) {
        Instant now = Instant.now();
        jdbc.update("INSERT INTO working_hours (id,professional_id,weekday,start_time,end_time,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), professionalId, weekday, java.sql.Time.valueOf(start), java.sql.Time.valueOf(end),
                Timestamp.from(now), Timestamp.from(now));
    }

    public static UUID scheduleBlock(JdbcTemplate jdbc, UUID clinicId, UUID professionalId, UUID chairId,
                                     Instant startAt, Instant endAt) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        jdbc.update("INSERT INTO schedule_block (id,clinic_id,professional_id,chair_id,start_at,end_at,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?)",
                id, clinicId, professionalId, chairId, Timestamp.from(startAt), Timestamp.from(endAt),
                Timestamp.from(now), Timestamp.from(now));
        return id;
    }
}
