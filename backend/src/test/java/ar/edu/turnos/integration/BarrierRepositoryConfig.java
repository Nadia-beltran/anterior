package ar.edu.turnos.integration;

import ar.edu.turnos.domain.port.AppointmentRepository;
import ar.edu.turnos.infrastructure.persistence.adapter.AppointmentRepositoryAdapter;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Habilita el decorador de sincronización solo en el test de concurrencia. */
@TestConfiguration
public class BarrierRepositoryConfig {

    @Bean
    @Primary
    AppointmentRepository barrierAppointmentRepository(AppointmentRepositoryAdapter real) {
        return new BarrierAppointmentRepository(real);
    }
}
