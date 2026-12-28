package de.jensk.eink.render;

import de.jensk.eink.weather.WeatherCondition;
import de.jensk.eink.weather.WeatherCondition.Symbol;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Wettersymbole als Vektorformen, konstruiert in einem Feld von 112 x 112 Einheiten.
 * Tropfen und Flocken hängen darunter und reichen bis 135.
 */
final class WeatherIcons {

    static final int LARGE = 88;
    static final int MEDIUM = 40;
    static final int MINI = 28;

    private static final double FIELD = 112;
    /** Ergibt je nach Größe rund 6, 3 oder 2 px. */
    private static final double STROKE = 8;
    private static final double DROP_DISTANCE = 22;
    private static final double[] RAIN_LIMITS = {0.1, 0.5, 2.5, 5};
    private static final double[] SNOW_LIMITS = {0.1, 0.5, 1, 2};

    private WeatherIcons() {
    }

    /**
     * Stufe 0 bis 4 nach Niederschlag in mm Wasser pro Stunde, entspricht der Zahl der Tropfen oder Flocken.
     * Stufe 3 beginnt dort, wo der Deutsche Wetterdienst von mäßigem Regen (2,5 mm) oder Schneefall (1 mm)
     * spricht. "Stark" (10 und 5 mm) ist dort so selten, dass Stufe 4 bewusst früher beginnt.
     */
    static int level(WeatherCondition condition, double millimeters) {
        double[] limits = condition.symbol() == Symbol.SNOW ? SNOW_LIMITS : RAIN_LIMITS;
        int level = 0;
        while (level < limits.length && millimeters >= limits[level]) {
            level++;
        }
        return level;
    }

    static void draw(Canvas canvas, WeatherCondition condition, boolean daylight, int level,
                     double x, double y, int size) {
        canvas.transformed(x, y, size / FIELD,
                () -> draw(canvas, condition.symbol(), daylight, level, size == LARGE));
    }

    private static void draw(Canvas canvas, Symbol symbol, boolean daylight, int level, boolean detailed) {
        switch (symbol) {
            case RAIN -> rain(canvas, Math.max(1, level));  // Auch Niesel unter 0,1 mm bleibt als Regen erkennbar.
            case SNOW -> snow(canvas, Math.max(1, level));
            case THUNDERSTORM -> {
                rain(canvas, level);
                canvas.fill(polygon(65, 28, 38, 62, 54, 62, 46, 86, 76, 51, 60, 51));
            }
            default -> {
                if (level > 0) {  // Menge und Wetterlage passen nicht immer zusammen, dann zählt die Menge.
                    rain(canvas, level);
                } else {
                    dry(canvas, symbol, daylight, detailed);
                }
            }
        }
    }

    private static void dry(Canvas canvas, Symbol symbol, boolean daylight, boolean detailed) {
        switch (symbol) {
            case CLEAR -> {
                if (daylight) {
                    sun(canvas);
                } else {
                    canvas.stroke(moon(), STROKE);
                }
            }
            case FOG -> fog(canvas, detailed);
            default -> canvas.stroke(cloud(), STROKE);
        }
    }

    private static void rain(Canvas canvas, int drops) {
        canvas.stroke(cloud(), STROKE);
        for (int i = 0; i < drops; i++) {
            double x = markX(i, drops);
            canvas.stroke(new Line2D.Double(x + 3, 114, x - 3, 131), STROKE);
        }
    }

    private static void snow(Canvas canvas, int flakes) {
        canvas.stroke(cloud(), STROKE);
        for (int i = 0; i < flakes; i++) {
            canvas.fill(circle(markX(i, flakes), i % 2 == 0 ? 115 : 126, 8.5));
        }
    }

    private static double markX(int index, int count) {
        return 56 + (index - (count - 1) / 2.0) * DROP_DISTANCE;
    }

    private static void sun(Canvas canvas) {
        canvas.stroke(circle(56, 56, 22), STROKE);
        for (int i = 0; i < 8; i++) {
            double cos = Math.cos(i * Math.PI / 4);
            double sin = Math.sin(i * Math.PI / 4);
            canvas.stroke(new Line2D.Double(
                    56 + cos * 36, 56 + sin * 36, 56 + cos * 52, 56 + sin * 52), STROKE);
        }
    }

    private static void fog(Canvas canvas, boolean detailed) {
        double[][] lines = detailed
                ? new double[][] {{12, 100, 26}, {28, 84, 46}, {12, 100, 66}, {28, 84, 86}}
                : new double[][] {{12, 100, 32}, {28, 84, 56}, {12, 100, 80}};
        for (double[] line : lines) {
            canvas.stroke(new Line2D.Double(line[0], line[2], line[1], line[2]), STROKE);
        }
    }

    private static Area moon() {
        Area moon = new Area(circle(54, 58, 44));
        moon.subtract(new Area(circle(74, 42, 36)));
        return moon;
    }

    /** So breit wie die Sonne und auf gleicher Höhe, unabhängig davon, ob etwas darunter hängt. */
    private static Area cloud() {
        Area cloud = new Area(circle(31, 70, 25));
        cloud.add(new Area(circle(58, 51, 34)));
        cloud.add(new Area(circle(84, 72, 23)));
        cloud.add(new Area(new Rectangle2D.Double(31, 70, 53, 25)));
        return cloud;
    }

    private static Shape circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius);
    }

    private static Shape polygon(double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int i = 2; i < coordinates.length; i += 2) {
            path.lineTo(coordinates[i], coordinates[i + 1]);
        }
        path.closePath();
        return path;
    }
}
