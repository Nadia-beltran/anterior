package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.AppointmentStatus;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppointmentLifecycleMigrationIntegrationTest extends AbstractIntegrationTest {
    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");
    private static final Instant END = START.plusSeconds(1800);

    @Autowired JdbcTemplate admin;
    @Autowired Environment environment;
    private String database;
    private DriverManagerDataSource dataSource;
    private JdbcTemplate jdbc;
    private UUID clinic;
    private UUID professional;
    private UUID chair;
    private UUID patient;
    private UUID service;

    @BeforeEach
    void crearBaseConV1() {
        database = "lifecycle_" + UUID.randomUUID().toString().replace("-", "");
        admin.execute("CREATE DATABASE " + database);
        String url = environment.getRequiredProperty("spring.datasource.url");
        dataSource = new DriverManagerDataSource(
                url.replaceFirst("/[^/?]+(?=\\?|$)", "/" + database),
                environment.getRequiredProperty("spring.datasource.username"),
                environment.getRequiredProperty("spring.datasource.password"));
        jdbc = new JdbcTemplate(dataSource);
        Flyway.configure().dataSource(dataSource).target("1").load().migrate();
        clinic = TestData.clinic(jdbc);
        professional = TestData.professional(jdbc, clinic);
        chair = TestData.chair(jdbc, clinic);
        patient = TestData.patient(jdbc, clinic);
        service = TestData.service(jdbc, clinic, 30);
    }

    @AfterEach
    void eliminarBaseDePrueba() {
        admin.execute("DROP DATABASE IF EXISTS " + database);
    }

    @Test
    void migraAusenciasCompatiblesYAplicaAmbasRestricciones() {
        UUID absent = appointment(professional, chair, AppointmentStatus.NO_SHOW);
        Flyway.configure().dataSource(dataSource).load().migrate();
        assertThat(versionTresAplicada()).isEqualTo(1);
        assertThat(statusOf(absent)).isEqualTo("NO_SHOW");

        UUID otherChair = TestData.chair(jdbc, clinic);
        UUID otherProfessional = TestData.professional(jdbc, clinic);
        assertThatThrownBy(() -> appointment(professional, otherChair, AppointmentStatus.SCHEDULED))
                .isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("no_overlap_professional");
        assertThatThrownBy(() -> appointment(otherProfessional, chair, AppointmentStatus.SCHEDULED))
                .isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("no_overlap_chair");

        appointment(otherProfessional, otherChair, AppointmentStatus.CANCELLED);
        UUID replacement = appointment(otherProfessional, otherChair, AppointmentStatus.SCHEDULED);
        assertThat(statusOf(replacement)).isEqualTo("SCHEDULED");
    }

    @Test
    void fallaConDiagnosticoYPreservaLosTurnosYRestriccionesPrevias() {
        UUID absent = appointment(professional, chair, AppointmentStatus.NO_SHOW);
        UUID scheduled = appointment(professional, chair, AppointmentStatus.SCHEDULED);
        var before = snapshots();

        assertThatThrownBy(() -> Flyway.configure().dataSource(dataSource).load().migrate())
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("NO_SHOW")
                .hasMessageContaining("solapamientos");

        assertThat(versionTresAplicada()).isZero();
        assertThat(snapshots()).isEqualTo(before);
        assertThat(statusOf(absent)).isEqualTo("NO_SHOW");
        assertThat(statusOf(scheduled)).isEqualTo("SCHEDULED");
        assertThatThrownBy(() -> appointment(professional, chair, AppointmentStatus.CONFIRMED))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(appointment(professional, chair, AppointmentStatus.NO_SHOW)).isNotNull();
    }

    private UUID appointment(UUID professionalId, UUID chairId, AppointmentStatus status) {
        return TestData.appointment(jdbc, clinic, professionalId, chairId, patient, service, START, END, status);
    }

    private String statusOf(UUID id) {
        return jdbc.queryForObject("SELECT status FROM appointment WHERE id = ?", String.class, id);
    }

    private int versionTresAplicada() {
        return jdbc.queryForObject("""
                SELECT count(*) FROM flyway_schema_history WHERE version = '3' AND success
                """, Integer.class);
    }

    private java.util.List<String> snapshots() {
        return jdbc.queryForList("SELECT to_jsonb(a)::text FROM appointment a ORDER BY id", String.class);
    }
}
