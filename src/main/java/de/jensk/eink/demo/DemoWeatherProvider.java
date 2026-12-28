package de.jensk.eink.demo;

import static de.jensk.eink.weather.WeatherCondition.CLEAR;
import static de.jensk.eink.weather.WeatherCondition.FOG;
import static de.jensk.eink.weather.WeatherCondition.OVERCAST;
import static de.jensk.eink.weather.WeatherCondition.RAIN;
import static de.jensk.eink.weather.WeatherCondition.SNOW;
import static de.jensk.eink.weather.WeatherCondition.THUNDERSTORM;

import de.jensk.eink.weather.Weather;
import de.jensk.eink.weather.WeatherCondition;
import de.jensk.eink.weather.WeatherProvider;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Ein wilder Apriltag, der jede Symbolart zeigt. Stufe 2 steht in der Vorschau der nächsten Tage,
 * aus Platzgründen fehlen nur Gewitter mit einem und mit drei Tropfen.
 */
@Component
@Profile("demo & !demo-api-fehler")
public class DemoWeatherProvider implements WeatherProvider {

    private static final int SUNSET = 20;

    /** Je Eintrag eine Stunde ab DemoConfig.NOW: Temperatur zu Beginn, Wetter und Menge während der Stunde. */
    private static final List<Slot> SLOTS = List.of(
            new Slot(12, CLEAR, 0),
            new Slot(14, OVERCAST, 0),
            new Slot(13, RAIN, 0.3),
            new Slot(11, RAIN, 3),
            new Slot(9, RAIN, 7),
            new Slot(8, THUNDERSTORM, 7),
            new Slot(6, THUNDERSTORM, 0),
            new Slot(2, SNOW, 2.5),
            new Slot(1, SNOW, 1.2),
            new Slot(0, SNOW, 0.3),
            new Slot(-1, FOG, 0),
            new Slot(-2, CLEAR, 0),
            new Slot(-2, CLEAR, 0));

    private record Slot(double temperature, WeatherCondition condition, double precipitation) {
    }

    @Override
    public Weather fetch() {
        List<Weather.Hour> hours = new ArrayList<>();
        for (int i = 0; i < SLOTS.size(); i++) {
            // Wie bei Open-Meteo beschreiben Wetter und Menge die Stunde vor dem Zeitpunkt.
            Slot previous = SLOTS.get(Math.max(0, i - 1));
            var time = DemoConfig.NOW.plusHours(i);
            hours.add(new Weather.Hour(time.toInstant(), SLOTS.get(i).temperature(),
                    previous.precipitation(), previous.condition(), time.getHour() <= SUNSET));
        }
        LocalDate today = DemoConfig.NOW.toLocalDate();
        List<Weather.Day> days = List.of(
                new Weather.Day(today, 14, -2, THUNDERSTORM),
                new Weather.Day(today.plusDays(1), 9, 1, RAIN),
                new Weather.Day(today.plusDays(2), 16, 7, THUNDERSTORM),
                new Weather.Day(today.plusDays(3), 3, -2, SNOW));
        return new Weather(DemoConfig.NOW.toInstant(), new Weather.Current(12, CLEAR, true), hours, days);
    }
}
