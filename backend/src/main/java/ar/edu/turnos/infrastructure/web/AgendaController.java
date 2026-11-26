package ar.edu.turnos.infrastructure.web;

import ar.edu.turnos.application.usecase.AgendaView;
import ar.edu.turnos.application.usecase.GetAgendaService;
import ar.edu.turnos.infrastructure.web.dto.AgendaResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Controller delgado de agenda: convierte la vista de aplicación al contrato HTTP. */
@RestController
@RequestMapping("/api/agenda")
public class AgendaController {

    private final GetAgendaService getAgendaService;

    public AgendaController(GetAgendaService getAgendaService) {
        this.getAgendaService = getAgendaService;
    }

    @GetMapping
    public AgendaResponse get(@RequestParam(required = false) Instant from,
                              @RequestParam(required = false) Instant to,
                              @RequestParam(required = false) UUID professionalId,
                              @RequestParam(required = false) UUID chairId) {
        AgendaView vista = getAgendaService.get(from, to, professionalId, chairId);
        List<AgendaResponse.ProfessionalAgenda> grupos = vista.groups().stream()
                .map(g -> new AgendaResponse.ProfessionalAgenda(g.professionalId(),
                        g.appointments().stream()
                                .map(a -> new AgendaResponse.AgendaAppointment(
                                        a.id(), a.patientId(), a.chairId(), a.serviceId(),
                                        a.startAt(), a.endAt(), a.startLocal(), a.endLocal(), a.status()))
                                .toList()))
                .toList();
        return new AgendaResponse(vista.timezone(), grupos);
    }
}
