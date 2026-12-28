package de.jensk.eink.render;

import de.jensk.eink.weather.Weather;
import de.jensk.eink.weather.WeatherCondition;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

/** Obere Bildhälfte: das Wetter jetzt und der Verlauf der nächsten zwölf Stunden. */
public final class WeatherPanel {

    private static final Duration STALE_AFTER = Duration.ofHours(3);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private static final int HERO_BASELINE = 132;
    private static final int HOURS = 12;
    private static final int LABEL_STEP = 3;
    private static final int HOUR_WIDTH = (Canvas.RIGHT - Canvas.LEFT) / HOURS;
    private static final int CURVE_TOP = 178;
    private static final int CURVE_BOTTOM = 208;
    private static final double MIN_SPAN = 6;
    private static final int LABEL_GAP = 12;
    private static final int RAIN_TOP = 217;
    private static final int RAIN_BOTTOM = 231;
    private static final int TIME_BASELINE = 257;

    private WeatherPanel() {
    }

    public static void draw(Canvas canvas, Weather weather, ZonedDateTime now) {
        Instant currentHour = now.truncatedTo(ChronoUnit.HOURS).toInstant();
        List<Weather.Hour> hours = weather.hours().stream()
                .filter(hour -> !hour.time().isBefore(currentHour))
                .limit(HOURS + 1)
                .toList();
        boolean stale = Duration.between(weather.fetchedAt(), now.toInstant()).compareTo(STALE_AFTER) > 0;
        Weather.Current current = stale && !hours.isEmpty() ? fromForecast(hours.getFirst()) : weather.current();

        canvas.hero(Texts.degrees(current.temperature()), Canvas.LEFT, HERO_BASELINE);
        canvas.text(stale ? "Stand " + TIME.format(weather.fetchedAt().atZone(now.getZone()))
                : Texts.date(now.toLocalDate()), Canvas.LARGE, Canvas.CENTER, 53);
        canvas.text(current.condition().word(current.daylight()), Canvas.LARGE, Canvas.CENTER, 92);
        weather.day(now.toLocalDate()).ifPresent(today ->
                canvas.text(Texts.highLow(today.max(), today.min()), Canvas.LARGE, Canvas.CENTER, HERO_BASELINE));
        WeatherIcons.large(canvas, current.condition(), current.daylight(),
                Canvas.RIGHT - WeatherIcons.LARGE_SIZE, HERO_BASELINE - WeatherIcons.LARGE_SIZE);

        if (hours.size() == HOURS + 1) {
            drawCourse(canvas, hours, now);
        }
    }

    public static void drawUnavailable(Canvas canvas, ZonedDateTime now) {
        canvas.hero(Texts.date(now.toLocalDate()), Canvas.LEFT, HERO_BASELINE);
        canvas.text("Keine Wetterdaten", Canvas.LABEL, Canvas.LEFT, TIME_BASELINE);
    }

    private static Weather.Current fromForecast(Weather.Hour hour) {
        return new Weather.Current(hour.temperature(), hour.condition(), hour.daylight());
    }

    private static void drawCourse(Canvas canvas, List<Weather.Hour> hours, ZonedDateTime now) {
        MonotoneCurve curve = new MonotoneCurve(heights(hours));

        Path2D path = new Path2D.Double();
        path.moveTo(Canvas.LEFT, curve.at(0));
        for (int x = Canvas.LEFT + 2; x <= Canvas.RIGHT; x += 2) {
            path.lineTo(x, curve.at(position(x)));
        }
        canvas.stroke(path, 4);
        canvas.fill(new Ellipse2D.Double(Canvas.LEFT - 6, curve.at(0) - 6, 12, 12));

        for (int i = 0; i <= HOURS; i++) {
            Weather.Hour hour = hours.get(i);
            if (i > 0) {
                drawPrecipitation(canvas, hour, i);
            }
            if (i % LABEL_STEP == 0) {
                String time = String.valueOf(hour.time().atZone(now.getZone()).getHour());
                String label = i == 0 ? time + " Uhr" : time;
                canvas.text(label, Canvas.LABEL, labelX(canvas, label, i), TIME_BASELINE);
                if (i > 0) {  // Der Startwert steht schon groß darüber.
                    drawTemperature(canvas, curve, Texts.degrees(hour.temperature()), i);
                }
            }
        }
    }

    /** Höhe der Kurve je Stunde. Kleine Schwankungen bleiben flach, damit ein milder Tag ruhig aussieht. */
    private static double[] heights(List<Weather.Hour> hours) {
        double[] temperatures = hours.stream().mapToDouble(Weather.Hour::temperature).toArray();
        double min = Arrays.stream(temperatures).min().orElseThrow();
        double max = Arrays.stream(temperatures).max().orElseThrow();
        double span = Math.max(MIN_SPAN, max - min);
        double middle = (min + max) / 2;
        return Arrays.stream(temperatures)
                .map(t -> (CURVE_TOP + CURVE_BOTTOM) / 2.0 - (t - middle) / span * (CURVE_BOTTOM - CURVE_TOP))
                .toArray();
    }

    private static double position(double x) {
        return (x - Canvas.LEFT) / HOUR_WIDTH;
    }

    /** Erstes Label linksbündig, letztes rechtsbündig, die übrigen zentriert. */
    private static int labelX(Canvas canvas, String label, int hour) {
        int width = canvas.width(label, Canvas.LABEL);
        if (hour == 0) {
            return Canvas.LEFT;
        }
        return hour == HOURS ? Canvas.RIGHT - width : Canvas.LEFT + hour * HOUR_WIDTH - width / 2;
    }

    /** Setzt den Wert über den höchsten Punkt der Kurve unter ihm, damit sie ihn nie schneidet. */
    private static void drawTemperature(Canvas canvas, MonotoneCurve curve, String label, int hour) {
        int x = labelX(canvas, label, hour);
        double top = CURVE_BOTTOM;
        for (int px = x; px <= Math.min(Canvas.RIGHT, x + canvas.width(label, Canvas.LABEL)); px++) {
            top = Math.min(top, curve.at(position(px)));
        }
        canvas.text(label, Canvas.LABEL, x, (int) Math.round(top) - LABEL_GAP);
    }

    /** Ein bis drei schräge Striche je nach Menge, bei Schnee Punkte. */
    private static void drawPrecipitation(Canvas canvas, Weather.Hour hour, int index) {
        double amount = hour.precipitation();
        int marks = amount < 0.1 ? 0 : amount < 0.5 ? 1 : amount < 2.5 ? 2 : 3;
        boolean snow = hour.condition() == WeatherCondition.SNOW;
        // Die Menge gilt für die Stunde davor, also zwischen den beiden Zeitpunkten zeichnen.
        double middle = Canvas.LEFT + (index - 0.5) * HOUR_WIDTH;
        for (int i = 0; i < marks; i++) {
            double x = middle + (i - (marks - 1) / 2.0) * 14;
            if (snow) {
                canvas.fill(new Ellipse2D.Double(x - 3, (RAIN_TOP + RAIN_BOTTOM) / 2.0 - 3, 6, 6));
            } else {
                canvas.stroke(new Line2D.Double(x + 3, RAIN_TOP, x - 3, RAIN_BOTTOM), 3);
            }
        }
    }
}
