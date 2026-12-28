package de.jensk.eink.demo;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Demomodus: Die Uhr steht, damit immer dasselbe Vorzeigebild entsteht und nichts veraltet. */
@Configuration
@Profile("demo")
public class DemoConfig {

    static final ZonedDateTime NOW = ZonedDateTime.of(2027, 4, 10, 10, 0, 0, 0, ZoneId.of("Europe/Berlin"));

    @Bean
    Clock demoClock() {
        return Clock.fixed(NOW.toInstant(), NOW.getZone());
    }
}
