package de.jensk.eink.weather;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record Weather(Instant fetchedAt, Current current, List<Hour> hours, List<Day> days) {

    public record Current(double temperature, WeatherCondition condition, boolean daylight) {
    }

    /** Der Niederschlag in mm gilt für die Stunde vor {@code time}. */
    public record Hour(Instant time, double temperature, double precipitation, WeatherCondition condition,
                       boolean daylight) {
    }

    public record Day(LocalDate date, double max, double min, WeatherCondition condition) {
    }

    public Optional<Day> day(LocalDate date) {
        return days.stream().filter(day -> day.date().equals(date)).findFirst();
    }
}
