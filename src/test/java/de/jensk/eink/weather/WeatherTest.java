package de.jensk.eink.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class WeatherTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    private static final Instant START = Instant.parse("2026-12-28T18:00:00Z");

    private Instant now = START;
    private boolean online = true;
    private final AtomicInteger fetches = new AtomicInteger();
    private final Clock clock = new Clock() {
        @Override
        public ZoneId getZone() {
            return BERLIN;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return now;
        }
    };
    private final WeatherService service = new WeatherService(() -> {
        fetches.incrementAndGet();
        if (!online) {
            throw new IllegalStateException("offline");
        }
        return new Weather(now, new Weather.Current(5, WeatherCondition.RAIN, true), List.of(), List.of());
    }, clock);

    @Test
    void readsRealResponse() throws Exception {
        try (InputStream json = getClass().getResourceAsStream("/open-meteo.json")) {
            Weather weather = JsonMapper.builder().build()
                    .readValue(json, OpenMeteoResponse.class).toWeather(START, BERLIN);

            assertEquals(new Weather.Current(7.8, WeatherCondition.OVERCAST, false), weather.current());
            assertEquals(120, weather.hours().size());
            assertEquals(LocalDate.of(2026, 12, 28).atStartOfDay(BERLIN).toInstant(),
                    weather.hours().getFirst().time());
            assertEquals(5, weather.days().size());
            assertTrue(weather.day(LocalDate.of(2026, 12, 28)).isPresent());
            assertTrue(weather.day(LocalDate.of(2027, 1, 1)).isPresent());
        }
    }

    @Test
    void knowsAllDocumentedCodes() {
        for (int code : new int[] {0, 1, 2, 3, 45, 48, 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 71, 73, 75, 77,
                80, 81, 82, 85, 86, 95, 96, 97, 99}) {
            assertNotNull(WeatherCondition.ofWmoCode(code));
        }
        assertThrows(IllegalArgumentException.class, () -> WeatherCondition.ofWmoCode(42));
        assertEquals("Klar", WeatherCondition.ofWmoCode(0).word(false));
    }

    @Test
    void refreshesOnlyWhenDue() {
        service.refresh();
        service.refresh();
        assertEquals(1, fetches.get());
        now = START.plus(WeatherService.REFRESH_AFTER);
        service.refresh();
        assertEquals(2, fetches.get());
    }

    @Test
    void dropsWeatherOnFailureAndRecoversWithTheNextAttempt() {
        service.refresh();
        online = false;
        now = START.plus(WeatherService.REFRESH_AFTER);
        service.refresh();
        assertFalse(service.latest().isPresent());
        online = true;
        service.refresh();
        assertEquals(now, service.latest().orElseThrow().fetchedAt());
    }

    @Test
    void isEmptyWithoutAnySuccessfulFetch() {
        online = false;
        service.refresh();
        assertFalse(service.latest().isPresent());
    }
}
