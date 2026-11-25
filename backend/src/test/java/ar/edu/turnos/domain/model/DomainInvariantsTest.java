package ar.edu.turnos.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DomainInvariantsTest {
    @Test
    void appointmentRequiresStartBeforeEnd() {
        Instant now = Instant.now();
        assertThrows(IllegalArgumentException.class, () ->
                new Appointment(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                        UUID.randomUUID(), now, now, AppointmentOrigin.RECEPTION));
        assertThrows(IllegalArgumentException.class, () ->
                new Appointment(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                        UUID.randomUUID(), now.plusSeconds(10), now, AppointmentOrigin.RECEPTION));
    }

    @Test
    void appointmentAllowsValidInterval() {
        Instant now = Instant.now();
        Appointment a = new Appointment(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), now, now.plusSeconds(60), AppointmentOrigin.RECEPTION);
        assertNotNull(a);
    }

    @Test
    void workingHoursWeekdayRange() {
        UUID pid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new WorkingHours(pid, 0, LocalTime.of(9,0), LocalTime.of(10,0)));
        assertThrows(IllegalArgumentException.class, () -> new WorkingHours(pid, 8, LocalTime.of(9,0), LocalTime.of(10,0)));
    }

    @Test
    void workingHoursStartBeforeEnd() {
        UUID pid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new WorkingHours(pid, 1, LocalTime.of(10,0), LocalTime.of(9,0)));
        assertThrows(IllegalArgumentException.class, () -> new WorkingHours(pid, 1, LocalTime.of(9,0), LocalTime.of(9,0)));
    }

    @Test
    void workingHoursValid() {
        UUID pid = UUID.randomUUID();
        WorkingHours wh = new WorkingHours(pid, 1, LocalTime.of(9,0), LocalTime.of(18,0));
        assertEquals(1, wh.getWeekday());
    }

    @Test
    void serviceDurationRange() {
        UUID cid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new Service(cid, "x", 4));
        assertThrows(IllegalArgumentException.class, () -> new Service(cid, "x", 481));
        Service s = new Service(cid, "x", 30);
        assertEquals(30, s.getDurationMinutes());
    }
}
