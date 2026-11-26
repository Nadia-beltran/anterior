
package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.usecase.CreateAppointmentCommand;
import ar.edu.turnos.application.usecase.CreateAppointmentService;
import ar.edu.turnos.application.usecase.ListAppointmentsService;
import ar.edu.turnos.application.usecase.RescheduleAppointmentCommand;
import ar.edu.turnos.application.usecase.RescheduleAppointmentService;
import ar.edu.turnos.infrastructure.web.dto.AppointmentResponse;
import ar.edu.turnos.infrastructure.web.dto.CreateAppointmentRequest;
import ar.edu.turnos.infrastructure.web.dto.RescheduleAppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final CreateAppointmentService createAppointmentService;
    private final ListAppointmentsService listAppointmentsService;
    private final RescheduleAppointmentService rescheduleAppointmentService;

    public AppointmentController(
            CreateAppointmentService createAppointmentService,
            ListAppointmentsService listAppointmentsService,
            RescheduleAppointmentService rescheduleAppointmentService) {

        this.createAppointmentService = createAppointmentService;
        this.listAppointmentsService = listAppointmentsService;
        this.rescheduleAppointmentService = rescheduleAppointmentService;
    }

    @GetMapping
    public List<AppointmentResponse> list(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) UUID professionalId,
            @RequestParam(required = false) UUID chairId) {

        return listAppointmentsService.list(from, to, professionalId, chairId)
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(
            @Valid @RequestBody CreateAppointmentRequest request) {

        var creado = createAppointmentService.create(
                new CreateAppointmentCommand(
                        request.patientId(),
                        request.serviceId(),
                        request.professionalId(),
                        request.chairId(),
                        request.startAt()));

        return ResponseEntity.status(201)
                .body(AppointmentResponse.from(creado));
    }

    @PostMapping("/{id}/reschedule")
    public ResponseEntity<AppointmentResponse> reschedule(
            @PathVariable UUID id,
            @Valid @RequestBody RescheduleAppointmentRequest request) {

        var reprogramado = rescheduleAppointmentService.reschedule(
                id,
                new RescheduleAppointmentCommand(
                        request.newStartAt(),
                        request.professionalId(),
                        request.chairId()));

        return ResponseEntity.ok(
                AppointmentResponse.from(reprogramado));
    }
}
