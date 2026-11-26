package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentExclusionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    private UUID clinicId;
    private UUID professionalA;
    private UUID professionalB;
    private UUID chairA;
    private UUID chairB;
    private UUID patientId;
    private UUID serviceId;

    private static final Instant DIEZ = Instant.parse("2030-06-03T10:00:00Z");
    private static final Instant DIEZ_Y_MEDIA = Instant.parse("2030-06-03T10:30:00Z");
    private static final Instant ONCE = Instant.parse("2030-06-03T11:00:00Z");

    @BeforeEach
    void setUp() {
        clinicId = TestData.clinic(jdbc);
        professionalA = TestData.professional(jdbc, clinicId);
        professionalB = TestData.professional(jdbc, clinicId);
        chairA = TestData.chair(jdbc, clinicId);
        chairB = TestData.chair(jdbc, clinicId);
        patientId = TestData.patient(jdbc, clinicId);
        serviceId = TestData.service(jdbc, clinicId, 30);
    }

    @Test
    void lasRestriccionesDeExclusionIncluyenAusencias() {
        var definiciones = jdbc.queryForList("""
                SELECT conname, pg_get_constraintdef(oid) AS definition
                FROM pg_constraint
                WHERE conrelid = 'appointment'::regclass
                  AND conname IN ('no_overlap_professional', 'no_overlap_chair')
                """);

        assertEquals(2, definiciones.size());
        assertTrue(definiciones.stream().anyMatch(f -> "no_overlap_professional".equals(f.get("conname"))
                && String.valueOf(f.get("definition")).contains("tstzrange(start_at, end_at)")
                && String.valueOf(f.get("definition")).contains("NO_SHOW")));
        assertTrue(definiciones.stream().anyMatch(f -> "no_overlap_chair".equals(f.get("conname"))
                && String.valueOf(f.get("definition")).contains("tstzrange(start_at, end_at)")
                && String.valueOf(f.get("definition")).contains("NO_SHOW")));
    }

    @Test
    void noOverlapProfessionalRechazaTurnoSuperpuesto() {
        TestData.appointment(jdbc, clinicId, professionalA, chairA, patientId, serviceId,
                DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.SCHEDULED);

        assertThrows(DataIntegrityViolationException.class, () -> TestData.appointment(
                jdbc, clinicId, professionalA, chairB, patientId, serviceId,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z"),
                AppointmentStatus.CONFIRMED));
    }

    @Test
    void noOverlapChairRechazaOtroProfesionalEnElMismoSillon() {
        TestData.appointment(jdbc, clinicId, professionalA, chairA, patientId, serviceId,
                DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.SCHEDULED);

        assertThrows(DataIntegrityViolationException.class, () -> TestData.appointment(
                jdbc, clinicId, professionalB, chairA, patientId, serviceId,
                Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z"),
                AppointmentStatus.SCHEDULED));
    }

    @Test
    void predicadoRechazaSolapamientoParaEstadosQueOcupan() {
        for (String estadoActivo : List.of("SCHEDULED", "CONFIRMED", "IN_PROGRESS", "NO_SHOW")) {
            UUID clinica = TestData.clinic(jdbc);
            UUID profesional = TestData.professional(jdbc, clinica);
            UUID sillon = TestData.chair(jdbc, clinica);
            UUID paciente = TestData.patient(jdbc, clinica);
            UUID prestacion = TestData.service(jdbc, clinica, 30);
            TestData.appointment(jdbc, clinica, profesional, sillon, paciente, prestacion,
                    DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.SCHEDULED);

            assertThrows(DataIntegrityViolationException.class, () -> TestData.appointment(
                    jdbc, clinica, profesional, sillon, paciente, prestacion,
                    Instant.parse("2030-06-03T10:15:00Z"), Instant.parse("2030-06-03T10:45:00Z"),
                    AppointmentStatus.valueOf(estadoActivo)), estadoActivo);
        }
    }

    @Test
    void estadosQueLiberanElHorarioNoActivanLaRestriccion() {
        for (String estadoInactivo : List.of("COMPLETED", "CANCELLED")) {
            TestData.appointment(jdbc, clinicId, professionalA, chairA, patientId, serviceId,
                    DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.valueOf(estadoInactivo));
        }

        assertDoesNotThrow(() -> TestData.appointment(jdbc, clinicId, professionalA, chairA,
                patientId, serviceId, DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.SCHEDULED));
    }

    @Test
    void bordeAbiertoEsAceptadoPorLaBase() {
        TestData.appointment(jdbc, clinicId, professionalA, chairA, patientId, serviceId,
                DIEZ, DIEZ_Y_MEDIA, AppointmentStatus.SCHEDULED);
        TestData.appointment(jdbc, clinicId, professionalA, chairA, patientId, serviceId,
                DIEZ_Y_MEDIA, ONCE, AppointmentStatus.SCHEDULED);

        Integer cantidad = jdbc.queryForObject(
                "SELECT count(*) FROM appointment WHERE clinic_id=? AND professional_id=?",
                Integer.class, clinicId, professionalA);
        assertEquals(2, cantidad);
    }
}
