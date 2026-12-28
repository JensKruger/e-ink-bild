package de.jensk.eink.render;

import de.jensk.eink.weather.WeatherCondition;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** Wettersymbole als Vektorformen, konstruiert in einem Feld von 112 x 112 Einheiten. */
final class WeatherIcons {

    static final int LARGE_SIZE = 100;
    static final int MINI_SIZE = 28;

    private static final double FIELD = 112;
    /** Ergibt groß rund 7 px und klein genau 2 px. */
    private static final double STROKE = 8;

    private WeatherIcons() {
    }

    static void large(Canvas canvas, WeatherCondition condition, boolean daylight, int x, int y) {
        canvas.transformed(x, y, LARGE_SIZE / FIELD, () -> draw(canvas, condition, daylight, false));
    }

    /** Vereinfachte Fassung für die Vorschau, immer bei Tag. */
    static void mini(Canvas canvas, WeatherCondition condition, int x, int y) {
        canvas.transformed(x, y, MINI_SIZE / FIELD, () -> draw(canvas, condition, true, true));
    }

    private static void draw(Canvas canvas, WeatherCondition condition, boolean daylight, boolean mini) {
        switch (condition.symbol()) {
            case CLEAR -> {
                if (daylight) {
                    sun(canvas, 56, 56, 22, 36, 52);
                } else {
                    canvas.stroke(moon(), STROKE);
                }
            }
            case PARTLY_CLOUDY -> partlyCloudy(canvas, daylight, mini);
            case CLOUD -> canvas.stroke(cloud(0, 0), STROKE);
            case FOG -> fog(canvas, mini);
            case RAIN -> {
                canvas.stroke(cloud(0, -16), STROKE);
                for (int x : mini ? new int[] {46, 76} : new int[] {38, 60, 82}) {
                    canvas.stroke(new Line2D.Double(x, 90, x - 6, 106), STROKE);
                }
            }
            case SNOW -> {
                canvas.stroke(cloud(0, -16), STROKE);
                double radius = mini ? 8 : 6;
                canvas.fill(circle(34, 92, radius));
                canvas.fill(circle(58, 102, radius));
                canvas.fill(circle(82, 92, radius));
            }
            case THUNDERSTORM -> {
                Shape bolt = polygon(62, 80, 44, 98, 56, 98, 50, 112, 70, 93, 58, 93, 68, 80);
                canvas.stroke(cloud(0, -16), STROKE);
                canvas.erase(bolt, 5);
                canvas.fill(bolt);
            }
        }
    }

    private static void sun(Canvas canvas, double x, double y, double radius, double rayFrom, double rayTo) {
        canvas.stroke(circle(x, y, radius), STROKE);
        for (int i = 0; i < 8; i++) {
            double cos = Math.cos(i * Math.PI / 4);
            double sin = Math.sin(i * Math.PI / 4);
            canvas.stroke(new Line2D.Double(
                    x + cos * rayFrom, y + sin * rayFrom, x + cos * rayTo, y + sin * rayTo), STROKE);
        }
    }

    private static void partlyCloudy(Canvas canvas, boolean daylight, boolean mini) {
        if (!daylight) {
            AffineTransform small = AffineTransform.getTranslateInstance(80, 32);
            small.scale(-0.6, 0.6);  // Gespiegelt, damit die Wolke nicht den Bauch der Sichel verdeckt.
            small.translate(-54, -58);
            canvas.stroke(small.createTransformedShape(moon()), STROKE);
        } else if (mini) {
            canvas.stroke(circle(80, 32, 20), STROKE);
        } else {
            sun(canvas, 80, 32, 14, 26, 28);
        }
        Shape cloud = cloud(-8, 16);
        canvas.erase(cloud, 12);
        canvas.stroke(cloud, STROKE);
    }

    private static void fog(Canvas canvas, boolean mini) {
        double[][] lines = mini
                ? new double[][] {{12, 100, 32}, {28, 84, 56}, {12, 100, 80}}
                : new double[][] {{12, 100, 26}, {28, 84, 46}, {12, 100, 66}, {28, 84, 86}};
        for (double[] line : lines) {
            canvas.stroke(new Line2D.Double(line[0], line[2], line[1], line[2]), STROKE);
        }
    }

    private static Area moon() {
        Area moon = new Area(circle(54, 58, 44));
        moon.subtract(new Area(circle(74, 42, 36)));
        return moon;
    }

    private static Area cloud(double dx, double dy) {
        Area cloud = new Area(circle(38, 66, 22));
        cloud.add(new Area(circle(62, 50, 30)));
        cloud.add(new Area(circle(84, 68, 20)));
        cloud.add(new Area(new Rectangle2D.Double(38, 66, 46, 22)));
        cloud.transform(AffineTransform.getTranslateInstance(dx, dy));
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
