package de.jensk.eink;

import java.awt.image.BufferedImage;

/** Packt ein Bild in das Displayformat: 1 Bit pro Pixel, zeilenweise, MSB links, 1 = schwarz. */
public final class MonochromeEncoder {

    private MonochromeEncoder() {
    }

    public static byte[] encode(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int bytesPerRow = (width + 7) / 8;
        byte[] packed = new byte[bytesPerRow * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (isDark(image.getRGB(x, y))) {
                    packed[y * bytesPerRow + x / 8] |= (byte) (0x80 >> (x % 8));
                }
            }
        }
        return packed;
    }

    private static boolean isDark(int rgb) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        return red * 299 + green * 587 + blue * 114 < 128_000;
    }
}
