package ar.edu.turnos.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@ActiveProfiles({"dev", "test"})
class DevSeedIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("turnos").withUsername("turnos").withPassword("turnos");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ar.edu.turnos.infrastructure.seed.DevDataSeeder seeder;

    @Test
    void seedCreatesDemoData() {
        Integer clinics = jdbc.queryForObject("SELECT count(*) FROM clinic WHERE slug='demo'", Integer.class);
        assertThat(clinics).isEqualTo(1);
        Integer users = jdbc.queryForObject("SELECT count(*) FROM app_user WHERE email IN ('recepcion@demo.test','odontologo@demo.test')", Integer.class);
        assertThat(users).isEqualTo(2);
        Integer profs = jdbc.queryForObject("SELECT count(*) FROM professional", Integer.class);
        assertThat(profs).isGreaterThanOrEqualTo(1);
        Integer chairs = jdbc.queryForObject("SELECT count(*) FROM chair WHERE name='Sillón 1'", Integer.class);
        assertThat(chairs).isEqualTo(1);
        Integer services = jdbc.queryForObject("SELECT count(*) FROM service", Integer.class);
        assertThat(services).isEqualTo(3);
        Integer patients = jdbc.queryForObject("SELECT count(*) FROM patient", Integer.class);
        assertThat(patients).isEqualTo(2);
        Integer wh = jdbc.queryForObject("SELECT count(*) FROM working_hours", Integer.class);
        assertThat(wh).isEqualTo(5);
    }

    @Test
    void seedIsIdempotent() throws Exception {
        seeder.run(null);
        Integer clinics = jdbc.queryForObject("SELECT count(*) FROM clinic WHERE slug='demo'", Integer.class);
        assertThat(clinics).isEqualTo(1);
        Integer users = jdbc.queryForObject("SELECT count(*) FROM app_user WHERE email IN ('recepcion@demo.test','odontologo@demo.test')", Integer.class);
        assertThat(users).isEqualTo(2);
    }
}
