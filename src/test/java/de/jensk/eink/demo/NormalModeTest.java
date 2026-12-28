package de.jensk.eink.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import de.jensk.eink.AppConfig;
import de.jensk.eink.events.EventProvider;
import de.jensk.eink.events.HardcodedEventProvider;
import de.jensk.eink.weather.OpenMeteoClient;
import de.jensk.eink.weather.WeatherProvider;
import java.time.Clock;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Ohne Profil gelten die echten Quellen. WeatherService fehlt hier bewusst, damit nichts abgerufen wird. */
class NormalModeTest {

    @Test
    void usesRealSourcesWithoutProfile() {
        new ApplicationContextRunner()
                .withPropertyValues("weather.latitude=52.5", "weather.longitude=13.4")
                .withUserConfiguration(AppConfig.class, OpenMeteoClient.class, HardcodedEventProvider.class,
                        DemoConfig.class, DemoWeatherProvider.class, DemoFailingWeatherProvider.class,
                        DemoEventProvider.class)
                .run(context -> {
                    assertInstanceOf(OpenMeteoClient.class, context.getBean(WeatherProvider.class));
                    assertInstanceOf(HardcodedEventProvider.class, context.getBean(EventProvider.class));
                    assertEquals(Clock.system(ZoneId.of("Europe/Berlin")), context.getBean(Clock.class));
                });
    }
}
