package de.jensk.eink.render;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

final class Texts {

    private static final String[] WEEKDAYS = {"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"};
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("dd.MM.");

    private Texts() {
    }

    static String weekday(LocalDate date) {
        return WEEKDAYS[date.getDayOfWeek().getValue() - 1];
    }

    static String date(LocalDate date) {
        return weekday(date) + " " + DAY_MONTH.format(date);
    }

    /** Ganze Grad mit echtem Minuszeichen. */
    static String degrees(double temperature) {
        long rounded = Math.round(temperature);
        return (rounded < 0 ? "\u2212" : "") + Math.abs(rounded) + "°";
    }

    static String highLow(double max, double min) {
        return degrees(max) + " / " + degrees(min);
    }
}
