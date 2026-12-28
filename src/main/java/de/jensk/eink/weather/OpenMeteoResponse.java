package de.jensk.eink.weather;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Antwort von Open-Meteo. Die Feldnamen entsprechen dem JSON. */
record OpenMeteoResponse(Current current, Hourly hourly, Daily daily) {

    record Current(double temperature_2m, int weather_code, int is_day) {
    }

    record Hourly(List<Long> time, List<Double> temperature_2m, List<Double> precipitation,
                  List<Integer> weather_code, List<Integer> is_day) {
    }

    record Daily(List<Long> time, List<Double> temperature_2m_max, List<Double> temperature_2m_min,
                 List<Integer> weather_code) {
    }

    Weather toWeather(Instant fetchedAt, ZoneId zone) {
        List<Weather.Hour> hours = new ArrayList<>();
        for (int i = 0; i < hourly.time().size(); i++) {
            Double temperature = hourly.temperature_2m().get(i);
            Integer code = hourly.weather_code().get(i);
            if (temperature == null || code == null) {
                continue;  // Am Ende des Zeitraums können Werte fehlen.
            }
            Double precipitation = hourly.precipitation().get(i);
            hours.add(new Weather.Hour(
                    Instant.ofEpochSecond(hourly.time().get(i)),
                    temperature,
                    precipitation == null ? 0 : precipitation,
                    WeatherCondition.ofWmoCode(code),
                    hourly.is_day().get(i) == 1));
        }

        List<Weather.Day> days = new ArrayList<>();
        for (int i = 0; i < daily.time().size(); i++) {
            Double max = daily.temperature_2m_max().get(i);
            Double min = daily.temperature_2m_min().get(i);
            Integer code = daily.weather_code().get(i);
            if (max == null || min == null || code == null) {
                continue;
            }
            days.add(new Weather.Day(
                    Instant.ofEpochSecond(daily.time().get(i)).atZone(zone).toLocalDate(),
                    max, min, WeatherCondition.ofWmoCode(code)));
        }

        return new Weather(
                fetchedAt,
                new Weather.Current(current.temperature_2m(), WeatherCondition.ofWmoCode(current.weather_code()),
                        current.is_day() == 1),
                List.copyOf(hours),
                List.copyOf(days));
    }
}
