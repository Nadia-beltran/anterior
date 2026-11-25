package ar.edu.turnos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumValuesTest {
    @Test
    void roleHasExpectedValues() {
        assertArrayEquals(new Role[]{Role.RECEPTION, Role.DENTIST}, Role.values());
    }

    @Test
    void appointmentStatusHasExpectedValues() {
        assertEquals(6, AppointmentStatus.values().length);
    }

    @Test
    void appointmentOriginHasExpectedValues() {
        assertArrayEquals(new AppointmentOrigin[]{AppointmentOrigin.PUBLIC, AppointmentOrigin.RECEPTION}, AppointmentOrigin.values());
    }
}
