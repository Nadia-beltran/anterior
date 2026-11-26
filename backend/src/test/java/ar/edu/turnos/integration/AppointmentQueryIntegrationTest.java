package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.port.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentQueryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicA;
    private UUID professionalA;
    private UUID chairA;
    private UUID clinicB;
    private UUID professionalB;
    private UUID chairB;
    private UUID appointmentA;
    private UUID cancelledA;

    private static final Instant DIEZ = Instant.parse("2030-06-03T10:00:00Z");
    private static final Instant ONCE = Instant.parse("2030-06-03T11:00:00Z");
    private static final Instant DOCE = Instant.parse("2030-06-03T12:00:00Z");

    @BeforeEach
    void setUp() {
        clinicA = TestData.clinic(jdbc);
        professionalA = TestData.professional(jdbc, clinicA);
        chairA = TestData.chair(jdbc, clinicA);
        UUID patientA = TestData.patient(jdbc, clinicA);
        UUID serviceA = TestData.service(jdbc, clinicA, 30);

        clinicB = TestData.clinic(jdbc);
        professionalB = TestData.professional(jdbc, clinicB);
        chairB = TestData.chair(jdbc, clinicB);
        UUID patientB = TestData.patient(jdbc, clinicB);
        UUID serviceB = TestData.service(jdbc, clinicB, 30);

        appointmentA = TestData.appointment(jdbc, clinicA, professionalA, chairA, patientA, serviceA,
                DIEZ, DIEZ.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        cancelledA = TestData.appointment(jdbc, clinicA, professionalA, chairA, patientA, serviceA,
                ONCE, ONCE.plusSeconds(1800), AppointmentStatus.CANCELLED);
        TestData.appointment(jdbc, clinicB, professionalB, chairB, patientB, serviceB,
                DIEZ, DIEZ.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        UUID otroProfesionalA = TestData.professional(jdbc, clinicA);
        UUID otroSillonA = TestData.chair(jdbc, clinicA);
        TestData.appointment(jdbc, clinicA, otroProfesionalA, otroSillonA, patientA, serviceA,
                DOCE, DOCE.plusSeconds(1800), AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicA, otroProfesionalA, otroSillonA, patientA, serviceA,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z"),
                AppointmentStatus.SCHEDULED);
    }

    @Test
    void overlapsSoloActivosDeLaClinica() {
        List<Appointment> found = repository.findActiveOverlapping(clinicA, professionalA, chairA,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z"));

        assertEquals(1, found.size());
        assertEquals(appointmentA, found.get(0).getId());
        assertTrue(found.stream().noneMatch(a -> clinicB.equals(a.getClinicId())));
        assertTrue(found.stream().noneMatch(a -> cancelledA.equals(a.getId())));
    }

    @Test
    void rangoConFiltrosOpcionalesCombinaCondiciones() {
        Instant from = Instant.parse("2030-06-03T09:00:00Z");
        Instant to = Instant.parse("2030-06-03T13:00:00Z");

        assertEquals(4, repository.findByRange(clinicA, from, to, null, null).size());
        assertEquals(2, repository.findByRange(clinicA, from, to, professionalA, chairA).size());
        assertEquals(1, repository.findByRange(clinicA, from, to, professionalA, null).stream()
                .filter(a -> AppointmentStatus.SCHEDULED.equals(a.getStatus())).count());
        assertTrue(repository.findByRange(clinicB, from, to, professionalA, chairA).isEmpty());
    }

    @Test
    void filtrosIndividualesPorProfesionalYSillon() {
        Instant from = Instant.parse("2030-06-03T09:00:00Z");
        Instant to = Instant.parse("2030-06-03T13:00:00Z");

        assertEquals(2, repository.findByRange(clinicA, from, to, professionalA, null).size());
        assertEquals(2, repository.findByRange(clinicA, from, to, null, chairA).size());
        assertEquals(1, repository.findActiveOverlapping(clinicA, professionalA, null,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z")).size());
        assertEquals(1, repository.findActiveOverlapping(clinicA, null, chairA,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z")).size());
    }

    @Test
    void consultasUsanLosIndicesExistentes() {
        jdbc.execute("SET enable_seqscan = off");
        try {
            String planProfesional = String.join("\n", jdbc.queryForList(
                    "EXPLAIN SELECT * FROM appointment WHERE clinic_id=? AND professional_id=? AND start_at < ? AND end_at > ?",
                    String.class, clinicA, professionalA, java.sql.Timestamp.from(ONCE),
                    java.sql.Timestamp.from(DIEZ)));
            String planSillon = String.join("\n", jdbc.queryForList(
                    "EXPLAIN SELECT * FROM appointment WHERE clinic_id=? AND chair_id=? AND start_at < ? AND end_at > ?",
                    String.class, clinicA, chairA, java.sql.Timestamp.from(ONCE),
                    java.sql.Timestamp.from(DIEZ)));
            assertTrue(planProfesional.contains("idx_appointment_professional"), planProfesional);
            assertTrue(planSillon.contains("idx_appointment_chair"), planSillon);
        } finally {
            jdbc.execute("SET enable_seqscan = on");
        }
    }
}
