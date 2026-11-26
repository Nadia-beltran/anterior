package ar.edu.turnos.domain.policy;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.model.AppointmentOrigin;
import ar.edu.turnos.domain.model.AppointmentStatus;
import ar.edu.turnos.domain.model.ScheduleBlock;
import ar.edu.turnos.domain.model.Service;
import ar.edu.turnos.domain.model.WorkingHours;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AgendaPolicyTest {

    private static final UUID CLINIC_ID = UUID.randomUUID();
    private static final UUID PROFESSIONAL_ID = UUID.randomUUID();
    private static final UUID OTHER_PROFESSIONAL_ID = UUID.randomUUID();
    private static final UUID CHAIR_ID = UUID.randomUUID();
    private static final UUID OTHER_CHAIR_ID = UUID.randomUUID();
    private static final Instant START = Instant.parse("2030-06-03T13:00:00Z");
    private static final Instant END = Instant.parse("2030-06-03T14:00:00Z");

    @Test
    void solapamientoParcialDelMismoProfesionalEsRechazado() {
        Appointment existente = appointment(PROFESSIONAL_ID, CHAIR_ID,
                Instant.parse("2030-06-03T13:30:00Z"), Instant.parse("2030-06-03T14:30:00Z"),
                AppointmentStatus.CONFIRMED);

        var violation = AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, PROFESSIONAL_ID, START, END, List.of(existente));

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.PROFESSIONAL_OVERLAP, violation.orElseThrow().code());
    }

    @Test
    void sillonCompartidoConOtroProfesionalEsRechazado() {
        Appointment mismoSillon = appointment(OTHER_PROFESSIONAL_ID, CHAIR_ID,
                Instant.parse("2030-06-03T13:30:00Z"), Instant.parse("2030-06-03T14:30:00Z"),
                AppointmentStatus.CONFIRMED);

        var violation = AgendaPolicy.validateChairOverlap(
                CLINIC_ID, CHAIR_ID, START, END, List.of(mismoSillon));

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.CHAIR_OVERLAP, violation.orElseThrow().code());
    }

    @Test
    void inicioIgualAlFinDeOtroTurnoNoEsSolapamiento() {
        Appointment anterior = appointment(PROFESSIONAL_ID, CHAIR_ID,
                Instant.parse("2030-06-03T12:00:00Z"), START, AppointmentStatus.SCHEDULED);

        assertTrue(AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, PROFESSIONAL_ID, START, END, List.of(anterior)).isEmpty());
        assertTrue(AgendaPolicy.validateChairOverlap(
                CLINIC_ID, CHAIR_ID, START, END, List.of(anterior)).isEmpty());
    }

    @Test
    void finIgualAlInicioDeOtroTurnoNoEsSolapamiento() {
        Appointment posterior = appointment(PROFESSIONAL_ID, CHAIR_ID, END,
                Instant.parse("2030-06-03T15:00:00Z"), AppointmentStatus.SCHEDULED);

        assertTrue(AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, PROFESSIONAL_ID, START, END, List.of(posterior)).isEmpty());
        assertTrue(AgendaPolicy.validateChairOverlap(
                CLINIC_ID, CHAIR_ID, START, END, List.of(posterior)).isEmpty());
    }

    @Test
    void otroSillonEnElMismoIntervaloNoEsRechazado() {
        Appointment otroSillon = appointment(PROFESSIONAL_ID, OTHER_CHAIR_ID, START, END,
                AppointmentStatus.SCHEDULED);

        var violation = AgendaPolicy.validateChairOverlap(
                CLINIC_ID, CHAIR_ID, START, END, List.of(otroSillon));

        assertTrue(violation.isEmpty());
    }

    @Test
    void profesionalDistintoEnElMismoIntervaloNoEsRechazado() {
        Appointment otroProfesional = appointment(OTHER_PROFESSIONAL_ID, OTHER_CHAIR_ID, START, END,
                AppointmentStatus.SCHEDULED);

        var violation = AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, PROFESSIONAL_ID, START, END, List.of(otroProfesional));

        assertTrue(violation.isEmpty());
    }

    @Test
    void profesionalNuloNoGeneraFalsoSolapamiento() {
        Appointment existente = appointment(PROFESSIONAL_ID, CHAIR_ID, START, END,
                AppointmentStatus.SCHEDULED);

        assertTrue(AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, null, START, END, List.of(existente)).isEmpty());
    }

    @Test
    void sillonNuloNoGeneraFalsoSolapamiento() {
        Appointment existente = appointment(PROFESSIONAL_ID, CHAIR_ID, START, END,
                AppointmentStatus.SCHEDULED);

        assertTrue(AgendaPolicy.validateChairOverlap(
                CLINIC_ID, null, START, END, List.of(existente)).isEmpty());
    }

    @Test
    void identificadoresNulosEnBloquesNoFallanYRespetanElSillon() {
        ScheduleBlock bloqueDelSillon = block(CLINIC_ID, CHAIR_ID, null, START, END);

        assertEquals(AgendaErrorCode.SCHEDULE_BLOCKED, AgendaPolicy.validateScheduleBlocks(
                CLINIC_ID, null, CHAIR_ID, START, END, List.of(bloqueDelSillon))
                .orElseThrow().code());
    }

    @Test
    void sinIdentificadoresNoSeBloqueaLaAgenda() {
        ScheduleBlock bloqueDeLaClinica = block(CLINIC_ID, null, null, START, END);

        assertTrue(AgendaPolicy.validateScheduleBlocks(
                CLINIC_ID, null, null, START, END, List.of(bloqueDeLaClinica)).isEmpty());
    }

    @Test
    void duracionDerivadaDeLaPrestacion() {
        Service prestacion = new Service(CLINIC_ID, "Limpieza ficticia", 30);

        assertTrue(AgendaPolicy.validateDuration(START, START.plusSeconds(30 * 60L), prestacion).isEmpty());
        var violation = AgendaPolicy.validateDuration(START, START.plusSeconds(45 * 60L), prestacion);

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.INVALID_DURATION, violation.orElseThrow().code());
    }

    @Test
    void intervaloDentroYFueraDelHorarioDeTrabajo() {
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        WorkingHours horario = new WorkingHours(PROFESSIONAL_ID, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        Instant diez = ZonedDateTime.of(fecha, LocalTime.of(10, 0), zona).toInstant();
        Instant diecisieteCuarentaYCinco = ZonedDateTime.of(fecha, LocalTime.of(17, 45), zona).toInstant();

        assertTrue(AgendaPolicy.validateWorkingHours(
                diez, diez.plusSeconds(30 * 60L), List.of(horario), zona).isEmpty());
        var violation = AgendaPolicy.validateWorkingHours(
                diecisieteCuarentaYCinco, diecisieteCuarentaYCinco.plusSeconds(30 * 60L), List.of(horario), zona);

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.OUTSIDE_WORKING_HOURS, violation.orElseThrow().code());
    }

    @Test
    void bloqueoDelSillonRechazaElTurno() {
        var violation = AgendaPolicy.validateScheduleBlocks(CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID,
                START, END, List.of(block(CLINIC_ID, CHAIR_ID, null,
                        Instant.parse("2030-06-03T12:30:00Z"), Instant.parse("2030-06-03T13:30:00Z"))));

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.SCHEDULE_BLOCKED, violation.orElseThrow().code());
    }

    @Test
    void turnosInactivosNoGeneranSolapamiento() {
        Appointment completado = appointment(PROFESSIONAL_ID, CHAIR_ID, START, END, AppointmentStatus.COMPLETED);
        Appointment cancelado = appointment(PROFESSIONAL_ID, CHAIR_ID, START, END, AppointmentStatus.CANCELLED);

        assertTrue(AgendaPolicy.validateProfessionalOverlap(
                CLINIC_ID, PROFESSIONAL_ID, START, END, List.of(completado, cancelado)).isEmpty());
        assertTrue(AgendaPolicy.validateChairOverlap(
                CLINIC_ID, CHAIR_ID, START, END, List.of(completado, cancelado)).isEmpty());
    }

    @Test
    void validacionCompletaRespetaCodigosYPrioridad() {
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        AgendaContext valido = new AgendaContext(CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID, START,
                START.plusSeconds(30 * 60L), new Service(CLINIC_ID, "Control ficticio", 30),
                List.of(new WorkingHours(PROFESSIONAL_ID, fecha.getDayOfWeek().getValue(),
                        LocalTime.of(9, 0), LocalTime.of(18, 0))),
                List.of(), List.of(), zona, Instant.parse("2030-06-03T12:00:00Z"));

        assertTrue(AgendaPolicy.validate(valido).isEmpty());
        AgendaContext enElPasado = new AgendaContext(CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID,
                START, START.plusSeconds(30 * 60L), new Service(CLINIC_ID, "Control ficticio", 30),
                List.of(), List.of(), List.of(), zona, Instant.parse("2030-06-03T14:00:00Z"));
        assertEquals(AgendaErrorCode.APPOINTMENT_IN_PAST, AgendaPolicy.validate(enElPasado).orElseThrow().code());
    }

    @Test
    void bloqueosAjenosYBordeAbiertoNoAfectan() {
        var bloqueoProfesional = block(CLINIC_ID, OTHER_CHAIR_ID, PROFESSIONAL_ID,
                Instant.parse("2030-06-03T13:30:00Z"), Instant.parse("2030-06-03T14:30:00Z"));
        var bloqueOtraClinica = block(UUID.randomUUID(), CHAIR_ID, null, START, END);
        var bloqueEnElBorde = block(CLINIC_ID, CHAIR_ID, null,
                Instant.parse("2030-06-03T11:00:00Z"), START);

        assertEquals(AgendaErrorCode.SCHEDULE_BLOCKED, AgendaPolicy.validateScheduleBlocks(
                CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID, START, END, List.of(bloqueoProfesional))
                .orElseThrow().code());
        assertTrue(AgendaPolicy.validateScheduleBlocks(
                CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID, START, END, List.of(bloqueOtraClinica)).isEmpty());
        assertTrue(AgendaPolicy.validateScheduleBlocks(
                CLINIC_ID, PROFESSIONAL_ID, CHAIR_ID, START, END, List.of(bloqueEnElBorde)).isEmpty());
    }

    @Test
    void duracionDistintaYFinExactoEnElCierre() {
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        var fecha = START.atZone(zona).toLocalDate();
        WorkingHours horario = new WorkingHours(PROFESSIONAL_ID, fecha.getDayOfWeek().getValue(),
                LocalTime.of(9, 0), LocalTime.of(18, 0));
        Instant diecisieteQuince = ZonedDateTime.of(fecha, LocalTime.of(17, 15), zona).toInstant();
        Instant cierre = ZonedDateTime.of(fecha, LocalTime.of(18, 0), zona).toInstant();
        Service prestacionLarga = new Service(CLINIC_ID, "Tratamiento ficticio", 45);

        assertTrue(AgendaPolicy.validateDuration(
                diecisieteQuince, cierre, prestacionLarga).isEmpty());
        assertTrue(AgendaPolicy.validateWorkingHours(
                diecisieteQuince, cierre, List.of(horario), zona).isEmpty());
    }

    @Test
    void turnoEnElPastConRelojInyectado() {
        Instant ahora = Instant.parse("2030-06-03T12:00:00Z");

        var violation = AgendaPolicy.validateNotPast(ahora.minusSeconds(1), ahora);

        assertTrue(violation.isPresent());
        assertEquals(AgendaErrorCode.APPOINTMENT_IN_PAST, violation.orElseThrow().code());
        assertTrue(AgendaPolicy.validateNotPast(ahora, ahora).isEmpty());
    }

    private static ScheduleBlock block(UUID clinicId, UUID chairId, UUID professionalId,
                                       Instant startAt, Instant endAt) {
        ScheduleBlock block = new ScheduleBlock(clinicId, startAt, endAt);
        block.setChairId(chairId);
        block.setProfessionalId(professionalId);
        return block;
    }

    private static Appointment appointment(UUID professionalId, UUID chairId,
                                           Instant startAt, Instant endAt, AppointmentStatus status) {
        Appointment appointment = new Appointment(CLINIC_ID, UUID.randomUUID(), professionalId, chairId,
                UUID.randomUUID(), startAt, endAt, AppointmentOrigin.RECEPTION);
        appointment.setStatus(status);
        return appointment;
    }
}
