package de.jensk.eink.render;

import de.jensk.eink.weather.Weather;
import java.awt.geom.RoundRectangle2D;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Obere Bildhälfte: das Wetter jetzt und die nächsten zwölf Stunden. */
public final class WeatherPanel {

    static final int ICON_GAP = 26;
    static final int TEXT_GAP = 22;

    private static final int HERO_BASELINE = 116;
    private static final int ICON_TOP = 28;
    private static final int FIRST_LINE = 66;
    private static final int SECOND_LINE = 106;

    private static final int HOURS = 12;
    private static final double FIRST_HOUR_X = 62;
    private static final double HOUR_WIDTH = (Canvas.RIGHT + Canvas.LEFT - 2 * FIRST_HOUR_X) / (HOURS - 1);
    private static final int BAR_BOTTOM = 246;
    private static final int BAR_WIDTH = 14;
    private static final int BAR_MIN = 20;
    private static final int BAR_MAX = 66;
    private static final double MIN_SPAN = 6;
    private static final int LABEL_GAP = 9;
    private static final int HOUR_ICON_TOP = 256;
    private static final int TIME_BASELINE = 322;

    private WeatherPanel() {
    }

    public static void draw(Canvas canvas, Weather weather, ZonedDateTime now) {
        Instant currentHour = now.truncatedTo(ChronoUnit.HOURS).toInstant();
        List<Weather.Hour> hours = weather.hours().stream()
                .filter(hour -> !hour.time().isBefore(currentHour))
                .limit(HOURS + 1)
                .toList();
        Weather.Current current = weather.current();

        String temperature = Texts.degrees(current.temperature());
        canvas.hero(temperature, Canvas.LEFT, HERO_BASELINE);
        int iconX = Canvas.LEFT + (int) Math.round(canvas.heroWidth(temperature)) + ICON_GAP;
        // Tropfen nur, wenn es gerade regnet. Sonst widerspräche das Symbol dem Wort daneben.
        int level = current.condition().wet() && hours.size() > 1
                ? WeatherIcons.level(current.condition(), hours.get(1).precipitation()) : 0;
        WeatherIcons.draw(canvas, current.condition(), current.daylight(), level, iconX, ICON_TOP, WeatherIcons.LARGE);

        int textX = iconX + WeatherIcons.LARGE + TEXT_GAP;
        canvas.text(current.condition().word(current.daylight()), Canvas.LARGE, textX, FIRST_LINE);
        weather.day(now.toLocalDate()).ifPresent(today ->
                canvas.text(Texts.highLow(today.max(), today.min()), Canvas.LARGE, textX, SECOND_LINE));
        drawDate(canvas, now);

        if (hours.size() == HOURS + 1) {
            drawHours(canvas, hours, now);
        }
    }

    public static void drawUnavailable(Canvas canvas, ZonedDateTime now) {
        drawDate(canvas, now);
        canvas.text("Fehler beim Abruf der Wetterdaten", Canvas.LARGE, Canvas.LEFT, BAR_BOTTOM);
    }

    /** Steht immer an derselben Stelle, auch wenn das Wetter fehlt. */
    private static void drawDate(Canvas canvas, ZonedDateTime now) {
        String date = Texts.date(now.toLocalDate());
        canvas.text(date, Canvas.LARGE, Canvas.RIGHT - canvas.width(date, Canvas.LARGE), FIRST_LINE);
    }

    private static void drawHours(Canvas canvas, List<Weather.Hour> hours, ZonedDateTime now) {
        double min = hours.stream().limit(HOURS).mapToDouble(Weather.Hour::temperature).min().orElseThrow();
        double max = hours.stream().limit(HOURS).mapToDouble(Weather.Hour::temperature).max().orElseThrow();
        for (int i = 0; i < HOURS; i++) {
            Weather.Hour hour = hours.get(i);
            double x = FIRST_HOUR_X + i * HOUR_WIDTH;

            double height = barHeight(hour.temperature(), min, max);
            canvas.fill(new RoundRectangle2D.Double(
                    x - BAR_WIDTH / 2.0, BAR_BOTTOM - height, BAR_WIDTH, height, 10, 10));
            // Das Gradzeichen ragt rechts heraus, damit die Ziffern über dem Balken stehen.
            centered(canvas, Texts.degrees(hour.temperature()), x + canvas.width("°", Canvas.SMALL) / 2.0,
                    (int) Math.round(BAR_BOTTOM - height) - LABEL_GAP);

            // Menge und Wetterlage beschreiben die Stunde vor ihrem Zeitpunkt. Für die Spalte
            // "14 Uhr" (14 bis 15 Uhr) zählt deshalb der Eintrag von 15 Uhr.
            Weather.Hour following = hours.get(i + 1);
            WeatherIcons.draw(canvas, following.condition(), hour.daylight(),
                    WeatherIcons.level(following.condition(), following.precipitation()),
                    x - WeatherIcons.MEDIUM / 2.0, HOUR_ICON_TOP, WeatherIcons.MEDIUM);

            centered(canvas, String.valueOf(hour.time().atZone(now.getZone()).getHour()), x, TIME_BASELINE);
        }
    }

    /** Kleine Schwankungen bleiben flach, damit ein milder Tag ruhig aussieht. */
    static double barHeight(double temperature, double min, double max) {
        double span = Math.max(MIN_SPAN, max - min);
        double middle = (min + max) / 2;
        return BAR_MIN + (BAR_MAX - BAR_MIN) * (0.5 + (temperature - middle) / span);
    }

    private static void centered(Canvas canvas, String text, double x, int baseline) {
        canvas.text(text, Canvas.SMALL, (int) Math.round(x - canvas.width(text, Canvas.SMALL) / 2.0), baseline);
    }
}
