package ar.edu.turnos.domain.policy;

import ar.edu.turnos.domain.model.AppointmentStatus;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static ar.edu.turnos.domain.model.AppointmentStatus.*;

public class AppointmentLifecyclePolicy {
    public boolean canChangeStatus(AppointmentStatus from, AppointmentStatus to) {
        return switch (from) {
            case SCHEDULED -> to == CONFIRMED || to == NO_SHOW;
            case CONFIRMED -> to == IN_PROGRESS || to == NO_SHOW;
            case IN_PROGRESS -> to == COMPLETED;
            case COMPLETED, CANCELLED, NO_SHOW -> false;
        };
    }

    public boolean canCancel(AppointmentStatus status) {
        return status == SCHEDULED || status == CONFIRMED;
    }

    public boolean hasCancellationNotice(Instant startAt, Instant now, int hours) {
        return !startAt.isBefore(now.plus(hours, ChronoUnit.HOURS));
    }
}
