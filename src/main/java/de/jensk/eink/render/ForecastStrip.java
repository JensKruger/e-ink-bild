package de.jensk.eink.render;

import de.jensk.eink.weather.Weather;
import java.time.LocalDate;

/** Kleine Zeile mit den nächsten drei Tagen. */
public final class ForecastStrip {

    static final int VALUES_OFFSET = 72;

    private static final int ICON_OFFSET = 36;
    private static final int BASELINE = 294;
    private static final int ICON_TOP = 273;
    private static final int[] COLUMNS = {Canvas.LEFT, Canvas.MIDDLE, Canvas.CENTER};

    private ForecastStrip() {
    }

    public static void draw(Canvas canvas, Weather weather, LocalDate today) {
        for (int i = 0; i < COLUMNS.length; i++) {
            int x = COLUMNS[i];
            weather.day(today.plusDays(i + 1)).ifPresent(day -> {
                canvas.text(Texts.weekday(day.date()), Canvas.SMALL, x, BASELINE);
                WeatherIcons.mini(canvas, day.condition(), x + ICON_OFFSET, ICON_TOP);
                canvas.text(Texts.highLow(day.max(), day.min()), Canvas.SMALL, x + VALUES_OFFSET, BASELINE);
            });
        }
    }
}
