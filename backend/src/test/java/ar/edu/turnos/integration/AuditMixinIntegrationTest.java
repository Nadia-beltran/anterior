package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.domain.port.ClinicRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AuditMixinIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ClinicRepository clinicRepository;

    @Test
    void timestampsPopulatedOnInsertAndUpdate() {
        Clinic c = new Clinic();
        c.setName("Demo");
        c.setSlug("audit-" + System.nanoTime());
        Clinic saved = clinicRepository.save(c);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        Instant before = saved.getUpdatedAt();
        // update
        saved.setName("Demo2");
        Clinic updated = clinicRepository.save(saved);
        assertThat(updated.getUpdatedAt()).isAfterOrEqualTo(before);
    }
}
