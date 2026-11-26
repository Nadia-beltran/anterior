package ar.edu.turnos.domain.policy;

import ar.edu.turnos.domain.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import static ar.edu.turnos.domain.model.AppointmentStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class AppointmentLifecyclePolicyTest {
    private final AppointmentLifecyclePolicy policy = new AppointmentLifecyclePolicy();
    private final Instant now = Instant.parse("2030-06-03T09:00:00Z");

    @Test
    void cubreTodaLaMatrizDeCambiosPorPatch() {
        var allowed = Map.of(SCHEDULED, Set.of(CONFIRMED, NO_SHOW), CONFIRMED, Set.of(IN_PROGRESS, NO_SHOW),
                IN_PROGRESS, Set.of(COMPLETED));
        for (var from : AppointmentStatus.values()) {
            for (var to : AppointmentStatus.values()) {
                assertEquals(allowed.getOrDefault(from, Set.of()).contains(to), policy.canChangeStatus(from, to),
                        from + " → " + to);
            }
        }
    }

    @Test
    void permiteCancelarExactamenteEnElUmbralConfigurado() {
        assertTrue(policy.hasCancellationNotice(now.plusSeconds(24 * 3600), now, 24));
        assertTrue(policy.hasCancellationNotice(now.plusSeconds(3 * 3600), now, 3));
        assertFalse(policy.hasCancellationNotice(now.plusSeconds(24 * 3600 - 1), now, 24));
    }

    @Test
    void soloPermiteCancelarTurnosProgramadosOConfirmados() {
        for (var status : AppointmentStatus.values()) {
            assertEquals(status == SCHEDULED || status == CONFIRMED, policy.canCancel(status), status.name());
        }
    }
}
