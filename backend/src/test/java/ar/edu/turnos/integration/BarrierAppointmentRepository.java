package ar.edu.turnos.integration;

import ar.edu.turnos.domain.model.Appointment;
import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.infrastructure.persistence.adapter.AppointmentRepositoryAdapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Decorador de test, no un mock: delega todo al adaptador JPA real y solo sincroniza dos lecturas
 * para hacer determinista la carrera entre la política y el EXCLUDE.
 */
public class BarrierAppointmentRepository implements AppointmentRepository {

    private final AppointmentRepository delegate;

    private static volatile CyclicBarrier barrier;
    private static volatile AppointmentRead appointmentRead;

    public BarrierAppointmentRepository(AppointmentRepositoryAdapter delegate) {
        this.delegate = delegate;
    }

    public static void sincronizarDosLecturas() {
        barrier = new CyclicBarrier(2);
    }

    public static void desactivar() {
        barrier = null;
        appointmentRead = null;
    }

    public static void sincronizarDosLecturasDe(UUID appointmentId) {
        appointmentRead = new AppointmentRead(appointmentId, new CyclicBarrier(2, () -> appointmentRead = null));
    }

    private void esperar() {
        CyclicBarrier actual = barrier;
        if (actual == null) {
            return;
        }
        await(actual);
    }

    private static void await(CyclicBarrier actual) {
        try {
            actual.await(30, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        } catch (BrokenBarrierException | TimeoutException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Override
    public List<Appointment> findActiveOverlapping(UUID clinicId, UUID professionalId, UUID chairId,
                                                   Instant startAt, Instant endAt) {
        esperar();
        List<Appointment> encontrados = delegate.findActiveOverlapping(
                clinicId, professionalId, chairId, startAt, endAt);
        esperar();
        return encontrados;
    }

    @Override
    public Optional<Appointment> findById(UUID id) {
        var appointment = delegate.findById(id);
        var read = appointmentRead;
        if (read != null && read.id().equals(id)) {
            await(read.barrier());
        }
        return appointment;
    }

    private record AppointmentRead(UUID id, CyclicBarrier barrier) {}

    @Override
    public Appointment save(Appointment entity) {
        return delegate.save(entity);
    }

    @Override
    public void delete(Appointment entity) {
        delegate.delete(entity);
    }

    @Override
    public List<Appointment> findAll() {
        return delegate.findAll();
    }

    @Override
    public List<Appointment> findAllByClinicId(UUID clinicId) {
        return delegate.findAllByClinicId(clinicId);
    }

    @Override
    public List<Appointment> findByRange(UUID clinicId, Instant from, Instant to,
                                         UUID professionalId, UUID chairId) {
        return delegate.findByRange(clinicId, from, to, professionalId, chairId);
    }

    @Override
    public void flush() {
        delegate.flush();
    }
}
