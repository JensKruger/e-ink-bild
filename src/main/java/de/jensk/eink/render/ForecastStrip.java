package de.jensk.eink.render;

import de.jensk.eink.weather.Weather;
import java.awt.geom.Line2D;
import java.time.LocalDate;

/** Unten rechts: die nächsten drei Tage, durch einen Strich von den Ereignissen getrennt. */
public final class ForecastStrip {

    static final int VALUES_X = 616;

    private static final int DAYS = 3;
    private static final int WEEKDAY_X = 520;
    private static final int ICON_X = 570;
    private static final int ICON_RISE = 24;
    private static final int SEPARATOR_X = 484;
    /** Für den ganzen Tag gibt es keine Menge pro Stunde, daher eine feste mittlere Stufe. */
    private static final int WET_LEVEL = 2;

    private ForecastStrip() {
    }

    public static void draw(Canvas canvas, Weather weather, LocalDate today) {
        // Bewusst mit Abstand zur waagerechten Linie.
        canvas.stroke(new Line2D.Double(SEPARATOR_X, 358, SEPARATOR_X, 454), Canvas.LINE);
        for (int i = 0; i < DAYS; i++) {
            int baseline = EventList.FIRST_BASELINE + i * EventList.ROW_HEIGHT;
            weather.day(today.plusDays(i + 1)).ifPresent(day -> {
                canvas.text(Texts.weekday(day.date()), Canvas.LABEL, WEEKDAY_X, baseline);
                WeatherIcons.draw(canvas, day.condition(), true, day.condition().wet() ? WET_LEVEL : 0,
                        ICON_X, baseline - ICON_RISE, WeatherIcons.MINI);
                canvas.text(Texts.highLow(day.max(), day.min()), Canvas.LABEL, VALUES_X, baseline);
            });
        }
    }
}
