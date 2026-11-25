package ar.edu.turnos.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConstraintIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalId;
    private UUID chairId;
    private UUID patientId;
    private UUID serviceId;

    @BeforeEach
    void setup() {
        clinicId = UUID.randomUUID();
        jdbc.update("INSERT INTO clinic (id,name,slug,created_at,updated_at) VALUES (?,?,?,?,?)",
                clinicId, "C", "slug-" + clinicId, java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
        professionalId = UUID.randomUUID();
        jdbc.update("INSERT INTO professional (id,clinic_id,full_name,created_at,updated_at) VALUES (?,?,?,?,?)",
                professionalId, clinicId, "Prof", java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
        chairId = UUID.randomUUID();
        jdbc.update("INSERT INTO chair (id,clinic_id,name,created_at,updated_at) VALUES (?,?,?,?,?)",
                chairId, clinicId, "Sillon", java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
        patientId = UUID.randomUUID();
        jdbc.update("INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                patientId, clinicId, "111", "Pac", java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
        serviceId = UUID.randomUUID();
        jdbc.update("INSERT INTO service (id,clinic_id,name,duration_minutes,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                serviceId, clinicId, "Svc", 30, java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
    }

    @Test
    void duplicateClinicSlugRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO clinic (id,name,slug,created_at,updated_at) VALUES (?,?,?,?,?)",
                UUID.randomUUID(), "C2", "slug-" + clinicId, java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
        // duplicate of existing slug
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO clinic (id,name,slug,created_at,updated_at) VALUES (?,?,?,?,?)",
                UUID.randomUUID(), "C2", (String) jdbc.queryForObject("SELECT slug FROM clinic WHERE id=?", String.class, clinicId),
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void dentistWithoutProfessionalRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO app_user (id,clinic_id,email,password_hash,full_name,role,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId, "d@test", "h", "Dentist", "DENTIST",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void receptionUserAllowedNullProfessional() {
        jdbc.update("INSERT INTO app_user (id,clinic_id,email,password_hash,full_name,role,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId, "r@test", "h", "Recep", "RECEPTION",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now()));
    }

    @Test
    void duplicatePatientDniInSameClinicRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId, "111", "Pac2",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void sameDniDifferentClinicAllowed() {
        UUID otherClinic = UUID.randomUUID();
        jdbc.update("INSERT INTO clinic (id,name,slug,created_at,updated_at) VALUES (?,?,?,?,?)",
                otherClinic, "C2", "slug2-" + otherClinic, java.sql.Timestamp.from(java.time.Instant.now()),
                java.sql.Timestamp.from(java.time.Instant.now()));
        jdbc.update("INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID(), otherClinic, "111", "Pac3",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now()));
    }

    @Test
    void duplicateChairNameInSameClinicRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO chair (id,clinic_id,name,created_at,updated_at) VALUES (?,?,?,?,?)",
                UUID.randomUUID(), clinicId, "Sillon",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void workingHoursInvalidIntervalRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO working_hours (id,professional_id,weekday,start_time,end_time,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), professionalId, 1, java.sql.Time.valueOf("10:00:00"), java.sql.Time.valueOf("09:00:00"),
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void workingHoursDuplicateRejected() {
        jdbc.update("INSERT INTO working_hours (id,professional_id,weekday,start_time,end_time,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), professionalId, 1, java.sql.Time.valueOf("09:00:00"), java.sql.Time.valueOf("10:00:00"),
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now()));
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO working_hours (id,professional_id,weekday,start_time,end_time,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), professionalId, 1, java.sql.Time.valueOf("09:00:00"), java.sql.Time.valueOf("10:00:00"),
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void scheduleBlockWithoutProfessionalAndChairRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO schedule_block (id,clinic_id,start_at,end_at,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId,
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now().plusSeconds(60)),
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void scheduleBlockInvalidIntervalRejected() {
        Instant now = java.time.Instant.now();
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO schedule_block (id,clinic_id,professional_id,start_at,end_at,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId, professionalId,
                java.sql.Timestamp.from(now.plusSeconds(60)), java.sql.Timestamp.from(now),
                java.sql.Timestamp.from(now), java.sql.Timestamp.from(now)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void appointmentInvalidIntervalRejected() {
        Instant now = java.time.Instant.now();
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO appointment (id,clinic_id,patient_id,professional_id,chair_id,service_id,start_at,end_at,origin,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                UUID.randomUUID(), clinicId, patientId, professionalId, chairId, serviceId,
                java.sql.Timestamp.from(now.plusSeconds(60)), java.sql.Timestamp.from(now), "RECEPTION",
                java.sql.Timestamp.from(now), java.sql.Timestamp.from(now)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void appointmentDefaultsApplied() {
        Instant now = java.time.Instant.now();
        UUID aid = UUID.randomUUID();
        jdbc.update("INSERT INTO appointment (id,clinic_id,patient_id,professional_id,chair_id,service_id,start_at,end_at,origin,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                aid, clinicId, patientId, professionalId, chairId, serviceId,
                java.sql.Timestamp.from(now), java.sql.Timestamp.from(now.plusSeconds(60)), "RECEPTION",
                java.sql.Timestamp.from(now), java.sql.Timestamp.from(now));
        String status = jdbc.queryForObject("SELECT status FROM appointment WHERE id=?", String.class, aid);
        int version = jdbc.queryForObject("SELECT version FROM appointment WHERE id=?", Integer.class, aid);
        org.junit.jupiter.api.Assertions.assertEquals("SCHEDULED", status);
        org.junit.jupiter.api.Assertions.assertEquals(0, version);
    }

    @Test
    void exclusionConstraintsAndExtensionPresent() {
        Integer ext = jdbc.queryForObject("SELECT count(*) FROM pg_extension WHERE extname='btree_gist'", Integer.class);
        org.junit.jupiter.api.Assertions.assertEquals(1, ext);
        Integer c1 = jdbc.queryForObject("SELECT count(*) FROM pg_constraint WHERE conname='no_overlap_professional'", Integer.class);
        Integer c2 = jdbc.queryForObject("SELECT count(*) FROM pg_constraint WHERE conname='no_overlap_chair'", Integer.class);
        org.junit.jupiter.api.Assertions.assertEquals(1, c1);
        org.junit.jupiter.api.Assertions.assertEquals(1, c2);
    }

    @Test
    void auditTimestampsPopulated() {
        // No hay trigger en la BD: la auditoria la hace JPA (ver AuditMixinIntegrationTest).
        // Un UPDATE por SQL no debe dejar los timestamps nulos ni invertidos.
        jdbc.update("UPDATE clinic SET name=? WHERE id=?", "C2", clinicId);
        java.sql.Timestamp created = jdbc.queryForObject("SELECT created_at FROM clinic WHERE id=?", java.sql.Timestamp.class, clinicId);
        java.sql.Timestamp updated = jdbc.queryForObject("SELECT updated_at FROM clinic WHERE id=?", java.sql.Timestamp.class, clinicId);
        org.junit.jupiter.api.Assertions.assertNotNull(created);
        org.junit.jupiter.api.Assertions.assertNotNull(updated);
        org.junit.jupiter.api.Assertions.assertFalse(updated.toInstant().isBefore(created.toInstant()));
    }

    @Test
    void tenantScopedNullClinicRejected() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID(), null, "999", "X",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
        // unknown clinic
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO patient (id,clinic_id,dni,full_name,created_at,updated_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID(), UUID.randomUUID(), "998", "Y",
                java.sql.Timestamp.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
