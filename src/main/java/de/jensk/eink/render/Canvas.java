package de.jensk.eink.render;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Zeichenfläche für das Display: reines Schwarzweiß, ohne Kantenglättung, mit mitgelieferter Schrift. */
public final class Canvas implements AutoCloseable {

    /** Linker und rechter Rand des Inhalts sowie die Startpunkte der drei Spalten. */
    static final int LEFT = 40;
    static final int MIDDLE = 240;
    static final int CENTER = 440;
    static final int RIGHT = 760;

    static final Font HERO = load("IBMPlexSans-Light.ttf").deriveFont(144f);
    static final Font LARGE = load("IBMPlexSans-Medium.ttf").deriveFont(30f);
    static final Font BODY = LARGE.deriveFont(28f);
    static final Font LABEL = LARGE.deriveFont(24f);
    static final Font SMALL = LARGE.deriveFont(20f);

    private final Graphics2D g;

    public Canvas(BufferedImage image) {
        g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.setColor(Color.BLACK);
    }

    int width(String text, Font font) {
        return g.getFontMetrics(font).stringWidth(text);
    }

    void text(String text, Font font, int x, int baseline) {
        g.setFont(font);
        g.drawString(text, x, baseline);
    }

    void whiteText(String text, Font font, int x, int baseline) {
        g.setColor(Color.WHITE);
        text(text, font, x, baseline);
        g.setColor(Color.BLACK);
    }

    /** Große Ziffern als Umriss, damit ihre sichtbare Kante genau auf x liegt. */
    void hero(String text, int x, int baseline) {
        Shape outline = heroOutline(text);
        double inset = outline.getBounds2D().getX();
        g.fill(AffineTransform.getTranslateInstance(x - inset, baseline).createTransformedShape(outline));
    }

    double heroWidth(String text) {
        return heroOutline(text).getBounds2D().getWidth();
    }

    private Shape heroOutline(String text) {
        return HERO.createGlyphVector(g.getFontRenderContext(), text).getOutline();
    }

    /** Kürzt mit Auslassungspunkten, bis der Text passt. */
    String fit(String text, Font font, int maxWidth) {
        if (width(text, font) <= maxWidth) {
            return text;
        }
        String shortened = text;
        while (!shortened.isEmpty() && width(shortened.stripTrailing() + "…", font) > maxWidth) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened.stripTrailing() + "…";
    }

    void stroke(Shape shape, double width) {
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    void fill(Shape shape) {
        g.fill(shape);
    }

    /** Löscht die Form samt einem Rand, damit sie sich vom Hintergrund abhebt. */
    void erase(Shape shape, double margin) {
        g.setColor(Color.WHITE);
        g.fill(shape);
        stroke(shape, 2 * margin);
        g.setColor(Color.BLACK);
    }

    /** Zeichnet mit verschobenem und skaliertem Koordinatensystem. */
    void transformed(double x, double y, double scale, Runnable drawing) {
        AffineTransform saved = g.getTransform();
        g.translate(x, y);
        g.scale(scale, scale);
        try {
            drawing.run();
        } finally {
            g.setTransform(saved);
        }
    }

    @Override
    public void close() {
        g.dispose();
    }

    private static Font load(String file) {
        try (InputStream in = Canvas.class.getResourceAsStream("/fonts/" + file)) {
            if (in == null) {
                throw new IllegalStateException("Schrift fehlt: " + file);
            }
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (FontFormatException e) {
            throw new IllegalStateException("Schrift unlesbar: " + file, e);
        }
    }
}
