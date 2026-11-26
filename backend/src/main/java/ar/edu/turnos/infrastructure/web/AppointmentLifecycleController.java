package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.exception.InvalidRequestException;
import ar.edu.turnos.application.usecase.AppointmentLifecycleService;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.infrastructure.web.dto.AppointmentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/appointments/{id}")
public class AppointmentLifecycleController {
    private final AppointmentLifecycleService lifecycle;

    public AppointmentLifecycleController(AppointmentLifecycleService lifecycle) {
        this.lifecycle = lifecycle;
    }

    @PostMapping("/cancel")
    public AppointmentResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelRequest request) {
        return AppointmentResponse.from(lifecycle.cancel(id, request.reason()));
    }

    @PatchMapping("/status")
    public AppointmentResponse status(@PathVariable UUID id, @Valid @RequestBody StatusRequest request) {
        return AppointmentResponse.from(lifecycle.changeStatus(id, request.parsedStatus()));
    }

    record CancelRequest(@NotBlank @Size(max = 200) String reason) {}

    record StatusRequest(@NotBlank String status) {
        AppointmentStatus parsedStatus() {
            try {
                return AppointmentStatus.valueOf(status);
            } catch (IllegalArgumentException ex) {
                throw new InvalidRequestException("El estado solicitado es inválido.");
            }
        }
    }
}
