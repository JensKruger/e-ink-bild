package de.jensk.eink;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.springframework.stereotype.Component;

/** Zeichnet das Bild für das Display. Aktuell ein festes Testbild, später Wetter und Ähnliches. */
@Component
public class ImageRenderer {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 480;

    private static final int CORNER = 40;
    private static final int CHECKER = 20;

    public BufferedImage render() {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(Color.BLACK);

            // Der Rahmen liegt auf den äußersten Pixeln: Fehlt eine Kante, ist das Bild verschoben.
            g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);

            // Nur oben links ist die Ecke gefüllt: So fällt ein gedrehtes oder gespiegeltes Bild auf.
            g.fillRect(10, 10, CORNER, CORNER);
            g.setStroke(new BasicStroke(3));
            g.drawRect(WIDTH - 11 - CORNER, 10, CORNER, CORNER);
            g.drawRect(10, HEIGHT - 11 - CORNER, CORNER, CORNER);
            g.drawRect(WIDTH - 11 - CORNER, HEIGHT - 11 - CORNER, CORNER, CORNER);

            drawCentered(g, "Beispielbild", 72, 210);
            drawCentered(g, WIDTH + " x " + HEIGHT, 36, 270);
            drawCheckerboard(g, 200, 320, 20, 4);
        } finally {
            g.dispose();
        }
        return image;
    }

    private static void drawCentered(Graphics2D g, String text, int size, int baseline) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, (WIDTH - metrics.stringWidth(text)) / 2, baseline);
    }

    private static void drawCheckerboard(Graphics2D g, int x, int y, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if ((row + column) % 2 == 0) {
                    g.fillRect(x + column * CHECKER, y + row * CHECKER, CHECKER, CHECKER);
                }
            }
        }
    }
}
