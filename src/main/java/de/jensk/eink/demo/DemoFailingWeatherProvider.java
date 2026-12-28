package de.jensk.eink.demo;

import de.jensk.eink.weather.Weather;
import de.jensk.eink.weather.WeatherProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Tut so, als wäre die Wetter-API nicht erreichbar. */
@Component
@Profile("demo-api-fehler")
public class DemoFailingWeatherProvider implements WeatherProvider {

    @Override
    public Weather fetch() {
        throw new IllegalStateException("Demomodus: Wetter-API absichtlich nicht erreichbar");
    }
}
