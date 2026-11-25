package ar.edu.turnos.integration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/** Reloj fijo y ficticio: permite probar RN-TU-03 y derivaciones temporales sin depender del reloj real. */
@TestConfiguration
public class FixedClockTestConfig {

    @Bean
    @Primary
    Clock fixedClock() {
        return Clock.fixed(Instant.parse("2030-06-03T09:00:00Z"), ZoneOffset.UTC);
    }
}
