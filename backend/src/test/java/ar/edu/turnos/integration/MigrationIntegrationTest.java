package ar.edu.turnos.integration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Flyway flyway;

    private static final Set<String> EXPECTED_TABLES = Set.of(
            "clinic", "professional", "chair", "service", "patient", "app_user",
            "working_hours", "schedule_block", "appointment", "audit_event");

    @Test
    void allDomainTablesExist() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class);
        assertThat(tables).containsAll(EXPECTED_TABLES);
    }

    @Test
    void flywayHasNoPendingMigrations() {
        assertThat(flyway.info().pending()).isEmpty();
    }
}
