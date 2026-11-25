package ar.edu.turnos.infrastructure.persistence.mapper;

import ar.edu.turnos.domain.model.Clinic;
import ar.edu.turnos.infrastructure.persistence.jpa.ClinicJpaEntity;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MapperRoundTripTest {
    @Test
    void clinicRoundTrip() {
        Clinic c = new Clinic();
        c.setId(UUID.randomUUID());
        c.setName("Demo");
        c.setSlug("demo");
        ClinicJpaEntity e = ClinicMapper.toJpa(c);
        Clinic back = ClinicMapper.toDomain(e);
        assertEquals(c.getId(), back.getId());
        assertEquals(c.getName(), back.getName());
        assertEquals(c.getSlug(), back.getSlug());
    }
}
