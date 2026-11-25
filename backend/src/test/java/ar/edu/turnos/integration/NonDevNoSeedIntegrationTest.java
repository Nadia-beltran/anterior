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
@ActiveProfiles("test")
class NonDevNoSeedIntegrationTest {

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

    @Test
    void noSeedDataOutsideDev() {
        Integer clinics = jdbc.queryForObject("SELECT count(*) FROM clinic", Integer.class);
        Integer users = jdbc.queryForObject("SELECT count(*) FROM app_user", Integer.class);
        Integer patients = jdbc.queryForObject("SELECT count(*) FROM patient", Integer.class);
        assertThat(clinics).isEqualTo(0);
        assertThat(users).isEqualTo(0);
        assertThat(patients).isEqualTo(0);
    }
}
