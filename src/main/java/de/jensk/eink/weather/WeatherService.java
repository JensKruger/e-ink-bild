package de.jensk.eink.weather;

import jakarta.annotation.PostConstruct;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Hält das Wetter im Speicher, damit eine Bildabfrage nie auf das Internet wartet. */
@Service
public class WeatherService {

    static final Duration REFRESH_AFTER = Duration.ofMinutes(15);
    static final Duration UNUSABLE_AFTER = Duration.ofHours(12);

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final WeatherProvider provider;
    private final Clock clock;
    private volatile Weather latest;

    public WeatherService(WeatherProvider provider, Clock clock) {
        this.provider = provider;
        this.clock = clock;
    }

    /** Läuft beim Start einmal sofort. Scheitert ein Abruf, folgt der nächste Versuch nach einer Minute. */
    @PostConstruct
    @Scheduled(initialDelay = 60_000, fixedDelay = 60_000)
    public void refresh() {
        Weather known = latest;
        if (known != null && age(known).compareTo(REFRESH_AFTER) < 0) {
            return;
        }
        try {
            latest = provider.fetch();
        } catch (RuntimeException e) {
            log.warn("Wetterabruf fehlgeschlagen: {}", e.toString());
        }
    }

    /** Leer, wenn noch nie etwas geladen wurde oder die Daten zu alt sind. */
    public Optional<Weather> latest() {
        return Optional.ofNullable(latest).filter(weather -> age(weather).compareTo(UNUSABLE_AFTER) <= 0);
    }

    private Duration age(Weather weather) {
        return Duration.between(weather.fetchedAt(), Instant.now(clock));
    }
}
