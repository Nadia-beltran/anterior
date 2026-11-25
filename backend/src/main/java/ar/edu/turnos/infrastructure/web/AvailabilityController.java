package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.usecase.AvailabilityView;
import ar.edu.turnos.application.usecase.FindAvailableSlotsService;
import ar.edu.turnos.infrastructure.web.dto.AvailabilityResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Controller delgado de disponibilidad. */
@RestController
@RequestMapping("/api/appointments/availability")
public class AvailabilityController {

    private final FindAvailableSlotsService findAvailableSlotsService;

    public AvailabilityController(FindAvailableSlotsService findAvailableSlotsService) {
        this.findAvailableSlotsService = findAvailableSlotsService;
    }

    @GetMapping
    public AvailabilityResponse availability(@RequestParam(required = false) Instant from,
                                             @RequestParam(required = false) Instant to,
                                             @RequestParam(required = false) UUID professionalId,
                                             @RequestParam(required = false) UUID chairId,
                                             @RequestParam(defaultValue = "30") int durationMinutes) {
        AvailabilityView vista = findAvailableSlotsService.find(
                from, to, professionalId, chairId, durationMinutes);
        List<AvailabilityResponse.Slot> slots = vista.slots().stream()
                .map(s -> new AvailabilityResponse.Slot(
                        s.startAt(), s.endAt(), s.startLocal(), s.endLocal()))
                .toList();
        return new AvailabilityResponse(vista.timezone(), slots);
    }
}
